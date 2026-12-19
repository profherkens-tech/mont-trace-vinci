package com.tracelab.core.geometry

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.cos

class GeometryMathTest {

    @Test
    fun angularStep_knownValues() {
        assertEquals(30.0, GeometryMath.angularStep(12), 1e-9)
        assertEquals(15.0, GeometryMath.angularStep(24), 1e-9)
        assertEquals(10.0, GeometryMath.angularStep(36), 1e-9)
        assertEquals(7.5, GeometryMath.angularStep(48), 1e-9)
        assertEquals(5.0, GeometryMath.angularStep(72), 1e-9)
    }

    @Test(expected = IllegalArgumentException::class)
    fun angularStep_oddN_rejected() {
        GeometryMath.angularStep(7)
    }

    @Test
    fun chordError_matchesFormula() {
        val r = 100.0
        val n = 24
        assertEquals(r * (1.0 - cos(PI / n)), GeometryMath.chordError(r, n), 1e-12)
    }

    @Test
    fun chordError_decreasesWithN() {
        val r = 100.0
        var previous = Double.MAX_VALUE
        for (n in listOf(12, 24, 36, 48, 72)) {
            val err = GeometryMath.chordError(r, n)
            assertTrue(err < previous)
            previous = err
        }
    }

    @Test
    fun chordError_quadruples_whenNDoubles() {
        val r = 250.0
        val e24 = GeometryMath.chordError(r, 24)
        val e48 = GeometryMath.chordError(r, 48)
        assertEquals(e24 / 4.0, e48, e24 * 0.01)
    }
}
