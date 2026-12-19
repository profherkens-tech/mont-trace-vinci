package com.tracelab.domain.usecase

import com.tracelab.core.model.GeometryResult
import com.tracelab.core.model.PieceParams
import com.tracelab.export.DxfFactory
import com.tracelab.export.DxfValidator
import com.tracelab.export.DxfWriter

class ExportDxf {

    fun buildValidated(params: PieceParams, result: GeometryResult): String {
        val document = DxfFactory.buildDxfDocument(result, params)
        val modelErrors = DxfValidator.validate(document)
        require(modelErrors.isEmpty()) { "DXF invalide (modele) : $modelErrors" }
        val text = DxfWriter().write(document)
        val textErrors = DxfValidator.validate(text)
        require(textErrors.isEmpty()) { "DXF invalide (texte) : $textErrors" }
        return text
    }
}
