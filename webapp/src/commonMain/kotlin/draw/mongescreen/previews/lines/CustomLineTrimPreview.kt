package draw.mongescreen.previews.lines

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope




import draw.mongescreen.previews.lines.previewlinesconstrucion.drawDashedParallelLinePreviewNarys
import draw.mongescreen.previews.lines.previewlinesconstrucion.drawDashedParallelLinePreviewPudorys
import draw.mongescreen.previews.lines.previewlinesconstrucion.drawDashedSegmentPreviewNarys
import draw.mongescreen.previews.lines.previewlinesconstrucion.drawDashedSegmentPreviewPudorys
import draw.mongescreen.previews.segments.pudorys.drawPreviewCross
import model.LineStyle
import model.classes.LineTrimPickView
import model.classes.Point3DBokorys
import model.classes.Point3DNarys
import model.classes.Point3DPudorys
import monge.input.lines.CustomLineTrimPreview
import monge.input.lines.customLineTrimPreview
import state.MongeState
import utils.toScreenOld

private val trimPreviewColor = Color.Red
private val trimTargetColor = Color(0xFFFF3B30).copy(alpha = 0.55f)

fun DrawScope.drawCustomLineTrimPreviewPudorys(state: MongeState) {
    val preview = customLineTrimPreview(state) ?: return
    if (preview.view != LineTrimPickView.PUDORYS) return

    drawDashedParallelLinePreviewPudorys(
        through = Point3DPudorys(preview.linePoint.x, preview.linePoint.y, name = ""),
        direction = preview.lineDir,
        scale = state.scale,
        canvasOffset = state.canvasOffset,
        dashLength = 14f,
        gapLength = 8f,
        color = trimTargetColor,
        strokeWidth = 2.5f,
        clipToBelowX12 = true
    )

    preview.firstPoint?.takeIf { preview.ray }?.let { first ->
        drawRayArrowPreview(
            first.toScreenOld(state.scale, state.canvasOffset),
            preview.cursorPoint.toScreenOld(state.scale, state.canvasOffset),
            px = 1f
        )
        drawScreenPreviewCross(first.toScreenOld(state.scale, state.canvasOffset))
    }
    preview.firstPoint?.takeIf { !preview.ray }?.let { first ->
        drawDashedSegmentPreviewPudorys(
            start = Point3DPudorys(first.x, first.y, name = ""),
            cursorWorld = preview.cursorPoint,
            scale = state.scale,
            canvasOffset = state.canvasOffset,
            dashLength = 1f,
            gapLength = 0f,
            color = trimPreviewColor,
            strokeWidth = 3f,
            alpha = 0.9f
        )
        drawScreenPreviewCross(first.toScreenOld(state.scale, state.canvasOffset))
    }

    drawScreenPreviewCross(preview.cursorPoint.toScreenOld(state.scale, state.canvasOffset))
}

fun DrawScope.drawCustomLineTrimPreviewNarys(state: MongeState) {
    val preview = customLineTrimPreview(state) ?: return
    if (preview.view != LineTrimPickView.NARYS) return

    drawDashedParallelLinePreviewNarys(
        through = Point3DNarys(preview.linePoint.x, preview.linePoint.y, name = ""),
        direction = preview.lineDir,
        scale = state.scale,
        canvasOffset = state.canvasOffset,
        dashLength = 14f,
        gapLength = 8f,
        strokeWidth = 2.5f,
        color = trimTargetColor,
        clipToAboveZ = true
    )

    preview.firstPoint?.takeIf { preview.ray }?.let { first ->
        drawRayArrowPreview(
            Offset(first.x, -first.y).toScreenOld(state.scale, state.canvasOffset),
            Offset(preview.cursorPoint.x, -preview.cursorPoint.y).toScreenOld(state.scale, state.canvasOffset),
            px = 1f
        )
        drawScreenPreviewCross(Offset(first.x, -first.y).toScreenOld(state.scale, state.canvasOffset))
    }
    preview.firstPoint?.takeIf { !preview.ray }?.let { first ->
        drawDashedSegmentPreviewNarys(
            start = Point3DNarys(first.x, first.y, name = ""),
            cursorWorld = Offset(preview.cursorPoint.x, -preview.cursorPoint.y),
            scale = state.scale,
            canvasOffset = state.canvasOffset,
            dashLength = 1f,
            gapLength = 0f,
            color = trimPreviewColor,
            strokeWidth = 3f,
            alpha = 0.9f
        )
        drawScreenPreviewCross(Offset(first.x, -first.y).toScreenOld(state.scale, state.canvasOffset))
    }

    drawScreenPreviewCross(Offset(preview.cursorPoint.x, -preview.cursorPoint.y).toScreenOld(state.scale, state.canvasOffset))
}

