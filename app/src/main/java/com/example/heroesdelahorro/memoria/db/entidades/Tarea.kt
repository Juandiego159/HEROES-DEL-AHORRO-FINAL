package com.example.heroesdelahorro.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tareas")
data class Tarea(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titulo: String,
    val fecha: String,                 // ej. "08-08-25"
    val hora: String,                  // ej. "06:00 PM"
    val categoriaId: Int? = null,      // puede ser null
    val puntos: Int = 10,
    @ColumnInfo(defaultValue = "0")
    val createdAt: Long = System.currentTimeMillis(),
    val completada: Boolean = false    // ← NUEVO
)
