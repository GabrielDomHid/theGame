package com.cosmicdevour.thegame.core.model

import java.math.BigInteger

/** Tipos de mejora que puede contener una lente láser. */
enum class LensType { BASIC, REFRACTOR, PLASMA, QUANTUM }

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
    var isOvercharging: Boolean = false
) {
    /** DPS efectivo teniendo en cuenta la sobrecarga activa. */
    fun effectiveDps(): BigInteger =
        if (isOvercharging)
            baseDps.multiply(BigInteger.valueOf(overchargeMultiplier.toLong()))
        else
            baseDps
}

