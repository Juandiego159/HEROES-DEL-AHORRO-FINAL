package com.example.heroesdelahorro.ventanas.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.heroesdelahorro.memoria.datastore.HijoPrefs
import com.example.heroesdelahorro.memoria.repositorio.AuthRepo
import com.example.heroesdelahorro.memoria.repositorio.HijoFB
import com.example.heroesdelahorro.memoria.repositorio.HijoRepoFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import com.example.heroesdelahorro.pasillos.AppRuta

@Composable
fun VentanaSeleccionHijo(nav: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val auth = remember { AuthRepo() }
    val uidPadre = auth.uid ?: return

    val hijoRepo = remember(uidPadre) { HijoRepoFirestore(uidPadre) }
    val hijoPrefs = remember { HijoPrefs(context) }

    var hijos by remember { mutableStateOf<List<HijoFB>>(emptyList()) }
    var mostrarDialogo by remember { mutableStateOf(false) }
    var hijoEditando by remember { mutableStateOf<HijoFB?>(null) }

    // Colores de la vista
    val blueStart = Color(0xFF0A77FF)
    val blueEnd   = Color(0xFF0CB2FF)
    val fondoLila = Color(0xFFF5F0FF)

    // Cargar lista de hijos al entrar
    LaunchedEffect(uidPadre) {
        hijos = withContext(Dispatchers.IO) { hijoRepo.listar() }
    }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(blueStart, blueEnd)
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 18.dp)
            ) {
                Text(
                    text = "Selecciona un hijo",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "El padre puede crear, editar y eliminar hijos.",
                    color = Color.White.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(fondoLila)
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Botón agregar
            Button(
                onClick = {
                    hijoEditando = null
                    mostrarDialogo = true
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = blueStart,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(48.dp)
            ) {
                Text("Agregar hijo", fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(16.dp))

            if (hijos.isEmpty()) {
                // Mensaje cuando no hay hijos aún
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Aún no has registrado hijos.\nPulsa en \"Agregar hijo\" para iniciar.",
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        color = Color(0xFF7A6B9B)
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(hijos, key = { it.id }) { hijo ->
                        HijoCard(
                            hijo = hijo,
                            onUsar = {
                                scope.launch {
                                    hijoPrefs.setHijo(hijo.id, hijo.nombre)
                                    nav.navigate(AppRuta.Tareas.ruta) {
                                        popUpTo(AppRuta.SeleccionarHijo.ruta) { inclusive = true }
                                    }
                                }
                            },
                            onEditar = {
                                hijoEditando = hijo
                                mostrarDialogo = true
                            },
                            onEliminar = {
                                scope.launch {
                                    withContext(Dispatchers.IO) {
                                        hijoRepo.eliminar(hijo.id)
                                    }
                                    hijos = withContext(Dispatchers.IO) { hijoRepo.listar() }
                                }
                            },
                            blueStart = blueStart,
                            blueEnd = blueEnd
                        )
                    }
                }
            }
        }
    }

    // Diálogo para agregar / editar hijo
    if (mostrarDialogo) {
        DialogHijo(
            hijoInicial = hijoEditando,
            onDismiss = {
                mostrarDialogo = false
                hijoEditando = null
            },
            onGuardar = { nombre, edad, grado ->
                scope.launch {
                    if (hijoEditando == null) {
                        withContext(Dispatchers.IO) {
                            hijoRepo.agregar(nombre, edad, grado)
                        }
                    } else {
                        withContext(Dispatchers.IO) {
                            hijoRepo.actualizar(hijoEditando!!.id, nombre, edad, grado)
                        }
                    }
                    hijos = withContext(Dispatchers.IO) { hijoRepo.listar() }
                    mostrarDialogo = false
                    hijoEditando = null
                }
            }
        )
    }
}

@Composable
private fun HijoCard(
    hijo: HijoFB,
    onUsar: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit,
    blueStart: Color,
    blueEnd: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar con inicial
            val inicial = hijo.nombre.firstOrNull()?.uppercase() ?: "?"
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(blueStart, blueEnd)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = inicial,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    hijo.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Edad: ${hijo.edad}",   // 👈 SOLO edad, sin grado
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF6E6E6E)
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Botón "Usar"
                Button(
                    onClick = onUsar,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = blueEnd,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Usar", fontSize = MaterialTheme.typography.labelLarge.fontSize)
                }

                Spacer(Modifier.height(4.dp))

                Row {
                    TextButton(onClick = onEditar) {
                        Text("Editar", color = blueStart)
                    }
                    TextButton(onClick = onEliminar) {
                        Text("Eliminar", color = Color(0xFFE53935))
                    }
                }
            }
        }
    }
}

@Composable
private fun DialogHijo(
    hijoInicial: HijoFB?,
    onDismiss: () -> Unit,
    onGuardar: (String, Int, String) -> Unit   // seguimos pasando grado para no romper el repo
) {
    var nombre by remember { mutableStateOf(hijoInicial?.nombre ?: "") }
    var edadTexto by remember { mutableStateOf(hijoInicial?.edad?.toString() ?: "") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            tonalElevation = 10.dp,
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth()
            ) {
                // Título
                Text(
                    text = if (hijoInicial == null) "Nuevo hijo" else "Editar hijo",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Completa los datos de tu hijo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF757575)
                )

                Spacer(Modifier.height(12.dp))

                // Nombre
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(8.dp))

                // Edad
                OutlinedTextField(
                    value = edadTexto,
                    onValueChange = { edadTexto = it },
                    label = { Text("Edad") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(18.dp))

                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancelar")
                    }
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = {
                        val edad = edadTexto.toIntOrNull() ?: 0
                        if (nombre.isNotBlank() && edad > 0) {
                            val grado = ""   // ya no lo pedimos, lo mandamos vacío
                            onGuardar(nombre, edad, grado)
                        }
                    }) {
                        Text("Guardar")
                    }
                }
            }
        }
    }
}

