package com.orellana360.app.ui.canton

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.orellana360.app.data.Cantons
import com.orellana360.app.data.TourismRepository
import com.orellana360.app.model.Attraction
import com.orellana360.app.model.Canton
import com.orellana360.app.model.Community
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Atractivos y comunidades del cantón recibido en `cantonId`. */
class CantonViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    data class UiState(
        val loading: Boolean = true,
        val attractions: List<Attraction> = emptyList(),
        val communities: List<Community> = emptyList()
    )

    val canton: Canton? = Cantons.byId(savedStateHandle["cantonId"])

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        val id = canton?.id
        viewModelScope.launch {
            _state.value = withContext(Dispatchers.IO) {
                val app = getApplication<Application>()
                UiState(
                    loading = false,
                    attractions = TourismRepository.attractions(app).filter { it.cantonId == id },
                    communities = TourismRepository.communities(app).filter { it.cantonId == id }
                )
            }
        }
    }
}
