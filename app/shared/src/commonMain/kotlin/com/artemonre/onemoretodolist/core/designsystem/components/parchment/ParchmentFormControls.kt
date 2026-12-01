package com.artemonre.onemoretodolist.core.designsystem.components.parchment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.artemonre.onemoretodolist.core.designsystem.components.material.CounterLayout
import com.artemonre.onemoretodolist.core.designsystem.components.material.MaterialOutlinedTextField
import com.artemonre.onemoretodolist.core.designsystem.theme.AppSpacing
import com.artemonre.onemoretodolist.core.designsystem.theme.AppTheme
import com.artemonre.onemoretodolist.core.theme.domain.ThemeConfig
import com.artemonre.onemoretodolist.core.theme.domain.ThemeMode
import com.artemonre.onemoretodolist.core.theme.domain.UiStyleOption

/**
 * A Parchment text field: Material3's outlined field - its colors and label behavior - on
 * square-cut corners, filled when [readOnly]. Same parameters as [MaterialOutlinedTextField].
 */
@Composable
fun ParchmentTextField(
    state: TextFieldState,
    modifier: Modifier,
    readOnly: Boolean,
    label: (@Composable () -> Unit)?,
    placeholder: (@Composable () -> Unit)?,
    trailingIcon: (@Composable () -> Unit)?,
    keyboardOptions: KeyboardOptions,
    onKeyboardAction: KeyboardActionHandler?,
    lineLimits: TextFieldLineLimits,
    compact: Boolean
) {
    // A read-only field (a picked date or time) is a stamped value rather than a blank to write
    // in: filled with Material's filled-field container.
    val colors = if (readOnly) {
        val filledContainer = TextFieldDefaults.colors().unfocusedContainerColor
        OutlinedTextFieldDefaults.colors(focusedContainerColor = filledContainer, unfocusedContainerColor = filledContainer)
    } else {
        OutlinedTextFieldDefaults.colors()
    }
    MaterialOutlinedTextField(
        state, modifier, readOnly, label, placeholder, trailingIcon, keyboardOptions, onKeyboardAction, lineLimits, compact,
        shape = ParchmentShape,
        colors = colors
    )
}

/**
 * Parchment's compact single-choice row for picks inside a form: the same folder tabs as
 * [ParchmentSegmentedControl], so Parchment has one segmented look wherever it's used.
 */
@Composable
fun <T> ParchmentSegmentedButtonRow(
    options: List<T>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier
) {
    ParchmentSegmentedControl(options, selectedOption, onOptionSelected, label, modifier)
}

/**
 * Parchment's counter: the same number between − and + as Material's, with the same colors, in a
 * square-cut frame. Same parameters as
 * [com.artemonre.onemoretodolist.core.designsystem.components.material.MaterialCounter].
 */
@Composable
fun ParchmentCounter(
    value: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    decreaseDescription: String,
    increaseDescription: String,
    modifier: Modifier,
    decreaseEnabled: Boolean,
    increaseEnabled: Boolean
) {
    CounterLayout(
        value, onDecrease, onIncrease, decreaseDescription, increaseDescription, modifier, decreaseEnabled, increaseEnabled,
        shape = ParchmentShape
    )
}

@Preview(widthDp = 320, heightDp = 320)
@Composable
private fun ParchmentFormControlsPreview() {
    ParchmentFormControlsPreviewContent(ThemeMode.Light)
}

@Preview(widthDp = 320, heightDp = 320)
@Composable
private fun ParchmentFormControlsDarkPreview() {
    ParchmentFormControlsPreviewContent(ThemeMode.Dark)
}

@Composable
private fun ParchmentFormControlsPreviewContent(mode: ThemeMode) {
    AppTheme(themeConfig = ThemeConfig(mode = mode, uiStyle = UiStyleOption.Parchment)) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.m), modifier = Modifier.padding(AppSpacing.l)) {
            ParchmentTextField(
                state = rememberTextFieldState(),
                modifier = Modifier.fillMaxWidth(),
                readOnly = false,
                label = { Text("Todo") },
                placeholder = { Text("What needs doing?") },
                trailingIcon = null,
                keyboardOptions = KeyboardOptions.Default,
                onKeyboardAction = null,
                lineLimits = TextFieldLineLimits.Default,
                compact = true
            )
            ParchmentTextField(
                state = rememberTextFieldState("13 Oct 2026"),
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                label = { Text("Date") },
                placeholder = null,
                trailingIcon = null,
                keyboardOptions = KeyboardOptions.Default,
                onKeyboardAction = null,
                lineLimits = TextFieldLineLimits.SingleLine,
                compact = true
            )
            ParchmentCounter(
                value = 1,
                onDecrease = {},
                onIncrease = {},
                decreaseDescription = "Fewer",
                increaseDescription = "More",
                modifier = Modifier,
                decreaseEnabled = false,
                increaseEnabled = true
            )
            ParchmentSegmentedButtonRow(
                options = listOf("Day", "Week", "Month", "Year"),
                selectedOption = "Day",
                onOptionSelected = {},
                label = { it },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
