package com.cosmicdevour.thegame

import android.app.Application
import com.google.firebase.FirebaseApp

/**
 * Application class — punto de entrada global.
 * Inicializa Firebase y cualquier SDK que necesite el contexto de la app.
 */
class CosmicApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
    }
}

