package com.orellana360.app.ui.map

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.orellana360.app.data.TourismRepository
import com.orellana360.app.model.Attraction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Sitios con coordenadas para pintar en el mapa; null mientras se cargan. */
class MapViewModel(application: Application) : AndroidViewModel(application) {

    private val _sites = MutableStateFlow<List<Attraction>?>(null)
    val sites: StateFlow<List<Attraction>?> = _sites.asStateFlow()

    init {
        viewModelScope.launch {
            _sites.value = withContext(Dispatchers.IO) {
                TourismRepository.attractions(getApplication())
                    .filter { it.latitude != 0.0 || it.longitude != 0.0 }
            }
        }
    }
}
