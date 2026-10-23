package com.orellana360.app.ui.tourism

import com.orellana360.app.model.Attraction
import com.orellana360.app.model.Category

/**
 * Filtra por texto (nombre o descripción, sin distinguir mayúsculas) y por categoría.
 * [category] null = todas. Separado del ViewModel para poder probarlo en tests unitarios.
 */
internal fun filterAttractions(
    attractions: List<Attraction>,
    query: String,
    category: Category?
): List<Attraction> {
    val q = query.trim().lowercase()
    return attractions.filter { attraction ->
        val matchesQuery = q.isEmpty() ||
                attraction.name.lowercase().contains(q) ||
                attraction.description.lowercase().contains(q)
        matchesQuery && (category == null || attraction.category == category)
    }
}

/** Categorías que tienen al menos un sitio, en el orden del enum. */
internal fun categoriesWithSites(attractions: List<Attraction>): List<Category> =
    Category.entries.filter { c -> attractions.any { it.category == c } }
