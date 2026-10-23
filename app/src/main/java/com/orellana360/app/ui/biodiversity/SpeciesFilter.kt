package com.orellana360.app.ui.biodiversity

import com.orellana360.app.model.Species

/** Filtra por nombre común o científico, sin distinguir mayúsculas. */
internal fun filterSpecies(species: List<Species>, query: String): List<Species> {
    val q = query.trim().lowercase()
    return species.filter {
        q.isEmpty() ||
                it.name.lowercase().contains(q) ||
                it.scientificName.lowercase().contains(q)
    }
}
