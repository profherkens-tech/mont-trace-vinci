package com.tracelab.features.academy

import com.tracelab.core.model.Difficulty

enum class ChallengeType {
    QUIZ,
    PRECISION,
    ERROR_HUNT,
    GENERATRIX,
}

data class Challenge(
    val id: String,
    val title: String,
    val description: String,
    val type: ChallengeType,
    val difficulty: Difficulty,
    val xpReward: Int,
    val question: String,
    val answers: List<String>,
    val correctAnswer: Int,
    val explanation: String,
)
