package dialogs.batchinput

import ui.components.MiniInputField
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.Icon
import i18n.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.*
import ui.resources.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import model.LocalMongeColors
import model.classes.PlaneEquation
import model.darker
import model.lighter
import serialization.SettingsManager
import state.MongeState
import kotlin.math.roundToInt
import ui.mongeui.toolbar.SkikoButton


class PlaneEquationInputRow {
    val name = mutableStateOf("")
    val a = mutableStateOf("")
    val b = mutableStateOf("")
    val c = mutableStateOf("")
    val d = mutableStateOf("")
    val nameFocus = FocusRequester()
    val aFocus = FocusRequester()
    val bFocus = FocusRequester()
    val cFocus = FocusRequester()
    val dFocus = FocusRequester()
    val shouldRequestFocus = mutableStateOf(false)
    // Osové úseky (x, y, z); nekonečný úsek = rovina je s osou rovnoběžná
    val intercepts = List(3) { mutableStateOf("") }
    val infinite = List(3) { mutableStateOf(false) }
    val interceptFocus = List(3) { FocusRequester() }
}

/** Na desktopu zvýrazňovací rámeček tutoriálu; web tutoriály nemá, takže jen předá obsah. */
@Composable
private fun PlaneEntryFrame(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier, content = content)
}

/** Osové úseky (v uživatelských jednotkách, null = ∞) → rovnice x/p + y/q + z/r − 1 = 0. */
private fun planeEquationFromIntercepts(row: PlaneEquationInputRow): Pair<PlaneEquation?, String?> {
    val values = row.intercepts.indices.map { i ->
        if (row.infinite[i].value) Float.POSITIVE_INFINITY
        else row.intercepts[i].value.replace(',', '.').toFloatOrNull()
    }
    if (values.any { it == null }) return null to "Doplň všechny osové úseky (nebo nastav ∞)."
    val v = values.map { it!! }
    if (v.any { it == 0f }) return null to "Osový úsek nesmí být nulový."
    if (v.all { it.isInfinite() }) return null to "Alespoň jeden osový úsek musí být konečný."
    val (a, b, c) = v.map { if (it.isInfinite()) 0f else 1f / it }
    // d * 10 – stejné přepočtení do interních jednotek jako u zadání rovnicí
    return PlaneEquation(a, b, c, -1f * 10f) to null
}

@Composable
fun PlaneEquationCompactRow(
    row: PlaneEquationInputRow,
    onTabAtEnd: () -> Unit
) {val colors = LocalMongeColors.current
    val focusList = listOf(row.aFocus, row.bFocus, row.cFocus, row.dFocus)
    val ui = SettingsManager.current.UIscale/75f
    fun Modifier.tabNavigation(current: FocusRequester): Modifier = this.onPreviewKeyEvent {
        if (it.key == Key.Tab && it.type == KeyEventType.KeyDown) {
            val index = focusList.indexOf(current)
            if (index in 0 until focusList.lastIndex) {
                focusList[index + 1].requestFocus()
            } else if (index == focusList.lastIndex) {
                onTabAtEnd()
            }
            true
        } else false
    }

    LaunchedEffect(row.shouldRequestFocus.value) {
        if (row.shouldRequestFocus.value) {
            row.nameFocus.requestFocus()
            row.shouldRequestFocus.value = false
        }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6*ui.dp)
    ) {
        MiniInputField(
            value = row.a.value,
            ui=ui,
            onValueChange = { row.a.value = it },
            placeholder = "A",
            modifier = Modifier
                .focusRequester(row.aFocus)
                .tabNavigation(row.aFocus)
        )
        Text("· x +", fontSize = 16*ui.sp, color = colors.text)

        MiniInputField(
            value = row.b.value,
            ui=ui,
            onValueChange = { row.b.value = it },
            placeholder = "B",
            modifier = Modifier
                .focusRequester(row.bFocus)
                .tabNavigation(row.bFocus)
        )
        Text("· y +", fontSize = 16*ui.sp, color = colors.text)

        MiniInputField(
            value = row.c.value,
            ui=ui,
            onValueChange = { row.c.value = it },
            placeholder = "C",
            modifier = Modifier
                .focusRequester(row.cFocus)
                .tabNavigation(row.cFocus)
        )
        Text("· z +", fontSize = 16*ui.sp, color = colors.text)

        MiniInputField(
            value = row.d.value,
            ui=ui,
            onValueChange = { row.d.value = it },
            placeholder = "D",
            modifier = Modifier
                .focusRequester(row.dFocus)
                .tabNavigation(row.dFocus)
        )
        Text("= 0", fontSize = 16f*ui.sp, color =colors.text)
    }
}


