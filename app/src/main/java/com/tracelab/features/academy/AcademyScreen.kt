package com.tracelab.features.academy

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AcademyScreen() {
    var progress by remember { mutableStateOf(LessonProgress()) }
    var answered by remember { mutableStateOf(false) }
    val quiz = ChallengeEngine.sampleQuiz

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Académie TracéLab", style = MaterialTheme.typography.headlineMedium)
        Text("XP : ${progress.xp} • Niveau ${progress.level}")
        Text("Badges : ${progress.badges.ifEmpty { listOf("—") }.joinToString()}")

        Text(quiz.question, style = MaterialTheme.typography.titleMedium)
        quiz.answers.forEachIndexed { index, answer ->
            Button(
                onClick = {
                    answered = true
                    if (index == quiz.correctAnswer) {
                        progress = progress.copy(
                            xp = progress.xp + quiz.xpReward,
                            completedChallenges = progress.completedChallenges + quiz.id,
                            badges = progress.badges + "Apprenti traceur",
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !answered,
            ) {
                Text(answer)
            }
        }
        if (answered) {
            Text(quiz.explanation, style = MaterialTheme.typography.bodySmall)
        }
    }
}
