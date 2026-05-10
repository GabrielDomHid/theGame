package com.cosmicdevour.thegame.backend

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

/**
 * Maneja la autenticación del jugador con Firebase.
 * Métodos disponibles:
 *  - Login anónimo (onboarding rápido)
 *  - Login con Google
 *  - Upgrade de anónimo a Google (para persistir progreso)
 */
class AuthManager {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    val currentUser: FirebaseUser? get() = auth.currentUser
    val isLoggedIn:  Boolean       get() = currentUser != null

    /** Login anónimo al primer arranque. */
    suspend fun loginAnonymously(): FirebaseUser? {
        return try {
            val result = auth.signInAnonymously().await()
            result.user
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Login con Google. El [idToken] viene del flujo de Google Sign-In.
     * Si el usuario era anónimo, se vincula la cuenta para no perder el progreso.
     */
    suspend fun loginWithGoogle(idToken: String): FirebaseUser? {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        return try {
            val currentAnonymous = currentUser
            if (currentAnonymous != null && currentAnonymous.isAnonymous) {
                // Vincular cuenta anónima con Google
                val result = currentAnonymous.linkWithCredential(credential).await()
                result.user
            } else {
                val result = auth.signInWithCredential(credential).await()
                result.user
            }
        } catch (e: Exception) {
            null
        }
    }

    /** Cierra la sesión del usuario actual. */
    fun logout() = auth.signOut()
}

