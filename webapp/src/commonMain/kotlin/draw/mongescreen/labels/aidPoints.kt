package draw.mongescreen.labels

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import model.Mongeobjects
import serialization.SettingsManager
import serialization.SettingsManager.activeLabelSizePx
import monge.input.selection.toggleSelectionAidPoint
import state.MongeState
import ui.mongeui.toolbar.setProjectionPhase
import utils.toScreen

@Composable
fun LabelsAidPoints(state: MongeState) {
    val scale = rememberLabelScale(state)

    val baseScreenOffsetPx =
        pointLabelBaseScreenOffsetPx(scale)

    val plan = aidLabelPlan(state)

    state.aidPointsLogical.forEach { pt ->
        val name = pt.name?.trim().orEmpty()
        if (name.isBlank()) return@forEach

        // Sloučené popisky: body na stejném místě („A=B“) nebo na místě průmětu bodu (popisek převzal ten bod).
        if (pt.id in plan.skipIds) return@forEach
        val mergedParts = plan.mergedParts[pt.id]
        if (mergedParts != null) {
            val memberIds = plan.membersOf[pt.id].orEmpty()
            MergedLabelHitbox(
                state = state,
                key = "aid-merged:${pt.id}",
                parts = mergedParts,
                logicalBase = Offset(pt.x, pt.y),
                baseScreenOffsetPx = baseScreenOffsetPx,
                scale = scale,
                getUserLogical = { state.labelOffsetsAidPoints[pt.id] ?: Offset.Zero },
                setUserLogical = { state.labelOffsetsAidPoints[pt.id] = it },
                onTap = {
                    if (state.drawobjects == Mongeobjects.NONE) {
                        if (!state.isShiftPressed) state.selectedAidPointIds.clear()
                        state.selectedAidPointIds.addAll(memberIds)
                    }
                },
                entries = aidPickEntries(state, memberIds)
            )
            return@forEach
        }

        val s = if (SettingsManager.current.scaleLabelsWithCanvas) scale else 1f
        val baseFontPx = SettingsManager.current.activeLabelSizePx * 0.7f * s
        val part = pt.labelPart()
        val labelKey = "${part.base}^${part.superscript}|${part.subscript}|${part.afterIndices}"
        val metrics = remember(labelKey, baseFontPx, s) {
            measureRichLabelMetrics(
                parts = listOf(part),
                baseFontPx = baseFontPx,
                supDyFactor = 0.30f,
                subDyFactor = 0.60f,
                supGapPx = 2f * s
            )
        }

        val pad = 4f * s
        val hitSize = Size(metrics.width + 2 * pad, (metrics.bottom - metrics.top) + 2 * pad)

        val logicalBase = Offset(pt.x, pt.y)
        val userLogical = state.labelOffsetsAidPoints[pt.id] ?: Offset.Zero

        // baseline-left anchor pro BASE text
        val baselineAnchor =
            (logicalBase + userLogical).toScreen(
                scale = state.scale,
                offset = state.canvasOffset,
                canvasHeight = state.canvasHeight,
                state = state,
                canvasWidth = state.canvasWidth
            ) + baseScreenOffsetPx
// ✅ bbox je relativně k baselineAnchor (0,0 = baseline-left)
        val hitTopLeft = baselineAnchor + Offset(0f, metrics.top) - Offset(pad, pad)

// ✅ shift do DraggableLabelHitbox = kde leží BASE baseline vůči hitbox top-left
        val textShiftFromHitboxPx = baselineAnchor - hitTopLeft

        DraggableLabelHitbox(
            key = pt.id,
            finalScreen = hitTopLeft,
            textShiftFromHitboxPx = textShiftFromHitboxPx,
            baseScreenOffsetPx = baseScreenOffsetPx,
            logicalBase = logicalBase,
            getUserLogical = { state.labelOffsetsAidPoints[pt.id] ?: Offset.Zero },
            setUserLogical = { state.labelOffsetsAidPoints[pt.id] = it },
            state = state,
            hitboxSizePx = hitSize,

            onTap = {
                if (state.drawobjects == Mongeobjects.NONE) {
                    if (state.isShiftPressed) toggleSelectionAidPoint(pt, state)
                    else {
                        state.selectedAidPointIds.clear()
                        state.selectedAidPointIds.add(pt.id)
                    }
                }
            },

            onDoubleTap = {
                if (state.drawobjects == Mongeobjects.NONE) {
                    val live = state.aidPointsLogical.firstOrNull { it.id == pt.id } ?: return@DraggableLabelHitbox
                    val n = live.name ?: return@DraggableLabelHitbox

                    state.inputName = n
                    state.rename.pointBeingRenamed = null
                    state.pendingAidPoint = live
                    state.isNameConfirmed = false
                    setProjectionPhase("rename_aid", state)
                    state.inputSuperscript = live.upperSuperscript.emptyIfNullText()
                    state.inputLowerSuperscript = live.lowerSuperscript.emptyIfNullText()
                }
            }
        )
    }
}
fun DrawScope.drawAidPointLabelsExport(
    state: MongeState,
    scale: Float,
    offset: Offset,
    fontPx: Float = 20f,
    pxFactor: Float = 1f,
    show: Boolean
) {
    if (!show) return

    val labelScale = exportLabelScale(state, scale, pxFactor)

    val baseScreenOffsetPx = pointLabelBaseScreenOffsetPx(labelScale, pxFactor)

    val baseFont = fontPx * labelScale
    val canvasHeight = size.height
    val canvasWidth  = size.width
    val plan = aidLabelPlan(state)

    for (pt in state.aidPointsLogical) {
        val name = pt.name?.trim().orEmpty()
        if (name.isBlank()) continue
        if (pt.id in plan.skipIds) continue
        val mergedParts = plan.mergedParts[pt.id]
        if (mergedParts != null) {
            val mergedPos = (Offset(pt.x, pt.y) + (state.labelOffsetsAidPoints[pt.id] ?: Offset.Zero)).toScreen(
                scale = scale,
                offset = offset,
                canvasHeight = canvasHeight,
                state = state,
                canvasWidth = canvasWidth
            ) + baseScreenOffsetPx
            drawRichLabel(parts = mergedParts, anchor = mergedPos, color = pt.color, baseFontPx = baseFont)
            continue
        }

        val logicalBase = Offset(pt.x, pt.y)
        val userLogical = state.labelOffsetsAidPoints[pt.id] ?: Offset.Zero
        val logical = logicalBase + userLogical

        val pos = logical.toScreen(
            scale = scale,
            offset = offset,
            canvasHeight = canvasHeight,
            state = state,
            canvasWidth = canvasWidth
        ) + baseScreenOffsetPx

        drawRichLabel(
            parts = listOf(pt.labelPart()),
            anchor = pos,
            color = pt.color,
            baseFontPx = baseFont,
            supScale = 0.60f,
            supDyFactor = 0.60f,
            subDyFactor = 0.50f,
            supGapPx = 2f * labelScale
        )
    }
}
