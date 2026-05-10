package com.cosmicdevour.thegame.backend.dto

/**
 * DTO de guardado que se envía a Firestore.
 * Separar el modelo de dominio (PlayerData) del modelo de transporte
 * evita acoplar Firestore al core del juego.
 */
data class SaveDataDto(
    val username:           String = "",
    val cosmicCoins:        String = "0",          // BigInteger como String
    val prestigeMultiplier: String = "1",          // BigInteger como String
    val currentPlanetLevel: Int    = 1,
    val totalPrestigeCount: Int    = 0,
    val laserLevel:         Int    = 1,
    val lensType:           String = "BASIC",
    val lastSyncTimestamp:  Long   = 0L
    // ⚠️ premiumGems NO está — solo se lee, nunca se escribe desde el cliente
)

