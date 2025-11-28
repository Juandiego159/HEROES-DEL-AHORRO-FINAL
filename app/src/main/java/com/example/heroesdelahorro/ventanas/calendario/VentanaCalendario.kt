// app/src/main/java/com/example/heroesdelahorro/ventanas/calendario/VentanaCalendario.kt
package com.example.heroesdelahorro.ventanas.calendario

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.heroesdelahorro.memoria.repositorio.AuthRepo
import com.example.heroesdelahorro.memoria.repositorio.TareaFB
import com.example.heroesdelahorro.memoria.repositorio.TareaRepoFirestore
import com.example.heroesdelahorro.ui.theme.DATE_FORMATS
import com.example.heroesdelahorro.ui.theme.TaskDialog
import com.example.heroesdelahorro.ui.theme.parseFechaFlexible
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

/* ===== Colores coherentes con el resto de la app ===== */
private val BlueStart = Color(0xFF0A77FF)
private val BlueEnd   = Color(0xFF0CB2FF)
private val WhiteBg   = Color(0xFFF5F7FF)
private val CardStroke = Color(0xFFE0E7FF)
private val TextDark   = Color(0xFF0F172A)
private val TextMuted  = Color(0xFF64748B)
private val DaySelectedBg = Color(0xFFE0F2FF)
private val DayDot      = Color(0xFF2563EB)
private val diasCortos = listOf("Dom","Lun","Mar","Mié","Jue","Vie","Sáb")

// Para que el calendario no se haga gigante en teléfonos muy anchos
private val MaxPhoneContentWidth = 430.dp

