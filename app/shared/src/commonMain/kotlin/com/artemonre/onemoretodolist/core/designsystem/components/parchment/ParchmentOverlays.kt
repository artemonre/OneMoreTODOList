package com.artemonre.onemoretodolist.core.designsystem.components.parchment

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.artemonre.onemoretodolist.core.designsystem.components.material.AlertDialogLayout
import com.artemonre.onemoretodolist.core.designsystem.components.material.BottomSheetLayout
import com.artemonre.onemoretodolist.core.designsystem.theme.AppSpacing
import com.artemonre.onemoretodolist.core.designsystem.theme.AppTheme
import com.artemonre.onemoretodolist.core.theme.domain.ThemeConfig
import com.artemonre.onemoretodolist.core.theme.domain.UiStyleOption

private val DRAG_HANDLE_VERTICAL_PADDING = 16.dp

/**
 * The Parchment bottom sheet: Material3's sheet, colors and behavior, with a fleuron rule for a
 * drag handle. Same parameters as
 * [com.artemonre.onemoretodolist.core.designsystem.components.material.MaterialBottomSheet].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParchmentBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    showDragHandle: Boolean = true,
    onExpanded: () -> Unit = {},
    topDecoration: @Composable (() -> Unit)? = null,
    topDecorationOverhang: Dp = 0.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    BottomSheetLayout(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        showDragHandle = showDragHandle,
        onExpanded = onExpanded,
        topDecoration = topDecoration,
        topDecorationOverhang = topDecorationOverhang,
        dragHandle = {
            ParchmentFleuronDivider(
                modifier = Modifier
                    .padding(vertical = DRAG_HANDLE_VERTICAL_PADDING)
                    .width(ParchmentDefaults.DragHandleWidth)
            )
        },
        content = content
    )
}

/**
 * The Parchment alert dialog: the panel look (square-cut, hairline frame, corner reticles), a
 * `§` before the title that TalkBack skips, and the title in Cinzel. Same parameters as
 * [com.artemonre.onemoretodolist.core.designsystem.components.material.MaterialAlertDialog];
 * [accent] draws the reticles in [MaterialTheme.colorScheme.primary], like an accented list row's
 * fleuron.
 */
@Composable
fun ParchmentAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier,
    dismissButton: @Composable (() -> Unit)?,
    icon: @Composable (() -> Unit)?,
    title: @Composable (() -> Unit)?,
    text: @Composable (() -> Unit)?,
    contentPadding: PaddingValues,
    buttonsTopSpacing: Dp,
    topDecoration: @Composable (() -> Unit)?,
    topDecorationOverhang: Dp,
    bottomDecoration: @Composable (() -> Unit)?,
    bottomDecorationHeight: Dp,
    properties: DialogProperties,
    accent: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    val reticleColor = if (accent) colors.primary else colors.outline
    AlertDialogLayout(
        onDismissRequest, confirmButton, modifier, dismissButton, icon, title, text, contentPadding,
        buttonsTopSpacing, topDecoration, topDecorationOverhang, bottomDecoration, bottomDecorationHeight, properties,
        card = { cardModifier, content ->
            Surface(
                modifier = cardModifier
                    .clip(ParchmentShape)
                    .border(ParchmentDefaults.HairlineWidth, colors.outlineVariant, ParchmentShape)
                    .parchmentReticles(reticleColor),
                shape = ParchmentShape,
                color = AlertDialogDefaults.containerColor,
                tonalElevation = AlertDialogDefaults.TonalElevation,
                content = content
            )
        },
        titlePrefix = {
            Text(
                text = ParchmentDefaults.SECTION_GLYPH,
                color = colors.primary,
                modifier = Modifier.clearAndSetSemantics { }
            )
            Spacer(Modifier.width(AppSpacing.s))
        },
        titleStyle = parchmentTitleStyle(MaterialTheme.typography.titleLarge)
    )
}

/**
 * The Parchment pop-up menu: Material3's menu and colors on square-cut corners, framed by a
 * hairline [MaterialTheme.colorScheme.outlineVariant] rule. Items stay Material's.
 */
@Composable
fun ParchmentDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        shape = ParchmentShape,
        border = BorderStroke(ParchmentDefaults.HairlineWidth, MaterialTheme.colorScheme.outlineVariant),
        content = content
    )
}

@Preview
@Composable
private fun ParchmentAlertDialogPreview() {
    AppTheme(themeConfig = ThemeConfig(uiStyle = UiStyleOption.Parchment)) {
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
