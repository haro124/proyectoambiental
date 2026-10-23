package com.orellana360.app.model

data class Community(
    val id: Int,
    val name: String,
    val description: String,
    /** Id del cantón en [com.orellana360.app.data.Cantons]; null mientras no esté verificado. */
    val cantonId: String?,
    val location: String,
    val distance: String,
    val tags: List<String>,
    val activities: List<String> = emptyList(),
    val shortName: String
)
