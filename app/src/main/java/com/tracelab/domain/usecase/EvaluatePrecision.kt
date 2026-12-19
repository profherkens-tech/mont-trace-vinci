package com.tracelab.domain.usecase

import com.tracelab.core.geometry.GeometryMath

data class PrecisionEvaluation(
    val generators: Int,
    val error: Double,
    val accepted: Boolean,
    val xp: Int,
)

class EvaluatePrecision {

    fun evaluate(radius: Double, generators: Int, toleranceMm: Double): PrecisionEvaluation {
        val error = GeometryMath.chordError(radius, generators)
        val accepted = error <= toleranceMm
        val xp = if (accepted) maxOf(10, 100 - generators) else 0
        return PrecisionEvaluation(generators, error, accepted, xp)
    }
}
