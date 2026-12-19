package com.tracelab.core.geometry

import com.tracelab.core.model.GeometryResult
import com.tracelab.core.model.PieceParams
import com.tracelab.core.model.PieceType

class PieceCalculationEngine {

    fun calculate(params: PieceParams): GeometryResult {
        validate(params)
        return when (params.type) {
            PieceType.CYLINDER -> CylinderEngine.calculate(params)
            PieceType.CONE, PieceType.CONE_FRUSTUM -> ConeFrustumEngine.calculate(params)
            PieceType.SQUARE_TO_ROUND -> SquareToRoundEngine.calculate(params)
            else -> throw UnsupportedOperationException(
                "Calculateur non implemente : ${params.type}",
            )
        }
    }

    private fun validate(p: PieceParams) {
        require(p.generators >= 4 && p.generators % 2 == 0) {
            "Le nombre de generatrices N doit etre pair et >= 4"
        }
        require(p.thickness >= 0) { "L'epaisseur doit etre >= 0" }
        require(p.kFactor in 0.0..1.0) { "Le facteur k doit etre dans [0, 1]" }
        require(p.height > 0) { "La hauteur doit etre > 0" }
        when (p.type) {
            PieceType.CYLINDER, PieceType.CONE, PieceType.CONE_FRUSTUM ->
                require(p.diameterLarge > 0) { "Le grand diametre doit etre > 0" }
            PieceType.SQUARE_TO_ROUND -> {
                require(p.width > 0) { "Le cote A du carre doit etre > 0" }
                require(p.diameterSmall > 0) { "Le diametre du rond doit etre > 0" }
                require(p.generators % 4 == 0) {
                    "N doit etre un multiple de 4 pour la tremie carre-rond"
                }
            }
            else -> Unit
        }
    }
}
