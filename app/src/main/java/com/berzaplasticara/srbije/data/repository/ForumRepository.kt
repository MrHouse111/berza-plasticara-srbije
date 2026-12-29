package com.berzaplasticara.srbije.data.repository

import com.berzaplasticara.srbije.data.model.ForumComment
import com.berzaplasticara.srbije.data.model.ForumPost
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ForumRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    fun getForumPostsFlow(categoryFilter: String? = null): Flow<List<ForumPost>> = callbackFlow {
        var query: Query = db.collection("forum_posts")

        if (!categoryFilter.isNullOrBlank() && categoryFilter != "Sve teme") {
            query = query.whereEqualTo("category", categoryFilter)
        }

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val list = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(ForumPost::class.java)?.copy(id = doc.id)
                }.sortedByDescending { it.timestamp }
                trySend(list)
            }
        }
        awaitClose { listener.remove() }
    }

    fun getForumCommentsFlow(postId: String): Flow<List<ForumComment>> = callbackFlow {
        val listener = db.collection("forum_posts").document(postId)
            .collection("comments")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(ForumComment::class.java)?.copy(id = doc.id)
                    }
                    trySend(list)
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun createForumPost(post: ForumPost): Result<String> {
        return try {
            val docRef = db.collection("forum_posts").add(post).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addForumComment(comment: ForumComment): Result<Unit> {
        return try {
            val postRef = db.collection("forum_posts").document(comment.postId)
            val commentRef = postRef.collection("comments").document()

            val batch = db.batch()
            batch.set(commentRef, comment.copy(id = commentRef.id))
            batch.update(postRef, "commentCount", com.google.firebase.firestore.FieldValue.increment(1))
            batch.commit().await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
