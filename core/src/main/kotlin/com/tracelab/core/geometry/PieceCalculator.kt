package com.tracelab.core.geometry

import com.tracelab.core.model.GeometryResult
import com.tracelab.core.model.PieceParams

interface PieceCalculator {
    fun calculate(params: PieceParams): GeometryResult
}
