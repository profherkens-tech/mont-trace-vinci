package com.tracelab.export

import com.tracelab.core.model.Generatrix
import com.tracelab.core.model.GeneratrixSet
import com.tracelab.core.model.GeometryResult
import com.tracelab.core.model.PieceParams
import com.tracelab.core.model.PieceType
import com.tracelab.core.model.Point2D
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

    private fun sampleGeometry(generatrix: Generatrix) = GeometryResult(
        developedPoints = listOf(
            Point2D(0.0, 0.0),
            Point2D(100.0, 0.0),
            Point2D(100.0, 200.0),
            Point2D(0.0, 200.0),
        ),
        generators = GeneratrixSet(
            count = 4,
            angularStep = 90.0,
            chordError = 1.0,
            items = listOf(generatrix),
        ),
        formulas = emptyList(),
        warnings = emptyList(),
        totalArea = 20_000.0,
        theoreticalWeight = 1.0,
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
    fun validatorAcceptsClosedPolylineWithoutRepeatedFirstPoint() {
        val doc = sampleDocument()
        assertEquals(emptyList<String>(), DxfValidator.validate(doc))
        assertEquals(emptyList<String>(), DxfValidator.validate(DxfWriter().write(doc)))
    }

    @Test
    fun validatorRejectsMissingLayer() {
        val doc = sampleDocument().copy(
            layers = sampleDocument().layers.filterNot { it.name == "GENERATRICES" },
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

    @Test
    fun cylinderGeneratorsAreExportedAsVerticalLines() {
        val generator = Generatrix(1, 90.0, 50.0, 0.0, 200.0, 200.0)
        val document = DxfFactory.buildDxfDocument(
            sampleGeometry(generator),
            PieceParams(type = PieceType.CYLINDER, height = 200.0),
        )
        val line = document.entities.filterIsInstance<DxfLine>()
            .first { it.layer == "GENERATRICES" }
        assertEquals(DxfPoint(50.0, 0.0), line.start)
        assertEquals(DxfPoint(50.0, 200.0), line.end)
    }

    @Test
    fun coneGeneratorsAreExportedBetweenInnerAndOuterDevelopmentArcs() {
        val generator = Generatrix(1, 45.0, 100.0, 100.0, 100.0, 100.0)
        val document = DxfFactory.buildDxfDocument(
            sampleGeometry(generator),
            PieceParams(
                type = PieceType.CONE_FRUSTUM,
                diameterLarge = 200.0,
                diameterSmall = 100.0,
                height = 100.0,
            ),
        )
        val line = document.entities.filterIsInstance<DxfLine>()
            .first { it.layer == "GENERATRICES" }
        assertEquals(50.0, line.start.x, 1e-6)
        assertEquals(50.0, line.start.y, 1e-6)
        assertEquals(DxfPoint(100.0, 100.0), line.end)
    }
}
