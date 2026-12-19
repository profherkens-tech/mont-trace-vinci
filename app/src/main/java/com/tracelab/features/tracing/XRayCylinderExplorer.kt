package com.tracelab.features.tracing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class XRayStep(
    val title: String,
    val explanation: String,
)

private val xRaySteps = listOf(
    XRayStep(
        "Étape 1/4 — Observer la virole",
        "On part d'une tôle roulée pour former un cylindre. La hauteur de la pièce est conservée.",
    ),
    XRayStep(
        "Étape 2/4 — Diviser le cercle",
        "Le cercle est partagé en N divisions régulières. Chaque division repère une position autour de la virole.",
    ),
    XRayStep(
        "Étape 3/4 — Tracer les génératrices",
        "Les divisions sont reliées dans le sens de la hauteur : elles matérialisent les génératrices.",
    ),
    XRayStep(
        "Étape 4/4 — Développer la tôle",
        "La surface latérale est représentée à plat. Les génératrices deviennent des traits parallèles répartis sur la longueur développée.",
    ),
)

/**
 * Vue pédagogique schématique : elle explique les étapes du tracé sans prétendre
 * remplacer un modèle 3D ni les coordonnées calculées par le moteur géométrique.
 */
@Composable
fun XRayCylinderExplorer(
    diameter: Double,
    height: Double,
    generators: Int,
    modifier: Modifier = Modifier,
) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    val current = xRaySteps[step]

    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Rayons X — construction progressive", style = MaterialTheme.typography.titleMedium)
            Text(current.title, style = MaterialTheme.typography.titleSmall)
            Text(current.explanation, style = MaterialTheme.typography.bodySmall)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
            ) {
                val centerX = size.width / 2f
                val topY = 35f
                val bottomY = size.height - 35f
                val radiusX = size.width * 0.30f
                val radiusY = 22f
                val outline = Color(0xFF1687A7)
                val guide = Color(0xFFE0A12E)
                val faint = Color(0xFF1687A7).copy(alpha = 0.28f)
                val count = generators.coerceIn(4, 720)

                if (step < 3) {
                    // Corps de la virole et ses deux rives elliptiques.
                    drawLine(outline, Offset(centerX - radiusX, topY), Offset(centerX - radiusX, bottomY))
                    drawLine(outline, Offset(centerX + radiusX, topY), Offset(centerX + radiusX, bottomY))
                    drawOval(
                        color = outline,
                        topLeft = Offset(centerX - radiusX, topY - radiusY),
                        size = Size(radiusX * 2f, radiusY * 2f),
                        style = Stroke(width = 2.5f),
                    )
                    drawOval(
                        color = outline,
                        topLeft = Offset(centerX - radiusX, bottomY - radiusY),
                        size = Size(radiusX * 2f, radiusY * 2f),
                        style = Stroke(width = 2.5f),
                    )

                    if (step >= 1) {
                        // Traits radiaux sur l'ellipse supérieure : repérage des divisions.
                        val visibleDivisions = count.coerceAtMost(72)
                        for (index in 0 until visibleDivisions) {
                            val angle = 2.0 * PI * index / visibleDivisions
                            val x = centerX + radiusX * cos(angle).toFloat()
                            val y = topY + radiusY * sin(angle).toFloat()
                            drawLine(
                                color = guide,
                                start = Offset(centerX, topY),
                                end = Offset(x, y),
                                strokeWidth = 1.1f,
                            )
                        }
                    }

                    if (step >= 2) {
                        // Génératrices verticales réparties sur la circonférence.
                        val visibleGeneratrices = count.coerceAtMost(72)
                        for (index in 0 until visibleGeneratrices) {
                            val angle = 2.0 * PI * index / visibleGeneratrices
                            val xOffset = radiusX * cos(angle).toFloat()
                            val yOffset = radiusY * sin(angle).toFloat()
                            drawLine(
                                color = guide.copy(alpha = 0.82f),
                                start = Offset(centerX + xOffset, topY + yOffset),
                                end = Offset(centerX + xOffset, bottomY + yOffset),
                                strokeWidth = 1.15f,
                            )
                        }
                    }
                } else {
                    // Développé rectangulaire avec ses génératrices parallèles.
                    val left = size.width * 0.10f
                    val right = size.width * 0.90f
                    val top = 38f
                    val bottom = size.height - 38f
                    drawRect(
                        color = outline,
                        topLeft = Offset(left, top),
                        size = Size(right - left, bottom - top),
                        style = Stroke(width = 2.5f),
                    )
                    val visibleGeneratrices = count.coerceAtMost(72)
                    for (index in 0..visibleGeneratrices) {
                        val x = left + (right - left) * index / visibleGeneratrices
                        drawLine(
                            color = guide,
                            start = Offset(x, top),
                            end = Offset(x, bottom),
                            strokeWidth = 1.15f,
                        )
                    }
                }
            }
            Text(
                "Paramètres du calcul : D = ${"%.0f".format(diameter)} mm · H = ${"%.0f".format(height)} mm · N = $generators",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (generators > 72) {
                Text(
                    "Pour garder le dessin lisible, l'aperçu affiche au maximum 72 traits. Le calcul conserve N = $generators.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { step = (step - 1).coerceAtLeast(0) },
                    enabled = step > 0,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Précédent")
                }
                Button(
                    onClick = { step = (step + 1).coerceAtMost(xRaySteps.lastIndex) },
                    enabled = step < xRaySteps.lastIndex,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(if (step == xRaySteps.lastIndex) "Étape terminée" else "Suivant")
                }
            }
            Text(
                "Progression : ${step + 1} / ${xRaySteps.size}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
