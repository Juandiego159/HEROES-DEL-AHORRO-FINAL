package com.example.heroesdelahorro.memoria.datastore

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// DataStore interno para guardar el hijo actual
private val Context.hijoDataStore by preferencesDataStore(name = "hijo_prefs")

class HijoPrefs(private val context: Context) {

    companion object {
        private val KEY_HIJO_ID = stringPreferencesKey("hijo_id")
        private val KEY_HIJO_NOMBRE = stringPreferencesKey("hijo_nombre")
    }

    // Lectura: Flujo con el ID del hijo seleccionado (o null)
    val hijoIdFlow: Flow<String?> = context.hijoDataStore.data.map { prefs: Preferences ->
        prefs[KEY_HIJO_ID]
    }

    // Lectura: nombre del hijo (para mostrar en el header)
    val hijoNombreFlow: Flow<String?> = context.hijoDataStore.data.map { prefs: Preferences ->
        prefs[KEY_HIJO_NOMBRE]
    }

    // Guardar selección
    suspend fun setHijo(id: String, nombre: String) {
        // OJO: aquí NO ponemos tipo, así Kotlin usa MutablePreferences
        context.hijoDataStore.edit { prefs ->
            prefs[KEY_HIJO_ID] = id
            prefs[KEY_HIJO_NOMBRE] = nombre
        }
    }

    // Borrar selección (logout, etc.)
    suspend fun clear() {
        context.hijoDataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
