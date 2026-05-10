package com.cosmicdevour.thegame.backend

import com.cosmicdevour.thegame.BuildConfig
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.functions.FirebaseFunctions

/**
 * Configura los emuladores de Firebase para desarrollo local.
 * Solo activo en builds DEBUG ([BuildConfig.IS_DEBUG]).
 *
 * Puertos por defecto (deben coincidir con firebase.json):
 *   Auth:      9099
 *   Firestore: 8080
 *   Functions: 5001
 *
 * En tu red local, reemplaza "10.0.2.2" por la IP de tu máquina
 * si pruebas en un dispositivo físico (no emulador AVD).
 */
object EmulatorConfig {

    /** IP del emulador Android que apunta al localhost del PC. */
    private const val EMULATOR_HOST = "10.0.2.2"

    /**
     * Llama esto desde [CosmicApp.onCreate] antes de cualquier operación Firebase.
     * Solo tiene efecto en builds DEBUG.
     */
    fun applyIfDebug() {
        if (!BuildConfig.IS_DEBUG) return

        // Auth emulator
        FirebaseAuth.getInstance()
            .useEmulator(EMULATOR_HOST, 9099)

        // Firestore emulator
        FirebaseFirestore.getInstance()
            .useEmulator(EMULATOR_HOST, 8080)

        // Functions emulator
        FirebaseFunctions.getInstance()
            .useEmulator(EMULATOR_HOST, 5001)

        android.util.Log.w(
            "EmulatorConfig",
            "⚠ Firebase Emulators ACTIVOS → $EMULATOR_HOST (Auth:9099, Firestore:8080, Functions:5001)"
        )
    }
}

