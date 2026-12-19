package com.tracelab.export

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DxfWriterTest {

    private fun sampleDocument() = DxfDocument(
        name = "Test",
        layers = listOf(
            DxfLayer("CONTOUR_EXT"),
            DxfLayer("GENERATRICES"),
            DxfLayer("AXES_REPERES"),
            DxfLayer("COTATION_INFOS"),
        ),
        entities = listOf(
            DxfPolyline(
                layer = "CONTOUR_EXT",
                points = listOf(
                    DxfPoint(0.0, 0.0),
                    DxfPoint(10.0, 0.0),
                    DxfPoint(10.0, 10.0),
                    DxfPoint(0.0, 10.0),
                ),
                closed = true,
            ),
            DxfText("COTATION_INFOS", DxfPoint(0.0, -20.0), "N=24"),
        ),
    )

    @Test
    fun writerProducesRequiredStructure() {
        val text = DxfWriter().write(sampleDocument())
        assertTrue(text.contains("AC1015"))
        assertTrue(text.contains("HEADER"))
        assertTrue(text.contains("TABLES"))
        assertTrue(text.contains("ENTITIES"))
        assertTrue(text.contains("LWPOLYLINE"))
        assertTrue(text.contains("CONTOUR_EXT"))
        assertTrue(text.contains("GENERATRICES"))
        assertTrue(text.contains("AXES_REPERES"))
        assertTrue(text.contains("COTATION_INFOS"))
        assertTrue(text.trimEnd().endsWith("EOF"))
    }

    @Test
    fun writerFormatsNumbersWithUsLocale() {
        val text = DxfWriter().write(sampleDocument())
        assertTrue(text.contains("10.0000"))
        assertTrue(!text.contains("10,0000"))
    }

    @Test
    fun validatorAcceptsValidDocument() {
        val doc = sampleDocument()
        assertEquals(emptyList<String>(), DxfValidator.validate(doc))
        assertEquals(emptyList<String>(), DxfValidator.validate(DxfWriter().write(doc)))
    }

    @Test
    fun validatorRejectsMissingLayer() {
        val doc = sampleDocument().copy(
            layers = sampleDocument().layers - DxfLayer("GENERATRICES"),
        )
        val errors = DxfValidator.validate(doc)
        assertTrue(errors.any { it.contains("GENERATRICES") })
    }

    @Test
    fun validatorRejectsNonFiniteCoordinates() {
        val doc = sampleDocument().copy(
            entities = listOf(
                DxfPolyline(
                    layer = "CONTOUR_EXT",
                    points = listOf(DxfPoint(Double.NaN, 0.0), DxfPoint(1.0, 0.0), DxfPoint(1.0, 1.0)),
                    closed = true,
                ),
            ),
        )
        assertTrue(DxfValidator.validate(doc).any { it.contains("non finie") })
    }
}
