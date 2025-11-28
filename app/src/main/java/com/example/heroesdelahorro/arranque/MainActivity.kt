// arranque/MainActivity.kt
package com.example.heroesdelahorro.arranque

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        // Dibuja detrás de status/navigation bars si tu UI lo necesita
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            // Pide permiso de notificaciones en Android 13+
            EnsureNotificationPermission()

            // Tu app (RootScreen(nav) se llama desde App())
            App()
        }
    }

    @Composable
    fun EnsureNotificationPermission() {
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            val launcher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { /* result: Boolean -> opcional, puedes reaccionar si lo deseas */ }

            LaunchedEffect(Unit) {
                launcher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
