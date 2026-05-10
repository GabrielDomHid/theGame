package com.cosmicdevour.thegame.core.model

import java.math.BigInteger

/** Capas de un planeta en orden de destrucción. */
enum class PlanetLayer { CRUST, MANTLE, CORE }

/** Bioma visual del planeta — define paleta de colores y partículas. */
enum class PlanetBiome {
    VOLCANIC, ICY, DESERT, OCEANIC, CRYSTAL, SHADOW, NEON
}

/**
 * Estado del planeta activo.
 * [totalHealth] crece exponencialmente con el [prestigeLevel]:
 *   totalHealth = BASE_HEALTH * 10^prestigeLevel
 */
data class Planet(
    val biome: PlanetBiome = PlanetBiome.VOLCANIC,
    val prestigeLevel: Int = 0,
    val totalHealth: BigInteger = BigInteger.valueOf(1_000),
    var currentHealth: BigInteger = BigInteger.valueOf(1_000),
    val layers: List<PlanetLayer> = listOf(
        PlanetLayer.CRUST,
        PlanetLayer.MANTLE,
        PlanetLayer.CORE
    ),
    var currentLayerIndex: Int = 0
) {
    val currentLayer: PlanetLayer get() = layers[currentLayerIndex]
    val isDestroyed: Boolean get() = currentHealth <= BigInteger.ZERO

    /** Devuelve el porcentaje de vida de la capa actual (0.0 – 1.0). */
    fun healthPercent(): Float {
        val layerHealth = totalHealth / BigInteger.valueOf(layers.size.toLong())
        val healthInLayer = currentHealth - layerHealth * BigInteger.valueOf(
            (layers.size - currentLayerIndex - 1).toLong()
        )
        return (healthInLayer.toFloat() / layerHealth.toFloat()).coerceIn(0f, 1f)
    }
}