@Composable
fun PlaneEquationInputDialog(
    showDialog: Boolean,
    state: MongeState? = null,
    onDismiss: () -> Unit,
    onConfirm: (PlaneEquation, String) -> Unit
) {val colors = LocalMongeColors.current
    val ui = SettingsManager.current.UIscale/75f
    if (!showDialog) return

    var nameText by remember { mutableStateOf("") }
    var byIntercepts by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    val row = remember { PlaneEquationInputRow() }
    val backgroundCol = if (colors.isDark) colors.background.copy(alpha = 0.1f).lighter(0.8f) else
            colors.background.copy(alpha = 0.1f).darker(0.2f)

    LaunchedEffect(Unit) {
        withFrameNanos { }
        row.nameFocus.requestFocus()
    }
    Popup(
        popupPositionProvider = object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect,
                windowSize: IntSize,
                layoutDirection: LayoutDirection,
                popupContentSize: IntSize
            ): IntOffset {
                val x = (windowSize.width - popupContentSize.width) / 2
                val y = (windowSize.height - popupContentSize.height) / 2
                return IntOffset(x, y)
            }
        },
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true), content = {
            Box(
                modifier = Modifier
                    .padding(32*ui.dp)
                    .background(color = colors.background.copy(alpha = 0.9f).darker(0.9f), RoundedCornerShape(8*ui.dp))
                    .border(1.dp, colors.base, RoundedCornerShape(8*ui.dp))
                    .width(480*ui.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16*ui.dp),
                    verticalArrangement = Arrangement.spacedBy(12*ui.dp)
                ) {
                    Row (modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        Text(
                            text = "Zadat rovnici roviny",
                            fontSize = 18*ui.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.text
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Vstupní pole pro název
                        PlaneEntryFrame {
                        Box(
                            modifier = Modifier
                                .width(100*ui.dp)
                                .height(36*ui.dp)
                                .background(backgroundCol, RoundedCornerShape(4*ui.dp))
                                .border(1.dp, colors.base, RoundedCornerShape(4*ui.dp))
                                .padding(horizontal = 8*ui.dp, vertical = 4*ui.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            BasicTextField(
                                value = nameText,
                                onValueChange = { nameText = it },
                                modifier = Modifier
                                    .focusRequester(row.nameFocus)
                                    .onPreviewKeyEvent {
                                        // Tab přeskočí z názvu na první pole zadání roviny.
                                        if (it.key == Key.Tab && it.type == KeyEventType.KeyDown) {
                                            if (byIntercepts) {
                                                row.infinite.indexOfFirst { inf -> !inf.value }
                                                    .takeIf { i -> i >= 0 }
                                                    ?.let { i -> row.interceptFocus[i].requestFocus() }
                                            } else {
                                                row.aFocus.requestFocus()
                                            }
                                            true
                                        } else false
                                    },
                                singleLine = true,
                                textStyle = TextStyle(color = colors.text, fontSize = 14*ui.sp),
                                cursorBrush = SolidColor(colors.selected),

                            ) { innerTextField ->
                                if (nameText.isEmpty()) {
                                    Text("název", color = colors.text.copy(alpha = 0.4f), fontSize = 14*ui.sp)
                                }
                                innerTextField()
                            }
                        }
                        }

                        Spacer(modifier = Modifier.width(16*ui.dp))

                        // Tabulka s řeckými písmeny 3x3
                        val greek = listOf(
                            listOf("ρ", "α", "β"),
                            listOf("γ", "δ", "ε"),
                            listOf("θ", "λ", "π")
                        )

                        Column(
                            verticalArrangement = Arrangement.spacedBy(4*ui.dp)
                        ) {
                            greek.forEach { row ->
                                Row(horizontalArrangement = Arrangement.spacedBy(4*ui.dp)) {
                                    row.forEach { symbol ->
                                        SkikoButton(
                                            onClick = { nameText += symbol },
                                            width = 32*ui.dp,
                                            height = 32*ui.dp
                                        ) {
                                            Text(symbol, fontSize = 14.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }


                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8*ui.dp, Alignment.CenterHorizontally)
                    ) {
                        SkikoButton(
                            onClick = { byIntercepts = false; errorText = null },
                            isSelected = !byIntercepts
                        ) { Text("Rovnice") }
                        PlaneEntryFrame {
                            SkikoButton(
                                onClick = { byIntercepts = true; errorText = null },
                                isSelected = byIntercepts
                            ) { Text("Osové úseky") }
                        }
                    }

                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        if (byIntercepts) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6*ui.dp)
                            ) {
                                // Tab / Shift+Tab přeskakuje mezi úseky; pole s ∞ je zakázané, tak se vynechá.
                                fun focusInterceptFrom(index: Int, step: Int) {
                                    var j = index + step
                                    while (j in 0..2) {
                                        if (!row.infinite[j].value) {
                                            row.interceptFocus[j].requestFocus()
                                            return
                                        }
                                        j += step
                                    }
                                }
                                listOf("x", "y", "z").forEachIndexed { i, axis ->
                                    val isInf = row.infinite[i].value
                                    PlaneEntryFrame {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6*ui.dp)
                                        ) {
                                            MiniInputField(
                                                value = if (isInf) "∞" else row.intercepts[i].value,
                                                ui = ui,
                                                onValueChange = { row.intercepts[i].value = it; errorText = null },
                                                placeholder = axis,
                                                enabled = !isInf,
                                                onTabNext = { focusInterceptFrom(i, 1) },
                                                onTabPrev = {
                                                    if (i == 0 || row.infinite.take(i).all { inf -> inf.value }) {
                                                        row.nameFocus.requestFocus()
                                                    } else focusInterceptFrom(i, -1)
                                                },
                                                modifier = Modifier.focusRequester(row.interceptFocus[i]),
                                                width = 52*ui.dp
                                            )
                                            SkikoButton(
                                                onClick = { row.infinite[i].value = !isInf; errorText = null },
                                                isSelected = isInf,
                                                width = 28*ui.dp,
                                                height = 34*ui.dp
                                            ) {
                                                Text("∞", fontSize = 16*ui.sp, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                    }
                                    if (i < 2) Spacer(Modifier.width(6*ui.dp))
                                }
                            }
                        } else {
                            PlaneEquationCompactRow(
                                row = row,
                                onTabAtEnd = { /* nic */ }
                            )
                        }
                    }

                    errorText?.let {
                        Text(it, color = colors.text.copy(alpha = 0.85f), fontSize = 12*ui.sp)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SkikoButton(onClick = onDismiss) {
                            Text("Zrušit")
                        }

                        Spacer(modifier = Modifier.weight(1f)) // → posune další tlačítko doprava

                        PlaneEntryFrame {
                        SkikoButton(onClick = {
                            val name = nameText
                            if (byIntercepts) {
                                val (equation, error) = planeEquationFromIntercepts(row)
                                if (equation == null) {
                                    errorText = error
                                } else {
                                    onConfirm(equation, name)
                                }
                            } else {
                                val a = row.a.value.toFloatOrNull() ?: 0f
                                val b = row.b.value.toFloatOrNull() ?: 0f
                                val c = row.c.value.toFloatOrNull() ?: 0f
                                val d = row.d.value.toFloatOrNull() ?: 0f

                                onConfirm(PlaneEquation(a, b, c, d * 10f), name)
                            }
                        }) {
                            Icon(
                                painter = painterResource("icons/check.svg"),
                                contentDescription = "Potvrdit",
                                modifier = Modifier.size(22*ui.dp),
                            )
                            Text("Vložit", modifier = Modifier.padding(start = 8*ui.dp))
                        }
                        }
                    }

                }
            }
        })
}
