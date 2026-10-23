package com.orellana360.app.ui.biodiversity

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.orellana360.app.data.TourismRepository
import com.orellana360.app.model.Species
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Especies filtradas por nombre común o científico. */
class BiodiversityViewModel(application: Application) : AndroidViewModel(application) {

    private val all = MutableStateFlow<List<Species>>(emptyList())
    private val query = MutableStateFlow("")

    val species: StateFlow<List<Species>> =
        combine(all, query) { list, q ->
            val text = q.lowercase()
            list.filter {
                text.isEmpty() ||
                        it.name.lowercase().contains(text) ||
                        it.scientificName.lowercase().contains(text)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            all.value = withContext(Dispatchers.IO) {
                TourismRepository.species(getApplication())
            }
        }
    }

    fun setQuery(value: String) {
        query.value = value
    }
}