/* ===== VM simple para estado del mes / día ===== */
class CalendarVM {
    var currentMonth by mutableStateOf(YearMonth.now())
    var selectedDate by mutableStateOf(LocalDate.now())
    fun goPrevMonth() { currentMonth = currentMonth.minusMonths(1) }
    fun goNextMonth() { currentMonth = currentMonth.plusMonths(1) }
    fun select(date: LocalDate) { selectedDate = date }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun VentanaCalendario(nav: NavController) {
    val vm = remember { CalendarVM() }

    // ---------- Auth + Firestore ----------
    val auth = remember { AuthRepo() }
    val uid = auth.uid ?: return
    val tareasRepo = remember(uid) { TareaRepoFirestore(uid) }

    // ---------- Estado de tareas desde Firestore ----------
    var tareas by remember { mutableStateOf<List<TareaFB>>(emptyList()) }
    DisposableEffect(Unit) {
        val reg: ListenerRegistration = tareasRepo.listen { tareas = it }
        onDispose { reg.remove() }
    }

    // Mapa fecha(LocalDate) -> tareas
    val tareasPorFecha: Map<LocalDate, List<TareaFB>> = remember(tareas) {
        tareas.groupBy { t -> parseFechaFlexible(t.fecha) ?: LocalDate.MIN }
            .filterKeys { it != LocalDate.MIN }
    }

    // ---------- Estados de diálogos ----------
    var showDayDialog by remember { mutableStateOf(false) }     // lista de tareas del día
    var showCreateDialog by remember { mutableStateOf(false) }  // TaskDialog para crear

    // Campos para creación
    var fTitle by remember { mutableStateOf("") }
    var fDate  by remember { mutableStateOf("") }
    var fTime  by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WhiteBg),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = MaxPhoneContentWidth)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            /* ========= HEADER con degradado azul ========= */
            Surface(
                shape = RoundedCornerShape(22.dp),
                tonalElevation = 4.dp,
                color = Color.Transparent,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(listOf(BlueStart, BlueEnd))
                        )
                        .fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 18.dp, vertical = 14.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { nav.popBackStack() }) {
                            Icon(
                                imageVector = Icons.Filled.ArrowBack,
                                contentDescription = "Volver",
                                tint = Color.White
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Column {
                            Text(
                                text = "Calendario de misiones",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = monthTitle(vm.currentMonth),
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 13.sp
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.16f),
                                shadowElevation = 0.dp,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clickable { vm.goPrevMonth() }
                                ) {
                                    Text("◀", color = Color.White, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.16f),
                                shadowElevation = 0.dp,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clickable { vm.goNextMonth() }
                                ) {
                                    Text("▶", color = Color.White, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }

            /* ========= TARJETA DEL CALENDARIO ========= */
            Surface(
                shape = RoundedCornerShape(20.dp),
                tonalElevation = 3.dp,
                color = Color.White,
                border = ButtonDefaults.outlinedButtonBorder(true)
                    .copy(width = 1.dp, brush = androidx.compose.ui.graphics.SolidColor(CardStroke)),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .padding(14.dp)
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Días de la semana
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        diasCortos.forEach {
                            Text(
                                it,
                                color = TextMuted,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.width(32.dp)
                            )
                        }
                    }

                    // Cálculo de días a pintar
                    val month = vm.currentMonth
                    val firstDay = month.atDay(1)
                    val leading = (firstDay.dayOfWeek.value % 7)  // huecos previos
                    val days = month.lengthOfMonth()

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(7),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // espacios en blanco antes del día 1
                        items(leading) {
                            Box(Modifier.size(36.dp)) {}
                        }

                        // días del mes
                        items(days) { idx ->
                            val date = month.atDay(idx + 1)
                            val selected = date == vm.selectedDate
                            val tareasDia = tareasPorFecha[date].orEmpty()
                            val tieneTareas = tareasDia.isNotEmpty()

                            Column(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (selected) DaySelectedBg
                                        else Color.White
                                    )
                                    .clickable {
                                        vm.select(date)
                                        showDayDialog = true
                                    }
                                    .padding(2.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    color = TextDark,
                                    fontSize = 13.sp
                                )
                                if (tieneTareas) {
                                    Box(
                                        Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(DayDot)
                                    )
                                }
                            }
                        }
                    }

                    // Botón flotante mini dentro de la tarjeta
                    Box(Modifier.fillMaxSize()) {
                        FloatingActionButton(
                            onClick = {
                                fTitle = ""
                                fDate  = vm.selectedDate.format(DATE_FORMATS.first())
                                fTime  = now12h()
                                showCreateDialog = true
                            },
                            containerColor = BlueStart,
                            modifier = Modifier.align(Alignment.BottomEnd)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "Nueva tarea",
                                    tint = Color.White
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Nueva",
                                    color = Color.White,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    /* ========= Diálogo resumen del día ========= */
    if (showDayDialog) {
        val fechaSel = vm.selectedDate
        val tareasDelDia = tareasPorFecha[fechaSel].orEmpty()

        AlertDialog(
            onDismissRequest = { showDayDialog = false },
            title = { Text("Tareas — ${fullDate(fechaSel)}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (tareasDelDia.isEmpty()) {
                        Text(
                            "No hay tareas para esta fecha.",
                            color = TextMuted,
                            fontSize = 14.sp
                        )
                    } else {
                        tareasDelDia.forEach { t ->
                            Text(
                                "• ${t.titulo}  (${t.hora})",
                                fontSize = 14.sp,
                                color = TextDark
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDayDialog = false }) {
                    Text("Cerrar")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    fTitle = ""
                    fDate  = fechaSel.format(DATE_FORMATS.first())
                    fTime  = now12h()
                    showDayDialog = false
                    showCreateDialog = true
                }) {
                    Text("Agregar tarea")
                }
            }
        )
    }

    /* ========= TaskDialog para CREAR tarea ========= */
    if (showCreateDialog) {
        TaskDialog(
            mode = "CREAR",
            title = fTitle, onTitle = { fTitle = it },
            date  = fDate,  onDate  = { fDate  = it },
            time  = fTime,  onTime  = { fTime  = it },
            onDismiss = { showCreateDialog = false },
            onConfirm = {
                if (fTitle.isBlank() || fDate.isBlank() || fTime.isBlank()) {
                    return@TaskDialog
                }
                scope.launch {
                    withContext(Dispatchers.IO) {
                        tareasRepo.crear(
                            TareaFB(
                                titulo = fTitle.trim(),
                                fecha  = fDate.trim(),
                                hora   = fTime.trim(),
                                puntos = 10,
                                completada = false
                            )
                        )
                    }
                    showCreateDialog = false
                }
            }
        )
    }
}

/* ===== Helpers ===== */
private fun monthTitle(ym: YearMonth): String {
    val loc = Locale("es", "PE")
    val name = ym.month.getDisplayName(TextStyle.FULL, loc)
    return "${name.replaceFirstChar { it.titlecase(loc) }} ${ym.year}"
}

private fun fullDate(d: LocalDate): String {
    val loc = Locale("es", "PE")
    val m = d.month.getDisplayName(TextStyle.FULL, loc)
    return "${d.dayOfMonth} de $m de ${d.year}"
}

// Hora actual formateada 12h "hh:mm AM/PM"
private fun now12h(): String {
    val t = LocalTime.now()
    val h12 = when {
        t.hour == 0 -> 12
        t.hour > 12 -> t.hour - 12
        else -> t.hour
    }
    val ampm = if (t.hour < 12) "AM" else "PM"
    return String.format("%02d:%02d %s", h12, t.minute, ampm)
}
