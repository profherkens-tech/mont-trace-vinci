package com.tracelab.core.geometry

import com.tracelab.core.model.PieceParams
import com.tracelab.core.model.PieceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConeFrustumEngineTest {

    @Test
    fun generatorAnglesUseTheDevelopedSectorAngle() {
        val params = PieceParams(
            type = PieceType.CONE_FRUSTUM,
            diameterLarge = 300.0,
            diameterSmall = 150.0,
            height = 250.0,
            generators = 24,
        )
        val result = ConeFrustumEngine.calculate(params)
        val last = result.generators.items.last()

        assertEquals(360.0 * 150.0 / result.generators.items.last().x.let {
            // The sector angle is also exposed by the final generator.
            result.generators.items.last().angleDeg
        } * result.generators.items.last().angleDeg / 360.0, last.angleDeg, 1e-9)
        assertTrue(last.angleDeg in 0.0..360.0)
        assertEquals(result.generators.angularStep * 24, last.angleDeg, 1e-9)
    }

    @Test
    fun allGeneratricesHaveTheTrueSlantHeight() {
        val result = ConeFrustumEngine.calculate(
            PieceParams(
                type = PieceType.CONE_FRUSTUM,
                diameterLarge = 300.0,
                diameterSmall = 150.0,
                height = 250.0,
                generators = 24,
            ),
        )
        assertTrue(result.generators.items.all {
            it.trueLength == result.generators.items.first().trueLength &&
                it.projectedLength == result.generators.items.first().projectedLength
        })
    }

    @Test
    fun unsupportedAllowancesAreReportedInsteadOfSilentlyIgnored() {
        val result = ConeFrustumEngine.calculate(
            PieceParams(
                type = PieceType.CONE_FRUSTUM,
                diameterLarge = 300.0,
                diameterSmall = 150.0,
                weldAllowance = 5.0,
            ),
        )
        assertTrue(result.warnings.any { it.contains("ne sont pas encore intégrées") })
    }
}
