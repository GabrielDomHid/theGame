package com.cosmicdevour.thegame.monetization

import android.app.Activity
import com.android.billingclient.api.*
import com.cosmicdevour.thegame.backend.CloudFunctionManager
import com.cosmicdevour.thegame.utils.Constants
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Gestiona las Compras In-App (IAP) usando Google Play Billing Library 6.
 *
 * Flujo de seguridad:
 *  1. El cliente inicia la compra → Google Play procesa el pago.
 *  2. Al completarse, el cliente envía el [purchaseToken] al servidor.
 *  3. El servidor verifica el token con la API de Google Play Developer.
 *  4. El servidor añade las gemas. EL CLIENTE NUNCA SUMA GEMAS DIRECTAMENTE.
 */
class IAPManager(
    private val activity: Activity,
    private val cloudFn: CloudFunctionManager = CloudFunctionManager()
) : PurchasesUpdatedListener {

    private lateinit var billingClient: BillingClient

    /** Callback para notificar a la UI cuántas gemas se otorgaron. */
    var onGemsGranted: ((gems: Int) -> Unit)? = null
    /** Callback de error. */
    var onPurchaseError: ((message: String) -> Unit)? = null

    // ── Inicialización ───────────────────────────────────────────────────────

    fun initialize() {
        billingClient = BillingClient.newBuilder(activity)
            .setListener(this)
            .enablePendingPurchases()
            .build()
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) { /* listo */ }
            override fun onBillingServiceDisconnected() { /* reconectar si es necesario */ }
        })
    }

    fun destroy() {
        if (::billingClient.isInitialized) billingClient.endConnection()
    }

    // ── Lanzar compra ────────────────────────────────────────────────────────

    /**
     * Inicia el flujo de compra para el [sku] indicado.
     * Los SKUs disponibles están en [Constants].
     */
    suspend fun launchPurchase(sku: String): Boolean {
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(sku)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
                )
            ).build()

        val (billingResult, productDetailsList) = suspendCancellableCoroutine { cont ->
            billingClient.queryProductDetailsAsync(params) { result, list ->
                cont.resume(Pair(result, list))
            }
        }

        if (billingResult.responseCode != BillingClient.BillingResponseCode.OK) return false
        val productDetails = productDetailsList.firstOrNull() ?: return false

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(
                listOf(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(productDetails)
                        .build()
                )
            ).build()

        billingClient.launchBillingFlow(activity, flowParams)
        return true
    }

    // ── Callback de compra completada ────────────────────────────────────────

    override fun onPurchasesUpdated(result: BillingResult, purchases: List<Purchase>?) {
        if (result.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            for (purchase in purchases) {
                handlePurchase(purchase)
            }
        } else {
            onPurchaseError?.invoke("Código de error: ${result.responseCode}")
        }
    }

    private fun handlePurchase(purchase: Purchase) {
        if (purchase.purchaseState != Purchase.PurchaseState.PURCHASED) return
        // Enviar token al servidor para verificación y otorgamiento de gemas
        kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val gems = cloudFn.verifyAndGrantGems(
                purchaseToken = purchase.purchaseToken,
                sku           = purchase.products.firstOrNull() ?: ""
            )
            if (gems > 0) {
                // Confirmar la compra en Google Play (acknowledge)
                val ackParams = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()
                billingClient.acknowledgePurchase(ackParams) { }
                onGemsGranted?.invoke(gems)
            }
        }
    }
}

private fun kotlinx.coroutines.GlobalScope.launch(
    context: kotlin.coroutines.CoroutineContext,
    block: suspend kotlinx.coroutines.CoroutineScope.() -> Unit
): kotlinx.coroutines.Job = kotlinx.coroutines.GlobalScope.launch(context, block = block)

