package com.artemonre.onemoretodolist.core.designsystem.components.holo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.artemonre.onemoretodolist.core.designsystem.theme.AppSpacing
import com.artemonre.onemoretodolist.core.designsystem.theme.AppTheme
import com.artemonre.onemoretodolist.core.designsystem.theme.HueRainbowBrush
import com.artemonre.onemoretodolist.core.designsystem.theme.MAX_HUE
import com.artemonre.onemoretodolist.core.designsystem.theme.seedColorForHue
import com.artemonre.onemoretodolist.core.theme.domain.ThemeConfig
import com.artemonre.onemoretodolist.core.theme.domain.ThemeMode
import com.artemonre.onemoretodolist.core.theme.domain.UiStyleOption

// The track: an outlined pill, filled up to the thumb with no gap around it.
private val TrackHeight = 12.dp
// The thumb: Material's upright handle, a little wider so its shine has room to show.
private val ThumbWidth = 8.dp
private val ThumbHeight = 44.dp
private val ThumbShape = RoundedCornerShape(ThumbWidth / 2)

/**
 * Holo's slider: an outlined pill of a track in the primary color, filled with it up to the thumb
 * and empty after it, and Material's upright handle for a thumb, lit like the Holo FAB - its fill
 * fading into the surface, a bright edge, and a glow. [trackBrush] replaces the fill (e.g. a hue
 * rainbow, still only up to the thumb), [thumbColor] the thumb's fill.
 */
@Composable
fun HoloSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    trackBrush: Brush? = null,
    thumbColor: Color? = null
) {
    val colors = MaterialTheme.colorScheme
    val glow = colors.brightPrimary()
    val thumbFill = Brush.verticalGradient(listOf(thumbColor ?: colors.primary, colors.surface))
    val outline = colors.primary
    val fill = trackBrush ?: SolidColor(colors.primary)
    // Custom thumb and track need the SliderState overload - kept in step with [value] the same way
    // Material's own value-based Slider does it.
    val state = remember(valueRange) { SliderState(value = value, trackRange = valueRange) }
    state.value = value
    Slider(
        state = state,
        onValueChange = onValueChange,
        modifier = modifier,
        thumb = {
            Box(
                modifier = Modifier
                    .size(width = ThumbWidth, height = ThumbHeight)
                    .shadow(HoloDefaults.FabGlowElevation, ThumbShape, ambientColor = glow, spotColor = glow)
                    .clip(ThumbShape)
                    .background(thumbFill)
                    .border(HoloDefaults.ThinBorderWidth, glow, ThumbShape)
            )
        },
        track = {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(TrackHeight)
            ) {
                val border = HoloDefaults.BorderWidth.toPx()
                val radius = CornerRadius(size.height / 2)
                val pill = Path().apply { addRoundRect(RoundRect(0f, 0f, size.width, size.height, radius)) }
                // Read here, in the draw phase, so dragging only redraws the track.
                val range = state.trackRange
                val fraction = ((state.value - range.start) / (range.endInclusive - range.start)).coerceIn(0f, 1f)
                // The fill is laid over the whole track and only cut off at the thumb, so a rainbow
                // keeps every hue at its own place instead of squeezing into the filled part.
                clipPath(pill) {
                    clipRect(right = size.width * fraction) {
                        drawRect(brush = fill)
                    }
                }
                drawRoundRect(
                    color = outline,
                    topLeft = Offset(border / 2, border / 2),
                    size = Size(size.width - border, size.height - border),
                    cornerRadius = CornerRadius((size.height - border) / 2),
                    style = Stroke(border)
                )
            }
        }
    )
}

@Preview(widthDp = 320, heightDp = 200)
@Composable
private fun HoloSliderPreview() {
    HoloSliderPreviewContent(ThemeMode.Light)
}

@Preview(widthDp = 320, heightDp = 200)
@Composable
private fun HoloSliderDarkPreview() {
    HoloSliderPreviewContent(ThemeMode.Dark)
}

@Composable
private fun HoloSliderPreviewContent(mode: ThemeMode) {
    AppTheme(themeConfig = ThemeConfig(mode = mode, uiStyle = UiStyleOption.Holo)) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.m), modifier = Modifier.padding(AppSpacing.l)) {
            var plain by remember { mutableFloatStateOf(0.3f) }
            HoloSlider(value = plain, onValueChange = { plain = it }, modifier = Modifier.fillMaxWidth())
            var hue by remember { mutableFloatStateOf(MAX_HUE * 0.6f) }
            HoloSlider(
                value = hue,
                onValueChange = { hue = it },
                modifier = Modifier.fillMaxWidth(),
                valueRange = 0f..MAX_HUE,
                trackBrush = HueRainbowBrush,
                thumbColor = seedColorForHue(hue)
            )
        }
    }
}
