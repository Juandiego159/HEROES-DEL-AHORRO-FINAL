package com.example.heroesdelahorro.pasillos

// 💡 Esta es la ÚNICA definición de rutas en todo el proyecto.
sealed class AppRuta(val ruta: String) {
    data object Tareas         : AppRuta(ruta = "tareas")
    data object Login          : AppRuta(ruta = "login")

    // 🔹 NUEVA RUTA PARA PADRE CON VARIOS HIJOS
    data object SeleccionarHijo: AppRuta(ruta = "seleccionar_hijo")

    data object Registro       : AppRuta(ruta = "registro")
    data object Calendario     : AppRuta(ruta = "calendario")
    data object Perfil         : AppRuta(ruta = "perfil")
    data object NuevaCategoria : AppRuta(ruta = "nueva_categoria")
    data object Tienda         : AppRuta(ruta = "tienda")
    data object Quiz           : AppRuta(ruta = "quiz")
    data object Menu           : AppRuta(ruta = "menu")
    data object SuperBono      : AppRuta(ruta = "super_bono")
    data object Revivir        : AppRuta(ruta = "revivir")
    data object TiempoTerminado: AppRuta(ruta = "tiempo_terminado")

    data object BonoMedio : AppRuta(ruta = "bono_medio/{monto}") {
        fun build(monto: Int) = "bono_medio/$monto"
    }
}

