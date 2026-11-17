package ui.mongeui.toolbar.rightDescriptionBar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import i18n.Text
import i18n.tr
import model.LocalMongeColors
import monge.input.segments.splitVertexLabels
import serialization.SettingsManager
import ui.components.NameParenthesesButton
import utils.NameBracketStyle
import utils.wrappedInBrackets
import state.MongeState
import ui.components.MiniInputField2
import ui.components.MongeInspectorSection

data class VertexLabelEditorItem(
    val id: String,
    val title: String,
    val coordinates: String,
    val currentLabel: String,
    val suggestedLabel: String,
)

/**
 * Společný index všech vrcholů: [upper] / [lower] je aktuální hodnota (prázdná, když se vrcholy liší),
 * null = pole se nezobrazí (dolní index mají jen pomocné body).
 */
data class VertexIndicesEditorState(
    val upper: String?,
    val lower: String?,
    val onApply: (upper: String, lower: String?) -> Unit,
)

/** Společná hodnota indexu všech vrcholů, nebo prázdný řetězec, když se liší. */
fun commonVertexIndex(values: List<String?>): String {
    val cleaned = values.map { it.orEmpty().trim() }
    return cleaned.distinct().singleOrNull().orEmpty()
}

/** Společný editor názvů vrcholů pro rovinné i prostorové objekty (volitelně i se společným indexem). */
@Composable
fun VertexLabelsEditor(
    ownerId: String,
    items: List<VertexLabelEditorItem>,
    state: MongeState,
    ui: UiScale,
    helperText: String,
    onApply: (List<String>) -> Unit,
    indices: VertexIndicesEditorState? = null,
) {
    val colors = LocalMongeColors.current
    val currentLabels = items.map { it.currentLabel.trim() }
    var pendingLabels by remember(ownerId, items.map { it.id }) {
        mutableStateOf(currentLabels.map(::TextFieldValue))
    }
    val currentUpper = indices?.upper.orEmpty()
    val currentLower = indices?.lower.orEmpty()
    var pendingUpper by remember(ownerId) { mutableStateOf(TextFieldValue(currentUpper)) }
    var pendingLower by remember(ownerId) { mutableStateOf(TextFieldValue(currentLower)) }

    LaunchedEffect(ownerId, currentLabels) {
        pendingLabels = currentLabels.map(::TextFieldValue)
    }
    LaunchedEffect(ownerId, currentUpper, currentLower) {
        pendingUpper = TextFieldValue(currentUpper)
        pendingLower = TextFieldValue(currentLower)
    }

    val parsedLabels = pendingLabels.map { splitVertexLabels(it.text.trim()) }
    val labelsValid = pendingLabels.size == items.size && parsedLabels.all { it.size == 1 }
    val pendingNames = parsedLabels.mapNotNull { it.singleOrNull() }
    val namesChanged = labelsValid && pendingNames != currentLabels
    val indicesChanged = indices != null && (
        pendingUpper.text.trim() != currentUpper ||
            (indices.lower != null && pendingLower.text.trim() != currentLower)
        )
    val canApply = namesChanged || indicesChanged

    MongeInspectorSection(tr("Názvy vrcholů ({0})", items.size)) {
        Text(
            text = helperText,
            color = colors.text.copy(alpha = 0.7f),
            fontSize = ui.sp(11f),
        )

        items.forEachIndexed { index, item ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ui.dp(8f)),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        color = colors.text,
                        fontSize = ui.sp(12f),
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = item.coordinates,
                        color = colors.text.copy(alpha = 0.65f),
                        fontSize = ui.sp(11f),
                    )
                }
                MiniInputField2(
                    value = pendingLabels[index],
                    onValueChange = { value ->
                        pendingLabels = pendingLabels.toMutableList().also { it[index] = value }
                    },
                    placeholder = item.suggestedLabel,
                    numericOnly = false,
                    fontSize = ui.sp(14f),
                    width = ui.dp(58f),
                    height = ui.dp(32f),
                    state = state,
                )
            }
        }

        if (indices != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ui.dp(8f)),
            ) {
                Text(
                    text = "Společný horní index:",
                    color = colors.text,
                    fontSize = ui.sp(12f),
                    modifier = Modifier.weight(1f),
                )
                MiniInputField2(
                    value = pendingUpper,
                    onValueChange = { pendingUpper = it },
                    placeholder = "",
                    numericOnly = false,
                    fontSize = ui.sp(14f),
                    width = ui.dp(58f),
                    height = ui.dp(32f),
                    state = state,
                )
            }
            if (indices.lower != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ui.dp(8f)),
                ) {
                    Text(
                        text = "Společný dolní index:",
                        color = colors.text,
                        fontSize = ui.sp(12f),
                        modifier = Modifier.weight(1f),
                    )
                    MiniInputField2(
                        value = pendingLower,
                        onValueChange = { pendingLower = it },
                        placeholder = "",
                        numericOnly = false,
                        fontSize = ui.sp(14f),
                        width = ui.dp(58f),
                        height = ui.dp(32f),
                        state = state,
                    )
                }
            }
        }

        // uzávorkování všech vrcholů najednou (stejné tlačítko jako u názvů pomocných konstrukcí); prázdné pole
        // dostane navržený popisek
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ui.dp(8f)),
        ) {
            Text(
                text = "Závorky vrcholů:",
                color = colors.text,
                fontSize = ui.sp(12f),
                modifier = Modifier.weight(1f),
            )
            NameParenthesesButton(
                name = if (items.isEmpty()) "" else "vrcholy",
                onNameChange = {
                    val style = NameBracketStyle.fromSetting(SettingsManager.current.nameBracketStyle)
                    pendingLabels = pendingLabels.mapIndexed { index, value ->
                        val label = value.text.trim().ifBlank { items[index].suggestedLabel }
                        TextFieldValue(label.wrappedInBrackets(style))
                    }
                },
            )
        }

        if (!labelsValid && pendingLabels.any { it.text.isNotBlank() }) {
            Text(
                text = tr("Každý vrchol musí mít právě jeden popisek, například A, B′, C1 nebo (D)."),
                color = Color(0xFFC62828),
                fontSize = ui.sp(11f),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            ApplySelectionButton(
                ui = ui,
                enabled = canApply,
                onClick = {
                    if (!canApply) return@ApplySelectionButton
                    if (namesChanged) onApply(pendingNames)
                    if (indicesChanged && indices != null) {
                        indices.onApply(
                            pendingUpper.text.trim(),
                            if (indices.lower != null) pendingLower.text.trim() else null
                        )
                    }
                    state.focusRequester.requestFocus()
                },
                text = tr("Použít názvy"),
            )
        }
    }
}

fun suggestedVertexLabel(index: Int): String {
    val base = ('A'.code + index % 26).toChar().toString()
    return base + "′".repeat(index / 26)
}
