package draw.mongescreen.labels

import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import monge.input.axo.axoOverlayToScreen
import model.Mongeobjects
import model.ProjectionMode
import model.classes.ConicSection2D
import model.classes.ConicSectionAxo
import model.classes.ConicSectionBokorys
import model.classes.ConicSectionNarys
import model.classes.ConicSectionPudorys
import model.classes.removeAllSubscripts
import monge.input.selection.toggleSelectionBokorysConic
import monge.input.selection.toggleSelectionConic2DFamilyByParentId
import monge.input.selection.toggleSelectionNarysCircle
import monge.input.selection.toggleSelectionNarysConic
import monge.input.selection.toggleSelectionPudorysCircle
import monge.input.selection.toggleSelectionPudorysConic
import serialization.SettingsManager
import state.MongeState
import utils.toScreen
import ui.mongeui.toolbar.setProjectionPhase
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

// ───────────────────────── Kotva labelu na kuželosečce ─────────────────────────

/**
 * Bod ležící na (nedegenerované) kuželosečce a·x² + b·xy + c·y² + d·x + e·y + f = 0,
 * vhodný jako kotva labelu. Elipsa/kružnice: průsečík s polopřímkou ze středu pod 45° (vpravo nahoru),
 * hyperbola: vrchol (nejbližší bod k středu), parabola: vrchol. Degenerované kuželosečky vrací null.
 */
internal fun conicLabelAnchor(a: Float, b: Float, c: Float, d: Float, e: Float, f: Float): Offset? {
    if (listOf(a, b, c, d, e, f).any { !it.isFinite() }) return null
    val half = b / 2f
    val det = a * c - half * half
    val scale = max(abs(a), max(abs(half), abs(c)))
    if (scale < 1e-20f) return null

    if (abs(det) > 1e-5f * scale * scale) {
        // středová kuželosečka
        val x0 = (c * (-d / 2f) - half * (-e / 2f)) / det
        val y0 = (-half * (-d / 2f) + a * (-e / 2f)) / det
        val fc = f + (d * x0 + e * y0) / 2f
        if (abs(fc) < 1e-12f) return null // dvojice přímek

        fun tAt(theta: Double): Float? {
            val ux = cos(theta).toFloat()
            val uy = sin(theta).toFloat()
            val q = a * ux * ux + b * ux * uy + c * uy * uy
            if (abs(q) < 1e-20f) return null
            val t2 = -fc / q
            return if (t2 > 0f) sqrt(t2) else null
        }

        val isEllipse = det > 0f
        if (isEllipse) {
            val theta = kotlin.math.PI / 4.0
            val t = tAt(theta) ?: return null
            return Offset(x0 + t * cos(theta).toFloat(), y0 + t * sin(theta).toFloat())
        }

        // hyperbola: úhel s nejmenší vzdáleností od středu (= vrchol)
        var bestT = Float.POSITIVE_INFINITY
        var bestTheta = 0.0
        var deg = 0
        while (deg < 180) {
            val theta = deg.toDouble() * kotlin.math.PI / 180.0
            val t = tAt(theta)
            if (t != null && t < bestT) {
                bestT = t
                bestTheta = theta
            }
            deg += 2
        }
        if (!bestT.isFinite()) return null
        var ux = cos(bestTheta).toFloat()
        var uy = sin(bestTheta).toFloat()
        if (uy < -1e-6f || (abs(uy) <= 1e-6f && ux < 0f)) { ux = -ux; uy = -uy }
        return Offset(x0 + bestT * ux, y0 + bestT * uy)
    }

    // parabola: osa n je nulový vektor matice M
    val n1x = half; val n1y = -a
    val n2x = c; val n2y = -half
    val (nxRaw, nyRaw) = if (n1x * n1x + n1y * n1y >= n2x * n2x + n2y * n2y) n1x to n1y else n2x to n2y
    val nLen = sqrt(nxRaw * nxRaw + nyRaw * nyRaw)
    if (nLen < 1e-20f) return null
    val nx = nxRaw / nLen
    val ny = nyRaw / nLen
    val mx = -ny
    val my = nx
    val lambda = a * mx * mx + b * mx * my + c * my * my
    val dd = d * nx + e * ny
    val ee = d * mx + e * my
    if (abs(lambda) < 1e-20f || abs(dd) < 1e-12f * max(1f, scale)) return null // dvojice rovnoběžek / přímka
    val t0 = -ee / (2f * lambda)
    val s0 = -(f + lambda * t0 * t0 + ee * t0) / dd
    val p = Offset(s0 * nx + t0 * mx, s0 * ny + t0 * my)
    return if (p.x.isFinite() && p.y.isFinite()) p else null
}

