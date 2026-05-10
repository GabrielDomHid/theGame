package com.cosmicdevour.thegame.gacha

import com.cosmicdevour.thegame.backend.CloudFunctionManager
import com.cosmicdevour.thegame.backend.ServerTimeManager
import com.cosmicdevour.thegame.core.model.Geode
import com.cosmicdevour.thegame.core.model.ItemRarity
import com.cosmicdevour.thegame.utils.Constants
import java.util.UUID

/**
 * Gestiona el inventario de Geodas del jugador.
 *
 * Regla de seguridad:
 *  - El tiempo de apertura siempre se compara con la hora del SERVIDOR ([ServerTimeManager]).
 *  - La apertura real y el salto de tiempo se delegan a [CloudFunctionManager].
 *  - El cliente solo muestra el estado; nunca decide si una geoda "se puede abrir".
 */
class GachaManager(
    private val serverTime: ServerTimeManager       = ServerTimeManager(),
    private val cloudFn:    CloudFunctionManager    = CloudFunctionManager()
) {

    private val _geodes = mutableListOf<Geode>()
    val geodes: List<Geode> get() = _geodes.toList()

    // ── Crear geoda ─────────────────────────────────────────────────────────

    /**
     * Añade una nueva geoda al inventario cuando el jugador desenterra una.
     * El [unlockTimeMs] viene del servidor, no se calcula en el cliente.
     */
    fun addGeode(rarity: ItemRarity, serverUnlockTimeMs: Long) {
        val geode = Geode(
            geodeId     = UUID.randomUUID().toString(),
            rarity      = rarity,
            unlockTimeMs = serverUnlockTimeMs,
            isOpen      = false
        )
        _geodes.add(geode)
    }

    // ── Estado de tiempo ─────────────────────────────────────────────────────

    /**
     * Devuelve los milisegundos restantes para la geoda [geodeId] usando hora del servidor.
     * Devuelve 0 si ya está lista.
     */
    suspend fun remainingMs(geodeId: String): Long {
        val geode = _geodes.firstOrNull { it.geodeId == geodeId } ?: return 0L
        val now   = serverTime.getServerTimeMs()
        return geode.remainingMs(now)
    }

    // ── Abrir geoda ─────────────────────────────────────────────────────────

    /**
     * Solicita al servidor abrir la geoda. El servidor valida el tiempo NTP.
     * @return el mapa de ítem obtenido, o null si no estaba lista.
     */
    suspend fun openGeode(geodeId: String): Map<String, Any>? {
        val item = cloudFn.openGeode(geodeId) ?: return null
        _geodes.removeAll { it.geodeId == geodeId }
        return item
    }

    /**
     * Gasta gemas para saltar el tiempo de una geoda. La deducción de gemas
     * ocurre en el servidor ([CloudFunctionManager.skipGeodeTimer]).
     */
    suspend fun skipTimer(geodeId: String): Boolean {
        val success = cloudFn.skipGeodeTimer(geodeId)
        if (success) {
            val idx = _geodes.indexOfFirst { it.geodeId == geodeId }
            if (idx >= 0) {
                // Marcar como lista inmediatamente (el servidor ya aplicó el cambio)
                _geodes[idx] = _geodes[idx].copy(unlockTimeMs = 0L)
            }
        }
        return success
    }

    // ── Drop RNG (cliente — probabilities) ──────────────────────────────────

    /**
     * Decide la rareza de una geoda al desenterrarla.
     * El drop final de CONTENIDO lo decide el servidor al abrirla.
     */
    fun rollGeodeRarity(): ItemRarity {
        val roll = (1..100).random()
        return when {
            roll <= Constants.DROP_COMMON_PCT   -> ItemRarity.COMMON
            roll <= Constants.DROP_UNCOMMON_PCT -> ItemRarity.UNCOMMON
            roll <= Constants.DROP_RARE_PCT     -> ItemRarity.RARE
            roll <= Constants.DROP_EPIC_PCT     -> ItemRarity.EPIC
            else                                -> ItemRarity.LEGENDARY
        }
    }
}

