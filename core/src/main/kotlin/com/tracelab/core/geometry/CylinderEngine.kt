package com.tracelab.core.geometry

import com.tracelab.core.model.CalculationStep
import com.tracelab.core.model.Difficulty
import com.tracelab.core.model.Generatrix
import com.tracelab.core.model.GeneratrixSet
import com.tracelab.core.model.GeometryResult
import com.tracelab.core.model.PieceParams
import com.tracelab.core.model.Point2D
import kotlin.math.PI

/**
 * Developed pattern of a straight cylindrical shell (virole).
 *
 * The physical circumference is divided into N equal angular intervals.
 * Seam/weld/cutting allowances extend the blank after the closing generatrix;
 * they do not distort the angular spacing of the actual shell.
 */
object CylinderEngine : PieceCalculator {

    override fun calculate(params: PieceParams): GeometryResult {
        PieceParamsValidator.requireValid(params)

        val neutralRadius = NeutralFiber.neutralRadius(
            nominalRadius = params.diameterLarge / 2.0,
            thickness = params.thickness,
            k = params.kFactor,
            reference = params.surfaceReference,
        )
        val height = params.height
        val count = params.generators

        val circumference = 2.0 * PI * neutralRadius
        val allowance = params.weldAllowance + params.overlap + params.cuttingGap
        val developedWidth = circumference + allowance
        val chordError = GeometryMath.chordError(neutralRadius, count)
        val angularStep = GeometryMath.angularStep(count)

        val formulas = listOf(
            CalculationStep(
                id = "cylinder.radius",
                title = "Rayon de la fibre neutre",
                symbolicFormula = "Rn = Rref + correction liée à la référence de surface",
                numericalFormula = "Rn = $neutralRadius",
                result = neutralRadius,
                unit = "mm",
                explanation = "Rayon utilisé pour conserver la longueur de la fibre neutre au développement.",
                difficulty = Difficulty.BEGINNER,
            ),
            CalculationStep(
                id = "cylinder.circumference",
                title = "Circonférence développée",
                symbolicFormula = "C = 2 × π × Rn",
                numericalFormula = "C = 2 × π × $neutralRadius",
                result = circumference,
                unit = "mm",
                explanation = "Longueur correspondant au tour complet de la virole, hors allowance de fermeture.",
                difficulty = Difficulty.BEGINNER,
            ),
            CalculationStep(
                id = "cylinder.allowance",
                title = "Somme des jeux et recouvrements",
                symbolicFormula = "A = J soudure + recouvrement + jeu de coupe",
                numericalFormula = "A = ${params.weldAllowance} + ${params.overlap} + ${params.cuttingGap}",
                result = allowance,
                unit = "mm",
                explanation = "Réserve ajoutée au bord de fermeture du développé.",
                difficulty = Difficulty.INTERMEDIATE,
            ),
            CalculationStep(
                id = "cylinder.width",
                title = "Largeur totale du développé",
                symbolicFormula = "W = C + A",
                numericalFormula = "W = $circumference + $allowance",
                result = developedWidth,
                unit = "mm",
                explanation = "Largeur de découpe incluant la réserve de fermeture.",
                difficulty = Difficulty.BEGINNER,
            ),
            CalculationStep(
                id = "cylinder.chordError",
                title = "Erreur corde / arc",
                symbolicFormula = "δ = Rn × (1 − cos(π/N))",
                numericalFormula = "δ = $neutralRadius × (1 − cos(π/$count))",
                result = chordError,
                unit = "mm",
                explanation = "Écart maximal entre un arc et sa corde pour une division angulaire.",
                difficulty = Difficulty.INTERMEDIATE,
            ),
        )

        val points = listOf(
            Point2D(0.0, 0.0),
            Point2D(developedWidth, 0.0),
            Point2D(developedWidth, height),
            Point2D(0.0, height),
        )

        val generators = GeneratrixSet(
            count = count,
            angularStep = angularStep,
            chordError = chordError,
            items = (0..count).map { index ->
                Generatrix(
                    index = index,
                    angleDeg = index * angularStep,
                    x = circumference * index / count,
                    y = 0.0,
                    trueLength = height,
                    projectedLength = height,
                )
            },
        )

        val blankArea = developedWidth * height
        val theoreticalWeightKg =
            blankArea * params.thickness * params.densityGcm3 / 1_000_000.0

        return GeometryResult(
            developedPoints = points,
            generators = generators,
            formulas = formulas,
            warnings = emptyList(),
            totalArea = blankArea,
            theoreticalWeight = theoreticalWeightKg,
        )
    }
}
