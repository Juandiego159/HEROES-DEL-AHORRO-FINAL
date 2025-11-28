// app/src/main/java/com/example/heroesdelahorro/ventanas/perfil/VentanaPerfil.kt
package com.example.heroesdelahorro.ventanas.perfil

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.navigation.NavController
import com.example.heroesdelahorro.memoria.repositorio.AuthRepo
import com.example.heroesdelahorro.memoria.repositorio.FirestoreRepo
import com.example.heroesdelahorro.memoria.repositorio.TareaFB
import com.example.heroesdelahorro.memoria.repositorio.TareaRepoFirestore
import com.example.heroesdelahorro.pasillos.AppRuta
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.launch
import kotlin.math.min

/* ===== Paleta consistente con LOGIN / MENÚ ===== */
private val BlueStart = Color(0xFF0A77FF)
private val BlueEnd   = Color(0xFF0CB2FF)
private val GrayText  = Color(0xFF334155)
private val SoftGray  = Color(0xFFBFC7D0)
private val ChipGray  = Color(0xFFEFF3F7)
private val CoinBg    = Color(0xFFF7EFD3)
private val HeartBg   = Color(0xFFFFC7CE)

/* Limite de ancho como en el menú */
private val MaxPhoneContentWidth = 430.dp

/* Paso de incremento/decremento (si luego usas + / -) */
private const val COIN_STEP = 1
private const val LIFE_STEP = 1

