package com.example.heroesdelahorro.memoria.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.heroesdelahorro.data.Tarea
import com.example.heroesdelahorro.memoria.db.dao.TareaDao        // ✅ usa el DAO correcto
import com.example.heroesdelahorro.memoria.db.dao.ProductoDao
import com.example.heroesdelahorro.memoria.db.entidades.Producto

@Database(
    entities = [
        Tarea::class,
        Producto::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tareaDao(): TareaDao

    abstract fun productoDao(): ProductoDao
}
