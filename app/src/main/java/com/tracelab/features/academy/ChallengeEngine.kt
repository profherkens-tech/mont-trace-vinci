package com.tracelab.features.academy

import com.tracelab.core.geometry.GeometryMath

data class PrecisionResult(
    val generators: Int,
    val error: Double,
    val accepted: Boolean,
    val xp: Int,
)

object ChallengeEngine {

    fun evaluatePrecision(radius: Double, generators: Int, tolerance: Double): PrecisionResult {
        val error = GeometryMath.chordError(radius, generators)
        val accepted = error <= tolerance
        val xp = if (accepted) maxOf(10, 100 - generators) else 0
        return PrecisionResult(generators, error, accepted, xp)
    }

    val sampleQuiz = Challenge(
        id = "quiz.generatrices",
        title = "Quiz express",
        description = "Effet du nombre de génératrices",
        type = ChallengeType.QUIZ,
        difficulty = com.tracelab.core.model.Difficulty.BEGINNER,
        xpReward = 100,
        question = "Que se passe-t-il lorsque le nombre de génératrices N augmente ?",
        answers = listOf(
            "Le développé devient moins précis",
            "L'erreur de corde diminue",
            "Le diamètre de la pièce augmente",
        ),
        correctAnswer = 1,
        explanation = "δ = R(1 − cos(π/N)) diminue quand N augmente : l'approximation corde/arc se rapproche de l'arc.",
    )
}
