package com.tracelab.core.model

data class PieceParams(
    val type: PieceType,
    val diameterLarge: Double = 200.0,
    val diameterSmall: Double = 100.0,
    val width: Double = 300.0,
    val depth: Double = 200.0,
    val height: Double = 250.0,
    val offsetX: Double = 0.0,
    val offsetY: Double = 0.0,
    val cutAngle: Double = 0.0,
    val thickness: Double = 2.0,
    val kFactor: Double = 0.5,
    val surfaceReference: SurfaceReference = SurfaceReference.NEUTRAL,
    val weldAllowance: Double = 0.0,
    val overlap: Double = 0.0,
    val cuttingGap: Double = 0.0,
    val generators: Int = 24,
    val densityGcm3: Double = 7.85,
    val unit: UnitSystem = UnitSystem.MM,
)
