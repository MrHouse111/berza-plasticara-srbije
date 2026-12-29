package com.berzaplasticara.srbije.ui.screens.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.berzaplasticara.srbije.data.model.Oglas
import com.berzaplasticara.srbije.data.repository.AuthRepository
import com.berzaplasticara.srbije.data.repository.FavoritesRepository
import com.berzaplasticara.srbije.data.repository.OglasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val favoritesRepository: FavoritesRepository = FavoritesRepository(),
    private val oglasRepository: OglasRepository = OglasRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _favoriteOglasi = MutableStateFlow<List<Oglas>>(emptyList())
    val favoriteOglasi: StateFlow<List<Oglas>> = _favoriteOglasi.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val isUserLoggedIn get() = authRepository.currentUser != null

    init {
        loadFavorites()
    }

    fun loadFavorites() {
        val uid = authRepository.currentUser?.uid ?: run {
            _isLoading.value = false
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            favoritesRepository.getFavoriteOglasiIdsFlow(uid).collect { ids ->
                val list = mutableListOf<Oglas>()
                for (id in ids) {
                    val oglas = oglasRepository.getOglasById(id)
                    if (oglas != null) {
                        list.add(oglas)
                    }
                }
                _favoriteOglasi.value = list
                _isLoading.value = false
            }
        }
    }
}
