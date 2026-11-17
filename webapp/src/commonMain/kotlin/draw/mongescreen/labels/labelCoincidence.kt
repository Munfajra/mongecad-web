package draw.mongescreen.labels

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import i18n.Text
import model.LocalMongeColors
import model.Mongeobjects
import model.ProjectionMode
import model.classes.AidPointLogical
import model.classes.HelpLineNarys
import model.classes.HelpLinePudorys
import serialization.SettingsManager
import serialization.SettingsManager.activeLabelSizePx
import state.MongeState
import ui.mongeui.toolbar.setProjectionPhase
import utils.toScreen
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * Křížové slučování popisků pomocných objektů (aid body, pomocné přímky) s ostatními objekty.
 *
 * Objekty, které leží na stejném místě (body) nebo se překrývají (přímky), dostanou jediný popisek
 * „A=B“ místo textů přes sebe:
 *  - pomocné objekty mezi sebou → jeden sloučený popisek u nejstaršího z nich,
 *  - pomocný objekt na místě průmětu bodu / skutečné přímky → jeho popisek se připojí k popisku
 *    „hostitele“ (průmět bodu, přímka) a vlastní popisek pomocného objektu se nekreslí.
 *
 * V axonometrii se pomocné objekty nekreslí, proto se tam nic neslučuje.
 */
internal class LabelPlan(
    /** Id objektů, jejichž vlastní popisek se nekreslí (sloučené do jiného). */
    val skipIds: Set<String>,
    /** Id vedoucího objektu skupiny → sloučené části popisku (jen skupiny o více objektech). */
    val mergedParts: Map<String, List<RichLabelPart>>,
    /** Id vedoucího objektu → id všech členů skupiny (včetně vedoucího). */
    val membersOf: Map<String, List<String>>,
    /** Klíč pozice/nosiče hostitele → části popisku, které se k hostiteli přidají. */
    val hostedParts: Map<String, List<RichLabelPart>>,
    /** Klíč pozice/nosiče hostitele → id objektů, které se k hostiteli přidaly (pro nabídku s výběrem). */
    val hostedIds: Map<String, List<String>>
) {
    companion object {
        val EMPTY = LabelPlan(emptySet(), emptyMap(), emptyMap(), emptyMap(), emptyMap())
    }
}

internal fun logicalPositionKey(offset: Offset): String =
    "${(offset.x * 100f).roundToInt()}:${(offset.y * 100f).roundToInt()}"

private fun List<RichLabelPart>.distinctParts(): List<RichLabelPart> =
    distinctBy { "${it.base}\u0000${it.superscript}|${it.subscript}|${it.afterIndices}" }

internal fun <T> planLabels(
    items: List<T>,
    id: (T) -> String,
    key: (T) -> String,
    order: (T) -> Long,
    part: (T) -> RichLabelPart,
    hostKeys: Set<String>
): LabelPlan {
    val skip = mutableSetOf<String>()
    val merged = mutableMapOf<String, List<RichLabelPart>>()
    val members = mutableMapOf<String, List<String>>()
    val hosted = mutableMapOf<String, List<RichLabelPart>>()
    val hostedIds = mutableMapOf<String, List<String>>()

    items.groupBy(key).forEach { (groupKey, group) ->
        val sorted = group.sortedBy(order)
        val parts = sorted.map(part).distinctParts()
        if (groupKey in hostKeys) {
            sorted.forEach { skip += id(it) }
            hosted[groupKey] = parts
            hostedIds[groupKey] = sorted.map(id)
        } else if (sorted.size > 1) {
            val leader = id(sorted.first())
            sorted.drop(1).forEach { skip += id(it) }
            merged[leader] = parts
            members[leader] = sorted.map(id)
        }
    }
    return LabelPlan(skip, merged, members, hosted, hostedIds)
}

// ───────────────────────── Aid body ─────────────────────────

private fun AidPointLogical.hasLabel(): Boolean = !name?.trim().isNullOrEmpty()

internal fun AidPointLogical.labelPart(): RichLabelPart =
    helperLabelPart(name, upperSuperscript, lowerSuperscript)

/** Pozice (logické souřadnice) všech popisků bodů – průmět do půdorysu i nárysu. */
private fun pointHostKeys(state: MongeState): Set<String> =
    pudorysPointHostKeys(state) + narysPointHostKeys(state)

internal fun aidLabelPlan(state: MongeState): LabelPlan {
    if (state.projectionMode == ProjectionMode.AXO) return LabelPlan.EMPTY
    val items = state.aidPointsLogical.filter { it.id != "origin" && it.hasLabel() }
    if (items.isEmpty()) return LabelPlan.EMPTY
    return planLabels(
        items = items,
        id = { it.id },
        key = { logicalPositionKey(Offset(it.x, it.y)) },
        order = { it.creationIndex },
        part = { it.labelPart() },
        hostKeys = pointHostKeys(state)
    )
}

