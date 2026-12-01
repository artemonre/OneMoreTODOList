package com.artemonre.onemoretodolist.core.theme.domain

data class ThemeConfig(
    val mode: ThemeMode = ThemeMode.System,
    val palette: ColorPaletteOption = ColorPaletteOption.Default,
    // Android 12+ (Material You) only - see isDynamicColorSupported(). Kept independent of
    // [palette] so switching back off dynamic color restores whichever palette was last picked.
    val useDynamicColor: Boolean = false,
    val iconSet: IconSetOption = IconSetOption.Default,
    val font: FontOption = FontOption.Default,
    val background: BackgroundOption = BackgroundOption.Solid,
    val actionPlacement: ActionPlacement = ActionPlacement.End,
    val uiStyle: UiStyleOption = UiStyleOption.Material,
    // The seed (ARGB) the Custom palette is built from with Material's color algorithm. Null until
    // the user picks one - the Custom palette then starts from the Default palette's primary.
    val customSeedColor: Int? = null
)

enum class ThemeMode { System, Light, Dark }

// The visual/component design language, independent of ThemeMode's light/dark color scheme -
// e.g. Material is the flat, standard-elevation look with no customizations;
// Holo is the soft, outlined look with folded card corners and stat tiles
// (designsystem/components/holo). Every style takes its colors from the current palette.
// A stored value that's no longer here (the retired Paper style) falls back to Material when read.
enum class UiStyleOption { Material, Holo, Parchment }

// Custom is built from ThemeConfig.customSeedColor rather than being a fixed palette.
enum class ColorPaletteOption { Default, Slate, MaterialPaletteGreen, MaterialPaletteYellow, Parchment, Custom }

// The palette a style is built around: selected when switching to that style, and listed first
// among the palettes while it's active. Any other palette can still be picked afterwards.
val UiStyleOption.defaultPalette: ColorPaletteOption
    get() = when (this) {
        UiStyleOption.Material, UiStyleOption.Holo -> ColorPaletteOption.Default
        UiStyleOption.Parchment -> ColorPaletteOption.Parchment
    }

// Every palette, the style's default first and the rest in their usual order.
val UiStyleOption.palettes: List<ColorPaletteOption>
    get() = listOf(defaultPalette) + (ColorPaletteOption.entries - defaultPalette)

enum class IconSetOption { Default, Rounded }

enum class FontOption { Default, Serif, Monospace }

enum class BackgroundOption { Solid, Pattern, Image }

enum class ActionPlacement { Start, End }
