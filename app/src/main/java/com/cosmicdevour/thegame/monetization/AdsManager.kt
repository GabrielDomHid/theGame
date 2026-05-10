package com.cosmicdevour.thegame.monetization

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.*
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

/**
 * Gestiona los anuncios recompensados (AdMob).
 * Uso principal: "Ver anuncio → x2 DPS durante 5 minutos".
 */
class AdsManager(private val context: Context) {

    private var rewardedAd: RewardedAd? = null
    private var isLoading = false

    /** Callback cuando el jugador completa el anuncio y obtiene la recompensa. */
    var onRewardEarned: (() -> Unit)? = null

    // ── ID del anuncio (usar ID de test en debug) ────────────────────────────
    // Reemplazar con el Ad Unit ID real de AdMob en producción
    private val AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917" // TEST ID

    // ── Inicialización ───────────────────────────────────────────────────────

    fun initialize() {
        MobileAds.initialize(context)
        loadAd()
    }

    // ── Carga ────────────────────────────────────────────────────────────────

    fun loadAd() {
        if (isLoading || rewardedAd != null) return
        isLoading = true
        val adRequest = AdRequest.Builder().build()
        RewardedAd.load(context, AD_UNIT_ID, adRequest, object : RewardedAdLoadCallback() {
            override fun onAdLoaded(ad: RewardedAd) {
                rewardedAd = ad
                isLoading  = false
            }
            override fun onAdFailedToLoad(error: LoadAdError) {
                rewardedAd = null
                isLoading  = false
            }
        })
    }

    // ── Mostrar ──────────────────────────────────────────────────────────────

    /**
     * Muestra el anuncio recompensado si existe uno cargado.
     * @return true si se mostró el anuncio; false si no estaba listo.
     */
    fun showRewardedAd(activity: Activity): Boolean {
        val ad = rewardedAd ?: return false
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                loadAd()   // Precargar el siguiente
            }
        }
        ad.show(activity) { /* RewardItem */ onRewardEarned?.invoke() }
        return true
    }

    fun isAdReady(): Boolean = rewardedAd != null
}

