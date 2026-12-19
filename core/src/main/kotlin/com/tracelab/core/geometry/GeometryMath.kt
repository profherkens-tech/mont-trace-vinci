package com.tracelab.core.geometry

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

object GeometryMath {

    fun angularStep(n: Int): Double {
        require(n >= 4 && n % 2 == 0) { "N doit etre pair et >= 4" }
        return 360.0 / n
    }

    fun chordLength(radius: Double, n: Int): Double {
        require(radius > 0)
        require(n >= 4 && n % 2 == 0)
        return 2.0 * radius * sin(PI / n)
    }

    fun arcLength(radius: Double, n: Int): Double {
        require(radius > 0)
        require(n >= 4 && n % 2 == 0)
        return 2.0 * PI * radius / n
    }

    fun chordError(radius: Double, n: Int): Double {
        require(radius > 0)
        require(n >= 4 && n % 2 == 0)
        return radius * (1.0 - cos(PI / n))
    }

    fun trueLength(horizontal: Double, vertical: Double): Double {
        return hypot(horizontal, vertical)
    }
}
