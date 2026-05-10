package com.cosmicdevour.thegame.core.model

/** Rareza de los ítems obtenidos en geodas. */
enum class ItemRarity { COMMON, UNCOMMON, RARE, EPIC, LEGENDARY }

/** Tipo de contenido al abrir una geoda. */
enum class ItemType { LENS, DRONE, MULTIPLIER, COINS_BONUS }

/**
 * Representa un ítem del inventario del jugador.
 * Los drones aumentan el DPS pasivo.
 * Las lentes mejoran el tipo del láser.
 * Los multiplicadores amplían las ganancias.
 */
data class InventoryItem(
    val itemId: String,
    val itemType: ItemType,
    val rarity: ItemRarity,
    val quantity: Int = 1,
    /** Nombre legible para la UI. */
    val displayName: String,
    /** Valor numérico de la mejora (ej. multiplicador x1.5 → 1.5). */
    val value: Double = 1.0
)

