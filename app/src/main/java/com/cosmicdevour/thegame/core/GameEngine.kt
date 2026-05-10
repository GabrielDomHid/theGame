package com.cosmicdevour.thegame.core

import com.cosmicdevour.thegame.core.model.Laser
import com.cosmicdevour.thegame.core.model.Planet
import com.cosmicdevour.thegame.core.model.PlayerData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.math.BigInteger

/**
 * Orquestador central del juego (Game Loop).
 * Coordina [PlanetSystem], [LaserSystem], [PrestigeSystem] y [CurrencyManager].
 *
 * Corre un ticker cada [TICK_INTERVAL_MS] milisegundos en una coroutine.
 * La UI observa [onStateChanged] para actualizarse.
 *
 * NO tiene dependencias de Android Framework — solo Kotlin puro + coroutines.
 */
class GameEngine(
    private val planetSystem: PlanetSystem   = PlanetSystem(),
    private val laserSystem: LaserSystem     = LaserSystem(),
    private val prestigeSystem: PrestigeSystem = PrestigeSystem(),
    private val currencyManager: CurrencyManager = CurrencyManager()
) {
    companion object {
        const val TICK_INTERVAL_MS = 100L   // 10 ticks por segundo
    }

    // ── Estado observable ───────────────────────────────────────────────────
    var playerData: PlayerData = PlayerData()
        private set
    var planet: Planet = planetSystem.generateNextPlanet(0)
        private set
    var laser: Laser = Laser()
        private set

    /** Callback para notificar cambios de estado a la capa de UI/ViewModel. */
    var onStateChanged: ((PlayerData, Planet, Laser) -> Unit)? = null
    /** Callback disparado cuando el planeta es destruido por completo. */
    var onPlanetDestroyed: (() -> Unit)? = null
    /** Callback disparado cuando se destruye una capa del planeta. */
    var onLayerDestroyed: ((layerIndex: Int) -> Unit)? = null

    // ── Coroutine ───────────────────────────────────────────────────────────
    private val engineScope  = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var tickJob: Job? = null

    // ── Control del Game Loop ───────────────────────────────────────────────

    /** Inicia el game loop. Llamar desde onResume(). */
    fun start() {
        if (tickJob?.isActive == true) return
        tickJob = engineScope.launch {
            while (isActive) {
                delay(TICK_INTERVAL_MS)
                tick()
            }
        }
    }

    /** Pausa el game loop. Llamar desde onPause(). */
    fun pause() {
        tickJob?.cancel()
        tickJob = null
    }

    /** Carga el estado guardado (llamar al inicio de sesión). */
    fun loadState(data: PlayerData, savedPlanet: Planet, savedLaser: Laser) {
        playerData = data
        planet     = savedPlanet
        laser      = savedLaser
        notifyState()
    }

    // ── Acciones del jugador ─────────────────────────────────────────────────

    /** El jugador mantiene pulsada la pantalla → sobrecarga. */
    fun onTouchDown() {
        laser = laserSystem.startOvercharge(laser)
    }

    /** El jugador suelta la pantalla → fin de sobrecarga. */
    fun onTouchUp() {
        laser = laserSystem.stopOvercharge(laser)
    }

    /** Ejecutar el prestigio (el backend debe validarlo antes de modificar gemas). */
    fun performPrestige() {
        if (!prestigeSystem.canPrestige(planet.isDestroyed)) return
        playerData = prestigeSystem.applyPrestige(playerData)
        planet     = planetSystem.generateNextPlanet(playerData.currentPlanetLevel)
        notifyState()
    }

    // ── Tick interno ─────────────────────────────────────────────────────────

    private fun tick() {
        if (planet.isDestroyed) return

        val prevLayerIndex = planet.currentLayerIndex

        // DPS × fracción de segundo (TICK_INTERVAL_MS / 1000)
        val damageThisTick = laser.effectiveDps()
            .multiply(BigInteger.valueOf(TICK_INTERVAL_MS))
            .divide(BigInteger.valueOf(1_000))
            .coerceAtLeast(BigInteger.ONE)

        val (newPlanet, rawCoins) = planetSystem.applyDamage(planet, damageThisTick)
        planet = newPlanet

        // Aplicar multiplicador de prestigio a las monedas
        val multipliedCoins = prestigeSystem.applyMultiplier(rawCoins, playerData)
        playerData = currencyManager.addCoins(playerData, multipliedCoins)

        // Notificar eventos
        if (planet.currentLayerIndex != prevLayerIndex) {
            onLayerDestroyed?.invoke(prevLayerIndex)
        }
        if (planet.isDestroyed) {
            playerData = currencyManager.addCoins(
                playerData,
                prestigeSystem.applyMultiplier(
                    BigInteger.valueOf(com.cosmicdevour.thegame.utils.Constants.COINS_PER_PLANET_DESTROY),
                    playerData
                )
            )
            onPlanetDestroyed?.invoke()
        }

        notifyState()
    }

    private fun notifyState() {
        onStateChanged?.invoke(playerData, planet, laser)
    }
}

private fun BigInteger.coerceAtLeast(min: BigInteger): BigInteger =
    if (this >= min) this else min

