package com.artemonre.onemoretodolist.core.designsystem.components.parchment

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.artemonre.onemoretodolist.core.designsystem.components.TagChipLayout
import com.artemonre.onemoretodolist.core.designsystem.components.material.ChipGroupLayout
import com.artemonre.onemoretodolist.core.designsystem.theme.AppSpacing
import com.artemonre.onemoretodolist.core.designsystem.theme.AppTheme
import com.artemonre.onemoretodolist.core.designsystem.theme.LocalAppIcons
import com.artemonre.onemoretodolist.core.theme.domain.ThemeConfig
import com.artemonre.onemoretodolist.core.theme.domain.ThemeMode
import com.artemonre.onemoretodolist.core.theme.domain.UiStyleOption

// Drawn smaller than Material's 24dp box; the touch area stays the full 48dp either way.
private val CHECKBOX_SIZE = 20.dp
private val CHECKMARK_SIZE = 16.dp
// How much of the top tab's fill the tabs behind it keep.
private const val BEHIND_TAB_ALPHA = 0.4f
private val BUTTON_MIN_HEIGHT = 40.dp

/**
 * A Parchment checkbox: a square-cut box with a hairline outline, in Material3's checkbox colors -
 * filled with the check when [checked].
 */
@Composable
fun ParchmentCheckbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier
) {
    val colors = CheckboxDefaults.colors()
    Box(
        modifier = modifier
            .then(
                if (onCheckedChange != null) {
                    Modifier
                        .minimumInteractiveComponentSize()
                        .toggleable(value = checked, onValueChange = onCheckedChange, role = Role.Checkbox)
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(CHECKBOX_SIZE)
                .background(if (checked) colors.checkedBoxColor else colors.uncheckedBoxColor, RectangleShape)
                .border(
                    ParchmentDefaults.HairlineWidth,
                    if (checked) colors.checkedBorderColor else colors.uncheckedBorderColor,
                    RectangleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    imageVector = LocalAppIcons.current.checkIcon,
                    contentDescription = null,
                    tint = colors.checkedCheckmarkColor,
                    modifier = Modifier.size(CHECKMARK_SIZE)
                )
            }
        }
    }
}

/**
 * A Parchment folder tab, one of a row laid side by side like the tabs of stacked folders: round
 * top corners, 32dp tall in a 48dp touch area. The [selected] one is the folder on top - the full
 * fill (Material3's selected filter-chip container), its label in bold and underlined, and no
 * rule beneath it. The others sit behind: the same fill, fainter (still lighter than the page).
 * The row draws the hairline rule they all stand on over them (see [parchmentTabRule]), broken
 * under the top folder. Label colors are the filter chip's.
 */
@Composable
internal fun ParchmentTab(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    val chipColors = FilterChipDefaults.filterChipColors()
    val fill = if (selected) {
        chipColors.selectedContainerColor
    } else {
        chipColors.selectedContainerColor.copy(alpha = chipColors.selectedContainerColor.alpha * BEHIND_TAB_ALPHA)
    }
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(ParchmentTabShape)
            .background(fill)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .defaultMinSize(minHeight = ParchmentDefaults.TabHeight)
            .padding(horizontal = AppSpacing.m),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            maxLines = 1,
            color = if (selected) chipColors.selectedLabelColor else chipColors.labelColor,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            textDecoration = if (selected) TextDecoration.Underline else null
        )
    }
}

/**
 * The hairline rule a row of [tabCount] equal-width [ParchmentTab]s ([ParchmentDefaults.TabGap]
 * apart) stands on, in [MaterialTheme.colorScheme.outline] - the fleurons' stronger ink rather
 * than the dividers'. Drawn once, over the tabs, at their visual bottom (above the extra touch
 * area below them), and broken under the tab at [selectedIndex], so that one reads as on top.
 */
@Composable
internal fun Modifier.parchmentTabRule(selectedIndex: Int, tabCount: Int): Modifier {
    val color = MaterialTheme.colorScheme.outline
    return drawWithContent {
        drawContent()
        val stroke = ParchmentDefaults.HairlineWidth.toPx()
        val touchMargin = (size.height - ParchmentDefaults.TabHeight.toPx()).coerceAtLeast(0f) / 2
        val y = size.height - touchMargin - stroke / 2
        if (selectedIndex !in 0 until tabCount) {
            drawLine(color, Offset(0f, y), Offset(size.width, y), strokeWidth = stroke)
            return@drawWithContent
        }
        // Where the selected tab sits, from the row's start edge - the same split Row's weights make.
        val gap = ParchmentDefaults.TabGap.toPx()
        val tabWidth = (size.width - gap * (tabCount - 1)) / tabCount
        val fromStart = selectedIndex * (tabWidth + gap)
        val (breakLeft, breakRight) = if (layoutDirection == LayoutDirection.Ltr) {
            fromStart to fromStart + tabWidth
        } else {
            size.width - fromStart - tabWidth to size.width - fromStart
        }
        drawLine(color, Offset(0f, y), Offset(breakLeft, y), strokeWidth = stroke)
        drawLine(color, Offset(breakRight, y), Offset(size.width, y), strokeWidth = stroke)
    }
}

