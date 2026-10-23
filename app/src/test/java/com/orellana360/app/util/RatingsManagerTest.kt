package com.orellana360.app.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RatingsManagerTest {

    @Test
    fun `las evaluaciones se guardan y se recuperan igual`() {
        val data = mapOf(
            1 to listOf(RatingsManager.Review(4.5f, "Muy lindo"), RatingsManager.Review(3f, "")),
            4 to listOf(RatingsManager.Review(5f, "Comillas \" y ñ"))
        )
        assertEquals(data, RatingsManager.decode(RatingsManager.encode(data)))
    }

    @Test
    fun `datos dañados o vacíos no rompen la app`() {
        assertTrue(RatingsManager.decode("{no es json").isEmpty())
        assertTrue(RatingsManager.decode(null).isEmpty())
        assertTrue(RatingsManager.decode("").isEmpty())
    }
}
