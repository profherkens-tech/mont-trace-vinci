package com.tracelab.features.academy

data class LessonProgress(
    val xp: Int = 0,
    val completedChallenges: Set<String> = emptySet(),
    val badges: Set<String> = emptySet(),
    val level: Int = 1,
)
