package state.snapMonge

import androidx.compose.ui.geometry.Offset
import draw.mongescreen.conicarcs.HyperbolaBasis
import draw.mongescreen.conicarcs.parabolaBasis
import draw.mongescreen.conicarcs.projectParabolaAndParam
import draw.mongescreen.conicarcs.projectToHyperbola
import draw.mongescreen.objects.conics.ellipseSolidInterval
import draw.mongescreen.objects.conics.restrictEllipseSegmentsToArc
import draw.mongescreen.objects.conics.restrictHyperbolaSegmentsToArcs
import draw.mongescreen.objects.conics.restrictParabolaSegmentsToArc
import model.ArcMode
import model.ConicSegment
import model.Mongeobjects
import model.ProjectionMode
import monge.input.ConicArcs.single.ellipseBasisFromDiameters
import monge.input.ConicArcs.single.ellipseParamAndProjection
import state.MongeState
import utils.dot
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

// ─────────────────────────────────────────────────────────────────────────────
// Snapping jen na VYKRESLENÉ části kuželoseček (Monge půdorys/nárys).
//
// Vykreslená část = conicArc (ellipseArcEnds / parabolaArcEnds / hyperbolaArcBranch*)
// ∩ segmentace viditelnosti (conicSegments) – stejná logika jako drawConics.kt
// (restrict*SegmentsToArc). Funkce vrací rozsahy nativního parametru:
//   elipsa θ, parabola u (= lokální y), hyperbola u (sinh/cosh) pro každou větev.
// null = bez omezení (kreslí se celá kuželosečka).
// ─────────────────────────────────────────────────────────────────────────────

internal typealias ParamRange = Pair<Float, Float>

/**
 * Omezit snap na vykreslené části? V Monge ano – kromě zadávání oblouku/viditelnosti
 * (CONICARC/CONICARCAS), kde se klikají i body na skryté (šedě zobrazené) části.
 */
internal fun MongeState.snapOnlyDrawnConicParts(): Boolean =
    projectionMode != ProjectionMode.AXO &&
        drawobjects != Mongeobjects.CONICARC &&
        drawobjects != Mongeobjects.CONICARCAS

/** Plná (neomezená) větev hyperboly se kreslí pro u ∈ [-3.5, 3.5] (drawConicHyperbola*). */
internal const val HYP_FULL_DRAWN_U = 3.5f

private fun List<ConicSegment>.toRanges(): List<ParamRange> =
    mapNotNull { s ->
        val lo = min(s.start, s.end); val hi = max(s.start, s.end)
        if (lo.isFinite() && hi.isFinite() && hi > lo) lo to hi else null
    }

internal fun MongeState.drawnEllipseRanges(
    conicId: String, p1: Offset, p2: Offset, p3: Offset
): List<ParamRange>? {
    val arcEnds = ellipseArcEnds[conicId]
    val mode = ellipseArcMode[conicId] ?: ArcMode.SHORTEST
    val seg = conicSegments[conicId]
    if (seg != null && !seg.isEmpty()) {
        return restrictEllipseSegmentsToArc(p1, p2, p3, seg.primary, arcEnds, mode).toRanges()
    }
    val (a, b) = arcEnds ?: return null
    val basis = ellipseBasisFromDiameters(p1, p2, p3)
    val (tA, _) = ellipseParamAndProjection(basis, a)
    val (tB, _) = ellipseParamAndProjection(basis, b)
    if (!tA.isFinite() || !tB.isFinite()) return null
    val (s0, s1) = ellipseSolidInterval(tA, tB, mode)
    return listOf(min(s0, s1) to max(s0, s1))
}

internal fun MongeState.drawnParabolaRanges(
    conicId: String, vertex: Offset, focus: Offset
): List<ParamRange>? {
    val arcEnds = parabolaArcEnds[conicId]
    val seg = conicSegments[conicId]
    if (seg != null && !seg.isEmpty()) {
        return restrictParabolaSegmentsToArc(vertex, focus, seg.primary, arcEnds).toRanges()
    }
    val (a, b) = arcEnds ?: return null
    val (uA, _) = projectParabolaAndParam(vertex, focus, a)
    val (uB, _) = projectParabolaAndParam(vertex, focus, b)
    if (!uA.isFinite() || !uB.isFinite()) return null
    return listOf(min(uA, uB) to max(uA, uB))
}

