package com.example.heroesdelahorro.ventanas.bonos
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.ui.platform.LocalContext
import com.example.heroesdelahorro.memoria.repositorio.MonederoRepo

/* ====== Colores del diseño ====== */
private val BgLight     = Color(0xFFF2F4F6)   // fondo claro
private val BlueText    = Color(0xFF6CA8E6)   // títulos azules
private val TextDark    = Color(0xFF0F172A)
private val BonusCardBg = Color(0xFFFFF2BF)   // tarjeta amarilla
private val CardStroke  = Color(0xFF1E293B)

@Composable
fun VentanaBonoMedio(
    nav: NavController,
    monto: Int
) {
    val ctx = LocalContext.current
    val monedero = remember { MonederoRepo(ctx) }

    // Evita sumar dos veces si recomponen
    var aplicado by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!aplicado && monto > 0) {
            monedero.sumarMonedas(monto)
            aplicado = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgLight)
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        // Confetti decorativo alrededor (no tapa el centro)
        ConfettiBackground(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        )

        // Botón cerrar (opcional)
        IconButton(
            onClick = { nav.popBackStack() },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(36.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.9f))
        ) {
            Icon(Icons.Filled.Close, contentDescription = "Cerrar", tint = TextDark)
        }

        // Contenido central
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Felicidades…",
                color = BlueText,
                fontSize = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                style = LocalTextStyle.current.copy(
                    shadow = Shadow(color = Color.White, blurRadius = 12f)
                )
            )

            Spacer(Modifier.height(12.dp))
            Text("😃", fontSize = 120.sp)
            Spacer(Modifier.height(12.dp))

            Text(
                "¡Ganaste un\nBono extra!",
                color = BlueText,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                lineHeight = 32.sp,
                style = LocalTextStyle.current.copy(
                    shadow = Shadow(color = Color.White, blurRadius = 12f)
                )
            )

            Spacer(Modifier.height(22.dp))

            // Tarjeta del monto
            Box(
                modifier = Modifier
                    .wrapContentWidth()
                    .background(BonusCardBg, RoundedCornerShape(12.dp))
                    .border(2.dp, CardStroke, RoundedCornerShape(12.dp))
                    .padding(vertical = 14.dp, horizontal = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Recibiste = $ $monto",
                    color = TextDark,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

/* Fondo con confetti (emojis amarillos) alrededor del contenido */
@Composable
private fun ConfettiBackground(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        repeat(6) { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // deja el centro más libre
                repeat(6) { col ->
                    val nearCenter = (row in 2..3) && (col in 2..3)
                    if (nearCenter) {
                        Spacer(Modifier.size(20.dp))
                    } else {
                        Text("🔶", fontSize = 20.sp)
                    }
                }
            }
        }
    }
}