/**
 * A single-choice row of Parchment chips - each label circled in ink when picked (see
 * [ParchmentInkChip]) - with the same layout rules as
 * [com.artemonre.onemoretodolist.core.designsystem.components.material.MaterialChipGroup].
 */
@Composable
fun <T> ParchmentChipGroup(
    options: List<T>,
    selectedOption: T,
    onOptionSelected: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = false,
    compact: Boolean = false
) {
    ChipGroupLayout(singleLine = singleLine, modifier = modifier.selectableGroup()) {
        options.forEach { option ->
            ParchmentInkChip(
                selected = option == selectedOption,
                onClick = { onOptionSelected(option) },
                label = label(option),
                compact = compact
            )
        }
    }
}

/**
 * The frame of Parchment's buttons: a square-cut rectangle at least [minHeight] tall (in a 48dp
 * touch area).
 */
@Composable
private fun ParchmentButtonFrame(
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    containerColor: Color,
    contentColor: Color,
    border: BorderStroke?,
    contentPadding: PaddingValues,
    minHeight: Dp = BUTTON_MIN_HEIGHT,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(ParchmentShape)
            .background(containerColor)
            .then(if (border != null) Modifier.border(border, ParchmentShape) else Modifier)
            .clickable(enabled = enabled, onClick = onClick, role = Role.Button)
            .defaultMinSize(minHeight = minHeight)
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            ProvideTextStyle(MaterialTheme.typography.labelLarge) {
                content()
            }
        }
    }
}

/** A Parchment main-action button: a square-cut rectangle in Material3's filled-button colors. */
@Composable
fun ParchmentButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = AppSpacing.l),
    content: @Composable RowScope.() -> Unit
) {
    val colors = ButtonDefaults.buttonColors()
    ParchmentButtonFrame(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        containerColor = if (enabled) colors.containerColor else colors.disabledContainerColor,
        contentColor = if (enabled) colors.contentColor else colors.disabledContentColor,
        border = null,
        contentPadding = contentPadding,
        content = content
    )
}

/**
 * A Parchment secondary-action button: Material3's outlined-button colors and border, in the same
 * square-cut rectangle and size as [ParchmentButton].
 */
@Composable
fun ParchmentTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = AppSpacing.m),
    content: @Composable RowScope.() -> Unit
) {
    val colors = ButtonDefaults.outlinedButtonColors()
    ParchmentButtonFrame(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        containerColor = colors.containerColor,
        contentColor = if (enabled) colors.contentColor else colors.disabledContentColor,
        border = ButtonDefaults.outlinedButtonBorder(enabled),
        contentPadding = contentPadding,
        content = content
    )
}

/**
 * A Parchment secondary, filled button: a square-cut rectangle in Material3's filled-tonal colors,
 * as short as a [ParchmentTab] - it often sits beside a row of them (like the list's sort button).
 */
@Composable
fun ParchmentTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = AppSpacing.l),
    content: @Composable RowScope.() -> Unit
) {
    val colors = ButtonDefaults.filledTonalButtonColors()
    ParchmentButtonFrame(
        onClick = onClick,
        modifier = modifier,
        enabled = true,
        containerColor = colors.containerColor,
        contentColor = colors.contentColor,
        border = null,
        contentPadding = contentPadding,
        minHeight = ParchmentDefaults.TabHeight,
        content = content
    )
}

/**
 * A Parchment tag: on a list row, a rubric written on the page - `# NAME`, no chip behind it, the
 * name in the tag's own color ([containerColor]) and the `#` muted. Tappable (with [onClick], e.g.
 * in the form with a remove cross as [trailingIcon], described by [trailingIconDescription]) it
 * is a square-cut chip filled with the tag's colors, as in
 * [com.artemonre.onemoretodolist.core.designsystem.components.AppTagChip]. TalkBack reads [text]
 * as given, without the glyph.
 */
