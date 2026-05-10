package com.cosmicdevour.thegame.core

import com.cosmicdevour.thegame.core.model.Planet
import com.cosmicdevour.thegame.core.model.PlanetBiome
import com.cosmicdevour.thegame.core.model.PlanetLayer
import com.cosmicdevour.thegame.core.model.PlayerData
import com.cosmicdevour.thegame.utils.Constants
import java.math.BigInteger

/**
 * Gestiona el ciclo de vida del planeta:
 *  - Aplicar daño capa por capa.
 *  - Detectar destrucción de capas y del planeta completo.
 *  - Generar el siguiente planeta tras el prestigio.
 *
 * No tiene dependencias de Android — es pura Kotlin para facilitar tests unitarios.
 */
class PlanetSystem {

    /**
     * Aplica [damage] al [planet] y devuelve el resultado.
     * @return Pair(planetActualizado, monedas ganadas en el tick)
     */
    fun applyDamage(planet: Planet, damage: BigInteger): Pair<Planet, BigInteger> {
        var coinsEarned = BigInteger.ZERO
        var newHealth = planet.currentHealth - damage
        var layerIndex = planet.currentLayerIndex

        // Detectar paso de capa
        val layerHealth = planet.totalHealth / BigInteger.valueOf(planet.layers.size.toLong())
        val layerThreshold = layerHealth * BigInteger.valueOf(
            (planet.layers.size - layerIndex - 1).toLong()
        )

        if (newHealth <= layerThreshold && layerIndex < planet.layers.size - 1) {
            layerIndex++
            coinsEarned += BigInteger.valueOf(Constants.COINS_PER_LAYER)
        }

        newHealth = newHealth.coerceAtLeast(BigInteger.ZERO)

        return Pair(
            planet.copy(currentHealth = newHealth, currentLayerIndex = layerIndex),
            coinsEarned
        )
    }

    /**
     * Genera el planeta para el siguiente ciclo de prestigio.
     * La vida escala exponencialmente: BASE * MULTIPLIER^prestigeLevel
     */
    fun generateNextPlanet(prestigeLevel: Int): Planet {
        val health = Constants.BASE_PLANET_HEALTH.multiply(
            Constants.PLANET_HEALTH_PRESTIGE_MULTIPLIER.pow(prestigeLevel)
        )
        val biome = PlanetBiome.entries.random()
        return Planet(
            biome = biome,
            prestigeLevel = prestigeLevel,
            totalHealth = health,
            currentHealth = health,
            layers = listOf(PlanetLayer.CRUST, PlanetLayer.MANTLE, PlanetLayer.CORE),
            currentLayerIndex = 0
        )
    }
}

/** Extiende BigInteger con coerceAtLeast para legibilidad. */
private fun BigInteger.coerceAtLeast(min: BigInteger): BigInteger =
    if (this >= min) this else min

