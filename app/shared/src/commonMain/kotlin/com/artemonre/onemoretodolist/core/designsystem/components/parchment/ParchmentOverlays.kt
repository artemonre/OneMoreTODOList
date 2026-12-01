package com.artemonre.onemoretodolist.core.designsystem.components.parchment

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.artemonre.onemoretodolist.core.designsystem.components.material.AlertDialogLayout
import com.artemonre.onemoretodolist.core.designsystem.components.material.BottomSheetLayout
import com.artemonre.onemoretodolist.core.designsystem.theme.AppSpacing
import com.artemonre.onemoretodolist.core.designsystem.theme.AppTheme
import com.artemonre.onemoretodolist.core.theme.domain.ColorPaletteOption
import com.artemonre.onemoretodolist.core.theme.domain.ThemeConfig
import com.artemonre.onemoretodolist.core.theme.domain.UiStyleOption
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin

/**
 * The Parchment bottom sheet: Material3's sheet, colors and behavior, squared off and topped by
 * the rolled-up rest of the scroll ([ParchmentScrollRoll], outlined by [ScrollSheetShape]) -
 * unrolled to show what's on it. Inset from the screen's sides, so the scroll lies on the page
 * rather than spanning it, but for the roll's plain start end, which sticks out past the paper's
 * side by [ParchmentDefaults.ScrollRollOverhang]. The roll is the drag handle; with [showDragHandle] off it's drawn all the same, just as part of the
 * content. Same parameters as
 * [com.artemonre.onemoretodolist.core.designsystem.components.material.MaterialBottomSheet].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParchmentBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    showDragHandle: Boolean = true,
    onExpanded: () -> Unit = {},
    topDecoration: @Composable (() -> Unit)? = null,
    topDecorationOverhang: Dp = 0.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    BottomSheetLayout(
        onDismissRequest = onDismissRequest,
        // The sheet spans the roll; on the start side the paper stops the roll's overhang short of it.
        modifier = modifier.padding(start = AppSpacing.xs - ParchmentDefaults.ScrollRollOverhang, end = AppSpacing.xs),
        showDragHandle = showDragHandle,
        onExpanded = onExpanded,
        topDecoration = topDecoration,
        topDecorationOverhang = topDecorationOverhang,
        topDecorationStartPadding = ParchmentDefaults.ScrollRollOverhang + ParchmentDefaults.ScrollDecorationInset,
        dragHandle = { ParchmentScrollRoll() },
        shape = ScrollSheetShape,
        content = {
            if (!showDragHandle) ParchmentScrollRoll()
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(start = ParchmentDefaults.ScrollRollOverhang)
            ) { content() }
        }
    )
}

/**
 * The Parchment alert dialog: a loose sheet of paper, two corners curled (see [parchmentPaper]),
 * a `§` before the title that TalkBack skips, and the title in Cinzel. Same parameters as
 * [com.artemonre.onemoretodolist.core.designsystem.components.material.MaterialAlertDialog].
 */
@Composable
fun ParchmentAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier,
    dismissButton: @Composable (() -> Unit)?,
    icon: @Composable (() -> Unit)?,
    title: @Composable (() -> Unit)?,
    text: @Composable (() -> Unit)?,
    contentPadding: PaddingValues,
    buttonsTopSpacing: Dp,
    topDecoration: @Composable (() -> Unit)?,
    topDecorationOverhang: Dp,
    bottomDecoration: @Composable (() -> Unit)?,
    bottomDecorationHeight: Dp,
    properties: DialogProperties
) {
    val colors = MaterialTheme.colorScheme
    val container = AlertDialogDefaults.containerColor
    AlertDialogLayout(
        onDismissRequest, confirmButton, modifier, dismissButton, icon, title, text, contentPadding,
        buttonsTopSpacing, topDecoration, topDecorationOverhang, bottomDecoration, bottomDecorationHeight, properties,
        card = { cardModifier, content ->
            Box(
                modifier = cardModifier.parchmentPaper(container),
                propagateMinConstraints = true
            ) {
                CompositionLocalProvider(LocalContentColor provides contentColorFor(container), content = content)
            }
        },
        titlePrefix = {
            Text(
                text = ParchmentDefaults.SECTION_GLYPH,
                color = colors.primary,
                modifier = Modifier.clearAndSetSemantics { }
            )
            Spacer(Modifier.width(AppSpacing.s))
        },
        titleStyle = parchmentTitleStyle(MaterialTheme.typography.titleLarge)
    )
}

