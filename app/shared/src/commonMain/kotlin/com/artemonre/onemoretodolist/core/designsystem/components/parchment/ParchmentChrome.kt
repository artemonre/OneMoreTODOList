package com.artemonre.onemoretodolist.core.designsystem.components.parchment

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.keyframes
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
import androidx.compose.material3.ShortNavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.PI
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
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
 * The outline of poured wax: a circle whose edge swells and dips unevenly, as wax spreads before
 * it sets. Fixed (not random), so the seal looks the same on every frame and every screen.
 */
private object WaxSealShape : Shape {
    private const val POINTS = 96
    // How far the edge dips in from the full radius, as a fraction of it.
    private const val WOBBLE_DEPTH = 0.07f

    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val radius = size.minDimension / 2
        val cx = size.width / 2
        val cy = size.height / 2
        val path = Path()
        for (i in 0..POINTS) {
            val angle = 2 * PI * i / POINTS
            // Two out-of-step ripples, normalized to 0..1 - irregular without looking jagged.
            val wobble = 0.5 + 0.3 * sin(5 * angle) + 0.2 * sin(9 * angle + 1.3)
            val r = radius * (1 - WOBBLE_DEPTH * wobble.toFloat())
            val x = cx + r * cos(angle).toFloat()
            val y = cy + r * sin(angle).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}

/**
 * The Parchment FAB look: a blob of wax in Material's FAB color, raised by a shadow, its uneven
 * edge darkening as the wax thickens, with a round stamp pressed into the middle - shaded along
 * its upper-left rim and lit along its lower-right one. The light is the FAB's own content color,
 * the shading [MaterialTheme.colorScheme.scrim]. Callers draw it inside [ParchmentNightColors], so
 * the seal is the palette's dark FAB color (deep crimson in the Parchment palette) in light mode too.
 */
@Composable
private fun Modifier.parchmentSeal(): Modifier {
    val container = FloatingActionButtonDefaults.containerColor
    val light = contentColorFor(container)
    val shade = MaterialTheme.colorScheme.scrim
    return this
        .size(FAB_TRIGGER_SIZE)
        .shadow(ParchmentDefaults.SealElevation, WaxSealShape)
        .clip(WaxSealShape)
        .background(container)
        .drawWithContent {
            // The wax thickening toward its edge.
            drawRect(
                Brush.radialGradient(
                    0.6f to Color.Transparent,
                    1f to shade.copy(alpha = ParchmentDefaults.SEAL_SHADE_ALPHA)
                )
            )
            // The pressed stamp: a slightly darker disc, with a shaded rim where the light can't
            // reach into it and a lit rim opposite.
            val stampRadius = size.minDimension / 2 - ParchmentDefaults.SealStampInset.toPx()
            val rimWidth = ParchmentDefaults.SealRimWidth.toPx()
            val stampTopLeft = Offset(center.x - stampRadius, center.y - stampRadius)
            val stampSize = Size(stampRadius * 2, stampRadius * 2)
            drawCircle(shade.copy(alpha = ParchmentDefaults.SEAL_STAMP_ALPHA), stampRadius)
            drawArc(
                color = shade.copy(alpha = ParchmentDefaults.SEAL_SHADE_ALPHA),
                startAngle = 135f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = stampTopLeft,
                size = stampSize,
                style = Stroke(width = rimWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = light.copy(alpha = ParchmentDefaults.SEAL_LIGHT_ALPHA),
                startAngle = 315f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = stampTopLeft,
                size = stampSize,
                style = Stroke(width = rimWidth, cap = StrokeCap.Round)
            )
            drawContent()
        }
}

/**
 * The seal's response to a tap: it rocks back and forth around its horizontal axis a few times,
 * each swing smaller, settling flat - like a seal pressed onto the page.
 */
private class SealShake(private val scope: CoroutineScope) {
    val angle = Animatable(0f)

    fun start() {
        scope.launch {
            val max = ParchmentDefaults.SEAL_SHAKE_DEGREES
            angle.snapTo(0f)
            angle.animateTo(0f, keyframes {
                durationMillis = ParchmentDefaults.SEAL_SHAKE_MILLIS
                // Five nods, each reversing and only slowly shrinking, spread evenly over the
                // duration - each one eased, so the seal slows at the top of every swing.
                val step = durationMillis / 6
                max at step using FastOutSlowInEasing
                -max * 0.85f at step * 2 using FastOutSlowInEasing
                max * 0.65f at step * 3 using FastOutSlowInEasing
                -max * 0.45f at step * 4 using FastOutSlowInEasing
                max * 0.2f at step * 5 using FastOutSlowInEasing
            })
        }
    }
}

@Composable
private fun rememberSealShake(): SealShake {
    val scope = rememberCoroutineScope()
    return remember(scope) { SealShake(scope) }
}

// Read in the layer only, so the shake redraws the seal without recomposing it.
private fun Modifier.sealShake(shake: SealShake): Modifier = graphicsLayer {
    rotationX = shake.angle.value
    cameraDistance = ParchmentDefaults.SEAL_CAMERA_DISTANCE * density
}

/** A Parchment floating action button: a wax seal, rocking when tapped. */
@Composable
fun ParchmentFab(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String? = null,
    modifier: Modifier = Modifier
) {
    val shake = rememberSealShake()
    ParchmentNightColors {
        Box(
            modifier = modifier
                .sealShake(shake)
                .parchmentSeal()
                .clickable(role = Role.Button) {
                    shake.start()
                    onClick()
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = contentColorFor(FloatingActionButtonDefaults.containerColor)
            )
        }
    }
}

/** The Parchment FAB menu: the shared menu layout with a [ParchmentFab]-styled trigger, rocking when tapped. */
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
    val shake = rememberSealShake()
    FabMenuLayout(expanded, onExpandedChange, items, modifier) {
        ParchmentNightColors {
            Box(
                modifier = Modifier
                    .sealShake(shake)
                    .parchmentSeal()
                    .fabMenuTriggerClicks(
                        expanded = expanded,
                        onExpandedChange = { shake.start(); onExpandedChange(it) },
                        onClick = { shake.start(); onClick() }
                    ),
                contentAlignment = Alignment.Center
            ) {
                CompositionLocalProvider(LocalContentColor provides contentColorFor(FloatingActionButtonDefaults.containerColor)) {
                    FabMenuTriggerIcon(icon, contentDescription, expanded)
                }
            }
        }
    }
}

/**
 * The Parchment navigation bar: Material3's compact bar - a walnut dock, in the palette's dark
 * colors in light mode too (see [ParchmentNightColors]) - stitched along its top edge in gold
 * ([MaterialTheme.colorScheme.tertiary]). The selected item is picked out in the same gold, with
 * no indicator behind it.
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
    ParchmentNightColors {
        val gold = MaterialTheme.colorScheme.tertiary
        ShortNavigationBar(
            // Drawn over the bar - behind it, the bar's own background would cover the stitch.
            modifier = modifier.drawWithContent {
                drawContent()
                val stroke = ParchmentDefaults.StitchWidth.toPx()
                val dash = ParchmentDefaults.DashLength.toPx()
                val y = ParchmentDefaults.StitchInset.toPx() + stroke / 2
                drawLine(
                    color = gold.copy(alpha = ParchmentDefaults.STITCH_ALPHA),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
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
                    label = { Text(text = label(item)) },
                    colors = ShortNavigationBarItemDefaults.colors().copy(
                        selectedIconColor = gold,
                        selectedTextColorTopIconPosition = gold,
                        selectedTextColorStartIconPosition = gold,
                        selectedIndicatorColor = Color.Transparent
                    )
                )
            }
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
