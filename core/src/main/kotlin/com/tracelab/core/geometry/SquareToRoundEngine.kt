package com.tracelab.core.geometry

import com.tracelab.core.model.CalculationStep
import com.tracelab.core.model.Difficulty
import com.tracelab.core.model.Generatrix
import com.tracelab.core.model.GeneratrixSet
import com.tracelab.core.model.GeometryResult
import com.tracelab.core.model.PieceParams
import com.tracelab.core.model.Point2D
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

object SquareToRoundEngine : PieceCalculator {

    override fun calculate(params: PieceParams): GeometryResult {
        require(params.width > 0) { "Le cote A du carre doit etre > 0" }
        require(params.diameterSmall > 0) { "Le diametre du rond doit etre > 0" }
        require(params.generators % 4 == 0) {
            "N doit etre un multiple de 4 pour aligner les sommets du carre"
        }

        val A = params.width
        val r = params.diameterSmall / 2.0
        val H = params.height
        val N = params.generators

        val corners = listOf(
            Point3(-A / 2.0, -A / 2.0, H),
            Point3(A / 2.0, -A / 2.0, H),
            Point3(A / 2.0, A / 2.0, H),
            Point3(-A / 2.0, A / 2.0, H),
        )

        // Indices 0..N inclus : l'indice N est la COUTURE (copie du point 0,
        // sommet distinct) afin d'ouvrir l'anneau en un patron simplement connexe.
        val circle = (0..N).map { i ->
            val th = 2.0 * PI * i / N
            Point3(r * cos(th), r * sin(th), 0.0)
        }
        val perimeter = 4.0 * A
        val squarePts = (0..N).map { i ->
            pointOnSquarePerimeter(corners, A, perimeter * i / N)
        }

        // Identite des sommets par indice : 0..N = carre, N+1..2N+1 = cercle.
        val pts = squarePts + circle
        fun sid(i: Int) = i
        fun cid(i: Int) = N + 1 + i

        data class T(val a: Int, val b: Int, val c: Int)
        val tris = mutableListOf<T>()
        for (i in 0 until N) {
            val q0 = sid(i); val q1 = sid(i + 1)
            val c0 = cid(i); val c1 = cid(i + 1)
            tris += T(q0, q1, c0)
            tris += T(q1, c1, c0)
        }

        val chordError = GeometryMath.chordError(r, N)
        val contour = assemble(tris, pts)

        val generators = GeneratrixSet(
            count = N,
            angularStep = GeometryMath.angularStep(N),
            chordError = chordError,
            items = (0 until N).map { i ->
                val vg = Triangulation.distance(circle[i], squarePts[i])
                val flat = contour.second[cid(i)] ?: Point2D(0.0, 0.0)
                Generatrix(
                    index = i,
                    angleDeg = i * 360.0 / N,
                    x = flat.x,
                    y = flat.y,
                    trueLength = vg,
                    projectedLength = GeometryMath.chordLength(r, N),
                )
            },
        )

        val vg0 = generators.items[0].trueLength
        val formulas = listOf(
            CalculationStep(
                id = "str.vg",
                title = "Vraie grandeur d'une generatrice",
                symbolicFormula = "VG = sqrt(H^2 + dx^2 + dy^2)",
                numericalFormula = "VG_0 = sqrt(${H}^2 + dx^2 + dy^2) = $vg0",
                result = vg0,
                unit = "mm",
                explanation = "Distance 3D reelle entre le point du cercle et le point correspondant du carre.",
                difficulty = Difficulty.INTERMEDIATE,
            ),
            CalculationStep(
                id = "str.chordError",
                title = "Erreur corde/arc (base circulaire)",
                symbolicFormula = "delta = r*(1 - cos(pi/N))",
                numericalFormula = "delta = $r*(1 - cos(180/$N))",
                result = chordError,
                unit = "mm",
                explanation = "Approximation de la base circulaire par N cordes.",
                difficulty = Difficulty.BEGINNER,
            ),
            CalculationStep(
                id = "str.perimeter",
                title = "Perimetre du carre reparti en N points",
                symbolicFormula = "P = 4*A, t_i = i/N",
                numericalFormula = "P = 4*$A, pas = ${perimeter / N}",
                result = perimeter / N,
                unit = "mm",
                explanation = "Le perimetre du carre est divise proportionnellement en N points pour le maillage.",
                difficulty = Difficulty.INTERMEDIATE,
            ),
        )

        val area = tris.sumOf { t -> triArea3D(pts[t.a], pts[t.b], pts[t.c]) }
        val weight = area * params.thickness * params.densityGcm3 / 1.0e6

        return GeometryResult(
            developedPoints = contour.first,
            generators = generators,
            formulas = formulas,
            warnings = emptyList(),
            totalArea = area,
            theoreticalWeight = weight,
        )
    }

    private fun pointOnSquarePerimeter(corners: List<Point3>, A: Double, s: Double): Point3 {
        val side = (s / A).toInt() % 4
        val local = s - side * A
        return when (side) {
            0 -> Point3(corners[0].x + local, corners[0].y, corners[0].z)
            1 -> Point3(corners[1].x, corners[1].y + local, corners[1].z)
            2 -> Point3(corners[2].x - local, corners[2].y, corners[2].z)
            else -> Point3(corners[3].x, corners[3].y - local, corners[3].z)
        }
    }

