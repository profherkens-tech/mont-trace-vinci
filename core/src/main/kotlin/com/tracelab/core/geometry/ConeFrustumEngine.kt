package com.tracelab.core.geometry

import com.tracelab.core.model.CalculationStep
import com.tracelab.core.model.Difficulty
import com.tracelab.core.model.Generatrix
import com.tracelab.core.model.GeneratrixSet
import com.tracelab.core.model.GeometryResult
import com.tracelab.core.model.PieceParams
import com.tracelab.core.model.PieceType
import com.tracelab.core.model.Point2D
import kotlin.math.cos
import kotlin.math.sin

/** Développement radial d'un cône droit ou d'un tronc de cône concentrique. */
object ConeFrustumEngine : PieceCalculator {

    override fun calculate(params: PieceParams): GeometryResult {
        PieceParamsValidator.requireValid(params)

        val largeNeutralRadius = NeutralFiber.neutralRadius(
            params.diameterLarge / 2.0,
            params.thickness,
            params.kFactor,
            params.surfaceReference,
        )
        // Un cône droit possède une petite base de rayon nul : son développé est
        // un secteur circulaire plein, et non un secteur annulaire.
        val smallNeutralRadius = if (params.type == PieceType.CONE) {
            0.0
        } else {
            NeutralFiber.neutralRadius(
                params.diameterSmall / 2.0,
                params.thickness,
                params.kFactor,
                params.surfaceReference,
            )
        }

        val calculation = ConeFrustumCalculator.calculate(
            largeNeutralRadius,
            smallNeutralRadius,
            params.height,
        )
        val count = params.generators
        val sectorAngleRad = Math.toRadians(calculation.sectorAngleDeg)
        val outerRadius = calculation.outerDevelopmentRadius
        val innerRadius = calculation.innerDevelopmentRadius
        val angularStepRad = sectorAngleRad / count
        val chordError = outerRadius * (1.0 - cos(angularStepRad / 2.0))

        val outerArc = (0..count).map { index ->
            val angle = angularStepRad * index
            Point2D(outerRadius * cos(angle), outerRadius * sin(angle))
        }
        val innerArc = (0..count).map { index ->
            val angle = angularStepRad * index
            Point2D(innerRadius * cos(angle), innerRadius * sin(angle))
        }.reversed()

        val formulas = calculation.formulas + CalculationStep(
            id = "cone.chordError",
            title = "Erreur corde / arc du développé",
            symbolicFormula = "δ = LR × (1 − cos(β/(2N)))",
            numericalFormula = "δ = $outerRadius × (1 − cos($sectorAngleRad/(2×$count)))",
            result = chordError,
            unit = "mm",
            explanation = "Écart maximal entre l'arc extérieur et sa corde pour N divisions égales.",
            difficulty = Difficulty.INTERMEDIATE,
        )

        val generators = GeneratrixSet(
            count = count,
            angularStep = calculation.sectorAngleDeg / count,
            chordError = chordError,
            items = (0..count).map { index ->
                val angle = angularStepRad * index
                Generatrix(
                    index = index,
                    angleDeg = calculation.sectorAngleDeg * index / count,
                    x = outerRadius * cos(angle),
                    y = outerRadius * sin(angle),
                    trueLength = calculation.slantHeight,
                    projectedLength = calculation.slantHeight,
                )
            },
        )

        val sectorArea = sectorAngleRad / 2.0 *
            (outerRadius * outerRadius - innerRadius * innerRadius)
        val theoreticalWeightKg =
            sectorArea * params.thickness * params.densityGcm3 / 1_000_000.0

        val warnings = buildList {
            if (params.weldAllowance > 0.0 || params.overlap > 0.0 || params.cuttingGap > 0.0) {
                add("Les réserves de soudure, de recouvrement et de coupe ne sont pas encore intégrées au développé conique.")
            }
        }

        return GeometryResult(
            developedPoints = outerArc + innerArc,
            generators = generators,
            formulas = formulas,
            warnings = warnings,
            totalArea = sectorArea,
            theoreticalWeight = theoreticalWeightKg,
        )
    }
}
