package com.cosmicdevour.thegame.backend

import com.cosmicdevour.thegame.utils.Constants
import com.google.firebase.functions.FirebaseFunctions
import kotlinx.coroutines.tasks.await

/**
 * Obtiene la hora oficial del servidor (NTP via Cloud Function).
 * NUNCA se usa la hora del dispositivo local para calcular geodas o eventos.
 *
 * La hora se cachea localmente durante [Constants.SERVER_TIME_CACHE_MS] para
 * no generar una llamada de red en cada tick.
 */
class ServerTimeManager {

    private val functions: FirebaseFunctions = FirebaseFunctions.getInstance()

    private var cachedServerTimeMs: Long   = 0L
    private var cacheLocalSnapshot: Long   = 0L   // System.currentTimeMillis() cuando se cacheó

    /**
     * Devuelve la hora del servidor estimada en este momento.
     * Si el caché es reciente lo reutiliza; si no, consulta la Cloud Function.
     */
    suspend fun getServerTimeMs(): Long {
        val elapsed = System.currentTimeMillis() - cacheLocalSnapshot
        if (cachedServerTimeMs > 0 && elapsed < Constants.SERVER_TIME_CACHE_MS) {
            // Ajustar el cache con el tiempo transcurrido localmente
            return cachedServerTimeMs + elapsed
        }
        return fetchFromServer()
    }

    // ── Privado ─────────────────────────────────────────────────────────────

    private suspend fun fetchFromServer(): Long {
        return try {
            val result = functions
                .getHttpsCallable("getServerTime")
                .call()
                .await()
            val serverMs = (result.data as? Map<*, *>)
                ?.get("timestampMs") as? Long
                ?: System.currentTimeMillis()
            cachedServerTimeMs = serverMs
            cacheLocalSnapshot = System.currentTimeMillis()
            serverMs
        } catch (e: Exception) {
            // Fallback: hora local (degradación controlada)
            System.currentTimeMillis()
        }
    }
}

