package draw.mongescreen.labels

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

internal fun String?.emptyIfNullText(): String {
    val trimmed = this?.trim().orEmpty()
    return if (trimmed.equals("null", ignoreCase = true)) "" else trimmed
}

data class RichLabelPart(
    val base: String,
    val superscript: String = "",
    /** Dolní index (např. 0 u sklopených objektů); píše se vedle horního indexu pod základ. */
    val subscript: String = "",
    /** Text na základní řádce vykreslený až za indexy (například kóta bodu). */
    val afterIndices: String = ""
)

/**
 * Popisek pomocné konstrukce. Je-li celý název uzavřený v (), [], {} nebo | |, vykreslí se koncová
 * závorka až za horním a dolním indexem. Uložený název objektu se tím nemění.
 */
internal fun helperLabelPart(
    name: String?,
    superscript: String?,
    subscript: String?
): RichLabelPart {
    val base = name?.trim().orEmpty()
    val sup = superscript?.takeIf { it.isNotBlank() }.orEmpty()
    val sub = subscript?.takeIf { it.isNotBlank() }.orEmpty()

    if (sup.isBlank() && sub.isBlank()) {
        return RichLabelPart(base = base)
    }

    val expectedClosing = when (base.firstOrNull()) {
        '(' -> ')'
        '[' -> ']'
        '{' -> '}'
        '|' -> '|'
        else -> null
    }
    val wrapsWholeName = base.length >= 2 && expectedClosing != null && base.last() == expectedClosing

    return if (wrapsWholeName) {
        RichLabelPart(
            base = base.dropLast(1),
            superscript = sup,
            subscript = sub,
            afterIndices = expectedClosing.toString()
        )
    } else {
        RichLabelPart(base = base, superscript = sup, subscript = sub)
    }
}

private const val UPRIGHT_TYPEFACE = "regular"

private fun isLabelBracket(ch: Char): Boolean = ch in "()[]{}|"

/** Rozdělí text na úseky (text, jsou-li to jen závorky); závorky se kreslí vzpřímeně, ne kurzívou. */
internal fun splitBracketRuns(text: String): List<Pair<String, Boolean>> {
    if (text.isEmpty()) return emptyList()
    val runs = mutableListOf<Pair<String, Boolean>>()
    val sb = StringBuilder()
    var current = isLabelBracket(text[0])
    text.forEach { ch ->
        val b = isLabelBracket(ch)
        if (b != current) {
            runs += sb.toString() to current
            sb.clear()
            current = b
        }
        sb.append(ch)
    }
    runs += sb.toString() to current
    return runs
}

private fun measureBracketAwareWidth(text: String, fontPx: Float, typeface: String): Float =
    splitBracketRuns(text).sumOf { (t, isBracket) ->
        measureSkiaParagraph(t, fontPx, if (isBracket) UPRIGHT_TYPEFACE else typeface).width.toDouble()
    }.toFloat()

private fun DrawScope.drawBracketAwareText(
    text: String,
    anchor: Offset,
    color: Color,
    fontPx: Float,
    typeface: String
): Float {
    var x = anchor.x
    splitBracketRuns(text).forEach { (t, isBracket) ->
        x += drawSkiaText(
            text = t,
            anchor = Offset(x, anchor.y),
            color = color,
            fontPx = fontPx,
            typefaceFamily = if (isBracket) UPRIGHT_TYPEFACE else typeface
        )
    }
    return x - anchor.x
}

/** Spodní index se ve sloučených popiscích kreslí o něco níž než horní nahoře. */
private const val SUB_DY_FACTOR = 0.25f

internal data class RichLabelMetrics(
    val width: Float,
    val top: Float,
    val bottom: Float
)

