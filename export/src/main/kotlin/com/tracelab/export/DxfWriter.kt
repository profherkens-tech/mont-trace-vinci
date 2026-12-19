package com.tracelab.export

import java.util.Locale

class DxfWriter {

    fun write(document: DxfDocument): String {
        val validationErrors = DxfValidator.validate(document)
        require(validationErrors.isEmpty()) {
            "Document DXF invalide : ${validationErrors.joinToString("; ")}"
        }

        val out = StringBuilder()

        fun pair(code: Int, value: String) {
            out.append(code).append('\n').append(value.replace("\r", " ").replace("\n", " ")).append('\n')
        }

        fun number(code: Int, value: Double) {
            require(value.isFinite()) { "Une coordonnée DXF doit être finie." }
            pair(code, String.format(Locale.US, "%.4f", value))
        }

        pair(0, "SECTION")
        pair(2, "HEADER")
        pair(9, "\$ACADVER")
        pair(1, "AC1015")
        pair(9, "\$INSUNITS")
        pair(70, document.units.toString())
        pair(0, "ENDSEC")

        pair(0, "SECTION")
        pair(2, "TABLES")
        pair(0, "TABLE")
        pair(2, "LAYER")
        pair(70, document.layers.size.toString())
        document.layers.forEach { layer ->
            pair(0, "LAYER")
            pair(2, layer.name)
            pair(70, "0")
            pair(62, layer.color.toString())
            pair(6, "CONTINUOUS")
        }
        pair(0, "ENDTAB")
        pair(0, "ENDSEC")

        pair(0, "SECTION")
        pair(2, "ENTITIES")
        document.entities.forEach { entity ->
            when (entity) {
                is DxfPolyline -> {
                    pair(0, "LWPOLYLINE")
                    pair(100, "AcDbEntity")
                    pair(8, entity.layer)
                    pair(100, "AcDbPolyline")
                    pair(90, entity.points.size.toString())
                    pair(70, if (entity.closed) "1" else "0")
                    entity.points.forEach { point ->
                        number(10, point.x)
                        number(20, point.y)
                    }
                }
                is DxfLine -> {
                    pair(0, "LINE")
                    pair(8, entity.layer)
                    number(10, entity.start.x)
                    number(20, entity.start.y)
                    number(30, 0.0)
                    number(11, entity.end.x)
                    number(21, entity.end.y)
                    number(31, 0.0)
                }
                is DxfText -> {
                    pair(0, "TEXT")
                    pair(8, entity.layer)
                    number(10, entity.position.x)
                    number(20, entity.position.y)
                    number(30, 0.0)
                    number(40, entity.height)
                    pair(1, entity.text)
                }
            }
        }
        pair(0, "ENDSEC")
        pair(0, "EOF")
        return out.toString()
    }
}