/**
 * One of a dialog's peeled corners: the [corner] folded back over the sheet along a nearly straight
 * fold from [end] (on the side [up] points up, [size] from the corner) to [start] (on the side
 * [along] points down, further out, set in by [startInset] - at the bottom of a V, like the deckled
 * edge's own nicks), and the folded-over part lying on the sheet as a flap with a sharp tip - like a page corner peeling off. The sheet itself ends at the fold, so whatever
 * is behind it shows where the corner used to be.
 *
 * The flap's leading edge leaves [start] along the side, then sweeps up to the tip; from the tip a
 * deep scoop runs back down and curls up into the shorter side at [end], as if that side's own
 * edge rolled over into it.
 */
private class PaperCurl(
    private val corner: Offset,
    private val along: Offset,
    private val up: Offset,
    private val size: Float,
    startInset: Float
) {
    // A point [at] (along, up) units of [size] from the corner.
    private fun at(point: Offset) = corner + along * (size * point.x) + up * (size * point.y)

    val start = at(START) + up * startInset
    val end = at(END)
    val tip = at(TIP)
    private val foldControlFromEnd = at(FOLD_CONTROL_FROM_END)
    private val foldControlToStart = at(FOLD_CONTROL_TO_START)

    // The middle of the fold, where the flap's shading starts from.
    val foldMiddle = (start + end) / 2f

    // The unit direction straight across the fold, out toward the cut-away corner: the way the
    // flap's shadow falls.
    val outward: Offset = (start - end).let { Offset(-it.y, it.x) / it.getDistance() }.let {
        val towardCorner = corner - foldMiddle
        if (it.x * towardCorner.x + it.y * towardCorner.y < 0) -it else it
    }

    // Where the flap's shading ends: as far in from the fold, straight across it, as the tip stands.
    val shadeEnd: Offset = (tip - foldMiddle).let { toTip ->
        val depth = -(toTip.x * outward.x + toTip.y * outward.y)
        foldMiddle - outward * depth
    }

    /** Continues [this] path, standing at [end], along the fold to [start]. */
    fun Path.fold() = cubicTo(
        foldControlFromEnd.x, foldControlFromEnd.y,
        foldControlToStart.x, foldControlToStart.y,
        start.x, start.y
    )

    val flap: Path = Path().apply {
        moveTo(start.x, start.y)
        at(LEAD_CONTROL_FROM_START).let { c1 ->
            at(LEAD_CONTROL_TO_TIP).let { c2 -> cubicTo(c1.x, c1.y, c2.x, c2.y, tip.x, tip.y) }
        }
        at(SCOOP_CONTROL_FROM_TIP).let { c1 ->
            at(SCOOP_CONTROL_TO_END).let { c2 -> cubicTo(c1.x, c1.y, c2.x, c2.y, end.x, end.y) }
        }
        fold()
        close()
    }

    // Where the corner used to be: between the fold and the corner itself.
    val cutAway: Path = Path().apply {
        moveTo(start.x, start.y)
        lineTo(corner.x, corner.y)
        lineTo(end.x, end.y)
        fold()
        close()
    }

    private companion object {
        // In (along, up) units of the fold's reach up the shorter side: the fold's ends and the
        // tip, then the control points of the fold, of the leading edge (starting along the side)
        // and of the scoop (arriving along the shorter side).
        val START = Offset(1.5f, 0f)
        val END = Offset(0f, 1f)
        val TIP = Offset(0.65f, 0.9f)
        val FOLD_CONTROL_FROM_END = Offset(0f, 0.5f)
        val FOLD_CONTROL_TO_START = Offset(0.85f, 0.3f)
        val LEAD_CONTROL_FROM_START = Offset(1.3f, 0f)
        val LEAD_CONTROL_TO_TIP = Offset(0.85f, 0.65f)
        val SCOOP_CONTROL_FROM_TIP = Offset(0.55f, 0.62f)
        val SCOOP_CONTROL_TO_END = Offset(0.05f, 0.62f)
    }
}

