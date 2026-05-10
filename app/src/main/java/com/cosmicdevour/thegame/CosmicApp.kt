package com.cosmicdevour.thegame

import android.app.Application
import com.cosmicdevour.thegame.backend.EmulatorConfig
import com.google.firebase.FirebaseApp

/**
 * Application class — punto de entrada global.
 * Inicializa Firebase y activa los emuladores en DEBUG.
 */
class CosmicApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        // Conectar a emuladores locales en debug (no toca producción)
        EmulatorConfig.applyIfDebug()
    }
}
