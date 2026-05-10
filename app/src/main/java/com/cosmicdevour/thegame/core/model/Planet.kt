package com.cosmicdevour.thegame.core.model

import java.math.BigInteger

/** Capas de un planeta en orden de destrucción. */
enum class PlanetLayer(val displayName: String, val colorHex: String) {
    CRUST("Corteza",  "#CD853F"),
    MANTLE("Manto",   "#FF4500"),
    CORE("Núcleo",    "#FFD700")
}

/** Bioma visual del planeta — define paleta de colores y partículas. */
enum class PlanetBiome(val displayName: String) {
    VOLCANIC("Volcánico"), ICY("Glacial"), DESERT("Desértico"),
    OCEANIC("Oceánico"),   CRYSTAL("Cristalino"), SHADOW("Sombra"), NEON("Neón")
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
    val layers: List<PlanetLayer> = listOf(PlanetLayer.CRUST, PlanetLayer.MANTLE, PlanetLayer.CORE),
    var currentLayerIndex: Int = 0
) {
    val currentLayer: PlanetLayer get() = layers[currentLayerIndex]
    val isDestroyed: Boolean get() = currentHealth <= BigInteger.ZERO

    /** Salud máxima de cada capa (reparto equitativo). */
    val healthPerLayer: BigInteger get() = totalHealth / BigInteger.valueOf(layers.size.toLong())

    /** Umbral de salud al que empieza la capa actual. */
    val currentLayerStartHealth: BigInteger
        get() = healthPerLayer * BigInteger.valueOf((layers.size - currentLayerIndex).toLong())

    /** Umbral de salud donde termina la capa actual (se pasa a la siguiente). */
    val currentLayerEndHealth: BigInteger
        get() = healthPerLayer * BigInteger.valueOf((layers.size - currentLayerIndex - 1).toLong())

    /** Porcentaje de vida de la capa actual (0.0–1.0). */
    fun layerHealthPercent(): Float {
        val start = currentLayerStartHealth
        val end   = currentLayerEndHealth
        val range = (start - end).toFloat().coerceAtLeast(1f)
        val remaining = (currentHealth - end).toFloat().coerceAtLeast(0f)
        return (remaining / range).coerceIn(0f, 1f)
    }

    /** Porcentaje de vida total del planeta (0.0–1.0). */
    fun totalHealthPercent(): Float =
        (currentHealth.toFloat() / totalHealth.toFloat()).coerceIn(0f, 1f)
}