// The sheet's top-start and bottom-end corners peeled back - the same curl turned half around,
// each reaching [curlSize] up its shorter side, its fold starting [startInset] in from the longer
// one. Mirrored in RTL.
private fun paperCurls(
    size: Size,
    layoutDirection: LayoutDirection,
    curlSize: Float,
    startInset: Float
): List<PaperCurl> {
    val w = size.width
    val h = size.height
    val rtl = layoutDirection == LayoutDirection.Rtl
    fun p(x: Float, y: Float) = Offset(if (rtl) w - x else x, y)
    val towardEnd = if (rtl) -1f else 1f
    return listOf(
        PaperCurl(corner = p(0f, 0f), along = Offset(towardEnd, 0f), up = Offset(0f, 1f), size = curlSize, startInset = startInset),
        PaperCurl(corner = p(w, h), along = Offset(-towardEnd, 0f), up = Offset(0f, -1f), size = curlSize, startInset = startInset)
    )
}

/**
 * A sheet of paper with a deckled edge: each side frays inward a little, unevenly (but the same
 * every time, so it doesn't shimmer), and its top-start and bottom-end corners cut off along the
 * fold where they've peeled back (see [PaperCurl]).
 */
private object PaperShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val w = size.width
        val h = size.height
        val c = with(density) { ParchmentDefaults.PaperCurlSize.toPx() }
        val step = with(density) { ParchmentDefaults.DeckleStep.toPx() }
        val depth = with(density) { ParchmentDefaults.DeckleDepth.toPx() }
        val (topStart, bottomEnd) = paperCurls(size, layoutDirection, c, startInset = depth)
        val rtl = layoutDirection == LayoutDirection.Rtl
        fun p(x: Float, y: Float) = Offset(if (rtl) w - x else x, y)
        val path = Path()
        var last = topStart.start
        path.moveTo(last.x, last.y)
        // Walks from [last] to [to] in [step]-long stretches, each nudged up to [depth] toward the
        // inside ([inward], in LTR terms); [to] itself stays put.
        fun deckle(to: Offset, inward: Offset, seed: Int) {
            val count = max(1, ((to - last).getDistance() / step).toInt())
            val mirroredInward = if (rtl) Offset(-inward.x, inward.y) else inward
            for (k in 1 until count) {
                val point = last + (to - last) * (k.toFloat() / count) + mirroredInward * (depth * pseudoRandom(seed + k))
                path.lineTo(point.x, point.y)
            }
            path.lineTo(to.x, to.y)
            last = to
        }
        // Cut a peeled corner off along its fold, from [PaperCurl.end] to [PaperCurl.start].
        fun fold(curl: PaperCurl) {
            with(curl) { path.fold() }
            last = curl.start
        }
        // Clockwise from the start of the top-start curl.
        deckle(p(w, 0f), Offset(0f, 1f), seed = 0)
        deckle(bottomEnd.end, Offset(-1f, 0f), seed = 100)
        fold(bottomEnd)
        deckle(p(0f, h), Offset(0f, -1f), seed = 200)
        deckle(topStart.end, Offset(1f, 0f), seed = 300)
        fold(topStart)
        path.close()
        return Outline.Generic(path)
    }

    // A fixed 0..1 value per index (the classic shader hash): irregular, but stable between frames.
    private fun pseudoRandom(index: Int): Float {
        val x = sin(index * 12.9898f) * 43758.547f
        return x - floor(x)
    }
}

