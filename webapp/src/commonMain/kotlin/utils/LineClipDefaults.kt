package utils

import model.ProjectionMode
import model.classes.Line3D
import serialization.SettingsManager
import state.MongeState

/**
 * Výchozí ořez nově vytvořených prostorových přímek – globální nastavení
 * [serialization.SettingsState.clipNewAxoLines] (axonometrie: o průmětny, tj. mezi stopníky) a
 * [serialization.SettingsState.clipNewMongeLines] (Mongeovo promítání: půdorys a nárys o osu x₁₂).
 *
 * Přímky vznikají na mnoha místech (sdružená konstrukce, doplnění „+“, průniky, zadání…), ale každé vytvoření končí
 * [serialization.commitSnapshot] – proto se nastavení uplatní tady, jednou pro každou novou přímku (podle
 * creationIndex nad [MongeState.lineClipDefaultsWatermark]).
 *
 * Zapnuto (výchozí): nic se nemění, průměty mají ořez `null` = podle výchozích přepínačů výkresu (ořezávat).
 * Vypnuto: průměty nové přímky dostanou explicitně `false`, takže se ořez dá dál měnit v SelectionInfo
 * a pozdější změna globálního nastavení už existující přímky neovlivní. Kótované promítání a rovina se neřeší.
 */
fun applyNewLineClipDefaults(
    state: MongeState,
    clipAxo: Boolean = SettingsManager.current.clipNewAxoLines,
    clipMonge: Boolean = SettingsManager.current.clipNewMongeLines
) {
    val watermark = state.lineClipDefaultsWatermark
    state.lineClipDefaultsWatermark = maxOf(watermark, state.nextCreationIndex - 1)
    val ids = state.lines3D.filter { it.creationIndex > watermark }.map { it.id }.toSet()
    fun owned(parentId: String?, parent: Line3D?) = (parent?.id ?: parentId) in ids

    when (state.projectionMode) {
        ProjectionMode.AXO -> if (!clipAxo && ids.isNotEmpty()) unclipAxo(state, ::owned)
        ProjectionMode.MONGE -> if (!clipMonge) unclipMonge(state, watermark, ::owned)
        else -> Unit
    }
}

/** Osy (y v půdorysu, z v nárysu) jsou technicky také pomocné přímky – ty se nemění. */
private val AXIS_HELP_LINE_IDS = setOf("axisX", "axisY", "axisZ")

private fun unclipMonge(state: MongeState, watermark: Long, owned: (String?, Line3D?) -> Boolean) {
    state.lines3DPudorys.forEach { p -> if (owned(p.parentId, p.parent) && p.clipLineX == null) p.clipLineX = false }
    state.lines3DNarys.forEach { p -> if (owned(p.parentId, p.parent) && p.clipLineX == null) p.clipLineX = false }
    // Pomocné přímky (samostatné, bez prostorové přímky) – stejný ořez o x₁₂.
    state.helpLinePudorys.forEach { h ->
        if (h.creationIndex > watermark && h.id !in AXIS_HELP_LINE_IDS && h.clipLineX == null) h.clipLineX = false
    }
    state.helpLineNarys.forEach { h ->
        if (h.creationIndex > watermark && h.id !in AXIS_HELP_LINE_IDS && h.clipLineX == null) h.clipLineX = false
    }
}

private fun unclipAxo(state: MongeState, owned: (String?, Line3D?) -> Boolean) {
    state.lines3DPudorys.forEach { p ->
        if (owned(p.parentId, p.parent)) {
            if (p.clipLineX == null) p.clipLineX = false
            if (p.clipLineY == null) p.clipLineY = false
        }
    }
    state.lines3DNarys.forEach { p ->
        if (owned(p.parentId, p.parent)) {
            if (p.clipLineX == null) p.clipLineX = false
            if (p.clipLineZ == null) p.clipLineZ = false
        }
    }
    state.lines3DBokorys.forEach { p ->
        if (owned(p.parentId, p.parent)) {
            if (p.clipLineY == null) p.clipLineY = false
            if (p.clipLineZ == null) p.clipLineZ = false
        }
    }
    // clipToOctant je val → nahradit kopií (se zachovaným přepínačem viditelnosti).
    for (i in state.lines3DAxo.indices) {
        val p = state.lines3DAxo[i]
        if (owned(p.parentId, p.parent) && p.clipToOctant == null) {
            val unclipped = p.copy(clipToOctant = false).also { it.showInAxo = p.showInAxo }
            state.lines3DAxo[i] = unclipped
            val sel = state.selectedLinesAxo.indexOfFirst { it.id == p.id }
            if (sel >= 0) state.selectedLinesAxo[sel] = unclipped
        }
    }
}
