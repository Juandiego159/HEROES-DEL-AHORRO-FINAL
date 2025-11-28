package com.example.heroesdelahorro.memoria.db.dao

import androidx.room.*
import com.example.heroesdelahorro.data.Tarea

@Dao
interface TareaDao {

    @Query("SELECT * FROM tareas ORDER BY completada ASC, fecha ASC, hora ASC, id DESC")
    suspend fun listar(): List<Tarea>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(tarea: Tarea): Long

    @Update
    suspend fun update(tarea: Tarea)

    @Delete
    suspend fun delete(tarea: Tarea)

    @Query("UPDATE tareas SET completada = :state WHERE id = :id")
    suspend fun setCompletada(id: Int, state: Boolean)
}
