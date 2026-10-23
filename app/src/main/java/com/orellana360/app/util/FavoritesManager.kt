package com.orellana360.app.util

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Favoritos del usuario, guardados en el teléfono (SharedPreferences): sobreviven al cierre de la app.
 * Se inicializa una vez en [com.orellana360.app.OrellanaApp].
 */
object FavoritesManager {

    private const val PREFS = "favorites"
    private const val KEY_IDS = "ids"

    private lateinit var prefs: SharedPreferences
    private val _favorites = MutableStateFlow<Set<Int>>(emptySet())

    /** Ids de los atractivos favoritos; se actualiza en cada cambio. */
    val favorites: StateFlow<Set<Int>> = _favorites.asStateFlow()

    fun init(context: Context) {
        if (::prefs.isInitialized) return
        prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        _favorites.value = prefs.getStringSet(KEY_IDS, emptySet())
            .orEmpty()
            .mapNotNull { it.toIntOrNull() }
            .toSet()
    }

    fun isFavorite(id: Int): Boolean = id in _favorites.value

    fun toggleFavorite(id: Int): Boolean {
        val updated = _favorites.value.let { if (id in it) it - id else it + id }
        _favorites.value = updated
        prefs.edit().putStringSet(KEY_IDS, updated.map { it.toString() }.toSet()).apply()
        return id in updated
    }

    fun getFavorites(): Set<Int> = _favorites.value

    /** Borra todos los favoritos guardados en el teléfono (Ajustes de Perfil). */
    fun clear() {
        _favorites.value = emptySet()
        prefs.edit().remove(KEY_IDS).apply()
    }
}
