package com.tracelab.features.pieces

import com.tracelab.core.model.Difficulty
import com.tracelab.core.model.PieceFamily
import com.tracelab.core.model.PieceType

data class PieceDefinition(
    val type: PieceType,
    val name: String,
    val description: String,
    val requiredParameters: List<String>,
) {
    val family: PieceFamily get() = type.family
    val difficulty: Difficulty get() = type.difficulty
}

object PieceCatalog {

    val all: List<PieceDefinition> = listOf(
        PieceDefinition(PieceType.CYLINDER, "Virole droite", "Cylindre en tôle roulée et soudée.", listOf("D", "H", "N")),
        PieceDefinition(PieceType.CYLINDER_CUT, "Virole tronquée", "Cylindre coupé par un ou deux plans inclinés.", listOf("D", "H", "angle de coupe", "N")),
        PieceDefinition(PieceType.SEGMENTED_ELBOW, "Coude à secteurs", "Coude composé de n segments à onglets.", listOf("D", "rayon de cintrage", "angle total", "n")),
        PieceDefinition(PieceType.CYLINDER_BRANCH, "Piquage cylindre-cylindre", "Raccordement avec développé du trou.", listOf("D", "d", "angle d'intersection")),
        PieceDefinition(PieceType.CONE, "Cône droit", "Cône plein, developed en secteur.", listOf("D", "H", "N")),
        PieceDefinition(PieceType.CONE_FRUSTUM, "Tronc de cône concentrique", "Réducteur : secteur annulaire.", listOf("D", "d", "H", "N")),
        PieceDefinition(PieceType.ECCENTRIC_CONE, "Tronc de cône excentré", "Réduction avec face plate décalée.", listOf("D", "d", "H", "décentrement")),
        PieceDefinition(PieceType.OBLIQUE_CONE, "Tronc de cône coupé obliquement", "Coupe inclinée d'un tronc de cône.", listOf("D", "d", "H", "angle")),
        PieceDefinition(PieceType.SQUARE_TO_ROUND, "Trémie carré-rond", "Transition par triangulation.", listOf("A", "d", "H", "N")),
        PieceDefinition(PieceType.RECTANGLE_TO_ROUND, "Trémie rectangle-rond décentré", "Transition décentrée en X/Y.", listOf("A", "B", "d", "H", "dx", "dy", "N")),
        PieceDefinition(PieceType.RECTANGLE_TO_RECTANGLE, "Trémie rectangle-rectangle", "Pyramide tronquée centrée ou décalée.", listOf("A", "B", "a", "b", "H")),
        PieceDefinition(PieceType.OVAL_TO_ROUND, "Transition oblong-rond", "Transition ovale vers circulaire.", listOf("A", "B", "d", "H", "N")),
        PieceDefinition(PieceType.Y_BRANCH, "Culotte en Y", "Bifurcation symétrique.", listOf("D", "d", "angle")),
        PieceDefinition(PieceType.AUGER_SPIRAL, "Spire de vis sans fin", "Hélice développée.", listOf("D", "pas", "largeur", "N")),
        PieceDefinition(PieceType.DOME_PETALS, "Calotte en pétales", "Dôme en secteurs.", listOf("D", "H", "n pétales")),
        PieceDefinition(PieceType.PERFORATED_FLANGE, "Bride percée", "Collerette avec répartition angulaire des trous.", listOf("D ext", "D int", "Ø trous", "n trous")),
    )

    fun search(query: String): List<PieceDefinition> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return all
        return all.filter {
            it.name.lowercase().contains(q) ||
                it.type.name.lowercase().contains(q) ||
                it.family.name.lowercase().contains(q)
        }
    }
}
