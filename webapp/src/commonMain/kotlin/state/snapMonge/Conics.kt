package state.snapMonge


import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import draw.mongescreen.objects.toModelPlaneEquation
import draw.mongescreen.conicarcs.HyperbolaBasis
import draw.mongescreen.conicarcs.hyperbolaBasisFrom
import draw.mongescreen.conicarcs.planeEquationFromConic3D
import draw.mongescreen.conicarcs.projectParabolaAndParam
import draw.mongescreen.conicarcs.projectToHyperbola
import model.*
import model.classes.ConicSection2D
import model.classes.ConicSectionBokorys
import model.classes.ConicSectionNarys
import model.classes.ConicSectionPudorys
import monge.input.ConicArcs.single.ellipseBasisFromDiameters
import monge.input.ConicArcs.single.ellipseParamAndProjection
import monge.input.axo.AxoRenderBasis
import monge.input.planeobjects.conicsections.conicCenter2D
import monge.input.planeobjects.conicsections.extremeEnds2D
import monge.input.planeobjects.conicsections.liftXYtoPlane
import monge.input.planeobjects.conicsections.liftXZtoPlane
import state.MongeState
import utils.dot
import utils.getLogicalCursor
import utils.normalize
import utils.toScreen
import kotlin.math.abs
import kotlin.math.absoluteValue
import kotlin.math.max
import kotlin.math.sqrt

/**
 * Nejbližší bod obou větví hyperboly k bodu [p] (ve stejných souřadnicích jako [basis]).
 * Hrubé vzorkování parametru u ∈ [-uMax, uMax] + lokální zjemnění (ternární hledání),
 * takže nezávisí na počátečním odhadu Newtonovy metody (ta u výstředných hyperbol občas
 * skončila v jiném kritickém bodě a snap pak „nefungoval“ na velké části křivky).
 */
internal fun closestPointOnHyperbola(basis: HyperbolaBasis, p: Offset, uMax: Float = 6f): Offset? {
    val (c, ex, ey, a, b) = basis
    if (!(a > 1e-7f) || !(b > 1e-7f) || !p.x.isFinite() || !p.y.isFinite()) return null
    val r = p - c
    val qx = r.dot(ex).toDouble()
    val qy = r.dot(ey).toDouble()
    val ad = a.toDouble()
    val bd = b.toDouble()

    fun d2(u: Double, sX: Int): Double {
        val dx = sX * ad * kotlin.math.cosh(u) - qx
        val dy = bd * kotlin.math.sinh(u) - qy
        return dx * dx + dy * dy
    }

    val steps = 240
    val du = 2.0 * uMax / steps
    var bestU = 0.0
    var bestS = 1
    var bestD = Double.POSITIVE_INFINITY
    for (sX in intArrayOf(1, -1)) {
        for (i in 0..steps) {
            val u = -uMax + i * du
            val d = d2(u, sX)
            if (d < bestD) { bestD = d; bestU = u; bestS = sX }
        }
    }

    var lo = (bestU - du).coerceAtLeast(-uMax.toDouble())
    var hi = (bestU + du).coerceAtMost(uMax.toDouble())
    repeat(40) {
        val m1 = lo + (hi - lo) / 3.0
        val m2 = hi - (hi - lo) / 3.0
        if (d2(m1, bestS) < d2(m2, bestS)) hi = m2 else lo = m1
    }
    val u = (lo + hi) * 0.5
    val x = (bestS * ad * kotlin.math.cosh(u)).toFloat()
    val y = (bd * kotlin.math.sinh(u)).toFloat()
    val on = c + ex * x + ey * y
    return if (on.x.isFinite() && on.y.isFinite()) on else null
}

data class SnapResult(
    val conic: ConicSection2D, // Každý nárys je spojován s výsledkem.
    val bestCandidatePoint: Offset, // Nejlepší nalezený bod (Offset) v narysou/display souřadnicích.
    val distanceToCursor: Float  // Vzdálenost z tohoto bodu do kurzoru.
)

