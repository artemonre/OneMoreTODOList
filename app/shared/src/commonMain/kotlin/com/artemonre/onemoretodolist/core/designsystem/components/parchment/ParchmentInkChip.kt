package com.artemonre.onemoretodolist.core.designsystem.components.parchment

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.artemonre.onemoretodolist.core.designsystem.components.material.ChipGroupLayout
import com.artemonre.onemoretodolist.core.designsystem.theme.AppSpacing
import com.artemonre.onemoretodolist.core.designsystem.theme.AppTheme
import com.artemonre.onemoretodolist.core.theme.domain.ThemeConfig
import com.artemonre.onemoretodolist.core.theme.domain.ThemeMode
import com.artemonre.onemoretodolist.core.theme.domain.UiStyleOption
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// The hand-drawn oval: how far past its start the pen keeps going (so the ends overlap instead of
// meeting), how much the loop widens over the stroke (so the tail passes outside the start rather
// than on top of it), how wavy the line is, and how far it's tilted - every ring a bit different.
private const val INK_OVERSHOOT_DEGREES = 30f
private const val INK_SPIRAL = 0.08f
private const val INK_WOBBLE = 0.04f
private const val INK_MAX_TILT_DEGREES = 4f
// Where the pen starts: upper left, like most people start circling a word.
private const val INK_START_DEGREES = 200f
private const val INK_POINTS = 64
private const val INK_DRAW_MILLIS = 320
private const val INK_FADE_MILLIS = 160

/**
 * A Parchment chip: just its label on the page, circled in ink ([MaterialTheme.colorScheme.primary])
 * when [selected] - the oval draws itself in when picked and fades when another one is. Label
 * colors are Material3's filter-chip ones, selected in bold.
 */
@Composable
internal fun ParchmentInkChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val chipColors = FilterChipDefaults.filterChipColors()
    val inkColor = MaterialTheme.colorScheme.primary
    // Drawn: how much of the oval the pen has covered. Shown: its opacity, for fading it out.
    val drawn = remember { Animatable(if (selected) 1f else 0f) }
    val shown = remember { Animatable(if (selected) 1f else 0f) }
    LaunchedEffect(selected) {
        if (selected) {
            if (drawn.value < 1f || shown.value < 1f) {
                shown.snapTo(1f)
                drawn.snapTo(0f)
                drawn.animateTo(1f, tween(INK_DRAW_MILLIS))
            }
        } else {
            shown.animateTo(0f, tween(INK_FADE_MILLIS))
            drawn.snapTo(0f)
        }
    }
    // Each label gets its own ring, the same one every time.
    val seed = label.hashCode()
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .drawWithCache {
                val ring = inkRing(size, ParchmentDefaults.UnderlineWidth.toPx(), seed)
                val measure = PathMeasure().apply { setPath(ring, forceClosed = false) }
                val partial = Path()
                val stroke = Stroke(
                    width = ParchmentDefaults.UnderlineWidth.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
                onDrawBehind {
                    // Read here, in the draw phase, so the ink animates without recomposing.
                    if (shown.value > 0f && drawn.value > 0f) {
                        partial.reset()
                        measure.getSegment(0f, measure.length * drawn.value, partial, startWithMoveTo = true)
                        drawPath(partial, inkColor.copy(alpha = inkColor.alpha * shown.value), style = stroke)
                    }
                }
            }
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .defaultMinSize(minHeight = ParchmentDefaults.TabHeight)
            .padding(horizontal = if (compact) AppSpacing.m else AppSpacing.l)
    ) {
        Text(
            text = label,
            maxLines = 1,
            color = if (selected) chipColors.selectedLabelColor else chipColors.labelColor,
            style = if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

/**
 * A loose hand-drawn oval filling [size] (less [strokeWidth], so the line stays inside): a slightly
 * wavy, tilted, widening loop that runs past its start. [seed] varies the waves and tilt.
 */
private fun inkRing(size: Size, strokeWidth: Float, seed: Int): Path {
    val centerX = size.width / 2
    val centerY = size.height / 2
    // The loop ends INK_SPIRAL wider than it starts, so it starts that much smaller to still fit.
    val fit = 1f / (1f + INK_SPIRAL + INK_WOBBLE)
    val radiusX = (size.width / 2 - strokeWidth) * fit
    val radiusY = (size.height / 2 - strokeWidth) * fit
    val phase = (abs(seed) % 360) * PI.toFloat() / 180f
    val tilt = ((abs(seed / 360) % 200) / 100f - 1f) * INK_MAX_TILT_DEGREES * PI.toFloat() / 180f
    val start = INK_START_DEGREES * PI.toFloat() / 180f
    val sweep = (360f + INK_OVERSHOOT_DEGREES) * PI.toFloat() / 180f
    return Path().apply {
        for (i in 0..INK_POINTS) {
            val t = i.toFloat() / INK_POINTS
            val angle = start + sweep * t
            val scale = 1f + INK_SPIRAL * t + INK_WOBBLE * sin(2 * angle + phase)
            val x = radiusX * scale * cos(angle)
            val y = radiusY * scale * sin(angle)
            val px = centerX + x * cos(tilt) - y * sin(tilt)
            val py = centerY + x * sin(tilt) + y * cos(tilt)
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
    }
}

@Preview(widthDp = 320, heightDp = 160)
@Composable
private fun ParchmentInkChipPreview() {
    ParchmentInkChipPreviewContent(ThemeMode.Light)
}

@Preview(widthDp = 320, heightDp = 160)
@Composable
private fun ParchmentInkChipDarkPreview() {
    ParchmentInkChipPreviewContent(ThemeMode.Dark)
}

@Composable
private fun ParchmentInkChipPreviewContent(mode: ThemeMode) {
    AppTheme(themeConfig = ThemeConfig(mode = mode, uiStyle = UiStyleOption.Parchment)) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.m), modifier = Modifier.padding(AppSpacing.l)) {
            var selected by remember { mutableStateOf("Serif") }
            ChipGroupLayout(singleLine = true) {
                listOf("Default", "Serif", "Monospace").forEach { option ->
                    ParchmentInkChip(
                        selected = option == selected,
                        onClick = { selected = option },
                        label = option,
                        compact = false
                    )
                }
            }
        }
    }
}
