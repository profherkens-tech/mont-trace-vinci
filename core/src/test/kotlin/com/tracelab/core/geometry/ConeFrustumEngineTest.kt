package com.tracelab.core.geometry

import com.tracelab.core.model.PieceParams
import com.tracelab.core.model.PieceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.cos
import kotlin.math.PI

class ConeFrustumEngineTest {

    private fun sampleParams() = PieceParams(
        type = PieceType.CONE_FRUSTUM,
        diameterLarge = 300.0,
        diameterSmall = 150.0,
        height = 250.0,
        generators = 24,
    )

    @Test
    fun generatorAnglesUseTheDevelopedSectorAngle() {
        val params = sampleParams()
        val result = ConeFrustumEngine.calculate(params)
        val expected = ConeFrustumCalculator.calculate(
            params.diameterLarge / 2.0,
            params.diameterSmall / 2.0,
            params.height,
        ).sectorAngleDeg

        assertEquals(expected, result.generators.items.last().angleDeg, 1e-9)
        assertEquals(expected / 24.0, result.generators.angularStep, 1e-9)
        assertEquals(expected, result.generators.items.sumOf {
            if (it.index == 0) 0.0 else result.generators.angularStep
        }, 1e-9)
    }

    @Test
    fun chordErrorUsesTheActualSectorDivisionAngle() {
        val result = ConeFrustumEngine.calculate(sampleParams())
        val radius = result.generators.items.first().let { first ->
            kotlin.math.hypot(first.x, first.y)
        }
        val halfStepRad = Math.toRadians(result.generators.angularStep) / 2.0
        val expected = radius * (1.0 - cos(halfStepRad))
        assertEquals(expected, result.generators.chordError, 1e-9)
    }

    @Test
    fun allGeneratricesHaveTheTrueSlantHeight() {
        val result = ConeFrustumEngine.calculate(sampleParams())
        assertTrue(result.generators.items.all {
            it.trueLength == result.generators.items.first().trueLength &&
                it.projectedLength == result.generators.items.first().projectedLength
        })
    }

    @Test
    fun unsupportedAllowancesAreReportedInsteadOfSilentlyIgnored() {
        val result = ConeFrustumEngine.calculate(sampleParams().copy(weldAllowance = 5.0))
        assertTrue(result.warnings.any { it.contains("ne sont pas encore intégrées") })
    }
}
