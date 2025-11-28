package com.example.heroesdelahorro.pasillos

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.heroesdelahorro.ventanas.menu.VentanaMenuConDrawer
import com.example.heroesdelahorro.ventanas.tareas.VentanaTareas
import com.example.heroesdelahorro.ventanas.calendario.VentanaCalendario
import com.example.heroesdelahorro.ventanas.login.VentanaLogin
import com.example.heroesdelahorro.ventanas.login.VentanaRegistro
import com.example.heroesdelahorro.ventanas.login.VentanaSeleccionHijo   // ⬅️ NUEVO
import com.example.heroesdelahorro.ventanas.perfil.VentanaPerfil
import com.example.heroesdelahorro.ventanas.tienda.VentanaTienda
import com.example.heroesdelahorro.ventanas.quiz.VentanaQuiz




@Composable
fun RootScreen(nav: NavHostController, startInLogin: Boolean) {
    NavHost(
        navController = nav,
        startDestination = if (startInLogin) AppRuta.Login.ruta else AppRuta.Tareas.ruta
    ) {
        // Login y registro
        composable(AppRuta.Login.ruta) { VentanaLogin(nav) }
        composable(AppRuta.Registro.ruta) { VentanaRegistro(nav) }  // 👈

        // Pantallas dentro del drawer
        composable(AppRuta.Tareas.ruta) {
            VentanaMenuConDrawer(nav = nav) { VentanaTareas(nav) }
        }
        composable(AppRuta.Perfil.ruta) {
            VentanaMenuConDrawer(nav = nav) { VentanaPerfil(nav) }
        }
        composable(AppRuta.Tienda.ruta) {
            VentanaMenuConDrawer(nav = nav) { VentanaTienda(nav) }
        }
        composable(AppRuta.SeleccionarHijo.ruta) {
            VentanaSeleccionHijo(nav)
        }
        composable(AppRuta.Calendario.ruta) {
            VentanaMenuConDrawer(nav = nav) { VentanaCalendario(nav) }
        }
        composable(AppRuta.NuevaCategoria.ruta) {
            VentanaMenuConDrawer(nav = nav) { Text("Pantalla Nueva Categoría aún en versión BETA") }
        }
        composable(AppRuta.Quiz.ruta) {
            VentanaMenuConDrawer(nav = nav) { VentanaQuiz(nav) }
        }
    }
}