// ───────────────────────── Entries ─────────────────────────

private enum class ConicLabelView { PUDORYS, NARYS, BOKORYS, AXO }

private fun ConicSection2D.rawNameOf(): String = when (this) {
    is ConicSectionPudorys -> rawName
    is ConicSectionNarys -> rawName
    is ConicSectionBokorys -> rawName
    is ConicSectionAxo -> rawName
}

/** Jméno labelu – prázdné jméno = žádný label. */
private fun ConicSection2D.labelName(): String? =
    (parent?.rawName ?: rawNameOf()).trim().takeIf { it.isNotEmpty() }

private fun ConicSection2D.isHelpConic(): Boolean = when (this) {
    is ConicSectionPudorys -> isHelpCircle
    is ConicSectionNarys -> isHelpCircle
    is ConicSectionBokorys -> isHelpCircle
    is ConicSectionAxo -> false
}

private fun ConicSection2D.isDegenerateConic(): Boolean = when (this) {
    is ConicSectionPudorys -> isDegenerate || isLineDegenerate
    is ConicSectionNarys -> isDegenerate || isLineDegenerate
    is ConicSectionBokorys -> isDegenerate || isLineDegenerate
    is ConicSectionAxo -> isDegenerate || isLineDegenerate
}

private fun ConicSection2D.coefficients(): FloatArray = when (this) {
    is ConicSectionPudorys -> floatArrayOf(a, b, c, d, e, f)
    is ConicSectionNarys -> floatArrayOf(a, b, c, d, e, f)
    is ConicSectionBokorys -> floatArrayOf(a, b, c, d, e, f)
    is ConicSectionAxo -> floatArrayOf(a, b, c, d, e, f)
}

/** Kuželosečky patřící ploše (koule apod.) nemají vlastní label – jen samostatné a kuželosečky z [MongeState.conics3D]. */
private fun ConicSection2D.hasOwnLabelParent(state: MongeState): Boolean {
    val pid = parent?.id ?: parentId ?: return true
    return state.conics3D.any { it.id == pid }
}

private fun conicSelect(state: MongeState, conic: ConicSection2D, view: ConicLabelView) {
    if (state.drawobjects != Mongeobjects.NONE) return
    clearSelection(state)
    when (view) {
        ConicLabelView.PUDORYS ->
            if (state.conicsPudorys.any { it.id == conic.id }) toggleSelectionPudorysConic(conic as ConicSectionPudorys, state)
            else toggleSelectionPudorysCircle(conic as ConicSectionPudorys, state)
        ConicLabelView.NARYS ->
            if (state.conicsNarys.any { it.id == conic.id }) toggleSelectionNarysConic(conic as ConicSectionNarys, state)
            else toggleSelectionNarysCircle(conic as ConicSectionNarys, state)
        ConicLabelView.BOKORYS ->
            if (state.conicsBokorys.any { it.id == conic.id }) toggleSelectionBokorysConic(conic as ConicSectionBokorys, state)
            else state.selectedCirclesBokorys.add(conic as ConicSectionBokorys)
        ConicLabelView.AXO -> {
            val pid = conic.parentId ?: conic.parent?.id
            if (pid != null) toggleSelectionConic2DFamilyByParentId(pid, state)
            else state.selectedConicsAxo.add(conic as ConicSectionAxo)
        }
    }
}

private fun conicBeginRename(state: MongeState, conic: ConicSection2D, view: ConicLabelView) {
    if (state.drawobjects != Mongeobjects.NONE) return
    state.inputName = conic.labelName().orEmpty()
    state.isNameConfirmed = false
    state.rename.conicBeingRenamed = conic
    val phase = when (view) {
        ConicLabelView.NARYS -> "narys_start"
        ConicLabelView.BOKORYS -> "bokorys_start"
        else -> "pudorys_start"
    }
    state.rename.conicRenameReturnPhase = phase
    setProjectionPhase("rename_conic", state)
}

