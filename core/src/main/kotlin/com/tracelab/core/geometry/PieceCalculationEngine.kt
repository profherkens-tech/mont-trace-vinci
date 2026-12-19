package com.tracelab.core.geometry

import com.tracelab.core.model.GeometryResult
import com.tracelab.core.model.PieceParams
import com.tracelab.core.model.PieceType

/**
 * Single entry point for piece calculations.
 * Unsupported families fail explicitly instead of returning approximate geometry.
 */
class PieceCalculationEngine {

    fun calculate(params: PieceParams): GeometryResult {
        PieceParamsValidator.requireValid(params)
        return when (params.type) {
            PieceType.CYLINDER -> CylinderEngine.calculate(params)
            PieceType.CONE, PieceType.CONE_FRUSTUM -> ConeFrustumEngine.calculate(params)
            else -> throw UnsupportedOperationException(
                "Calculateur non implémenté : ${params.type}",
            )
        }
    }
}