@Composable
fun VentanaPerfil(nav: NavController) {
    // -------- Auth + repos --------
    val auth = remember { AuthRepo() }
    val uid = auth.uid ?: FirebaseAuth.getInstance().currentUser?.uid ?: return
    val walletRepo = remember(uid) { FirestoreRepo(uid) }
    val tareasRepo = remember(uid) { TareaRepoFirestore(uid) }
    val scope = rememberCoroutineScope()

    // -------- Estado en tiempo real (monedero) --------
    var coins by remember { mutableStateOf(0) }
    var lives by remember { mutableStateOf(0) }
    var debt  by remember { mutableStateOf(0) }

    // -------- Estado en tiempo real (tareas) --------
    var tareas by remember { mutableStateOf<List<TareaFB>>(emptyList()) }

    // Nombre a mostrar
    val currentUser = FirebaseAuth.getInstance().currentUser
    val displayName = currentUser?.displayName ?: "Héroe del Ahorro"
    val email       = currentUser?.email ?: "usuario@correo.com"

    // Listener de Firestore para monedero
    DisposableEffect(uid) {
        val reg: ListenerRegistration = walletRepo.listenWallet { w ->
            coins = w.coins
            lives = w.lives
            debt  = w.debt
        }
        onDispose { reg.remove() }
    }

    // Listener de Firestore para tareas (para estadísticas)
    DisposableEffect(uid) {
        val reg: ListenerRegistration = tareasRepo.listen { lista ->
            tareas = lista
        }
        onDispose { reg.remove() }
    }

    // ---- Responsivo por lado corto ----
    val config = LocalConfiguration.current
    val minSideDp = min(config.screenWidthDp, config.screenHeightDp).coerceAtLeast(360)
    val scale = (minSideDp / 411f)
    fun Int.s() = (this * scale).dp
    fun Float.s() = (this * scale).dp

    val chipSize = 44.s()
    val pillHeight = 48.s()
    val buttonHeight = 52.s()

    // 👇 Monedas netas (igual que en el menú: coinsReal - debt)
    val coinsNet = coins - debt

    // 👇 Estadísticas reales de tareas
    val tareasCompletadas = tareas.count { it.completada }
    val tareasIncompletas = tareas.count { !it.completada }

    // ======= Layout principal =======
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = MaxPhoneContentWidth)
                .fillMaxWidth()
                .padding(horizontal = 16.s(), vertical = 0.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header degradado estilo tarjeta
            ProfileHeaderCard(
                title = displayName,
                subtitle = email,
                coins = coinsNet,
                lives = lives,
                scale = scale
            )

            // Info básica
            ListItem(
                leadingContent = { Icon(painterResource(android.R.drawable.ic_dialog_email), null) },
                headlineContent = { Text("Email") },
                supportingContent = { Text(email) }
            )
            Divider()

            Spacer(Modifier.height(8.s()))

            // ====== Métricas reales de tareas ======
            InfoRow("Tareas completadas", pillHeight) {
                NumeroRedondo(tareasCompletadas.toString(), chipSize)
            }
            InfoRow("Tareas incompletas", pillHeight) {
                NumeroRedondo(tareasIncompletas.toString(), chipSize)
            }

            // ---- DEUDA (solo lectura) ----
            InfoRow("Deuda", pillHeight) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        debt.toString(),
                        fontSize = (20 * scale).sp,
                        fontWeight = FontWeight.Bold,
                        color = GrayText
                    )
                    Spacer(Modifier.width(6.s()))
                    ChipRedondo("🧾", CoinBg, chipSize)
                }
            }

            Spacer(Modifier.height(18.s()))

            // Botones sesión (pill degradado)
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.s())
            ) {
                PillButton(
                    texto = "Cambiar de cuenta",
                    modifier = Modifier
                        .weight(1f)
                        .height(buttonHeight)
                ) {
                    scope.launch {
                        auth.logout()
                        nav.navigate(AppRuta.Login.ruta) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
                PillButton(
                    texto = "Salir",
                    modifier = Modifier
                        .weight(1f)
                        .height(buttonHeight)
                ) {
                    scope.launch {
                        auth.logout()
                        nav.navigate(AppRuta.Login.ruta) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.s()))

            Button(
                onClick = { nav.popBackStack() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(buttonHeight),
                shape = RoundedCornerShape(14.s())
            ) {
                Text("Volver", fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(8.s()))
        }
    }
}

/* ---------- Header de Perfil (tarjeta degradada) ---------- */
@Composable
private fun ProfileHeaderCard(
    title: String,
    subtitle: String,
    coins: Int,
    lives: Int,
    scale: Float
) {
    fun Int.s() = (this * scale).dp
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.s(), vertical = 12.s()),
        shape = RoundedCornerShape(26.s()),
        shadowElevation = 6.s(),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .background(Brush.verticalGradient(listOf(BlueStart, BlueEnd)))
                .padding(top = 16.s(), bottom = 18.s(), start = 16.s(), end = 16.s()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Icon(
                    painterResource(android.R.drawable.ic_media_previous),
                    contentDescription = null,
                    tint = Color.White
                )
                Text("Profile", color = Color.White, fontWeight = FontWeight.Bold)
                Icon(
                    painterResource(android.R.drawable.ic_menu_manage),
                    contentDescription = null,
                    tint = Color.White
                )
            }

            Spacer(Modifier.height(10.s()))
            Box(
                Modifier
                    .size(86.s())
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Text("🙂", fontSize = (40 * scale).sp, color = Color.White)
            }

            Spacer(Modifier.height(10.s()))
            Text(
                title,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (18 * scale).sp
            )
            Text(subtitle, color = Color.White.copy(alpha = 0.95f))

            Spacer(Modifier.height(12.s()))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(coins.toString(), color = Color.White, fontWeight = FontWeight.ExtraBold)
                    Text("Monedas", color = Color.White)
                }
                Divider(
                    color = Color.White.copy(alpha = 0.35f),
                    modifier = Modifier
                        .width(1.dp)
                        .height(22.s())
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(lives.toString(), color = Color.White, fontWeight = FontWeight.ExtraBold)
                    Text("Vidas", color = Color.White)
                }
            }
        }
    }
}

/* =========================
 *   Partes de la UI
 * ========================= */

@Composable
private fun InfoRow(
    etiqueta: String,
    pillHeight: Dp,
    trailing: @Composable RowScope.() -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .weight(1f)
                .height(pillHeight)
                .clip(RoundedCornerShape(28.dp))
                .background(ChipGray)
                .border(2.dp, SoftGray, RoundedCornerShape(28.dp)),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                etiqueta,
                modifier = Modifier.padding(start = 16.dp),
                fontWeight = FontWeight.SemiBold,
                color = GrayText
            )
        }
        Spacer(Modifier.width(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically, content = trailing)
    }
}

@Composable
private fun NumeroRedondo(texto: String, size: Dp) {
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(CoinBg)
            .border(2.dp, SoftGray, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(texto, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GrayText)
    }
}

@Composable
private fun ChipRedondo(texto: String, bg: Color, size: Dp) {
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(bg)
            .border(2.dp, SoftGray, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(texto, fontSize = 18.sp, textAlign = TextAlign.Center, color = GrayText)
    }
}

@Composable
private fun PillButton(
    texto: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.horizontalGradient(listOf(BlueStart, BlueEnd)))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(texto, color = Color.White, fontWeight = FontWeight.SemiBold)
    }
}
