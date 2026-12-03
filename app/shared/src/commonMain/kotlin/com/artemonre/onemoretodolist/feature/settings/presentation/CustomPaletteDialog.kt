package com.artemonre.onemoretodolist.feature.settings.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import com.artemonre.onemoretodolist.core.designsystem.components.AppAlertDialog
import com.artemonre.onemoretodolist.core.designsystem.components.AppSlider
import com.artemonre.onemoretodolist.core.designsystem.components.AppTextButton
import com.artemonre.onemoretodolist.core.designsystem.components.PaletteSwatch
import com.artemonre.onemoretodolist.core.designsystem.theme.AppSpacing
import com.artemonre.onemoretodolist.core.designsystem.theme.AppTheme
import com.artemonre.onemoretodolist.core.designsystem.theme.DefaultCustomSeedColor
import com.artemonre.onemoretodolist.core.designsystem.theme.HueRainbowBrush
import com.artemonre.onemoretodolist.core.designsystem.theme.MAX_HUE
import com.artemonre.onemoretodolist.core.designsystem.theme.seedColorForHue
import com.artemonre.onemoretodolist.core.designsystem.theme.seedColorPalette
import com.artemonre.onemoretodolist.core.theme.domain.ThemeConfig
import com.materialkolor.ktx.toHct
import onemoretodolist.app.shared.generated.resources.Res
import onemoretodolist.app.shared.generated.resources.form_cancel
import onemoretodolist.app.shared.generated.resources.form_ok
import onemoretodolist.app.shared.generated.resources.settings_custom_palette
import onemoretodolist.app.shared.generated.resources.settings_custom_palette_hue
import org.jetbrains.compose.resources.stringResource

/**
 * Picks the Custom palette's seed color: a hue slider, with a swatch of the palette Material's
 * color algorithm builds from it. Nothing changes until [onConfirm].
 */
@Composable
internal fun CustomPaletteDialog(
    initialSeedColor: Color,
    isDarkTheme: Boolean,
    onConfirm: (Color) -> Unit,
    onDismissRequest: () -> Unit
) {
    var hue by rememberSaveable { mutableFloatStateOf(initialSeedColor.toHct().hue.toFloat()) }
    val seed = remember(hue) { seedColorForHue(hue) }
    val palette = remember(seed) { seedColorPalette(seed) }
    val hueLabel = stringResource(Res.string.settings_custom_palette_hue)
    AppAlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(stringResource(Res.string.settings_custom_palette)) },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppSpacing.m)
            ) {
                PaletteSwatch(
                    colorScheme = if (isDarkTheme) palette.dark else palette.light,
                    selected = false,
                    onClick = {}
                )
                AppSlider(
                    value = hue,
                    onValueChange = { hue = it },
                    valueRange = 0f..MAX_HUE,
                    trackBrush = HueRainbowBrush,
                    thumbColor = seed,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = hueLabel }
                )
            }
        },
        confirmButton = {
            AppTextButton(onClick = { onConfirm(seed) }, emphasized = true) {
                Text(stringResource(Res.string.form_ok))
            }
        },
        dismissButton = {
            AppTextButton(onClick = onDismissRequest) {
                Text(stringResource(Res.string.form_cancel))
            }
        }
    )
}

@Preview
@Composable
private fun CustomPaletteDialogPreview() {
    AppTheme(themeConfig = ThemeConfig()) {
        CustomPaletteDialog(
            initialSeedColor = DefaultCustomSeedColor,
            isDarkTheme = false,
            onConfirm = {},
            onDismissRequest = {}
        )
    }
}
