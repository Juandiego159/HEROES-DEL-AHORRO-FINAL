// app/src/main/java/com/example/heroesdelahorro/ventanas/tareas/VentanaTareas.kt
package com.example.heroesdelahorro.ventanas.tareas

import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import com.example.heroesdelahorro.memoria.repositorio.AuthRepo
import com.example.heroesdelahorro.memoria.repositorio.FirestoreRepo
import com.example.heroesdelahorro.memoria.repositorio.TareaFB
import com.example.heroesdelahorro.memoria.repositorio.TareaRepoFirestore
import com.example.heroesdelahorro.ui.theme.TaskDialog
import com.example.heroesdelahorro.ui.theme.parseFechaFlexible
import com.example.heroesdelahorro.ui.theme.parseHoraFlexible
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalDateTime

// ===== Paleta =====
private val BlueSelect  = Color(0xFF9FD0FF)
private val CardBg      = Color(0xFFF2F4F6)
private val PillStroke  = Color(0xFFAEB9C6)
private val BadgeBg     = Color(0xFFF3F5F7)
private val BadgeStroke = Color(0xFFD1D6DC)
private val TextDark    = Color(0xFF0F172A)
private val BonusCardBg = Color(0xFFFFF2BF)
private val CardStroke  = Color(0xFF1E293B)

// Ancho máximo del contenido para que se vea bien en S25 Ultra y emulador
private val MaxPhoneContentWidth = 430.dp

