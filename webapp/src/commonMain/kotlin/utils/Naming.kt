package utils

/**
 * Práce s indexy u názvů průmětů (A, A₁, A₂ …).
 * Na desktopu tyhle dvě funkce bydlí v `dialogs/nameInput/PointsRename.kt`
 * uprostřed dialogů; tady je držíme zvlášť, aby model nemusel táhnout UI.
 */
fun String.withoutProjectionSuffixes(): String {
    var result = trim()
    val suffixes = listOf("₀", "₁", "₂", "₃", "ₐ")
    var changed: Boolean
    do {
        changed = false
        for (suffix in suffixes) {
            if (result.endsWith(suffix)) {
                result = result.removeSuffix(suffix).trimEnd()
                changed = true
            }
        }
    } while (changed)
    return result
}

fun String.withSuffixOnce(suffix: String): String {
    return withoutProjectionSuffixes() + suffix
}

enum class NameBracketStyle(
    val settingValue: String,
    val label: String,
    val opening: Char,
    val closing: Char
) {
    ROUND("round", "( )", '(', ')'),
    SQUARE("square", "[ ]", '[', ']'),
    CURLY("curly", "{ }", '{', '}'),
    /** Svislé čáry – skutečná délka úsečky |AB|. */
    BARS("bars", "| |", '|', '|');

    companion object {
        fun fromSetting(value: String): NameBracketStyle =
            entries.firstOrNull { it.settingValue == value } ?: ROUND
    }
}

private fun String.hasKnownOuterBrackets(): Boolean =
    length >= 2 && NameBracketStyle.entries.any {
        first() == it.opening && last() == it.closing
    }

/**
 * Obalí neprázdný název zvolenými závorkami. Pokud už má celý název některé
 * podporované závorky, pouze je nahradí – opakované kliknutí tedy závorky nevnořuje.
 */
fun String.wrappedInBrackets(style: NameBracketStyle): String {
    val value = trim()
    if (value.isEmpty()) return value

    val inner = if (value.hasKnownOuterBrackets()) value.substring(1, value.lastIndex) else value
    return "${style.opening}$inner${style.closing}"
}

fun String.wrappedInParentheses(): String = wrappedInBrackets(NameBracketStyle.ROUND)

