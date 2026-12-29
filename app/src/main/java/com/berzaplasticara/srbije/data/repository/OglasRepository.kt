package com.berzaplasticara.srbije.data.repository

import android.net.Uri
import com.berzaplasticara.srbije.data.model.Oglas
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class OglasRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
) {
    fun getOglasiFlow(
        categoryFilter: String? = null,
        districtFilter: String? = null,
        searchQuery: String? = null
    ): Flow<List<Oglas>> = callbackFlow {
        var query: Query = db.collection("oglasi")
            .orderBy("timestamp", Query.Direction.DESCENDING)

        if (!isCategoryEmpty(categoryFilter)) {
            query = query.whereEqualTo("category", categoryFilter)
        }

        if (!districtFilter.isNullOrBlank() && districtFilter != "Svi okruzi") {
            query = query.whereEqualTo("district", districtFilter)
        }

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            if (snapshot != null) {
                var list = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Oglas::class.java)?.copy(id = doc.id)
                }
                if (!searchQuery.isNullOrBlank()) {
                    val q = searchQuery.lowercase()
                    list = list.filter {
                        it.title.lowercase().contains(q) ||
                                it.description.lowercase().contains(q) ||
                                it.materialType.lowercase().contains(q) ||
                                it.location.lowercase().contains(q) ||
                                it.district.lowercase().contains(q)
                    }
                }
                trySend(list)
            }
        }
        awaitClose { listener.remove() }
    }

    fun getUserOglasiFlow(userId: String): Flow<List<Oglas>> = callbackFlow {
        val listener = db.collection("oglasi")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Oglas::class.java)?.copy(id = doc.id)
                    }
                    trySend(list)
                }
            }
        awaitClose { listener.remove() }
    }

    private fun isCategoryEmpty(str: String?): Boolean = str.isNullOrBlank() || str == "Sve kategorije"

    suspend fun getOglasById(id: String): Oglas? {
        return try {
            val snapshot = db.collection("oglasi").document(id).get().await()
            snapshot.toObject(Oglas::class.java)?.copy(id = snapshot.id)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getOglasiForUser(userId: String): List<Oglas> {
        return try {
            val snapshot = db.collection("oglasi")
                .whereEqualTo("userId", userId)
                .get()
                .await()
            snapshot.documents.mapNotNull { it.toObject(Oglas::class.java)?.copy(id = it.id) }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun createOglas(oglas: Oglas, imageUris: List<Uri>): Result<String> {
        return try {
            val uploadedUrls = mutableListOf<String>()
            for (uri in imageUris) {
                val ref = storage.reference.child("oglasi/${UUID.randomUUID()}.jpg")
                ref.putFile(uri).await()
                val downloadUrl = ref.downloadUrl.await().toString()
                uploadedUrls.add(downloadUrl)
            }

            val newOglas = oglas.copy(imageUrls = uploadedUrls)
            val docRef = db.collection("oglasi").add(newOglas).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateOglas(oglas: Oglas, newImageUris: List<Uri> = emptyList()): Result<Unit> {
        return try {
            val uploadedUrls = oglas.imageUrls.toMutableList()
            for (uri in newImageUris) {
                val ref = storage.reference.child("oglasi/${UUID.randomUUID()}.jpg")
                ref.putFile(uri).await()
                val downloadUrl = ref.downloadUrl.await().toString()
                uploadedUrls.add(downloadUrl)
            }
            val updatedOglas = oglas.copy(imageUrls = uploadedUrls)
            db.collection("oglasi").document(oglas.id).set(updatedOglas).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteOglas(id: String): Result<Unit> {
        return try {
            db.collection("oglasi").document(id).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
