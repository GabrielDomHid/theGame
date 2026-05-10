package com.cosmicdevour.thegame.core

import com.cosmicdevour.thegame.core.model.*
import com.cosmicdevour.thegame.utils.Constants
import kotlinx.coroutines.*
import java.math.BigInteger

/**
 * Orquestador central del juego (Game Loop).
 * Corre un ticker cada [Constants.TICK_INTERVAL_MS] ms.
 * La UI observa [onStateChanged] para actualizarse.
 */
class GameEngine(
    private val planetSystem:    PlanetSystem    = PlanetSystem(),
    private val laserSystem:     LaserSystem     = LaserSystem(),
    private val prestigeSystem:  PrestigeSystem  = PrestigeSystem(),
    private val currencyManager: CurrencyManager = CurrencyManager()
) {
    // ── Estado ──────────────────────────────────────────────────────────────
    var playerData: PlayerData = PlayerData()
        private set
    var planet: Planet = planetSystem.generateNextPlanet(0)
        private set
    var laser: Laser = Laser()
        private set

    // ── Callbacks para la UI/ViewModel ───────────────────────────────────────
    var onStateChanged:      ((PlayerData, Planet, Laser) -> Unit)? = null
    var onPlanetDestroyed:   (() -> Unit)?                          = null
    var onLayerDestroyed:    ((layer: PlanetLayer) -> Unit)?        = null
    var onOfflineProgress:   ((seconds: Long, coinsEarned: BigInteger) -> Unit)? = null

    // ── Coroutine ────────────────────────────────────────────────────────────
    private val engineScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var tickJob: Job? = null

    // ── Control ──────────────────────────────────────────────────────────────

    fun start() {
        if (tickJob?.isActive == true) return
        tickJob = engineScope.launch {
            while (isActive) {
                delay(Constants.TICK_INTERVAL_MS)
                tick()
            }
        }
    }

    fun pause() {
        tickJob?.cancel()
        tickJob = null
        // Guardar timestamp para calcular progreso offline al volver
        playerData = playerData.copy(lastSyncTimestamp = System.currentTimeMillis())
    }

    fun loadState(data: PlayerData, savedPlanet: Planet, savedLaser: Laser) {
        playerData = data
        planet     = savedPlanet
        laser      = savedLaser
        applyOfflineProgress()
        notifyState()
    }

    // ── Acciones del jugador ─────────────────────────────────────────────────

    fun onTouchDown() { laser = laserSystem.startOvercharge(laser) }
    fun onTouchUp()   { laser = laserSystem.stopOvercharge(laser) }

    /** Intenta subir el nivel del láser. Devuelve true si tuvo éxito. */
    fun upgradeLaser(): Boolean {
        val cost = laserSystem.upgradeCost(laser)
        val updated = currencyManager.spendCoins(playerData, cost) ?: return false
        playerData = updated
        laser = laserSystem.levelUp(laser)
        notifyState()
        return true
    }

    fun performPrestige() {
        if (!prestigeSystem.canPrestige(planet.isDestroyed)) return
        playerData = prestigeSystem.applyPrestige(playerData)
        planet     = planetSystem.generateNextPlanet(playerData.currentPlanetLevel)
        notifyState()
    }

    /** Aplica el boost de anuncio recompensado al láser. */
    fun applyAdBoost() {
        laser = laserSystem.applyAdBoost(
            laser,
            boostMultiplier = Constants.AD_BOOST_MULTIPLIER,
            durationMs      = Constants.AD_BOOST_DURATION_MS,
            nowMs           = System.currentTimeMillis()
        )
        notifyState()
    }

    // ── Tick interno ─────────────────────────────────────────────────────────

    private fun tick() {
        if (planet.isDestroyed) return

        val nowMs = System.currentTimeMillis()

        // Expirar boost de anuncio si procede
        laser = laserSystem.tickAdBoost(laser, nowMs)

        // Calcular daño proporcional al intervalo del tick
        val damageThisTick = laser.effectiveDps()
            .multiply(BigInteger.valueOf(Constants.TICK_INTERVAL_MS))
            .divide(BigInteger.valueOf(1_000))
            .coerceAtLeast(BigInteger.ONE)

        val (newPlanet, rawCoins, destroyedLayer) = planetSystem.applyDamage(planet, damageThisTick)
        planet = newPlanet

        val earned = prestigeSystem.applyMultiplier(rawCoins, playerData)
        if (earned > BigInteger.ZERO) playerData = currencyManager.addCoins(playerData, earned)

        if (destroyedLayer != null) onLayerDestroyed?.invoke(destroyedLayer)

        if (planet.isDestroyed) {
            val bonus = prestigeSystem.applyMultiplier(
                BigInteger.valueOf(Constants.COINS_PER_PLANET_DESTROY), playerData
            )
            playerData = currencyManager.addCoins(playerData, bonus)
            onPlanetDestroyed?.invoke()
        }

        notifyState()
    }

    // ── Progreso offline ─────────────────────────────────────────────────────

    private fun applyOfflineProgress() {
        val lastSync = playerData.lastSyncTimestamp
        if (lastSync == 0L) return
        val offlineSec = (System.currentTimeMillis() - lastSync) / 1_000L
        if (offlineSec < 10) return  // menos de 10 s → no aplica

        val offlineDmg   = planetSystem.calculateOfflineDamage(laser.effectiveDps(), offlineSec)
        val (newPlanet, rawCoins, _) = planetSystem.applyDamage(planet, offlineDmg)
        planet           = newPlanet
        val earned       = prestigeSystem.applyMultiplier(rawCoins, playerData)
        playerData       = currencyManager.addCoins(playerData, earned)

        onOfflineProgress?.invoke(offlineSec, earned)
    }

    private fun notifyState() = onStateChanged?.invoke(playerData, planet, laser)
}

private fun BigInteger.coerceAtLeast(min: BigInteger): BigInteger = if (this >= min) this else min
