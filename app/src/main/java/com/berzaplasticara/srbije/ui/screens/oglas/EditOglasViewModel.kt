package com.berzaplasticara.srbije.ui.screens.oglas

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.berzaplasticara.srbije.data.model.Oglas
import com.berzaplasticara.srbije.data.repository.OglasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface EditOglasState {
    object Idle : EditOglasState
    object Loading : EditOglasState
    object Success : EditOglasState
    data class Error(val message: String) : EditOglasState
}

class EditOglasViewModel(
    private val oglasRepository: OglasRepository = OglasRepository()
) : ViewModel() {

    private val _oglas = MutableStateFlow<Oglas?>(null)
    val oglas: StateFlow<Oglas?> = _oglas.asStateFlow()

    private val _state = MutableStateFlow<EditOglasState>(EditOglasState.Idle)
    val state: StateFlow<EditOglasState> = _state.asStateFlow()

    val categories = listOf("Materijali i Granulati", "Reciklaža i Otpad", "Mašine i Oprema")
    val materialTypes = listOf("PP", "PE (HDPE/LDPE)", "PET", "PVC", "PS", "ABS", "Ostalo")

    fun loadOglas(id: String) {
        viewModelScope.launch {
            _state.value = EditOglasState.Loading
            _oglas.value = oglasRepository.getOglasById(id)
            _state.value = EditOglasState.Idle
        }
    }

    fun updateOglas(
        title: String,
        description: String,
        category: String,
        materialType: String,
        price: String,
        quantity: String,
        location: String,
        showPhone: Boolean,
        requireLoginForPhone: Boolean,
        newImageUris: List<Uri>
    ) {
        val current = _oglas.value ?: return
        if (title.isBlank() || category.isBlank()) {
            _state.value = EditOglasState.Error("Naslov i kategorija su obavezni")
            return
        }

        viewModelScope.launch {
            _state.value = EditOglasState.Loading
            val updated = current.copy(
                title = title,
                description = description,
                category = category,
                materialType = materialType,
                price = price,
                quantity = quantity,
                location = location,
                showPhone = showPhone,
                requireLoginForPhone = requireLoginForPhone
            )

            val result = oglasRepository.updateOglas(updated, newImageUris)
            result.fold(
                onSuccess = { _state.value = EditOglasState.Success },
                onFailure = { e -> _state.value = EditOglasState.Error(e.localizedMessage ?: "Greška pri ažuriranju") }
            )
        }
    }

    fun resetState() {
        _state.value = EditOglasState.Idle
    }
}
