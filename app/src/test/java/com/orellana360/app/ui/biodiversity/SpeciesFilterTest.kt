package com.orellana360.app.ui.biodiversity

import com.orellana360.app.model.Species
import org.junit.Assert.assertEquals
import org.junit.Test

class SpeciesFilterTest {

    private val jaguar = Species(2, "Jaguar", "Panthera onca", "", "", "", 0, "")
    private val ceibo = Species(3, "Ceibo", "Ceiba pentandra", "", "", "", 0, "")

    @Test
    fun `busca por nombre común o científico`() {
        assertEquals(listOf(jaguar), filterSpecies(listOf(jaguar, ceibo), "panthera"))
        assertEquals(listOf(ceibo), filterSpecies(listOf(jaguar, ceibo), "CEIBO"))
        assertEquals(listOf(jaguar, ceibo), filterSpecies(listOf(jaguar, ceibo), ""))
    }
}
