package com.tracelab.core

/** A 2D point expressed in millimetres in the developed sheet's XY plane. */
data class Point2D(val x: Double, val y: Double)

/** A named construction line to be displayed or exported by a downstream module. */
data class GeometryLine(
    val start: Point2D,
    val end: Point2D,
    val label: String,
    val kind: LineKind = LineKind.CONSTRUCTION,
)

enum class LineKind { CONTOUR, CONSTRUCTION, AXIS, DIMENSION }

/** Common calculation output consumed by the UI, formula panel and DXF exporter. */
data class GeometryResult(
    val title: String,
    val outline: List<Point2D>,
    val constructionLines: List<GeometryLine>,
    val dimensionsMm: Map<String, Double>,
    val formulas: List<String>,
    val warnings: List<String> = emptyList(),
) {
    val isValid: Boolean
        get() = outline.size >= 4 &&
            outline.all { it.x.isFinite() && it.y.isFinite() } &&
            dimensionsMm.values.all { it.isFinite() && it > 0.0 }
}
