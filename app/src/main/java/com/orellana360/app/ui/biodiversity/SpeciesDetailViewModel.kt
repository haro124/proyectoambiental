package com.orellana360.app.ui.biodiversity

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.orellana360.app.data.TourismRepository
import com.orellana360.app.model.Attraction
import com.orellana360.app.model.Species
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Especie recibida en `speciesId` y los atractivos donde se ha registrado. */
class SpeciesDetailViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    data class UiState(
        val loading: Boolean = true,
        val species: Species? = null,
        val sites: List<Attraction> = emptyList()
    ) {
        val notFound: Boolean get() = !loading && species == null
    }

    private val speciesId: Int = savedStateHandle["speciesId"] ?: -1

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            _state.value = withContext(Dispatchers.IO) {
                val app = getApplication<Application>()
                val species = TourismRepository.species(app).find { it.id == speciesId }
                val sites = species?.attractionIds.orEmpty()
                    .mapNotNull { id -> TourismRepository.attraction(app, id) }
                UiState(loading = false, species = species, sites = sites)
            }
        }
    }
}
