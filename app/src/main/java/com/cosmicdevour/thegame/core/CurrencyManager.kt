package com.cosmicdevour.thegame.core

import com.cosmicdevour.thegame.core.model.PlayerData
import java.math.BigInteger

/**
 * Gestor de la economía local (Monedas Cósmicas).
 * --- REGLA DE ORO ---
 * Las gemas premium NUNCA se suman / restan aquí.
 * Cualquier operación con gemas debe ir al backend vía [CloudFunctionManager].
 */
class CurrencyManager {

    /**
     * Añade [amount] monedas cósmicas al state del jugador.
     * El multiplicador de prestigio ya debe haber sido aplicado antes de llamar aquí.
     */
    fun addCoins(data: PlayerData, amount: BigInteger): PlayerData =
        data.copy(cosmicCoins = data.cosmicCoins + amount)

    /**
     * Intenta gastar [amount] monedas. Devuelve null si no hay suficientes.
     */
    fun spendCoins(data: PlayerData, amount: BigInteger): PlayerData? {
        if (data.cosmicCoins < amount) return null
        return data.copy(cosmicCoins = data.cosmicCoins - amount)
    }

    /** Devuelve true si el jugador puede permitirse [amount] monedas. */
    fun canAfford(data: PlayerData, amount: BigInteger): Boolean =
        data.cosmicCoins >= amount
}

