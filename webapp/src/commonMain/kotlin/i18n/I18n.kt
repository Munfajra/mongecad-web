package i18n

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import mongecad.web.generated.resources.Res
import org.jetbrains.compose.resources.ExperimentalResourceApi
import serialization.SettingsManager

/**
 * Kód jazyka, který si uživatel zvolil na webu mongecad.cz (přepínač v hlavičce stránek),
 * jinak jazyk prohlížeče. Implementace je v `wasmJsMain`.
 */
expect fun platformPreferredLanguageCode(): String?

/** Zapamatuje volbu jazyka pro stránky webu, aby web i aplikace mluvily stejně. */
expect fun rememberSiteLanguage(code: String)

/**
 * Jazyk uživatelského rozhraní. Česky psané texty ve zdrojácích jsou zároveň klíče překladu
 * (viz [tr]), takže [CS] nemá žádný slovník a ostatní jazyky se načítají z
 * `resources/i18n/<kod>.tsv`.
 */
enum class AppLanguage(val code: String, val nativeName: String) {
    CS("cs", "Čeština"),
    SK("sk", "Slovenčina"),
    EN("en", "English");

    companion object {
        /** Hodnota nastavení, která znamená "podle jazyka systému". */
        const val AUTO = "auto"

        fun fromCode(code: String?): AppLanguage? = entries.firstOrNull { it.code == code }

        /** Výchozí jazyk podle volby na webu, jinak podle jazyka prohlížeče. */
        fun systemDefault(): AppLanguage =
            when (platformPreferredLanguageCode()?.lowercase()?.substringBefore('-')) {
                "cs" -> CS
                "sk" -> SK
                else -> EN
            }
    }
}

/** Aktuální jazyk; čte se z [SettingsManager.current], takže je reaktivní v Compose. */
val currentLanguage: AppLanguage
    get() = AppLanguage.fromCode(SettingsManager.current.language) ?: AppLanguage.systemDefault()

/**
 * Slovníky se na webu nedají číst synchronně z JAR jako na desktopu – načítají se
 * asynchronně z compose resources ([loadTranslations]). Mapa je Compose stav, takže se po
 * dočtení slovníku texty samy překreslí.
 */
private object Dictionaries {
    var loaded by mutableStateOf<Map<AppLanguage, Map<String, String>>>(emptyMap())

    fun of(lang: AppLanguage): Map<String, String> {
        if (lang == AppLanguage.CS) return emptyMap()
        return loaded[lang] ?: emptyMap()
    }

    /** Řádek `klíč<TAB>překlad`; \n, \t a \\ jsou escapované, `#` začíná komentář. */
    fun parse(text: String): Map<String, String> {
        val result = HashMap<String, String>()
        for (raw in text.lineSequence()) {
            val line = raw.trimEnd('\r')
            if (line.isBlank() || line.startsWith("#")) continue
            val tab = line.indexOf('\t')
            if (tab <= 0) continue
            result[unescape(line.substring(0, tab))] = unescape(line.substring(tab + 1))
        }
        return result
    }

    private val BACKSLASH = 92.toChar()

    private fun unescape(s: String): String {
        if (BACKSLASH !in s) return s
        val sb = StringBuilder(s.length)
        var i = 0
        while (i < s.length) {
            val c = s[i]
            if (c == BACKSLASH && i + 1 < s.length) {
                when (val n = s[i + 1]) {
                    'n' -> sb.append('\n')
                    't' -> sb.append('\t')
                    else -> sb.append(n)
                }
                i += 2
            } else {
                sb.append(c); i++
            }
        }
        return sb.toString()
    }
}

/**
 * Načte slovník jazyka [lang] (pokud ještě není v paměti). Volá se při startu aplikace
 * a při každé změně jazyka; čeština slovník nemá.
 */
@OptIn(ExperimentalResourceApi::class)
suspend fun loadTranslations(lang: AppLanguage = currentLanguage) {
    if (lang == AppLanguage.CS || Dictionaries.loaded.containsKey(lang)) return
    val dict = buildMap {
        for (file in listOf("files/i18n/${lang.code}.tsv", "files/i18n/web-${lang.code}.tsv")) {
            val bytes = runCatching { Res.readBytes(file) }.getOrNull() ?: continue
            putAll(Dictionaries.parse(bytes.decodeToString()))
        }
    }
    Dictionaries.loaded = Dictionaries.loaded + (lang to dict)
}

