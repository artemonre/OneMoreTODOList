package com.artemonre.onemoretodolist.core.theme.domain

import kotlinx.coroutines.flow.Flow

interface ThemeRepository {
    val themeConfig: Flow<ThemeConfig>
    suspend fun update(transform: (ThemeConfig) -> ThemeConfig)
}

suspend fun ThemeRepository.updateMode(mode: ThemeMode) = update { it.copy(mode = mode) }
suspend fun ThemeRepository.updatePalette(palette: ColorPaletteOption) = update { it.copy(palette = palette) }
// Also selects the Custom palette the seed builds.
suspend fun ThemeRepository.updateCustomSeedColor(seedColor: Int) =
    update { it.copy(palette = ColorPaletteOption.Custom, customSeedColor = seedColor) }
suspend fun ThemeRepository.updateUseDynamicColor(useDynamicColor: Boolean) = update { it.copy(useDynamicColor = useDynamicColor) }
suspend fun ThemeRepository.updateIconSet(iconSet: IconSetOption) = update { it.copy(iconSet = iconSet) }
suspend fun ThemeRepository.updateFont(font: FontOption) = update { it.copy(font = font) }
suspend fun ThemeRepository.updateBackground(background: BackgroundOption) = update { it.copy(background = background) }
suspend fun ThemeRepository.updateActionPlacement(placement: ActionPlacement) = update { it.copy(actionPlacement = placement) }
// Also switches to the style's own default palette, in the same write so the new style never shows
// up with the old palette.
suspend fun ThemeRepository.updateUiStyle(uiStyle: UiStyleOption) =
    update { it.copy(uiStyle = uiStyle, palette = uiStyle.defaultPalette) }
