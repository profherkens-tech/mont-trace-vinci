package com.tracelab.domain.usecase

import com.tracelab.core.geometry.PieceCalculationEngine
import com.tracelab.core.model.GeometryResult
import com.tracelab.core.model.PieceParams

class CalculatePiece(
    private val engine: PieceCalculationEngine = PieceCalculationEngine(),
) {
    operator fun invoke(params: PieceParams): GeometryResult = engine.calculate(params)
}
