package dialogs.nameInput

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import i18n.Text
import model.LocalMongeColors
import model.classes.ConicSection2D
import model.classes.ConicSection3D
import model.classes.ConicSectionAxo
import model.classes.ConicSectionBokorys
import model.classes.ConicSectionNarys
import model.classes.ConicSectionPudorys
import serialization.SettingsManager
import serialization.commitSnapshot
import state.MongeState
import ui.mongeui.toolbar.SkikoButton
import ui.mongeui.toolbar.repeatCons
import ui.mongeui.toolbar.setProjectionPhase
import ui.mongeui.toolbar.updateConstructionInfo
import ui.resources.painterResource

private const val RENAME_CONIC = "rename_conic"

private fun ConicSection2D.parent3DId(): String? = parent?.id ?: parentId

private fun ConicSection2D.rawNameOf(): String = when (this) {
    is ConicSectionPudorys -> rawName
    is ConicSectionNarys -> rawName
    is ConicSectionBokorys -> rawName
    is ConicSectionAxo -> rawName
}

/** Přepíše jméno u všech prvků seznamu, pro které platí [matches] (zachová showInAxo). */
private fun <T> MutableList<T>.updateWhere(matches: (T) -> Boolean, transform: (T) -> T) {
    for (i in indices) {
        val item = this[i]
        if (matches(item)) this[i] = transform(item)
    }
}

/**
 * Přejmenuje kuželosečku. Pokud má 3D rodiče, přejmenuje rodiče i všechny jeho průměty (půdorys, nárys, bokorys, axo),
 * jinak jen samotnou 2D kuželosečku. Prázdné jméno = kuželosečka bez labelu.
 */
internal fun renameConicAndSiblings(state: MongeState, conic: ConicSection2D, newName: String) {
    val pid = conic.parent3DId()
    val parent3D: ConicSection3D? = pid?.let { id -> state.conics3D.firstOrNull { it.id == id } }
    val updated3D = parent3D?.copy(rawName = newName)
    if (parent3D != null && updated3D != null) {
        state.conics3D.indexOfFirst { it.id == parent3D.id }.takeIf { it >= 0 }?.let { state.conics3D[it] = updated3D }
    }

    fun belongs(c: ConicSection2D) =
        c.id == conic.id || (pid != null && (c.parent?.id == pid || c.parentId == pid))

    fun p(c: ConicSectionPudorys) = if (updated3D != null) c.copy(rawName = newName, parent = updated3D, parentId = updated3D.id, showInAxoInitial = c.showInAxo) else c.copy(rawName = newName, showInAxoInitial = c.showInAxo)
    fun n(c: ConicSectionNarys) = if (updated3D != null) c.copy(rawName = newName, parent = updated3D, parentId = updated3D.id, showInAxoInitial = c.showInAxo) else c.copy(rawName = newName, showInAxoInitial = c.showInAxo)
    fun b(c: ConicSectionBokorys) = if (updated3D != null) c.copy(rawName = newName, parent = updated3D, parentId = updated3D.id, showInAxoInitial = c.showInAxo) else c.copy(rawName = newName, showInAxoInitial = c.showInAxo)
    fun a(c: ConicSectionAxo) = if (updated3D != null) c.copy(rawName = newName, parent = updated3D, parentId = updated3D.id, showInAxoInitial = c.showInAxo) else c.copy(rawName = newName, showInAxoInitial = c.showInAxo)

    state.conicsPudorys.updateWhere({ belongs(it) }, ::p)
    state.circlesPudorys.updateWhere({ belongs(it) }, ::p)
    state.selectedConicsPudorys.updateWhere({ belongs(it) }, ::p)
    state.selectedCirclesPudorys.updateWhere({ belongs(it) }, ::p)

    state.conicsNarys.updateWhere({ belongs(it) }, ::n)
    state.circlesNarys.updateWhere({ belongs(it) }, ::n)
    state.selectedConicsNarys.updateWhere({ belongs(it) }, ::n)
    state.selectedCirclesNarys.updateWhere({ belongs(it) }, ::n)

    state.conicsBokorys.updateWhere({ belongs(it) }, ::b)
    state.circlesBokorys.updateWhere({ belongs(it) }, ::b)
    state.selectedConicsBokorys.updateWhere({ belongs(it) }, ::b)
    state.selectedCirclesBokorys.updateWhere({ belongs(it) }, ::b)

    state.conicsAxo.updateWhere({ belongs(it) }, ::a)
    state.selectedConicsAxo.updateWhere({ belongs(it) }, ::a)
}

private fun confirmConicRename(state: MongeState) {
    val conic = state.rename.conicBeingRenamed ?: return
    renameConicAndSiblings(state, conic, state.inputName.trim())
    state.isNameConfirmed = true
    setProjectionPhase(state.rename.conicRenameReturnPhase, state)
    state.rename.conicBeingRenamed = null
    commitSnapshot(state)
    repeatCons(state)
    updateConstructionInfo(state)
}

@Composable
fun RenameConicDialog(state: MongeState) {
    val phase = state.projectionPhase
    if (phase != RENAME_CONIC || state.isNameConfirmed) return

    val ui = SettingsManager.current.UIscale / 75f
    val colors = LocalMongeColors.current
    val token = state.rename.conicBeingRenamed?.id

    LaunchedEffect(phase, token) {
        state.inputName = state.rename.conicBeingRenamed?.let { c -> (c.parent?.rawName ?: c.rawNameOf()) }.orEmpty()
    }

    fun dismiss() {
        state.isNameConfirmed = true
        setProjectionPhase(state.rename.conicRenameReturnPhase, state)
        state.rename.conicBeingRenamed = null
    }

    MongeDialog(
        onDismissRequest = { dismiss() },
        title = {
            Text(
                "Název kuželosečky",
                fontSize = (18f * ui).sp,
                fontWeight = FontWeight.Bold,
                color = colors.text
            )
        },
        text = { ConicNameField(state) { confirmConicRename(state) } },
        confirmButton = { ConicRenameConfirmButton(ui) { confirmConicRename(state) } },
        dismissButton = {
            SkikoButton(onClick = { dismiss() }) {
                Text("Zrušit")
            }
        },
        ui = ui
    )
}

@Composable
private fun ColumnScope.ConicNameField(state: MongeState, onSubmit: () -> Unit) {
    MongeTextField(
        value = state.inputName,
        onValueChange = { state.inputName = it },
        label = "Název",
        onDone = onSubmit,
        showSymbolPicker = true,
        modifier = Modifier.align(Alignment.CenterHorizontally)
    )
}

@Composable
private fun RowScope.ConicRenameConfirmButton(ui: Float, onClick: () -> Unit) {
    SkikoButton(onClick = onClick) {
        Icon(painterResource("icons/check.svg"), null, Modifier.size((24f * ui).dp))
        Text("OK", Modifier.padding(horizontal = (8f * ui).dp))
    }
}