private fun conicEntries(
    state: MongeState,
    view: ConicLabelView,
    includeHelp: Boolean,
    projector: (Float, Float) -> Offset
): List<SegmentLabelEntry> {
    val isAxoMode = state.projectionMode == ProjectionMode.AXO
    val source: List<ConicSection2D> = when (view) {
        ConicLabelView.PUDORYS -> (state.conicsPudorys + state.circlesPudorys).distinctBy { it.id }
        ConicLabelView.NARYS -> (state.conicsNarys + state.circlesNarys).distinctBy { it.id }
        ConicLabelView.BOKORYS -> (state.conicsBokorys + state.circlesBokorys).distinctBy { it.id }
        ConicLabelView.AXO -> state.conicsAxo.toList()
    }

    return source.mapNotNull { conic ->
        if (isAxoMode && !conic.showInAxo) return@mapNotNull null
        if (!isAxoMode && view == ConicLabelView.BOKORYS) return@mapNotNull null
        if (!isAxoMode && view == ConicLabelView.AXO) return@mapNotNull null
        if (conic.isHelpConic() && !includeHelp) return@mapNotNull null
        if (conic.isDegenerateConic() || !conic.hasOwnLabelParent(state)) return@mapNotNull null
        val baseName = conic.labelName() ?: return@mapNotNull null
        // Průměty v Mongeově/axonometrickém módu se liší indexem (půdorys ₁, nárys ₂, bokorys ₃);
        // v rovině se index nepoužívá.
        val name = if (state.projectionMode == ProjectionMode.MONGE || isAxoMode) {
            when (view) {
                ConicLabelView.PUDORYS -> baseName.removeAllSubscripts() + "₁"
                ConicLabelView.NARYS -> baseName.removeAllSubscripts() + "₂"
                ConicLabelView.BOKORYS -> baseName.removeAllSubscripts() + "₃"
                ConicLabelView.AXO -> baseName
            }
        } else baseName
        val k = conic.coefficients()
        val anchor = conicLabelAnchor(k[0], k[1], k[2], k[3], k[4], k[5]) ?: return@mapNotNull null

        val logical = when (view) {
            ConicLabelView.PUDORYS -> if (isAxoMode) projector(anchor.x, anchor.y) else anchor
            ConicLabelView.NARYS -> if (isAxoMode) projector(anchor.x, anchor.y) else Offset(anchor.x, -anchor.y)
            ConicLabelView.BOKORYS -> if (isAxoMode) projector(anchor.x, anchor.y) else Offset(anchor.x, -anchor.y)
            ConicLabelView.AXO -> anchor
        }
        SegmentLabelEntry(
            id = conic.id,
            name = name,
            color = conic.color,
            logicalBase = logical,
            userOffsets = state.labelOffsetsConics,
            show3DTag = (conic.parent?.id ?: conic.parentId) != null,
            onTap = { conicSelect(state, conic, view) },
            onDoubleTap = { conicBeginRename(state, conic, view) }
        )
    }
}

// ───────────────────────── Compose (interaktivní hitboxy) ─────────────────────────

@Composable
private fun ConicLabelsView(
    state: MongeState,
    view: ConicLabelView,
    includeHelp: Boolean,
    projector: (Float, Float) -> Offset
) {
    val labelScale = rememberLabelScale(state)
    val basePx = if (view == ConicLabelView.PUDORYS || view == ConicLabelView.AXO) segmentLabelBasePx()
    else narysLikeSegmentLabelBasePx(state)
    val baseScreenOffsetPx = if (SettingsManager.current.scaleLabelsWithCanvas) basePx * labelScale else basePx

    val axoLocal = view == ConicLabelView.AXO
    val basis = state.basis
    if (axoLocal && basis == null) return
    val screenProjector: (Offset) -> Offset = when {
        axoLocal -> { local -> axoOverlayToScreen(local, state, basis!!) }
        state.projectionMode == ProjectionMode.AXO -> screenProjectorForWorkspace(state)
        else -> screenProjectorForOrth(state)
    }

    conicEntries(state, view, includeHelp, projector).forEach { entry ->
        SegmentLabelHitbox(state, entry, "conic-${view.name.lowercase()}", baseScreenOffsetPx, screenProjector, labelScale)
    }
}

