package com.example.heroesdelahorro.memoria.db.entidades


import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Producto guardado en DB:
 * - imageUri para imágenes elegidas por el usuario
 * - icono/overlay como nombres (los mapearemos a ImageVector en UI)
 */
@Entity(tableName = "productos")
data class Producto(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val precio: Int,
    val icono: String? = null,     // ej: "SmartToy", "Icecream", "Tablet"
    val overlay: String? = null,   // ej: "AccessTime"
    val imageRes: Int? = null,     // si algún día usas drawables del app
    val imageUri: String? = null,  // imagen elegida por el usuario
    val canjeado: Boolean = false

)
