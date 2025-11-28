package com.example.heroesdelahorro.ventanas.tienda

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.heroesdelahorro.memoria.repositorio.AuthRepo
import com.example.heroesdelahorro.memoria.repositorio.FirestoreRepo
import com.example.heroesdelahorro.memoria.repositorio.ProductoFB
import com.example.heroesdelahorro.memoria.repositorio.ProductoRepoFirestore
import com.example.heroesdelahorro.memoria.storage.ImageStore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.foundation.text.KeyboardOptions

@Composable
fun VentanaTienda(nav: NavController) {
    val context = LocalContext.current

    // Repos
    val auth = remember { AuthRepo() }
    val uid = auth.uid ?: return                     // si no hay sesión, no mostramos nada
    val tiendaRepo = remember(uid) { ProductoRepoFirestore(uid) }
    val walletRepo = remember(uid) { FirestoreRepo(uid) }
    val scope = rememberCoroutineScope()

    // Estado principal
    var productos by remember { mutableStateOf<List<ProductoFB>>(emptyList()) }
    var coins by remember { mutableStateOf(0) }

    // ---- Estado para crear producto ----
    var mostrarDialogo by remember { mutableStateOf(false) }
    var imagenSeleccionada by remember { mutableStateOf<Uri?>(null) }

    // Picker de imagen de galería
    val imagePickerLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            imagenSeleccionada = uri
        }

    // Carga inicial de productos
    LaunchedEffect(uid) {
        productos = withContext(Dispatchers.IO) { tiendaRepo.listar() }
        // coins se actualizará en tiempo real más abajo
    }

    // Escucha en tiempo real de la wallet (coins)
    DisposableEffect(uid) {
        val reg: ListenerRegistration = walletRepo.listenWallet { w ->
            coins = w.coins
        }
        onDispose { reg.remove() }
    }

    // ================== UI PRINCIPAL ==================
    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5FF))  // fondo suave lila
            .padding(16.dp)
    ) {
        // Título
        Text(
            text = "Tienda",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Monedas: $coins",
            style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF555555))
        )

        Spacer(Modifier.height(12.dp))

        // Botón para abrir diálogo de nuevo producto
        Button(
            onClick = { mostrarDialogo = true },
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF6C4DFF),
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth(0.65f)
                .height(48.dp)
        ) {
            Text("Agregar producto")
        }

        Spacer(Modifier.height(16.dp))

        LazyColumn {
            items(productos, key = { it.id }) { p ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFF2ECFF)
                    ),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // -------- Imagen del producto --------
                            if (!p.imageUri.isNullOrBlank()) {
                                val imgUri = remember(p.imageUri) { Uri.parse(p.imageUri) }

                                Image(
                                    painter = rememberAsyncImagePainter(model = imgUri),
                                    contentDescription = p.nombre,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.White),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                // Placeholder si no tiene imagen
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color(0xFFE0E0E0)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("🛒")
                                }
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = p.nombre,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "${p.precio} monedas",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF444444)
                                )
                            }

                            if (!p.canjeado) {
                                Button(
                                    onClick = {
                                        scope.launch {
                                            if (coins >= p.precio) {
                                                withContext(Dispatchers.IO) {
                                                    walletRepo.addCoins(-p.precio)
                                                    tiendaRepo.marcarCanjeado(p.id)
                                                }
                                                productos = withContext(Dispatchers.IO) {
                                                    tiendaRepo.listar()
                                                }
                                            }
                                        }
                                    },
                                    enabled = coins >= p.precio,
                                    shape = RoundedCornerShape(24.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF6C4DFF),
                                        contentColor = Color.White,
                                        disabledContainerColor = Color(0xFFBDBDBD),
                                        disabledContentColor = Color.White
                                    ),
                                    modifier = Modifier.height(38.dp)
                                ) {
                                    Text("Canjear")
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .background(
                                            color = Color(0xFF4CAF50).copy(alpha = 0.1f),
                                            shape = RoundedCornerShape(20.dp)
                                        )
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        "Canjeado",
                                        color = Color(0xFF2E7D32),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }

                        // --- fila de acciones secundarias (Eliminar) ---
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = {
                                    scope.launch {
                                        ImageStore.deleteImageFileIfLocal(p.imageUri)
                                        withContext(Dispatchers.IO) {
                                            tiendaRepo.eliminar(p.id)
                                        }
                                        productos = withContext(Dispatchers.IO) {
                                            tiendaRepo.listar()
                                        }
                                    }
                                }
                            ) {
                                Text("Eliminar", color = Color(0xFFE53935))
                            }
                        }
                    }
                }
            }
        }
    }

    // ================== DIÁLOGO NUEVO PRODUCTO ==================
    if (mostrarDialogo) {
        Dialog(
            onDismissRequest = {
                mostrarDialogo = false
                imagenSeleccionada = null
            }
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                tonalElevation = 10.dp,
                color = Color.White
            ) {
                var nombre by remember { mutableStateOf("") }
                var precioTexto by remember { mutableStateOf("") }

                Column(
                    modifier = Modifier
                        .padding(18.dp)
                        .fillMaxWidth()
                ) {
                    Text(
                        "Nuevo producto",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        )
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = { Text("Nombre") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = precioTexto,
                        onValueChange = { precioTexto = it },
                        label = { Text("Precio (monedas)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(8.dp))

                    Button(
                        onClick = { imagePickerLauncher.launch("image/*") },
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Text("Elegir imagen")
                    }

                    imagenSeleccionada?.let { uri ->
                        Spacer(Modifier.height(8.dp))
                        Text("Imagen seleccionada:")
                        Image(
                            painter = rememberAsyncImagePainter(uri),
                            contentDescription = null,
                            modifier = Modifier
                                .size(90.dp)
                                .clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    Row(
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextButton(onClick = {
                            mostrarDialogo = false
                            imagenSeleccionada = null
                        }) {
                            Text("Cancelar")
                        }

                        Spacer(Modifier.width(8.dp))

                        TextButton(onClick = {
                            val precio = precioTexto.toIntOrNull()

                            if (nombre.isNotBlank() && precio != null) {
                                scope.launch {
                                    // 🔹 ÚNICO CAMBIO IMPORTANTE:
                                    // Primero intentamos copiar la imagen a archivos internos.
                                    // Si falla, usamos el content:// original.
                                    val imagePath: String? =
                                        imagenSeleccionada?.let { uri ->
                                            ImageStore
                                                .savePickedImageToAppFiles(context, uri)
                                                ?: uri.toString()
                                        }

                                    val nuevoProducto = ProductoFB(
                                        nombre = nombre,
                                        precio = precio,
                                        canjeado = false,
                                        imageUri = imagePath
                                    )

                                    withContext(Dispatchers.IO) {
                                        tiendaRepo.agregar(nuevoProducto)
                                    }

                                    productos = withContext(Dispatchers.IO) { tiendaRepo.listar() }
                                }

                                mostrarDialogo = false
                                imagenSeleccionada = null
                            }
                        }) {
                            Text("Guardar")
                        }
                    }
                }
            }
        }
    }
}
