package com.cosmicdevour.thegame.security

import com.cosmicdevour.thegame.core.model.PlayerData
import java.math.BigInteger

/**
 * Validaciones básicas de anti-cheat en el lado cliente.
 * Estas comprobaciones son una primera línea de defensa; la validación
 * definitiva siempre ocurre en el servidor (Cloud Functions).
 *
 * Objetivo: detectar valores imposibles ANTES de enviarlos al backend
 * para evitar Firestore writes con datos corruptos.
 */
object AntiCheatValidator {

    /** DPS máximo razonable por nivel — si se supera, algo está mal. */
    private val MAX_REASONABLE_DPS: BigInteger = BigInteger.TEN.pow(50)

    /** Monedas máximas que se pueden ganar en un solo tick (100 ms). */
    private val MAX_COINS_PER_TICK: BigInteger = BigInteger.TEN.pow(30)

    /**
     * Verifica que los datos del jugador no contengan valores imposibles.
     * @return Lista de violaciones detectadas (vacía si todo está bien).
     */
    fun validatePlayerData(data: PlayerData): List<String> {
        val violations = mutableListOf<String>()

        if (data.cosmicCoins < BigInteger.ZERO)
            violations += "cosmicCoins negativo: ${data.cosmicCoins}"

        if (data.premiumGems < 0)
            violations += "premiumGems negativo: ${data.premiumGems}"

        if (data.prestigeMultiplier < BigInteger.ONE)
            violations += "prestigeMultiplier inválido: ${data.prestigeMultiplier}"

        if (data.currentPlanetLevel < 1)
            violations += "planetLevel inválido: ${data.currentPlanetLevel}"

        return violations
    }

    /**
     * Valida que el daño producido en un tick sea razonable.
     */
    fun validateDamagePerTick(damage: BigInteger): Boolean =
        damage > BigInteger.ZERO && damage < MAX_COINS_PER_TICK

    /**
     * Valida que el DPS del láser sea lógico para el nivel dado.
     */
    fun validateLaserDps(dps: BigInteger, laserLevel: Int): Boolean {
        // DPS máximo teórico para ese nivel
        val maxDps = BigInteger.TEN.pow(laserLevel + 3)
        return dps > BigInteger.ZERO && dps <= maxDps.min(MAX_REASONABLE_DPS)
    }
}

