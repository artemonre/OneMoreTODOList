package com.artemonre.onemoretodolist.core.designsystem.components

import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import com.artemonre.onemoretodolist.core.designsystem.components.parchment.parchmentRollReveal
import com.artemonre.onemoretodolist.core.designsystem.theme.LocalUiStyle
import com.artemonre.onemoretodolist.core.theme.domain.UiStyleOption
import kotlin.math.roundToInt

/**
 * How a swiped [AppListItemCard] uncovers what's behind it, for the current [LocalUiStyle] - put
 * on the card. [offset] is the swipe's distance (negative toward the start). Material and Holo
 * slide the card aside by it; Parchment keeps the card in place and rolls its paper up instead
 * (see [parchmentRollReveal]), showing [revealedColor] - the color of what the swipe uncovers -
 * beside the roll. Either way [offset] is read only in layout or drawing, never in
 * composition.
 */
@Composable
fun Modifier.appSwipeReveal(revealedColor: Color, offset: () -> Float): Modifier = when (LocalUiStyle.current) {
    UiStyleOption.Material, UiStyleOption.Holo -> offset { IntOffset(x = offset().roundToInt(), y = 0) }
    UiStyleOption.Parchment -> parchmentRollReveal(revealedColor, offset)
}

/**
 * Whether the actions a swipe uncovers go above the card rather than under it, for the current
 * [LocalUiStyle]: a card that slides away uncovers them (and stops taking their taps); one that
 * stays in place, like Parchment's, would keep catching taps meant for them unless they sit on
 * top. Only the actions themselves take taps there - everywhere else still reaches the card.
 */
@Composable
fun appSwipeActionsAboveCard(): Boolean = when (LocalUiStyle.current) {
    UiStyleOption.Material, UiStyleOption.Holo -> false
    UiStyleOption.Parchment -> true
}
