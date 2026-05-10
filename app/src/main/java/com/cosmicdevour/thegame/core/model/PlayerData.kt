package com.cosmicdevour.thegame.core.model

import java.math.BigInteger

/**
 * Representa los datos persistentes del jugador.
 * Esta clase es la "fuente de verdad" local. Se sincroniza con el backend
 * periódicamente. NUNCA se calcula moneda premium en el cliente.
 */
data class PlayerData(
    val userId: String = "",
    val username: String = "Explorador",
    val cosmicCoins: BigInteger = BigInteger.ZERO,
    /** Las gemas SOLO se modifican vía Cloud Function — nunca localmente. */
    val premiumGems: Int = 0,
    val prestigeLevel: Int = 0,
    /** Multiplicador acumulado de prestigios (x100 por cada prestigio). */
    val prestigeMultiplier: BigInteger = BigInteger.ONE,
    val currentPlanetLevel: Int = 1,
    val totalPrestigeCount: Int = 0,
    val lastSyncTimestamp: Long = 0L
)

