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
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tracelab.core.model.PieceType
import com.tracelab.domain.usecase.ExportDxf
import com.tracelab.features.formulas.FormulaSheet
import com.tracelab.features.pieces.labelFr
import java.io.File
import kotlin.math.roundToInt

@Composable
fun TracingScreen(
    type: PieceType,
    mode: String = "STUDENT",
    viewModel: TracingViewModel = viewModel { TracingViewModel(initialType = type) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(type.labelFr(), style = MaterialTheme.typography.headlineMedium)
        if (mode == "STUDENT" && type == PieceType.CYLINDER) {
            StudentCylinderLesson(
                chordError = state.result?.generators?.chordError,
                diameter = state.params.diameterLarge,
                height = state.params.height,
                generators = state.params.generators,
                onOpenFormulas = { viewModel.toggleFormulas(true) },
            )
        }
        DimensionSlider(
            label = "Diamètre de référence D (mm)", value = state.params.diameterLarge.toFloat(),
            range = 20f..600f,
            onChange = { v -> viewModel.updateParams { it.copy(diameterLarge = v.toDouble()) } },
        )
        if (type == PieceType.CONE_FRUSTUM) {
            DimensionSlider(
                label = "Petit diamètre de référence d (mm)", value = state.params.diameterSmall.toFloat(),
                range = 10f..500f,
                onChange = { v -> viewModel.updateParams { it.copy(diameterSmall = v.toDouble()) } },
            )
        }
        DimensionSlider(
            label = "Hauteur H (mm)", value = state.params.height.toFloat(),
            range = 10f..1000f,
            onChange = { v -> viewModel.updateParams { it.copy(height = v.toDouble()) } },
        )
        Text("Nombre de génératrices : N = ${state.params.generators}")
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
            valueRange = 4f..96f, steps = 91,
        )
        state.result?.let { result ->
            Text("Pas angulaire : ${"%.2f".format(result.generators.angularStep)}°")
            Text("Erreur de corde δ : ${"%.3f".format(result.generators.chordError)} mm")
            Text("Aire du développé : ${"%.1f".format(result.totalArea)} mm²")
            Text("Masse théorique : ${"%.3f".format(result.theoreticalWeight)} kg")
            result.warnings.forEach { warning ->
                Text("À vérifier : $warning", color = MaterialTheme.colorScheme.error)
            }
        }
        state.error?.let { Text("Erreur de calcul : $it", color = MaterialTheme.colorScheme.error) }
        HorizontalDivider()
        Text("Visualisation du développé", style = MaterialTheme.typography.titleMedium)
        Text(
            "Touchez une génératrice pour afficher ses informations dans les formules.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Box(Modifier.fillMaxWidth().weight(1f, fill = false)) {
            TracingCanvas(
                result = state.result, selectedGeneratrix = state.selectedGeneratrix,
                onGeneratrixClick = { viewModel.selectGeneratrix(it) },
            )
        }
        Button(onClick = { viewModel.toggleFormulas(true) }, modifier = Modifier.fillMaxWidth()) {
            Text("Afficher les formules et les étapes de calcul")
        }
        Button(
            onClick = { state.result?.let { shareDxf(context, it, state.params) } },
            modifier = Modifier.fillMaxWidth(), enabled = state.result != null,
        ) { Text("Exporter le développé au format DXF") }
    }
    if (state.showFormulas) {
        FormulaSheet(state = state, onClose = { viewModel.toggleFormulas(false) })
    }
}

@Composable
private fun StudentCylinderLesson(
    chordError: Double?,
    diameter: Double,
    height: Double,
    generators: Int,
    onOpenFormulas: () -> Unit,
) {
    var selectedAnswer by rememberSaveable { mutableIntStateOf(-1) }
    var xpEarned by rememberSaveable { mutableIntStateOf(0) }
    val answers = listOf(
        "Le développé devient moins précis.",
        "L'erreur de corde diminue.",
        "Le diamètre de la virole augmente.",
    )
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Text("Parcours guidé : comprendre une virole", style = MaterialTheme.typography.titleLarge)
            Text(
                "Objectif : comprendre comment une tôle plane devient la surface latérale d'un cylindre.",
                style = MaterialTheme.typography.bodyMedium,
            )
            HorizontalDivider()
            XRayCylinderExplorer(
                diameter = diameter,
                height = height,
                generators = generators,
            )
            HorizontalDivider()
            Text("1. Observer la pièce", style = MaterialTheme.typography.titleMedium)
            Text(
                "Une virole est un morceau de tôle roulé pour former un cylindre. Sa hauteur reste la hauteur de la pièce.",
                style = MaterialTheme.typography.bodySmall,
            )
            Text("2. Calculer la longueur à développer", style = MaterialTheme.typography.titleMedium)
            Text(
                "Pour le diamètre de référence D utilisé dans le calcul, la longueur théorique vaut L = π × D.",
                style = MaterialTheme.typography.bodySmall,
            )
            Text("3. Construire le développé", style = MaterialTheme.typography.titleMedium)
            Text(
                "On partage le cercle en N parties égales. Chaque division définit une génératrice. En reportant ces divisions sur la tôle, on prépare le tracé du développé.",
                style = MaterialTheme.typography.bodySmall,
            )
            OutlinedButton(onClick = onOpenFormulas) { Text("Voir les formules détaillées") }
            HorizontalDivider()
            Text("Défi de compréhension", style = MaterialTheme.typography.titleMedium)
            Text(
                "Si tu augmentes le nombre de génératrices, que devient l'erreur liée au remplacement de l'arc par une corde ?",
                style = MaterialTheme.typography.bodySmall,
            )
            answers.forEachIndexed { index, answer ->
                OutlinedButton(
                    onClick = {
                        if (selectedAnswer == -1) {
                            selectedAnswer = index
                            if (index == 1) xpEarned = 20
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = selectedAnswer == -1,
                ) { Text(answer) }
            }
            if (selectedAnswer != -1) {
                Text(
                    if (selectedAnswer == 1) "Bonne réponse ! +20 points d'expérience."
                    else "Pas tout à fait. Plus les divisions sont nombreuses, plus la corde se rapproche de l'arc.",
                    color = if (selectedAnswer == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text("Ton gain : $xpEarned XP", style = MaterialTheme.typography.labelLarge)
                Text(
                    chordError?.let { "Erreur de corde actuelle : ${"%.3f".format(it)} mm." }
                        ?: "Le résultat du calcul apparaîtra ici.",
                    style = MaterialTheme.typography.bodySmall,
                )
                OutlinedButton(onClick = { selectedAnswer = -1; xpEarned = 0 }) {
                    Text("Recommencer le défi")
                }
            }
        }
    }
}

@Composable
private fun DimensionSlider(
    label: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit,
) {
    Text("$label : ${value.toInt()}")
    Slider(value = value, onValueChange = onChange, valueRange = range)
}

private fun shareDxf(
    context: Context,
    result: com.tracelab.core.model.GeometryResult,
    params: com.tracelab.core.model.PieceParams,
) {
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
    context.startActivity(Intent.createChooser(intent, "Partager le fichier DXF"))
}
