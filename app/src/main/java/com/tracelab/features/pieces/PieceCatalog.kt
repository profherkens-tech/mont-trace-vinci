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
    // Seules les pièces reliées à un calculateur fiable sont proposées à la sélection.
    val all: List<PieceDefinition> = listOf(
        PieceDefinition(PieceType.CYLINDER, "Virole cylindrique",
            "Développé d'une virole droite roulée à partir d'une tôle plane.",
            listOf("Diamètre", "Hauteur", "Nombre de génératrices")),
        PieceDefinition(PieceType.CONE, "Cône droit",
            "Développé d'un cône droit sous forme de secteur circulaire.",
            listOf("Diamètre", "Hauteur", "Nombre de génératrices")),
        PieceDefinition(PieceType.CONE_FRUSTUM, "Tronc de cône concentrique",
            "Développé d'un réducteur conique sous forme de secteur annulaire.",
            listOf("Grand diamètre", "Petit diamètre", "Hauteur", "Nombre de génératrices")),
    )

    fun search(query: String): List<PieceDefinition> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return all
        return all.filter {
            it.name.lowercase().contains(q) ||
                it.type.name.lowercase().contains(q) ||
                it.family.labelFr().lowercase().contains(q)
        }
    }
}

fun PieceFamily.labelFr(): String = when (this) {
    PieceFamily.CYLINDER -> "Viroles cylindriques"
    PieceFamily.CONE -> "Cônes et réductions"
    PieceFamily.TRANSITION -> "Transitions"
    PieceFamily.SPECIAL -> "Pièces particulières"
}

fun Difficulty.labelFr(): String = when (this) {
    Difficulty.BEGINNER -> "Débutant"
    Difficulty.INTERMEDIATE -> "Intermédiaire"
    Difficulty.EXPERT -> "Avancé"
}

fun PieceType.labelFr(): String = when (this) {
    PieceType.CYLINDER -> "Virole cylindrique"
    PieceType.CYLINDER_CUT -> "Virole tronquée"
    PieceType.SEGMENTED_ELBOW -> "Coude à secteurs"
    PieceType.CYLINDER_BRANCH -> "Piquage cylindrique"
    PieceType.CONE -> "Cône droit"
    PieceType.CONE_FRUSTUM -> "Tronc de cône concentrique"
    PieceType.ECCENTRIC_CONE -> "Tronc de cône excentré"
    PieceType.OBLIQUE_CONE -> "Tronc de cône coupé obliquement"
    PieceType.SQUARE_TO_ROUND -> "Transition carré-rond"
    PieceType.RECTANGLE_TO_ROUND -> "Transition rectangle-rond"
    PieceType.RECTANGLE_TO_RECTANGLE -> "Transition rectangle-rectangle"
    PieceType.OVAL_TO_ROUND -> "Transition oblong-rond"
    PieceType.Y_BRANCH -> "Culotte en Y"
    PieceType.AUGER_SPIRAL -> "Spire de vis sans fin"
    PieceType.DOME_PETALS -> "Calotte en pétales"
    PieceType.PERFORATED_FLANGE -> "Bride percée"
}
