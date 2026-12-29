package com.berzaplasticara.srbije.ui.screens.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.berzaplasticara.srbije.data.model.ChatConversation
import com.berzaplasticara.srbije.data.model.Message
import com.berzaplasticara.srbije.data.repository.AuthRepository
import com.berzaplasticara.srbije.data.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChatViewModel(
    private val chatRepository: ChatRepository = ChatRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _conversations = MutableStateFlow<List<ChatConversation>>(emptyList())
    val conversations: StateFlow<List<ChatConversation>> = _conversations.asStateFlow()

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val currentUserId get() = authRepository.currentUser?.uid

    init {
        loadConversations()
    }

    fun loadConversations() {
        val uid = currentUserId ?: return
        viewModelScope.launch {
            _isLoading.value = true
            chatRepository.getUserConversationsFlow(uid).collect { list ->
                _conversations.value = list
                _isLoading.value = false
            }
        }
    }

    fun loadMessages(chatId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            chatRepository.getMessagesFlow(chatId).collect { list ->
                _messages.value = list
                _isLoading.value = false
            }
        }
    }

    fun sendMessage(chatId: String, receiverId: String, text: String) {
        if (text.isBlank()) return
        val currentUser = authRepository.currentUser ?: return

        viewModelScope.launch {
            val currentUserData = authRepository.getCurrentUserData()
            val senderName = currentUserData?.displayName ?: currentUser.email ?: "Korisnik"

            chatRepository.sendMessage(
                chatId = chatId,
                senderId = currentUser.uid,
                senderName = senderName,
                receiverId = receiverId,
                text = text
            )
        }
    }
}
