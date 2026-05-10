package com.cosmicdevour.thegame.core

import com.cosmicdevour.thegame.core.model.Laser
import com.cosmicdevour.thegame.core.model.LensType
import com.cosmicdevour.thegame.utils.Constants
import java.math.BigInteger

/**
 * Controla el estado y mejoras del láser orbital.
 * Responsabilidades:
 *  - Calcular el DPS base según nivel y lente equipada.
 *  - Activar/desactivar la sobrecarga (tap hold).
 *  - Aplicar mejoras de inventario.
 */
class LaserSystem {

    /** Devuelve el DPS base según el nivel del láser y el tipo de lente. */
    fun calculateBaseDps(level: Int, lensType: LensType): BigInteger {
        val levelBonus = Constants.BASE_LASER_DPS.multiply(BigInteger.valueOf(level.toLong()))
        val lensMultiplier = lensMultiplierFor(lensType)
        return levelBonus.multiply(BigInteger.valueOf(lensMultiplier.toLong()))
    }

    /** Activa la sobrecarga del láser (tap hold). */
    fun startOvercharge(laser: Laser): Laser = laser.copy(isOvercharging = true)

    /** Desactiva la sobrecarga del láser (tap release). */
    fun stopOvercharge(laser: Laser): Laser = laser.copy(isOvercharging = false)

    /**
     * Aplica la mejora de una lente al láser y recalcula el DPS.
     */
    fun applyLensUpgrade(laser: Laser, newLens: LensType): Laser {
        val newDps = calculateBaseDps(laser.level, newLens)
        return laser.copy(lensType = newLens, baseDps = newDps)
    }

    /**
     * Incrementa el nivel del láser y recalcula el DPS.
     */
    fun levelUp(laser: Laser): Laser {
        val newLevel = laser.level + 1
        val newDps = calculateBaseDps(newLevel, laser.lensType)
        return laser.copy(level = newLevel, baseDps = newDps)
    }

    // ── Privado ─────────────────────────────────────────────────────────────

    private fun lensMultiplierFor(lensType: LensType): Int = when (lensType) {
        LensType.BASIC     -> 1
        LensType.REFRACTOR -> 3
        LensType.PLASMA    -> 8
        LensType.QUANTUM   -> 25
    }
}

