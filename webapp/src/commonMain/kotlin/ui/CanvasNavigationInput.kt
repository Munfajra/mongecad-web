package ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import model.XAxisDirection
import model.YAxisDirectionPlane
import state.MongeState
import utils.System
import model.ProjectionMode
import utils.cursorToScreen

/**
 * Navigace canvasu sdílená MONGE i PLANE obrazovkou.
 *
 * Myš:
 *  - pravý drag zůstává kompatibilní s desktopem,
 *  - prostřední drag je webová alternativa pro prohlížeče s vlastními
 *    gesty pravého tlačítka (Vivaldi, některé ovladače touchpadů).
 *
 * Dotyk:
 *  - posun i zoom obstarávají dva prsty současně,
 *  - jeden prst kreslí – krátké ťuknutí se chová jako levý klik myší.
 *
 * Stylus:
 *  - kreslí vždy a plátno neposouvá vůbec,
 *  - kliká stejně jako prst, tedy až při zvednutí hrotu.
 *
 * Funkce jsou rozšíření [Density], protože všechny tolerance jsou v dp.
 * Compose Web počítá pozice v zařízených pixelech, takže pevná hodnota v px
 * by na displeji s dvojnásobným rozlišením byla dvakrát přísnější – ťuknutí
 * prstem se pak nikdy nevejde do tolerance a nezareaguje.
 */
fun Density.handleCanvasNavigationEvent(
    event: PointerEvent,
    state: MongeState
): Boolean {
    val fingers = event.changes.filter { it.inputKind() == CanvasInputKind.FINGER }
    val pressedFingers = fingers.filter { it.pressed }

    // Prst i hrot kliknou až ťuknutím, tedy při zvednutí. Dokud se kreslilo
    // hrotem hned při dotyku, závodil canvas s tlačítky v překryvu, která
    // svoji akci spouštějí až po uvolnění.
    val directInput = event.changes.filter { it.inputKind() != CanvasInputKind.MOUSE }
    trackTouchTap(directInput, directInput.count { it.pressed })

    if (pressedFingers.size >= 2) {
        applyTwoFingerGesture(state, pressedFingers)
        state.cursorPosition = pressedFingers.centroid(previous = false)
        beginCanvasPan(state)
        event.changes.forEach { it.consume() }
        return true
    }
    TouchGesture.endPinch()

    val change = event.changes.firstOrNull() ?: return false

    // Režim posunu z levého panelu: táhne cokoliv, čím se dá plátna dotknout.
    // Události, které si už vzalo tlačítko v překryvu, se přeskakují, aby
    // plátno neuhnulo při kliknutí na „domů“ nebo „zpět“.
    if (state.panMode && change.pressed && !change.isConsumed) {
        dragCanvas(state, change)
        return true
    }

    when (change.inputKind()) {
        // Hrot ani prst plátno neposouvají – oba propadnou do click handleru.
        CanvasInputKind.STYLUS, CanvasInputKind.FINGER -> {
            endCanvasPan(state)
            return false
        }

        CanvasInputKind.MOUSE -> {
            val navigationButtonDown =
                event.buttons.isSecondaryPressed ||
                    event.buttons.isTertiaryPressed ||
                    browserCanvasNavigationActive()
            val panContinues = state.isPanning && event.type != PointerEventType.Release

            if (navigationButtonDown || panContinues) {
                dragCanvas(state, change)
                return true
            }
        }
    }

    endCanvasPan(state)
    return false
}

/**
 * Levý klik myši platí hned při stisku, jako na desktopu.
 *
 * Prst i hrot naopak kliknou ťuknutím, tedy až při zvednutí. U prstu by klik
 * při dotyku položil bod dřív, než uživatel stihne přiložit druhý prst
 * k posunu plátna; u hrotu zase závodil s tlačítky v překryvu plátna, která
 * se rozhodují až podle toho, kde uživatel pustil.
 */
fun isCanvasClickGesture(
    change: PointerInputChange,
    event: PointerEvent,
    state: MongeState
): Boolean {
    // V režimu posunu se nekreslí ani při zvednutí prstu.
    if (state.panMode) return false
    if (TouchGesture.tapCompleted) return true
    if (!change.changedToDown()) return false

    return when (change.inputKind()) {
        // Obojí obsluhuje ťuknutí výš, tady se při stisku nekliká.
        CanvasInputKind.STYLUS, CanvasInputKind.FINGER -> false
        CanvasInputKind.MOUSE -> event.buttons.isPrimaryPressed
    }
}

