package com.cosmicdevour.thegame.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cosmicdevour.thegame.backend.AuthManager
import com.cosmicdevour.thegame.backend.CloudFunctionManager
import com.cosmicdevour.thegame.backend.SaveDataManager
import com.cosmicdevour.thegame.core.GameEngine
import com.cosmicdevour.thegame.core.PlanetSystem
import com.cosmicdevour.thegame.core.model.Laser
import com.cosmicdevour.thegame.core.model.Planet
import com.cosmicdevour.thegame.core.model.PlanetLayer
import com.cosmicdevour.thegame.core.model.PlayerData
import com.cosmicdevour.thegame.utils.Constants
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.math.BigInteger

/**
 * ViewModel principal del juego.
 * Actúa como puente entre [GameEngine] (lógica de negocio) y la UI.
 * Gestiona también la sincronización periódica con el backend.
 */
class GameViewModel : ViewModel() {

    // ── Dependencias ─────────────────────────────────────────────────────────
    private val engine      = GameEngine()
    private val authManager = AuthManager()
    private val saveManager = SaveDataManager()
    private val cloudFn     = CloudFunctionManager()

    // ── LiveData observable por la UI ────────────────────────────────────────
    private val _playerData      = MutableLiveData<PlayerData>()
    val playerData: LiveData<PlayerData> = _playerData

    private val _planet          = MutableLiveData<Planet>()
    val planet: LiveData<Planet> = _planet

    private val _laser           = MutableLiveData<Laser>()
    val laser: LiveData<Laser>   = _laser

    private val _events          = MutableLiveData<GameEvent>()
    val events: LiveData<GameEvent> = _events

    private val _upgradeCost     = MutableLiveData<BigInteger>()
    val upgradeCost: LiveData<BigInteger> = _upgradeCost

    // ── Inicialización ───────────────────────────────────────────────────────

    init {
        engine.onStateChanged    = { pd, pl, ls ->
            _playerData.postValue(pd)
            _planet.postValue(pl)
            _laser.postValue(ls)
            _upgradeCost.postValue(ls.upgradeCost())
        }
        engine.onPlanetDestroyed = { _events.postValue(GameEvent.PlanetDestroyed) }
        engine.onLayerDestroyed  = { layer -> _events.postValue(GameEvent.LayerDestroyed(layer)) }
        engine.onOfflineProgress = { secs, coins ->
            _events.postValue(GameEvent.OfflineProgress(secs, coins))
        }
        initSession()
    }

    private fun initSession() {
        viewModelScope.launch {
            // 1. Login anónimo si no hay sesión
            if (!authManager.isLoggedIn) {
                authManager.loginAnonymously()
            }
            // 2. Cargar datos del backend
            val saved = saveManager.loadProgress()
            if (saved != null) {
                val (savedData, savedLaser) = saved
                val savedPlanet = PlanetSystem().generateNextPlanet(savedData.currentPlanetLevel)
                engine.loadState(savedData, savedPlanet, savedLaser)
                // Actualizar perfil en Firestore
                savedData.userId.takeIf { it.isNotBlank() }?.let {
                    saveManager.upsertUserProfile(it, savedData.username)
                }
            }
            // 3. Iniciar sync periódico
            startPeriodicSync()
        }
    }

    // ── Control del juego ─────────────────────────────────────────────────────

    fun startEngine()  = engine.start()
    fun pauseEngine()  = engine.pause()
    fun onTouchDown()  = engine.onTouchDown()
    fun onTouchUp()    = engine.onTouchUp()

    fun upgradeLaser() {
        val success = engine.upgradeLaser()
        if (!success) _events.value = GameEvent.NotEnoughCoins
    }

    fun performPrestige() {
        viewModelScope.launch {
            val confirmed = cloudFn.confirmPrestige()
            if (confirmed) { engine.performPrestige(); saveProgress() }
        }
    }

    fun applyAdBoost() = engine.applyAdBoost()

    // ── Persistencia ──────────────────────────────────────────────────────────

    fun saveProgress() {
        viewModelScope.launch {
            val pd = _playerData.value ?: return@launch
            val ls = _laser.value ?: return@launch
            saveManager.saveProgress(pd, ls)
        }
    }

    private fun startPeriodicSync() {
        viewModelScope.launch {
            while (isActive) {
                delay(Constants.SYNC_INTERVAL_MS)
                val pd = _playerData.value ?: continue
                val ls = _laser.value ?: continue
                saveManager.saveProgress(pd, ls)
            }
        }
    }
}

/** Eventos únicos de la UI (no se repiten al rotar pantalla). */
sealed class GameEvent {
    object PlanetDestroyed : GameEvent()
    object NotEnoughCoins  : GameEvent()
    data class LayerDestroyed(val layer: PlanetLayer) : GameEvent()
    data class GeodeFound(val rarity: String) : GameEvent()
    data class OfflineProgress(val seconds: Long, val coinsEarned: BigInteger) : GameEvent()
}

