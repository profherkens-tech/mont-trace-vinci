package com.tracelab.core.geometry

import com.tracelab.core.model.PieceParams
import com.tracelab.core.model.PieceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI

class CylinderEngineTest {

    @Test
    fun developedWidthIsCircumferencePlusAllowances() {
        val params = PieceParams(
            type = PieceType.CYLINDER,
            diameterLarge = 200.0,
            height = 300.0,
            thickness = 2.0,
            surfaceReference = com.tracelab.core.model.SurfaceReference.NEUTRAL,
            weldAllowance = 5.0,
            overlap = 3.0,
            cuttingGap = 1.0,
            generators = 24,
        )

        val result = CylinderEngine.calculate(params)
        assertEquals(2.0 * PI * 100.0 + 9.0, result.developedPoints[1].x, 1e-9)
    }

    @Test
    fun allowancesDoNotChangeGeneratorPitch() {
        val params = PieceParams(
            type = PieceType.CYLINDER,
            diameterLarge = 200.0,
            height = 300.0,
            weldAllowance = 12.0,
            generators = 24,
        )
        val result = CylinderEngine.calculate(params)
        val expectedPitch = 2.0 * PI * 100.0 / 24.0

        assertEquals(expectedPitch, result.generators.items[1].x, 1e-9)
        assertEquals(2.0 * PI * 100.0, result.generators.items.last().x, 1e-9)
        assertTrue(result.generators.items.last().x < result.developedPoints[1].x)
    }

    @Test
    fun cylinderGeneratricesHaveTheShellHeight() {
        val result = CylinderEngine.calculate(
            PieceParams(type = PieceType.CYLINDER, height = 325.0, generators = 24),
        )
        assertTrue(result.generators.items.all { it.trueLength == 325.0 && it.projectedLength == 325.0 })
    }

    @Test
    fun areaAndWeightIncludeTheManufacturingAllowance() {
        val params = PieceParams(
            type = PieceType.CYLINDER,
            diameterLarge = 100.0,
            height = 100.0,
            thickness = 1.0,
            weldAllowance = 10.0,
            generators = 24,
        )
        val result = CylinderEngine.calculate(params)
        val expectedArea = (2.0 * PI * 50.0 + 10.0) * 100.0
        assertEquals(expectedArea, result.totalArea, 1e-9)
        assertEquals(expectedArea * 1.0 * 7.85 / 1_000_000.0, result.theoreticalWeight, 1e-9)
    }
}
