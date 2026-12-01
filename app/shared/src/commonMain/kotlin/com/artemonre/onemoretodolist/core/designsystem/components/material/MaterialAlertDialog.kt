package com.artemonre.onemoretodolist.core.designsystem.components.material

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import androidx.compose.ui.window.DialogProperties
import com.artemonre.onemoretodolist.core.designsystem.theme.AppTheme
import com.artemonre.onemoretodolist.core.theme.domain.ThemeConfig

// Copied from Material3's AlertDialog internals (private there), touch-sized variant.
private val ICON_BOTTOM_SPACING = 16.dp
private val TITLE_BOTTOM_SPACING = 16.dp
private val BUTTONS_MAIN_AXIS_SPACING = 8.dp
private val BUTTONS_CROSS_AXIS_SPACING = 8.dp

object MaterialAlertDialogDefaults {
    /** Material3's built-in AlertDialog padding. */
    val ContentPadding = PaddingValues(all = 24.dp)

    /** Material3's built-in gap between the text and the buttons. */
    val ButtonsTopSpacing = 24.dp
}

/**
 * A Material3 alert dialog that looks the same as the stock
 * [androidx.compose.material3.AlertDialog], rebuilt on [BasicAlertDialog] so its inner
 * [contentPadding] and the text-to-buttons gap ([buttonsTopSpacing]) can be customized - the stock
 * one hardcodes both.
 */
@Composable
fun MaterialAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: @Composable (() -> Unit)? = null,
    icon: @Composable (() -> Unit)? = null,
    title: @Composable (() -> Unit)? = null,
    text: @Composable (() -> Unit)? = null,
    contentPadding: PaddingValues = MaterialAlertDialogDefaults.ContentPadding,
    buttonsTopSpacing: Dp = MaterialAlertDialogDefaults.ButtonsTopSpacing,
    // Drawn centered over the card's top edge, on top of it - sticks out above the card by
    // topDecorationOverhang, and whatever's taller than that overlaps onto the card.
    topDecoration: @Composable (() -> Unit)? = null,
    topDecorationOverhang: Dp = 0.dp,
    // Drawn centered below the card, in a strip bottomDecorationHeight tall that's kept free for it.
    bottomDecoration: @Composable (() -> Unit)? = null,
    bottomDecorationHeight: Dp = 0.dp,
    properties: DialogProperties = DialogProperties()
) {
    AlertDialogLayout(
        onDismissRequest, confirmButton, modifier, dismissButton, icon, title, text, contentPadding,
        buttonsTopSpacing, topDecoration, topDecorationOverhang, bottomDecoration, bottomDecorationHeight, properties
    )
}

