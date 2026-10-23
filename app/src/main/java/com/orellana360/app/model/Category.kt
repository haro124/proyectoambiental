package com.orellana360.app.model

import androidx.annotation.StringRes
import com.orellana360.app.R

/**
 * Tipo de atractivo. En `assets/data/attractions.json` se guarda el nombre de la constante
 * (por ejemplo "AGUA"); la etiqueta visible sale de strings.xml para poder traducirla.
 */
enum class Category(@StringRes val labelRes: Int) {
    /** Lagunas, cascadas y ríos. */
    AGUA(R.string.category_water),
    CAVERNAS(R.string.category_caves),
    RECREACION(R.string.category_recreation)
}
