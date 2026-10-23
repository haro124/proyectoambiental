package com.orellana360.app.ui.favorites

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.orellana360.app.data.TourismRepository
import com.orellana360.app.model.Attraction
import com.orellana360.app.util.FavoritesManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Atractivos marcados como favoritos; se actualiza al quitar o poner ♥ en la ficha. Null mientras carga. */
class FavoritesViewModel(application: Application) : AndroidViewModel(application) {

    private val all = MutableStateFlow<List<Attraction>?>(null)

    val favorites: StateFlow<List<Attraction>?> =
        combine(all, FavoritesManager.favorites) { list, ids -> list?.filter { it.id in ids } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        viewModelScope.launch {
            all.value = withContext(Dispatchers.IO) {
                TourismRepository.attractions(getApplication())
            }
        }
    }
}