fun DrawScope.drawCustomLineTrimPreviewPudorysAxo(state: MongeState) {
    val preview = customLineTrimPreview(state) ?: return
    if (preview.view != LineTrimPickView.PUDORYS) return

    extendedTrimLine(preview, state)?.let { (a, b) ->

    }

    preview.firstPoint?.let { first ->

        drawPreviewCross(first, state.scale, trimPreviewColor)
    }
    drawPreviewCross(preview.cursorPoint, state.scale, trimPreviewColor)
}

fun DrawScope.drawCustomLineTrimPreviewNarysAxo(state: MongeState) {
    val preview = customLineTrimPreview(state) ?: return
    if (preview.view != LineTrimPickView.NARYS) return

    extendedTrimLine(preview, state)?.let { (a, b) ->

    }

    preview.firstPoint?.let { first ->

        drawPreviewCross(first, state.scale, trimPreviewColor)
    }
    drawPreviewCross(preview.cursorPoint, state.scale, trimPreviewColor)
}

fun DrawScope.drawCustomLineTrimPreviewBokorysAxo(state: MongeState) {
    val preview = customLineTrimPreview(state) ?: return
    if (preview.view != LineTrimPickView.BOKORYS) return

    extendedTrimLine(preview, state)?.let { (a, b) ->

    }

    preview.firstPoint?.let { first ->

        drawPreviewCross(first, state.scale, trimPreviewColor)
    }
    drawPreviewCross(preview.cursorPoint, state.scale, trimPreviewColor)
}

fun DrawScope.drawCustomLineTrimPreviewAxoOverlay(state: MongeState) {
    val preview = customLineTrimPreview(state) ?: return
    if (preview.view != LineTrimPickView.AXO) return
    val basis = state.basis ?: return

    extendedTrimLine(preview, state)?.let { (a, b) ->

    }

    preview.firstPoint?.let { first ->


    }

}

private fun DrawScope.extendedTrimLine(
    preview: CustomLineTrimPreview,
    state: MongeState
): Pair<Offset, Offset>? {
    val len = preview.lineDir.getDistance()
    if (len < 1e-6f) return null
    val unit = preview.lineDir / len
    val scale = state.scale.takeIf { it > 1e-6f } ?: 1f
    val extent = (maxOf(size.width, size.height) / scale * 3f).coerceAtLeast(500f)
    return preview.linePoint - unit * extent to preview.linePoint + unit * extent
}

private fun DrawScope.drawScreenPreviewCross(center: Offset) {
    val half = 10f
    val stroke = 2f
    drawLine(
        color = trimPreviewColor,
        start = center.copy(x = center.x - half),
        end = center.copy(x = center.x + half),
        strokeWidth = stroke
    )
    drawLine(
        color = trimPreviewColor,
        start = center.copy(y = center.y - half),
        end = center.copy(y = center.y + half),
        strokeWidth = stroke
    )
}

/**
 * Náhled polopřímky po zadání počátku: plná čára z počátku [origin] směrem ke kurzoru [cursor] až za okraj plátna
 * a šipka u kurzoru ukazující směr. Body jsou v souřadnicích, ve kterých se kreslí; [px] = velikost 1 px v nich.
 */
private fun DrawScope.drawRayArrowPreview(origin: Offset, cursor: Offset, px: Float) {
    val dir = cursor - origin
    val len = dir.getDistance()
    if (len < 1e-6f) return
    val unit = dir / len
    val normal = Offset(-unit.y, unit.x)
    val extent = maxOf(size.width, size.height) * 4f * px + len
    drawLine(color = trimPreviewColor, start = origin, end = origin + unit * extent, strokeWidth = 3f * px)

    val headLength = 16f * px
    val headHalfWidth = 7f * px
    val base = cursor - unit * headLength
    val head = Path().apply {
        moveTo(cursor.x, cursor.y)
        lineTo(base.x + normal.x * headHalfWidth, base.y + normal.y * headHalfWidth)
        lineTo(base.x - normal.x * headHalfWidth, base.y - normal.y * headHalfWidth)
        close()
    }
    drawPath(head, color = trimPreviewColor)
}
