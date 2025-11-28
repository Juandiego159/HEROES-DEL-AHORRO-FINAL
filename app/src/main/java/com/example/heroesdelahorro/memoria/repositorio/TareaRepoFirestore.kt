// app/src/main/java/com/example/heroesdelahorro/memoria/repositorio/TareaRepoFirestore.kt
package com.example.heroesdelahorro.memoria.repositorio

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.tasks.await

data class TareaFB(
    val id: String = "",
    val titulo: String = "",
    val fecha: String = "",
    val hora: String = "",
    val puntos: Int = 0,
    val completada: Boolean = false
)

class TareaRepoFirestore(private val uid: String) {
    private val col = FirebaseFirestore.getInstance()
        .collection("usuarios").document(uid).collection("tareas")

    suspend fun listar(): List<TareaFB> =
        col.get().await().documents.mapNotNull { it.toObject(TareaFB::class.java)?.copy(id = it.id) }

    suspend fun crear(t: TareaFB) {
        col.add(t.copy(id = "")).await()
    }

    suspend fun actualizar(id: String, t: TareaFB) {
        col.document(id).set(t.copy(id = id)).await()
    }

    suspend fun marcarCompletada(id: String, valor: Boolean) {
        col.document(id).update("completada", valor).await()
    }

    suspend fun eliminar(id: String) {
        col.document(id).delete().await()
    }

    /** Escucha en tiempo real. Devuelve el Listener para que puedas removerlo. */
    fun listen(onChange: (List<TareaFB>) -> Unit): ListenerRegistration {
        return col.orderBy("fecha").addSnapshotListener { snap, _ ->
            val lista = snap?.documents?.mapNotNull {
                it.toObject(TareaFB::class.java)?.copy(id = it.id)
            }.orEmpty()
            onChange(lista)
        }
    }
}
