package com.orellana360.app.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

/** Opción del menú principal: uno de los cantones de la provincia de Orellana. */
data class Canton(
    val id: String,
    @StringRes val nameRes: Int,
    @DrawableRes val imageRes: Int,
    @DrawableRes val iconRes: Int
)