private const val REVIVIR_COST = 50
private const val REVIVIR_LIVES = 5
private const val DEBT_LIMIT = 150

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VentanaTareas(nav: NavController) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    // --- Auth + repos ---
    val auth = remember { AuthRepo() }
    val uid = auth.uid ?: return
    val tareasRepo = remember(uid) { TareaRepoFirestore(uid) }
    val walletRepo = remember(uid) { FirestoreRepo(uid) }

    // --- Estado tareas (realtime) ---
    var tareas by remember { mutableStateOf<List<TareaFB>>(emptyList()) }
    DisposableEffect(Unit) {
        val reg: ListenerRegistration = tareasRepo.listen { tareas = it }
        onDispose { reg.remove() }
    }

    // --- Wallet (realtime) ---
    var coins by remember { mutableStateOf(0) }
    var lives by remember { mutableStateOf(0) }
    var debt  by remember { mutableStateOf(0) }
    DisposableEffect(Unit) {
        val reg = walletRepo.listenWallet { w ->
            coins = w.coins
            lives = w.lives
            debt  = w.debt
        }
        onDispose { reg.remove() }
    }

    // --- Diálogo CREAR/EDITAR ---
    var showDialog by rememberSaveable { mutableStateOf(false) }
    var dialogMode by rememberSaveable { mutableStateOf("CREAR") }
    var editItem by remember { mutableStateOf<TareaFB?>(null) }
    var fTitle by rememberSaveable { mutableStateOf("") }
    var fDate  by rememberSaveable { mutableStateOf("") }
    var fTime  by rememberSaveable { mutableStateOf("") }
    var fReward by rememberSaveable { mutableStateOf(10) }

    // --- Popups ---
    var showRevivir by rememberSaveable { mutableStateOf(false) }
    var showBono by rememberSaveable { mutableStateOf(false) }
    var bonoMonto by rememberSaveable { mutableStateOf(0) }
    var showTiempoTerminado by rememberSaveable { mutableStateOf(false) }

    // --- Agrupación por fecha ---
    val pendientes   = remember(tareas) { tareas.filter { !it.completada } }
    val completadas  = remember(tareas) { tareas.filter { it.completada } }
    val (anteriores, hoy, futuro) = remember(pendientes) {
        val a = mutableListOf<TareaFB>()
        val h = mutableListOf<TareaFB>()
        val f = mutableListOf<TareaFB>()
        val today = LocalDate.now()
        pendientes.forEach { t ->
            val d = parseFechaFlexible(t.fecha)
            when {
                d == null         -> f += t
                d.isBefore(today) -> a += t
                d.isAfter(today)  -> f += t
                else              -> h += t
            }
        }
        Triple(a, h, f)
    }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    dialogMode = "CREAR"; editItem = null
                    fTitle = ""; fDate = ""; fTime = ""; fReward = 10
                    showDialog = true
                },
                containerColor = BlueSelect
            ) {
                Icon(
                    Icons.Filled.Add,
                    contentDescription = "Agregar",
                    tint = Color.White
                )
            }
        }
    ) { inner ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner),
            contentAlignment = Alignment.TopCenter
        ) {
            // Contenido centrado y limitado en ancho (igual estilo que perfil)
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = MaxPhoneContentWidth)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {

                    fun dentroDePlazo(fechaStr: String, horaStr: String): Pair<Boolean, String?> {
                        val fecha = parseFechaFlexible(fechaStr) ?: return false to "Fecha inválida: '$fechaStr'"
                        val hora  = parseHoraFlexible(horaStr)   ?: return false to "Hora inválida: '$horaStr'"
                        val limite = fecha.atTime(hora)
                        val ahora  = LocalDateTime.now()
                        return (!ahora.isAfter(limite)) to null
                    }

                    fun handleCheck(task: TareaFB, checked: Boolean) {
                        if (!checked || task.completada) return
                        scope.launch {
                            // 1. Marcar como completada
                            withContext(Dispatchers.IO) {
                                tareasRepo.marcarCompletada(task.id, true)
                            }

                            // 2. Validar si está dentro de tiempo
                            val (enPlazo, _) = dentroDePlazo(task.fecha, task.hora)
                            if (!enPlazo) {
                                // ❌ Fuera de tiempo → cuadro de tiempo terminado
                                showTiempoTerminado = true
                            } else {
                                // ✅ En plazo → mostrar bono
                                val monto = task.puntos
                                if (monto > 0) {
                                    bonoMonto = monto
                                    showBono = true
                                } else {
                                    Toast.makeText(ctx, "Sin puntos asignados.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    }

                    // Hoy
                    if (hoy.isNotEmpty()) {
                        item { SeccionHeader("Hoy") }
                        items(hoy, key = { it.id }) { task ->
                            TaskRow(
                                task = task,
                                onClick = {
                                    dialogMode = "EDITAR"; editItem = task
                                    fTitle = task.titulo
                                    fDate = task.fecha
                                    fTime = task.hora
                                    fReward = task.puntos
                                    showDialog = true
                                },
                                onDelete = {
                                    scope.launch {
                                        withContext(Dispatchers.IO) { tareasRepo.eliminar(task.id) }
                                    }
                                },
                                onCheck = { isChecked ->
                                    if (lives <= 0) showRevivir = true else handleCheck(task, isChecked)
                                }
                            )
                        }
                    }
                    // Anterior
                    if (anteriores.isNotEmpty()) {
                        item { SeccionHeader("Anterior") }
                        items(anteriores, key = { it.id }) { task ->
                            TaskRow(
                                task = task,
                                onClick = {
                                    dialogMode = "EDITAR"; editItem = task
                                    fTitle = task.titulo
                                    fDate = task.fecha
                                    fTime = task.hora
                                    fReward = task.puntos
                                    showDialog = true
                                },
                                onDelete = {
                                    scope.launch {
                                        withContext(Dispatchers.IO) { tareasRepo.eliminar(task.id) }
                                    }
                                },
                                onCheck = { isChecked ->
                                    if (lives <= 0) showRevivir = true else handleCheck(task, isChecked)
                                }
                            )
                        }
                    }
                    // Futuro
                    if (futuro.isNotEmpty()) {
                        item { SeccionHeader("Futuro") }
                        items(futuro, key = { it.id }) { task ->
                            TaskRow(
                                task = task,
                                onClick = {
                                    dialogMode = "EDITAR"; editItem = task
                                    fTitle = task.titulo
                                    fDate = task.fecha
                                    fTime = task.hora
                                    fReward = task.puntos
                                    showDialog = true
                                },
                                onDelete = {
                                    scope.launch {
                                        withContext(Dispatchers.IO) { tareasRepo.eliminar(task.id) }
                                    }
                                },
                                onCheck = { isChecked ->
                                    if (lives <= 0) showRevivir = true else handleCheck(task, isChecked)
                                }
                            )
                        }
                    }

                    // Completadas
                    if (completadas.isNotEmpty()) {
                        item { SeccionHeader("Completadas") }
                        items(completadas, key = { it.id }) { task ->
                            TaskRow(
                                task = task,
                                onClick = { /* opcional editar completadas */ },
                                onDelete = {
                                    scope.launch {
                                        withContext(Dispatchers.IO) { tareasRepo.eliminar(task.id) }
                                    }
                                },
                                onCheck = { checked ->
                                    scope.launch {
                                        withContext(Dispatchers.IO) {
                                            tareasRepo.marcarCompletada(task.id, checked)
                                        }
                                    }
                                }
                            )
                        }
                    }

                    if (pendientes.isEmpty() && completadas.isEmpty()) {
                        item {
                            Text(
                                text = "No hay tareas. ¡Crea la primera con el botón +!",
                                color = TextDark,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }
                    }
                }
            }

            // === Popups flotando encima del contenido ===

            // ⏰ TIEMPO TERMINADO: resta 1 vida y si quedas en 0 → Revivir
            if (showTiempoTerminado) {
                TiempoTerminadoPopup(
                    onAceptar = {
                        scope.launch {
                            withContext(Dispatchers.IO) { walletRepo.addLives(-1) }
                        }
                        showTiempoTerminado = false

                        // Si al restar una vida ya te quedas en 0 o menos → mostrar Revivir
                        if (lives - 1 <= 0) {
                            showRevivir = true
                        }
                    },
                    onDismiss = { showTiempoTerminado = false }
                )
            }

            // 💀 SIN VIDAS: popup para revivir
            if (showRevivir) {
                RevivirPopup(
                    cost = REVIVIR_COST,
                    vidas = REVIVIR_LIVES,
                    coins = coins,
                    canBorrow = true,
                    debt = debt,
                    debtLimit = DEBT_LIMIT,
                    onComprar = {
                        scope.launch {
                            val ok = withContext(Dispatchers.IO) {
                                walletRepo.trySpendWithDebt(REVIVIR_COST, DEBT_LIMIT)
                            }
                            if (ok) {
                                withContext(Dispatchers.IO) { walletRepo.addLives(REVIVIR_LIVES) }
                                Toast.makeText(ctx, "+$REVIVIR_LIVES vidas añadidas", Toast.LENGTH_SHORT).show()
                                showRevivir = false
                            } else {
                                Toast.makeText(
                                    ctx,
                                    "No tienes saldo ni crédito disponible (límite de deuda).",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    },
                    onClose = { showRevivir = false }
                )
            }

            // 💰 BONO: suma monedas y cierra
            if (showBono) {
                BonoPopup(
                    monto = bonoMonto,
                    onCobrar = {
                        scope.launch {
                            withContext(Dispatchers.IO) {
                                walletRepo.abonarPagandoDeudaPrimero(bonoMonto)
                            }
                        }
                        Toast.makeText(ctx, "+$bonoMonto monedas añadidas", Toast.LENGTH_SHORT).show()
                        showBono = false
                    },
                    onDismiss = { showBono = false }
                )
            }
        }
    }

    // === Diálogo Crear/Editar ===
    if (showDialog) {
        TaskDialog(
            mode = dialogMode,
            title = fTitle, onTitle = { fTitle = it },
            date  = fDate,  onDate  = { fDate  = it },
            time  = fTime,  onTime  = { fTime  = it },
            reward = fReward, onReward = { fReward = it },
            onDismiss = { showDialog = false },
            onConfirm = {
                if (fTitle.isBlank() || fDate.isBlank() || fTime.isBlank()) {
                    Toast.makeText(ctx, "Completa título, fecha y hora", Toast.LENGTH_SHORT).show()
                    return@TaskDialog
                }
                scope.launch {
                    withContext(Dispatchers.IO) {
                        if (dialogMode == "CREAR") {
                            tareasRepo.crear(
                                TareaFB(
                                    titulo = fTitle.trim(),
                                    fecha  = fDate.trim(),
                                    hora   = fTime.trim(),
                                    puntos = fReward,
                                    completada = false
                                )
                            )
                        } else {
                            editItem?.let { old ->
                                tareasRepo.actualizar(
                                    old.id,
                                    old.copy(
                                        titulo = fTitle.trim(),
                                        fecha  = fDate.trim(),
                                        hora   = fTime.trim(),
                                        puntos = fReward
                                    )
                                )
                            }
                        }
                    }
                    showDialog = false
                }
            }
        )
    }
}

/* ======= Popups & componentes visuales ======= */
@Composable
private fun BonoPopup(
    monto: Int,
    onCobrar: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            tonalElevation = 10.dp,
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .widthIn(min = 260.dp, max = 380.dp)
                    .wrapContentHeight()
            ) {
                // ===== HEADER con degradado azul (igual estilo que login / TaskDialog) =====
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF0A77FF), // mismo BlueStart de tu login
                                    Color(0xFF0CB2FF)  // mismo BlueEnd de tu login
                                )
                            )
                        )
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Icono redondo blanco translúcido (igual estilo TaskDialog)
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = "💰",
                                fontSize = 26.sp,
                                modifier = Modifier.padding(8.dp)
                            )
                        }

                        Spacer(Modifier.width(12.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "¡Misión completada!",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Has desbloqueado nuevas monedas",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }

                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Cerrar",
                                tint = Color.White
                            )
                        }
                    }
                }

                // ===== CUERPO (fondo suave como tu app) =====
                Column(
                    modifier = Modifier
                        .background(Color(0xFFF3F6FF)) // SoftBg
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "¡Felicidades!",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextDark
                    )
                    Spacer(Modifier.height(6.dp))
                    Text("😃", fontSize = 56.sp)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Has ganado un bono de monedas por cumplir tu misión a tiempo.",
                        fontSize = 14.sp,
                        color = TextDark.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(18.dp))

                    // Tarjeta del monto del bono (igual estilo de tarjetas de tareas)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(BonusCardBg, RoundedCornerShape(16.dp))
                            .border(2.dp, CardStroke, RoundedCornerShape(16.dp))
                            .padding(vertical = 14.dp, horizontal = 18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Bono recibido",
                                fontSize = 14.sp,
                                color = TextDark.copy(alpha = 0.8f)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "+ $monto monedas",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextDark
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    // Botón principal (mismo estilo de botones azules de tu app)
                    Button(
                        onClick = onCobrar,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 44.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0A77FF), // mismo azul fuerte
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = "Cobrar y sumar al monedero",
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(Modifier.height(4.dp))

                    TextButton(onClick = onDismiss) {
                        Text(
                            text = "Cerrar",
                            color = TextDark.copy(alpha = 0.7f),
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun TiempoTerminadoPopup(
    onAceptar: () -> Unit,
    onDismiss: () -> Unit
) {
    val BgSoft     = Color(0xFFFFEFEF)
    val RedText    = Color(0xFFE57373)
    val LossCardBg = Color(0xFFFFE2E2)
    val CardStroke = Color(0xFF1E293B)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 6.dp,
            color = BgSoft
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .widthIn(min = 260.dp)
                    .wrapContentHeight(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Cerrar", tint = TextDark)
                    }
                }
                Text(
                    "Lo siento…",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = RedText
                )
                Spacer(Modifier.height(10.dp))
                Text("😢", fontSize = 72.sp)
                Spacer(Modifier.height(10.dp))
                Text(
                    "El tiempo ha culminado",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = RedText
                )
                Spacer(Modifier.height(20.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(LossCardBg, RoundedCornerShape(12.dp))
                        .border(2.dp, CardStroke, RoundedCornerShape(12.dp))
                        .padding(vertical = 12.dp, horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Fuera de tiempo",
                        fontWeight = FontWeight.SemiBold,
                        color = TextDark,
                        fontSize = 18.sp
                    )
                }
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onAceptar,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFCDD2))
                ) {
                    Text("Entendido", color = TextDark, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(4.dp))
            }
        }
    }
}

