package com.tracelab.core.model

enum class PieceType(
    val family: PieceFamily,
    val difficulty: Difficulty,
) {
    CYLINDER(PieceFamily.CYLINDER, Difficulty.BEGINNER),
    CYLINDER_CUT(PieceFamily.CYLINDER, Difficulty.INTERMEDIATE),
    SEGMENTED_ELBOW(PieceFamily.CYLINDER, Difficulty.INTERMEDIATE),
    CYLINDER_BRANCH(PieceFamily.CYLINDER, Difficulty.EXPERT),
    CONE(PieceFamily.CONE, Difficulty.BEGINNER),
    CONE_FRUSTUM(PieceFamily.CONE, Difficulty.INTERMEDIATE),
    ECCENTRIC_CONE(PieceFamily.CONE, Difficulty.EXPERT),
    OBLIQUE_CONE(PieceFamily.CONE, Difficulty.EXPERT),
    SQUARE_TO_ROUND(PieceFamily.TRANSITION, Difficulty.INTERMEDIATE),
    RECTANGLE_TO_ROUND(PieceFamily.TRANSITION, Difficulty.EXPERT),
    RECTANGLE_TO_RECTANGLE(PieceFamily.TRANSITION, Difficulty.INTERMEDIATE),
    OVAL_TO_ROUND(PieceFamily.TRANSITION, Difficulty.EXPERT),
    Y_BRANCH(PieceFamily.TRANSITION, Difficulty.EXPERT),
    AUGER_SPIRAL(PieceFamily.SPECIAL, Difficulty.EXPERT),
    DOME_PETALS(PieceFamily.SPECIAL, Difficulty.EXPERT),
    PERFORATED_FLANGE(PieceFamily.SPECIAL, Difficulty.BEGINNER),
}
