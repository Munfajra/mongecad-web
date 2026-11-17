package ui.planeUI.toolbar.rightDescriptionBar

import utils.replaceAll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import i18n.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import draw.mongescreen.labels.clearSelection
import i18n.tr
import model.LineStyle
import model.classes.HelpSegmentNarys
import model.classes.HelpSegmentPudorys
import model.classes.PlanePolygon2D
import monge.input.segments.deletePlanePolygon2D
import monge.input.segments.renamePlanePolygonVertices
import monge.input.segments.splitVertexLabels
import serialization.SettingsManager
import serialization.commitSnapshot
import state.MongeState
import ui.colorpicker.ColorPickerDropdown
import ui.components.MongeDivider
import ui.components.MongeInspectorPropertyRow
import ui.components.MongeInspectorSection
import ui.mongeui.toolbar.SkikoButton
import ui.mongeui.toolbar.rightDescriptionBar.LineStyleSelector
import ui.mongeui.toolbar.rightDescriptionBar.UiScale
import ui.mongeui.toolbar.rightDescriptionBar.VertexLabelEditorItem
import ui.mongeui.toolbar.rightDescriptionBar.VertexLabelsEditor
import ui.mongeui.toolbar.rightDescriptionBar.VertexIndicesEditorState
import ui.mongeui.toolbar.rightDescriptionBar.commonVertexIndex
import ui.mongeui.toolbar.rightDescriptionBar.WidthEditor
import ui.mongeui.toolbar.rightDescriptionBar.pretty
import ui.mongeui.toolbar.rightDescriptionBar.suggestedVertexLabel

@Composable
fun planePolygonEdit(state: MongeState) {
    val selectedPolygon = state.selectedPlanePolygons2D.firstOrNull()

    selectedPolygon?.let { polygon ->
        key(polygon.id) {
            EditablePlanePolygonInfo(
                polygonId = polygon.id,
                state = state,
                onApplyName = { newName ->
                    renamePlanePolygon2D(state, polygon.id, newName)
                },
                onColorChange = { newColor ->
                    recolorPlanePolygon2D(state, polygon.id, newColor)
                },
                onWidthChange = { newWidth ->
                    restylePlanePolygon2DWidth(state, polygon.id, newWidth, commit = false)
                },
                onStyleChange = { newStyle ->
                    restylePlanePolygon2DLineStyle(state, polygon.id, newStyle)
                },
                onDelete = {
                    deletePlanePolygon2D(state, polygon.id)
                    clearSelection(state)
                    commitSnapshot(state)
                    state.triggerRedraw++
                },
                uiScale = SettingsManager.current.UIscale / 75f
            )
        }
    }
}

