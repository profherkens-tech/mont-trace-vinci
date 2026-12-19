package com.tracelab.core.geometry

import com.tracelab.core.model.GeometryResult
import com.tracelab.core.model.PieceParams
import com.tracelab.core.model.PieceType

class PieceCalculationEngine {

    fun calculate(params: PieceParams): GeometryResult {
        validate(params)
        return when (params.type) {
            PieceType.CYLINDER -> CylinderEngine.calculate(params)
            PieceType.CYLINDER_CUT -> CylinderCutEngine.calculate(params)
            PieceType.CONE, PieceType.CONE_FRUSTUM -> ConeFrustumEngine.calculate(params)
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
            PieceType.CYLINDER, PieceType.CYLINDER_CUT, PieceType.CONE, PieceType.CONE_FRUSTUM ->
                require(p.diameterLarge > 0) { "Le grand diametre doit etre > 0" }
            else -> Unit
        }
    }
}
