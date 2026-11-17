package ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material.DropdownMenu
import androidx.compose.material.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import i18n.Text
import model.LocalMongeColors
import serialization.SettingsManager
import ui.mongeui.toolbar.SkikoButton
import utils.NameBracketStyle
import utils.wrappedInBrackets

/** Společné tlačítko editorů názvu pomocných konstrukcí. */
@Composable
fun NameParenthesesButton(
    name: String,
    onNameChange: (String) -> Unit,
    enabled: Boolean = true,
    ui: Float = SettingsManager.current.UIscale / 75f,
    width: Dp = (105f * ui).dp,
    height: Dp = (30f * ui).dp
) {
    val colors = LocalMongeColors.current
    val selected = NameBracketStyle.fromSetting(SettingsManager.current.nameBracketStyle)
    var expanded by remember { mutableStateOf(false) }
    val gap = (4f * ui).dp
    val arrowWidth = (30f * ui).dp

    Row {
        SkikoButton(
            width = width - arrowWidth - gap,
            height = height,
            enabled = enabled && name.isNotBlank(),
            onClick = { onNameChange(name.wrappedInBrackets(selected)) }
        ) {
            Text(selected.label, fontSize = (14f * ui).sp)
        }

        Spacer(Modifier.width(gap))

        Box {
            SkikoButton(
                width = arrowWidth,
                height = height,
                enabled = enabled,
                isSelected = expanded,
                onClick = { expanded = true }
            ) {
                Icon(
                    Icons.Default.ArrowDropDown,
                    contentDescription = "Typ závorek"
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(colors.background)
            ) {
                NameBracketStyle.entries.forEach { style ->
                    SkikoButton(
                        width = (72f * ui).dp,
                        height = (32f * ui).dp,
                        isSelected = style == selected,
                        onClick = {
                            SettingsManager.save(
                                SettingsManager.current.copy(nameBracketStyle = style.settingValue)
                            )
                            expanded = false
                        }
                    ) {
                        Text(style.label, fontSize = (14f * ui).sp)
                    }
                }
            }
        }
    }
}
