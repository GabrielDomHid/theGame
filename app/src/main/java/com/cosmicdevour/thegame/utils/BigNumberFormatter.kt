package com.cosmicdevour.thegame.utils

import java.math.BigInteger

/**
 * Formatea BigInteger en notación abreviada para la UI.
 * Ejemplo: 1_500_000 → "1.50M", 2_300_000_000 → "2.30B"
 */
object BigNumberFormatter {

    private val SUFFIXES = listOf(
        BigInteger.TEN.pow(63) to "Vg",
        BigInteger.TEN.pow(60) to "Nv",
        BigInteger.TEN.pow(57) to "Oc",
        BigInteger.TEN.pow(54) to "Sp",
        BigInteger.TEN.pow(51) to "Sx",
        BigInteger.TEN.pow(48) to "Qt",
        BigInteger.TEN.pow(45) to "Qd",
        BigInteger.TEN.pow(42) to "Td",
        BigInteger.TEN.pow(39) to "Dd",
        BigInteger.TEN.pow(36) to "Ud",
        BigInteger.TEN.pow(33) to "Dc",
        BigInteger.TEN.pow(30) to "No",
        BigInteger.TEN.pow(27) to "Oc",
        BigInteger.TEN.pow(24) to "Sp",
        BigInteger.TEN.pow(21) to "Sx",
        BigInteger.TEN.pow(18) to "Qi",
        BigInteger.TEN.pow(15) to "Qa",
        BigInteger.TEN.pow(12) to "T",
        BigInteger.TEN.pow(9)  to "B",
        BigInteger.TEN.pow(6)  to "M",
        BigInteger.TEN.pow(3)  to "K"
    )

    fun format(value: BigInteger): String {
        if (value < BigInteger.valueOf(1_000)) return value.toString()
        for ((threshold, suffix) in SUFFIXES) {
            if (value >= threshold) {
                val divided = value.toBigDecimal().divide(threshold.toBigDecimal())
                return "%.2f%s".format(divided.toDouble(), suffix)
            }
        }
        return value.toString()
    }
}