/**
 * Událost, kterou dostane obsluha kliku.
 *
 * Konstrukce jsou psané pro klik při stisku a část z nich se sama ptá
 * `change.changedToDown()` – sdružené úsečky, stopy rovin i doplnění průmětu.
 * Prst a hrot ale kliknou až při zvednutí, takže by tuhle podmínku nikdy
 * neprošly a konstrukce zůstala viset v první fázi. Uvolnění jim proto podáme
 * jako stisk na témže místě; se skutečnou událostí to nehýbe, kopie slouží jen
 * konstrukci.
 */
fun canvasClickChange(change: PointerInputChange): PointerInputChange =
    if (change.changedToDown()) change
    else change.copy(currentPressed = true, previousPressed = false)

/**
 * Compose Web 1.9.x převádí prohlížečové události stylusu na myš nebo dotyk. Malý
 * platformní bridge zachová původní `PointerEvent.pointerType` a stav
 * navigačního tlačítka, aby šel stylus od prstu spolehlivě odlišit.
 */
internal expect fun browserCanvasPointerType(): String

internal expect fun browserCanvasDownPointerType(): String

internal expect fun browserCanvasNavigationActive(): Boolean

private enum class CanvasInputKind { MOUSE, FINGER, STYLUS }

/**
 * Typ vstupu pro právě probíhající gesto.
 *
 * Rozhoduje se podle posledního `pointerdown`, ne podle poslední události
 * vůbec: stylus v dosahu displeje sype `pointermove` i bez doteku a podle
 * nich by se každé ťuknutí prstem tvářilo jako stylus.
 */
private fun PointerInputChange.inputKind(): CanvasInputKind {
    if (type == PointerType.Stylus || type == PointerType.Eraser) {
        return CanvasInputKind.STYLUS
    }
    if (pressed || previousPressed) {
        when (browserCanvasDownPointerType()) {
            "pen" -> return CanvasInputKind.STYLUS
            "touch" -> return CanvasInputKind.FINGER
        }
    }
    if (type == PointerType.Touch) return CanvasInputKind.FINGER
    return CanvasInputKind.MOUSE
}

/**
 * O kolik se musí prsty rozejít, aby gesto přestalo být čistým posunem.
 *
 * Měří se průměrná vzdálenost od těžiště, tedy zhruba polovina rozestupu
 * prstů. Při tažení po skle se rozestup vždycky trochu mění; teprve úmyslné
 * štípnutí ho změní o několik centimetrů.
 */
private val PINCH_SLOP = 32.dp

/**
 * Rozpracované dotykové gesto. Obrazovky se přepínají záložkami, takže na
 * plátnech nikdy nekreslí dvě gesta naráz a stačí jeden sdílený stav.
 */
private object TouchGesture {
    var tapPointer: PointerId? = null
    var tapCancelled: Boolean = false
    var multiTouch: Boolean = false

    /** Platí jen pro právě zpracovávanou událost – čte ho [isCanvasClickGesture]. */
    var tapCompleted: Boolean = false

    var pinchActive: Boolean = false
    var pinchStartSpan: Float = 0f
    var zoomUnlocked: Boolean = false

    fun endPinch() {
        pinchActive = false
        pinchStartSpan = 0f
        zoomUnlocked = false
    }
}

/**
 * Sleduje dotyk prstem i hrotem od přiložení po zvednutí a rozhodne, jestli
 * z něj bude klik.
 *
 * Na délce tahu nezáleží: prst zakrývá místo, kam míří, takže se s ním po
 * plátně jezdí a pouští se až tam, kde má bod padnout. Jeden prst ani hrot
 * nemají žádnou jinou funkci, se kterou by se to mohlo poprat – posun plátna
 * obstarávají dva prsty nebo tlačítko posunu.
 *
 * Klik ruší druhý dotyk (navigační gesto nebo dlaň opřená o displej) a stejně
 * jako u myši i to, když si událost vezme něco nad plátnem: tlačítka
 * v překryvu (domů, zpět, dokončení průmětu…) si stisk i zvednutí zabírají
 * sama a bez téhle podmínky by ťuknutí na ně navíc umístilo bod.
 */