/** Rozsahy u pro větev sX=+1 a sX=-1. */
internal fun MongeState.drawnHyperbolaRanges(
    conicId: String, basis: HyperbolaBasis
): Map<Int, List<ParamRange>> {
    val b1 = hyperbolaArcBranch1[conicId]
    val b2 = hyperbolaArcBranch2[conicId]
    val seg = conicSegments[conicId]
    if (seg != null && !seg.isEmpty()) {
        val primary = restrictHyperbolaSegmentsToArcs(basis, +1, seg.primary, b1, b2).toRanges()
        val secondary = seg.secondary
            ?.let { restrictHyperbolaSegmentsToArcs(basis, -1, it, b1, b2).toRanges() }
            ?: emptyList()
        return mapOf(+1 to primary, -1 to secondary)
    }
    if (b1 == null && b2 == null) {
        val full = listOf(-HYP_FULL_DRAWN_U to HYP_FULL_DRAWN_U)
        return mapOf(+1 to full, -1 to full)
    }
    val out = mutableMapOf<Int, MutableList<ParamRange>>(+1 to mutableListOf(), -1 to mutableListOf())
    for ((a, b) in listOfNotNull(b1, b2)) {
        val sx = if ((a - basis.center).dot(basis.ex) >= 0f) +1 else -1
        val uA = projectToHyperbola(basis, a, sx)?.u ?: continue
        val uB = projectToHyperbola(basis, b, sx)?.u ?: continue
        if (!uA.isFinite() || !uB.isFinite()) continue
        out.getValue(sx) += min(uA, uB) to max(uA, uB)
    }
    return out
}

/**
 * Nejbližší bod parametrické křivky [point] k [target] omezený na [ranges].
 * Hrubé vzorkování každého rozsahu + lokální zjemnění (ternární hledání) v okolí
 * nejlepšího vzorku. Vrací null, když žádný rozsah není.
 */
internal fun closestOnParamRanges(
    ranges: List<ParamRange>,
    target: Offset,
    stepHint: Double,
    point: (Double) -> Offset
): Offset? {
    var bestT = Double.NaN
    var bestD = Double.POSITIVE_INFINITY
    var bestLo = 0.0
    var bestHi = 0.0
    var bestStep = 0.0

    fun d2(t: Double): Double {
        val p = point(t)
        val dx = (p.x - target.x).toDouble()
        val dy = (p.y - target.y).toDouble()
        return dx * dx + dy * dy
    }

    for ((loF, hiF) in ranges) {
        val lo = loF.toDouble(); val hi = hiF.toDouble()
        if (!(hi >= lo)) continue
        val n = ceil((hi - lo) / stepHint).toInt().coerceIn(1, 600)
        val step = (hi - lo) / n
        for (i in 0..n) {
            val t = lo + i * step
            val d = d2(t)
            if (d < bestD) { bestD = d; bestT = t; bestLo = lo; bestHi = hi; bestStep = step }
        }
    }
    if (bestT.isNaN()) return null

    var lo = max(bestLo, bestT - bestStep)
    var hi = min(bestHi, bestT + bestStep)
    repeat(40) {
        val m1 = lo + (hi - lo) / 3.0
        val m2 = hi - (hi - lo) / 3.0
        if (d2(m1) < d2(m2)) hi = m2 else lo = m1
    }
    val t = (lo + hi) * 0.5
    val res = if (d2(t) <= bestD) point(t) else point(bestT)
    return if (res.x.isFinite() && res.y.isFinite()) res else null
}

internal fun closestOnEllipseRanges(p1: Offset, p2: Offset, p3: Offset, ranges: List<ParamRange>, target: Offset): Offset? {
    val b = ellipseBasisFromDiameters(p1, p2, p3)
    return closestOnParamRanges(ranges, target, stepHint = 0.02) { t ->
        val c = cos(t).toFloat(); val s = sin(t).toFloat()
        b.center + b.uN * (b.a * c) + b.vN * (b.b * s)
    }
}

internal fun closestOnParabolaRanges(vertex: Offset, focus: Offset, ranges: List<ParamRange>, target: Offset): Offset? {
    val b = parabolaBasis(vertex, focus)
    // krok v u úměrný ohniskové vzdálenosti (u je délková souřadnice kolmo k ose)
    val step = (b.p / 20.0).coerceAtLeast(1e-3)
    return closestOnParamRanges(ranges, target, stepHint = step) { u ->
        val uf = u.toFloat()
        b.V + b.ex * (uf * uf / (4f * b.p)) + b.ey * uf
    }
}

internal fun closestOnHyperbolaRanges(basis: HyperbolaBasis, ranges: Map<Int, List<ParamRange>>, target: Offset): Offset? {
    var best: Offset? = null
    var bestD = Float.POSITIVE_INFINITY
    for ((sx, rs) in ranges) {
        if (rs.isEmpty()) continue
        val cand = closestOnParamRanges(rs, target, stepHint = 0.03) { u ->
            val x = (sx * basis.a * kotlin.math.cosh(u)).toFloat()
            val y = (basis.b * kotlin.math.sinh(u)).toFloat()
            basis.center + basis.ex * x + basis.ey * y
        } ?: continue
        val d = (cand - target).getDistanceSquared()
        if (d < bestD) { bestD = d; best = cand }
    }
    return best
}
