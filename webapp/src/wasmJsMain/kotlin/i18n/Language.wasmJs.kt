package i18n

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.browser.localStorage
import kotlinx.browser.window

/**
 * Klíč v localStorage, do kterého ukládá volbu jazyka přepínač na stránkách mongecad.cz
 * (`site-i18n.js`). Web i aplikace běží na stejném originu, takže si volbu sdílí.
 */
private const val SITE_LANGUAGE_KEY = "mongecad-lang"

private fun readSiteLanguage(): String? =
    runCatching { localStorage.getItem(SITE_LANGUAGE_KEY) }.getOrNull()?.takeIf { it.isNotBlank() }

/**
 * Volba z webu jako Compose stav: přepínač v hlavičce stránky vyšle událost
 * `mongecad-lang` a aplikace s jazykem „Auto“ se přepne bez obnovení stránky.
 */
private object SiteLanguage {
    var code by mutableStateOf(readSiteLanguage())

    init {
        window.addEventListener("mongecad-lang") { code = readSiteLanguage() }
    }
}

actual fun platformPreferredLanguageCode(): String? =
    SiteLanguage.code ?: runCatching { window.navigator.language }.getOrNull()

/** Přepne i stránku kolem aplikace (pokud na ní běží site-i18n.js), jinak jen uloží volbu. */
@JsFun("(code) => { if (typeof window.mcSetLanguage === 'function') { window.mcSetLanguage(code); return true; } return false; }")
private external fun setSiteLanguage(code: String): Boolean

actual fun rememberSiteLanguage(code: String) {
    if (SiteLanguage.code == code) return
    val handled = runCatching { setSiteLanguage(code) }.getOrDefault(false)
    if (!handled) runCatching { localStorage.setItem(SITE_LANGUAGE_KEY, code) }
    SiteLanguage.code = code
}
