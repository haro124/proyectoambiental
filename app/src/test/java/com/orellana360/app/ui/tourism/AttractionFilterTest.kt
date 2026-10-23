package com.orellana360.app.ui.tourism

import com.orellana360.app.model.Attraction
import com.orellana360.app.model.Category
import org.junit.Assert.assertEquals
import org.junit.Test

class AttractionFilterTest {

    private fun attraction(id: Int, name: String, category: Category, description: String = "") =
        Attraction(
            id = id, name = name, description = description, category = category,
            cantonId = "loreto", location = "", distance = "", rating = 0.0
        )

    private val laguna = attraction(1, "ILA KUCHA", Category.AGUA, "Laguna cristalina")
    private val cascada = attraction(2, "Ishpingo Pakcha", Category.AGUA)
    private val cueva = attraction(3, "Cavernas de Guami", Category.CAVERNAS)
    private val all = listOf(laguna, cascada, cueva)

    @Test
    fun `sin filtros devuelve todo`() {
        assertEquals(all, filterAttractions(all, "", null))
    }

    @Test
    fun `busca en nombre y descripción sin distinguir mayúsculas`() {
        assertEquals(listOf(laguna), filterAttractions(all, "  ila ", null))
        assertEquals(listOf(laguna), filterAttractions(all, "CRISTALINA", null))
    }

    @Test
    fun `filtra por categoría del enum`() {
        assertEquals(listOf(laguna, cascada), filterAttractions(all, "", Category.AGUA))
        assertEquals(listOf(cueva), filterAttractions(all, "guami", Category.CAVERNAS))
        assertEquals(emptyList<Attraction>(), filterAttractions(all, "guami", Category.AGUA))
    }

    @Test
    fun `solo ofrece categorías con sitios, en orden del enum`() {
        assertEquals(listOf(Category.AGUA, Category.CAVERNAS), categoriesWithSites(listOf(cueva, laguna)))
    }
}
