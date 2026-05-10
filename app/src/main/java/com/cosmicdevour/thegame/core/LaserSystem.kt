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
    fun calculateBaseDps(level: Int, lensType: LensType): BigInteger =
        Constants.BASE_LASER_DPS
            .multiply(BigInteger.valueOf(level.toLong()))
            .multiply(BigInteger.valueOf(lensType.dpsMultiplier.toLong()))

    /** Activa la sobrecarga del láser (tap hold). */
    fun startOvercharge(laser: Laser): Laser = laser.copy(isOvercharging = true)

    /** Desactiva la sobrecarga del láser (tap release). */
    fun stopOvercharge(laser: Laser): Laser  = laser.copy(isOvercharging = false)

    /**
     * Aplica la mejora de una lente al láser y recalcula el DPS.
     */
    fun applyLensUpgrade(laser: Laser, newLens: LensType): Laser =
        laser.copy(lensType = newLens, baseDps = calculateBaseDps(laser.level, newLens))

    /**
     * Incrementa el nivel del láser y recalcula el DPS.
     */
    fun levelUp(laser: Laser): Laser {
        val newLevel = laser.level + 1
        return laser.copy(level = newLevel, baseDps = calculateBaseDps(newLevel, laser.lensType))
    }

    /**
     * Activa el boost de anuncio recompensado.
     * @param durationMs duración del boost en milisegundos
     */
    fun applyAdBoost(laser: Laser, boostMultiplier: Float, durationMs: Long, nowMs: Long): Laser =
        laser.copy(
            adBoostMultiplier = boostMultiplier,
            adBoostExpiresMs  = nowMs + durationMs
        )

    /**
     * Verifica si el boost de anuncio ha expirado y lo elimina si es necesario.
     */
    fun tickAdBoost(laser: Laser, nowMs: Long): Laser =
        if (laser.adBoostExpiresMs > 0 && nowMs >= laser.adBoostExpiresMs)
            laser.copy(adBoostMultiplier = 1.0f, adBoostExpiresMs = 0L)
        else laser

    /** Devuelve el coste de subir de nivel en monedas cósmicas. */
    fun upgradeCost(laser: Laser): BigInteger = laser.upgradeCost()
}