/**
 * Přeloží český text do aktuálního jazyka; nenalezený text vrátí beze změny (česky).
 * Proměnné části se předávají jako `{0}`, `{1}`… : `tr("Bod {0} nelze zadat", name)`.
 */
fun tr(cs: String, vararg args: Any?): String {
    val text = lookup(Dictionaries.of(currentLanguage), cs)
    if (args.isEmpty()) return text
    var out = text
    args.forEachIndexed { i, a -> out = out.replace("{$i}", a.toString()) }
    return out
}

/** Přesná shoda, jinak shoda bez okrajových mezer (texty se ve zdrojácích skládají z kousků). */
private fun lookup(dict: Map<String, String>, cs: String): String {
    if (dict.isEmpty()) return cs
    dict[cs]?.let { return it }
    val core = cs.trim()
    if (core.length == cs.length) return cs
    val hit = dict[core] ?: return cs
    return cs.substring(0, cs.indexOf(core)) + hit + cs.substring(cs.indexOf(core) + core.length)
}

// Kotlin/Wasm regex nezná třídy \p{L}/\p{N} – písmena jsou vyjmenovaná (latinka s diakritikou, řečtina, cyrilice).
private val wordRegex = Regex("""[A-Za-zªºÀ-ÖØ-öø-ɏͰ-ϿЀ-ӿ][0-9A-Za-zªºÀ-ÖØ-öø-ɏͰ-ϿЀ-ӿ.]*""")
private val polygonRegex = Regex("""(\d+)-úhelník""")

/**
 * Přeloží jména objektů skládaná v kódu z českého druhu a uživatelského názvu
 * (`"Přímka a"`, `"Poledník: m"`, `"5-úhelník"`): přeloží se jen jednotlivá slova, která jsou
 * ve slovníku, a názvy zadané uživatelem zůstanou beze změny.
 */
fun trWords(name: String): String {
    if (currentLanguage == AppLanguage.CS) return name
    val dict = Dictionaries.of(currentLanguage)
    val text = polygonRegex.replace(name) { tr("{0}-úhelník", it.groupValues[1]) }
    val words = wordRegex.findAll(text).toList()
    val out = StringBuilder()
    var pos = 0
    var i = 0
    while (i < words.size) {
        val w = words[i]
        out.append(text, pos, w.range.first)
        val next = words.getOrNull(i + 1)
        val phrase = next
            ?.takeIf { text.substring(w.range.last + 1, it.range.first) == " " }
            ?.let { "${w.value} ${it.value}" }
        val phraseHit = phrase?.let { dict[it] }
        if (phraseHit != null) {
            out.append(phraseHit)
            pos = next!!.range.last + 1
            i += 2
        } else {
            out.append(dict[w.value] ?: w.value)
            pos = w.range.last + 1
            i++
        }
    }
    out.append(text, pos, text.length)
    return out.toString()
}

/**
 * Překlad popisku pro ImGui: část za `##` je identifikátor widgetu a zůstává beze změny,
 * viditelná část se přeloží celá, jinak po slovech (jména objektů).
 */
fun trI(label: String): String {
    if (currentLanguage == AppLanguage.CS) return label
    val cut = label.indexOf("##")
    val visible = if (cut >= 0) label.substring(0, cut) else label
    if (visible.isEmpty()) return label
    val whole = tr(visible)
    val translated = if (whole != visible) whole else trWords(visible)
    return if (cut >= 0) translated + label.substring(cut) else translated
}

/**
 * Překlad s kontextem pro česká slova, která se v jiných jazycích liší podle významu
 * (např. „Zpět“ = Undo / Back). Hledá se klíč `[kontext]text`, jinak se použije běžný [tr].
 */
fun trc(context: String, cs: String): String {
    val dict = Dictionaries.of(currentLanguage)
    return dict["[$context]$cs"] ?: tr(cs)
}
