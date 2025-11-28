package com.example.heroesdelahorro.memoria.repositorio


import com.example.heroesdelahorro.memoria.db.AppDatabase
import com.example.heroesdelahorro.memoria.db.entidades.Producto

class TiendaRepositorio(db: AppDatabase) {
    private val dao = db.productoDao()

    suspend fun listar(): List<Producto> = dao.listar()

    suspend fun agregar(
        nombre: String,
        precio: Int,
        icono: String? = null,
        overlay: String? = null,
        imageRes: Int? = null,
        imageUri: String? = null
    ): Long {
        val p = Producto(
            nombre = nombre,
            precio = precio,
            icono = icono,
            overlay = overlay,
            imageRes = imageRes,
            imageUri = imageUri
        )
        return dao.insertar(p)
    }

    suspend fun marcarCanjeado(id: Int) = dao.marcarCanjeado(id)
    suspend fun eliminar(id: Int) = dao.eliminarPorId(id)
}
