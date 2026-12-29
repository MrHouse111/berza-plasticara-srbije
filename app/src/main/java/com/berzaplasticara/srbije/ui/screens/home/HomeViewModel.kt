package com.berzaplasticara.srbije.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.berzaplasticara.srbije.data.model.Oglas
import com.berzaplasticara.srbije.data.repository.OglasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val oglasRepository: OglasRepository = OglasRepository()
) : ViewModel() {

    private val _oglasi = MutableStateFlow<List<Oglas>>(emptyList())
    val oglasi: StateFlow<List<Oglas>> = _oglasi.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _selectedCategory = MutableStateFlow("Sve kategorije")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _selectedDistrict = MutableStateFlow("Svi okruzi")
    val selectedDistrict: StateFlow<String> = _selectedDistrict.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedSort = MutableStateFlow("Najnoviji prvo")
    val selectedSort: StateFlow<String> = _selectedSort.asStateFlow()

    val categories = listOf("Sve kategorije", "Materijali i Granulati", "Reciklaža i Otpad", "Mašine i Oprema")
    val districts = listOf("Svi okruzi", "Beogradski okrug", "Južnobački okrug", "Nišavski okrug", "Šumadijski okrug", "Mačvanski okrug", "Pomoravski okrug", "Sremski okrug", "Zlatiborski okrug", "Moravički okrug", "Rasinski okrug", "Severnobački okrug", "Ostali okruzi")
    val sortOptions = listOf("Najnoviji prvo", "Najstariji prvo")

    init {
        loadOglasi()
    }

    fun setCategory(category: String) {
        _selectedCategory.value = category
        loadOglasi()
    }

    fun setDistrict(district: String) {
        _selectedDistrict.value = district
        loadOglasi()
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        loadOglasi()
    }

    fun setSort(sort: String) {
        _selectedSort.value = sort
        applySortingAndFiltering(_oglasi.value)
    }

    private fun loadOglasi() {
        viewModelScope.launch {
            _isLoading.value = true
            val cat = if (_selectedCategory.value == "Sve kategorije") null else _selectedCategory.value
            val dist = if (_selectedDistrict.value == "Svi okruzi") null else _selectedDistrict.value
            val query = if (_searchQuery.value.isBlank()) null else _searchQuery.value

            oglasRepository.getOglasiFlow(
                categoryFilter = cat,
                districtFilter = dist,
                searchQuery = query
            ).collect { list ->
                applySortingAndFiltering(list)
                _isLoading.value = false
            }
        }
    }

    private fun applySortingAndFiltering(list: List<Oglas>) {
        _oglasi.value = when (_selectedSort.value) {
            "Najstariji prvo" -> list.sortedBy { it.timestamp }
            else -> list.sortedByDescending { it.timestamp }
        }
    }
}
