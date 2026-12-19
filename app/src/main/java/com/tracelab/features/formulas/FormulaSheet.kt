package com.tracelab.features.formulas

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tracelab.features.tracing.TracingUiState

@Composable
fun FormulaSheet(
    state: TracingUiState,
    onClose: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onClose) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Text(
                "Formules en direct",
                style = MaterialTheme.typography.headlineSmall,
            )

            state.result?.formulas?.forEach { step ->
                Text(step.title, style = MaterialTheme.typography.titleMedium)
                Text(step.symbolicFormula, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                Text(
                    step.numericalFormula,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFF7EE787),
                )
                Text(
                    "= ${"%.3f".format(step.result)} ${step.unit}",
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(step.explanation, style = MaterialTheme.typography.bodySmall)
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            }

            state.selectedGeneratrix?.let { i ->
                state.result?.generators?.items?.firstOrNull { it.index == i }?.let { g ->
                    Text("Génératrice #$i", style = MaterialTheme.typography.titleMedium)
                    Text("θ = ${"%.2f".format(g.angleDeg)}°", fontFamily = FontFamily.Monospace)
                    Text("VG = ${"%.3f".format(g.trueLength)} mm", fontFamily = FontFamily.Monospace)
                    Text(
                        "(x, y) DXF = (${"%.2f".format(g.x)}, ${"%.2f".format(g.y)})",
                        fontFamily = FontFamily.Monospace,
                    )
                }
            }
        }
    }
}
