package com.orellana360.app.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AttractionTest {

    private fun withDistance(distance: String) = Attraction(
        id = 1, name = "", description = "", category = Category.AGUA,
        cantonId = "loreto", location = "", distance = distance, rating = 0.0
    )

    @Test
    fun `distancia por definir o vacía no cuenta como definida`() {
        assertFalse(withDistance("").hasDefinedDistance())
        assertFalse(withDistance("Por definir").hasDefinedDistance())
        assertTrue(withDistance("12 km").hasDefinedDistance())
    }
}
