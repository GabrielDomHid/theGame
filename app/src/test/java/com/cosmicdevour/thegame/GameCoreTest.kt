package com.cosmicdevour.thegame

import com.cosmicdevour.thegame.core.CurrencyManager
import com.cosmicdevour.thegame.core.LaserSystem
import com.cosmicdevour.thegame.core.PlanetSystem
import com.cosmicdevour.thegame.core.PrestigeSystem
import com.cosmicdevour.thegame.core.model.LensType
import com.cosmicdevour.thegame.core.model.PlayerData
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

    private lateinit var planetSystem:   PlanetSystem
    private lateinit var laserSystem:    LaserSystem
    private lateinit var prestigeSystem: PrestigeSystem
    private lateinit var currencyManager: CurrencyManager

    @Before
    fun setUp() {
        planetSystem    = PlanetSystem()
        laserSystem     = LaserSystem()
        prestigeSystem  = PrestigeSystem()
        currencyManager = CurrencyManager()
    }

    // ── PlanetSystem ─────────────────────────────────────────────────────────

    @Test
    fun `planeta generado tiene salud correcta segun prestigio`() {
        val planet0 = planetSystem.generateNextPlanet(0)
        assertEquals(Constants.BASE_PLANET_HEALTH, planet0.totalHealth)

        val planet1 = planetSystem.generateNextPlanet(1)
        val expected = Constants.BASE_PLANET_HEALTH
            .multiply(Constants.PLANET_HEALTH_PRESTIGE_MULTIPLIER)
        assertEquals(expected, planet1.totalHealth)
    }

    @Test
    fun `applyDamage reduce la vida del planeta`() {
        val planet = planetSystem.generateNextPlanet(0)
        val (updated, _) = planetSystem.applyDamage(planet, BigInteger.valueOf(100))
        assertTrue(updated.currentHealth < planet.currentHealth)
    }

    // ── LaserSystem ──────────────────────────────────────────────────────────

    @Test
    fun `DPS aumenta al subir de nivel`() {
        val dps1 = laserSystem.calculateBaseDps(1, LensType.BASIC)
        val dps2 = laserSystem.calculateBaseDps(2, LensType.BASIC)
        assertTrue(dps2 > dps1)
    }

    @Test
    fun `lente plasma da mas DPS que lente basica`() {
        val basic  = laserSystem.calculateBaseDps(1, LensType.BASIC)
        val plasma = laserSystem.calculateBaseDps(1, LensType.PLASMA)
        assertTrue(plasma > basic)
    }

    // ── PrestigeSystem ───────────────────────────────────────────────────────

    @Test
    fun `prestigio resetea monedas y acumula multiplicador`() {
        val data = PlayerData(cosmicCoins = BigInteger.valueOf(9999))
        val result = prestigeSystem.applyPrestige(data)
        assertEquals(BigInteger.ZERO, result.cosmicCoins)
        assertEquals(Constants.PRESTIGE_COIN_MULTIPLIER, result.prestigeMultiplier)
    }

    @Test
    fun `doble prestigio acumula multiplicador x10000`() {
        val data = PlayerData()
        val after1 = prestigeSystem.applyPrestige(data)
        val after2 = prestigeSystem.applyPrestige(after1)
        val expected = Constants.PRESTIGE_COIN_MULTIPLIER.pow(2)
        assertEquals(expected, after2.prestigeMultiplier)
    }

    // ── CurrencyManager ──────────────────────────────────────────────────────

    @Test
    fun `addCoins suma correctamente`() {
        val data   = PlayerData(cosmicCoins = BigInteger.valueOf(500))
        val result = currencyManager.addCoins(data, BigInteger.valueOf(300))
        assertEquals(BigInteger.valueOf(800), result.cosmicCoins)
    }

    @Test
    fun `spendCoins devuelve null si no hay suficiente`() {
        val data   = PlayerData(cosmicCoins = BigInteger.valueOf(10))
        val result = currencyManager.spendCoins(data, BigInteger.valueOf(999))
        assertNull(result)
    }

    // ── BigNumberFormatter ───────────────────────────────────────────────────

    @Test
    fun `formatea millones correctamente`() {
        val result = BigNumberFormatter.format(BigInteger.valueOf(1_500_000))
        assertEquals("1.50M", result)
    }

    @Test
    fun `formatea miles correctamente`() {
        val result = BigNumberFormatter.format(BigInteger.valueOf(2_300))
        assertEquals("2.30K", result)
    }

    @Test
    fun `numeros pequenos no se formatean`() {
        val result = BigNumberFormatter.format(BigInteger.valueOf(999))
        assertEquals("999", result)
    }
}

