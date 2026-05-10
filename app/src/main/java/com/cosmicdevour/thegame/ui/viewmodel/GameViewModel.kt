package com.cosmicdevour.thegame.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cosmicdevour.thegame.backend.AuthManager
import com.cosmicdevour.thegame.backend.CloudFunctionManager
import com.cosmicdevour.thegame.backend.SaveDataManager
import com.cosmicdevour.thegame.core.GameEngine
import com.cosmicdevour.thegame.core.model.Laser
import com.cosmicdevour.thegame.core.model.Planet
import com.cosmicdevour.thegame.core.model.PlayerData
import com.cosmicdevour.thegame.utils.Constants
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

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
    private val _playerData = MutableLiveData<PlayerData>()
    val playerData: LiveData<PlayerData> = _playerData

    private val _planet = MutableLiveData<Planet>()
    val planet: LiveData<Planet> = _planet

    private val _laser = MutableLiveData<Laser>()
    val laser: LiveData<Laser> = _laser

    private val _events = MutableLiveData<GameEvent>()
    val events: LiveData<GameEvent> = _events

    // ── Inicialización ───────────────────────────────────────────────────────

    init {
        engine.onStateChanged    = { pd, pl, ls -> updateState(pd, pl, ls) }
        engine.onPlanetDestroyed = { _events.postValue(GameEvent.PlanetDestroyed) }
        engine.onLayerDestroyed  = { idx -> _events.postValue(GameEvent.LayerDestroyed(idx)) }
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
                val planet = com.cosmicdevour.thegame.core.PlanetSystem()
                    .generateNextPlanet(saved.currentPlanetLevel)
                engine.loadState(saved, planet, Laser())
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

    fun performPrestige() {
        viewModelScope.launch {
            val confirmed = cloudFn.confirmPrestige()
            if (confirmed) {
                engine.performPrestige()
                saveProgress()
            }
        }
    }

    // ── Persistencia ──────────────────────────────────────────────────────────

    fun saveProgress() {
        viewModelScope.launch {
            _playerData.value?.let { saveManager.saveProgress(it) }
        }
    }

    private fun startPeriodicSync() {
        viewModelScope.launch {
            while (isActive) {
                delay(Constants.SYNC_INTERVAL_MS)
                _playerData.value?.let { saveManager.saveProgress(it) }
            }
        }
    }

    // ── Privado ───────────────────────────────────────────────────────────────

    private fun updateState(pd: PlayerData, pl: Planet, ls: Laser) {
        _playerData.postValue(pd)
        _planet.postValue(pl)
        _laser.postValue(ls)
    }
}

/** Eventos únicos de la UI (no se repiten al rotar pantalla). */
sealed class GameEvent {
    object PlanetDestroyed : GameEvent()
    data class LayerDestroyed(val layerIndex: Int) : GameEvent()
    data class GeodeFound(val rarity: String) : GameEvent()
}