/**
 * Draws this as a loose sheet of paper in [color]: a deckled edge ([PaperShape]) lifted off the
 * page by a shadow, the paper browning toward its edges like an old leaf (in
 * [MaterialTheme.colorScheme.outline]), and its top-start and bottom-end corners peeled back
 * (see [PaperCurl]): each a flap of the paper's back ([MaterialTheme.colorScheme.surfaceDim]),
 * shaded ([MaterialTheme.colorScheme.outline]) by the fold and lit
 * ([MaterialTheme.colorScheme.surfaceBright]) toward its tip, edged by a faint
 * [MaterialTheme.colorScheme.outline] line, casting a soft shadow into the cut-away corner.
 */
@Composable
private fun Modifier.parchmentPaper(color: Color): Modifier {
    val colors = MaterialTheme.colorScheme
    val aging = colors.outline.copy(alpha = ParchmentDefaults.PAPER_AGING_ALPHA)
    val shade = colors.scrim
    val back = colors.surfaceDim
    val highlight = colors.surfaceBright
    val edge = colors.outline.copy(alpha = ParchmentDefaults.PAPER_CURL_EDGE_ALPHA)
    // The flap's shade by the fold: warm, in the outline's brown, rather than the scrim's grey.
    val fold = colors.outline
    return this
        .shadow(ParchmentDefaults.PaperElevation, PaperShape, clip = false)
        // Drawn outside the sheet's clip, so a flap's shadow can fall where its corner used to be.
        .drawWithContent {
            drawContent()
            val curlSize = ParchmentDefaults.PaperCurlSize.toPx()
            val shadowReach = ParchmentDefaults.PaperCurlShadow.toPx()
            for (curl in paperCurls(size, layoutDirection, curlSize, startInset = ParchmentDefaults.DeckleDepth.toPx())) {
                // Its shadow, cast past the fold into the cut-away corner: a narrow band along the
                // fold, fading out straight across it well before the corner - and toward the
                // fold's ends too, so it never meets the sides with a hard edge. Drawn in a layer
                // of its own, where the fade along the fold masks the band.
                drawContext.canvas.saveLayer(Rect(Offset.Zero, size), Paint())
                drawPath(
                    curl.cutAway,
                    Brush.linearGradient(
                        0f to shade.copy(alpha = ParchmentDefaults.PAPER_CURL_SHADOW_ALPHA),
                        1f to Color.Transparent,
                        start = curl.foldMiddle,
                        end = curl.foldMiddle + curl.outward * shadowReach
                    )
                )
                drawPath(
                    curl.cutAway,
                    Brush.linearGradient(
                        0f to Color.Transparent,
                        ParchmentDefaults.PAPER_CURL_SHADOW_FADE to Color.Black,
                        1f - ParchmentDefaults.PAPER_CURL_SHADOW_FADE to Color.Black,
                        1f to Color.Transparent,
                        start = curl.start,
                        end = curl.end
                    ),
                    blendMode = BlendMode.DstIn
                )
                drawContext.canvas.restore()
                // The flap: the paper's back, in shade by the fold and catching the light further
                // in, across it, toward the tip.
                drawPath(curl.flap, back)
                drawPath(
                    curl.flap,
                    Brush.linearGradient(
                        0f to fold.copy(alpha = ParchmentDefaults.PAPER_CURL_SHADE_ALPHA),
                        ParchmentDefaults.PAPER_CURL_LIGHT_STOP to highlight,
                        1f to highlight,
                        start = curl.foldMiddle,
                        end = curl.shadeEnd
                    )
                )
                drawPath(curl.flap, edge, style = Stroke(width = ParchmentDefaults.HairlineWidth.toPx()))
            }
        }
        .background(color, PaperShape)
        .clip(PaperShape)
        .drawBehind {
            drawRect(
                Brush.radialGradient(
                    ParchmentDefaults.PAPER_AGING_START to Color.Transparent,
                    1f to aging,
                    center = center,
                    radius = hypot(size.width, size.height) / 2
                )
            )
        }
}

