package com.cosmicdevour.thegame.core

import com.cosmicdevour.thegame.core.model.PlayerData
import com.cosmicdevour.thegame.utils.Constants
import java.math.BigInteger

/**
 * Sistema de Prestigio — Reglas:
 * 1. Solo se puede hacer prestigio cuando el planeta está destruido.
 * 2. Cada prestigio otorga 1 Semilla Estelar (totalPrestigeCount++).
 * 3. El multiplicador de ganancias se acumula: ×100 por cada prestigio.
 * 4. Las Monedas Cósmicas se resetean a 0.
 * 5. El nivel del planeta sube → vida escala 10× por nivel.
 * 6. El nivel y lente del láser se CONSERVAN (no se pierden mejoras).
 */
class PrestigeSystem {

    /**
     * Aplica el prestigio y devuelve el nuevo [PlayerData].
     * El backend debe confirmar antes de llamar esto (CloudFunctionManager.confirmPrestige).
     */
    fun applyPrestige(currentData: PlayerData): PlayerData {
        val newPrestigeCount   = currentData.totalPrestigeCount + 1
        val newPlanetLevel     = currentData.currentPlanetLevel + 1
        val newMultiplier      = currentData.prestigeMultiplier
            .multiply(Constants.PRESTIGE_COIN_MULTIPLIER)

        return currentData.copy(
            cosmicCoins        = BigInteger.ZERO,
            prestigeMultiplier = newMultiplier,
            currentPlanetLevel = newPlanetLevel,
            totalPrestigeCount = newPrestigeCount
        )
    }

    /**
     * Aplica el multiplicador de prestigio a las monedas brutas ganadas en un tick.
     */
    fun applyMultiplier(rawCoins: BigInteger, playerData: PlayerData): BigInteger =
        rawCoins.multiply(playerData.prestigeMultiplier)

    /** Comprueba si el jugador puede hacer prestigio. */
    fun canPrestige(planetDestroyed: Boolean): Boolean = planetDestroyed

    /**
     * Proyección de cuántas monedas se ganarán por tick después del siguiente prestigio.
     * Útil para mostrar en el diálogo de confirmación.
     */
    fun projectedCoinMultiplier(currentData: PlayerData): BigInteger =
        currentData.prestigeMultiplier.multiply(Constants.PRESTIGE_COIN_MULTIPLIER)

    /**
     * Calcula la vida del planeta para el siguiente nivel de prestigio.
     */
    fun nextPlanetHealth(currentData: PlayerData): BigInteger =
        Constants.BASE_PLANET_HEALTH.multiply(
            Constants.PLANET_HEALTH_PRESTIGE_MULTIPLIER
                .pow(currentData.currentPlanetLevel + 1)
        )
}
