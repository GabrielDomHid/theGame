package com.cosmicdevour.thegame.core.model

import java.math.BigInteger

/** Tipos de mejora que puede contener una lente láser. */
enum class LensType(val displayName: String, val dpsMultiplier: Int) {
    BASIC("Básica", 1),
    REFRACTOR("Refractora", 3),
    PLASMA("Plasma", 8),
    QUANTUM("Cuántica", 25)
}

/**
 * El láser orbital del jugador.
 * [baseDps] se expresa en BigInteger para soportar valores astronomicos.
 * [overchargeMultiplier] se aplica solo durante el tap continuo.
 */
data class Laser(
    val level: Int = 1,
    val lensType: LensType = LensType.BASIC,
    val baseDps: BigInteger = BigInteger.valueOf(10),
    val overchargeMultiplier: Float = 2.0f,
    /** Duración máxima de sobrecarga en segundos. */
    val overchargeDurationSec: Float = 5f,
    /** Si está actualmente en modo sobrecarga (tap hold). */
    var isOvercharging: Boolean = false,
    /** Multiplicador adicional de anuncio recompensado (x2 durante 5 min). */
    val adBoostMultiplier: Float = 1.0f,
    val adBoostExpiresMs: Long = 0L
) {
    /** DPS efectivo con sobrecarga y boost de anuncio aplicados. */
    fun effectiveDps(): BigInteger {
        var dps = baseDps
        if (isOvercharging) dps = dps.multiply(BigInteger.valueOf(overchargeMultiplier.toLong()))
        if (adBoostMultiplier > 1f) dps = dps.multiply(BigInteger.valueOf(adBoostMultiplier.toLong()))
        return dps
    }

    /** Coste en monedas para subir al siguiente nivel: 100 * 1.5^level */
    fun upgradeCost(): BigInteger =
        BigInteger.valueOf(100)
            .multiply(BigInteger.valueOf(15).pow(level))
            .divide(BigInteger.TEN.pow(level))
}
