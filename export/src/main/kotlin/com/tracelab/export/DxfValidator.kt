package com.tracelab.export

object DxfValidator {

    val requiredLayers = listOf(
        "CONTOUR_EXT",
        "GENERATRICES",
        "AXES_REPERES",
        "COTATION_INFOS",
    )

    fun validate(document: DxfDocument): List<String> {
        val errors = mutableListOf<String>()

        requiredLayers.forEach { layer ->
            if (document.layers.none { it.name == layer }) {
                errors += "Calque obligatoire manquant : $layer"
            }
        }

        document.entities.forEach { entity ->
            val points = when (entity) {
                is DxfPolyline -> entity.points
                is DxfLine -> listOf(entity.start, entity.end)
                is DxfText -> listOf(entity.position)
            }
            points.forEach { p ->
                if (!p.x.isFinite() || !p.y.isFinite()) {
                    errors += "Coordonnee non finie dans ${entity.layer}"
                }
            }
            if (document.layers.none { it.name == entity.layer }) {
                errors += "Entite sur calque non declare : ${entity.layer}"
            }
        }

        val contour = document.entities
            .filterIsInstance<DxfPolyline>()
            .firstOrNull { it.layer == "CONTOUR_EXT" && it.closed }
        if (contour == null) {
            errors += "Aucun contour ferme (flag 70=1) sur CONTOUR_EXT"
        } else if (contour.points.size < 3) {
            errors += "Contour insuffisant (${contour.points.size} points)"
        }

        return errors
    }

    fun validate(text: String): List<String> {
        val errors = mutableListOf<String>()
        if (!text.contains("AC1015")) errors += "Version DXF AC1015 absente"
        if (!text.contains("EOF")) errors += "Marqueur EOF absent"
        if (text.contains("NaN") || text.contains("Infinity")) errors += "Coordonnee non finie detectee"
        requiredLayers.forEach { layer ->
            if (!text.contains(layer)) errors += "Calque absent du fichier : $layer"
        }
        return errors
    }
}
