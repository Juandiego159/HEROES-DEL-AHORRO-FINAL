package com.example.heroesdelahorro.ventanas.bonos

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun VentanaSuperBono(nav: NavController) {
    Column(Modifier.padding(16.dp)) {
        Text("Super Bono")
        Spacer(Modifier.height(8.dp))
        Button(onClick = { nav.popBackStack() }) { Text("Usar y volver") }
    }
}