@Composable
fun ParchmentTagChip(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    trailingIcon: ImageVector? = null,
    trailingIconDescription: String? = null
) {
    if (onClick == null) {
        ParchmentRubric(text = text, color = containerColor, modifier = modifier)
        return
    }
    TagChipLayout(
        containerColor = containerColor,
        contentColor = contentColor,
        border = null,
        onClick = onClick,
        trailingIcon = trailingIcon,
        trailingIconDescription = trailingIconDescription,
        shape = ParchmentShape,
        modifier = modifier
    ) {
        ParchmentTagLabel(glyph = ParchmentDefaults.TAG_GLYPH, text = text)
    }
}

/**
 * A Parchment action sized like a [ParchmentTagChip], with [leadingIcon] in place of the `#` and
 * a dashed outline - a space left to be filled in. Colors are Material's assist-chip roles, as in
 * the Material style.
 */
@Composable
fun ParchmentTagButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    TagChipLayout(
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = null,
        onClick = onClick,
        leadingIcon = leadingIcon,
        leadingIconColor = MaterialTheme.colorScheme.primary,
        shape = ParchmentShape,
        borderModifier = Modifier.parchmentDashedOutline(MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        ParchmentTagLabel(glyph = null, text = text)
    }
}

/** A dashed hairline outline of [ParchmentShape], inside the bounds, in [color]. */
private fun Modifier.parchmentDashedOutline(color: Color): Modifier = drawBehind {
    val stroke = ParchmentDefaults.HairlineWidth.toPx()
    val dash = ParchmentDefaults.DashLength.toPx()
    val outline = ParchmentShape.createOutline(
        Size(size.width - stroke, size.height - stroke), layoutDirection, this
    )
    translate(left = stroke / 2, top = stroke / 2) {
        drawOutline(
            outline = outline,
            color = color,
            style = Stroke(width = stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash)))
        )
    }
}

// A read-only tag, written in [color] straight on the page: `# NAME`, in capitals, letter-spaced,
// the glyph muted - on a patch of page when the row is highlighted. The glyph and capitals are only drawn; TalkBack gets [text] as written.
@Composable
private fun ParchmentRubric(text: String, color: Color, modifier: Modifier = Modifier) {
    val style = MaterialTheme.typography.labelMedium.copy(letterSpacing = ParchmentDefaults.TitleLetterSpacing)
    // On a highlighted row, a patch of the page behind the rubric keeps its color readable.
    val backing = if (LocalParchmentRowHighlighted.current) {
        Modifier
            .background(MaterialTheme.colorScheme.surface.copy(alpha = ParchmentDefaults.TAG_BACKING_ALPHA), ParchmentShape)
            .padding(horizontal = AppSpacing.xs)
    } else {
        Modifier
    }
    Row(
        modifier = modifier
            .clearAndSetSemantics { contentDescription = text }
            .then(backing),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)
    ) {
        Text(
            text = ParchmentDefaults.TAG_GLYPH,
            style = style,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = ParchmentDefaults.TAG_GLYPH_ALPHA)
        )
        Text(
            text = text.uppercase(),
            style = style,
            color = color,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// In capitals. The glyph and capitals are only drawn; TalkBack gets [text] as written.
@Composable
private fun ParchmentTagLabel(glyph: String?, text: String) {
    Row(
        modifier = Modifier.clearAndSetSemantics { contentDescription = text },
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)
    ) {
        if (glyph != null) Text(text = glyph)
        Text(text = text.uppercase(), fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Preview(widthDp = 320, heightDp = 240)
@Composable
private fun ParchmentControlsPreview() {
    ParchmentControlsPreviewContent(ThemeMode.Light)
}

@Preview(widthDp = 320, heightDp = 240)
@Composable
private fun ParchmentControlsDarkPreview() {
    ParchmentControlsPreviewContent(ThemeMode.Dark)
}

@Composable
private fun ParchmentControlsPreviewContent(mode: ThemeMode) {
    AppTheme(themeConfig = ThemeConfig(mode = mode, uiStyle = UiStyleOption.Parchment)) {
        Column(
            verticalArrangement = Arrangement.spacedBy(AppSpacing.s),
            modifier = Modifier.padding(AppSpacing.s)
        ) {
            ParchmentChipGroup(listOf("Active (15)", "Done (46)", "Manual"), "Active (15)", {}, { it }, singleLine = true)
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.s)) {
                ParchmentButton(onClick = {}) { Text("Confirm") }
                ParchmentTextButton(onClick = {}) { Text("Discard") }
            }
            Row {
                ParchmentCheckbox(checked = false, onCheckedChange = {})
                ParchmentCheckbox(checked = true, onCheckedChange = {})
            }
            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.s)) {
                ParchmentTagChip(
                    "Money",
                    MaterialTheme.colorScheme.tertiaryContainer,
                    MaterialTheme.colorScheme.onTertiaryContainer
                )
                ParchmentTagButton(text = "Add tag", onClick = {})
            }
        }
    }
}
