package com.example.heroesdelahorro.memoria.db.dao

import androidx.room.*
import com.example.heroesdelahorro.memoria.db.entidades.Producto

@Dao
interface ProductoDao {

    @Query("SELECT * FROM productos ORDER BY id DESC")
    suspend fun listar(): List<Producto>

    @Insert
    suspend fun insertar(p: Producto): Long

    @Update
    suspend fun actualizar(p: Producto)

    @Query("UPDATE productos SET canjeado = 1 WHERE id = :id")
    suspend fun marcarCanjeado(id: Int)

    @Query("DELETE FROM productos WHERE id = :id")
    suspend fun eliminarPorId(id: Int)
}
