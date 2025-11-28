package com.example.heroesdelahorro.memoria.repositorio

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

// Datos de un hijo guardado en Firestore
data class HijoFB(
    val id: String = "",       // id del documento en Firestore
    val nombre: String = "",
    val edad: Int = 0,
    val grado: String = ""     // "3ro primaria", etc.
)

class HijoRepoFirestore(private val uidPadre: String) {

    // Ruta: /usuarios/{uidPadre}/hijos
    private val col = FirebaseFirestore.getInstance()
        .collection("usuarios")
        .document(uidPadre)
        .collection("hijos")

    // Traer todos los hijos del padre
    suspend fun listar(): List<HijoFB> =
        col.get().await().documents.mapNotNull { doc ->
            doc.toObject(HijoFB::class.java)?.copy(id = doc.id)
        }

    // Agregar hijo nuevo
    suspend fun agregar(nombre: String, edad: Int, grado: String): String {
        val data = mapOf(
            "nombre" to nombre,
            "edad" to edad,
            "grado" to grado
        )
        val doc = col.add(data).await()
        return doc.id
    }

    // Editar datos de un hijo
    suspend fun actualizar(id: String, nombre: String, edad: Int, grado: String) {
        val data = mapOf(
            "nombre" to nombre,
            "edad" to edad,
            "grado" to grado
        )
        col.document(id).update(data).await()
    }

    // Eliminar hijo
    suspend fun eliminar(id: String) {
        col.document(id).delete().await()
    }
}

