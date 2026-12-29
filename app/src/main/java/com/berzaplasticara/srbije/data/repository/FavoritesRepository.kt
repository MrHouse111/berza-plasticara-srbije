package com.berzaplasticara.srbije.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FavoritesRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    fun isFavoriteFlow(userId: String, oglasId: String): Flow<Boolean> = callbackFlow {
        val listener = db.collection("users").document(userId)
            .collection("favorites").document(oglasId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(false)
                    return@addSnapshotListener
                }
                trySend(snapshot != null && snapshot.exists())
            }
        awaitClose { listener.remove() }
    }

    fun getFavoriteOglasiIdsFlow(userId: String): Flow<List<String>> = callbackFlow {
        val listener = db.collection("users").document(userId)
            .collection("favorites")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val ids = snapshot.documents.map { it.id }
                    trySend(ids)
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun toggleFavorite(userId: String, oglasId: String): Result<Boolean> {
        return try {
            val docRef = db.collection("users").document(userId)
                .collection("favorites").document(oglasId)
            val docSnapshot = docRef.get().await()

            if (docSnapshot.exists()) {
                docRef.delete().await()
                Result.success(false) // sada nije omiljen
            } else {
                docRef.set(mapOf("timestamp" to System.currentTimeMillis())).await()
                Result.success(true) // sada je omiljen
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
