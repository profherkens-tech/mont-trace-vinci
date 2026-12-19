package com.tracelab.core.model

data class Generatrix(
    val index: Int,
    val angleDeg: Double,
    val x: Double,
    val y: Double,
    val trueLength: Double,
    val projectedLength: Double,
)

data class GeneratrixSet(
    val count: Int,
    val angularStep: Double,
    val chordError: Double,
    val items: List<Generatrix>,
)
