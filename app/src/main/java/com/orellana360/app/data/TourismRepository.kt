package com.orellana360.app.data

import android.content.Context
import com.orellana360.app.model.Attraction
import com.orellana360.app.model.Category
import com.orellana360.app.model.Community
import com.orellana360.app.model.Species
import org.json.JSONArray
import org.json.JSONObject

/**
 * Fuente única de los datos turísticos de la app (offline-first).
 *
 * Lee los JSON de `assets/data/` una sola vez y los mantiene en memoria.
 * Los textos con "Información pendiente de validación en campo." se completan con el
 * levantamiento de campo (ver PENDIENTES_CONTENIDO.md), editando solo los JSON.
 */
object TourismRepository {

    private const val BASE = "data"

    @Volatile private var attractions: List<Attraction>? = null
    @Volatile private var species: List<Species>? = null
    @Volatile private var communities: List<Community>? = null

    fun attractions(context: Context): List<Attraction> =
        attractions ?: load(context, "attractions.json", ::parseAttraction).also { attractions = it }

    fun attraction(context: Context, id: Int): Attraction? =
        attractions(context).find { it.id == id }

    fun species(context: Context): List<Species> =
        species ?: load(context, "species.json", ::parseSpecies).also { species = it }

    fun communities(context: Context): List<Community> =
        communities ?: load(context, "communities.json", ::parseCommunity).also { communities = it }

    private fun <T> load(context: Context, file: String, parse: (JSONObject) -> T): List<T> {
        val text = context.applicationContext.assets.open("$BASE/$file")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
        val array = JSONArray(text)
        return List(array.length()) { parse(array.getJSONObject(it)) }
    }

    private fun parseAttraction(json: JSONObject) = Attraction(
        id = json.getInt("id"),
        name = json.getString("name"),
        description = json.getString("description"),
        category = Category.valueOf(json.getString("category")),
        cantonId = json.getString("cantonId"),
        location = json.getString("location"),
        distance = json.optString("distance"),
        rating = json.optDouble("rating", 0.0),
        imageFolder = json.optString("imageFolder"),
        latitude = json.optDouble("latitude", 0.0),
        longitude = json.optDouble("longitude", 0.0),
        coordinatesVerified = json.optBoolean("coordinatesVerified", false),
        activities = json.stringList("activities"),
        biodiversity = json.stringList("biodiversity"),
        culture = json.optString("culture"),
        howToGet = json.optString("howToGet"),
        services = json.stringList("services")
    )

    private fun parseSpecies(json: JSONObject) = Species(
        id = json.getInt("id"),
        name = json.getString("name"),
        scientificName = json.getString("scientificName"),
        description = json.getString("description"),
        status = json.getString("status"),
        habitat = json.getString("habitat"),
        sightings = json.optInt("sightings"),
        altitude = json.optString("altitude"),
        attractionIds = json.optJSONArray("attractionIds")
            ?.let { array -> List(array.length()) { array.getInt(it) } }
            .orEmpty()
    )

    private fun parseCommunity(json: JSONObject) = Community(
        id = json.getInt("id"),
        name = json.getString("name"),
        description = json.getString("description"),
        cantonId = json.optString("cantonId").takeUnless { json.isNull("cantonId") || it.isBlank() },
        location = json.getString("location"),
        distance = json.optString("distance"),
        tags = json.stringList("tags"),
        activities = json.stringList("activities"),
        shortName = json.getString("shortName")
    )

    private fun JSONObject.stringList(key: String): List<String> {
        val array = optJSONArray(key) ?: return emptyList()
        return List(array.length()) { array.getString(it) }
    }
}