fun snapConicNarys (state: MongeState,
                    logicalCursor: Offset,
                    axoBasis: AxoRenderBasis? = null
                    ): SnapResult? {
    val isMonge = state.projectionMode != ProjectionMode.AXO
    val screenCursor = state.cursorPosition
    val results = mutableListOf<SnapResult>()
    for (conic in state.conicsNarys) {
        if (!isMonge && !conic.showInAxo) continue

        fun narysPointToScreen(pDisp: Offset): Offset {
            return if (isMonge) {
                pDisp.toScreen(
                    state.scale,
                    state.canvasOffset,
                    state.canvasHeight,
                    state,
                    state.canvasWidth
                )
            } else {
                val basis = axoBasis ?: state.basis ?: return Offset.Zero

                // pDisp = nárysový display bod: (x, -z)
                val x = pDisp.x
                val z = -pDisp.y

                val axoLocal =
                    basis.origin +
                            basis.ex * x +
                            basis.ez * z

                axoLocal * state.scale + state.canvasOffset
            }
        }
        fun toUserLogicalViaGetLogical(pDisp: Offset): Offset {
            // 1) pDisp (logical) -> screen
            val sp = pDisp.toScreen(
                state.scale,
                state.canvasOffset,
                state.canvasHeight,
                state,
                state.canvasWidth
            )
            if (isMonge)
            // 2) screen -> user-logical (STEJNĚ jako pro kurzor)
            {
                return getLogicalCursor(
                    snapped = null,
                    cursor = sp,
                    canvasOffset = state.canvasOffset,
                    scale = state.scale,
                    canvasWidth = state.canvasWidth,
                    canvasHeight = state.canvasHeight,
                    flipX = (state.xAxisDirection == XAxisDirection.POSITIVE_LEFT),
                    flipY = (state.yAxisDirectionPlane == YAxisDirectionPlane.POSITIVE_UP)
                )
            }
            else {
                return pDisp
            }
        }
        fun distanceToCursorScreen(p: Offset): Float {
            val screen = narysPointToScreen(p)
            return (screen - screenCursor).getDistance()
        }

        val hyperInput = state.hyperbolaInputsNarys[conic.id]
        if (hyperInput != null) {
            // ⬇️ Degenerovaný NÁRYS: snap na raye/přímku (žádné vzorkování hyperboly)
            if (conic.isDegenerate) {
                fun toNarysScreen(pDisp: Offset) =
                    pDisp.toScreen(
                        state.scale,
                        state.canvasOffset,
                        state.canvasHeight,
                        state,
                        state.canvasWidth
                    )

                val conic3D = conic.parent ?: continue
                val eq = toModelPlaneEquation(planeEquationFromConic3D(conic3D))

                // Stejná konstrukce jako při kreslení: nárys je uložen jako display (x, -z).
                val nrm = Offset3D(eq.a, eq.b, eq.c).normalize()
                var u3 = nrm.cross(Offset3D(0f, 1f, 0f))
                val l3 = sqrt(u3.x * u3.x + u3.y * u3.y + u3.z * u3.z)
                u3 = if (l3 < 1e-9f) Offset3D(1f, 0f, 0f) else Offset3D(u3.x / l3, u3.y / l3, u3.z / l3)

                val uXY = run {
                    val v = Offset(u3.x, u3.y)
                    val l = sqrt(v.x * v.x + v.y * v.y).coerceAtLeast(1e-12f)
                    Offset(v.x / l, v.y / l)
                }
                val uDisp = run {
                    val v =Offset(u3.x, -u3.z)
                    val l = sqrt(v.x * v.x + v.y * v.y).coerceAtLeast(1e-12f)
                    Offset(v.x / l, v.y / l)
                }

                val pud = state.conicsPudorys.find { it.parent === conic.parent }
                val coeffsP = pud?.let { ConicCoeffs(it.a, it.b, it.c, it.d, it.e, it.f) }
                val cXY = coeffsP?.let { conicCenter2D(it) } ?: Offset.Zero
                val vertexXY = pud?.let { state.hyperbolaInputsPudorys[it.id]?.vertex } ?: cXY
                val sBranch = if ((vertexXY - cXY).dot(uXY) >= 0f) 1f else -1f

                fun toDispFromXY(pXY: Offset): Offset {
                    val p3d = liftXYtoPlane(pXY.x, pXY.y, eq)

                    return Offset(p3d.x, -p3d.z)
                }

                fun snapLine(origin: Offset, dir: Offset): Pair<Offset, Float>? {
                    val unit = dir.normalize()
                    val candidate = origin + unit * ((logicalCursor - origin).dot(unit))
                    val screen = toNarysScreen(candidate)
                    val dist = distanceToCursorScreen(screen)
                    return if (
                        abs(screen.x - screenCursor.x) <= state.snapThreshold &&
                        abs(screen.y - screenCursor.y) <= state.snapThreshold &&
                        dist <= state.snapThreshold
                    ) candidate to dist else null
                }

                fun snapRay(origin: Offset, dir: Offset): Pair<Offset, Float>? {
                    val unit = dir.normalize()
                    val tau = max(0f, (logicalCursor - origin).dot(unit))
                    val candidate = origin + unit * tau
                    val screen = toNarysScreen(candidate)
                    val dist = distanceToCursorScreen(screen)
                    return if (
                        abs(screen.x - screenCursor.x) <= state.snapThreshold &&
                        abs(screen.y - screenCursor.y) <= state.snapThreshold &&
                        dist <= state.snapThreshold
                    ) candidate to dist else null
                }

                val endsXY = coeffsP?.let { extremeEnds2D(it, uXY) }
                if (pud == null || endsXY == null) {
                    val origin = if (pud != null) {
                        toDispFromXY(cXY)
                    } else {
                        val kN = ConicCoeffs(conic.a, conic.b, conic.c, conic.d, conic.e, conic.f)
                        val centerNat = conicCenter2D(kN) ?: Offset.Zero
                         Offset(centerNat.x, -centerNat.y)
                    }
                    snapLine(origin, uDisp)?.let { (point, dist) ->
                        results += SnapResult(conic,point,dist)
                    }
                    continue
                }

                val (pPlusXY, pMinusXY) = endsXY
                val oPlus = toDispFromXY(pPlusXY)
                val oMinus = toDispFromXY(pMinusXY)
                val sPlus = if ((pPlusXY - cXY).dot(uXY) >= 0f) 1f else -1f
                val endA = if (sPlus == sBranch) oPlus else oMinus
                val endB = if (sPlus == sBranch) oMinus else oPlus

                listOfNotNull(
                    snapRay(endA, uDisp * sBranch),
                    snapRay(endB, -uDisp * sBranch)
                ).minByOrNull { it.second }?.let { (point, dist) ->
                    results +=  SnapResult(conic,point,dist)
                }
                continue
            }

            // Nárysová hyperbola je uložená v nativních souřadnicích (x, z); kreslí se s flipem (x, -z).
            // Stejná báze jako při kreslení (hyperbolaBasisFrom), jinak snap neleží na vykreslené křivce.
            val center = computeIntersection(
                Offset(hyperInput.line1.point.x, hyperInput.line1.point.z),
                Offset(hyperInput.line1.direction.x, hyperInput.line1.direction.y),
                Offset(hyperInput.line2.point.x, hyperInput.line2.point.z),
                Offset(hyperInput.line2.direction.x, hyperInput.line2.direction.y)
            ) ?: continue

            val basis = hyperbolaBasisFrom(
                center, hyperInput.vertex, hyperInput.line1.direction.normalize(), hyperInput.axis
            )
            val cursorNat = Offset(logicalCursor.x, -logicalCursor.y)
            // jen vykreslené části (conicArc ∩ viditelnost)
            val candNat = (if (state.snapOnlyDrawnConicParts()) closestOnHyperbolaRanges(basis, state.drawnHyperbolaRanges(conic.id, basis), cursorNat)
                           else closestPointOnHyperbola(basis, cursorNat)) ?: continue
            val candDisp = Offset(candNat.x, -candNat.y)
            val dist = distanceToCursorScreen(candDisp)
            if (dist <= state.snapThreshold) {
                results += SnapResult(conic, candDisp, dist)
            }

            continue
        }

        val input = state.conicInputPointsNarys[conic.id] ?: continue
        val (p1, p2, p3) = input

        if (p1 == Offset.Unspecified || p2 == Offset.Unspecified) continue

        if (p3 != Offset.Unspecified) {
            val input = state.conicInputPointsNarys[conic.id] ?: continue
            val (rawP1, rawP2, rawP3) = input

            val p1 = rawP1
            val p2 = rawP2
            val p3 = rawP3
            val degenerateClosest = closestPointOnDegenerateEllipse(p1, p2, p3, logicalCursor)
            if (conic.isDegenerate || degenerateClosest != null) {
                val closestDisp = degenerateClosest ?: continue
                val dist = distanceToCursorScreen(closestDisp)

                if (dist <= state.snapThreshold) {
                    results += SnapResult(conic,closestDisp,dist)
                }
                continue
            }
            // 🔄 Elipsa– parametrický průběh
            val rawCenter = Offset((p1.x + p2.x) / 2f, (p1.y + p2.y) / 2f)
            val rawU = (p2 - p1) / 2f
            val rawA = rawU.getDistance()
            if (rawA < 1e-6f) continue

            val rawMirrorP3 = Offset(2 * rawCenter.x - p3.x, 2 * rawCenter.y - p3.y)
            val rawV = (p3 - rawMirrorP3) / 2f
            val rawB = rawV.getDistance()
            if (rawB < 1e-6f) {
                val closestDisp = closestPointOnDegenerateEllipse(p1, p2, p3, logicalCursor)
                if (closestDisp != null) {
                    val dist = distanceToCursorScreen(closestDisp)
                    if (dist <= state.snapThreshold) {
                        results +=  SnapResult(conic,closestDisp,dist)

                    }
                }
                continue
            }
            val basis = ellipseBasisFromDiameters(p1, p2, p3)
            val drawnRanges = if (state.snapOnlyDrawnConicParts()) state.drawnEllipseRanges(conic.id, p1, p2, p3) else null
            val pt = if (drawnRanges == null) ellipseParamAndProjection(basis, logicalCursor).second
                     else closestOnEllipseRanges(p1, p2, p3, drawnRanges, logicalCursor) ?: continue

            val distScreen = distanceToCursorScreen(pt)

            if (distScreen <= state.snapThreshold) {
                results += SnapResult(conic, pt, distScreen)
            }

        } else {
            val (rawVertex, rawFocus, _) = input

            val vertex = rawVertex
            val focus = rawFocus

            val maxSnapDist = state.snapThreshold / state.scale

            val isDeg = conic.isDegenerate

            if (isDeg) {
                var dir = conic.degenerateDir
                    ?: (focus - vertex)

                val L = dir.getDistance()
                dir = if (L < 1e-6f) Offset(1f, 0f) else dir / L

                val hint = focus - vertex
                if (hint.getDistance() > 1e-6f && hint.dot(dir) < 0f) {
                    dir = -dir
                }

                val isLine = conic.isLineDegenerate

                val cursorNat =Offset(logicalCursor.x, -logicalCursor.y)


                val vx = cursorNat.x - vertex.x
                val vy = cursorNat.y - vertex.y

                var t = vx * dir.x + vy * dir.y

                if (!isLine && t < 0f) {
                    t = 0f
                }

                val closestNat = vertex + dir * t

                val closestDisp =   Offset(closestNat.x, -closestNat.y)


                val dist = distanceToCursorScreen(closestDisp)

                if (dist <= state.snapThreshold) {
                    results += SnapResult(conic, closestDisp, dist)
                }

                continue
            }
            // ▼ NENÍ degenerace → přesná projekce kurzoru na parabolu v native nárysu (x,z)
            val axis = focus - vertex
            val p = axis.getDistance()
            if (p < 1e-6f) continue

            val cursorNat = Offset(logicalCursor.x, -logicalCursor.y)

            val drawnRanges = if (state.snapOnlyDrawnConicParts()) state.drawnParabolaRanges(conic.id, vertex, focus) else null
            val bestNat = if (drawnRanges == null) projectParabolaAndParam(vertex, focus, cursorNat).second
                          else closestOnParabolaRanges(vertex, focus, drawnRanges, cursorNat) ?: continue

            val bestDisp = if (isMonge) {
                Offset(bestNat.x, -bestNat.y)
            } else {
                Offset(bestNat.x, bestNat.y)
            }

            val bestDist = distanceToCursorScreen(bestDisp)

            if (bestDist <= state.snapThreshold) {
                results += SnapResult(conic, bestDisp, bestDist)
            }
        }

    }
    val bestresult = results.minByOrNull { it.distanceToCursor }

    state.snappedConicNarys = bestresult?.conic as? ConicSectionNarys

    return bestresult
}
fun snapConicPudorys (state: MongeState,
                      logicalCursor: Offset,
                      axoBasis: AxoRenderBasis? = null
): SnapResult?{
    val screenCursor = state.cursorPosition
    val isMonge = state.projectionMode != ProjectionMode.AXO
    val results = mutableListOf<SnapResult>()
    for (conic in state.conicsPudorys) {
        if (!isMonge && !conic.showInAxo) continue

        fun pudorysPointToScreen(pDisp: Offset): Offset {
            return if (isMonge) {
                pDisp.toScreen(
                    state.scale,
                    state.canvasOffset,
                    state.canvasHeight,
                    state,
                    state.canvasWidth
                )
            } else {
                val basis = axoBasis ?: state.basis ?: return Offset.Zero

                val x = pDisp.x
                val y = pDisp.y

                val axoLocal =
                    basis.origin +
                            basis.ex * x +
                            basis.ey * y

                axoLocal * state.scale + state.canvasOffset
            }
        }
        fun distanceToCursorScreen(p: Offset): Float {
            return (pudorysPointToScreen(p) - screenCursor).getDistance()
        }

        fun distanceSqToCursorScreen(p: Offset): Float {
            val d = pudorysPointToScreen(p) - screenCursor
            return d.x * d.x + d.y * d.y
        }

        // Nejprve máme k dispozici `conic`
        val hyperInput = state.hyperbolaInputsPudorys[conic.id]
        if (hyperInput != null) {
            val sc = state.cursorPosition                   // screen kurzor
            val thr = state.snapThreshold                   // práh v pixelech
            val thrSq = thr * thr
            val txScale = state.scale
            val txOffset = state.canvasOffset
            val txH = state.canvasHeight

// Rychlý screen-box kolem kurzoru (± threshold)
            val screenBox = Rect(
                sc.x - thr, sc.y - thr,
                sc.x + thr, sc.y + thr
            )

            fun toScreen(p: Offset): Offset =
                pudorysPointToScreen(p)

            fun inScreenBox(p: Offset): Boolean {
                val sp = toScreen(p)
                return screenBox.contains(sp)
            }

            fun distSqScreen(p: Offset): Float {
                val sp = toScreen(p)
                val dx = sp.x - sc.x
                val dy = sp.y - sc.y
                return dx * dx + dy * dy
            }

            // Předfiltr pro segment [p1, p2]:
            fun segCloseToCursor(p1: Offset, p2: Offset): Boolean {
                val s1 = toScreen(p1)
                val s2 = toScreen(p2)
                val left = minOf(s1.x, s2.x) - thr
                val right = maxOf(s1.x, s2.x) + thr
                val top = minOf(s1.y, s2.y) - thr
                val bottom = maxOf(s1.y, s2.y) + thr
                val segBox = Rect(left, top, right, bottom)
                return segBox.overlaps(screenBox)
            }

            val logicalCursorRaw = logicalCursor


            if (conic.isDegenerate) {
                val conic3D = conic.parent ?: continue
                val eq = toModelPlaneEquation(planeEquationFromConic3D(conic3D))

                // směr degenerované přímky v XY: uXY = (n × e_z) |_XY
                val n = Offset3D(eq.a, eq.b, eq.c).normalize()
                var u3 = n.cross(Offset3D(0f, 0f, 1f))
                val l3 = sqrt(u3.x * u3.x + u3.y * u3.y + u3.z * u3.z).coerceAtLeast(1e-12f)
                u3 = Offset3D(u3.x / l3, u3.y / l3, u3.z / l3)
                val uXY = run {
                    val v = Offset(u3.x, u3.y)
                    val L = sqrt(v.x * v.x + v.y * v.y).coerceAtLeast(1e-12f)
                    Offset(v.x / L, v.y / L)
                }

                // potřebujeme konce "gap" z nedegradovaného nárysu
                val narys = state.conicsNarys.find { it.parent === conic.parent }
                val (E1, E2) = if (narys != null) {
                    val kN = ConicCoeffs(narys.a, narys.b, narys.c, narys.d, narys.e, narys.f)
                    val eXZ = run {
                        val v = Offset(u3.x, u3.z);
                        val L = sqrt(v.x * v.x + v.y * v.y).coerceAtLeast(1e-12f); Offset(v.x / L, v.y / L)
                    }
                    val ends = extremeEnds2D(kN, eXZ)
                    fun toXY(pXZ: Offset): Offset {
                        val P3 = liftXZtoPlane(pXZ.x, pXZ.y, eq); return Offset(P3.x, P3.y)
                    }
                    if (ends != null) {
                        val (pPlus, pMinus) = ends
                        toXY(pPlus) to toXY(pMinus)
                    } else {
                        // dvojnásobná přímka: střed z P a konce splynou
                        val kP = ConicCoeffs(conic.a, conic.b, conic.c, conic.d, conic.e, conic.f)
                        val C = conicCenter2D(kP) ?: Offset.Zero
                        C to C
                    }
                } else {
                    // fallback: C ± g uXY (g z vrcholu v P)
                    val kP = ConicCoeffs(conic.a, conic.b, conic.c, conic.d, conic.e, conic.f)
                    val C = conicCenter2D(kP) ?: Offset.Zero
                    val v1 = hyperInput.vertex
                    val g = abs((v1 - C).dot(uXY))
                    (C + uXY * g) to (C - uXY * g)
                }

                // snap na dvě polopřímky: R1: E1 + τ u1 , R2: E2 + τ u2, τ ≥ 0
                fun snapOnRay(E: Offset, dir: Offset): Offset {
                    val tau = kotlin.math.max(0f, (logicalCursorRaw - E).dot(dir))
                    return E + dir * tau
                }

                val isLine = (E1 - E2).getDistance() < 1e-6f

                if (isLine) {
                    val tau = (logicalCursorRaw - E1).dot(uXY)
                    val cand = E1 + uXY * tau

                    // levný filtr + porovnání čtverců vzdáleností
                    if (inScreenBox(cand)) {
                        val d2 = distSqScreen(cand)
                        if (d2 <= thrSq) {
                            results += SnapResult(conic,cand,kotlin.math.sqrt(d2))
                        }
                    }
                    continue
                }
                // směr obou polopřímek musí mířit "ven" (od středu)
                val CforDir = (E1 + E2) * 0.5f
                val u1 = if ((E1 - CforDir).dot(uXY) >= 0f) uXY else -uXY
                val u2 = if ((E2 - CforDir).dot(uXY) >= 0f) uXY else -uXY
                val cand1 = snapOnRay(E1, u1) // s logicalCursorRaw uvnitř
                val cand2 = snapOnRay(E2, u2)

                var best = cand1
                var bestD2 = Float.POSITIVE_INFINITY

                if (inScreenBox(cand1)) {
                    bestD2 = distSqScreen(cand1)
                }
                if (inScreenBox(cand2)) {
                    val d2 = distSqScreen(cand2)
                    if (d2 < bestD2) {
                        bestD2 = d2
                        best = cand2
                    }
                }

                if (bestD2 <= thrSq) {
                    results += SnapResult(conic,best,kotlin.math.sqrt(bestD2))
                }
                continue
            }
            val center = computeIntersection(
                Offset(hyperInput.line1.point.x, hyperInput.line1.point.y),
                Offset(hyperInput.line1.direction.x, hyperInput.line1.direction.y),
                Offset(hyperInput.line2.point.x, hyperInput.line2.point.y),
                Offset(hyperInput.line2.direction.x, hyperInput.line2.direction.y)
            ) ?: continue // přeskoč, pokud se asymptoty neprotínají

            // Stejná báze jako při kreslení (hyperbolaBasisFrom)
            val basis = hyperbolaBasisFrom(
                center, hyperInput.vertex, hyperInput.line1.direction.normalize(), hyperInput.axis
            )
            // jen vykreslené části (conicArc ∩ viditelnost)
            val cand = if (state.snapOnlyDrawnConicParts()) closestOnHyperbolaRanges(basis, state.drawnHyperbolaRanges(conic.id, basis), logicalCursorRaw)
                       else closestPointOnHyperbola(basis, logicalCursorRaw)
            if (cand != null && inScreenBox(cand)) {
                val d2 = distSqScreen(cand)
                if (d2 <= thrSq) {
                    results += SnapResult(conic, cand, kotlin.math.sqrt(d2))
                }
            }


            continue // přeskoč další části elipsy/paraboly
        }

        val input = state.conicInputPointsPudorys[conic.id] ?: continue
        val (p1, p2, p3) = input

        if (p3 != Offset.Unspecified) {
            val degenerateClosest = closestPointOnDegenerateEllipse(p1, p2, p3, logicalCursor)
            if (conic.isDegenerate || degenerateClosest != null) {
                val closest = degenerateClosest ?: continue
                val dist = distanceToCursorScreen(closest)
                if (dist <= state.snapThreshold) {
                    results += SnapResult(conic,closest,dist)
                }
                continue
            }
            // Parametrický průběh – elipsa
            val center = Offset((p1.x + p2.x) / 2f, (p1.y + p2.y) / 2f)

            val u = (p2 - p1) / 2f
            val a = u.getDistance()
            if (a < 1e-6f) continue

            val mirrorP3 = Offset(2 * center.x - p3.x, 2 * center.y - p3.y)
            val v = (p3 - mirrorP3) / 2f
            val b = v.getDistance()
            if (b < 1e-6f) {
                val closest = closestPointOnDegenerateEllipse(p1, p2, p3, logicalCursor)
                if (closest != null) {
                    val dist = distanceToCursorScreen(closest)
                    if (dist <= state.snapThreshold) {
                        results += SnapResult(conic,closest,dist)
                    }
                }
                continue
            }

            // --- screen-space pomocné proměnné (jednou na začátku bloku) ---
            val sc = state.cursorPosition
            val thr = state.snapThreshold
            val thrSq = thr * thr
            val screenBox = Rect(sc.x - thr, sc.y - thr, sc.x + thr, sc.y + thr)

            fun toScreen(p: Offset): Offset =
                pudorysPointToScreen(p)
            fun inScreenBox(p: Offset): Boolean {
                val sp = toScreen(p)
                return screenBox.contains(sp)
            }

            fun distSqScreen(p: Offset): Float {
                val sp = toScreen(p)
                val dx = sp.x - sc.x
                val dy = sp.y - sc.y
                return dx * dx + dy * dy
            }
            // ---------------------------------------------------------------

            val basis = ellipseBasisFromDiameters(p1, p2, p3)
            val drawnRanges = if (state.snapOnlyDrawnConicParts()) state.drawnEllipseRanges(conic.id, p1, p2, p3) else null
            val pt = if (drawnRanges == null) ellipseParamAndProjection(basis, logicalCursor).second
                     else closestOnEllipseRanges(p1, p2, p3, drawnRanges, logicalCursor) ?: continue
            if (inScreenBox(pt)) {
                val d2 = distSqScreen(pt)
                if (d2 <= thrSq) {
                    val dist = kotlin.math.sqrt(d2)
                    results += SnapResult(conic,pt,dist)
                }
            }
        } else {
            val (rawVertex, rawFocus, _) = input

// XY → bez invertace Y
            var origin = Offset(rawVertex.x, rawVertex.y)  // p1
            val focus = Offset(rawFocus.x, rawFocus.y)   // p2 (jen „hint“ směru)

            val cursor = logicalCursor


// Degenerace?
            val isDeg = conic.isDegenerate
            if (isDeg) {
                // pokud zvlášť ukládáš origin, preferuj ho:
                origin = p1

                // směr: uložený → fallback z (focus-origin) → poslední záchrana (1,0)
                var dir = conic.degenerateDir ?: (focus - origin)
                val l = dir.getDistance()
                dir = if (l < 1e-6f) Offset(1f, 0f) else dir / l

                // přímka vs. polopřímka
                val isLine = conic.isLineDegenerate

                // zarovnej orientaci podle (focus - origin), ať „neukazuje zpět“
                val hint = focus - origin
                if (hint.getDistance() > 1e-6f && (hint.x * dir.x + hint.y * dir.y) < 0f) {
                    dir = Offset(-dir.x, -dir.y)
                }

                // projekce kurzoru na přímku/polopřímku
                val vx = cursor.x - origin.x
                val vy = cursor.y - origin.y
                var t = vx * dir.x + vy * dir.y   // (cursor-origin)·dir
                if (!isLine && t < 0f) t = 0f

                val closest = origin + dir * t
                val dist = distanceToCursorScreen(closest)

                if (dist <= state.snapThreshold) {
                    results += SnapResult(conic, closest, dist)
                }
                continue
            }

// ▼ NENÍ degenerace → přesná projekce kurzoru na parabolu
            val vertex = origin            // pro čitelnost
            val axis = focus - vertex
            val p = axis.getDistance()
            if (p < 1e-6f) continue

            val drawnRanges = if (state.snapOnlyDrawnConicParts()) state.drawnParabolaRanges(conic.id, vertex, focus) else null
            val bestPt = if (drawnRanges == null) projectParabolaAndParam(vertex, focus, cursor).second
                         else closestOnParabolaRanges(vertex, focus, drawnRanges, cursor) ?: continue
            val bestDist = distanceToCursorScreen(bestPt)

            if (bestDist <= state.snapThreshold) {
                results += SnapResult(conic, bestPt, bestDist)
            }

        }
    }
    val bestresult = results.minByOrNull { it.distanceToCursor }

    state.snappedConicPudorys = bestresult?.conic as? ConicSectionPudorys

    return bestresult

}

