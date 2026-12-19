package com.tracelab.core.geometry

import com.tracelab.core.model.CalculationStep
import com.tracelab.core.model.Difficulty
import com.tracelab.core.model.Generatrix
import com.tracelab.core.model.GeneratrixSet
import com.tracelab.core.model.GeometryResult
import com.tracelab.core.model.PieceParams
import com.tracelab.core.model.Point2D
import kotlin.math.PI

object CylinderEngine : PieceCalculator {

    override fun calculate(params: PieceParams): GeometryResult {
        require(params.diameterLarge > 0) { "Le diametre doit etre > 0" }
        require(params.height > 0) { "La hauteur doit etre > 0" }

        val R = NeutralFiber.neutralRadius(
            params.diameterLarge / 2.0,
            params.thickness,
            params.kFactor,
            params.surfaceReference,
        )
        val H = params.height
        val N = params.generators

        val circumference = 2.0 * PI * R
        val extra = params.weldAllowance + params.overlap + params.cuttingGap
        val developedWidth = circumference + extra
        val chordError = GeometryMath.chordError(R, N)

        val formulas = listOf(
            CalculationStep(
                id = "cylinder.radius",
                title = "Rayon de la fibre de reference",
                symbolicFormula = "Rn = f(R, e, k, reference)",
                numericalFormula = "Rn = $R",
                result = R,
                unit = "mm",
                explanation = "Rayon applique au developpe selon la reference de surface choisie.",
                difficulty = Difficulty.BEGINNER,
            ),
            CalculationStep(
                id = "cylinder.circumference",
                title = "Circonference developpee",
                symbolicFormula = "C = 2*pi*Rn",
                numericalFormula = "C = 2*pi*$R",
                result = circumference,
                unit = "mm",
                explanation = "Largeur du rectangle developpe, avant jeux et recouvrements.",
                difficulty = Difficulty.BEGINNER,
            ),
            CalculationStep(
                id = "cylinder.width",
                title = "Largeur de découpe",
                symbolicFormula = "W = C + jeu + recouvrement",
                numericalFormula = "W = $circumference + $extra",
                result = developedWidth,
                unit = "mm",
                explanation = "Ajout des jeux de fabrication (soudure, recouvrement, coupe).",
                difficulty = Difficulty.INTERMEDIATE,
            ),
        )

        val points = listOf(
            Point2D(0.0, 0.0),
            Point2D(developedWidth, 0.0),
            Point2D(developedWidth, H),
            Point2D(0.0, H),
        )

        val generators = GeneratrixSet(
            count = N,
            angularStep = GeometryMath.angularStep(N),
            chordError = chordError,
            items = (0..N).map { i ->
                Generatrix(
                    index = i,
                    angleDeg = i * 360.0 / N,
                    x = developedWidth * i / N,
                    y = 0.0,
                    trueLength = H,
                    projectedLength = GeometryMath.chordLength(R, N),
                )
            },
        )

        val area = developedWidth * H
        val weight = area * params.thickness * params.densityGcm3 / 1.0e6

        return GeometryResult(
            developedPoints = points,
            generators = generators,
            formulas = formulas,
            warnings = emptyList(),
            totalArea = area,
            theoreticalWeight = weight,
        )
    }
}
