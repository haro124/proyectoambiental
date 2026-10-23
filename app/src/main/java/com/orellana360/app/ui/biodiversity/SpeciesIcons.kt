package com.orellana360.app.ui.biodiversity

import androidx.annotation.DrawableRes
import com.orellana360.app.R
import com.orellana360.app.model.Species

/** Ícono ilustrativo de la especie (todavía no hay fotos propias). */
@DrawableRes
fun Species.iconRes(): Int = when (id) {
    1 -> R.drawable.ic_parrot
    2 -> R.drawable.ic_jaguar
    else -> R.drawable.ic_leaf
}
