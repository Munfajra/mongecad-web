package ui.mongeui.toolbar.rightDescriptionBar

import model.Point3D
import model.classes.Point3DAxo
import model.classes.Point3DBokorys
import model.classes.Point3DNarys
import model.classes.Point3DPudorys
import model.classes.Segment2DAxo
import model.classes.Segment2DBokorys
import model.classes.Segment2DNarys
import model.classes.Segment2DPudorys
import model.classes.SegmentSolid3D
import model.classes.SegmentSolidType
import serialization.commitSnapshot
import state.MongeState
import utils.withSuffixOnce
import utils.replaceAll

/**
 * Přejmenuje sdílené 3D body i jejich lokální názvy ve všech průmětech.
 * Body se mění na místě, takže se nerozpojí reference z hran, stěn ani těles.
 */
fun renamePoint3DVertices(
    state: MongeState,
    pointIds: List<String>,
    labels: List<String>,
    commit: Boolean = true,
): Boolean {
    val cleaned = labels.map(String::trim)
    if (pointIds.size != cleaned.size || pointIds.toSet().size != pointIds.size || cleaned.any(String::isBlank)) {
        return false
    }
    if (pointIds.any { id -> state.sharedPoints3D.none { it.id == id } }) return false

    val labelById = pointIds.zip(cleaned).toMap()
    var changed = false

    fun rename(point: Point3D?) {
        val label = point?.id?.let(labelById::get) ?: return
        if (point.name != label) {
            point.name = label
            changed = true
        }
    }

    fun rename(point: Point3DPudorys) {
        val label = point.parent?.id?.let(labelById::get) ?: return
        rename(point.parent)
        val projectionLabel = label.withSuffixOnce("₁")
        if (point.name != projectionLabel) {
            point.name = projectionLabel
            changed = true
        }
    }

    fun rename(point: Point3DNarys) {
        val label = point.parent?.id?.let(labelById::get) ?: return
        rename(point.parent)
        val projectionLabel = label.withSuffixOnce("₂")
        if (point.name != projectionLabel) {
            point.name = projectionLabel
            changed = true
        }
    }

    fun rename(point: Point3DBokorys) {
        val label = point.parent?.id?.let(labelById::get) ?: return
        rename(point.parent)
        val projectionLabel = label.withSuffixOnce("₃")
        if (point.name != projectionLabel) {
            point.name = projectionLabel
            changed = true
        }
    }

    fun rename(point: Point3DAxo) {
        val label = point.parent?.id?.let(labelById::get) ?: return
        rename(point.parent)
        val projectionLabel = label.withSuffixOnce("ₐ")
        if (point.name != projectionLabel) {
            point.name = projectionLabel
            changed = true
        }
    }

    fun rename(segment: Segment2DPudorys) {
        rename(segment.start); rename(segment.end)
        rename(segment.parent?.start); rename(segment.parent?.end)
    }

    fun rename(segment: Segment2DNarys) {
        rename(segment.start); rename(segment.end)
        rename(segment.parent?.start); rename(segment.parent?.end)
    }

    fun rename(segment: Segment2DBokorys) {
        rename(segment.start); rename(segment.end)
        rename(segment.parent?.start); rename(segment.parent?.end)
    }

    fun rename(segment: Segment2DAxo) {
        rename(segment.start); rename(segment.end)
        rename(segment.parent?.start); rename(segment.parent?.end)
    }

    state.sharedPoints3D.forEach(::rename)
    state.selectedPoints3D.forEach(::rename)
    state.segments3D.forEach { segment -> rename(segment.start); rename(segment.end) }
    state.selectedSegments3D.forEach { segment -> rename(segment.start); rename(segment.end) }

    state.pointsPudorys.forEach(::rename)
    state.pointsNarys.forEach(::rename)
    state.pointsBokorys.forEach(::rename)
    state.pointsAxo.forEach(::rename)
    state.selectedPointsPudorys.forEach(::rename)
    state.selectedPointsNarys.forEach(::rename)
    state.selectedPointsBokorys.forEach(::rename)
    state.selectedPointsAxo.forEach(::rename)

    state.segmentsPudorys.forEach(::rename)
    state.segmentsNarys.forEach(::rename)
    state.segmentsBokorys.forEach(::rename)
    state.segmentsAxo.forEach(::rename)
    state.selectedSegmentsPudorys.forEach { (it as? Segment2DPudorys)?.let(::rename) }
    state.selectedSegmentsNarys.forEach { (it as? Segment2DNarys)?.let(::rename) }
    state.selectedSegmentsBokorys.forEach { (it as? Segment2DBokorys)?.let(::rename) }
    state.selectedSegmentsAxo.forEach(::rename)

    if (changed) {
        state.triggerRedraw++
        if (commit) commitSnapshot(state)
    }
    return changed
}

