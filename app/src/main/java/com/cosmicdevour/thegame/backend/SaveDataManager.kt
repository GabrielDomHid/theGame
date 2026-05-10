package com.cosmicdevour.thegame.backend

import com.cosmicdevour.thegame.backend.dto.SaveDataDto
import com.cosmicdevour.thegame.core.model.Laser
import com.cosmicdevour.thegame.core.model.LensType
import com.cosmicdevour.thegame.core.model.PlayerData
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import java.math.BigInteger

/**
 * Gestiona la sincronización del progreso con Firestore.
 *
 * Colecciones:
 *  - `SaveData/{uid}`  — datos del jugador (sin premiumGems)
 *  - `Users/{uid}`     — perfil básico (username, fechas)
 *
 * Seguridad:
 *  - [SaveDataDto] no contiene premiumGems (campo solo-servidor).
 *  - Reglas de Firestore deben validar que `premiumGems` no puede ser escrito por el cliente.
 */
class SaveDataManager {

    private val db   = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val uid: String? get() = auth.currentUser?.uid

    // ── GUARDAR ─────────────────────────────────────────────────────────────

    suspend fun saveProgress(data: PlayerData, laser: Laser): Boolean {
        val id = uid ?: return false
        val dto = SaveDataDto(
            username           = data.username,
            cosmicCoins        = data.cosmicCoins.toString(),
            prestigeMultiplier = data.prestigeMultiplier.toString(),
            currentPlanetLevel = data.currentPlanetLevel,
            totalPrestigeCount = data.totalPrestigeCount,
            laserLevel         = laser.level,
            lensType           = laser.lensType.name,
            lastSyncTimestamp  = System.currentTimeMillis()
        )
        return try {
            val payload = mapOf(
                "username"           to dto.username,
                "cosmicCoins"        to dto.cosmicCoins,
                "prestigeMultiplier" to dto.prestigeMultiplier,
                "currentPlanetLevel" to dto.currentPlanetLevel,
                "totalPrestigeCount" to dto.totalPrestigeCount,
                "laserLevel"         to dto.laserLevel,
                "lensType"           to dto.lensType,
                "lastSyncTimestamp"  to dto.lastSyncTimestamp
            )
            db.collection("SaveData").document(id)
                .set(payload, SetOptions.merge())
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }

    // ── CARGAR ──────────────────────────────────────────────────────────────

    /**
     * Carga el progreso desde Firestore.
     * @return Pair(PlayerData, Laser) o null si no existe guardado.
     */
    suspend fun loadProgress(): Pair<PlayerData, Laser>? {
        val id = uid ?: return null
        return try {
            val doc = db.collection("SaveData").document(id).get().await()
            if (!doc.exists()) return null

            val playerData = PlayerData(
                userId             = id,
                username           = doc.getString("username") ?: "Explorador",
                cosmicCoins        = doc.getString("cosmicCoins")
                    ?.let { runCatching { BigInteger(it) }.getOrDefault(BigInteger.ZERO) }
                    ?: BigInteger.ZERO,
                premiumGems        = doc.getLong("premiumGems")?.toInt() ?: 0,
                prestigeMultiplier = doc.getString("prestigeMultiplier")
                    ?.let { runCatching { BigInteger(it) }.getOrDefault(BigInteger.ONE) }
                    ?: BigInteger.ONE,
                currentPlanetLevel = doc.getLong("currentPlanetLevel")?.toInt() ?: 1,
                totalPrestigeCount = doc.getLong("totalPrestigeCount")?.toInt() ?: 0,
                lastSyncTimestamp  = doc.getLong("lastSyncTimestamp") ?: 0L
            )

            val lensType = doc.getString("lensType")
                ?.let { runCatching { LensType.valueOf(it) }.getOrDefault(LensType.BASIC) }
                ?: LensType.BASIC
            val laserLevel = doc.getLong("laserLevel")?.toInt() ?: 1
            val laser = Laser(
                level    = laserLevel,
                lensType = lensType,
                baseDps  = com.cosmicdevour.thegame.core.LaserSystem()
                    .calculateBaseDps(laserLevel, lensType)
            )

            Pair(playerData, laser)
        } catch (e: Exception) {
            null
        }
    }

    // ── PERFIL ───────────────────────────────────────────────────────────────

    /** Crea o actualiza el perfil del usuario en la colección `Users`. */
    suspend fun upsertUserProfile(userId: String, username: String): Boolean {
        return try {
            db.collection("Users").document(userId)
                .set(
                    mapOf(
                        "username"  to username,
                        "last_login" to System.currentTimeMillis()
                    ),
                    SetOptions.merge()
                ).await()
            true
        } catch (e: Exception) {
            false
        }
    }
}
