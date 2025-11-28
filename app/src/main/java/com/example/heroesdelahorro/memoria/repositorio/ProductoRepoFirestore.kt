package com.example.heroesdelahorro.memoria.repositorio

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

data class ProductoFB(
    val id: String = "",
    val nombre: String = "",
    val precio: Int = 0,
    val canjeado: Boolean = false,
    val imageUri: String? = null
)

class ProductoRepoFirestore(private val uid: String) {
    private val col = FirebaseFirestore.getInstance()
        .collection("usuarios").document(uid).collection("productos")

    suspend fun listar(): List<ProductoFB> =
        col.get().await().documents.mapNotNull { it.toObject(ProductoFB::class.java)?.copy(id = it.id) }

    suspend fun agregar(p: ProductoFB) { col.add(p).await() }
    suspend fun marcarCanjeado(id: String) { col.document(id).update("canjeado", true).await() }
    suspend fun eliminar(id: String) { col.document(id).delete().await() }
}
