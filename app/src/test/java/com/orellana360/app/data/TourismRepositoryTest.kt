package com.orellana360.app.data

import com.orellana360.app.model.Category
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class TourismRepositoryTest {

    private fun asset(name: String) = File("src/main/assets/data/$name").readText()

    @Test
    fun `parsea un atractivo con campos opcionales ausentes`() {
        val list = TourismRepository.parseAttractions(
            """[{"id": 7, "name": "Sitio", "description": "Desc", "category": "CAVERNAS",
                "cantonId": "loreto", "location": "Loreto"}]"""
        )

        val a = list.single()
        assertEquals(7, a.id)
        assertEquals(Category.CAVERNAS, a.category)
        assertEquals("loreto", a.cantonId)
        assertEquals("", a.distance)
        assertEquals(0.0, a.rating, 0.0)
        assertFalse(a.coordinatesVerified)
        assertTrue(a.activities.isEmpty())
    }

    @Test
    fun `comunidad con cantonId null queda sin cantón`() {
        val list = TourismRepository.parseCommunities(
            """[{"id": 1, "name": "C", "description": "D", "cantonId": null,
                "location": "L", "distance": "", "tags": ["a"], "shortName": "C"}]"""
        )
        assertNull(list.single().cantonId)
    }

    @Test
    fun `los atractivos de la app son válidos`() {
        val attractions = TourismRepository.parseAttractions(asset("attractions.json"))
        val cantonIds = Cantons.all.map { it.id }.toSet()

        assertTrue(attractions.isNotEmpty())
        assertEquals("ids repetidos", attractions.size, attractions.map { it.id }.toSet().size)
        attractions.forEach { a ->
            assertTrue("${a.name}: cantón desconocido ${a.cantonId}", a.cantonId in cantonIds)
            assertTrue(
                "${a.name}: no existe assets/sitios/${a.imageFolder}",
                File("src/main/assets/sitios/${a.imageFolder}").isDirectory
            )
        }
    }

    @Test
    fun `las especies solo apuntan a atractivos existentes`() {
        val attractionIds = TourismRepository.parseAttractions(asset("attractions.json")).map { it.id }.toSet()
        val species = TourismRepository.parseSpecies(asset("species.json"))

        assertTrue(species.isNotEmpty())
        species.forEach { s ->
            assertTrue("${s.name}: atractivo inexistente", attractionIds.containsAll(s.attractionIds))
        }
    }

    @Test
    fun `las comunidades usan cantones existentes o null`() {
        val cantonIds = Cantons.all.map { it.id }.toSet()
        TourismRepository.parseCommunities(asset("communities.json")).forEach { c ->
            assertTrue("${c.name}: cantón desconocido", c.cantonId == null || c.cantonId in cantonIds)
        }
    }
}
