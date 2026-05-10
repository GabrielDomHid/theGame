package com.cosmicdevour.thegame.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cosmicdevour.thegame.backend.ServerTimeManager
import com.cosmicdevour.thegame.core.model.Geode
import com.cosmicdevour.thegame.core.model.InventoryItem
import com.cosmicdevour.thegame.core.model.ItemRarity
import com.cosmicdevour.thegame.core.model.ItemType
import com.cosmicdevour.thegame.gacha.GachaManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * ViewModel para la pantalla de Inventario/Geodas.
 * Gestiona el estado de las geodas y sus timers.
 */
class InventoryViewModel : ViewModel() {

    private val gachaManager  = GachaManager()
    private val serverTime    = ServerTimeManager()

    private val _geodes = MutableLiveData<List<GeodeUiState>>(emptyList())
    val geodes: LiveData<List<GeodeUiState>> = _geodes

    private val _openedItem = MutableLiveData<InventoryItem?>()
    val openedItem: LiveData<InventoryItem?> = _openedItem

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init {
        startTimerRefresh()
    }

    // ── Acciones ─────────────────────────────────────────────────────────────

    /** Intenta abrir una geoda (validado por el servidor). */
    fun openGeode(geodeId: String) {
        viewModelScope.launch {
            val result = gachaManager.openGeode(geodeId)
            if (result != null) {
                // Convertir el mapa del servidor a InventoryItem
                val item = InventoryItem(
                    itemId      = result["itemId"] as? String ?: geodeId,
                    itemType    = runCatching {
                        ItemType.valueOf(result["itemType"] as String)
                    }.getOrDefault(ItemType.MULTIPLIER),
                    rarity      = runCatching {
                        ItemRarity.valueOf(result["rarity"] as String)
                    }.getOrDefault(ItemRarity.COMMON),
                    displayName = result["displayName"] as? String ?: "Ítem",
                    value       = (result["value"] as? Number)?.toDouble() ?: 1.0
                )
                _openedItem.postValue(item)
            } else {
                _error.postValue("La geoda no está lista todavía.")
            }
            refreshGeodes()
        }
    }

    /** Usa gemas para saltar el timer de una geoda. */
    fun skipGeodeTimer(geodeId: String) {
        viewModelScope.launch {
            val success = gachaManager.skipTimer(geodeId)
            if (!success) _error.postValue("Gemas insuficientes para saltar el tiempo.")
            refreshGeodes()
        }
    }

    /** Añade una nueva geoda al inventario (llamar desde GameEngine al desenterrar). */
    fun addGeode(rarity: ItemRarity, serverUnlockTimeMs: Long) {
        gachaManager.addGeode(rarity, serverUnlockTimeMs)
        refreshGeodes()
    }

    fun clearOpenedItem()  { _openedItem.value = null }
    fun clearError()       { _error.value = null }

    // ── Timers ────────────────────────────────────────────────────────────────

    /** Refresca los timers de las geodas cada segundo. */
    private fun startTimerRefresh() {
        viewModelScope.launch {
            while (isActive) {
                delay(1_000L)
                refreshGeodes()
            }
        }
    }

    private fun refreshGeodes() {
        viewModelScope.launch {
            val now = serverTime.getServerTimeMs()
            val uiStates = gachaManager.geodes.map { geode ->
                GeodeUiState(
                    geodeId      = geode.geodeId,
                    rarity       = geode.rarity,
                    remainingMs  = geode.remainingMs(now),
                    isReady      = geode.isReady(now),
                    isOpen       = geode.isOpen
                )
            }
            _geodes.postValue(uiStates)
        }
    }
}

/** Estado de UI de una geoda para el RecyclerView. */
data class GeodeUiState(
    val geodeId:     String,
    val rarity:      ItemRarity,
    val remainingMs: Long,
    val isReady:     Boolean,
    val isOpen:      Boolean
) {
    /** Formato legible del tiempo restante: HH:MM:SS. */
    val remainingFormatted: String get() {
        if (isReady) return "¡Lista!"
        val h = remainingMs / 3_600_000
        val m = (remainingMs % 3_600_000) / 60_000
        val s = (remainingMs % 60_000) / 1_000
        return "%02d:%02d:%02d".format(h, m, s)
    }
}

