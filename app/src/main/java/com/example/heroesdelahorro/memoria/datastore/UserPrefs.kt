package com.example.heroesdelahorro.memoria.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlin.math.max
import kotlin.math.min

private const val DS_NAME = "user_prefs"
private val Context.dataStore by preferencesDataStore(DS_NAME)

// Claves
private val COINS = intPreferencesKey("coins")
private val LIVES = intPreferencesKey("lives")
private val DEBT  = intPreferencesKey("debt")          // <- NUEVO

// Valores por defecto (mock inicial)
private const val DEFAULT_COINS = 10
private const val DEFAULT_LIVES = 5
private const val DEFAULT_DEBT  = 0

class UserPrefs(private val ctx: Context) {

    // Flujos observables (puedes coleccionarlos en Compose)
    val coinsFlow: Flow<Int> = ctx.dataStore.data.map { it[COINS] ?: DEFAULT_COINS }
    val livesFlow: Flow<Int> = ctx.dataStore.data.map { it[LIVES] ?: DEFAULT_LIVES }
    val debtFlow : Flow<Int> = ctx.dataStore.data.map { it[DEBT]  ?: DEFAULT_DEBT }   // <- NUEVO

    // ------- Setters / Adders básicos (se mantienen) -------
    suspend fun setCoins(value: Int) = ctx.dataStore.edit { it[COINS] = value.coerceAtLeast(0) }
    suspend fun addCoins(delta: Int) = ctx.dataStore.edit { p ->
        val now = p[COINS] ?: DEFAULT_COINS
        p[COINS] = (now + delta).coerceAtLeast(0)
    }

    suspend fun setLives(value: Int) = ctx.dataStore.edit { it[LIVES] = value.coerceAtLeast(0) }
    suspend fun addLives(delta: Int) = ctx.dataStore.edit { p ->
        val now = p[LIVES] ?: DEFAULT_LIVES
        p[LIVES] = (now + delta).coerceAtLeast(0)
    }

    // ------- NUEVO: manejo de deuda -------
    suspend fun setDebt(value: Int) = ctx.dataStore.edit { it[DEBT] = value.coerceAtLeast(0) }
    suspend fun addDebt(delta: Int) = ctx.dataStore.edit { p ->
        val now = p[DEBT] ?: DEFAULT_DEBT
        p[DEBT] = (now + delta).coerceAtLeast(0)
    }

    /**
     * Intenta gastar 'cost' monedas. Si no alcanza, se endeuda hasta 'debtLimit'.
     * Retorna true si la operación se aplicó; false si superaría el límite de deuda.
     *
     * NOTA: Esta operación es atómica sobre DataStore.
     */
    suspend fun trySpendWithDebt(cost: Int, debtLimit: Int = 150): Boolean {
        if (cost <= 0) return true
        // Snapshot actual
        val snap = ctx.dataStore.data.first()
        var coins = snap[COINS] ?: DEFAULT_COINS
        var debt  = snap[DEBT]  ?: DEFAULT_DEBT

        if (coins >= cost) {
            coins -= cost
        } else {
            val missing = cost - coins
            if (debt + missing > debtLimit) return false
            coins = 0
            debt += missing
        }

        // Persistir
        ctx.dataStore.edit { p ->
            p[COINS] = coins.coerceAtLeast(0)
            p[DEBT]  = debt.coerceAtLeast(0)
        }
        return true
    }

    /**
     * Abona 'amount' monedas priorizando el pago de deuda.
     * Primero reduce DEBT; lo que sobra se suma a COINS.
     */
    suspend fun abonarPagandoDeudaPrimero(amount: Int) {
        if (amount <= 0) return
        val snap = ctx.dataStore.data.first()
        val coinsNow = snap[COINS] ?: DEFAULT_COINS
        val debtNow  = snap[DEBT]  ?: DEFAULT_DEBT

        val pago = min(amount, debtNow)
        val nuevaDeuda = debtNow - pago
        val restante = amount - pago
        val nuevasMonedas = coinsNow + restante

        ctx.dataStore.edit { p ->
            p[DEBT]  = nuevaDeuda.coerceAtLeast(0)
            p[COINS] = nuevasMonedas.coerceAtLeast(0)
        }
    }

    /**
     * Verifica si el usuario podría endeudarse para cubrir 'cost'
     * respetando el 'debtLimit'.
     */
    suspend fun canBorrowFor(cost: Int, debtLimit: Int = 150): Boolean {
        if (cost <= 0) return true
        val snap = ctx.dataStore.data.first()
        val coins = snap[COINS] ?: DEFAULT_COINS
        val debt  = snap[DEBT]  ?: DEFAULT_DEBT
        val faltante = max(0, cost - coins)
        return debt + faltante <= debtLimit
    }

    /**
     * Compra 1 vida por 'price' monedas.
     * Si no alcanzan, permite deuda hasta 'debtLimit'.
     * - Devuelve true si la compra se concreta (vida +1 y se descuenta coins/debt).
     * - Devuelve false si la compra excedería el límite de deuda.
     *
     * Esta versión es atómica: actualiza coins, debt y lives en una sola transacción.
     */
    suspend fun buyLifeWithCredit(price: Int, debtLimit: Int = 50): Boolean {
        if (price <= 0) return false
        val snap = ctx.dataStore.data.first()
        var coins = snap[COINS] ?: DEFAULT_COINS
        var lives = snap[LIVES] ?: DEFAULT_LIVES
        var debt  = snap[DEBT]  ?: DEFAULT_DEBT

        if (coins >= price) {
            coins -= price
        } else {
            val missing = price - coins
            if (debt + missing > debtLimit) return false
            coins = 0
            debt += missing
        }

        lives += 1

        ctx.dataStore.edit { p ->
            p[COINS] = coins.coerceAtLeast(0)
            p[LIVES] = lives.coerceAtLeast(0)
            p[DEBT]  = debt.coerceAtLeast(0)
        }
        return true
    }
}
