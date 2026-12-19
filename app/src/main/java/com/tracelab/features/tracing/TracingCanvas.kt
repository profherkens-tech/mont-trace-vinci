package com.tracelab.features.tracing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import com.tracelab.core.model.GeometryResult
import kotlin.math.hypot
import kotlin.math.min

@Composable
fun TracingCanvas(
    result: GeometryResult?,
    selectedGeneratrix: Int?,
    onGeneratrixClick: (Int) -> Unit,
) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(result) {
                detectTapGestures { offset ->
                    val gens = result?.generators?.items ?: return@detectTapGestures
                    val scale = fitScale(result, size.width, size.height)
                    val ox = size.width / 2f
                    val oy = size.height / 2f
                    val nearest = gens.minByOrNull { g ->
                        hypot(g.x * scale + ox - offset.x, -(g.y * scale) + oy - offset.y)
                    }
                    nearest?.let { onGeneratrixClick(it.index) }
                }
            },
    ) {
        val r = result ?: return@Canvas
        val scale = fitScale(r, size.width, size.height)
        val ox = size.width / 2f
        val oy = size.height / 2f

        val path = Path().apply {
            r.developedPoints.forEachIndexed { i, p ->
                if (i == 0) moveTo(ox + p.x.toFloat() * scale, oy - p.y.toFloat() * scale)
                else lineTo(ox + p.x.toFloat() * scale, oy - p.y.toFloat() * scale)
            }
            close()
        }
        drawPath(path, Color.Cyan, style = Stroke(width = 3f))

        r.generators.items.forEach { g ->
            val selected = g.index == selectedGeneratrix
            drawLine(
                color = if (selected) Color.Red else Color.Yellow.copy(alpha = 0.6f),
                start = Offset(ox, oy),
                end = Offset(ox + g.x.toFloat() * scale, oy - g.y.toFloat() * scale),
                strokeWidth = if (selected) 4f else 1f,
            )
        }

        drawLine(Color.Gray, Offset(0f, oy), Offset(size.width, oy))
        drawLine(Color.Gray, Offset(ox, 0f), Offset(ox, size.height))
    }
}

private fun fitScale(result: GeometryResult, width: Float, height: Float): Float {
    val maxR = result.developedPoints.maxOfOrNull { hypot(it.x, it.y) }?.toFloat() ?: return 1f
    if (maxR <= 0f) return 1f
    return min(width, height) / (2f * maxR) * 0.8f
}