@Composable
private fun RevivirPopup(
    cost: Int,
    vidas: Int,
    coins: Int,
    canBorrow: Boolean,
    debt: Int,
    debtLimit: Int,
    onComprar: () -> Unit,
    onClose: () -> Unit
) {
    val puedeComprar = coins >= cost || canBorrow
    val coinsDisplay = coins - debt
    Dialog(onDismissRequest = onClose) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 6.dp,
            color = CardBg
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .widthIn(min = 260.dp)
                    .wrapContentHeight(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Filled.Close, contentDescription = "Cerrar", tint = TextDark)
                    }
                }
                repeat(2) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        repeat(7) { Text("💧", fontSize = 18.sp) }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Ups…",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFCF2E2E),
                    style = LocalTextStyle.current.copy(
                        shadow = Shadow(color = Color.White, blurRadius = 12f)
                    )
                )
                Spacer(Modifier.height(6.dp))
                Text("😭", fontSize = 72.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    "¡Te quedaste sin vidas!",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFCF2E2E),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(18.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BonusCardBg, RoundedCornerShape(12.dp))
                        .border(2.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp))
                        .padding(vertical = 12.dp, horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "revivir = $ $cost",
                        fontWeight = FontWeight.SemiBold,
                        color = TextDark,
                        fontSize = 18.sp
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "💰 Monedas: $coinsDisplay  ·  🧾 Deuda: $debt / $debtLimit",
                    fontSize = 13.sp,
                    color = TextDark
                )
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = onComprar,
                    enabled = puedeComprar,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (puedeComprar) BlueSelect else Color(0xFFCBD5E1),
                        contentColor = TextDark
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Comprar $vidas vidas", fontWeight = FontWeight.SemiBold)
                }
                if (!puedeComprar) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Sin monedas ni crédito suficiente (límite de deuda).",
                        color = Color(0xFFB91C1C),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                } else if (coins < cost) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Se usará crédito y se sumará a tu deuda.",
                        color = TextDark.copy(alpha = 0.8f),
                        fontSize = 13.sp
                    )
                }
                Spacer(Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun SeccionHeader(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text, color = TextDark, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.width(6.dp))
        Box(
            Modifier
                .size(8.dp)
                .background(Color(0xFFBFC6CF), CircleShape)
        )
    }
}

