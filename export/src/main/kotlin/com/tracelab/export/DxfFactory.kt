package com.tracelab.export

import com.tracelab.core.geometry.ConeFrustumCalculator
import com.tracelab.core.geometry.NeutralFiber
import com.tracelab.core.model.GeometryResult
import com.tracelab.core.model.PieceFamily
import com.tracelab.core.model.PieceParams
import java.time.LocalDate
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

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

        val coneInnerToOuterRatio = if (params.type.family == PieceFamily.CONE) {
            val neutralLarge = NeutralFiber.neutralRadius(
                nominalRadius = params.diameterLarge / 2.0,
                thickness = params.thickness,
                k = params.kFactor,
                reference = params.surfaceReference,
            )
            val neutralSmall = NeutralFiber.neutralRadius(
                nominalRadius = params.diameterSmall / 2.0,
                thickness = params.thickness,
                k = params.kFactor,
                reference = params.surfaceReference,
            )
            ConeFrustumCalculator.calculate(
                R = neutralLarge,
                r = neutralSmall,
                H = params.height,
            ).let { it.innerDevelopmentRadius / it.outerDevelopmentRadius }
        } else {
            null
        }

        result.generators.items.forEach { generator ->
            val start: DxfPoint
            val end: DxfPoint
            when (params.type.family) {
                PieceFamily.CYLINDER -> {
                    start = DxfPoint(generator.x, 0.0)
                    end = DxfPoint(generator.x, params.height)
                }
                PieceFamily.CONE -> {
                    val ratio = requireNotNull(coneInnerToOuterRatio)
                    start = DxfPoint(generator.x * ratio, generator.y * ratio)
                    end = DxfPoint(generator.x, generator.y)
                }
                else -> throw IllegalArgumentException(
                    "L'export des génératrices n'est pas encore défini pour ${params.type.family}."
                )
            }
            entities += DxfLine(
                layer = "GENERATRICES",
                start = start,
                end = end,
            )
            entities += DxfText(
                layer = "AXES_REPERES",
                position = end,
                text = generator.index.toString(),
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
            text = String.format(
                Locale.US,
                "N=%d delta=%.3fmm",
                params.generators,
                result.generators.chordError,
            ),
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
