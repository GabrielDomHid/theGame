package com.cosmicdevour.thegame

import com.cosmicdevour.thegame.core.*
import com.cosmicdevour.thegame.core.model.*
import com.cosmicdevour.thegame.utils.BigNumberFormatter
import com.cosmicdevour.thegame.utils.Constants
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.math.BigInteger

/**
 * Tests unitarios para los sistemas core del juego.
 * Ejecutar con: ./gradlew test
 */
class GameCoreTest {

    private lateinit var planetSystem:    PlanetSystem
    private lateinit var laserSystem:     LaserSystem
    private lateinit var prestigeSystem:  PrestigeSystem
    private lateinit var currencyManager: CurrencyManager

    @Before
    fun setUp() {
        planetSystem    = PlanetSystem()
        laserSystem     = LaserSystem()
        prestigeSystem  = PrestigeSystem()
        currencyManager = CurrencyManager()
    }

    // ── PlanetSystem ─────────────────────────────────────────────────────────

    @Test fun `planeta prestigio 0 tiene salud base`() {
        val p = planetSystem.generateNextPlanet(0)
        assertEquals(Constants.BASE_PLANET_HEALTH, p.totalHealth)
    }

    @Test fun `planeta prestigio 1 tiene salud x10`() {
        val p = planetSystem.generateNextPlanet(1)
        assertEquals(Constants.BASE_PLANET_HEALTH.multiply(BigInteger.TEN), p.totalHealth)
    }

    @Test fun `applyDamage reduce salud`() {
        val p = planetSystem.generateNextPlanet(0)
        val (updated, _, _) = planetSystem.applyDamage(p, BigInteger.valueOf(100))
        assertTrue(updated.currentHealth < p.totalHealth)
    }

    @Test fun `applyDamage avanza de capa al cruzar umbral`() {
        val p = planetSystem.generateNextPlanet(0)
        // Destruir la corteza completa: reducir a 2/3 de la salud total
        val dmg = p.healthPerLayer + BigInteger.TEN
        val (updated, coins, layer) = planetSystem.applyDamage(p, dmg)
        assertEquals(PlanetLayer.CRUST, layer)
        assertEquals(1, updated.currentLayerIndex)
        assertEquals(BigInteger.valueOf(Constants.COINS_PER_LAYER), coins)
    }

    @Test fun `applyDamage no produce salud negativa`() {
        val p = planetSystem.generateNextPlanet(0)
        val (updated, _, _) = planetSystem.applyDamage(p, p.totalHealth * BigInteger.TEN)
        assertTrue(updated.currentHealth >= BigInteger.ZERO)
    }

    @Test fun `calculateOfflineDamage se limita a MAX_OFFLINE_SECONDS`() {
        val dps = BigInteger.valueOf(100)
        val excesivo = Constants.MAX_OFFLINE_SECONDS * 2
        val result = planetSystem.calculateOfflineDamage(dps, excesivo)
        val expected = dps.multiply(BigInteger.valueOf(Constants.MAX_OFFLINE_SECONDS))
            .divide(BigInteger.TWO)
        assertEquals(expected, result)
    }

    // ── LaserSystem ──────────────────────────────────────────────────────────

    @Test fun `DPS aumenta al subir de nivel`() {
        val dps1 = laserSystem.calculateBaseDps(1, LensType.BASIC)
        val dps2 = laserSystem.calculateBaseDps(2, LensType.BASIC)
        assertTrue(dps2 > dps1)
    }

    @Test fun `lente plasma da mas DPS que basica`() {
        val basic  = laserSystem.calculateBaseDps(1, LensType.BASIC)
        val plasma = laserSystem.calculateBaseDps(1, LensType.PLASMA)
        assertTrue(plasma > basic)
    }

    @Test fun `levelUp incrementa nivel y DPS`() {
        val laser = Laser(level = 1, lensType = LensType.BASIC,
            baseDps = laserSystem.calculateBaseDps(1, LensType.BASIC))
        val upgraded = laserSystem.levelUp(laser)
        assertEquals(2, upgraded.level)
        assertTrue(upgraded.baseDps > laser.baseDps)
    }

    @Test fun `adBoost expira correctamente`() {
        val laser = Laser()
        val nowMs = System.currentTimeMillis()
        val boosted = laserSystem.applyAdBoost(laser, 2f, 5_000L, nowMs)
        val expired = laserSystem.tickAdBoost(boosted, nowMs + 6_000L)
        assertEquals(1.0f, expired.adBoostMultiplier)
        assertEquals(0L,   expired.adBoostExpiresMs)
    }

    // ── PrestigeSystem ───────────────────────────────────────────────────────

    @Test fun `prestigio resetea monedas y acumula x100`() {
        val data = PlayerData(cosmicCoins = BigInteger.valueOf(9999))
        val result = prestigeSystem.applyPrestige(data)
        assertEquals(BigInteger.ZERO, result.cosmicCoins)
        assertEquals(Constants.PRESTIGE_COIN_MULTIPLIER, result.prestigeMultiplier)
    }

    @Test fun `doble prestigio acumula x10000`() {
        val data   = PlayerData()
        val after2 = prestigeSystem.applyPrestige(prestigeSystem.applyPrestige(data))
        assertEquals(Constants.PRESTIGE_COIN_MULTIPLIER.pow(2), after2.prestigeMultiplier)
    }

    @Test fun `applyMultiplier multiplica correctamente`() {
        val data = PlayerData(prestigeMultiplier = BigInteger.valueOf(100))
        val result = prestigeSystem.applyMultiplier(BigInteger.valueOf(5), data)
        assertEquals(BigInteger.valueOf(500), result)
    }

    // ── CurrencyManager ──────────────────────────────────────────────────────

    @Test fun `addCoins suma correctamente`() {
        val data = PlayerData(cosmicCoins = BigInteger.valueOf(500))
        assertEquals(BigInteger.valueOf(800),
            currencyManager.addCoins(data, BigInteger.valueOf(300)).cosmicCoins)
    }

    @Test fun `spendCoins devuelve null si no hay suficiente`() {
        val data = PlayerData(cosmicCoins = BigInteger.valueOf(10))
        assertNull(currencyManager.spendCoins(data, BigInteger.valueOf(999)))
    }

    @Test fun `spendCoins resta correctamente`() {
        val data = PlayerData(cosmicCoins = BigInteger.valueOf(1000))
        val result = currencyManager.spendCoins(data, BigInteger.valueOf(400))
        assertNotNull(result)
        assertEquals(BigInteger.valueOf(600), result!!.cosmicCoins)
    }

    // ── BigNumberFormatter ───────────────────────────────────────────────────

    @Test fun `formatea millones`()  = assertEquals("1.50M",  BigNumberFormatter.format(BigInteger.valueOf(1_500_000)))
    @Test fun `formatea miles`()     = assertEquals("2.30K",  BigNumberFormatter.format(BigInteger.valueOf(2_300)))
    @Test fun `no formatea menores`()= assertEquals("999",    BigNumberFormatter.format(BigInteger.valueOf(999)))
    @Test fun `formatea billones`()  = assertEquals("1.00B",  BigNumberFormatter.format(BigInteger.valueOf(1_000_000_000)))
}

private val BigInteger.Companion.TWO get() = BigInteger.valueOf(2)
