package com.tracelab.export

import com.tracelab.core.model.GeometryResult
import com.tracelab.core.model.PieceParams
import java.time.LocalDate

object DxfFactory {

    fun buildDxfDocument(result: GeometryResult, params: PieceParams): DxfDocument {
        val layers = listOf(
            DxfLayer("CONTOUR_EXT", 1),
            DxfLayer("GENERATRICES", 4),
            DxfLayer("AXES_REPERES", 3),
            DxfLayer("COTATION_INFOS", 7),
        )

        val entities = mutableListOf<DxfEntity>()

        entities += DxfPolyline(
            layer = "CONTOUR_EXT",
            points = result.developedPoints.map { DxfPoint(it.x, it.y) },
            closed = true,
        )

        result.generators.items.forEach { g ->
            entities += DxfLine(
                layer = "GENERATRICES",
                start = DxfPoint(0.0, 0.0),
                end = DxfPoint(g.x, g.y),
            )
            entities += DxfText(
                layer = "AXES_REPERES",
                position = DxfPoint(g.x, g.y),
                text = g.index.toString(),
                height = 3.0,
            )
        }

        entities += DxfLine(
            layer = "AXES_REPERES",
            start = DxfPoint(-10.0, 0.0),
            end = DxfPoint(10.0, 0.0),
        )
        entities += DxfLine(
            layer = "AXES_REPERES",
            start = DxfPoint(0.0, -10.0),
            end = DxfPoint(0.0, 10.0),
        )

        entities += DxfText(
            layer = "COTATION_INFOS",
            position = DxfPoint(0.0, -20.0),
            text = "TRACELAB - ${params.type}",
        )
        entities += DxfText(
            layer = "COTATION_INFOS",
            position = DxfPoint(0.0, -30.0),
            text = "e=${params.thickness} k=${params.kFactor} ref=${params.surfaceReference}",
        )
        entities += DxfText(
            layer = "COTATION_INFOS",
            position = DxfPoint(0.0, -40.0),
            text = "N=${params.generators} delta=${"%.3f".format(result.generators.chordError)}mm",
        )
        entities += DxfText(
            layer = "COTATION_INFOS",
            position = DxfPoint(0.0, -50.0),
            text = "Date=${LocalDate.now()}",
        )

        return DxfDocument(
            name = "Tracelab",
            units = 4,
            layers = layers,
            entities = entities,
        )
    }
}
