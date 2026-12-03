package com.artemonre.onemoretodolist.core.designsystem.components.parchment

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.artemonre.onemoretodolist.core.designsystem.components.AppListItemCardContentPadding
import com.artemonre.onemoretodolist.core.designsystem.components.appListItemCardHorizontalContentPadding
import com.artemonre.onemoretodolist.core.designsystem.theme.AppSpacing
import com.artemonre.onemoretodolist.core.designsystem.theme.AppTheme
import com.artemonre.onemoretodolist.core.theme.domain.ThemeConfig
import com.artemonre.onemoretodolist.core.theme.domain.ThemeMode
import com.artemonre.onemoretodolist.core.theme.domain.UiStyleOption

/**
 * Whether the content is on a row filled with a highlight color (see [ParchmentListItemCard]) -
 * where text drawn in its own color, like a tag's rubric, needs a patch of page behind it to stay
 * readable.
 */
internal val LocalParchmentRowHighlighted = staticCompositionLocalOf { false }

/**
 * A Parchment list row: written straight on the surface, with no card behind it - unless the
 * caller picks a [containerColor] (e.g. to draw attention to one row), which fills it as a plain
 * rectangle (and tells its content so, through [LocalParchmentRowHighlighted]). Placed edge to edge (see
 * [com.artemonre.onemoretodolist.core.designsystem.components.appListItemCardInset]), so that fill
 * spans the whole width; the content keeps the other styles' distance from the edges. Rows are separated by
 * [com.artemonre.onemoretodolist.core.designsystem.components.AppListItemDivider] rather than by
 * a card edge.
 */
@Composable
fun ParchmentListItemCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    containerColor: Color? = null,
    customActions: List<CustomAccessibilityAction> = emptyList(),
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .then(if (containerColor != null) Modifier.background(containerColor) else Modifier)
            .combinedClickable(onLongClick = onLongClick, onClick = onClick)
            .semantics { this.customActions = customActions }
            .padding(horizontal = appListItemCardHorizontalContentPadding(), vertical = AppListItemCardContentPadding)
    ) {
        if (containerColor != null) {
            // contentColorFor has no match for colors outside the scheme - fall back to onSurface.
            val onSurface = MaterialTheme.colorScheme.onSurface
            CompositionLocalProvider(
                LocalContentColor provides contentColorFor(containerColor).takeOrElse { onSurface },
                LocalParchmentRowHighlighted provides true
            ) {
                content()
            }
        } else {
            content()
        }
    }
}

/**
 * A static Parchment card for grouping non-interactive [content]: no background of its own -
 * the content is written on the surface and closed by a hairline rule beneath it. With no edge
 * to keep clear of, the content runs to the card's sides - only the gap above the rule remains.
 */
@Composable
fun ParchmentCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(modifier = modifier) {
        Box(modifier = Modifier.fillMaxWidth().padding(vertical = AppSpacing.s)) {
            content()
        }
        HorizontalDivider(thickness = ParchmentDefaults.HairlineWidth, color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Preview(widthDp = 280, heightDp = 200)
@Composable
private fun ParchmentCardsPreview() {
    ParchmentCardsPreviewContent(ThemeMode.Light)
}

@Preview(widthDp = 280, heightDp = 200)
@Composable
private fun ParchmentCardsDarkPreview() {
    ParchmentCardsPreviewContent(ThemeMode.Dark)
}

@Composable
private fun ParchmentCardsPreviewContent(mode: ThemeMode) {
    AppTheme(themeConfig = ThemeConfig(mode = mode, uiStyle = UiStyleOption.Parchment)) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.s), modifier = Modifier.padding(AppSpacing.s)) {
            ParchmentListItemCard(onClick = {}, modifier = Modifier.fillMaxWidth()) { Text("Money to Alexander!") }
            ParchmentFleuronDivider()
            ParchmentListItemCard(onClick = {}, modifier = Modifier.fillMaxWidth()) { Text("Browse time management presentation") }
            ParchmentFleuronDivider(end = true)
            ParchmentCard(modifier = Modifier.fillMaxWidth()) { Text("Section content") }
        }
    }
}