@Composable
fun EditablePlanePolygonInfo(
    polygonId: String,
    state: MongeState,
    onApplyName: (String) -> Unit,
    onColorChange: (Color) -> Unit,
    onWidthChange: (Float) -> Unit,
    onStyleChange: (LineStyle) -> Unit,
    onDelete: () -> Unit,
    uiScale: Float
) {
    val polygon = state.planePolygons2D.find { it.id == polygonId } ?: return
    val ui = remember(uiScale) { UiScale(uiScale) }
    var pendingColor by remember(polygon.id, polygon.color) {
        mutableStateOf(polygon.color)
    }
    var pendingWidth by remember(polygon.id, polygon.width) {
        mutableStateOf(polygon.width)
    }

    val vertexPoints = polygon.vertexAidPointIds.mapNotNull { id ->
        state.aidPointsLogical.firstOrNull { it.id == id }
    }
    val vertexItems = vertexPoints.mapIndexed { index, point ->
        VertexLabelEditorItem(
            id = point.id,
            title = tr("Vrchol {0}", index + 1),
            // nárysný polygon: logická souřadnice plátna y = −z
            coordinates = "[${(point.x / 10f).pretty()}; ${((if (polygon.narys) -point.y else point.y) / 10f).pretty()}]",
            currentLabel = point.name?.trim().orEmpty(),
            suggestedLabel = suggestedVertexLabel(index),
        )
    }
    val polygonType = when (polygon.n) {
        3 -> tr("Trojúhelník")
        4 -> tr("Čtyřúhelník")
        else -> tr("{0}-úhelník", polygon.n)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(ui.dp(10f)),
        verticalArrangement = Arrangement.spacedBy(ui.dp(8f))
    ) {
        MongeInspectorSection(polygonType) {}

        MongeDivider()

        VertexLabelsEditor(
            ownerId = polygon.id,
            items = vertexItems,
            state = state,
            ui = ui,
            helperText = tr("Každý řádek odpovídá jednomu vrcholu v pořadí po obvodu; souřadnice určují jeho polohu."),
            onApply = { labels -> onApplyName(labels.joinToString("")) },
            // pomocné vrcholy mají horní i dolní index
            indices = VertexIndicesEditorState(
                upper = commonVertexIndex(vertexPoints.map { it.upperSuperscript }),
                lower = commonVertexIndex(vertexPoints.map { it.lowerSuperscript }),
                onApply = { upper, lower -> setPlanePolygonVertexIndices(state, polygon.id, upper, lower.orEmpty()) },
            ),
        )

        MongeDivider()

        MongeInspectorSection("") {
            MongeInspectorPropertyRow("Barva:") {
                ColorPickerDropdown(
                    selectedColor = pendingColor,
                    onColorPreview = { pendingColor = it },
                    onColorConfirm = { color ->
                        pendingColor = color
                        onColorChange(color)
                    }
                )
            }

            MongeDivider()

            MongeInspectorPropertyRow("Šířka:") {
                WidthEditor(
                    value = pendingWidth,
                    onValueChange = {
                        pendingWidth = it
                        onWidthChange(it)
                    },
                    state = state
                )
            }

            MongeDivider()

            MongeInspectorPropertyRow(
                label = "Styl čáry:",
                contentAlign = Alignment.End
            ) {
                LineStyleSelector(
                    current = polygon.style,
                    onStyleChange = onStyleChange
                )
            }
        }

        MongeDivider()

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            SkikoButton(
                width = ui.dp(100f),
                height = ui.dp(38f),
                onClick = onDelete
            ) {
                Text(
                    text = "Smazat",
                    fontSize = ui.sp(13f)
                )
            }
        }
    }
}

/** Názvy vrcholů za sebou ("ABCD"); prázdné, pokud některý vrchol nemá název. */
fun planePolygonVertexLabels(state: MongeState, polygon: PlanePolygon2D): String {
    if (polygon.vertexAidPointIds.isEmpty()) return ""
    val names = polygon.vertexAidPointIds.map { id ->
        state.aidPointsLogical.firstOrNull { it.id == id }?.name?.trim().orEmpty()
    }
    return if (names.all { it.isNotEmpty() }) names.joinToString("") else ""
}

/**
 * Přejmenování mnohoúhelníku přejmenuje i jeho vrcholy: "ABCD" → A, B, C, D v pořadí vrcholů
 * (podporuje i "A'B'C'" a "A1B1C1"). Pokud počet popisků nesedí s počtem vrcholů, vrcholy se nemění.
 */
fun renamePlanePolygon2D(state: MongeState, polygonId: String, newName: String) {
    val current = state.planePolygons2D.find { it.id == polygonId } ?: return
    val cleaned = newName.trim()

    val labels = splitVertexLabels(cleaned)
    val verticesRenamed = labels.isNotEmpty() && renamePlanePolygonVertices(state, polygonId, labels)
    if (!verticesRenamed && cleaned.isNotEmpty() && labels.size != current.n) {
        state.consInfo.value = tr(
            "Počet popisků ({0}) neodpovídá počtu vrcholů ({1}), vrcholy zůstaly beze změny.",
            labels.size, current.n
        )
    }

    // Vrcholy mohly být právě doplněny, vezmi aktuální podobu polygonu.
    val latest = state.planePolygons2D.find { it.id == polygonId } ?: current
    if (!verticesRenamed && latest.name == cleaned) return

    replacePlanePolygon2D(state, latest.copy(name = cleaned))

    state.triggerRedraw++
    commitSnapshot(state)
}

/** Společný horní a dolní index všech vrcholů pomocného mnohoúhelníku (prázdný = žádný). */
fun setPlanePolygonVertexIndices(state: MongeState, polygonId: String, upper: String, lower: String) {
    val polygon = state.planePolygons2D.find { it.id == polygonId } ?: return
    val ids = polygon.vertexAidPointIds.toSet()
    val u = upper.trim().ifEmpty { null }
    val l = lower.trim().ifEmpty { null }
    state.aidPointsLogical.replaceAll { point ->
        if (point.id in ids) point.copy(upperSuperscript = u, lowerSuperscript = l) else point
    }
    state.triggerRedraw++
    commitSnapshot(state)
}

