package com.berzaplasticara.srbije.ui.screens.oglas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.berzaplasticara.srbije.data.model.Oglas
import com.berzaplasticara.srbije.data.repository.AuthRepository
import com.berzaplasticara.srbije.data.repository.ChatRepository
import com.berzaplasticara.srbije.data.repository.FavoritesRepository
import com.berzaplasticara.srbije.data.repository.OglasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class OglasDetailViewModel(
    private val oglasRepository: OglasRepository = OglasRepository(),
    private val chatRepository: ChatRepository = ChatRepository(),
    private val authRepository: AuthRepository = AuthRepository(),
    private val favoritesRepository: FavoritesRepository = FavoritesRepository()
) : ViewModel() {

    private val _oglas = MutableStateFlow<Oglas?>(null)
    val oglas: StateFlow<Oglas?> = _oglas.asStateFlow()

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val currentUserId get() = authRepository.currentUser?.uid

    fun loadOglas(id: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _oglas.value = oglasRepository.getOglasById(id)
            _isLoading.value = false

            val uid = currentUserId
            if (uid != null) {
                favoritesRepository.isFavoriteFlow(uid, id).collect { fav ->
                    _isFavorite.value = fav
                }
            }
        }
    }

    fun toggleFavorite(onRequireLogin: () -> Unit) {
        val uid = currentUserId ?: run {
            onRequireLogin()
            return
        }
        val ogId = _oglas.value?.id ?: return

        viewModelScope.launch {
            favoritesRepository.toggleFavorite(uid, ogId)
        }
    }

    fun startChatWithSeller(onChatCreated: (String) -> Unit) {
        val og = _oglas.value ?: return
        val currentUser = authRepository.currentUser ?: return
        if (currentUser.uid == og.userId) return

        viewModelScope.launch {
            val currentUserData = authRepository.getCurrentUserData()
            val senderName = currentUserData?.displayName ?: currentUser.email ?: "Korisnik"
            val sellerName = if (og.userName.isNotBlank()) og.userName else "Prodavac"

            val chatId = chatRepository.getOrCreateChatConversation(
                oglasId = og.id,
                oglasTitle = og.title,
                currentUserId = currentUser.uid,
                currentUserName = senderName,
                sellerId = og.userId,
                sellerName = sellerName
            )
            onChatCreated(chatId)
        }
    }
}
