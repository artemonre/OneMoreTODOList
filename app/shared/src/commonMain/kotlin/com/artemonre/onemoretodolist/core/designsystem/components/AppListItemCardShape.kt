package com.artemonre.onemoretodolist.core.designsystem.components

import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.RectangleShape
import com.artemonre.onemoretodolist.core.designsystem.components.holo.HoloCardShape
import com.artemonre.onemoretodolist.core.designsystem.theme.LocalUiStyle
import com.artemonre.onemoretodolist.core.theme.domain.UiStyleOption

/**
 * The corner [Shape] of [AppListItemCard] for the current [LocalUiStyle] - kept in sync with it
 * so callers that draw behind/around the card (e.g. a swipe-reveal background) can match its
 * corners exactly instead of guessing a fixed radius.
 */
@Composable
fun appListItemCardShape(): Shape = when (LocalUiStyle.current) {
    // The Material card is an ElevatedCard - match its shape, not the plain Card's.
    UiStyleOption.Material -> CardDefaults.elevatedShape
    UiStyleOption.Holo -> HoloCardShape
    // Parchment rows are plain rectangles, edge to edge.
    UiStyleOption.Parchment -> RectangleShape
}
