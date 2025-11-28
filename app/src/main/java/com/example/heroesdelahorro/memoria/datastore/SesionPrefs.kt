package com.example.heroesdelahorro.memoria.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val DS_NAME = "sesion_prefs"
private val Context.dataStore by preferencesDataStore(DS_NAME)
private val LOGGED_IN = booleanPreferencesKey("logged_in")

class SesionPrefs(private val ctx: Context) {
    val loggedInFlow: Flow<Boolean> = ctx.dataStore.data.map { it[LOGGED_IN] ?: false }
    suspend fun setLoggedIn(value: Boolean) {
        ctx.dataStore.edit { it[LOGGED_IN] = value }
    }
}
