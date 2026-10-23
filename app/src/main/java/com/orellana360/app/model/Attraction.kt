package com.orellana360.app.model

data class Attraction(
    val id: Int,
    val name: String,
    val description: String,
    val category: Category,
    /** Id del cantón en [com.orellana360.app.data.Cantons]. */
    val cantonId: String,
    val location: String,
    val distance: String,
    val rating: Double,
    /** Carpeta dentro de assets/sitios que contiene las fotos del sitio. */
    val imageFolder: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    /** true solo cuando las coordenadas se tomaron en campo; si no, son aproximadas. */
    val coordinatesVerified: Boolean = false,
    val activities: List<String> = emptyList(),
    val biodiversity: List<String> = emptyList(),
    val culture: String = "",
    val howToGet: String = "",
    val services: List<String> = emptyList()
) {
    /** false mientras la distancia esté vacía o siga como "Por definir". */
    fun hasDefinedDistance(): Boolean =
        distance.isNotBlank() && !distance.startsWith("Por definir")
}