internal fun measureRichLabelMetrics(
    parts: List<RichLabelPart>,
    baseFontPx: Float,
    baseTypeface: String = "italic",
    supTypeface: String = "greek",
    supScale: Float = 0.70f,
    supDyFactor: Float = 0.35f,
    subDyFactor: Float = SUB_DY_FACTOR,
    supGapPx: Float = 2f,
    separator: String = "="
): RichLabelMetrics {
    if (parts.isEmpty()) return RichLabelMetrics(0f, 0f, 0f)

    val supFontPx = baseFontPx * supScale
    val supDy = baseFontPx * supDyFactor
    val separatorWidth = measureSkiaParagraph(separator, baseFontPx, baseTypeface).width

    var width = 0f
    var top = 0f
    var bottom = 0f
    var first = true

    parts.forEachIndexed { idx, p ->
        if (idx > 0) width += separatorWidth

        val baseSize = measureSkiaParagraph(p.base, baseFontPx, baseTypeface)
        val baseShiftY = baselineToTopShiftPx(baseSize.height)
        val baseTop = -baseShiftY
        val baseBottom = baseSize.height - baseShiftY
        var partTop = baseTop
        var partBottom = baseBottom
        var indexWidth = 0f

        val sup = p.superscript
        if (sup.isNotBlank()) {
            val supSize = measureSkiaParagraph(sup, supFontPx, supTypeface)
            val supShiftY = baselineToTopShiftPx(supSize.height)
            partTop = minOf(partTop, -supDy - supShiftY)
            partBottom = maxOf(partBottom, -supDy + (supSize.height - supShiftY))
            indexWidth = maxOf(indexWidth, supSize.width)
        }
        val sub = p.subscript
        if (sub.isNotBlank()) {
            val subSize = measureSkiaParagraph(sub, supFontPx, supTypeface)
            val subShiftY = baselineToTopShiftPx(subSize.height)
            val subDy = baseFontPx * subDyFactor
            partTop = minOf(partTop, subDy - subShiftY)
            partBottom = maxOf(partBottom, subDy + (subSize.height - subShiftY))
            indexWidth = maxOf(indexWidth, subSize.width)
        }

        top = if (first) partTop else minOf(top, partTop)
        bottom = if (first) partBottom else maxOf(bottom, partBottom)
        val baseWidth = measureBracketAwareWidth(p.base, baseFontPx, baseTypeface)
        val afterWidth = measureBracketAwareWidth(p.afterIndices, baseFontPx, baseTypeface)
        width += baseWidth + if (indexWidth > 0f) supGapPx + indexWidth else 0f
        width += afterWidth
        first = false
    }

    return RichLabelMetrics(width = width, top = top, bottom = bottom)
}

internal fun DrawScope.drawRichLabel(
    parts: List<RichLabelPart>,
    anchor: Offset,
    color: Color,
    baseFontPx: Float,
    baseTypeface: String = "italic",
    supTypeface: String = "greek",
    supScale: Float = 0.70f,
    supDyFactor: Float = 0.35f,
    subDyFactor: Float = SUB_DY_FACTOR,
    supGapPx: Float = 2f,
    separator: String = "="
): Float {
    if (parts.isEmpty()) return 0f

    val supFontPx = baseFontPx * supScale
    val supDy = baseFontPx * supDyFactor
    val separatorWidth = measureSkiaParagraph(separator, baseFontPx, baseTypeface).width
    var x = anchor.x

    parts.forEachIndexed { idx, p ->
        if (idx > 0) {
            drawSkiaText(
                text = separator,
                anchor = Offset(x, anchor.y),
                color = color,
                fontPx = baseFontPx,
                typefaceFamily = baseTypeface
            )
            x += separatorWidth
        }

        val baseWidth = drawBracketAwareText(p.base, Offset(x, anchor.y), color, baseFontPx, baseTypeface)

        if (p.superscript.isNotBlank()) {
            drawSkiaText(
                text = p.superscript,
                anchor = Offset(x + baseWidth + supGapPx, anchor.y - supDy),
                color = color,
                fontPx = supFontPx,
                typefaceFamily = supTypeface
            )
        }
        if (p.subscript.isNotBlank()) {
            drawSkiaText(
                text = p.subscript,
                anchor = Offset(x + baseWidth + supGapPx, anchor.y + baseFontPx * subDyFactor),
                color = color,
                fontPx = supFontPx,
                typefaceFamily = supTypeface
            )
        }

        val indexWidth = maxOf(
            if (p.superscript.isBlank()) 0f else measureSkiaParagraph(p.superscript, supFontPx, supTypeface).width,
            if (p.subscript.isBlank()) 0f else measureSkiaParagraph(p.subscript, supFontPx, supTypeface).width
        )
        val supWidth = if (indexWidth > 0f) indexWidth + supGapPx else 0f
        x += baseWidth + supWidth
        x += drawBracketAwareText(p.afterIndices, Offset(x, anchor.y), color, baseFontPx, baseTypeface)
    }

    return x - anchor.x
}






