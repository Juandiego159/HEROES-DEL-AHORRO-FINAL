// app/src/main/java/com/example/heroesdelahorro/ui/theme/TaskDialogs.kt
package com.example.heroesdelahorro.ui.theme

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.unit.dp
import java.time.*
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.util.Locale
import androidx.compose.ui.text.input.KeyboardType

import androidx.compose.ui.focus.onFocusChanged

// ================= PALETA AZUL (COHERENTE CON LOGIN / MENÚ) =================
private val BlueStart = Color(0xFF0A77FF)
private val BlueEnd   = Color(0xFF0CB2FF)
private val TextDark  = Color(0xFF0F172A)
private val SoftBg    = Color(0xFFF3F6FF)
private val ChipBg    = Color(0xFFE3EEFF)

// ================= Parsers compartidos =================
@RequiresApi(Build.VERSION_CODES.O)
val DATE_FORMATS: List<DateTimeFormatter> = listOf(
    "dd-MM-yy", "dd/MM/yy", "dd-MM-yyyy", "dd/MM/yyyy"
).map { DateTimeFormatter.ofPattern(it) }

@RequiresApi(Build.VERSION_CODES.O)
fun parseFechaFlexible(s: String): LocalDate? {
    val t = s.trim()
    for (f in DATE_FORMATS) {
        runCatching { return LocalDate.parse(t, f) }.getOrNull()
    }
    return null
}

@RequiresApi(Build.VERSION_CODES.O)
fun parseHoraFlexible(raw: String): LocalTime? {
    val txt = raw.trim()
        .replace('\u00A0', ' ')
        .replace(Regex("\\s+"), " ")
        .replace("a. m.", "AM", true)
        .replace("p. m.", "PM", true)

    val f12a = DateTimeFormatterBuilder()
        .parseCaseInsensitive()
        .appendPattern("h:mm a")
        .toFormatter(Locale.US)

    val f12b = DateTimeFormatterBuilder()
        .parseCaseInsensitive()
        .appendPattern("hh:mm a")
        .toFormatter(Locale.US)

    val f24 = DateTimeFormatterBuilder()
        .parseCaseInsensitive()
        .appendPattern("HH:mm")
        .toFormatter(Locale.US)

    val noSp = txt.replace("AM", " AM").replace("PM", " PM")

    return runCatching { LocalTime.parse(txt, f12a) }.getOrNull()
        ?: runCatching { LocalTime.parse(txt, f12b) }.getOrNull()
        ?: runCatching { LocalTime.parse(noSp, f12a) }.getOrNull()
        ?: runCatching { LocalTime.parse(txt, f24) }.getOrNull()
}

