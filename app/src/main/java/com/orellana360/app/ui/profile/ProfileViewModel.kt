package com.orellana360.app.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.orellana360.app.data.TourismRepository
import com.orellana360.app.model.Attraction
import com.orellana360.app.util.FavoritesManager
import com.orellana360.app.util.RatingsManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Resumen de lo que el usuario guardó en este teléfono. */
class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    data class RatedSite(val attraction: Attraction, val count: Int, val average: Float)

    data class UiState(
        val favoritesCount: Int = 0,
        val ratedSites: List<RatedSite> = emptyList()
    ) {
        val reviewsCount: Int get() = ratedSites.sumOf { it.count }
    }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    /** Se llama al mostrar la pantalla: favoritos y evaluaciones pueden cambiar desde la ficha. */
    fun refresh() {
        viewModelScope.launch {
            val attractions = withContext(Dispatchers.IO) {
                TourismRepository.attractions(getApplication())
            }
            val rated = RatingsManager.ratedAttractionIds().mapNotNull { id ->
                val attraction = attractions.find { it.id == id } ?: return@mapNotNull null
                val average = RatingsManager.average(id) ?: return@mapNotNull null
                RatedSite(attraction, RatingsManager.count(id), average)
            }.sortedBy { it.attraction.name }

            _state.value = UiState(
                favoritesCount = FavoritesManager.getFavorites().count { id -> attractions.any { it.id == id } },
                ratedSites = rated
            )
        }
    }

    fun clearSavedData() {
        FavoritesManager.clear()
        RatingsManager.clear()
        refresh()
    }
}
