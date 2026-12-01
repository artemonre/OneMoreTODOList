package com.artemonre.onemoretodolist.core.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.artemonre.onemoretodolist.core.designsystem.components.holo.HoloSlider
import com.artemonre.onemoretodolist.core.designsystem.components.material.MaterialSlider
import com.artemonre.onemoretodolist.core.designsystem.components.parchment.ParchmentSlider
import com.artemonre.onemoretodolist.core.designsystem.theme.LocalUiStyle
import com.artemonre.onemoretodolist.core.theme.domain.UiStyleOption

/**
 * A slider for the current [LocalUiStyle], falling back to [MaterialSlider] for any style without
 * its own. [trackBrush] paints the track (e.g. a hue rainbow) in the styles that draw their own -
 * all of it in Parchment, the part up to the thumb in Holo; Material ignores it. [thumbColor]
 * overrides the thumb's color - and, in Material, the filled part of the track.
 */
@Composable
fun AppSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    trackBrush: Brush? = null,
    thumbColor: Color? = null
) {
    when (LocalUiStyle.current) {
        UiStyleOption.Material -> MaterialSlider(value, onValueChange, modifier, valueRange, thumbColor)
        UiStyleOption.Holo -> HoloSlider(value, onValueChange, modifier, valueRange, trackBrush, thumbColor)
        UiStyleOption.Parchment -> ParchmentSlider(value, onValueChange, modifier, valueRange, trackBrush, thumbColor)
    }
}
