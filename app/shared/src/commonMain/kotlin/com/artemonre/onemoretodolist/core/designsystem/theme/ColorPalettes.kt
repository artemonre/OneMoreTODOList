package com.artemonre.onemoretodolist.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.artemonre.onemoretodolist.core.theme.domain.ColorPaletteOption
import com.artemonre.onemoretodolist.core.theme.domain.ThemeConfig
import com.materialkolor.dynamicColorScheme
import com.materialkolor.hct.Hct
import com.materialkolor.ktx.toColor

data class ColorPalette(
    val light: ColorScheme,
    val dark: ColorScheme
)

private val DefaultPalette = ColorPalette(light = LightColorSchemeDefault, dark = DarkColorSchemeDefault)
private val SlatePalette = ColorPalette(light = SlateLightColorScheme, dark = SlateDarkColorScheme)
private val MaterialPaletteGreenPalette = ColorPalette(
    light = MaterialPaletteGreenLightColorScheme,
    dark = MaterialPaletteGreenDarkColorScheme
)
private val MaterialPaletteYellowPalette = ColorPalette(
    light = MaterialPaletteYellowLightColorScheme,
    dark = MaterialPaletteYellowDarkColorScheme
)
private val ParchmentPalette = ColorPalette(light = ParchmentLightColorScheme, dark = ParchmentDarkColorScheme)

// The Custom palette's seed until the user picks one: the Default palette's own primary.
val DefaultCustomSeedColor: Color = LightColorSchemeDefault.primary

// The palette the current colors come from, or null when dynamic color is overriding it.
val LocalColorPalette = staticCompositionLocalOf<ColorPaletteOption?> { ColorPaletteOption.Default }

// The current palette's colors, both sides of it, or null when dynamic color is overriding it -
// for components that need the side the theme mode isn't showing (Parchment's night chrome).
val LocalColorPaletteColors = staticCompositionLocalOf<ColorPalette?> { DefaultPalette }

/**
 * A full light + dark palette built from [seed] by Material's color algorithm (the Tonal Spot
 * scheme, the same one Android's wallpaper colors use). Not cheap - remember the result.
 */
fun seedColorPalette(seed: Color): ColorPalette = ColorPalette(
    light = dynamicColorScheme(seedColor = seed, isDark = false),
    dark = dynamicColorScheme(seedColor = seed, isDark = true)
)

const val MAX_HUE = 360f
// A picked seed's chroma and tone, in Material's HCT color space. Only the hue is picked: the
// Tonal Spot scheme sets its own chroma and tones for every role anyway, so these just keep the
// seed itself (e.g. a slider's thumb) a clear, mid-bright version of the hue.
private const val SEED_CHROMA = 48.0
private const val SEED_TONE = 50.0
private const val HUE_RAINBOW_STEP = 30

/** The seed color for [hue] (0..[MAX_HUE]) - see SEED_CHROMA. */
fun seedColorForHue(hue: Float): Color = Hct.from(hue.toDouble(), SEED_CHROMA, SEED_TONE).toColor()

/** Every hue from 0 to [MAX_HUE], left to right, as [seedColorForHue] colors them - a hue slider's track. */
val HueRainbowBrush: Brush = Brush.horizontalGradient(
    (0..MAX_HUE.toInt() step HUE_RAINBOW_STEP).map { seedColorForHue(it.toFloat()) }
)

/** [customSeedColor] (ARGB) is only used by [ColorPaletteOption.Custom]; null means the default seed. */
fun ColorPaletteOption.toColorPalette(customSeedColor: Int?): ColorPalette = when (this) {
    ColorPaletteOption.Default -> DefaultPalette
    ColorPaletteOption.Slate -> SlatePalette
    ColorPaletteOption.MaterialPaletteGreen -> MaterialPaletteGreenPalette
    ColorPaletteOption.MaterialPaletteYellow -> MaterialPaletteYellowPalette
    ColorPaletteOption.Parchment -> ParchmentPalette
    ColorPaletteOption.Custom -> seedColorPalette(customSeedColor?.let(::Color) ?: DefaultCustomSeedColor)
}

fun ThemeConfig.toColorPalette(): ColorPalette = palette.toColorPalette(customSeedColor)
