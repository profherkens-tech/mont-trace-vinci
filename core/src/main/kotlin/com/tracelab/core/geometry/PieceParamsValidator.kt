package com.tracelab.core.geometry

import com.tracelab.core.model.PieceParams
import com.tracelab.core.model.PieceType

/**
 * Central validation rules for geometry inputs.
 *
 * All dimensions are expressed in the unit selected by PieceParams (currently
 * the geometry engines interpret values as millimetres).
 */
object PieceParamsValidator {

    fun validate(params: PieceParams): List<String> {
        val errors = mutableListOf<String>()

        fun finite(name: String, value: Double) {
            if (!value.isFinite()) errors += "$name doit être une valeur finie."
        }

        finite("Le grand diamètre", params.diameterLarge)
        finite("Le petit diamètre", params.diameterSmall)
        finite("La largeur", params.width)
        finite("La profondeur", params.depth)
        finite("La hauteur", params.height)
        finite("Le décalage X", params.offsetX)
        finite("Le décalage Y", params.offsetY)
        finite("L'angle de coupe", params.cutAngle)
        finite("L'épaisseur", params.thickness)
        finite("Le facteur K", params.kFactor)
        finite("Le jeu de soudure", params.weldAllowance)
        finite("Le recouvrement", params.overlap)
        finite("Le jeu de coupe", params.cuttingGap)
        finite("La masse volumique", params.densityGcm3)

        if (params.generators !in 4..720 || params.generators % 2 != 0) {
            errors += "Le nombre de génératrices doit être pair et compris entre 4 et 720."
        }
        if (params.thickness < 0.0) errors += "L'épaisseur doit être positive ou nulle."
        if (params.kFactor !in 0.0..1.0) errors += "Le facteur K doit être compris entre 0 et 1."
        if (params.height <= 0.0) errors += "La hauteur doit être strictement positive."
        if (params.weldAllowance < 0.0) errors += "Le jeu de soudure ne peut pas être négatif."
        if (params.overlap < 0.0) errors += "Le recouvrement ne peut pas être négatif."
        if (params.cuttingGap < 0.0) errors += "Le jeu de coupe ne peut pas être négatif."
        if (params.densityGcm3 <= 0.0) errors += "La masse volumique doit être strictement positive."

        when (params.type) {
            PieceType.CYLINDER, PieceType.CONE, PieceType.CONE_FRUSTUM -> {
                if (params.diameterLarge <= 0.0) {
                    errors += "Le grand diamètre doit être strictement positif."
                }
                if (params.type != PieceType.CYLINDER &&
                    (params.diameterSmall < 0.0 || params.diameterSmall >= params.diameterLarge)
                ) {
                    errors += "Le petit diamètre doit être positif ou nul et inférieur au grand diamètre."
                }
            }
            else -> Unit
        }

        if (params.diameterLarge.isFinite() && params.diameterLarge > 0.0 &&
            params.thickness.isFinite() && params.kFactor.isFinite() &&
            params.kFactor in 0.0..1.0
        ) {
            val neutralRadius = NeutralFiber.neutralRadius(
                params.diameterLarge / 2.0,
                params.thickness,
                params.kFactor,
                params.surfaceReference,
            )
            if (!neutralRadius.isFinite() || neutralRadius <= 0.0) {
                errors += "Le rayon de la fibre neutre doit être strictement positif."
            }
        }

        return errors.distinct()
    }

    fun requireValid(params: PieceParams) {
        val errors = validate(params)
        require(errors.isEmpty()) { errors.joinToString(separator = "\n") }
    }
}
