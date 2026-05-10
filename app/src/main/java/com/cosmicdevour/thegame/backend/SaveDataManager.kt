package com.cosmicdevour.thegame.backend

import com.cosmicdevour.thegame.core.model.PlayerData
import com.cosmicdevour.thegame.utils.Constants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import java.math.BigInteger

/**
 * Gestiona la sincronización del progreso del jugador con Firestore.
 *
 * Reglas de seguridad:
 *  - [premiumGems] NUNCA se escribe desde el cliente. Es campo de solo lectura desde la app.
 *  - El servidor valida las transacciones de gemas vía Cloud Functions.
 *  - Los datos se guardan periódicamente y al salir de la app.
 */
class SaveDataManager {

    private val db   = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val uid: String? get() = auth.currentUser?.uid

    // ── GUARDAR ─────────────────────────────────────────────────────────────

    /**
     * Guarda el progreso actual en Firestore.
     * [premiumGems] NO se incluye — solo el servidor los modifica.
     */
    suspend fun saveProgress(data: PlayerData): Boolean {
        val id = uid ?: return false
        val payload = mapOf(
            "username"           to data.username,
            "cosmicCoins"        to data.cosmicCoins.toString(),   // BigInteger → String
            "prestigeMultiplier" to data.prestigeMultiplier.toString(),
            "currentPlanetLevel" to data.currentPlanetLevel,
            "totalPrestigeCount" to data.totalPrestigeCount,
            "lastSyncTimestamp"  to System.currentTimeMillis()
            // ¡NO se escribe premiumGems aquí!
        )
        return try {
            db.collection("SaveData").document(id)
                .set(payload, SetOptions.merge())
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }

    // ── CARGAR ──────────────────────────────────────────────────────────────

    /** Carga el progreso desde Firestore. Devuelve null si no existe. */
    suspend fun loadProgress(): PlayerData? {
        val id = uid ?: return null
        return try {
            val doc = db.collection("SaveData").document(id).get().await()
            if (!doc.exists()) return null

            PlayerData(
                userId             = id,
                username           = doc.getString("username") ?: "Explorador",
                cosmicCoins        = doc.getString("cosmicCoins")
                    ?.let { BigInteger(it) } ?: BigInteger.ZERO,
                premiumGems        = doc.getLong("premiumGems")?.toInt() ?: 0,
                prestigeMultiplier = doc.getString("prestigeMultiplier")
                    ?.let { BigInteger(it) } ?: BigInteger.ONE,
                currentPlanetLevel = doc.getLong("currentPlanetLevel")?.toInt() ?: 1,
                totalPrestigeCount = doc.getLong("totalPrestigeCount")?.toInt() ?: 0,
                lastSyncTimestamp  = doc.getLong("lastSyncTimestamp") ?: 0L
            )
        } catch (e: Exception) {
            null
        }
    }
}