private fun Density.trackTouchTap(
    fingers: List<PointerInputChange>,
    pressedCount: Int
) {
    TouchGesture.tapCompleted = false
    if (fingers.isEmpty()) {
        // Myš kliká hned při stisku, žádné ťuknutí se nesleduje.
        TouchGesture.tapPointer = null
        TouchGesture.multiTouch = false
        return
    }

    if (pressedCount >= 2) TouchGesture.multiTouch = true

    val down = fingers.firstOrNull { it.changedToDown() }
    if (down != null && pressedCount == 1 && !TouchGesture.multiTouch) {
        TouchGesture.tapPointer = down.id
        TouchGesture.tapCancelled = false
    }

    val tracked = fingers.firstOrNull { it.id == TouchGesture.tapPointer }
    if (tracked != null) {
        if (tracked.isConsumed) TouchGesture.tapCancelled = true
        if (tracked.changedToUp()) {
            TouchGesture.tapCompleted = !TouchGesture.tapCancelled && !TouchGesture.multiTouch
            TouchGesture.tapPointer = null
        }
    }

    if (pressedCount == 0) {
        // Všechny prsty nahoře – další dotyk začíná načisto.
        TouchGesture.tapPointer = null
        TouchGesture.multiTouch = false
    }
}

/**
 * Posun a zoom dvěma prsty.
 *
 * Zoom se zapne až po znatelném rozejití prstů. Bez toho by se během posunu
 * pořád trochu měnil i rozestup a měřítko by se pod rukama neustále mrskalo –
 * plátno pak působí, jako by na posun vůbec nereagovalo.
 */
private fun Density.applyTwoFingerGesture(
    state: MongeState,
    touches: List<PointerInputChange>
) {
    val moving = touches.filter { it.previousPressed }
    if (moving.size < 2) {
        // Prst zrovna dosedl – gestu stačí zapamatovat výchozí rozestup.
        val centroid = touches.centroid(previous = false)
        TouchGesture.pinchActive = true
        TouchGesture.pinchStartSpan = touches.averageSpan(centroid, previous = false)
        TouchGesture.zoomUnlocked = false
        return
    }

    val previousCentroid = moving.centroid(previous = true)
    val currentCentroid = moving.centroid(previous = false)
    val previousSpan = moving.averageSpan(previousCentroid, previous = true)
    val currentSpan = moving.averageSpan(currentCentroid, previous = false)

    if (!TouchGesture.pinchActive) {
        TouchGesture.pinchActive = true
        TouchGesture.pinchStartSpan = previousSpan
        TouchGesture.zoomUnlocked = false
    }
    if (
        !TouchGesture.zoomUnlocked &&
        abs(currentSpan - TouchGesture.pinchStartSpan) > PINCH_SLOP.toPx()
    ) {
        TouchGesture.zoomUnlocked = true
    }

    val zoom = if (TouchGesture.zoomUnlocked && previousSpan > 0.01f) {
        currentSpan / previousSpan
    } else {
        1f
    }

    transformCanvas(
        state = state,
        previousCentroid = previousCentroid,
        currentCentroid = currentCentroid,
        zoom = zoom
    )
}

/** Meze měřítka plátna. Sdílí je gesta, kolečko myši i ovladač zoomu. */
const val MIN_CANVAS_SCALE = 1f
const val MAX_CANVAS_SCALE = 50f

/**
 * Aktualizuje velikost kreslicí plochy a ponechá stejný logický bod uprostřed.
 *
 * V Mongeově, kótovaném a rovinném promítání stačí posunout [MongeState.canvasOffset]
 * o změnu středu obrazovky. V axonometrii se ale [monge.input.axo.AxoRenderBasis.origin]
 * při změně velikosti sama přesune do nového středu a následně se ještě násobí měřítkem,
 * proto musí offset vykompenzovat i tento druhý posun.
 */
fun updateCanvasSizePreservingCenter(state: MongeState, newSize: IntSize) {
    if (newSize.width <= 0 || newSize.height <= 0) return

    val oldSize = state.canvasSizePx
    if (
        state.isOffsetInitialized &&
        oldSize.width > 0 &&
        oldSize.height > 0 &&
        oldSize != newSize
    ) {
        val centerDelta = Offset(
            x = (newSize.width - oldSize.width) / 2f,
            y = (newSize.height - oldSize.height) / 2f
        )
        val offsetDelta = if (state.projectionMode == ProjectionMode.AXO) {
            centerDelta * (1f - state.scale)
        } else {
            centerDelta
        }

        state.canvasOffset += offsetDelta
        state.triggerRedraw++
    }

    state.canvasSizePx = newSize
}

