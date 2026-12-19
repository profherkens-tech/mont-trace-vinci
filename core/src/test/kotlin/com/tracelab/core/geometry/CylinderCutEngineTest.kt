package com.tracelab.core.geometry

import com.tracelab.core.model.PieceParams
import com.tracelab.core.model.PieceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.tan

class CylinderCutEngineTest {

    private fun params() = PieceParams(
        type = PieceType.CYLINDER_CUT,
        diameterLarge = 200.0,
        height = 300.0,
        cutAngle = 20.0,
        generators = 24,
    )

    @Test
    fun heightFollowsSinusoid() {
        val p = params()
        val result = CylinderCutEngine.calculate(p)
        val R = 100.0
        val expected = 300.0 + R * tan(Math.toRadians(20.0)) * cos(2.0 * PI * 6 / 24)
        assertEquals(expected, result.generators.items[6].trueLength, 1e-9)
    }

    @Test
    fun contourHasNPlus3Points() {
        val result = CylinderCutEngine.calculate(params())
        assertEquals(24 + 3, result.developedPoints.size)
    }

    @Test
    fun areaEqualsWidthTimesMeanHeight() {
        val result = CylinderCutEngine.calculate(params())
        assertEquals(2.0 * PI * 100.0 * 300.0, result.totalArea, 1e-6)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsCutThroughZeroHeight() {
        CylinderCutEngine.calculate(params().copy(height = 30.0, cutAngle = 20.0))
    }

    @Test
    fun engineDispatchesCylinderCut() {
        val result = PieceCalculationEngine().calculate(params())
        assertEquals(24, result.generators.count)
        assertTrue(result.formulas.any { it.id == "cut.height" })
    }
}
