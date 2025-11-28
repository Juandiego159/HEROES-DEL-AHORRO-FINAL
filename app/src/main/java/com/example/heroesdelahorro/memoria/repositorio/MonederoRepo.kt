package com.example.heroesdelahorro.memoria.repositorio

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.coroutines.flow.Flow
import com.example.heroesdelahorro.memoria.datastore.UserPrefs

/**
 * Puente simple entre la UI y DataStore.
 * Internamente usa UserPrefs (que ya tienes).
 */
class MonederoRepo(ctx: Context) {

    private val prefs = UserPrefs(ctx)

    // Flows públicos (para .collectAsState en la UI)
    val coins: Flow<Int> = prefs.coinsFlow
    val lives: Flow<Int> = prefs.livesFlow


    // Sumar/restar monedas (delta puede ser negativo o positivo)
    suspend fun sumarMonedas(delta: Int) {
        prefs.addCoins(delta) // garantiza no negativo internamente
    }

    // Cambiar vidas (delta puede ser -1, +1, etc.)
    suspend fun cambiarVidas(delta: Int) {
        prefs.addLives(delta) // garantiza no negativo internamente
    }

    // (Opcional) setters directos si alguna vez los necesitas:
    suspend fun setCoins(value: Int) = prefs.setCoins(value)
    suspend fun setLives(value: Int) = prefs.setLives(value)




}
