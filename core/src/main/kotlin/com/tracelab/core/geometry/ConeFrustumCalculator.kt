package com.tracelab.core.geometry

import com.tracelab.core.model.CalculationStep
import com.tracelab.core.model.Difficulty
import kotlin.math.hypot

data class ConeFrustumResult(
    val slantHeight: Double,
    val outerDevelopmentRadius: Double,
    val innerDevelopmentRadius: Double,
    val sectorAngleDeg: Double,
    val formulas: List<CalculationStep>,
)

object ConeFrustumCalculator {

    fun calculate(R: Double, r: Double, H: Double): ConeFrustumResult {
        require(R > r) { "R doit etre strictement superieur a r" }
        require(r >= 0)
        require(H > 0)

        val dr = R - r
        val L = hypot(H, dr)
        val LR = L * R / dr
        val Lr = L * r / dr
        val beta = 360.0 * R / LR

        val formulas = listOf(
            CalculationStep(
                id = "cone.slant",
                title = "Generatrice vraie",
                symbolicFormula = "L = sqrt(H^2 + (R-r)^2)",
                numericalFormula = "L = sqrt($H^2 + ($R-$r)^2)",
                result = L,
                unit = "mm",
                explanation = "Hypotenuse du triangle axial forme par la hauteur et la difference des rayons.",
                difficulty = Difficulty.BEGINNER,
            ),
            CalculationStep(
                id = "cone.outerRadius",
                title = "Rayon exterieur du developpe",
                symbolicFormula = "LR = L*R/(R-r)",
                numericalFormula = "LR = $L*$R/($R-$r)",
                result = LR,
                unit = "mm",
                explanation = "Distance du sommet theorique a la grande base.",
                difficulty = Difficulty.INTERMEDIATE,
            ),
            CalculationStep(
                id = "cone.innerRadius",
                title = "Rayon interieur du developpe",
                symbolicFormula = "Lr = L*r/(R-r)",
                numericalFormula = "Lr = $L*$r/($R-$r)",
                result = Lr,
                unit = "mm",
                explanation = "Distance du sommet theorique a la petite base.",
                difficulty = Difficulty.INTERMEDIATE,
            ),
            CalculationStep(
                id = "cone.angle",
                title = "Angle du secteur",
                symbolicFormula = "beta = 360*R/LR",
                numericalFormula = "beta = 360*$R/$LR",
                result = beta,
                unit = "deg",
                explanation = "Le secteur conserve la longueur de la circonference de la grande base.",
                difficulty = Difficulty.INTERMEDIATE,
            ),
        )

        return ConeFrustumResult(L, LR, Lr, beta, formulas)
    }
}
