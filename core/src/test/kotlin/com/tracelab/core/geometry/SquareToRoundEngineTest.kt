package com.tracelab.core.geometry

import com.tracelab.core.model.PieceParams
import com.tracelab.core.model.PieceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.cos
import kotlin.math.sqrt

class SquareToRoundEngineTest {

    private fun params() = PieceParams(
        type = PieceType.SQUARE_TO_ROUND,
        width = 300.0,
        diameterSmall = 160.0,
        height = 200.0,
        generators = 24,
    )

    @Test
    fun generatrixZero_matchesManual3DDistance() {
        val result = SquareToRoundEngine.calculate(params())
        val expected = sqrt((80.0 + 150.0) * (80.0 + 150.0) + 150.0 * 150.0 + 200.0 * 200.0)
        assertEquals(expected, result.generators.items[0].trueLength, 1e-9)
    }

    @Test
    fun contourIsSingleLoopOf2NPlus2Vertices() {
        val result = SquareToRoundEngine.calculate(params())
        assertEquals(2 * 24 + 2, result.developedPoints.size)
        result.developedPoints.forEach {
            assertTrue(it.x.isFinite() && it.y.isFinite())
        }
    }

    @Test
    fun developedAreaIsPositiveAndWeightConsistent() {
        val p = params()
        val result = SquareToRoundEngine.calculate(p)
        assertTrue(result.totalArea > 0)
        assertEquals(
            result.totalArea * p.thickness * p.densityGcm3 / 1.0e6,
            result.theoreticalWeight,
            1e-9,
        )
    }

    @Test
    fun engineDispatchesSquareToRound() {
        val result = PieceCalculationEngine().calculate(params())
        assertEquals(24, result.generators.count)
        assertTrue(result.formulas.any { it.id == "str.vg" })
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNNotMultipleOf4() {
        SquareToRoundEngine.calculate(params().copy(generators = 18))
    }

    @Test
    fun chordErrorMatchesGeometryMath() {
        val result = SquareToRoundEngine.calculate(params())
        assertEquals(GeometryMath.chordError(80.0, 24), result.generators.chordError, 1e-12)
        assertEquals(80.0 * (1.0 - cos(Math.PI / 24)), result.generators.chordError, 1e-12)
    }
}