/**
 * Nastaví všem vrcholům [pointIds] stejný horní index (prázdný = žádný). Stejně jako [renamePoint3DVertices] mění
 * body na místě – sdílený bod, jeho kopie v úsečkách i lokální indexy průmětů.
 */
fun setPoint3DVerticesSuperscript(state: MongeState, pointIds: List<String>, superscript: String, commit: Boolean = true): Boolean {
    val ids = pointIds.toSet()
    val value = superscript.trim().ifEmpty { null }
    var changed = false
    fun update(point: Point3D?) {
        if (point == null || point.id !in ids) return
        if (point.superscript.orEmpty() != value.orEmpty()) {
            point.superscript = value
            changed = true
        }
    }
    state.sharedPoints3D.forEach(::update)
    state.selectedPoints3D.forEach(::update)
    state.segments3D.forEach { update(it.start); update(it.end) }
    state.selectedSegments3D.forEach { update(it.start); update(it.end) }
    state.pointsPudorys.filter { it.parent?.id in ids }.forEach { update(it.parent); it.localSuperscript = value }
    state.pointsNarys.filter { it.parent?.id in ids }.forEach { update(it.parent); it.localSuperscript = value }
    state.pointsBokorys.filter { it.parent?.id in ids }.forEach { update(it.parent); it.localSuperscript = value }
    state.pointsAxo.filter { it.parent?.id in ids }.forEach { update(it.parent); it.localSuperscript = value }
    if (changed) {
        state.triggerRedraw++
        if (commit) commitSnapshot(state)
    }
    return changed
}

fun renamePolygonVertices(state: MongeState, polygonId: String, labels: List<String>): Boolean {
    val polygon = state.polygons3D.firstOrNull { it.id == polygonId } ?: return false
    if (!renamePoint3DVertices(state, polygon.vertexPointIds, labels, commit = false)) return false

    val updated = polygon.copy(name = labels.joinToString("") { it.trim() })
    state.polygons3D.replaceAll { if (it.id == polygonId) updated else it }
    if (state.selectedPolygon?.id == polygonId) state.selectedPolygon = updated
    state.selectedPolygons.replaceAll { if (it.id == polygonId) updated else it }
    commitSnapshot(state)
    return true
}

/** Vrátí vrcholy tělesa v pořadí vhodném pro pojmenování v UI. */
fun orderedSegmentSolidVertexIds(state: MongeState, solid: SegmentSolid3D): List<String> {
    val allIds = solid.vertexPointIds.distinct()
    val base = solid.baseVertexPointIds.distinct().filter { it in allIds }

    val ordered = when (solid.type) {
        SegmentSolidType.JEHLAN -> base + listOfNotNull(solid.apexPointId?.takeIf { it in allIds })
        SegmentSolidType.HRANOL -> {
            val baseSet = base.toSet()
            val solidSegments = state.segments3D.filter { it.id in solid.segmentIds3D }
            val opposite = base.mapNotNull { baseId ->
                solidSegments.firstNotNullOfOrNull { segment ->
                    when {
                        segment.start.id == baseId && segment.end.id in allIds && segment.end.id !in baseSet -> segment.end.id
                        segment.end.id == baseId && segment.start.id in allIds && segment.start.id !in baseSet -> segment.start.id
                        else -> null
                    }
                }
            }
            base + opposite
        }
        SegmentSolidType.MNOHOSTEN -> allIds
    }

    return (ordered + allIds).distinct()
}

fun renameSegmentSolidVertices(state: MongeState, solidId: String, labels: List<String>): Boolean {
    val solid = state.segmentSolids3D.firstOrNull { it.id == solidId } ?: return false
    return renamePoint3DVertices(state, orderedSegmentSolidVertexIds(state, solid), labels)
}
