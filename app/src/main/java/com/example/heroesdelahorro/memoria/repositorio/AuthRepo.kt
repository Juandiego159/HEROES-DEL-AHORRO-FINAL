package com.example.heroesdelahorro.memoria.repositorio

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class AuthRepo {

    // Instancia principal de Firebase Authentication
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    // Usuario actual y UID
    val currentUser get() = auth.currentUser
    val uid get() = auth.currentUser?.uid

    // 🔐 Login con email y contraseña
    suspend fun login(email: String, pass: String): Boolean {
        return try {
            auth.signInWithEmailAndPassword(email, pass).await()
            true
        } catch (_: Exception) {
            false
        }
    }

    // 🧩 Registro de usuario nuevo
    suspend fun register(email: String, pass: String): Boolean {
        return try {
            auth.createUserWithEmailAndPassword(email, pass).await()
            true
        } catch (_: Exception) {
            false
        }
    }

    // 🚪 Cerrar sesión
    fun logout() {
        auth.signOut()
    }
}
