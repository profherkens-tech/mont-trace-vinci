package com.tracelab.core

import kotlin.math.PI
import kotlin.math.round

object GeometryMath {
    const val MM_PER_CM = 10.0
    const val MM_PER_M = 1_000.0
    const val DEFAULT_TOLERANCE_MM = 0.01

    fun circumference(diameterMm: Double): Double {
        require(diameterMm.isFinite() && diameterMm > 0.0) { "Le diamètre doit être positif." }
        return PI * diameterMm
    }

    fun roundTo(value: Double, decimals: Int = 2): Double {
        require(decimals >= 0)
        val factor = 10.0.pow(decimals)
        return round(value * factor) / factor
    }

    private fun Double.pow(exponent: Int): Double {
        var result = 1.0
        repeat(exponent) { result *= this }
        return result
    }
}
