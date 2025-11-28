// app/src/main/java/com/example/heroesdelahorro/ventanas/login/VentanaLogin.kt
package com.example.heroesdelahorro.ventanas.login

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.heroesdelahorro.memoria.repositorio.AuthRepo
import com.example.heroesdelahorro.memoria.repositorio.FirestoreRepo
import com.example.heroesdelahorro.pasillos.AppRuta
import kotlinx.coroutines.launch

@Composable
fun VentanaLogin(nav: NavController) {
    val auth = remember { AuthRepo() }
    val scope = rememberCoroutineScope()

    var email by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val blueStart = Color(0xFF0A77FF)
    val blueEnd   = Color(0xFF0CB2FF)

    Box(Modifier.fillMaxSize()) {

        // Cabecera degradada
        Box(
            Modifier
                .fillMaxWidth()
                .height(280.dp)
                .background(Brush.verticalGradient(listOf(blueStart, blueEnd)))
        )

        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(32.dp))

            // Icono circular
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text("✓", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(12.dp))
            Text("Bienvenido", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)

            Spacer(Modifier.height(16.dp))

            // Tarjeta con campos
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 20.dp)
                ) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Correo Electronico") },
                        leadingIcon = { Icon(Icons.Filled.Email, contentDescription = "email") },
                        shape = RoundedCornerShape(24.dp),
                        singleLine = true
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = pass,
                        onValueChange = { pass = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Contraseña") },
                        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = "password") },
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(24.dp),
                        singleLine = true
                    )

                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Olvidaste tu contraseña?",
                        color = Color(0xFF8E8E8E),
                        fontSize = 12.sp,
                        modifier = Modifier
                            .align(Alignment.Start)
                            .clickable {
                                // TODO: Tu flujo de recuperación
                            }
                            .padding(top = 2.dp)
                    )

                    Spacer(Modifier.height(16.dp))

                    // Botón Login (degradado)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(Brush.horizontalGradient(listOf(blueStart, blueEnd)))
                            .clickable(enabled = !loading) {
                                scope.launch {
                                    error = null

                                    // Validaciones mínimas
                                    if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                                        error = "Correo inválido"; return@launch
                                    }
                                    if (pass.isBlank()) { error = "Ingresa tu contraseña"; return@launch }

                                    loading = true
                                    try {
                                        val ok = auth.login(email, pass)
                                        if (ok && auth.uid != null) {
                                            val repo = FirestoreRepo(auth.uid!!)
                                            repo.initIfNew()

                                            // 🔹 ANTES: nav.navigate(AppRuta.Tareas.ruta) { ... }
                                            // 🔹 AHORA: primero vamos a seleccionar hijo
                                            nav.navigate(AppRuta.SeleccionarHijo.ruta) {
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        } else {
                                            error = "Credenciales inválidas. Si no tienes cuenta, regístrate."
                                        }
                                    } catch (e: Exception) {
                                        error = e.localizedMessage ?: "Error al iniciar sesión"
                                    } finally {
                                        loading = false
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (loading) "Cargando..." else "Ingresar",
                            color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold
                        )
                    }

                    error?.let {
                        Spacer(Modifier.height(10.dp))
                        Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text("No tienes cuenta?", color = Color(0xFF8E8E8E), fontSize = 12.sp)
                        Text(
                            "Registrate Aqui",
                            color = blueStart,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable {
                                nav.navigate(AppRuta.Registro.ruta)
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            // Texto inferior (opcional)
            Text(
                "Héroes del Ahorro",
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 72.dp)
            )
        }

        // FAB con flecha (atajo a intentar login)
        FloatingActionButton(
            onClick = {
                scope.launch {
                    if (loading) return@launch
                    error = null
                    loading = true
                    try {
                        val ok = auth.login(email, pass)
                        if (ok && auth.uid != null) {
                            val repo = FirestoreRepo(auth.uid!!)
                            repo.initIfNew()

                            // 🔹 Igual cambio aquí: ir a SeleccionarHijo
                            nav.navigate(AppRuta.SeleccionarHijo.ruta) {
                                launchSingleTop = true
                                restoreState = true
                            }
                        } else {
                            error = "No pudimos iniciar sesión. Revisa tus datos."
                        }
                    } catch (e: Exception) {
                        error = e.localizedMessage ?: "Error al iniciar"
                    } finally {
                        loading = false
                    }
                }
            },
            containerColor = blueStart,
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Filled.ArrowForward, contentDescription = "continuar")
        }
    }
}
