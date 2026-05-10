package com.cosmicdevour.thegame.core

import com.cosmicdevour.thegame.core.model.*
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
     * Aplica [damage] al planeta capa por capa.
     * @return Triple(planetActualizado, monedasGanadas, capaDestruida?)
     */
    fun applyDamage(
        planet: Planet,
        damage: BigInteger
    ): Triple<Planet, BigInteger, PlanetLayer?> {
        if (planet.isDestroyed) return Triple(planet, BigInteger.ZERO, null)

        var newHealth = (planet.currentHealth - damage).coerceAtLeast(BigInteger.ZERO)
        var layerIndex = planet.currentLayerIndex
        var destroyedLayer: PlanetLayer? = null
        var coinsEarned = BigInteger.ZERO

        // Detectar si cruzamos el umbral de la capa actual
        val layerEnd = planet.currentLayerEndHealth
        if (newHealth <= layerEnd && layerIndex < planet.layers.size - 1) {
            destroyedLayer = planet.layers[layerIndex]
            layerIndex++
            coinsEarned = BigInteger.valueOf(Constants.COINS_PER_LAYER)
        }

        return Triple(
            planet.copy(currentHealth = newHealth, currentLayerIndex = layerIndex),
            coinsEarned,
            destroyedLayer
        )
    }

    /**
     * Genera el planeta para el siguiente ciclo.
     * Salud: BASE * MULTIPLIER ^ prestigeLevel
     */
    fun generateNextPlanet(prestigeLevel: Int): Planet {
        val health = Constants.BASE_PLANET_HEALTH.multiply(
            Constants.PLANET_HEALTH_PRESTIGE_MULTIPLIER.pow(prestigeLevel)
        )
        return Planet(
            biome            = PlanetBiome.entries.random(),
            prestigeLevel    = prestigeLevel,
            totalHealth      = health,
            currentHealth    = health,
            layers           = listOf(PlanetLayer.CRUST, PlanetLayer.MANTLE, PlanetLayer.CORE),
            currentLayerIndex = 0
        )
    }

    /**
     * Calcula el progreso offline: daño acumulado durante [offlineSeconds] segundos.
     * Se limita a un máximo de [Constants.MAX_OFFLINE_SECONDS] para evitar abusos.
     */
    fun calculateOfflineDamage(dps: BigInteger, offlineSeconds: Long): BigInteger {
        val cappedSeconds = offlineSeconds.coerceAtMost(Constants.MAX_OFFLINE_SECONDS)
        // El juego solo aplica el 50% del DPS en offline (incentivo a estar activo)
        return dps.multiply(BigInteger.valueOf(cappedSeconds)).divide(BigInteger.TWO)
    }
}

/** Extiende BigInteger con coerceAtLeast para legibilidad. */
private fun BigInteger.coerceAtLeast(min: BigInteger): BigInteger =
    if (this >= min) this else min

private val BigInteger.Companion.TWO get() = BigInteger.valueOf(2)
