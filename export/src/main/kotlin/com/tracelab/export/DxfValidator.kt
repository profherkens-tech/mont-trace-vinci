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
        if (document.layers.map { it.name }.distinct().size != document.layers.size) {
            errors += "Noms de calques en double"
        }

        document.entities.forEach { entity ->
            val points = when (entity) {
                is DxfPolyline -> entity.points
                is DxfLine -> listOf(entity.start, entity.end)
                is DxfText -> listOf(entity.position)
            }
            points.forEach { point ->
                if (!point.x.isFinite() || !point.y.isFinite()) {
                    errors += "Coordonnée non finie dans ${entity.layer}"
                }
            }
            if (document.layers.none { it.name == entity.layer }) {
                errors += "Entité sur calque non déclaré : ${entity.layer}"
            }
            if (entity is DxfPolyline && entity.points.size < 2) {
                errors += "Polyligne insuffisante sur ${entity.layer}"
            }
            if (entity is DxfText && (!entity.height.isFinite() || entity.height <= 0.0)) {
                errors += "Hauteur de texte invalide sur ${entity.layer}"
            }
        }

        val contour = document.entities
            .filterIsInstance<DxfPolyline>()
            .firstOrNull { it.layer == "CONTOUR_EXT" }
        if (contour == null) {
            errors += "Contour absent sur CONTOUR_EXT"
        } else if (!contour.closed) {
            errors += "Le contour extérieur doit être fermé"
        } else if (contour.points.size < 3) {
            errors += "Contour insuffisant (${contour.points.size} points)"
        }

        return errors
    }

    fun validate(text: String): List<String> {
        val errors = mutableListOf<String>()
        if (!text.contains("AC1015")) errors += "Version DXF AC1015 absente"
        if (!text.trimEnd().endsWith("EOF")) errors += "Marqueur EOF absent"
        if (text.contains("NaN") || text.contains("Infinity")) {
            errors += "Coordonnée non finie détectée"
        }
        requiredLayers.forEach { layer ->
            if (!text.contains(layer)) errors += "Calque absent du fichier : $layer"
        }
        return errors
    }
}
