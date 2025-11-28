package com.example.heroesdelahorro.ventanas.bonos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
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
private val BgSoft      = Color(0xFFFFEFEF)   // fondo rosado muy suave
private val RedText     = Color(0xFFE57373)   // títulos en rojo suave
private val TextDark    = Color(0xFF0F172A)
private val LossCardBg  = Color(0xFFFFE2E2)   // tarjeta rosada
private val CardStroke  = Color(0xFF1E293B)
private val ButtonBg    = Color(0xFFFFCDD2)   // botón rosado suave

@Composable
fun VentanaTiempoTerminado(
    nav: NavController
) {
    val ctx = LocalContext.current
    val monedero = remember { MonederoRepo(ctx) }

    // Estado observable de monedas/vidas (para mostrar en UI)
    val coins by monedero.coins.collectAsState(initial = 0)
    val lives by monedero.lives.collectAsState(initial = 0)

    // ✅ Restar 1 vida una sola vez al entrar a esta pantalla
    var aplicado by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!aplicado) {
            // Tu MonederoRepo expone cambiarVidas(delta): usa -1 para restar una vida
            runCatching { monedero.cambiarVidas(-1) }
            aplicado = true
        }
    }

    Scaffold(containerColor = BgSoft) { inner ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .background(BgSoft)
        ) {
            // Botón cerrar (volver)
            IconButton(
                onClick = { nav.popBackStack() },
                modifier = Modifier
                    .statusBarsPadding()
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White)
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Cerrar", tint = TextDark)
            }

            // Header simple con vidas/monedas (opcional)
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .fillMaxWidth()
                    .padding(top = 12.dp, start = 16.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("SEVEN", fontWeight = FontWeight.Bold, color = TextDark)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Vidas: $lives", fontWeight = FontWeight.SemiBold, color = TextDark)
                    Spacer(Modifier.width(18.dp))
                    Text("Monedas: $coins", fontWeight = FontWeight.SemiBold, color = TextDark)
                }
            }

            // Contenido central
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(horizontal = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Lo siento…",
                    fontSize = 34.sp,
                    color = RedText,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    style = LocalTextStyle.current.copy(
                        shadow = Shadow(color = Color.White, blurRadius = 12f)
                    )
                )
                Spacer(Modifier.height(10.dp))
                Text("😢", fontSize = 100.sp)
                Spacer(Modifier.height(10.dp))
                Text(
                    "El tiempo ha culminado",
                    fontSize = 24.sp,
                    color = RedText,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    style = LocalTextStyle.current.copy(
                        shadow = Shadow(color = Color.White, blurRadius = 12f)
                    )
                )
                Spacer(Modifier.height(22.dp))

                // Tarjeta de pérdida de vida
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(LossCardBg, RoundedCornerShape(12.dp))
                        .border(2.dp, CardStroke, RoundedCornerShape(12.dp))
                        .padding(vertical = 14.dp, horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "− 1 vida",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextDark
                    )
                }
            }

            // Botón inferior: cerrar
            Button(
                onClick = { nav.popBackStack() },
                colors = ButtonDefaults.buttonColors(containerColor = ButtonBg),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 86.dp)
            ) {
                Text("Entendido", color = TextDark, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
