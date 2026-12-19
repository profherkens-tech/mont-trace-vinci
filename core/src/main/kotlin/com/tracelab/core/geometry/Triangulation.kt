package com.tracelab.core.geometry

import kotlin.math.sqrt

data class Point3(
    val x: Double,
    val y: Double,
    val z: Double,
)

data class Point2(
    val x: Double,
    val y: Double,
)

data class Triangle3D(
    val a: Point3,
    val b: Point3,
    val c: Point3,
)

data class Triangle2D(
    val a: Point2,
    val b: Point2,
    val c: Point2,
)

object Triangulation {

    fun distance(a: Point3, b: Point3): Double {
        val dx = a.x - b.x
        val dy = a.y - b.y
        val dz = a.z - b.z
        return sqrt(dx * dx + dy * dy + dz * dz)
    }

    fun unfold(triangle: Triangle3D): Triangle2D {
        val ab = distance(triangle.a, triangle.b)
        val ac = distance(triangle.a, triangle.c)
        val bc = distance(triangle.b, triangle.c)
        require(ab > 0 && ac > 0 && bc > 0)

        val x = (ac * ac + ab * ab - bc * bc) / (2.0 * ab)
        val y2 = ac * ac - x * x
        require(y2 >= -1e-8) { "Triangle impossible" }
        val y = sqrt(y2.coerceAtLeast(0.0))

        return Triangle2D(
            Point2(0.0, 0.0),
            Point2(ab, 0.0),
            Point2(x, y),
        )
    }
}