fun recolorPlanePolygon2D(state: MongeState, polygonId: String, newColor: Color) {
    val polygon = state.planePolygons2D.find { it.id == polygonId } ?: return
    if (polygon.color == newColor) return

    replacePlanePolygon2D(state, polygon.copy(color = newColor))

    val segmentIds = polygon.segmentIdsPudorys.toSet()
    val vertexPointIds = polygon.vertexPointIdsPudorys.toSet()
    val aidPointIds = polygon.vertexAidPointIds.toSet()

    state.helpSegmentsPudorys.replaceAll { segment ->
        if (segment.id in segmentIds) segment.copy(localColor = newColor) else segment
    }
    state.helpSegmentsNarys.replaceAll { segment ->
        if (segment.id in segmentIds) segment.copy(localColor = newColor) else segment
    }
    state.selectedSegmentsNarys.replaceAll { segment ->
        if (segment.id in segmentIds) (segment as? HelpSegmentNarys)?.copy(localColor = newColor) ?: segment else segment
    }
    state.selectedSegmentsPudorys.replaceAll { segment ->
        if (segment.id in segmentIds) {
            (segment as? HelpSegmentPudorys)?.copy(localColor = newColor) ?: segment
        } else {
            segment
        }
    }

    state.pointsPudorys.forEach { point ->
        if (point.id in vertexPointIds) point.localColor = newColor
    }
    state.selectedPointsPudorys.forEach { point ->
        if (point.id in vertexPointIds) point.localColor = newColor
    }
    state.aidPointsLogical.forEach { point ->
        if (point.id in aidPointIds) point.color = newColor
    }

    state.triggerRedraw++
    commitSnapshot(state)
}

fun restylePlanePolygon2DWidth(
    state: MongeState,
    polygonId: String,
    newWidth: Float,
    commit: Boolean = true
) {
    val polygon = state.planePolygons2D.find { it.id == polygonId } ?: return
    if (polygon.width == newWidth) return

    replacePlanePolygon2D(state, polygon.copy(width = newWidth))

    val segmentIds = polygon.segmentIdsPudorys.toSet()

    state.helpSegmentsPudorys.replaceAll { segment ->
        if (segment.id in segmentIds) segment.copy(localStrokeWidth = newWidth) else segment
    }
    state.helpSegmentsNarys.replaceAll { segment ->
        if (segment.id in segmentIds) segment.copy(localStrokeWidth = newWidth) else segment
    }
    state.selectedSegmentsNarys.replaceAll { segment ->
        if (segment.id in segmentIds) (segment as? HelpSegmentNarys)?.copy(localStrokeWidth = newWidth) ?: segment else segment
    }
    state.selectedSegmentsPudorys.replaceAll { segment ->
        if (segment.id in segmentIds) {
            (segment as? HelpSegmentPudorys)?.copy(localStrokeWidth = newWidth) ?: segment
        } else {
            segment
        }
    }

    state.triggerRedraw++
    if (commit) commitSnapshot(state)
}

fun restylePlanePolygon2DLineStyle(state: MongeState, polygonId: String, newStyle: LineStyle) {
    val polygon = state.planePolygons2D.find { it.id == polygonId } ?: return
    if (polygon.style == newStyle) return

    replacePlanePolygon2D(state, polygon.copy(style = newStyle))

    val segmentIds = polygon.segmentIdsPudorys.toSet()
    state.helpSegmentsPudorys.replaceAll { segment ->
        if (segment.id in segmentIds) segment.copy(localLineStyle = newStyle) else segment
    }
    state.helpSegmentsNarys.replaceAll { segment ->
        if (segment.id in segmentIds) segment.copy(localLineStyle = newStyle) else segment
    }
    state.selectedSegmentsNarys.replaceAll { segment ->
        if (segment.id in segmentIds) (segment as? HelpSegmentNarys)?.copy(localLineStyle = newStyle) ?: segment else segment
    }
    state.selectedSegmentsPudorys.replaceAll { segment ->
        if (segment.id in segmentIds) {
            (segment as? HelpSegmentPudorys)?.copy(localLineStyle = newStyle) ?: segment
        } else {
            segment
        }
    }

    state.triggerRedraw++
    commitSnapshot(state)
}

private fun replacePlanePolygon2D(state: MongeState, updated: PlanePolygon2D) {
    state.planePolygons2D.replaceAll { if (it.id == updated.id) updated else it }
    state.selectedPlanePolygons2D.replaceAll { if (it.id == updated.id) updated else it }
}
