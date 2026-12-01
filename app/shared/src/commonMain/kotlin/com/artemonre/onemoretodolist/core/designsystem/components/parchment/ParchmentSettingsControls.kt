package com.artemonre.onemoretodolist.core.designsystem.components.parchment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import com.artemonre.onemoretodolist.core.designsystem.theme.AppSpacing
import com.artemonre.onemoretodolist.core.designsystem.theme.AppTheme
import com.artemonre.onemoretodolist.core.designsystem.theme.LocalAppIcons
import com.artemonre.onemoretodolist.core.theme.domain.ThemeConfig
import com.artemonre.onemoretodolist.core.theme.domain.ThemeMode
import com.artemonre.onemoretodolist.core.theme.domain.UiStyleOption

/**
 * A Parchment segmented control: a row of equal-width folder tabs (see [ParchmentTab]), the picked
 * one on top of the rest.
 */
@Composable
fun <T> ParchmentSegmentedControl(
    options: List<T>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(ParchmentDefaults.TabGap),
        modifier = modifier
            .parchmentTabRule(selectedIndex = options.indexOf(selectedOption), tabCount = options.size)
            .selectableGroup()
    ) {
        options.forEach { option ->
            ParchmentTab(
                selected = option == selectedOption,
                onClick = { onOptionSelected(option) },
                label = label(option),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/** A Parchment switch: Material3's switch and colors, with a check on the thumb when [checked]. */
@Composable
fun ParchmentSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
        thumbContent = if (checked) {
            {
                Icon(
                    imageVector = LocalAppIcons.current.checkIcon,
                    contentDescription = null,
                    modifier = Modifier.size(SwitchDefaults.IconSize)
                )
            }
        } else {
            null
        }
    )
}

/**
 * A Parchment section title: `§ 01 TITLE` - the `§` and the section's [number] in
 * [MaterialTheme.colorScheme.primary], all of it in bold Cinzel, the same small size wherever
 * they're used. The glyph and number are decoration - TalkBack reads [title] as written, as a heading.
 */
@Composable
fun ParchmentSectionTitle(
    title: String,
    number: Int?,
    modifier: Modifier = Modifier
) {
    val style = parchmentTitleStyle(MaterialTheme.typography.titleSmall)
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        val prefix = if (number == null) {
            ParchmentDefaults.SECTION_GLYPH
        } else {
            "${ParchmentDefaults.SECTION_GLYPH} ${number.toString().padStart(2, '0')}"
        }
        Text(
            text = prefix,
            style = style,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clearAndSetSemantics { }
        )
        Spacer(Modifier.width(AppSpacing.s))
        Text(
            text = title,
            style = style,
            modifier = Modifier.clearAndSetSemantics {
                heading()
                text = AnnotatedString(title)
            }
        )
    }
}

/**
 * A Parchment outlined button: [ParchmentTextButton]'s square-cut frame, Material3's
 * outlined-button colors and border, with [icon] before [text].
 */
@Composable
fun ParchmentOutlinedButton(
    onClick: () -> Unit,
    text: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = AppSpacing.l)
) {
    ParchmentTextButton(onClick = onClick, modifier = modifier, enabled = enabled, contentPadding = contentPadding) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
        Text(text = text, maxLines = 1)
    }
}

/** A thin Parchment rule between rows. */
@Composable
fun ParchmentDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier = modifier, thickness = ParchmentDefaults.HairlineWidth, color = MaterialTheme.colorScheme.outlineVariant)
}

/** Parchment's supporting text: Material's. */
@Composable
fun parchmentSupportingTextStyle(): TextStyle = MaterialTheme.typography.bodySmall

@Preview(widthDp = 320, heightDp = 400)
@Composable
private fun ParchmentSettingsControlsPreview() {
    ParchmentSettingsControlsPreviewContent(ThemeMode.Light)
}

@Preview(widthDp = 320, heightDp = 400)
@Composable
private fun ParchmentSettingsControlsDarkPreview() {
    ParchmentSettingsControlsPreviewContent(ThemeMode.Dark)
}

@Composable
private fun ParchmentSettingsControlsPreviewContent(mode: ThemeMode) {
    AppTheme(themeConfig = ThemeConfig(mode = mode, uiStyle = UiStyleOption.Parchment)) {
        ParchmentCard(modifier = Modifier.fillMaxWidth().padding(AppSpacing.s)) {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.m), modifier = Modifier.padding(AppSpacing.s)) {
                ParchmentSectionTitle(title = "Theme", number = 1)
                ParchmentSegmentedControl(listOf("System", "Light", "Dark"), "System", {}, { it }, Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Delete completed todos", modifier = Modifier.weight(1f))
                    ParchmentSwitch(checked = true, onCheckedChange = {})
                }
                Text("When off, completing a todo deletes it.", style = parchmentSupportingTextStyle())
                ParchmentFleuronDivider()
                ParchmentOutlinedButton(onClick = {}, text = "Back up", icon = Icons.Filled.FileUpload)
            }
        }
    }
}
