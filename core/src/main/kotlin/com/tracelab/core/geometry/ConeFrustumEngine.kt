package com.tracelab.core.geometry

import com.tracelab.core.model.CalculationStep
import com.tracelab.core.model.Difficulty
import com.tracelab.core.model.Generatrix
import com.tracelab.core.model.GeneratrixSet
import com.tracelab.core.model.GeometryResult
import com.tracelab.core.model.PieceParams
import com.tracelab.core.model.Point2D
import kotlin.math.cos
import kotlin.math.sin

object ConeFrustumEngine : PieceCalculator {

    override fun calculate(params: PieceParams): GeometryResult {
        require(params.height > 0) { "La hauteur doit etre > 0" }

        val R = NeutralFiber.neutralRadius(
            params.diameterLarge / 2.0,
            params.thickness,
            params.kFactor,
            params.surfaceReference,
        )
        val r = NeutralFiber.neutralRadius(
            params.diameterSmall / 2.0,
            params.thickness,
            params.kFactor,
            params.surfaceReference,
        )

        if (R == r) {
            val cyl = CylinderEngine.calculate(params.copy(diameterLarge = params.diameterLarge))
            return cyl.copy(warnings = listOf("R = r : la piece devient une virole, calcul cylindrique applique."))
        }

        val calc = ConeFrustumCalculator.calculate(R, r, params.height)
        val N = params.generators
        val betaDeg = calc.sectorAngleDeg
        val betaRad = Math.toRadians(betaDeg)
        val LR = calc.outerDevelopmentRadius
        val Lr = calc.innerDevelopmentRadius

        val chordError = GeometryMath.chordError(LR, N)

        val outer = (0..N).map { i ->
            val a = betaRad * i / N
            Point2D(LR * cos(a), LR * sin(a))
        }
        val inner = (0..N).map { i ->
            val a = betaRad * i / N
            Point2D(Lr * cos(a), Lr * sin(a))
        }.reversed()

        val formulas = calc.formulas + CalculationStep(
            id = "cone.chordError",
            title = "Erreur corde/arc du developpe",
            symbolicFormula = "delta = LR*(1 - cos(pi/N))",
            numericalFormula = "delta = $LR*(1 - cos(180/$N))",
            result = chordError,
            unit = "mm",
            explanation = "Ecart maximal entre l'arc du secteur et la corde pour N divisions.",
            difficulty = Difficulty.INTERMEDIATE,
        )

        val generators = GeneratrixSet(
            count = N,
            angularStep = GeometryMath.angularStep(N),
            chordError = chordError,
            items = (0..N).map { i ->
                val a = betaRad * i / N
                Generatrix(
                    index = i,
                    angleDeg = i * 360.0 / N,
                    x = LR * cos(a),
                    y = LR * sin(a),
                    trueLength = calc.slantHeight,
                    projectedLength = 2.0 * LR * sin(betaRad / (2.0 * N)),
                )
            },
        )

        val area = betaRad / 2.0 * (LR * LR - Lr * Lr)
        val weight = area * params.thickness * params.densityGcm3 / 1.0e6

        return GeometryResult(
            developedPoints = outer + inner,
            generators = generators,
            formulas = formulas,
            warnings = emptyList(),
            totalArea = area,
            theoreticalWeight = weight,
        )
    }
}
