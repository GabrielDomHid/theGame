package com.cosmicdevour.thegame.core

import com.cosmicdevour.thegame.core.model.PlayerData
import com.cosmicdevour.thegame.utils.Constants
import java.math.BigInteger

/**
 * Gestiona toda la lógica del sistema de Prestigio.
 * Reglas:
 *  1. Solo se puede hacer prestigio al destruir el NÚCLEO del planeta.
 *  2. El jugador recibe 1 "Semilla Estelar" por prestigio (contabilizada en prestigeLevel).
 *  3. Las Monedas Cósmicas se resetean a 0.
 *  4. El multiplicador de ganancias se acumula: x100 por cada prestigio.
 *  5. El nivel del planeta se incrementa → la vida escala exponencialmente.
 */
class PrestigeSystem {

    /**
     * Ejecuta el prestigio a nivel cliente.
     * El backend debe confirmar que el núcleo fue destruido antes de aceptar esta acción.
     * @return [PlayerData] actualizado con el nuevo multiplicador y el reinicio de monedas.
     */
    fun applyPrestige(currentData: PlayerData): PlayerData {
        val newPrestigeCount   = currentData.totalPrestigeCount + 1
        val newPrestigeLevel   = currentData.currentPlanetLevel + 1
        val newMultiplier      = currentData.prestigeMultiplier
            .multiply(Constants.PRESTIGE_COIN_MULTIPLIER)

        return currentData.copy(
            cosmicCoins        = BigInteger.ZERO,          // resetear monedas
            prestigeMultiplier = newMultiplier,
            currentPlanetLevel = newPrestigeLevel,
            totalPrestigeCount = newPrestigeCount
        )
    }

    /**
     * Aplica el multiplicador de prestigio a las monedas ganadas en un tick.
     */
    fun applyMultiplier(rawCoins: BigInteger, playerData: PlayerData): BigInteger =
        rawCoins.multiply(playerData.prestigeMultiplier)

    /**
     * Comprueba si el jugador puede hacer prestigio (el planeta debe estar destruido).
     */
    fun canPrestige(planetDestroyed: Boolean): Boolean = planetDestroyed
}

