package com.berzaplasticara.srbije.ui.screens.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.berzaplasticara.srbije.data.model.Oglas
import com.berzaplasticara.srbije.data.model.User
import com.berzaplasticara.srbije.data.repository.AuthRepository
import com.berzaplasticara.srbije.data.repository.OglasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val oglasRepository: OglasRepository = OglasRepository()
) : ViewModel() {

    private val _userData = MutableStateFlow<User?>(null)
    val userData: StateFlow<User?> = _userData.asStateFlow()

    private val _myOglasi = MutableStateFlow<List<Oglas>>(emptyList())
    val myOglasi: StateFlow<List<Oglas>> = _myOglasi.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val isLoggedIn: Boolean get() = authRepository.currentUser != null

    init {
        loadProfileData()
    }

    fun loadProfileData() {
        val uid = authRepository.currentUser?.uid ?: run {
            _isLoading.value = false
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _userData.value = authRepository.getCurrentUserData()

            oglasRepository.getUserOglasiFlow(uid).collect { list ->
                _myOglasi.value = list
                _isLoading.value = false
            }
        }
    }

    fun uploadProfilePicture(uri: Uri) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = authRepository.uploadProfilePicture(uri)
            if (result.isSuccess) {
                _userData.value = authRepository.getCurrentUserData()
            }
            _isLoading.value = false
        }
    }

    fun deleteOglas(id: String) {
        viewModelScope.launch {
            oglasRepository.deleteOglas(id)
        }
    }
}
