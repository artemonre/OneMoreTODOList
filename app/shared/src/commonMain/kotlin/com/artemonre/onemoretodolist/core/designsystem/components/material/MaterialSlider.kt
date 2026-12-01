package com.artemonre.onemoretodolist.core.designsystem.components.material

import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/**
 * A stock Material3 [Slider]. [thumbColor], when given, colors the thumb and the filled part of
 * the track; otherwise the default colors.
 */
@Composable
fun MaterialSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    thumbColor: Color? = null
) {
    // The value-based Slider overload is deprecated - this keeps a SliderState in step with
    // [value] the same way that overload did.
    val state = remember(valueRange) { SliderState(value = value, trackRange = valueRange) }
    state.value = value
    Slider(
        state = state,
        onValueChange = onValueChange,
        colors = if (thumbColor != null) {
            SliderDefaults.colors(thumbColor = thumbColor, activeTrackColor = thumbColor)
        } else {
            SliderDefaults.colors()
        },
        modifier = modifier
    )
}
