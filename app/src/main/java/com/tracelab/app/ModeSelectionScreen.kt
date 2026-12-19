package com.tracelab.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private data class ModeOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val action: String,
)

@Composable
fun ModeSelectionScreen(onModeSelected: (String) -> Unit) {
    val modes = listOf(
        ModeOption(
            id = "STUDENT",
            title = "Mode Élève",
            subtitle = "APPRENDRE",
            description = "Découvrir les pièces, comprendre les étapes du tracé, s'entraîner et relever des défis.",
            action = "Commencer à apprendre",
        ),
        ModeOption(
            id = "TEACHER",
            title = "Mode Enseignant",
            subtitle = "ACCOMPAGNER",
            description = "Préparer des activités, guider les apprentissages et suivre les progrès de la classe.",
            action = "Préparer une séance",
        ),
        ModeOption(
            id = "PRO",
            title = "Mode Professionnel",
            subtitle = "PRODUIRE",
            description = "Accéder aux outils de calcul, contrôler les développés et préparer les fichiers de fabrication.",
            action = "Accéder aux outils",
        ),
    )

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("TRACÉLAB", style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary)
        Text("Le tracé, simplement.", style = MaterialTheme.typography.headlineLarge)
        Text(
            "Choisissez votre espace de travail. Les calculs reposent sur le même moteur géométrique dans les trois modes.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        modes.forEach { mode ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(mode.subtitle, style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary)
                    Text(mode.title, style = MaterialTheme.typography.headlineSmall)
                    Text(mode.description, style = MaterialTheme.typography.bodyMedium)
                    Button(
                        onClick = { onModeSelected(mode.id) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(mode.action)
                    }
                }
            }
        }
        Text(
            "Les espaces Enseignant et Professionnel seront enrichis progressivement. Les fonctions déjà disponibles restent accessibles.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
