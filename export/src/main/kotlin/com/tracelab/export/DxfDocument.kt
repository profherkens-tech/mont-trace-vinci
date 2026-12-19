package com.tracelab.export

data class DxfDocument(
    val name: String,
    val units: Int = 4,
    val layers: List<DxfLayer>,
    val entities: List<DxfEntity>,
)

data class DxfLayer(
    val name: String,
    val color: Int = 7,
)

sealed interface DxfEntity {
    val layer: String
}

data class DxfPoint(
    val x: Double,
    val y: Double,
)

data class DxfPolyline(
    override val layer: String,
    val points: List<DxfPoint>,
    val closed: Boolean = false,
) : DxfEntity

data class DxfLine(
    override val layer: String,
    val start: DxfPoint,
    val end: DxfPoint,
) : DxfEntity

data class DxfText(
    override val layer: String,
    val position: DxfPoint,
    val text: String,
    val height: Double = 5.0,
) : DxfEntity
