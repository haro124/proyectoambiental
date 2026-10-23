package com.orellana360.app.util

import android.content.Context
import android.content.SharedPreferences
import com.orellana360.app.R
import org.json.JSONArray
import org.json.JSONObject

/**
 * Guarda en el teléfono (SharedPreferences, como JSON) las evaluaciones que el usuario
 * deja en la ficha de cada atractivo: sobreviven al cierre de la app.
 * Se inicializa una vez en [com.orellana360.app.OrellanaApp].
 */
object RatingsManager {

    private const val PREFS = "ratings"
    private const val KEY_REVIEWS = "reviews"

    data class Review(val rating: Float, val comment: String)

    private lateinit var prefs: SharedPreferences
    private val reviews = mutableMapOf<Int, MutableList<Review>>()

    fun init(context: Context) {
        if (::prefs.isInitialized) return
        prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        reviews.clear()
        decode(prefs.getString(KEY_REVIEWS, null)).forEach { (id, list) -> reviews[id] = list.toMutableList() }
    }

    fun add(attractionId: Int, rating: Float, comment: String) {
        reviews.getOrPut(attractionId) { mutableListOf() }
            .add(Review(rating, comment.trim()))
        prefs.edit().putString(KEY_REVIEWS, encode(reviews)).apply()
    }

    /** Ids de los sitios que el usuario ya evaluó. */
    fun ratedAttractionIds(): Set<Int> = reviews.filterValues { it.isNotEmpty() }.keys.toSet()

    /** Borra todas las evaluaciones guardadas en el teléfono (Ajustes de Perfil). */
    fun clear() {
        reviews.clear()
        prefs.edit().remove(KEY_REVIEWS).apply()
    }

    fun count(attractionId: Int): Int = reviews[attractionId]?.size ?: 0

    /** Promedio de las evaluaciones del usuario, o null si el sitio aún no tiene ninguna. */
    fun average(attractionId: Int): Float? {
        val list = reviews[attractionId]?.takeIf { it.isNotEmpty() } ?: return null
        return list.map { it.rating }.average().toFloat()
    }

    /**
     * Texto de calificación para la lista y la ficha: promedio de las evaluaciones
     * del usuario si existen, si no el rating base del dato, y si tampoco hay, "Sin calificar".
     */
    fun labelFor(context: Context, attractionId: Int, baseRating: Double): String {
        val average = average(attractionId)
        return when {
            average != null -> context.getString(R.string.rating_value, average)
            baseRating > 0.0 -> context.getString(R.string.rating_value, baseRating.toFloat())
            else -> context.getString(R.string.rating_none)
        }
    }

    /** {"<id>": [{"rating": 4.5, "comment": "..."}]} */
    internal fun encode(data: Map<Int, List<Review>>): String = JSONObject().apply {
        data.forEach { (id, list) ->
            put(id.toString(), JSONArray().apply {
                list.forEach { put(JSONObject().put("rating", it.rating.toDouble()).put("comment", it.comment)) }
            })
        }
    }.toString()

    internal fun decode(raw: String?): Map<Int, List<Review>> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val json = JSONObject(raw)
            json.keys().asSequence().mapNotNull { key ->
                val id = key.toIntOrNull() ?: return@mapNotNull null
                val array = json.getJSONArray(key)
                id to List(array.length()) {
                    val item = array.getJSONObject(it)
                    Review(item.getDouble("rating").toFloat(), item.optString("comment"))
                }
            }.toMap()
        } catch (e: org.json.JSONException) {
            // Datos dañados: se empieza de cero en lugar de cerrar la app.
            emptyMap()
        }
    }
}