// ================= Diálogos compartidos =================
@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDialog(
    mode: String,
    title: String, onTitle: (String) -> Unit,
    date: String,  onDate:  (String) -> Unit,
    time: String,  onTime:  (String) -> Unit,
    reward: Int = 10,
    onReward: (Int) -> Unit = {},
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    var openDatePicker by remember { mutableStateOf(false) }
    var openTimePicker by remember { mutableStateOf(false) }
    var rewardText by remember { mutableStateOf(reward.toString()) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            tonalElevation = 10.dp,
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .padding(0.dp)
                    .widthIn(max = 380.dp)
            ) {
                // --------- HEADER con degradado azul, icono y título ----------
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(BlueStart, BlueEnd))
                        )
                        .padding(horizontal = 18.dp, vertical = 16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.15f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CalendarMonth,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(26.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (mode == "CREAR") "Nueva misión" else "Editar misión",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                text = "Organiza tus tareas y gana más monedas",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                // --------- CUERPO BLANCO CON CAMPOS ----------
                Column(
                    modifier = Modifier
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Título
                    OutlinedTextField(
                        value = title,
                        onValueChange = onTitle,
                        label = { Text("Título de la misión") },
                        placeholder = { Text("Ej. Ordenar mi cuarto") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BlueStart,
                            unfocusedBorderColor = ChipBg,
                            cursorColor = BlueStart,
                            focusedLabelColor = BlueStart
                        )
                    )

                    // Fecha
                    OutlinedTextField(
                        value = date,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Fecha (dd-MM-yy)") },
                        placeholder = { Text("Toca para elegir fecha") },
                        trailingIcon = {
                            IconButton(onClick = { openDatePicker = true }) {
                                Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = BlueStart)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { openDatePicker = true },
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BlueStart,
                            unfocusedBorderColor = ChipBg,
                            cursorColor = BlueStart,
                            focusedLabelColor = BlueStart
                        )
                    )

                    // Hora
                    OutlinedTextField(
                        value = time,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Hora (hh:mm a o HH:mm)") },
                        placeholder = { Text("Toca para elegir hora") },
                        trailingIcon = {
                            IconButton(onClick = { openTimePicker = true }) {
                                Icon(Icons.Filled.AccessTime, contentDescription = null, tint = BlueStart)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { openTimePicker = true },
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BlueStart,
                            unfocusedBorderColor = ChipBg,
                            cursorColor = BlueStart,
                            focusedLabelColor = BlueStart
                        )
                    )

                    LaunchedEffect(reward) {
                        rewardText = reward.toString()
                    }

// --------- 💰 Recompensa: igual que "título de la misión", pero numérico ---------
                    OutlinedTextField(
                        value = rewardText,
                        onValueChange = { txt ->
                            // Aceptamos solo dígitos
                            val limpio = txt.filter { it.isDigit() }

                            // Actualizamos lo que ve el usuario
                            rewardText = limpio

                            // Si hay algo escrito, actualizamos el Int
                            if (limpio.isNotEmpty()) {
                                onReward(limpio.toInt())
                            }
                            // Si está vacío, NO ponemos 0 todavía, lo hacemos
                            // cuando pierda el foco (para que pueda quedar en blanco mientras escribe)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                            .onFocusChanged { focusState ->
                                // Cuando el usuario cierra el teclado / sale del campo
                                if (!focusState.isFocused) {
                                    if (rewardText.isBlank()) {
                                        rewardText = "0"   // mostramos 0
                                        onReward(0)        // informamos 0 al modelo
                                    }
                                }
                            },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        label = { Text("Recompensa de la misión (monedas)") },
                        placeholder = { Text("Ej. 10") },
                        trailingIcon = { Text("💰") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BlueStart,   // mismos colores que tu campo "título"
                            unfocusedBorderColor = ChipBg,
                            cursorColor = BlueStart,
                            focusedLabelColor = BlueStart
                        ),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        )
                    )



                    // --------- Botones de acción ---------
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("Cancelar", color = TextDark.copy(alpha = 0.8f))
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = {
                                // 1️⃣ Primero guardas la misión
                                onConfirm()
                                // 2️⃣ Luego cierras el diálogo
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BlueStart,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Text(if (mode == "CREAR") "Guardar misión" else "Actualizar")
                        }

                    }
                }
            }
        }
    }

    // Diálogos de fecha / hora
    if (openDatePicker) {
        WhiteBlueDatePickerDialog(
            onPick = {
                onDate(it)
                openDatePicker = false
            },
            onDismiss = { openDatePicker = false }
        )
    }
    if (openTimePicker) {
        WhiteBlueTimePickerDialog(
            onPick = {
                onTime(it)
                openTimePicker = false
            },
            onDismiss = { openTimePicker = false }
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhiteBlueDatePickerDialog(
    onPick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val state = rememberDatePickerState()

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                state.selectedDateMillis?.let { millis ->
                    val ld = Instant.ofEpochMilli(millis)
                        .atZone(ZoneOffset.UTC)
                        .toLocalDate()
                    onPick(ld.format(DateTimeFormatter.ofPattern("dd-MM-yy")))
                }
                onDismiss()
            }) {
                Text("Aceptar", color = BlueStart)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TextDark.copy(alpha = 0.8f))
            }
        },
        colors = DatePickerDefaults.colors(
            containerColor = Color.White,
            titleContentColor = TextDark,
            headlineContentColor = TextDark,
            weekdayContentColor = BlueStart,
            subheadContentColor = TextDark,
            yearContentColor = TextDark,
            currentYearContentColor = BlueStart,
            selectedYearContainerColor = BlueStart,
            selectedYearContentColor = Color.White,
            dayContentColor = TextDark,
            selectedDayContainerColor = BlueStart,
            selectedDayContentColor = Color.White,
            todayDateBorderColor = BlueStart
        )
    ) {
        DatePicker(
            state = state,
            showModeToggle = false
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhiteBlueTimePickerDialog(
    onPick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val now = LocalTime.now()
    val s = rememberTimePickerState(
        initialHour = if (now.hour == 0) 12 else if (now.hour > 12) now.hour - 12 else now.hour,
        initialMinute = now.minute,
        is24Hour = false
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 8.dp,
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .widthIn(max = 320.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Elige la hora",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextDark
                )
                Spacer(Modifier.height(12.dp))
                TimePicker(
                    state = s,
                    colors = TimePickerDefaults.colors(
                        containerColor = Color.White,
                        clockDialColor = BlueStart.copy(alpha = 0.08f),
                        selectorColor = BlueStart,
                        periodSelectorBorderColor = BlueStart.copy(alpha = 0.5f),
                        periodSelectorSelectedContainerColor = BlueStart,
                        periodSelectorSelectedContentColor = Color.White
                    )
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancelar", color = TextDark.copy(alpha = 0.8f))
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val h = s.hour
                            val m = s.minute
                            val amPm = if (h < 12) "AM" else "PM"
                            val h12 = when {
                                h == 0 -> 12
                                h > 12 -> h - 12
                                else -> h
                            }
                            onPick(String.format("%02d:%02d %s", h12, m, amPm))
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BlueStart,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Text("Aceptar")
                    }
                }
            }
        }
    }
}
