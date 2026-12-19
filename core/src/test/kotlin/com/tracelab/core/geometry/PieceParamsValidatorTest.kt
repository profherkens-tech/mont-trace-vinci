package com.tracelab.core.geometry

import com.tracelab.core.model.PieceParams
import com.tracelab.core.model.PieceType
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test

class PieceParamsValidatorTest {

    @Test
    fun acceptsValidCylinderParameters() {
        assertTrue(PieceParamsValidator.validate(PieceParams(type = PieceType.CYLINDER)).isEmpty())
    }

    @Test
    fun rejectsOddOrTooSmallGeneratorCount() {
        val odd = PieceParamsValidator.validate(PieceParams(type = PieceType.CYLINDER, generators = 7))
        val tooSmall = PieceParamsValidator.validate(PieceParams(type = PieceType.CYLINDER, generators = 2))
        assertTrue(odd.any { it.contains("génératrices") })
        assertTrue(tooSmall.any { it.contains("génératrices") })
    }

    @Test
    fun rejectsNonFiniteAndNegativeAllowances() {
        val errors = PieceParamsValidator.validate(
            PieceParams(type = PieceType.CYLINDER, weldAllowance = Double.NaN, overlap = -2.0),
        )
        assertTrue(errors.any { it.contains("finie") })
        assertTrue(errors.any { it.contains("recouvrement") })
    }

    @Test
    fun rejectsInvalidConeDiameters() {
        val errors = PieceParamsValidator.validate(
            PieceParams(type = PieceType.CONE_FRUSTUM, diameterLarge = 100.0, diameterSmall = 120.0),
        )
        assertTrue(errors.any { it.contains("petit diamètre") })
    }

    @Test
    fun acceptsApexConeWithZeroSmallDiameter() {
        assertTrue(
            PieceParamsValidator.validate(
                PieceParams(type = PieceType.CONE, diameterLarge = 200.0, diameterSmall = 0.0),
            ).isEmpty(),
        )
    }
}
