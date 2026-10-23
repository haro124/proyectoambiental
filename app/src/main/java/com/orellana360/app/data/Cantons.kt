package com.orellana360.app.data

import com.orellana360.app.R
import com.orellana360.app.model.Canton

/** Cantones que se muestran en el menú principal, en el orden de la cuadrícula. */
object Cantons {

    val all = listOf(
        Canton(
            id = "francisco_orellana",
            nameRes = R.string.canton_francisco_orellana,
            imageRes = R.drawable.menu_francisco_orellana,
            iconRes = R.drawable.ic_tower
        ),
        Canton(
            id = "aguarico",
            nameRes = R.string.canton_aguarico,
            imageRes = R.drawable.menu_aguarico,
            iconRes = R.drawable.ic_leaf
        ),
        Canton(
            id = "sacha",
            nameRes = R.string.canton_sacha,
            imageRes = R.drawable.menu_sacha,
            iconRes = R.drawable.ic_mountains
        ),
        Canton(
            id = "loreto",
            nameRes = R.string.canton_loreto,
            imageRes = R.drawable.menu_loreto,
            iconRes = R.drawable.ic_waves
        )
    )

    fun byId(id: String?): Canton? = all.find { it.id == id }
}
