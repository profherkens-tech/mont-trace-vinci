package com.tracelab.core.geometry

import com.tracelab.core.model.CalculationStep
import com.tracelab.core.model.Difficulty
import com.tracelab.core.model.Generatrix
import com.tracelab.core.model.GeneratrixSet
import com.tracelab.core.model.GeometryResult
import com.tracelab.core.model.PieceParams
import com.tracelab.core.model.Point2D
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.tan

object CylinderCutEngine : PieceCalculator {

    override fun calculate(params: PieceParams): GeometryResult {
        require(params.diameterLarge > 0) { "Le diametre doit etre > 0" }
        require(params.height > 0) { "La hauteur moyenne doit etre > 0" }
        require(abs(params.cutAngle) < 89.0) { "L'angle de coupe doit etre < 89 deg" }

        val R = NeutralFiber.neutralRadius(
            params.diameterLarge / 2.0,
            params.thickness,
            params.kFactor,
            params.surfaceReference,
        )
        val H = params.height
        val alpha = Math.toRadians(params.cutAngle)
        val N = params.generators

        val minHeight = H - R * abs(tan(alpha))
        require(minHeight > 0) {
            "Hauteur negative atteinte (min=$minHeight mm) : reduire H ou l'angle de coupe"
        }

        val circumference = 2.0 * PI * R
        val extra = params.weldAllowance + params.overlap + params.cuttingGap
        val width = circumference + extra
        val chordError = GeometryMath.chordError(R, N)

        fun heightAt(i: Int): Double {
            val theta = 2.0 * PI * i / N
            return H + R * tan(alpha) * cos(theta)
        }

        val formulas = listOf(
            CalculationStep(
                id = "cut.circumference",
                title = "Circonference developpee",
                symbolicFormula = "C = 2*pi*Rn",
                numericalFormula = "C = 2*pi*$R",
                result = circumference,
                unit = "mm",
                explanation = "Largeur du rectangle de base avant jeux.",
                difficulty = Difficulty.BEGINNER,
            ),
            CalculationStep(
                id = "cut.height",
                title = "Hauteur de la generatrice a l'angle theta",
                symbolicFormula = "H(theta) = H + R*tan(alpha)*cos(theta)",
                numericalFormula = "H(0) = $H + $R*tan(${params.cutAngle}) = ${heightAt(0)}",
                result = heightAt(0),
                unit = "mm",
                explanation = "Le plan de coupe fait varier la hauteur sinusoidalement autour de la hauteur moyenne.",
                difficulty = Difficulty.INTERMEDIATE,
            ),
            CalculationStep(
                id = "cut.chordError",
                title = "Erreur corde/arc",
                symbolicFormula = "delta = R*(1 - cos(pi/N))",
                numericalFormula = "delta = $R*(1 - cos(180/$N))",
                result = chordError,
                unit = "mm",
                explanation = "Approximation de la base circulaire par N cordes.",
                difficulty = Difficulty.BEGINNER,
            ),
        )

        val generators = GeneratrixSet(
            count = N,
            angularStep = GeometryMath.angularStep(N),
            chordError = chordError,
            items = (0..N).map { i ->
                Generatrix(
                    index = i,
                    angleDeg = i * 360.0 / N,
                    x = width * i / N,
                    y = 0.0,
                    trueLength = heightAt(i),
                    projectedLength = GeometryMath.chordLength(R, N),
                )
            },
        )

        val contour = mutableListOf<Point2D>()
        contour += Point2D(0.0, 0.0)
        contour += Point2D(width, 0.0)
        for (i in N downTo 0) {
            contour += Point2D(width * i / N, heightAt(i))
        }

        val area = width * H
        val weight = area * params.thickness * params.densityGcm3 / 1.0e6

        return GeometryResult(
            developedPoints = contour,
            generators = generators,
            formulas = formulas,
            warnings = if (minHeight < H * 0.1) {
                listOf("Hauteur minimale faible (${"%.1f".format(minHeight)} mm) : verifier la coupe reelle")
            } else {
                emptyList()
            },
            totalArea = area,
            theoreticalWeight = weight,
        )
    }
}
