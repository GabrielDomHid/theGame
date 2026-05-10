package com.cosmicdevour.thegame.ui.viewmodel

import android.app.Activity
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cosmicdevour.thegame.monetization.AdsManager
import com.cosmicdevour.thegame.monetization.IAPManager
import com.cosmicdevour.thegame.utils.Constants
import kotlinx.coroutines.launch

/**
 * ViewModel para la pantalla de Tienda.
 * Gestiona IAP y anuncios recompensados.
 * Las gemas NUNCA se suman localmente — siempre via CloudFunction tras verificar el recibo.
 */
class ShopViewModel : ViewModel() {

    private val _uiState = MutableLiveData<ShopUiState>(ShopUiState())
    val uiState: LiveData<ShopUiState> = _uiState

    private val _events = MutableLiveData<ShopEvent?>()
    val events: LiveData<ShopEvent?> = _events

    private var iapManager: IAPManager? = null
    private var adsManager: AdsManager? = null

    // ── Inicialización (llamar desde la Activity/Fragment con contexto) ───────

    fun initAds(adsManager: AdsManager) {
        this.adsManager = adsManager
        adsManager.onRewardEarned = {
            _events.postValue(ShopEvent.AdRewardEarned)
        }
    }

    fun initIap(iapManager: IAPManager) {
        this.iapManager = iapManager
        iapManager.onGemsGranted = { gems ->
            _events.postValue(ShopEvent.GemsGranted(gems))
        }
        iapManager.onPurchaseError = { msg ->
            _events.postValue(ShopEvent.PurchaseError(msg))
        }
    }

    // ── IAP ──────────────────────────────────────────────────────────────────

    fun buyGems(sku: String, activity: Activity) {
        viewModelScope.launch {
            _uiState.value = _uiState.value?.copy(isLoading = true)
            val success = iapManager?.launchPurchase(sku) ?: false
            if (!success) {
                _events.postValue(ShopEvent.PurchaseError("No se pudo iniciar la compra"))
            }
            _uiState.value = _uiState.value?.copy(isLoading = false)
        }
    }

    // ── Anuncios ──────────────────────────────────────────────────────────────

    fun watchRewardedAd(activity: Activity): Boolean {
        return adsManager?.showRewardedAd(activity) ?: false
    }

    fun isAdReady(): Boolean = adsManager?.isAdReady() ?: false

    fun clearEvent() { _events.value = null }

    fun onDestroy() {
        iapManager?.destroy()
    }
}

data class ShopUiState(
    val isLoading: Boolean = false
)

sealed class ShopEvent {
    object AdRewardEarned : ShopEvent()
    data class GemsGranted(val gems: Int) : ShopEvent()
    data class PurchaseError(val message: String) : ShopEvent()
}