/**
 * A [ParchmentBottomSheet]'s outline: the scroll roll across its top, rounded at both ends (see
 * [ParchmentScrollRoll]), joined from the roll's middle down to the sheet unrolled below it - so
 * beside the roll's upper half, whatever is behind the sheet shows. The roll's start end sticks out
 * past the sheet's side by [ParchmentDefaults.ScrollRollOverhang].
 */
internal object ScrollSheetShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val rollHeight = with(density) { ParchmentDefaults.ScrollRollHeight.toPx() }
        val capWidth = with(density) { ParchmentDefaults.ScrollRollCapWidth.toPx() }
        val roll = Path().apply {
            addRoundRect(RoundRect(0f, 0f, size.width, rollHeight, CornerRadius(capWidth / 2, rollHeight / 2)))
        }
        val overhang = with(density) { ParchmentDefaults.ScrollRollOverhang.toPx() }
        val sheetLeft = if (layoutDirection == LayoutDirection.Rtl) 0f else overhang
        val sheetRight = if (layoutDirection == LayoutDirection.Rtl) size.width - overhang else size.width
        val sheet = Path().apply { addRect(Rect(sheetLeft, rollHeight / 2, sheetRight, size.height)) }
        return Outline.Generic(Path().apply { op(roll, sheet, PathOperation.Union) })
    }
}

/**
 * The rolled-up rest of a scroll, across the top of a [ParchmentBottomSheet]: a paper cylinder in
 * the sheet's color, rounded at both ends - shaded at its top and bottom, lit just above the
 * middle ([MaterialTheme.colorScheme.surfaceBright]) all the way round its ends; its end one seen
 * end-on, showing the paper wound into a spiral. Decoration only - TalkBack skips it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ParchmentScrollRoll() {
    val paper = BottomSheetDefaults.ContainerColor
    val colors = MaterialTheme.colorScheme
    val shade = colors.scrim
    val highlight = colors.surfaceBright
    val curl = colors.outline
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = AppSpacing.m)
            .height(ParchmentDefaults.ScrollRollHeight)
            .clearAndSetSemantics { }
            .drawBehind {
                // Its spiral end at the sheet's end side: the right, or the left in RTL.
                drawScrollRoll(
                    length = size.width,
                    thickness = size.height,
                    spiralAtStart = layoutDirection == LayoutDirection.Rtl,
                    paper = paper,
                    shade = shade,
                    highlight = highlight,
                    curl = curl
                )
            }
    )
}

/**
 * Parchment's rolled-up paper, as drawn by [ParchmentScrollRoll] and a swiped list row (see
 * parchmentRollReveal): a cylinder lying along x from the origin, [length] long and [thickness]
 * thick, in [paper] - rounded at both ends, shaded along its two long sides, lit ([highlight]) just
 * past the first - with one end seen end-on, a shaded face showing the paper wound into a spiral
 * in [curl]: the end at x = 0 when [spiralAtStart], else the one at [length]. With
 * [backEndOutside], the other end - only the back of the paper seen there - runs straight to its
 * edge of the bounds and rounds off just past it, by half the end's width, instead of within them.
 * Callers place and turn it; its ends keep the sheet roll's proportions at any [thickness].
 */