/** Části popisku pomocných bodů ležících přesně v místě [logical] (pro hostitelský popisek bodu). */
internal fun aidPartsAt(state: MongeState, includeHelpers: Boolean, logical: Offset): List<RichLabelPart> {
    if (!includeHelpers || state.projectionMode == ProjectionMode.AXO) return emptyList()
    return aidLabelPlan(state).hostedParts[logicalPositionKey(logical)].orEmpty()
}

// ───────────────────────── Pomocné přímky ─────────────────────────

private const val HELP_DIR_BUCKET = 0.03f
private const val HELP_POS_BUCKET = 0.20f

private fun helpBucket(v: Float, step: Float): Float = (v / step).roundToInt() * step

/** Stejný vzorec jako nosič skutečných přímek v `linePudorys.kt` / `lineNarys.kt` (mimo axonometrii). */
internal fun helpLineCarrierKey(point: Offset, direction: Offset): String {
    val len = hypot(direction.x, direction.y).takeIf { it > 1e-5f }
        ?: return "deg:${helpBucket(point.x, HELP_POS_BUCKET)}:${helpBucket(point.y, HELP_POS_BUCKET)}"
    var ux = direction.x / len
    var uy = direction.y / len
    if (ux < 0f || (ux == 0f && uy < 0f)) {
        ux = -ux
        uy = -uy
    }
    val c = -uy * point.x + ux * point.y
    return "${helpBucket(ux, HELP_DIR_BUCKET)}:${helpBucket(uy, HELP_DIR_BUCKET)}:${helpBucket(c, HELP_POS_BUCKET)}"
}

private fun HelpLinePudorys.labelledForMerge(): Boolean =
    id != "axisX" && id != "axisY" && !name?.trim().isNullOrEmpty()

private fun HelpLineNarys.labelledForMerge(): Boolean =
    id != "axisZ" && !name?.trim().isNullOrEmpty()

internal fun HelpLinePudorys.labelPart() =
    helperLabelPart(name, localSuperscript, lowerSuperscript)

internal fun HelpLineNarys.labelPart() =
    helperLabelPart(name, localSuperscript, lowerSuperscript)

internal fun helpLinePudorysCarrierKey(line: HelpLinePudorys): String =
    helpLineCarrierKey(Offset(line.point.x, line.point.y), line.direction)

internal fun helpLineNarysCarrierKey(line: HelpLineNarys): String =
    helpLineCarrierKey(Offset(line.point.x, -line.point.z), Offset(line.direction.x, -line.direction.y))

internal fun helpLinePudorysPlan(state: MongeState): LabelPlan {
    if (state.projectionMode == ProjectionMode.AXO) return LabelPlan.EMPTY
    val items = state.helpLinePudorys.filter { it.labelledForMerge() }
    if (items.isEmpty()) return LabelPlan.EMPTY
    return planLabels(
        items = items,
        id = { it.id },
        key = ::helpLinePudorysCarrierKey,
        order = { it.creationIndex },
        part = { it.labelPart() },
        hostKeys = pudorysLineHostKeys(state)
    )
}

internal fun helpLineNarysPlan(state: MongeState): LabelPlan {
    if (state.projectionMode != ProjectionMode.MONGE) return LabelPlan.EMPTY
    val items = state.helpLineNarys.filter { it.labelledForMerge() }
    if (items.isEmpty()) return LabelPlan.EMPTY
    return planLabels(
        items = items,
        id = { it.id },
        key = ::helpLineNarysCarrierKey,
        order = { it.creationIndex },
        part = { it.labelPart() },
        hostKeys = narysLineHostKeys(state)
    )
}

// ───────────────────────── Nabídka s výběrem ─────────────────────────

/** Jedna položka nabídky „který z objektů na sobě“. */
internal class PickEntry(val text: String, val action: () -> Unit)

internal fun RichLabelPart.plainText(): String = base + superscript + subscript + afterIndices

internal fun startAidPointRename(state: MongeState, id: String) {
    val live = state.aidPointsLogical.firstOrNull { it.id == id } ?: return
    val n = live.name ?: return
    state.inputName = n
    state.rename.pointBeingRenamed = null
    state.pendingAidPoint = live
    state.isNameConfirmed = false
    setProjectionPhase("rename_aid", state)
    state.inputSuperscript = live.upperSuperscript.emptyIfNullText()
    state.inputLowerSuperscript = live.lowerSuperscript.emptyIfNullText()
}

internal fun startHelpLinePudorysRename(state: MongeState, id: String) {
    val live = state.helpLinePudorys.firstOrNull { it.id == id } ?: return
    state.inputName = live.name ?: ""
    state.isNameConfirmed = false
    setProjectionPhase("rename_helpline_pudorys", state)
    state.rename.helplineBeingRenamedPudorys = live
}

