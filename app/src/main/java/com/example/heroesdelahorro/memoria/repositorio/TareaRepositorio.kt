package com.example.heroesdelahorro.data

import com.example.heroesdelahorro.memoria.db.AppDatabase
import com.example.heroesdelahorro.memoria.db.dao.TareaDao

class TareaRepositorio(db: AppDatabase) {

    // Tomamos el DAO una sola vez
    private val dao: TareaDao = db.tareaDao()

    // === MÉTODOS ===
    suspend fun listar(): List<Tarea> = dao.listar()            // <- antes getAll()

    suspend fun borrar(t: Tarea) = dao.delete(t)

    suspend fun marcar(t: Tarea, done: Boolean) =
        dao.setCompletada(t.id, done)                           // <- marcar por id

    suspend fun crear(
        titulo: String,
        fecha: String,
        hora: String,
        categoriaId: Int? = null,
        puntos: Int = 10
    ) {
        dao.insert(
            Tarea(
                titulo = titulo,
                fecha = fecha,
                hora = hora,
                categoriaId = categoriaId,
                puntos = puntos
            )
        )
    }

    suspend fun actualizar(t: Tarea) = dao.update(t)
}
