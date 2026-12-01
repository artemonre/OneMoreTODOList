package com.artemonre.onemoretodolist.core.designsystem.components.parchment

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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

// The bottom sheet's top - its scroll roll on its outline - without the modal sheet itself, which
// doesn't render in a preview.
@OptIn(ExperimentalMaterial3Api::class)
@Preview(widthDp = 360, heightDp = 120)
@Composable
private fun ParchmentScrollSheetAndroidPreview() {
    AppTheme(themeConfig = ThemeConfig(palette = ColorPaletteOption.Parchment, uiStyle = UiStyleOption.Parchment)) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.scrim).padding(top = AppSpacing.l)) {
            Surface(
                shape = ScrollSheetShape,
                color = BottomSheetDefaults.ContainerColor,
                modifier = Modifier.fillMaxSize()
            ) {
                Column {
                    ParchmentScrollRoll()
                    Text("Share todo", modifier = Modifier.padding(horizontal = AppSpacing.l))
                }
            }
        }
    }
}