/**
 * The alert dialog every style builds on - [MaterialAlertDialog]'s layout and behavior, with a
 * style's own [card] (drawn behind the content, given the modifier to apply), an optional
 * [titlePrefix] before the title, and the [textStyle] for the text and [titleStyle] for the title.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AlertDialogLayout(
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
    card: @Composable (modifier: Modifier, content: @Composable () -> Unit) -> Unit = { cardModifier, content ->
        Surface(
            modifier = cardModifier,
            shape = AlertDialogDefaults.shape,
            color = AlertDialogDefaults.containerColor,
            tonalElevation = AlertDialogDefaults.TonalElevation,
            content = content
        )
    },
    titlePrefix: @Composable (() -> Unit)? = null,
    textStyle: TextStyle = MaterialTheme.typography.bodyMedium,
    titleStyle: TextStyle = MaterialTheme.typography.headlineSmall
) {
    val currentOnDismissRequest by rememberUpdatedState(onDismissRequest)
    BasicAlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        properties = properties
    ) {
        // propagateMinConstraints keeps the card at the dialog's own minimum width, same as without
        // a decoration - the decoration itself opts out of it via wrapContentSize.
        Box(propagateMinConstraints = true) {
            card(Modifier.padding(top = topDecorationOverhang, bottom = bottomDecorationHeight)) {
                Column(modifier = Modifier.padding(contentPadding)) {
                    icon?.let {
                        CompositionLocalProvider(LocalContentColor provides AlertDialogDefaults.iconContentColor) {
                            Box(
                                Modifier
                                    .padding(bottom = ICON_BOTTOM_SPACING)
                                    .align(Alignment.CenterHorizontally)
                            ) {
                                icon()
                            }
                        }
                    }
                    title?.let {
                        ProvideContentColorTextStyle(
                            contentColor = AlertDialogDefaults.titleContentColor,
                            textStyle = titleStyle
                        ) {
                            Box(
                                // Centered when an icon is present, same as stock.
                                Modifier
                                    .padding(bottom = TITLE_BOTTOM_SPACING)
                                    .align(if (icon == null) Alignment.Start else Alignment.CenterHorizontally)
                                    // Merged so the heading lands on the title text itself, not
                                    // on an empty wrapper TalkBack never stops on.
                                    .semantics(mergeDescendants = true) { heading() }
                            ) {
                                if (titlePrefix == null) {
                                    title()
                                } else {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        titlePrefix()
                                        title()
                                    }
                                }
                            }
                        }
                    }
                    text?.let {
                        ProvideContentColorTextStyle(
                            contentColor = AlertDialogDefaults.textContentColor,
                            textStyle = textStyle
                        ) {
                            Box(
                                Modifier
                                    .weight(weight = 1f, fill = false)
                                    .padding(bottom = buttonsTopSpacing)
                                    .align(Alignment.Start)
                            ) {
                                text()
                            }
                        }
                    }
                    Box(modifier = Modifier.align(Alignment.End)) {
                        ProvideContentColorTextStyle(
                            contentColor = MaterialTheme.colorScheme.primary,
                            textStyle = MaterialTheme.typography.labelLarge
                        ) {
                            DialogButtons(confirmButton = confirmButton, dismissButton = dismissButton)
                        }
                    }
                }
            }
            topDecoration?.let {
                // The gap above the card is still inside the dialog's bounds, so taps there - beside
                // the decoration or on its part above the card - wouldn't count as outside taps.
                // Dismiss like one instead. A plain tap detector rather than clickable, so the dialog
                // doesn't gain a second "close" for accessibility.
                // matchParentSize so it follows the card's width instead of widening the dialog.
                if (properties.dismissOnClickOutside) {
                    Box(
                        Modifier
                            .matchParentSize()
                            .wrapContentHeight(Alignment.Top)
                            .height(topDecorationOverhang)
                            .pointerInput(Unit) { detectTapGestures { currentOnDismissRequest() } }
                    )
                }
                Box(Modifier.wrapContentSize(Alignment.TopCenter)) { it() }
            }
            // Same outside-tap handling for the strip below the card.
            bottomDecoration?.let {
                if (properties.dismissOnClickOutside) {
                    Box(
                        Modifier
                            .matchParentSize()
                            .wrapContentHeight(Alignment.Bottom)
                            .height(bottomDecorationHeight)
                            .pointerInput(Unit) { detectTapGestures { currentOnDismissRequest() } }
                    )
                }
                Box(
                    Modifier
                        .matchParentSize()
                        .wrapContentSize(Alignment.BottomCenter)
                ) { it() }
            }
        }
    }
}

// Confirm comes after dismiss when side by side, but on top when the row wraps - done by laying
// the FlowRow out in the flipped direction, same as stock.
@Composable
private fun DialogButtons(
    confirmButton: @Composable () -> Unit,
    dismissButton: @Composable (() -> Unit)?
) {
    val buttonPaddingFromMinTouchTarget =
        LocalMinimumInteractiveComponentSize.current.takeOrElse { 0.dp } - ButtonDefaults.MinHeight
    val originalLayoutDirection = LocalLayoutDirection.current
    val flipped = when (originalLayoutDirection) {
        LayoutDirection.Ltr -> LayoutDirection.Rtl
        LayoutDirection.Rtl -> LayoutDirection.Ltr
    }
    CompositionLocalProvider(LocalLayoutDirection provides flipped) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(BUTTONS_MAIN_AXIS_SPACING),
            verticalArrangement = Arrangement.spacedBy(
                (BUTTONS_CROSS_AXIS_SPACING - buttonPaddingFromMinTouchTarget)
                    .coerceIn(0.dp, BUTTONS_CROSS_AXIS_SPACING)
            )
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides originalLayoutDirection) {
                confirmButton()
                dismissButton?.invoke()
            }
        }
    }
}

@Composable
private fun ProvideContentColorTextStyle(
    contentColor: Color,
    textStyle: TextStyle,
    content: @Composable () -> Unit
) {
    val mergedStyle = LocalTextStyle.current.merge(textStyle)
    CompositionLocalProvider(
        LocalContentColor provides contentColor,
        LocalTextStyle provides mergedStyle,
        content = content
    )
}

@Preview
@Composable
private fun MaterialAlertDialogPreview() {
    AppTheme(themeConfig = ThemeConfig()) {
        MaterialAlertDialog(
            onDismissRequest = {},
            title = { Text("Title") },
            text = { Text("Supporting text that explains what this dialog is about.") },
            confirmButton = { TextButton(onClick = {}) { Text("Confirm") } },
            dismissButton = { TextButton(onClick = {}) { Text("Cancel") } }
        )
    }
}
