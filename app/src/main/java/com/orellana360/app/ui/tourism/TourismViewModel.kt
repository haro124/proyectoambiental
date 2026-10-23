package com.orellana360.app.ui.tourism

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.orellana360.app.data.TourismRepository
import com.orellana360.app.model.Attraction
import com.orellana360.app.model.Category
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Lista de atractivos filtrada por la búsqueda y la categoría elegida. */
class TourismViewModel(application: Application) : AndroidViewModel(application) {

    private val all = MutableStateFlow<List<Attraction>>(emptyList())
    private val query = MutableStateFlow("")
    private val _category = MutableStateFlow<Category?>(null)

    /** Categoría elegida; null = "Todos". */
    val category: StateFlow<Category?> = _category.asStateFlow()

    /** Categorías que tienen al menos un sitio, en el orden del enum (para los chips). */
    val categories: StateFlow<List<Category>> =
        all.map { list -> Category.entries.filter { c -> list.any { it.category == c } } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val attractions: StateFlow<List<Attraction>> =
        combine(all, query, _category) { list, q, c -> list.filter { it.matches(q, c) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            all.value = withContext(Dispatchers.IO) {
                TourismRepository.attractions(getApplication())
            }
        }
    }

    fun setQuery(value: String) {
        query.value = value
    }

    fun setCategory(value: Category?) {
        _category.value = value
    }

    private fun Attraction.matches(query: String, category: Category?): Boolean {
        val q = query.lowercase()
        val matchesQuery = q.isEmpty() ||
                name.lowercase().contains(q) ||
                description.lowercase().contains(q)
        return matchesQuery && (category == null || this.category == category)
    }
}
