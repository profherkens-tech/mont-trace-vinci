package com.tracelab.features.tracing

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tracelab.core.model.PieceType
import com.tracelab.domain.usecase.ExportDxf
import com.tracelab.features.formulas.FormulaSheet
import java.io.File
import kotlin.math.roundToInt

@Composable
fun TracingScreen(
    type: PieceType,
    viewModel: TracingViewModel = viewModel { TracingViewModel(initialType = type) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(type.name, style = MaterialTheme.typography.headlineMedium)

        DimensionSlider(
            label = "Grand diamètre D (mm)",
            value = state.params.diameterLarge.toFloat(),
            range = 20f..600f,
            onChange = { v -> viewModel.updateParams { it.copy(diameterLarge = v.toDouble()) } },
        )
        DimensionSlider(
            label = "Petit diamètre d (mm)",
            value = state.params.diameterSmall.toFloat(),
            range = 10f..500f,
            onChange = { v -> viewModel.updateParams { it.copy(diameterSmall = v.toDouble()) } },
        )
        DimensionSlider(
            label = "Hauteur H (mm)",
            value = state.params.height.toFloat(),
            range = 10f..1000f,
            onChange = { v -> viewModel.updateParams { it.copy(height = v.toDouble()) } },
        )

        Text("Génératrices N = ${state.params.generators}")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(12, 24, 36, 48, 72).forEach { n ->
                FilterChip(
                    selected = state.params.generators == n,
                    onClick = { viewModel.setGenerators(n) },
                    label = { Text("$n") },
                )
            }
        }
        Slider(
            value = state.params.generators.toFloat(),
            onValueChange = { viewModel.setGenerators(it.roundToInt()) },
            valueRange = 4f..96f,
            steps = 91,
        )

        state.result?.let { result ->
            Text("Pas angulaire : ${"%.2f".format(result.generators.angularStep)}°")
            Text("Erreur de corde δ : ${"%.3f".format(result.generators.chordError)} mm")
            Text("Aire développée : ${"%.1f".format(result.totalArea)} mm²")
            Text("Poids théorique : ${"%.3f".format(result.theoreticalWeight)} kg")
        }

        state.error?.let {
            Text("Erreur : $it", color = MaterialTheme.colorScheme.error)
        }

        HorizontalDivider()

        Box(modifier = Modifier.fillMaxWidth().weight(1f, fill = false)) {
            TracingCanvas(
                result = state.result,
                selectedGeneratrix = state.selectedGeneratrix,
                onGeneratrixClick = { viewModel.selectGeneratrix(it) },
            )
        }

        Button(
            onClick = { viewModel.toggleFormulas(true) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("ƒ(x) Formules en direct")
        }

        Button(
            onClick = { state.result?.let { shareDxf(context, it, state.params) } },
            modifier = Modifier.fillMaxWidth(),
            enabled = state.result != null,
        ) {
            Text("Exporter DXF")
        }
    }

    if (state.showFormulas) {
        FormulaSheet(
            state = state,
            onClose = { viewModel.toggleFormulas(false) },
        )
    }
}

@Composable
private fun DimensionSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
) {
    Text("$label : ${value.toInt()}")
    Slider(value = value, onValueChange = onChange, valueRange = range)
}

private fun shareDxf(context: Context, result: com.tracelab.core.model.GeometryResult, params: com.tracelab.core.model.PieceParams) {
    val dxf = ExportDxf().buildValidated(params, result)
    val dir = File(context.cacheDir, "dxf").apply { mkdirs() }
    val file = File(dir, "tracelab_${params.type}.dxf")
    file.writeText(dxf)
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "application/dxf"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Partager le DXF"))
}
