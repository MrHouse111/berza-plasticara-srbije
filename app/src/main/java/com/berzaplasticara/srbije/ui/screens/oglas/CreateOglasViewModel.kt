package com.berzaplasticara.srbije.ui.screens.oglas

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.berzaplasticara.srbije.data.model.Oglas
import com.berzaplasticara.srbije.data.repository.AuthRepository
import com.berzaplasticara.srbije.data.repository.OglasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface CreateOglasState {
    object Idle : CreateOglasState
    object Loading : CreateOglasState
    data class Success(val oglasId: String) : CreateOglasState
    data class Error(val message: String) : CreateOglasState
}

class CreateOglasViewModel(
    private val oglasRepository: OglasRepository = OglasRepository(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _state = MutableStateFlow<CreateOglasState>(CreateOglasState.Idle)
    val state: StateFlow<CreateOglasState> = _state.asStateFlow()

    val categories = listOf("Materijali i Granulati", "Reciklaža i Otpad", "Mašine i Oprema")
    val materialTypes = listOf("PP", "PE (HDPE/LDPE)", "PET", "PVC", "PS", "ABS", "Ostalo")
    val districts = listOf(
        "Beogradski okrug", "Južnobački okrug", "Nišavski okrug", "Šumadijski okrug",
        "Mačvanski okrug", "Pomoravski okrug", "Sremski okrug", "Zlatiborski okrug",
        "Moravički okrug", "Rasinski okrug", "Severnobački okrug", "Ostali okruzi"
    )

    fun createOglas(
        title: String,
        description: String,
        category: String,
        materialType: String,
        price: String,
        quantity: String,
        district: String,
        location: String,
        showPhone: Boolean,
        requireLoginForPhone: Boolean,
        selectedImageUris: List<Uri>
    ) {
        if (title.isBlank() || category.isBlank()) {
            _state.value = CreateOglasState.Error("Naslov i kategorija su obavezni")
            return
        }

        viewModelScope.launch {
            _state.value = CreateOglasState.Loading
            val user = authRepository.currentUser
            val userData = authRepository.getCurrentUserData()

            val userId = user?.uid ?: ""
            val userName = userData?.displayName ?: user?.email ?: "Korisnik"
            val userPhone = userData?.phoneNumber ?: ""

            val newOglas = Oglas(
                userId = userId,
                userName = userName,
                userPhone = userPhone,
                showPhone = showPhone,
                requireLoginForPhone = requireLoginForPhone,
                title = title,
                description = description,
                category = category,
                materialType = materialType,
                price = price,
                quantity = quantity,
                district = district,
                location = location
            )

            val result = oglasRepository.createOglas(newOglas, selectedImageUris)
            result.fold(
                onSuccess = { id -> _state.value = CreateOglasState.Success(id) },
                onFailure = { e -> _state.value = CreateOglasState.Error(e.localizedMessage ?: "Greška pri kreiranju oglasa") }
            )
        }
    }

    fun resetState() {
        _state.value = CreateOglasState.Idle
    }
}
