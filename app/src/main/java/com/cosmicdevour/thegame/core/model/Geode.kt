package com.cosmicdevour.thegame.core.model

/**
 * Geoda desbloqueada al destruir capas del planeta.
 * El tiempo de apertura lo valida el SERVIDOR, nunca el cliente.
 */
data class Geode(
    val geodeId: String,
    val rarity: ItemRarity,
    /** Epoch timestamp (ms) en que la geoda termina de abrirse — proviene del servidor. */
    val unlockTimeMs: Long,
    val isOpen: Boolean = false
) {
    /** Milisegundos restantes hasta que la geoda pueda abrirse (basado en hora del servidor). */
    fun remainingMs(serverTimeMs: Long): Long =
        (unlockTimeMs - serverTimeMs).coerceAtLeast(0L)

    fun isReady(serverTimeMs: Long): Boolean = remainingMs(serverTimeMs) == 0L
}

