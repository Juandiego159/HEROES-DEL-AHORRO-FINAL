package com.example.heroesdelahorro.arranque

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.navigation.compose.rememberNavController
import com.example.heroesdelahorro.pasillos.RootScreen
import com.example.heroesdelahorro.memoria.repositorio.AuthRepo

@Composable
fun App() {
    val nav = rememberNavController()

    // Usa FirebaseAuth (a través de tu AuthRepo) para decidir si empieza en login
    val auth = remember { AuthRepo() }
    var startInLogin by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        startInLogin = (auth.currentUser == null)   // true si no hay sesión
    }

    MaterialTheme {
        Surface {
            RootScreen(nav = nav, startInLogin = startInLogin)
        }
    }
}
