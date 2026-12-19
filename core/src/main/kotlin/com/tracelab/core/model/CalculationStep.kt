package com.tracelab.core.model

data class CalculationStep(
    val id: String,
    val title: String,
    val symbolicFormula: String,
    val numericalFormula: String,
    val result: Double,
    val unit: String,
    val explanation: String,
    val difficulty: Difficulty,
)
