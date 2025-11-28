// app/src/main/java/com/example/heroesdelahorro/ventanas/login/VentanaRegistro.kt
package com.example.heroesdelahorro.ventanas.login

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.heroesdelahorro.memoria.repositorio.AuthRepo
import com.example.heroesdelahorro.memoria.repositorio.FirestoreRepo
import com.example.heroesdelahorro.pasillos.AppRuta
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun VentanaRegistro(nav: NavController) {
    val auth = remember { AuthRepo() }
    val scope = rememberCoroutineScope()

    var nombre by remember { mutableStateOf("") }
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
            Text("REGISTRATE", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)

            Spacer(Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 20.dp)
                ) {
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        placeholder = { Text("Nombre de Usuario") },
                        leadingIcon = { Icon(Icons.Filled.Person, contentDescription = "name") },
                        shape = RoundedCornerShape(24.dp),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        placeholder = { Text("Correo Electronico") },
                        leadingIcon = { Icon(Icons.Filled.Email, contentDescription = "email") },
                        shape = RoundedCornerShape(24.dp),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = pass,
                        onValueChange = { pass = it },
                        placeholder = { Text("Contraseña") },
                        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = "password") },
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(24.dp),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(16.dp))

                    // Botón Sign Up (degradado) con manejo de errores
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(Brush.horizontalGradient(listOf(blueStart, blueEnd)))
                            .clickable(enabled = !loading) {
                                scope.launch {
                                    error = null

                                    // Validaciones
                                    if (nombre.isBlank()) { error = "Ingresa tu nombre"; return@launch }
                                    if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                                        error = "Correo inválido"; return@launch
                                    }
                                    if (pass.length < 6) { error = "La contraseña debe tener al menos 6 caracteres"; return@launch }

                                    loading = true
                                    try {
                                        // 1) Crear cuenta
                                        val ok = auth.register(email, pass)
                                        if (!ok || auth.uid == null) {
                                            // Fallback directo si tu AuthRepo retorna false
                                            val user = FirebaseAuth.getInstance()
                                                .createUserWithEmailAndPassword(email, pass)
                                                .await().user
                                            if (user == null) throw IllegalStateException("No se obtuvo el usuario de Firebase")
                                        }

                                        val uid = auth.uid ?: FirebaseAuth.getInstance().currentUser?.uid
                                        ?: throw IllegalStateException("UID no disponible tras registro")

                                        // 2) Firestore
                                        val repo = FirestoreRepo(uid)
                                        repo.initIfNew()
                                        repo.setProfile(nombre, email)

                                        // 3) (opcional) displayName en Auth
                                        try {
                                            val profileReq = userProfileChangeRequest { displayName = nombre }
                                            FirebaseAuth.getInstance().currentUser?.updateProfile(profileReq)?.await()
                                        } catch (_: Exception) { /* no bloquear */ }

                                        // 4) Navegación
                                        nav.navigate(AppRuta.Tareas.ruta) {
                                            launchSingleTop = true
                                            restoreState = true
                                        }

                                    } catch (e: Exception) {
                                        error = when (e) {
                                            is FirebaseAuthWeakPasswordException -> "La contraseña es muy débil (mín. 6)."
                                            is FirebaseAuthUserCollisionException -> "Ese correo ya está registrado. Inicia sesión."
                                            is FirebaseAuthInvalidCredentialsException -> "Correo inválido."
                                            else -> e.localizedMessage ?: "Error inesperado al registrarse"
                                        }
                                    } finally {
                                        loading = false
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (loading) "Creando..." else "Registrar",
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
                        Text("Ya tienes cuenta? ", color = Color(0xFF8E8E8E), fontSize = 12.sp)
                        Text(
                            "Inicia Sesión",
                            color = blueStart,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable {
                                nav.navigate(AppRuta.Login.ruta) {
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.weight(1f))
        }

        // FAB atrás
        FloatingActionButton(
            onClick = { nav.popBackStack() },
            containerColor = Color.White,
            contentColor = blueStart,
            shape = CircleShape,
            modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
        ) { Icon(Icons.Filled.ArrowBack, contentDescription = "back") }
    }
}
