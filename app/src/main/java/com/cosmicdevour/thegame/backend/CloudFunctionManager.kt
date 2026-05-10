package com.cosmicdevour.thegame.backend

import com.google.firebase.functions.FirebaseFunctions
import kotlinx.coroutines.tasks.await

/**
 * Interfaz con las Cloud Functions de Firebase para operaciones que requieren
 * autoridad del servidor (anti-cheat):
 *  - Gasto de gemas (saltar tiempo de geoda, compras).
 *  - Confirmación de prestigio.
 *  - Apertura de geoda (validación de tiempo servidor).
 *
 * El cliente NUNCA modifica gemas directamente.
 */
class CloudFunctionManager {

    private val functions: FirebaseFunctions = FirebaseFunctions.getInstance()

    /**
     * Solicita al servidor que abra una geoda.
     * El servidor verifica que el [unlockTimeMs] ya pasó usando la hora NTP propia.
     * @return El ítem obtenido en formato Map, o null si falló/no era tiempo aún.
     */
    suspend fun openGeode(geodeId: String): Map<String, Any>? {
        return try {
            val result = functions
                .getHttpsCallable("openGeode")
                .call(mapOf("geodeId" to geodeId))
                .await()
            @Suppress("UNCHECKED_CAST")
            result.data as? Map<String, Any>
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Solicita al servidor que use gemas para saltar el tiempo de una geoda.
     * El servidor valida que el usuario tiene gemas suficientes y aplica el descuento.
     */
    suspend fun skipGeodeTimer(geodeId: String): Boolean {
        return try {
            functions
                .getHttpsCallable("skipGeodeTimer")
                .call(mapOf("geodeId" to geodeId))
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Confirma el prestigio en el servidor.
     * El servidor valida que efectivamente el planeta fue destruido antes de aplicar
     * cualquier bonificación permanente.
     */
    suspend fun confirmPrestige(): Boolean {
        return try {
            functions
                .getHttpsCallable("confirmPrestige")
                .call()
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Notifica al servidor la compra de gemas (IAP completada).
     * El servidor verifica el recibo con Google Play / App Store antes de añadir gemas.
     */
    suspend fun verifyAndGrantGems(purchaseToken: String, sku: String): Int {
        return try {
            val result = functions
                .getHttpsCallable("verifyPurchase")
                .call(mapOf("purchaseToken" to purchaseToken, "sku" to sku))
                .await()
            (result.data as? Map<*, *>)?.get("gemsGranted") as? Int ?: 0
        } catch (e: Exception) {
            0
        }
    }
}

