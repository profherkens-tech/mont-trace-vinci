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
    onPieceSelected: (PieceType) -> Unit,
    onOpenAcademy: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var familyFilter by remember { mutableStateOf<PieceFamily?>(null) }

    val results = remember(query, familyFilter) {
        PieceCatalog.search(query).filter {
            familyFilter == null || it.family == familyFilter
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("TracéLab — Pièces", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Rechercher une pièce") },
            modifier = Modifier.fillMaxWidth(),
        )

        androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = familyFilter == null,
                onClick = { familyFilter = null },
                label = { Text("Toutes") },
            )
            PieceFamily.entries.forEach { family ->
                FilterChip(
                    selected = familyFilter == family,
                    onClick = { familyFilter = if (familyFilter == family) null else family },
                    label = { Text(family.name) },
                )
            }
        }

        OutlinedButton(onClick = onOpenAcademy) {
            Text("Académie (mini-jeux)")
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(results) { piece ->
                Card(
                    onClick = { onPieceSelected(piece.type) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(piece.name, style = MaterialTheme.typography.titleMedium)
                        Text(piece.description, style = MaterialTheme.typography.bodySmall)
                        Text(
                            "Famille ${piece.family} • Niveau ${piece.difficulty}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            }
        }
    }
}