    private fun triArea3D(a: Point3, b: Point3, c: Point3): Double {
        val abx = b.x - a.x; val aby = b.y - a.y; val abz = b.z - a.z
        val acx = c.x - a.x; val acy = c.y - a.y; val acz = c.z - a.z
        val cx = aby * acz - abz * acy
        val cy = abz * acx - abx * acz
        val cz = abx * acy - aby * acx
        return 0.5 * sqrt(cx * cx + cy * cy + cz * cz)
    }

    private data class T(val a: Int, val b: Int, val c: Int)

    private fun assemble(tris: List<T>, pts: List<Point3>): Pair<List<Point2D>, Map<Int, Point2D>> {
        val edgeTris = mutableMapOf<Pair<Int, Int>, MutableList<Int>>()
        fun ek(u: Int, v: Int) = if (u < v) u to v else v to u
        tris.forEachIndexed { ti, t ->
            listOf(t.a to t.b, t.b to t.c, t.c to t.a).forEach { (u, v) ->
                edgeTris.getOrPut(ek(u, v)) { mutableListOf() }.add(ti)
            }
        }

        val placed = mutableMapOf<Int, Point2D>()
        val placedTri = mutableSetOf<Int>()
        val queue = ArrayDeque<Int>()

        fun place(ti: Int) {
            if (placedTri.contains(ti)) return
            val t = tris[ti]
            val edges = listOf(t.a to t.b, t.b to t.c, t.c to t.a)
            val shared = edges.firstOrNull { (u, v) ->
                edgeTris[ek(u, v)]!!.any { it != ti && placedTri.contains(it) }
            }
            if (shared == null) {
                val flat = Triangulation.unfold(Triangle3D(pts[t.a], pts[t.b], pts[t.c]))
                if (!placed.contains(t.a)) placed[t.a] = Point2D(flat.a.x, flat.a.y)
                if (!placed.contains(t.b)) placed[t.b] = Point2D(flat.b.x, flat.b.y)
                if (!placed.contains(t.c)) placed[t.c] = Point2D(flat.c.x, flat.c.y)
            } else {
                val (u, v) = shared
                val w = listOf(t.a, t.b, t.c).first { it != u && it != v }
                if (!placed.contains(w)) {
                    val p1 = placed[u]!!
                    val p2 = placed[v]!!
                    val d1 = Triangulation.distance(pts[w], pts[u])
                    val d2 = Triangulation.distance(pts[w], pts[v])
                    val adj = edgeTris[ek(u, v)]!!.first { it != ti && placedTri.contains(it) }
                    val at = tris[adj]
                    val refIdx = listOf(at.a, at.b, at.c).first { it != u && it != v }
                    placed[w] = circleIntersect(p1, p2, d1, d2, placed[refIdx]!!)
                }
            }
            placedTri.add(ti)
            queue.add(ti)
        }

        place(0)
        while (queue.isNotEmpty()) {
            val ti = queue.removeFirst()
            val t = tris[ti]
            for ((u, v) in listOf(t.a to t.b, t.b to t.c, t.c to t.a)) {
                for (n in edgeTris[ek(u, v)]!!) {
                    if (n != ti) place(n)
                }
            }
        }

        val boundary = edgeTris.filter { it.value.size == 1 }.keys.toList()
        val adj = mutableMapOf<Int, MutableList<Int>>()
        boundary.forEach { (u, v) ->
            adj.getOrPut(u) { mutableListOf() }.add(v)
            adj.getOrPut(v) { mutableListOf() }.add(u)
        }

        val loop = mutableListOf<Int>()
        if (boundary.isNotEmpty()) {
            val start = boundary.first().first
            var prev = -1
            var cur = start
            do {
                loop.add(cur)
                val next = adj[cur]!!.first { it != prev }
                prev = cur
                cur = next
            } while (cur != start && loop.size <= boundary.size + 2)
        }

        val contour = loop.map { placed[it]!! }
        return contour to placed
    }

    private fun circleIntersect(
        p1: Point2D,
        p2: Point2D,
        r1: Double,
        r2: Double,
        ref: Point2D,
    ): Point2D {
        val d = hypot(p2.x - p1.x, p2.y - p1.y)
        val a = (r1 * r1 - r2 * r2 + d * d) / (2.0 * d)
        val h = sqrt((r1 * r1 - a * a).coerceAtLeast(0.0))
        val mx = p1.x + a * (p2.x - p1.x) / d
        val my = p1.y + a * (p2.y - p1.y) / d
        val ux = -(p2.y - p1.y) / d
        val uy = (p2.x - p1.x) / d
        val s1 = Point2D(mx + h * ux, my + h * uy)
        val s2 = Point2D(mx - h * ux, my - h * uy)
        fun side(p: Point2D) = (p2.x - p1.x) * (p.y - p1.y) - (p2.y - p1.y) * (p.x - p1.x)
        return if (side(s1) * side(ref) < 0) s1 else s2
    }
}