internal fun startHelpLineNarysRename(state: MongeState, id: String) {
    val live = state.helpLineNarys.firstOrNull { it.id == id } ?: return
    state.inputName = live.name?.removeSuffix("₂") ?: ""
    state.isNameConfirmed = false
    setProjectionPhase("rename_helpline_narys", state)
    state.rename.helplineBeingRenamedNarys = live
}

internal fun aidPickEntries(state: MongeState, ids: List<String>): List<PickEntry> =
    ids.mapNotNull { id ->
        state.aidPointsLogical.firstOrNull { it.id == id }
            ?.let { PickEntry(it.labelPart().plainText()) { startAidPointRename(state, id) } }
    }

internal fun helpPudorysPickEntries(state: MongeState, ids: List<String>): List<PickEntry> =
    ids.mapNotNull { id ->
        state.helpLinePudorys.firstOrNull { it.id == id }
            ?.let { PickEntry(it.labelPart().plainText()) { startHelpLinePudorysRename(state, id) } }
    }

internal fun helpNarysPickEntries(state: MongeState, ids: List<String>): List<PickEntry> =
    ids.mapNotNull { id ->
        state.helpLineNarys.firstOrNull { it.id == id }
            ?.let { PickEntry(it.labelPart().plainText()) { startHelpLineNarysRename(state, id) } }
    }

@Composable
internal fun LabelPickerPopup(anchor: Offset, entries: List<PickEntry>, onDismiss: () -> Unit) {
    Popup(
        offset = IntOffset(anchor.x.toInt(), anchor.y.toInt()),
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true)
    ) {
        Column(
            modifier = Modifier
                .background(LocalMongeColors.current.background.copy(alpha = 0.96f), RoundedCornerShape(4.dp))
                .border(1.dp, LocalMongeColors.current.base, RoundedCornerShape(4.dp))
                .padding(vertical = 4.dp)
        ) {
            entries.forEach { entry ->
                Text(
                    text = entry.text,
                    color = LocalMongeColors.current.text,
                    modifier = Modifier
                        .clickable {
                            onDismiss()
                            entry.action()
                        }
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }
    }
}

// ───────────────────────── Kreslení sloučeného popisku ─────────────────────────

/**
 * Přetahovatelný hitbox sloučeného popisku („A=B“). Text se kreslí v canvasu; tady je jen oblast
 * pro výběr / tažení / dvojklik, vypočtená ze stejných metrik jako u popisků bodů.
 * Dvojklik při více objektech otevře nabídku, který z nich přejmenovat.
 */
@Composable
internal fun MergedLabelHitbox(
    state: MongeState,
    key: Any,
    parts: List<RichLabelPart>,
    logicalBase: Offset,
    baseScreenOffsetPx: Offset,
    scale: Float,
    getUserLogical: () -> Offset,
    setUserLogical: (Offset) -> Unit,
    onTap: () -> Unit,
    entries: List<PickEntry>
) {
    var pickerOpen by remember(key, entries.size) { mutableStateOf(false) }
    val s = if (SettingsManager.current.scaleLabelsWithCanvas) scale else 1f
    val fontPx = SettingsManager.current.activeLabelSizePx * 0.7f * s
    val labelKey = parts.joinToString("|") { "${it.base}^${it.superscript}|${it.subscript}|${it.afterIndices}" }
    val metrics = remember(labelKey, fontPx) { measureRichLabelMetrics(parts, fontPx) }

    val pad = 4f * s
    val hitSize = Size(metrics.width + 2 * pad, (metrics.bottom - metrics.top) + 2 * pad)
    val baselineAnchor = (logicalBase + getUserLogical()).toScreen(
        scale = state.scale,
        offset = state.canvasOffset,
        canvasHeight = state.canvasHeight,
        state = state,
        canvasWidth = state.canvasWidth
    ) + baseScreenOffsetPx
    val hitTopLeft = Offset(baselineAnchor.x, baselineAnchor.y + metrics.top) - Offset(pad, pad)

    DraggableLabelHitbox(
        key = key,
        finalScreen = hitTopLeft,
        textShiftFromHitboxPx = Offset(pad, pad - metrics.top),
        baseScreenOffsetPx = baseScreenOffsetPx,
        logicalBase = logicalBase,
        getUserLogical = getUserLogical,
        setUserLogical = setUserLogical,
        state = state,
        labelScaleForUi = scale,
        hitboxSizePx = hitSize,
        onTap = onTap,
        onDoubleTap = {
            if (state.drawobjects == Mongeobjects.NONE) {
                if (entries.size == 1) entries.first().action() else if (entries.size > 1) pickerOpen = true
            }
        }
    )

    if (pickerOpen) {
        LabelPickerPopup(
            anchor = hitTopLeft + Offset(0f, hitSize.height + 4f),
            entries = entries,
            onDismiss = { pickerOpen = false }
        )
    }
}
