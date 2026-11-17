package monge.input.solids

import androidx.compose.ui.graphics.Color
import model.LineStyle
import model.Point3D
import model.classes.Point3DBokorys
import model.classes.Point3DNarys
import model.classes.Point3DPudorys
import model.classes.Segment2DAxo
import model.classes.Segment2DBokorys
import model.classes.Segment2DNarys
import model.classes.Segment2DPudorys
import utils.withSuffixOnce
import model.classes.Segment3D
import monge.input.planeobjects.conicsections.createSegmentProjectionsFor
import monge.input.segments.addSegment3DAndDetectSolids
import state.MongeState
import utils.allocIndex
import utils.UUID
import kotlin.math.sqrt

internal fun solidEdgeLength(a: Point3D, b: Point3D): Float {
    val dx = b.x - a.x; val dy = b.y - a.y; val dz = b.z - a.z
    return sqrt(dx * dx + dy * dy + dz * dz)
}

// Vytvoří 3D hranu tělesa (a její detekci). V Monge/KOTO doplní i půdorys/nárys,
// v Axu se průměty řeší hromadně přes applyAxoOnlySolidVisibility. Vrací id 3D úsečky.
internal fun addSolidEdge3D(
    state: MongeState,
    a: Point3D,
    b: Point3D,
    buildAxo: Boolean,
    color: Color,
    width: Float,
    style: LineStyle
): String {
    val seg3 = Segment3D(
        id = UUID.randomUUID().toString(),
        start = a, end = b,
        name = "${a.name}${b.name}",
        color = color, strokeWidth = width,
        creationIndex = allocIndex(state)
    )
    if (!buildAxo) {
        createSegmentProjectionsFor(state, seg3, nameBase = seg3.name, style = style, color = color, width = width)
    }
    addSegment3DAndDetectSolids(state, seg3)
    return seg3.id
}

/**
 * Axonometrie: těleso z prostorových úseček musí mít u každé hrany i vrcholu všechny čtyři průměty (axo, půdorys,
 * nárys, bokorys) – jinak nejde v inspektoru zapnout nárys / bokorys a při převodu do MP obrys chybí. Těleso může
 * vzniknout z úseček, které průměty nemají (zadání úlohy, detekce z úseček s jen některými průměty), proto se
 * chybějící průměty doplní hned po detekci. Nově vytvořené průměty jsou v axonometrii skryté (axonometrický se
 * zobrazí); už existující průměty si viditelnost ponechají.
 */
fun ensureAxoSolidProjections(state: MongeState, solid: model.classes.SegmentSolid3D) {
    if (state.projectionMode != model.ProjectionMode.AXO) return
    val basis = state.basis
    val ids = solid.segmentIds3D.toSet()
    fun <T> hidden(item: T, hide: (T) -> Unit): T = item.also(hide)

    state.segments3D.filter { it.id in ids }.forEach { seg3 ->
        val name = seg3.name
        if (state.segmentsPudorys.none { it.parent?.id == seg3.id || (it as? Segment2DPudorys)?.parentId == seg3.id }) {
            val s = ensureSolidPudorys(state, seg3.start).also { it.showInAxo = false; it.showInAxoInitial = false }
            val e = ensureSolidPudorys(state, seg3.end).also { it.showInAxo = false; it.showInAxoInitial = false }
            Segment2DPudorys(
                start = s, end = e, name = name.withSuffixOnce("₁"), parent = seg3, parentId = seg3.id,
                localColor = seg3.color, localLineStyle = seg3.lineStyle, localStrokeWidth = seg3.strokeWidth,
                showInAxoInitial = false, creationIndex = seg3.creationIndex,
            ).also { s.parentSegment = it; e.parentSegment = it; state.segmentsPudorys.add(hidden(it) { x -> x.showInAxo = false }) }
        }
        if (state.segmentsNarys.none { it.parent?.id == seg3.id || (it as? Segment2DNarys)?.parentId == seg3.id }) {
            val s = ensureSolidNarys(state, seg3.start).also { it.showInAxo = false; it.showInAxoInitial = false }
            val e = ensureSolidNarys(state, seg3.end).also { it.showInAxo = false; it.showInAxoInitial = false }
            Segment2DNarys(
                start = s, end = e, name = name.withSuffixOnce("₂"), parent = seg3, parentId = seg3.id,
                localColor = seg3.color, localLineStyle = seg3.lineStyle, localStrokeWidth = seg3.strokeWidth,
                showInAxoInitial = false, creationIndex = seg3.creationIndex,
            ).also { s.parentSegment = it; e.parentSegment = it; state.segmentsNarys.add(hidden(it) { x -> x.showInAxo = false }) }
        }
        if (state.segmentsBokorys.none { it.parent?.id == seg3.id || (it as? Segment2DBokorys)?.parentId == seg3.id }) {
            val s = ensureSolidBokorys(state, seg3.start).also { it.showInAxo = false; it.showInAxoInitial = false }
            val e = ensureSolidBokorys(state, seg3.end).also { it.showInAxo = false; it.showInAxoInitial = false }
            Segment2DBokorys(
                start = s, end = e, name = name.withSuffixOnce("₃"), parent = seg3, parentId = seg3.id,
                localColor = seg3.color, localLineStyle = seg3.lineStyle, localStrokeWidth = seg3.strokeWidth,
                showInAxoInitial = false, creationIndex = seg3.creationIndex,
            ).also { s.parentSegment = it; e.parentSegment = it; state.segmentsBokorys.add(hidden(it) { x -> x.showInAxo = false }) }
        }
        if (state.segmentsAxo.none { it.parent?.id == seg3.id || it.parentId == seg3.id } && basis != null) {
            val s = ensureSolidAxo(state, seg3.start, basis)
            val e = ensureSolidAxo(state, seg3.end, basis)
            Segment2DAxo(
                start = s, end = e, name = name.withSuffixOnce("ₐ"), parent = seg3, parentId = seg3.id,
                localColor = seg3.color, localLineStyle = seg3.lineStyle, localStrokeWidth = seg3.strokeWidth,
                creationIndex = seg3.creationIndex,
            ).also { s.parentSegment = it; e.parentSegment = it; state.segmentsAxo.add(it) }
        }
    }

    // Vrcholy (sdílené pojmenované body): chybějící průměty jako běžné body, v axonometrii skryté.
    solid.vertexPointIds.distinct().mapNotNull { id -> state.sharedPoints3D.firstOrNull { it.id == id } }.forEach { p ->
        if (state.pointsNarys.none { it.parent?.id == p.id }) {
            state.pointsNarys.add(
                Point3DNarys(p.x, p.z, name = p.name.withSuffixOnce("₂"), parent = p, showInAxoInitial = false, creationIndex = allocIndex(state))
                    .also { it.showInAxo = false }
            )
        }
        if (state.pointsBokorys.none { it.parent?.id == p.id }) {
            state.pointsBokorys.add(
                Point3DBokorys(p.y, p.z, name = p.name.withSuffixOnce("₃"), parent = p, showInAxoInitial = false, creationIndex = allocIndex(state))
                    .also { it.showInAxo = false }
            )
        }
        if (state.pointsPudorys.none { it.parent?.id == p.id }) {
            state.pointsPudorys.add(
                Point3DPudorys(p.x, p.y, name = p.name.withSuffixOnce("₁"), parent = p, showInAxoInitial = false, creationIndex = allocIndex(state))
                    .also { it.showInAxo = false }
            )
        }
    }
}