@Composable
private fun TaskRow(
    task: TareaFB,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onCheck: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(16.dp))
            .border(2.dp, PillStroke, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = task.completada,
            onCheckedChange = { nuevo ->
                if (!task.completada && nuevo) onCheck(true)
            },
            enabled = !task.completada,
            colors = CheckboxDefaults.colors(
                checkedColor = BlueSelect,
                uncheckedColor = PillStroke,
                checkmarkColor = TextDark
            )
        )

        Spacer(Modifier.width(10.dp))

        val titleStyle: TextStyle =
            if (task.completada)
                LocalTextStyle.current.copy(
                    color = TextDark.copy(alpha = 0.55f),
                    textDecoration = TextDecoration.LineThrough
                )
            else LocalTextStyle.current

        Text(
            text = task.titulo,
            style = titleStyle,
            fontSize = 15.sp,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.width(10.dp))

        val alpha = if (task.completada) 0.55f else 1f
        Column(
            modifier = Modifier
                .background(BadgeBg.copy(alpha = alpha), RoundedCornerShape(14.dp))
                .border(2.dp, BadgeStroke.copy(alpha = alpha), RoundedCornerShape(14.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(task.fecha, color = TextDark.copy(alpha = alpha), fontSize = 12.sp)
            Text(task.hora,  color = TextDark.copy(alpha = alpha), fontSize = 12.sp)
        }

        IconButton(onClick = onDelete) {
            Icon(
                Icons.Filled.Delete,
                contentDescription = "Eliminar",
                tint = Color(0xFFD22F2F)
            )
        }
    }
}
