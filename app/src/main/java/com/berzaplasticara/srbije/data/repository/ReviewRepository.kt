package com.berzaplasticara.srbije.data.repository

import com.berzaplasticara.srbije.data.model.Review
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ReviewRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    fun getUserReviewsFlow(targetUserId: String): Flow<List<Review>> = callbackFlow {
        val listener = db.collection("reviews")
            .whereEqualTo("targetUserId", targetUserId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Review::class.java)?.copy(id = doc.id)
                    }.sortedByDescending { it.timestamp }
                    trySend(list)
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun addReview(review: Review): Result<Unit> {
        return try {
            val reviewRef = db.collection("reviews").document()
            val userRef = db.collection("users").document(review.targetUserId)

            val ratingField = if (review.isPositive) "positiveRatings" else "negativeRatings"

            val batch = db.batch()
            batch.set(reviewRef, review.copy(id = reviewRef.id))
            batch.update(userRef, ratingField, FieldValue.increment(1))
            batch.commit().await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
