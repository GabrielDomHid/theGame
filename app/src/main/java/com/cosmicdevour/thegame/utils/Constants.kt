package com.cosmicdevour.thegame.utils

import java.math.BigInteger

/**
 * Constantes globales del juego. Centralizar aquí evita "números mágicos"
 * dispersos por el código.
 */
object Constants {

    // ── Monedas / Economía ────────────────────────────────────────────────
    const val COINS_PER_LAYER = 500L
    const val COINS_PER_PLANET_DESTROY = 5_000L

    // ── Planeta ───────────────────────────────────────────────────────────
    val BASE_PLANET_HEALTH: BigInteger = BigInteger.valueOf(1_000)
    /** Multiplicador de vida por cada nivel de prestigio. */
    val PLANET_HEALTH_PRESTIGE_MULTIPLIER: BigInteger = BigInteger.valueOf(10)

    // ── Progreso Offline ──────────────────────────────────────────────────
    /** Máximo de segundos offline que se recompensan (12 horas). */
    const val MAX_OFFLINE_SECONDS = 12L * 3_600L

    // ── Láser ─────────────────────────────────────────────────────────────
    val BASE_LASER_DPS: BigInteger = BigInteger.valueOf(10)
    const val OVERCHARGE_MULTIPLIER = 2.0f
    const val OVERCHARGE_DURATION_SEC = 5f

    // ── Prestigio ─────────────────────────────────────────────────────────
    /** Multiplicador de ganancias que se acumula en cada prestigio. */
    val PRESTIGE_COIN_MULTIPLIER: BigInteger = BigInteger.valueOf(100)

    // ── Gacha / Geodas ────────────────────────────────────────────────────
    const val GEODE_UNLOCK_DURATION_MS = 3 * 60 * 60 * 1_000L   // 3 horas
    const val GEODE_SKIP_COST_GEMS = 10                           // gemas por salto

    // ── Probabilidades de rareza (en porcentaje acumulado) ───────────────
    const val DROP_COMMON_PCT    = 60
    const val DROP_UNCOMMON_PCT  = 85
    const val DROP_RARE_PCT      = 95
    const val DROP_EPIC_PCT      = 99
    // LEGENDARY: 1%

    // ── Sincronización Backend ────────────────────────────────────────────
    const val SYNC_INTERVAL_MS      = 60_000L   // cada 60 segundos
    const val SERVER_TIME_CACHE_MS  = 30_000L   // revalidar hora servidor cada 30 s

    // ── Monetización ──────────────────────────────────────────────────────
    const val AD_BOOST_MULTIPLIER       = 2.0f
    const val AD_BOOST_DURATION_MS      = 5L * 60L * 1_000L   // 5 minutos en ms
    const val SKU_GEMS_SMALL            = "gems_100"
    const val SKU_GEMS_MEDIUM           = "gems_500"
    const val SKU_GEMS_LARGE            = "gems_2000"
    const val SKU_NO_ADS                = "remove_ads"

    // ── Game Loop ──────────────────────────────────────────────────────────
    const val TICK_INTERVAL_MS = 100L  // 10 ticks/s
}
