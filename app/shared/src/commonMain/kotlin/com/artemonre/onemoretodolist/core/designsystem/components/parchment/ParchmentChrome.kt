package com.artemonre.onemoretodolist.core.designsystem.components.parchment

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarDefaults
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.artemonre.onemoretodolist.core.designsystem.components.AppStat
import com.artemonre.onemoretodolist.core.designsystem.components.FabMenuItem
import com.artemonre.onemoretodolist.core.designsystem.components.material.FAB_TRIGGER_SIZE
import com.artemonre.onemoretodolist.core.designsystem.components.material.FabMenuLayout
import com.artemonre.onemoretodolist.core.designsystem.components.material.FabMenuTriggerIcon
import com.artemonre.onemoretodolist.core.designsystem.components.material.fabMenuTriggerClicks
import com.artemonre.onemoretodolist.core.designsystem.theme.AppSpacing
import com.artemonre.onemoretodolist.core.designsystem.theme.AppTheme
import com.artemonre.onemoretodolist.core.theme.domain.ThemeConfig
import com.artemonre.onemoretodolist.core.theme.domain.ThemeMode
import com.artemonre.onemoretodolist.core.theme.domain.UiStyleOption
import onemoretodolist.app.shared.generated.resources.Res
import onemoretodolist.app.shared.generated.resources.stat_label_value
import org.jetbrains.compose.resources.stringResource

/**
 * The Parchment FAB look: a round wax seal in Material's FAB color, raised by a shadow, with its
 * edge pressed darker and an embossed rim just inside it - both in the FAB's own content color.
 */
@Composable
private fun Modifier.parchmentSeal(): Modifier {
    val container = FloatingActionButtonDefaults.containerColor
    val rim = contentColorFor(container)
    return this
        .size(FAB_TRIGGER_SIZE)
        .shadow(ParchmentDefaults.SealElevation, CircleShape)
        .clip(CircleShape)
        .background(container)
        .drawWithContent {
            // The pressed edge: clear in the middle, the rim color toward the outside.
            drawCircle(
                Brush.radialGradient(
                    0.6f to Color.Transparent,
                    1f to rim.copy(alpha = ParchmentDefaults.SEAL_EDGE_ALPHA)
                )
            )
            val inset = ParchmentDefaults.SealRingInset.toPx()
            drawCircle(
                color = rim.copy(alpha = ParchmentDefaults.SEAL_RIM_ALPHA),
                radius = size.minDimension / 2 - inset,
                style = Stroke(width = ParchmentDefaults.HairlineWidth.toPx())
            )
            drawContent()
        }
}

/** A Parchment floating action button: a wax seal. */
@Composable
fun ParchmentFab(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .parchmentSeal()
            .clickable(onClick = onClick, role = Role.Button),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = contentColorFor(FloatingActionButtonDefaults.containerColor)
        )
    }
}

/** The Parchment FAB menu: the shared menu layout with a [ParchmentFab]-styled trigger. */
@Composable
fun ParchmentFabMenu(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onClick: () -> Unit,
    icon: ImageVector,
    items: List<FabMenuItem>,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    FabMenuLayout(expanded, onExpandedChange, items, modifier) {
        Box(
            modifier = Modifier
                .parchmentSeal()
                .fabMenuTriggerClicks(expanded, onExpandedChange, onClick),
            contentAlignment = Alignment.Center
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColorFor(FloatingActionButtonDefaults.containerColor)) {
                FabMenuTriggerIcon(icon, contentDescription, expanded)
            }
        }
    }
}

/**
 * The Parchment navigation bar: Material3's compact bar and colors, with a dashed tooled border
 * along its top edge.
 */
@Composable
fun <T> ParchmentNavigationBar(
    items: List<T>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    icon: (T) -> ImageVector,
    label: (T) -> String,
    modifier: Modifier = Modifier
) {
    val borderColor = MaterialTheme.colorScheme.outline
    ShortNavigationBar(
        modifier = modifier.drawBehind {
            val stroke = ParchmentDefaults.HairlineWidth.toPx()
            val dash = ParchmentDefaults.DashLength.toPx()
            drawLine(
                color = borderColor,
                start = Offset(0f, stroke / 2),
                end = Offset(size.width, stroke / 2),
                strokeWidth = stroke,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash))
            )
        },
        containerColor = ShortNavigationBarDefaults.containerColor
    ) {
        items.forEachIndexed { index, item ->
            ShortNavigationBarItem(
                selected = index == selectedIndex,
                onClick = { onItemSelected(index) },
                // The label below already names the item - a description here would be read twice.
                icon = { Icon(imageVector = icon(item), contentDescription = null) },
                label = { Text(text = label(item)) }
            )
        }
    }
}

/**
 * The Parchment stats card, written on the surface: headed `§ TITLE` in Cinzel, with a rule
 * under the heading, the stats in ruled columns - label above a big number - and a heavier rule
 * closing it. TalkBack reads the title and each "label value" as given, without the glyph.
 */
@Composable
fun ParchmentStatsCard(
    title: String,
    stats: List<AppStat>,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.clearAndSetSemantics {
                contentDescription = title
                heading()
            },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = ParchmentDefaults.SECTION_GLYPH,
                style = MaterialTheme.typography.titleLarge,
                color = colors.primary
            )
            Spacer(Modifier.width(AppSpacing.s))
            Text(text = title, style = parchmentTitleStyle(MaterialTheme.typography.titleLarge))
        }
        HorizontalDivider(
            modifier = Modifier.padding(top = AppSpacing.s),
            thickness = ParchmentDefaults.HairlineWidth,
            color = colors.outlineVariant
        )
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            stats.forEachIndexed { index, stat ->
                if (index > 0) {
                    VerticalDivider(
                        modifier = Modifier.fillMaxHeight().padding(vertical = AppSpacing.s),
                        thickness = ParchmentDefaults.HairlineWidth,
                        color = colors.outlineVariant
                    )
                }
                val spoken = stringResource(Res.string.stat_label_value, stat.label, stat.value)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clearAndSetSemantics { contentDescription = spoken }
                        .padding(vertical = AppSpacing.s, horizontal = AppSpacing.xs),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = stat.label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    Text(
                        text = stat.value.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        HorizontalDivider(thickness = ParchmentDefaults.UnderlineWidth, color = colors.outlineVariant)
    }
}

@Preview(widthDp = 360, heightDp = 360)
@Composable
private fun ParchmentChromePreview() {
    ParchmentChromePreviewContent(ThemeMode.Light)
}

@Preview(widthDp = 360, heightDp = 360)
@Composable
private fun ParchmentChromeDarkPreview() {
    ParchmentChromePreviewContent(ThemeMode.Dark)
}

@Composable
private fun ParchmentChromePreviewContent(mode: ThemeMode) {
    AppTheme(themeConfig = ThemeConfig(mode = mode, uiStyle = UiStyleOption.Parchment)) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.l), modifier = Modifier.padding(AppSpacing.s)) {
            ParchmentStatsCard(
                title = "Completed todos",
                stats = listOf(AppStat("Today", 0), AppStat("This week", 1), AppStat("This month", 27)),
                modifier = Modifier.fillMaxWidth()
            )
            ParchmentFab(onClick = {}, icon = Icons.Filled.Add)
            ParchmentNavigationBar(
                items = listOf("Todo", "Settings"),
                selectedIndex = 0,
                onItemSelected = {},
                icon = { Icons.Filled.Add },
                label = { it }
            )
        }
    }
}
