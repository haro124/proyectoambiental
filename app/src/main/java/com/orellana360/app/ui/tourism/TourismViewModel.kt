package com.orellana360.app.ui.tourism

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.orellana360.app.data.TourismRepository
import com.orellana360.app.model.Attraction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Lista de atractivos filtrada por la búsqueda y la categoría elegida. */
class TourismViewModel(application: Application) : AndroidViewModel(application) {

    private val all = MutableStateFlow<List<Attraction>>(emptyList())
    private val query = MutableStateFlow("")
    private val category = MutableStateFlow(CATEGORY_ALL)

    val attractions: StateFlow<List<Attraction>> =
        combine(all, query, category) { list, q, c -> list.filter { it.matches(q, c) } }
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

    /** Recibe el texto del chip; en la T11 se reemplaza por un enum de categorías. */
    fun setCategory(value: String) {
        category.value = value
    }

    private fun Attraction.matches(query: String, category: String): Boolean {
        val q = query.lowercase()
        val matchesQuery = q.isEmpty() ||
                name.lowercase().contains(q) ||
                description.lowercase().contains(q)

        val matchesCategory = category == CATEGORY_ALL ||
                this.category == category ||
                (category == "Ríos" && this.category == "Río")

        return matchesQuery && matchesCategory
    }

    companion object {
        const val CATEGORY_ALL = "Todos"
    }
}
