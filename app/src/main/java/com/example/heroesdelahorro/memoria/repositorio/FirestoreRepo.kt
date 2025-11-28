// app/src/main/java/com/example/heroesdelahorro/memoria/repositorio/FirestoreRepo.kt
package com.example.heroesdelahorro.memoria.repositorio
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.tasks.await
import kotlin.math.max
import kotlin.math.min

data class Wallet(
    val coins: Int = 0,
    val lives: Int = 0,
    val debt: Int = 0
)

class FirestoreRepo(private val uid: String) {
    private val doc: DocumentReference = FirebaseFirestore.getInstance()
        .collection("usuarios").document(uid)

    // ---- Lectura puntual ----
    suspend fun getWallet(): Wallet {
        val s = doc.get().await()
        return Wallet(
            coins = (s.getLong("coins") ?: 0L).toInt(),
            lives = (s.getLong("lives") ?: 0L).toInt(),
            debt  = (s.getLong("debt")  ?: 0L).toInt()
        )
    }

    // ---- Escucha en tiempo real ----
    fun listenWallet(onChange: (Wallet) -> Unit): ListenerRegistration {
        return doc.addSnapshotListener { s, _ ->
            val w = Wallet(
                coins = (s?.getLong("coins") ?: 0L).toInt(),
                lives = (s?.getLong("lives") ?: 0L).toInt(),
                debt  = (s?.getLong("debt")  ?: 0L).toInt()
            )
            onChange(w)
        }
    }

    // ---- Mutaciones atómicas (transacciones) ----
    suspend fun addCoins(delta: Int) {
        FirebaseFirestore.getInstance().runTransaction { tx ->
            val snap = tx.get(doc)
            val coins = (snap.getLong("coins") ?: 0L).toInt()
            val newCoins = max(0, coins + delta)
            tx.update(doc, mapOf("coins" to newCoins))
        }.await()
    }

    suspend fun addLives(delta: Int) {
        FirebaseFirestore.getInstance().runTransaction { tx ->
            val snap = tx.get(doc)
            val lives = (snap.getLong("lives") ?: 0L).toInt()
            val newLives = max(0, lives + delta)
            tx.update(doc, mapOf("lives" to newLives))
        }.await()
    }

    suspend fun setDebt(value: Int) {
        FirebaseFirestore.getInstance().runTransaction { tx ->
            tx.update(doc, mapOf("debt" to max(0, value)))
        }.await()
    }

    suspend fun initIfNew(
        defaultCoins: Int = 0,
        defaultLives: Int = 3,
        defaultDebt: Int = 0
    ) {
        val db = FirebaseFirestore.getInstance()
        db.runTransaction { tx ->
            val snap = tx.get(doc)
            if (!snap.exists()) {
                tx.set(doc, mapOf(
                    "coins" to defaultCoins,
                    "lives" to defaultLives,
                    "debt"  to defaultDebt
                ))
            }
        }.await()
    }

    /** Abona 'amount' pagando deuda primero; si sobra, suma a monedas. */
    suspend fun abonarPagandoDeudaPrimero(amount: Int) {
        if (amount <= 0) return
        FirebaseFirestore.getInstance().runTransaction { tx ->
            val snap = tx.get(doc)
            val coins = (snap.getLong("coins") ?: 0L).toInt()
            val debt  = (snap.getLong("debt")  ?: 0L).toInt()

            val abonoDeuda = min(debt, amount)
            val restante   = amount - abonoDeuda

            val newDebt  = max(0, debt - abonoDeuda)
            val newCoins = max(0, coins + restante)

            tx.update(doc, mapOf("debt" to newDebt, "coins" to newCoins))
        }.await()
    }

    /** Paga 'cost' con monedas; si no alcanza, usa crédito hasta 'debtLimit'. Devuelve true si procede. */
    suspend fun trySpendWithDebt(cost: Int, debtLimit: Int): Boolean {
        if (cost <= 0) return true
        return FirebaseFirestore.getInstance().runTransaction { tx ->
            val snap = tx.get(doc)
            val coins = (snap.getLong("coins") ?: 0L).toInt()
            val debt  = (snap.getLong("debt")  ?: 0L).toInt()

            return@runTransaction if (coins >= cost) {
                tx.update(doc, mapOf("coins" to (coins - cost)))
                true
            } else {
                val falta = cost - coins
                val posible = debt + falta <= debtLimit
                if (posible) {
                    tx.update(doc, mapOf("coins" to 0, "debt" to (debt + falta)))
                    true
                } else {
                    false
                }
            }
        }.await()
    }

    /** ¿Puede endeudarse para 'cost' respetando 'debtLimit'? */
    suspend fun canBorrowFor(cost: Int, debtLimit: Int): Boolean {
        val w = getWallet()
        if (cost <= w.coins) return true
        val falta = cost - w.coins
        return (w.debt + falta) <= debtLimit
    }


    suspend fun setProfile(displayName: String, email: String) {
        val data = mapOf(
            "displayName" to displayName,
            "email" to email,
            "updatedAt" to System.currentTimeMillis()
        )
        doc.set(data, SetOptions.merge()).await()  // 👈 usa doc + await()
    }
}
