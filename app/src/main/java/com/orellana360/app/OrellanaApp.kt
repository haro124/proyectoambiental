package com.orellana360.app

import android.app.Application
import com.orellana360.app.util.FavoritesManager
import com.orellana360.app.util.RatingsManager

/** Inicializa lo que se guarda en el teléfono antes de que se cree cualquier pantalla. */
class OrellanaApp : Application() {

    override fun onCreate() {
        super.onCreate()
        FavoritesManager.init(this)
        RatingsManager.init(this)
    }
}
