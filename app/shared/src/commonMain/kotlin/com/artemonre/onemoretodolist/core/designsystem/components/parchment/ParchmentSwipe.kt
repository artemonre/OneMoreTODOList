package com.artemonre.onemoretodolist.core.designsystem.components.parchment

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInRoot
import kotlin.math.abs
import kotlin.math.min

/**
 * Parchment's swipe on a list row: the row doesn't move - its paper rolls up from the edge being
 * swiped toward the middle, the rolled-up part standing over the text as the same roll the bottom
 * sheet has ([drawScrollRoll]), and whatever is under the row shows in the space the paper has
 * left. The text stays where it is, hidden where the paper has gone and where the roll lies on it.
 *
 * Behind the roll's outer half - the side the paper has left - lies [revealedColor], the color of
 * what the swipe uncovers, so the corner beside its spiral end shows that rather than the page.
 * Its other end, where only the back of the paper shows, rounds off just past the row's edge.
 *
 * The roll's spiral end faces the middle of the screen, so it's seen from there: at its bottom
 * for a row in the screen's top half, at its top for one in the bottom half - the bottom when
 * the row's place isn't known yet.
 *
 * [offset] is the swipe's distance, as the moving row's x offset would be: negative rolls the paper
 * in from the right edge, positive from the left. Read only while drawing, so a swipe redraws
 * the row without recomposing it.
 */
@Composable
internal fun Modifier.parchmentRollReveal(revealedColor: Color, offset: () -> Float): Modifier {
    val colors = MaterialTheme.colorScheme
    val paper = colors.surface
    val shade = colors.scrim
    val highlight = colors.surfaceBright
    val curl = colors.outline
    // Where the row is, looked up while drawing - holding it in state would recompose the row
    // on every scroll.
    val placement = remember { RowPlacement() }
    return onPlaced { placement.coordinates = it }.drawWithContent {
        val swiped = offset()
        if (swiped == 0f) {
            drawContent()
            return@drawWithContent
        }
        val rolledUp = abs(swiped).coerceAtMost(size.width)
        // The roll starts as a sliver and fills out to its full thickness as the paper winds on.
        val diameter = min(ParchmentDefaults.ScrollRollHeight.toPx(), rolledUp)
        val fromRight = swiped < 0f
        // Where the flat paper now ends, and the roll's middle - the flat paper runs on under its
        // inner half, what the swipe uncovered lies under its outer one.
        val edge = if (fromRight) size.width - rolledUp else rolledUp
        val rollMiddle = if (fromRight) edge - diameter / 2 else edge + diameter / 2
        clipRect(
            left = if (fromRight) 0f else rollMiddle,
            right = if (fromRight) rollMiddle else size.width
        ) {
            this@drawWithContent.drawContent()
        }
        drawRect(
            revealedColor,
            topLeft = Offset(min(rollMiddle, edge), 0f),
            size = Size(diameter / 2, size.height)
        )
        // Stood upright: the roll's length runs from the row's bottom (its start) to its top,
        // its lit side toward the left.
        translate(left = if (fromRight) edge - diameter else edge, top = size.height) {
            rotate(degrees = -90f, pivot = Offset.Zero) {
                drawScrollRoll(
                    length = size.height,
                    thickness = diameter,
                    spiralAtStart = placement.inTopHalf(),
                    paper = paper,
                    shade = shade,
                    highlight = highlight,
                    curl = curl,
                    backEndOutside = true
                )
            }
        }
    }
}

/** A row's place on screen, kept for drawing (see [parchmentRollReveal]). */
private class RowPlacement {
    var coordinates: LayoutCoordinates? = null

    /** Whether the row's middle is in the top half of the screen - or, unplaced, true. */
    fun inTopHalf(): Boolean {
        val row = coordinates?.takeIf { it.isAttached } ?: return true
        val middle = row.positionInRoot().y + row.size.height / 2f
        return middle <= row.findRootCoordinates().size.height / 2f
    }
}
