package ui.mongeui.toolbar.rightDescriptionBar

import ui.components.MiniInputField2
import ui.components.NameParenthesesButton
import androidx.compose.ui.text.TextRange
import ui.components.SpecialSymbolDropdown
import ui.components.SymbolPickerButton
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import i18n.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import model.LocalMongeColors
import model.darker
import state.MongeState
import ui.mongeui.toolbar.SkikoButton

@Stable
class UiScale(private val s: Float) {
    fun dp(v: Float): Dp = (v * s).dp
    fun sp(v: Float): TextUnit = (v * s).sp
}
@Composable
fun LabeledRow(
    label: String,
    ui: UiScale = UiScale(1f),
    labelWidth: Dp = ui.dp(88f),

    modifier: Modifier = Modifier,

    contentAlign: Alignment.Horizontal = Alignment.End,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalMongeColors.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = ui.dp(4f)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = colors.text.copy(alpha = 0.85f),
            fontSize = ui.sp(13f),
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(labelWidth)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = ui.dp(8f)),
            horizontalAlignment = contentAlign
        ) {
            content()
        }
    }
}

@Composable
fun SimpleNameEditor(
    label: String,
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    canApply: Boolean,
    onApply: () -> Unit,
    state: MongeState,
    ui: UiScale,
    enabled: Boolean = true,
    inputWidth: Dp = ui.dp(90f),
    onGreekSymbol: ((String) -> Unit)? = null,
    /** Zobrazí vedle „Použít“ tlačítko pro obalení názvu závorkami (např. sklopené úsečky). */
    showParenthesesButton: Boolean = false
) {
    val applyAndReturnFocus: () -> Unit = {
        onApply()
        state.focusRequester.requestFocus()
    }

    LabeledRow(
        label = label,
        ui = ui,
        contentAlign = Alignment.End
    ) {
        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier.onPreviewKeyEvent { e ->
                if (
                    e.type == KeyEventType.KeyDown &&
                    (e.key == Key.Enter || e.key == Key.NumPadEnter)
                ) {
                    applyAndReturnFocus()
                    true
                } else false
            }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ui.dp(5f))
            ) {
                MiniInputField2(
                    value = value,
                    onValueChange = onValueChange,
                    placeholder = "Název",
                    numericOnly = false,
                    fontSize = ui.sp(16f),
                    width = inputWidth,
                    height = ui.dp(34f),
                    enabled = enabled,
                    state = state
                )

                if (onGreekSymbol != null) {
                    SymbolPickerButton(
                        scale = ui.dp(1f).value,
                        enabled = enabled,
                        onSymbol = onGreekSymbol
                    )
                }
            }

            Spacer(Modifier.height(ui.dp(7f)))

            if (showParenthesesButton) {
                Row(horizontalArrangement = Arrangement.spacedBy(ui.dp(6f))) {
                    NameParenthesesButton(
                        name = value.text,
                        onNameChange = { wrapped ->
                            onValueChange(TextFieldValue(wrapped, TextRange(wrapped.length)))
                        },
                        enabled = enabled,
                        ui = ui.dp(1f).value,
                        width = ui.dp(105f),
                        height = ui.dp(32f)
                    )
                    ApplySelectionButton(
                        ui = ui,
                        enabled = enabled && canApply,
                        onClick = applyAndReturnFocus
                    )
                }
            } else {
                ApplySelectionButton(
                    ui = ui,
                    enabled = enabled && canApply,
                    onClick = applyAndReturnFocus
                )
            }
        }
    }
}

@Composable
fun ApplySelectionButton(
    ui: UiScale,
    enabled: Boolean,
    onClick: () -> Unit,
    text: String = "Použít"
) {
    val colors = LocalMongeColors.current

    SkikoButton(
        width = ui.dp(110f),
        height = ui.dp(32f),
        enabled = enabled,
        onClick = onClick
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.Default.Check,
                contentDescription = text,
                tint = colors.text,
                modifier = Modifier.size(ui.dp(17f))
            )

            Spacer(Modifier.width(ui.dp(6f)))

            Text(
                text,
                fontSize = ui.sp(13f)
            )
        }
    }
}

@Composable
fun GreekDropdown(
    expanded: Boolean,
    ui: UiScale,
    onDismiss: () -> Unit,
    onSymbol: (String) -> Unit
) {
    SpecialSymbolDropdown(
        expanded = expanded,
        scale = ui.dp(1f).value,
        onDismiss = onDismiss,
        onSymbol = onSymbol
    )
}

internal fun TextFieldValue.withInsertedSymbol(symbol: String): TextFieldValue {
    val start = minOf(selection.start, selection.end).coerceIn(0, text.length)
    val end = maxOf(selection.start, selection.end).coerceIn(start, text.length)
    val updated = text.replaceRange(start, end, symbol)
    val caret = start + symbol.length
    return copy(text = updated, selection = androidx.compose.ui.text.TextRange(caret))
}
