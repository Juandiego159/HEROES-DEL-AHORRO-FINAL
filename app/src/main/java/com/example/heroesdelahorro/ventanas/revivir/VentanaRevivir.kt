package com.example.heroesdelahorro.ventanas.revivir

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.heroesdelahorro.memoria.datastore.UserPrefs
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun VentanaRevivir(nav: NavController) {
    val ctx = LocalContext.current
    val userPrefs = remember { UserPrefs(ctx) }

    // Estado observado desde DataStore
    val coins by userPrefs.coinsFlow.collectAsState(initial = 0)
    val lives by userPrefs.livesFlow.collectAsState(initial = 0)
    val debt  by userPrefs.debtFlow.collectAsState(initial = 0)

    val scope = rememberCoroutineScope()
    var canBorrow by remember { mutableStateOf(true) }
    var status by remember { mutableStateOf<String?>(null) }

    // Configuración
    val priceLife = 50
    val debtLimit = 150

    // Recalcular si se puede endeudar cada vez que cambia coins/debt
    LaunchedEffect(coins, debt) {
        canBorrow = userPrefs.canBorrowFor(priceLife, debtLimit)
    }

    Column(Modifier.padding(16.dp)) {
        Text("Revivir", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))

        // Indicadores
        Text("❤️ Vidas: $lives")
        Text("💰 Monedas: $coins")
        Text("🧾 Deuda: $debt")
        Spacer(Modifier.height(12.dp))

        // Botón: comprar vida con crédito (si hace falta)
        Button(
            enabled = canBorrow,
            onClick = {
                scope.launch {
                    val ok = userPrefs.buyLifeWithCredit(priceLife, debtLimit)
                    if (ok) {
                        val nuevaDeuda = userPrefs.debtFlow.first()
                        status = "✅ Vida comprada. Deuda actual: $nuevaDeuda"
                        // Si quieres volver atrás al revivir, descomenta:
                        // nav.popBackStack()
                    } else {
                        status = "❌ Límite de deuda alcanzado. Gana monedas para pagar."
                    }
                }
            }
        ) {
            Text("Comprar 1 vida por $priceLife (se permite deuda)")
        }

        if (!canBorrow) {
            Spacer(Modifier.height(8.dp))
            Text(
                "Has alcanzado el límite de deuda ($debtLimit). " +
                        "Completa tareas para pagar y volver a comprar.",
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(Modifier.height(16.dp))
        // Botón original, por si quieres mantenerlo
        OutlinedButton(onClick = { nav.popBackStack() }) {
            Text("Volver")
        }

        status?.let {
            Spacer(Modifier.height(12.dp))
            Text(it)
        }
    }
}
