package com.tracelab.core.model

data class Point2D(
    val x: Double,
    val y: Double,
)

data class GeometryResult(
    val developedPoints: List<Point2D>,
    val generators: GeneratrixSet,
    val formulas: List<CalculationStep>,
    val warnings: List<String>,
    val totalArea: Double,
    val theoreticalWeight: Double,
)
