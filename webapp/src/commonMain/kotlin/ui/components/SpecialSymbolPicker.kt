package ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import i18n.Text
import model.LocalMongeColors
import model.darker
import ui.mongeui.toolbar.SkikoButton

internal data class SpecialSymbolGroup(
    val title: String,
    val symbols: List<String>
)

internal val BASIC_NAME_SYMBOLS = listOf(
    "ρ", "α", "β", "γ", "δ",
    "ε", "θ", "λ", "μ", "π",
    "σ", "τ", "φ", "ψ", "ω"
)

internal val SPECIAL_SYMBOL_GROUPS = listOf(
    SpecialSymbolGroup(
        title = "Řecká malá písmena",
        symbols = listOf(
            "α", "β", "γ", "δ", "ε", "ζ", "η", "θ", "ι", "κ", "λ", "μ",
            "ν", "ξ", "ο", "π", "ρ", "σ", "τ", "υ", "φ", "χ", "ψ", "ω"
        )
    ),
    SpecialSymbolGroup(
        title = "Řecká velká písmena",
        symbols = listOf("Γ", "Δ", "Θ", "Λ", "Ξ", "Π", "Σ", "Φ", "Ψ", "Ω")
    ),
    SpecialSymbolGroup(
        title = "Varianty řeckých písmen",
        symbols = listOf("ϑ", "ϕ", "ϖ", "ϱ", "ς", "ϵ")
    ),
    SpecialSymbolGroup(
        title = "Geometrie a vztahy",
        symbols = listOf(
            "∞", "∠", "∡", "⊥", "∥", "∦", "∩", "∪", "∈", "∉",
            "≡", "≠", "≈", "≤", "≥", "±", "·", "×", "÷", "√",
            "∆", "∇", "⌀", "°", "′", "″", "→", "↔"
        )
    ),
    SpecialSymbolGroup(
        title = "Matematické značky",
        symbols = listOf("ℓ", "℘", "ℝ", "ℤ", "ℕ", "ℚ", "ℂ", "ℙ")
    )
)

@Composable
fun SymbolPickerButton(
    scale: Float,
    enabled: Boolean = true,
    onSymbol: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        SkikoButton(
            width = (34f * scale).dp,
            height = (32f * scale).dp,
            enabled = enabled,
            onClick = { expanded = true }
        ) {
            Text("Ω", fontSize = (15f * scale).sp)
        }

        SpecialSymbolDropdown(
            expanded = expanded,
            scale = scale,
            onDismiss = { expanded = false },
            onSymbol = onSymbol
        )
    }
}

@Composable
fun SpecialSymbolDropdown(
    expanded: Boolean,
    scale: Float,
    onDismiss: () -> Unit,
    onSymbol: (String) -> Unit
) {
    if (!expanded) return

    val colors = LocalMongeColors.current
    var showAll by remember { mutableStateOf(false) }

    Popup(
        popupPositionProvider = object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect,
                windowSize: IntSize,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize
            ): IntOffset {
                val preferredX = anchorBounds.left
                val x = preferredX.coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0))
                val below = anchorBounds.bottom + (4f * scale).toInt()
                val y = if (below + popupContentSize.height <= windowSize.height) {
                    below
                } else {
                    (anchorBounds.top - popupContentSize.height - (4f * scale).toInt()).coerceAtLeast(0)
                }
                return IntOffset(x, y)
            }
        },
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .width((220f * scale).dp)
                .background(
                    colors.background.copy(alpha = 0.98f).darker(0.75f),
                    RoundedCornerShape((8f * scale).dp)
                )
                .border(
                    (1f * scale).dp,
                    colors.base.copy(alpha = 0.8f),
                    RoundedCornerShape((8f * scale).dp)
                )
                .padding((8f * scale).dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy((7f * scale).dp)
        ) {
            SymbolGrid(
                symbols = BASIC_NAME_SYMBOLS,
                columns = 5,
                scale = scale,
                onSymbol = {
                    onSymbol(it)
                    onDismiss()
                }
            )

            SkikoButton(
                onClick = { showAll = !showAll },
                width = (194f * scale).dp,
                height = (30f * scale).dp
            ) {
                Text(
                    if (showAll) "Skrýt další symboly" else "Další symboly…",
                    fontSize = (12f * scale).sp
                )
            }

            if (showAll) {
                Column(
                    modifier = Modifier
                        .heightIn(max = (330f * scale).dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy((10f * scale).dp)
                ) {
                    SPECIAL_SYMBOL_GROUPS.forEach { group ->
                        Column(verticalArrangement = Arrangement.spacedBy((4f * scale).dp)) {
                            Text(
                                text = group.title,
                                color = colors.text.copy(alpha = 0.8f),
                                fontSize = (11f * scale).sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                            SymbolGrid(
                                symbols = group.symbols,
                                columns = 6,
                                scale = scale,
                                onSymbol = {
                                    onSymbol(it)
                                    onDismiss()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SymbolGrid(
    symbols: List<String>,
    columns: Int,
    scale: Float,
    onSymbol: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy((4f * scale).dp)) {
        symbols.chunked(columns).forEach { symbolsInRow ->
            Row(horizontalArrangement = Arrangement.spacedBy((4f * scale).dp)) {
                symbolsInRow.forEach { symbol ->
                    SkikoButton(
                        onClick = { onSymbol(symbol) },
                        width = (30f * scale).dp,
                        height = (28f * scale).dp
                    ) {
                        Text(symbol, fontSize = (14f * scale).sp)
                    }
                }
            }
        }
    }
}
