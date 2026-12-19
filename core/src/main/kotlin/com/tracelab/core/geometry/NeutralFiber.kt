package com.tracelab.core.geometry

import com.tracelab.core.model.SurfaceReference

enum class FiberSide {
    INNER,
    NEUTRAL,
    OUTER,
}

object NeutralFiber {

    fun radius(innerRadius: Double, thickness: Double, k: Double): Double {
        require(innerRadius >= 0)
        require(thickness >= 0)
        require(k in 0.0..1.0)
        return innerRadius + k * thickness
    }

    fun developedLength(
        innerRadius: Double,
        thickness: Double,
        k: Double,
        angleRad: Double,
        side: FiberSide,
    ): Double {
        val r = when (side) {
            FiberSide.INNER -> innerRadius
            FiberSide.NEUTRAL -> radius(innerRadius, thickness, k)
            FiberSide.OUTER -> innerRadius + thickness
        }
        return r * angleRad
    }

    fun neutralRadius(
        nominalRadius: Double,
        thickness: Double,
        k: Double,
        reference: SurfaceReference,
    ): Double {
        require(thickness >= 0)
        require(k in 0.0..1.0)
        return when (reference) {
            SurfaceReference.INNER -> nominalRadius + k * thickness
            SurfaceReference.OUTER -> nominalRadius - (1.0 - k) * thickness
            SurfaceReference.NEUTRAL -> nominalRadius
        }
    }
}