fun snapConicBokorys(
    state: MongeState,
    logicalCursor: Offset,
    axoBasis: AxoRenderBasis? = null
): SnapResult? {
    val screenCursor = state.cursorPosition
    val isMonge = state.projectionMode != ProjectionMode.AXO
    val results = mutableListOf<SnapResult>()

    for (conic in state.conicsBokorys) {
        if (!isMonge && !conic.showInAxo) continue

        fun bokorysPointToScreen(p: Offset): Offset {
            return if (isMonge) {
                p.toScreen(
                    state.scale,
                    state.canvasOffset,
                    state.canvasHeight,
                    state,
                    state.canvasWidth
                )
            } else {
                val basis = axoBasis ?: state.basis ?: return Offset.Zero
                (basis.origin + basis.ey * p.x + basis.ez * p.y) * state.scale + state.canvasOffset
            }
        }

        fun distanceToCursorScreen(p: Offset): Float {
            return (bokorysPointToScreen(p) - screenCursor).getDistance()
        }

        val hyperInput = state.hyperbolaInputsBokorys[conic.id]
        if (hyperInput != null) {
            val center = computeIntersection(
                Offset(hyperInput.line1.point.y, hyperInput.line1.point.z),
                Offset(hyperInput.line1.direction.x, hyperInput.line1.direction.y),
                Offset(hyperInput.line2.point.y, hyperInput.line2.point.z),
                Offset(hyperInput.line2.direction.x, hyperInput.line2.direction.y)
            ) ?: continue

            val axisRaw = hyperInput.axis.normalize()
            val finalAxis = if ((hyperInput.vertex - center).dot(axisRaw) < 0f) -axisRaw else axisRaw
            val otherDir = Offset(-finalAxis.y, finalAxis.x)

            if (conic.isDegenerate) {
                var dir = conic.degenerateDir ?: finalAxis
                val len = dir.getDistance()
                dir = if (len < 1e-6f) Offset(1f, 0f) else dir / len

                val isLine = conic.isLineDegenerate
                val vx = logicalCursor.x - hyperInput.vertex.x
                val vy = logicalCursor.y - hyperInput.vertex.y
                var t = vx * dir.x + vy * dir.y
                if (!isLine && t < 0f) t = 0f

                val closest = hyperInput.vertex + dir * t
                val dist = distanceToCursorScreen(closest)
                if (dist <= state.snapThreshold) {
                    results += SnapResult(conic, closest, dist)
                }
                continue
            }

            val basis = hyperbolaBasisFrom(
                center, hyperInput.vertex, hyperInput.line1.direction.normalize(), hyperInput.axis
            )
            val candidate = closestPointOnHyperbola(basis, logicalCursor)
            if (candidate != null) {
                val dist = distanceToCursorScreen(candidate)
                if (dist <= state.snapThreshold) {
                    results += SnapResult(conic, candidate, dist)
                }
            }
            continue
        }

        val input = state.conicInputPointsBokorys[conic.id] ?: continue
        val (p1, p2, p3) = input

        if (p1 == Offset.Unspecified || p2 == Offset.Unspecified) continue

        if (p3 != Offset.Unspecified) {
            val degenerateClosest = closestPointOnDegenerateEllipse(p1, p2, p3, logicalCursor)
            if (conic.isDegenerate || degenerateClosest != null) {
                val closest = degenerateClosest ?: continue
                val dist = distanceToCursorScreen(closest)
                if (dist <= state.snapThreshold) {
                    results += SnapResult(conic, closest, dist)
                }
                continue
            }

            val basis = ellipseBasisFromDiameters(p1, p2, p3)
            val (_, projected) = ellipseParamAndProjection(basis, logicalCursor)
            val dist = distanceToCursorScreen(projected)
            if (dist <= state.snapThreshold) {
                results += SnapResult(conic, projected, dist)
            }
        } else {
            val vertex = p1
            val focus = p2

            if (conic.isDegenerate) {
                var dir = conic.degenerateDir ?: (focus - vertex)
                val len = dir.getDistance()
                dir = if (len < 1e-6f) Offset(1f, 0f) else dir / len

                val hint = focus - vertex
                if (hint.getDistance() > 1e-6f && hint.dot(dir) < 0f) {
                    dir = -dir
                }

                var t = (logicalCursor - vertex).dot(dir)
                if (!conic.isLineDegenerate && t < 0f) t = 0f

                val closest = vertex + dir * t
                val dist = distanceToCursorScreen(closest)
                if (dist <= state.snapThreshold) {
                    results += SnapResult(conic, closest, dist)
                }
                continue
            }

            if ((focus - vertex).getDistance() < 1e-6f) continue
            val (_, bestPt) = projectParabolaAndParam(vertex, focus, logicalCursor)
            val dist = distanceToCursorScreen(bestPt)
            if (dist <= state.snapThreshold) {
                results += SnapResult(conic, bestPt, dist)
            }
        }
    }

    val bestResult = results.minByOrNull { it.distanceToCursor }
    state.snappedConicBokorys = bestResult?.conic as? ConicSectionBokorys
    return bestResult
}
