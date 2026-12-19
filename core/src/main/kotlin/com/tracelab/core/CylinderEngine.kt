package com.tracelab.core

import kotlin.math.PI

data class CylinderInput(
    val diameterMm: Double,
    val heightMm: Double,
    /** Optional number of equal divisions for teaching/construction marks. */
    val divisions: Int = 12,
)

/** Exact development of a straight circular cylinder without allowance or seam overlap. */
object CylinderEngine {
    fun calculate(input: CylinderInput): GeometryResult {
        require(input.diameterMm.isFinite() && input.diameterMm > 0.0) {
            "Le diamètre doit être positif."
        }
        require(input.heightMm.isFinite() && input.heightMm > 0.0) {
            "La hauteur doit être positive."
        }
        require(input.divisions >= 3) { "Il faut au moins 3 divisions." }

        val circumference = PI * input.diameterMm
        val width = circumference
        val height = input.heightMm
        val outline = listOf(
            Point2D(0.0, 0.0),
            Point2D(width, 0.0),
            Point2D(width, height),
            Point2D(0.0, height),
            Point2D(0.0, 0.0),
        )
        val lines = (0..input.divisions).map { index ->
            val x = circumference * index / input.divisions
            GeometryLine(
                start = Point2D(x, 0.0),
                end = Point2D(x, height),
                label = if (index == 0 || index == input.divisions) "Joint" else "Division $index",
                kind = if (index == 0 || index == input.divisions) LineKind.AXIS else LineKind.CONSTRUCTION,
            )
        }

        return GeometryResult(
            title = "Développement d'un cylindre droit",
            outline = outline,
            constructionLines = lines,
            dimensionsMm = mapOf("Diamètre" to input.diameterMm, "Hauteur" to height, "Développé" to width),
            formulas = listOf(
                "P = π × D",
                "P = π × ${input.diameterMm} = ${circumference.roundTo(2)} mm",
                "L développé = P",
                "H développé = H = ${height.roundTo(2)} mm",
            ),
        )
    }

    private fun Double.roundTo(decimals: Int): Double {
        val factor = 10.0.pow(decimals)
        return kotlin.math.round(this * factor) / factor
    }

    private fun Double.pow(exponent: Int): Double {\n        var factor = 1.0\n        repeat(exponent) { factor *= this }\n        return factor\n    }
}