@Composable
fun LabelsPudorysConics(
    state: MongeState,
    includeHelp: Boolean = false,
    projector: (Float, Float) -> Offset = { x, y -> Offset(x, y) }
) = ConicLabelsView(state, ConicLabelView.PUDORYS, includeHelp, projector)

@Composable
fun LabelsNarysConics(
    state: MongeState,
    includeHelp: Boolean = false,
    projector: (Float, Float) -> Offset = { x, z -> Offset(x, z) }
) = ConicLabelsView(state, ConicLabelView.NARYS, includeHelp, projector)

@Composable
fun LabelsBokorysConics(
    state: MongeState,
    projector: (Float, Float) -> Offset = { y, z -> Offset(y, z) }
) = ConicLabelsView(state, ConicLabelView.BOKORYS, false, projector)

@Composable
fun LabelsAxoConics(state: MongeState) =
    ConicLabelsView(state, ConicLabelView.AXO, false) { x, y -> Offset(x, y) }

// ───────────────────────── Export do bitmapy (DrawScope) ─────────────────────────

private fun DrawScope.drawConicLabelsExport(
    state: MongeState,
    view: ConicLabelView,
    scale: Float,
    offset: Offset,
    fontPx: Float,
    pxFactor: Float,
    includeHelp: Boolean,
    projector: (Float, Float) -> Offset
) {
    val basis = state.basis
    val axoLocal = view == ConicLabelView.AXO
    if (axoLocal && basis == null) return
    val screenProjector: (Offset) -> Offset = when {
        axoLocal -> { local -> axoOverlayToScreen(local, state, basis!!) }
        state.projectionMode == ProjectionMode.AXO -> { p -> localToScreen(p, scale, offset) }
        else -> { p -> p.toScreen(scale, offset, size.height, state, size.width) }
    }
    val basePx = if (view == ConicLabelView.PUDORYS || view == ConicLabelView.AXO) segmentLabelBasePx()
    else narysLikeSegmentLabelBasePx(state)
    drawSegmentLabelEntries(
        entries = conicEntries(state, view, includeHelp, projector),
        state = state,
        scale = if (axoLocal) state.scale else scale,
        fontPx = fontPx,
        pxFactor = pxFactor,
        basePx = basePx,
        screenProjector = screenProjector
    )
}

fun DrawScope.drawConicPudorysLabelsExport(
    state: MongeState, scale: Float, offset: Offset, fontPx: Float = 14f, pxFactor: Float = 1f,
    includeHelp: Boolean = false, projector: (Float, Float) -> Offset = { x, y -> Offset(x, y) }
) = drawConicLabelsExport(state, ConicLabelView.PUDORYS, scale, offset, fontPx, pxFactor, includeHelp, projector)

fun DrawScope.drawConicNarysLabelsExport(
    state: MongeState, scale: Float, offset: Offset, fontPx: Float = 14f, pxFactor: Float = 1f,
    includeHelp: Boolean = false, projector: (Float, Float) -> Offset = { x, z -> Offset(x, z) }
) = drawConicLabelsExport(state, ConicLabelView.NARYS, scale, offset, fontPx, pxFactor, includeHelp, projector)

fun DrawScope.drawConicBokorysLabelsExport(
    state: MongeState, scale: Float, offset: Offset, fontPx: Float = 14f, pxFactor: Float = 1f,
    projector: (Float, Float) -> Offset = { y, z -> Offset(y, z) }
) = drawConicLabelsExport(state, ConicLabelView.BOKORYS, scale, offset, fontPx, pxFactor, false, projector)

fun DrawScope.drawAxoConicLabels(state: MongeState, fontPx: Float = 14f, pxFactor: Float = 1f) =
    drawConicLabelsExport(state, ConicLabelView.AXO, state.scale, state.canvasOffset, fontPx, pxFactor, false) { x, y -> Offset(x, y) }

// ───────────────────────── Export do PDF ─────────────────────────
