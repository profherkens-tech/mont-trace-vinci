package com.tracelab.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI

class CylinderEngineTest {
    @Test
    fun developmentWidthEqualsCircumference() {
        val result = CylinderEngine.calculate(CylinderInput(diameterMm = 100.0, heightMm = 250.0))
        assertEquals(PI * 100.0, result.dimensionsMm["Développé"]!!, 1e-9)
        assertEquals(250.0, result.dimensionsMm["Hauteur"]!!, 1e-9)
        assertTrue(result.isValid)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNonPositiveDiameter() {
        CylinderEngine.calculate(CylinderInput(diameterMm = 0.0, heightMm = 100.0))
    }
}
