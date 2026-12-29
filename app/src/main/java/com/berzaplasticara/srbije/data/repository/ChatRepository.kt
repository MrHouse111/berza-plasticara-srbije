package com.berzaplasticara.srbije.data.repository

import com.berzaplasticara.srbije.data.model.ChatConversation
import com.berzaplasticara.srbije.data.model.Message
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ChatRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    fun getUserConversationsFlow(userId: String): Flow<List<ChatConversation>> = callbackFlow {
        // Koristimo jednostavan upit bez sortiranja na serveru, kako Firestore ne bi zahtevao složeni indeks
        val listener = db.collection("chats")
            .whereArrayContains("participantIds", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val conversations = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(ChatConversation::class.java)?.copy(chatId = doc.id)
                    }.sortedByDescending { it.lastMessageTimestamp } // Sortiranje u memoriji na uređaju
                    trySend(conversations)
                }
            }
        awaitClose { listener.remove() }
    }

    fun getMessagesFlow(chatId: String): Flow<List<Message>> = callbackFlow {
        val listener = db.collection("chats").document(chatId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .limitToLast(50)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val messages = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Message::class.java)?.copy(id = doc.id)
                    }
                    trySend(messages)
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun getOrCreateChatConversation(
        oglasId: String,
        oglasTitle: String,
        currentUserId: String,
        currentUserName: String,
        sellerId: String,
        sellerName: String
    ): String {
        val existing = db.collection("chats")
            .whereEqualTo("oglasId", oglasId)
            .whereArrayContains("participantIds", currentUserId)
            .get()
            .await()

        val found = existing.documents.firstOrNull { doc ->
            val conversation = doc.toObject(ChatConversation::class.java)
            conversation?.participantIds?.contains(sellerId) == true
        }

        if (found != null) {
            return found.id
        }

        val newConversation = ChatConversation(
            oglasId = oglasId,
            oglasTitle = oglasTitle,
            participantIds = listOf(currentUserId, sellerId),
            participantNames = mapOf(
                currentUserId to currentUserName,
                sellerId to sellerName
            ),
            lastMessage = "Započeta konverzacija za: $oglasTitle",
            lastMessageTimestamp = System.currentTimeMillis()
        )

        val docRef = db.collection("chats").add(newConversation).await()
        return docRef.id
    }

    suspend fun sendMessage(
        chatId: String,
        senderId: String,
        senderName: String,
        receiverId: String,
        text: String
    ): Result<Unit> {
        return try {
            val message = Message(
                chatId = chatId,
                senderId = senderId,
                senderName = senderName,
                receiverId = receiverId,
                text = text,
                timestamp = System.currentTimeMillis()
            )

            val chatDocRef = db.collection("chats").document(chatId)
            val newMessageRef = chatDocRef.collection("messages").document()

            val messageToSave = message.copy(id = newMessageRef.id)

            val batch = db.batch()
            batch.set(newMessageRef, messageToSave)
            batch.update(
                chatDocRef, mapOf(
                    "lastMessage" to text,
                    "lastMessageTimestamp" to messageToSave.timestamp
                )
            )

            batch.commit().await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