/** Změní měřítko a ponechá na místě logický bod pod [anchor]. */
fun zoomCanvasAroundPoint(state: MongeState, anchor: Offset, newScale: Float) {
    val target = newScale.coerceIn(MIN_CANVAS_SCALE, MAX_CANVAS_SCALE)
    val oldScale = state.scale
    if (target == oldScale || oldScale <= 0f) return

    val centerScreen = cursorToScreen(
        cursor = anchor,
        canvasWidth = state.canvasWidth,
        canvasHeight = state.canvasHeight,
        flipX = state.xAxisDirection == XAxisDirection.POSITIVE_LEFT,
        flipY = state.yAxisDirectionPlane == YAxisDirectionPlane.POSITIVE_UP
    )
    val logicalAtCenter = (centerScreen - state.canvasOffset) / oldScale

    state.scale = target
    state.canvasOffset = centerScreen - logicalAtCenter * target
    state.triggerRedraw++
}

/**
 * Změní měřítko a nechá na místě střed plátna.
 *
 * Gesta i kolečko drží na místě bod pod prstem nebo kurzorem, ovladač zoomu
 * ale žádný takový bod nemá – kotvou je proto střed nákresny.
 */
fun zoomCanvasAroundCenter(state: MongeState, newScale: Float) {
    zoomCanvasAroundPoint(
        state = state,
        anchor = Offset(state.canvasWidth / 2f, state.canvasHeight / 2f),
        newScale = newScale
    )
}

/** Posun plátna o kus, o který se hnul ukazatel. */
private fun dragCanvas(state: MongeState, change: PointerInputChange) {
    val drag = change.positionChange()
    if (drag != Offset.Zero) {
        state.canvasOffset += drag.toCanvasOffsetDelta(state)
    }
    state.cursorPosition = change.position
    beginCanvasPan(state)
    change.consume()
}

private fun beginCanvasPan(state: MongeState) {
    state.isPanning = true
    state.stopSnap = System.currentTimeMillis() + 200
}

private fun endCanvasPan(state: MongeState) {
    if (!state.isPanning) return
    state.isPanning = false
    state.stopSnap = System.currentTimeMillis() + 80
}

private fun Offset.toCanvasOffsetDelta(state: MongeState): Offset {
    val flipX = state.xAxisDirection == XAxisDirection.POSITIVE_LEFT
    val flipY = state.yAxisDirectionPlane == YAxisDirectionPlane.POSITIVE_UP
    return Offset(
        x = if (flipX) -x else x,
        y = if (flipY) -y else y
    )
}

private fun transformCanvas(
    state: MongeState,
    previousCentroid: Offset,
    currentCentroid: Offset,
    zoom: Float
) {
    val oldScale = state.scale
    val newScale = (oldScale * zoom).coerceIn(MIN_CANVAS_SCALE, MAX_CANVAS_SCALE)
    val flipX = state.xAxisDirection == XAxisDirection.POSITIVE_LEFT
    val flipY = state.yAxisDirectionPlane == YAxisDirectionPlane.POSITIVE_UP

    val previousScreen = cursorToScreen(
        cursor = previousCentroid,
        canvasWidth = state.canvasWidth,
        canvasHeight = state.canvasHeight,
        flipX = flipX,
        flipY = flipY
    )
    val currentScreen = cursorToScreen(
        cursor = currentCentroid,
        canvasWidth = state.canvasWidth,
        canvasHeight = state.canvasHeight,
        flipX = flipX,
        flipY = flipY
    )
    val logicalAtCentroid = (previousScreen - state.canvasOffset) / oldScale

    state.scale = newScale
    state.canvasOffset = currentScreen - logicalAtCentroid * newScale
}

private fun List<PointerInputChange>.centroid(previous: Boolean): Offset {
    var sum = Offset.Zero
    forEach { change ->
        sum += if (previous) change.previousPosition else change.position
    }
    return sum / size.toFloat()
}

private fun List<PointerInputChange>.averageSpan(
    centroid: Offset,
    previous: Boolean
): Float {
    var sum = 0f
    forEach { change ->
        val position = if (previous) change.previousPosition else change.position
        sum += (position - centroid).getDistance()
    }
    return sum / size.toFloat()
}
