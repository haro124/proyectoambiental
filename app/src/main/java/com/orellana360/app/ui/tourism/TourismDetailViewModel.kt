package com.orellana360.app.ui.tourism

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.orellana360.app.data.TourismRepository
import com.orellana360.app.model.Attraction
import com.orellana360.app.util.FavoritesManager
import com.orellana360.app.util.RatingsManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Estado de la ficha: el atractivo (leído de `attractionId`), su favorito y sus evaluaciones. */
class TourismDetailViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    data class UiState(
        val loading: Boolean = true,
        val attraction: Attraction? = null,
        val isFavorite: Boolean = false,
        val ratingLabel: String = "",
        val reviewCount: Int = 0,
        val reviewAverage: Float? = null
    ) {
        val notFound: Boolean get() = !loading && attraction == null
    }

    private val attractionId: Int = savedStateHandle["attractionId"] ?: -1

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val attraction = withContext(Dispatchers.IO) {
                TourismRepository.attraction(getApplication(), attractionId)
            }
            _state.value = withRatings(UiState(
                loading = false,
                attraction = attraction,
                isFavorite = FavoritesManager.isFavorite(attractionId)
            ))
        }
    }

    fun toggleFavorite() {
        val favorite = FavoritesManager.toggleFavorite(attractionId)
        _state.update { it.copy(isFavorite = favorite) }
    }

    fun submitReview(stars: Float, comment: String) {
        RatingsManager.add(attractionId, stars, comment)
        _state.update { withRatings(it) }
    }

    private fun withRatings(state: UiState): UiState = state.copy(
        ratingLabel = RatingsManager.labelFor(getApplication(), attractionId, state.attraction?.rating ?: 0.0),
        reviewCount = RatingsManager.count(attractionId),
        reviewAverage = RatingsManager.average(attractionId)
    )
}
