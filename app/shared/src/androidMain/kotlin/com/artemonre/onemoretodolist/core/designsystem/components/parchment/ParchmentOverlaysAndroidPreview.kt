package com.artemonre.onemoretodolist.core.designsystem.components.parchment

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.artemonre.onemoretodolist.core.designsystem.theme.AppSpacing
import com.artemonre.onemoretodolist.core.designsystem.theme.AppTheme
import com.artemonre.onemoretodolist.core.theme.domain.ColorPaletteOption
import com.artemonre.onemoretodolist.core.theme.domain.ThemeConfig
import com.artemonre.onemoretodolist.core.theme.domain.UiStyleOption

// Android copy of ParchmentAlertDialogPreview: the Android CLI can't render commonMain previews.
@Preview
@Composable
private fun ParchmentAlertDialogAndroidPreview() {
    AppTheme(themeConfig = ThemeConfig(palette = ColorPaletteOption.Parchment, uiStyle = UiStyleOption.Parchment)) {
        ParchmentAlertDialog(
            onDismissRequest = {},
            confirmButton = { TextButton(onClick = {}) { Text("Merge") } },
            modifier = Modifier,
            dismissButton = { TextButton(onClick = {}) { Text("Cancel") } },
            icon = null,
            title = { Text("Import todos") },
            text = { Text("Add the backup's todos to yours, or replace yours with them?") },
            contentPadding = PaddingValues(AppSpacing.xl),
            buttonsTopSpacing = AppSpacing.xl,
            topDecoration = null,
            topDecorationOverhang = 0.dp,
            bottomDecoration = null,
            bottomDecorationHeight = 0.dp,
            properties = DialogProperties()
        )
    }
}
