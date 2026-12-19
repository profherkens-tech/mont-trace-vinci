package com.tracelab.core.geometry

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot

class ConeFrustumCalculatorTest {

    @Test
    fun slantHeight_matchesPythagoras() {
        val res = ConeFrustumCalculator.calculate(R = 100.0, r = 50.0, H = 250.0)
        assertEquals(hypot(250.0, 50.0), res.slantHeight, 1e-9)
        assertEquals(254.9509757, res.slantHeight, 1e-6)
    }

    @Test
    fun sectorAngle_consistentWithBothRadii() {
        val res = ConeFrustumCalculator.calculate(R = 100.0, r = 50.0, H = 250.0)
        val betaFromLarge = 360.0 * 100.0 / res.outerDevelopmentRadius
        val betaFromSmall = 360.0 * 50.0 / res.innerDevelopmentRadius
        assertEquals(res.sectorAngleDeg, betaFromLarge, 1e-9)
        assertEquals(res.sectorAngleDeg, betaFromSmall, 1e-9)
    }

    @Test
    fun formulasContainNumericalSubstitution() {
        val res = ConeFrustumCalculator.calculate(R = 100.0, r = 50.0, H = 250.0)
        val slant = res.formulas.first { it.id == "cone.slant" }
        assertTrue(slant.numericalFormula.contains("250.0"))
        assertTrue(slant.numericalFormula.contains("100.0"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun equalRadii_rejected() {
        ConeFrustumCalculator.calculate(R = 50.0, r = 50.0, H = 100.0)
    }
}