internal fun DrawScope.drawScrollRoll(
    length: Float,
    thickness: Float,
    spiralAtStart: Boolean,
    paper: Color,
    shade: Color,
    highlight: Color,
    curl: Color,
    backEndOutside: Boolean = false
) {
    val capWidth = thickness * (ParchmentDefaults.ScrollRollCapWidth / ParchmentDefaults.ScrollRollHeight)
    val stroke = ParchmentDefaults.HairlineWidth.toPx()
    // The cylinder: paper, rounded by light and shade, within its rounded ends - whatever is
    // behind it shows beside them.
    val backOverhang = if (backEndOutside) capWidth / 2 else 0f
    val rollTopLeft = Offset(if (spiralAtStart) 0f else -backOverhang, 0f)
    val rollSize = Size(length + backOverhang, thickness)
    val ends = CornerRadius(capWidth / 2, thickness / 2)
    drawRoundRect(paper, rollTopLeft, rollSize, ends)
    drawRoundRect(
        Brush.verticalGradient(
            0f to shade.copy(alpha = ParchmentDefaults.SCROLL_SHADE_ALPHA),
            0.3f to highlight,
            0.6f to Color.Transparent,
            1f to shade.copy(alpha = ParchmentDefaults.SCROLL_SHADE_ALPHA),
            startY = 0f,
            endY = thickness
        ),
        rollTopLeft,
        rollSize,
        ends
    )
    // The end seen end-on: a shaded face with the paper wound into a spiral, from its loose end on
    // the outside in toward the middle.
    val capTopLeft = Offset(if (spiralAtStart) 0f else length - capWidth, 0f)
    val capSize = Size(capWidth, thickness)
    drawOval(paper, capTopLeft, capSize)
    drawOval(shade.copy(alpha = ParchmentDefaults.SCROLL_CAP_ALPHA), capTopLeft, capSize)
    val center = capTopLeft + Offset(capWidth / 2, thickness / 2)
    val radiusX = (capWidth / 2 - stroke / 2).coerceAtLeast(0f)
    val radiusY = (thickness / 2 - stroke / 2).coerceAtLeast(0f)
    val turns = ParchmentDefaults.SCROLL_CURL_TURNS
    // The way the end face points: toward its own end of the roll - mirroring the spiral.
    val outward = if (spiralAtStart) -1f else 1f
    // The spiral's loose end: this far round from the top, toward the outer side.
    val looseEnd = -PI.toFloat() / 2 + outward * ParchmentDefaults.SCROLL_CURL_LOOSE_END_DEGREES * PI.toFloat() / 180
    val steps = turns * ParchmentDefaults.SCROLL_CURL_STEPS_PER_TURN
    val spiral = Path()
    for (step in 0..steps) {
        val progress = step.toFloat() / steps
        // Archimedean: the radius shrinks evenly with every turn, down to the core.
        val radius = 1f - progress * (1f - ParchmentDefaults.SCROLL_CURL_CORE)
        // Winding from its loose end - on the outer side, up near the top, where the transparent
        // corner beside it ends - over the top and on inward.
        val angle = looseEnd - outward * progress * turns * 2 * PI.toFloat()
        val x = center.x + radiusX * radius * cos(angle)
        val y = center.y + radiusY * radius * sin(angle)
        if (step == 0) spiral.moveTo(x, y) else spiral.lineTo(x, y)
    }
    drawPath(spiral, curl, style = Stroke(width = stroke))
}

/**
 * The Parchment pop-up menu: Material3's menu and colors on square-cut corners, framed by a
 * hairline [MaterialTheme.colorScheme.outlineVariant] rule. Items stay Material's.
 */
@Composable
fun ParchmentDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        shape = ParchmentShape,
        border = BorderStroke(ParchmentDefaults.HairlineWidth, MaterialTheme.colorScheme.outlineVariant),
        content = content
    )
}

@Preview
@Composable
private fun ParchmentAlertDialogPreview() {
    AppTheme(themeConfig = ThemeConfig(palette = ColorPaletteOption.Parchment, uiStyle = UiStyleOption.Parchment)) {
        ParchmentAlertDialog(
            onDismissRequest = {},
            confirmButton = { TextButton(onClick = {}) { Text("Merge") } },
            modifier = Modifier,
            dismissButton = { TextButton(onClick = {}) { Text("Cancel") } },
            icon = null,
            title = { Text("Import todos") },
            text = { Text("Add the backup's todos to yours, or replace yours with them?") },
            contentPadding = PaddingValues(AppSpacing.xl),
            buttonsTopSpacing = AppSpacing.xl,
            topDecoration = null,
            topDecorationOverhang = 0.dp,
            bottomDecoration = null,
            bottomDecorationHeight = 0.dp,
            properties = DialogProperties()
        )
    }
}
