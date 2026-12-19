package com.tracelab.features.pieces

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tracelab.core.model.PieceFamily
import com.tracelab.core.model.PieceType

@Composable
fun PieceMenuScreen(
    mode: String = "STUDENT",
    onBack: () -> Unit = {},
    onPieceSelected: (PieceType) -> Unit,
    onOpenAcademy: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var familyFilter by remember { mutableStateOf<PieceFamily?>(null) }
    val results = remember(query, familyFilter) {
        PieceCatalog.search(query).filter { familyFilter == null || it.family == familyFilter }
    }
    val modeTitle = when (mode) {
        "TEACHER" -> "Espace enseignant"
        "PRO" -> "Espace professionnel"
        else -> "Espace élève"
    }
    val modeDescription = when (mode) {
        "TEACHER" -> "Choisissez une pièce pour préparer une activité ou expliquer une méthode de tracé."
        "PRO" -> "Choisissez une pièce pour calculer son développé et préparer sa fabrication."
        else -> "Choisissez une pièce, observez son développé et comprenez les étapes de construction."
    }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedButton(onClick = onBack) { Text("Changer de mode") }
        Text("TRACÉLAB", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(modeTitle, style = MaterialTheme.typography.headlineMedium)
        Text(modeDescription, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            label = { Text("Rechercher une pièce") }, modifier = Modifier.fillMaxWidth(),
        )
        androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = familyFilter == null, onClick = { familyFilter = null }, label = { Text("Toutes") })
            PieceCatalog.all.map { it.family }.distinct().forEach { family ->
                FilterChip(
                    selected = familyFilter == family,
                    onClick = { familyFilter = if (familyFilter == family) null else family },
                    label = { Text(family.labelFr()) },
                )
            }
        }
        if (mode != "PRO") {
            OutlinedButton(onClick = onOpenAcademy) {
                Text(if (mode == "TEACHER") "Académie et activités" else "Académie — défis et mini-jeux")
            }
        }
        Text(
            "Pièces disponibles : les calculs présentés sont pris en charge par le moteur géométrique.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(results) { piece ->
                Card(onClick = { onPieceSelected(piece.type) }, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(piece.name, style = MaterialTheme.typography.titleMedium)
                        Text(piece.description, style = MaterialTheme.typography.bodySmall)
                        Text(
                            "${piece.family.labelFr()} • Niveau ${piece.difficulty.labelFr()}",
                            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            }
        }
    }
}
