package com.artemonre.onemoretodolist.core.designsystem.components.parchment

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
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
import com.artemonre.onemoretodolist.core.theme.domain.defaultPalette

// The track: one unbroken rule with round ends, a heavier version of the dividers' hairline.
private val TrackWidth = 8.dp
// The thumb: a bookmark ribbon laid across the rule, its end cut into a swallowtail.
private val RibbonWidth = 16.dp
private val RibbonHeight = 32.dp
// The ribbon hangs this far below centered on the rule, so more of it falls under the line than
// above it - about a quarter of its height.
private val RibbonDrop = 8.dp
// How deep the swallowtail's notch cuts in, as a fraction of the ribbon's width (half: a 45° cut).
private const val RIBBON_NOTCH_FRACTION = 0.5f
// While held, the ribbon is picked up off the page: a little bigger, with a shadow under it.
private const val RIBBON_LIFT_SCALE = 1.2f
private val RibbonLiftElevation = 8.dp

private val RibbonShape = GenericShape { size, _ ->
    val notchDepth = size.width * RIBBON_NOTCH_FRACTION
    moveTo(0f, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width, size.height)
    lineTo(size.width / 2, size.height - notchDepth)
    lineTo(0f, size.height)
    close()
}

/**
 * Parchment's slider: a single thick rule in the dividers' color - no filled and unfilled halves -
 * with a bookmark ribbon for a thumb, in the primary color, inked round in the fleurons' color.
 * Holding it lifts the ribbon off the page; letting go sets it back down. [trackBrush] repaints
 * the rule (e.g. a hue rainbow), [thumbColor] the ribbon.
 */
@Composable
fun ParchmentSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    trackBrush: Brush? = null,
    thumbColor: Color? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val dragged by interactionSource.collectIsDraggedAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    // Read only inside graphicsLayer, so lifting redraws the ribbon without recomposing it.
    val lift = animateFloatAsState(
        targetValue = if (dragged || pressed) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
    )
    val ribbonColor = thumbColor ?: MaterialTheme.colorScheme.primary
    val inkColor = MaterialTheme.colorScheme.outline
    val ruleBrush = trackBrush ?: SolidColor(MaterialTheme.colorScheme.outlineVariant)
    // Custom thumb and track need the SliderState overload - kept in step with [value] the same way
    // Material's own value-based Slider does it.
    val state = remember(valueRange) { SliderState(value = value, trackRange = valueRange) }
    state.value = value
    Slider(
        state = state,
        onValueChange = onValueChange,
        interactionSource = interactionSource,
        modifier = modifier,
        thumb = {
            Box(
                modifier = Modifier
                    .offset(y = RibbonDrop)
                    .size(width = RibbonWidth, height = RibbonHeight)
                    .graphicsLayer {
                        val scale = 1f + (RIBBON_LIFT_SCALE - 1f) * lift.value
                        scaleX = scale
                        scaleY = scale
                        shadowElevation = RibbonLiftElevation.toPx() * lift.value
                        shape = RibbonShape
                        clip = true
                    }
                    .background(ribbonColor, RibbonShape)
                    .border(ParchmentDefaults.HairlineWidth, inkColor, RibbonShape)
            )
        },
        track = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(TrackWidth)
                    .background(ruleBrush, CircleShape)
            )
        }
    )
}

@Preview(widthDp = 320, heightDp = 200)
@Composable
private fun ParchmentSliderPreview() {
    ParchmentSliderPreviewContent(ThemeMode.Light)
}

@Preview(widthDp = 320, heightDp = 200)
@Composable
private fun ParchmentSliderDarkPreview() {
    ParchmentSliderPreviewContent(ThemeMode.Dark)
}

@Composable
private fun ParchmentSliderPreviewContent(mode: ThemeMode) {
    AppTheme(themeConfig = ThemeConfig(mode = mode, palette = UiStyleOption.Parchment.defaultPalette, uiStyle = UiStyleOption.Parchment)) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.m), modifier = Modifier.padding(AppSpacing.l)) {
            var plain by remember { mutableFloatStateOf(0.3f) }
            ParchmentSlider(value = plain, onValueChange = { plain = it }, modifier = Modifier.fillMaxWidth())
            var hue by remember { mutableFloatStateOf(MAX_HUE * 0.6f) }
            ParchmentSlider(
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
