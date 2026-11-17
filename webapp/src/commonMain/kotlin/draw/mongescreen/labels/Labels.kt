package draw.mongescreen.labels

import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import model.ProjectionMode
import monge.input.axo.AxoRenderBasis
import state.MongeState

/** Popisky nad canvasem pro konstrukce dostupné ve webové verzi. */
@Composable
fun Labels(state: MongeState, snappedPointLogical: Offset?, basis: AxoRenderBasis? = null) {
    // Canvas i interaktivní Compose vrstva popisků musí používat stejný invalidační klíč.
    // Část modelu (např. Point3D.name nebo nově doplněný parent projekce) není SnapshotState;
    // bez tohoto čtení se proto překreslil text v Canvasu, ale hitbox, dvojklik a značka „3D“
    // zůstaly staré až do změny některého SnapshotStateListu.
    state.triggerRedraw

    when (state.projectionMode) {
        ProjectionMode.MONGE -> {
            LabelsPudorysPoints(state)
            LabelsNarysPoints(state)
            LabelsNarysLines(state)
            LabelsPudorysLines(state)
            LabelsNarysSegments(state, includeHelp = state.showConstruction.value)
            LabelsPudorysSegments(state, includeHelp = state.showConstruction.value)
            LabelsPudorysConics(state, includeHelp = state.showConstruction.value)
            LabelsNarysConics(state, includeHelp = state.showConstruction.value)
            if (state.showConstruction.value) {
                LabelsAidPoints(state)
            }
        }

        ProjectionMode.PLANE, ProjectionMode.KOTO -> {
            LabelsPudorysPoints(state)
            LabelsPudorysLines(state)
            LabelsPudorysSegments(state, includeHelp = state.showConstruction.value)
            LabelsPudorysConics(state, includeHelp = state.showConstruction.value)
            if (state.showConstruction.value) {
                LabelsAidPoints(state)
            }
        }

        ProjectionMode.AXO -> Unit
    }
}
