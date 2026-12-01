package com.artemonre.onemoretodolist.core.designsystem.components.parchment

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.artemonre.onemoretodolist.core.designsystem.theme.LocalColorPaletteColors
import onemoretodolist.app.shared.generated.resources.Res
import onemoretodolist.app.shared.generated.resources.cinzel_bold
import onemoretodolist.app.shared.generated.resources.cinzel_regular
import org.jetbrains.compose.resources.Font

/**
 * Shared measurements for the Parchment style - a ledger/manuscript look written straight on the
 * surface: no card backgrounds, square-cut corners, hairline rules, diamond fleurons, and titles
 * in inscribed capitals. Like Holo it has no colors of its own: every fill and content color is
 * the one the Material style uses for the same component, and the extras Parchment adds (rules,
 * fleurons, reticles, glyphs) each take a [MaterialTheme.colorScheme] role. Only titles get
 * Parchment's own font; all other text keeps the app's typography (the font picked in Settings).
 */
internal object ParchmentDefaults {
    val CornerRadius = 4.dp
    val HairlineWidth = 1.dp
    val UnderlineWidth = 2.dp
    // A tab's or ink chip's drawn height, in a 48dp touch area.
    val TabHeight = 32.dp
    // The space between side-by-side tabs.
    val TabGap = 4.dp
    // A fleuron's diamond, and the gap left in the rule on each side of it.
    val FleuronSize = 8.dp
    val FleuronGap = 8.dp
    val DashLength = 4.dp
    // A dialog's sheet of paper: how far apart its deckled edge's nicks are and how deep they
    // go, how far it's lifted off the page, how far up the shorter side its peeled corners' folds
    // reach (see PaperCurl for the rest of their proportions), and how far the flaps' shadows reach
    // past the fold.
    val DeckleStep = 8.dp
    val DeckleDepth = 2.dp
    val PaperElevation = 8.dp
    val PaperCurlSize = 32.dp
    val PaperCurlShadow = 8.dp
    // The bottom sheet's scroll roll: its thickness, its rounded ends' width, and how far its start
    // end sticks out past the sheet's side; and how far in from that side the sheet's top
    // decoration (a peeking mascot) sits.
    val ScrollRollHeight = 24.dp
    val ScrollRollCapWidth = 12.dp
    val ScrollRollOverhang = 4.dp
    val ScrollDecorationInset = 24.dp
    // The seal's pressed stamp, this far in from its edge, and the width of the stamp's rim.
    val SealStampInset = 12.dp
    val SealRimWidth = 2.dp
    // The navigation bar's stitch along its top edge.
    val StitchWidth = 1.dp
    val StitchInset = 2.dp
    val SealElevation = 8.dp
    val TitleLetterSpacing = 1.sp

    // Decorative glyphs, not text: TalkBack never reads them (see the components using them).
    const val SECTION_GLYPH = "§"
    const val TAG_GLYPH = "#"
    // Closes a list, in place of the diamond under its last row.
    const val END_FLEURON = "❧"

    // The wax seal's relief: shading in the scrim color, light in the FAB's own content color.
    const val SEAL_SHADE_ALPHA = 0.4f
    const val SEAL_STAMP_ALPHA = 0.12f
    const val SEAL_LIGHT_ALPHA = 0.24f

    // The seal's rocking on a tap: its widest swing, how long it takes to settle, and the
    // graphics layer's camera distance (times density) - Compose's default, so the tilt shows
    // clearly in perspective.
    const val SEAL_SHAKE_DEGREES = 32f
    const val SEAL_SHAKE_MILLIS = 900
    const val SEAL_CAMERA_DISTANCE = 8f

    // The stitch, toned down so the gold reads as thread rather than a bright rule.
    const val STITCH_ALPHA = 0.5f

    // A dialog's paper browning toward its edges - from this far out (of the way to its corners),
    // to this much at the edge.
    const val PAPER_AGING_START = 0.6f
    const val PAPER_AGING_ALPHA = 0.24f
    // A peeled corner's flap: its shade by the fold, where across it (from the fold in to the
    // tip) it's fully lit, its edge line, and its shadow along the fold -
    // fading in over this much of the fold from each end.
    const val PAPER_CURL_SHADE_ALPHA = 0.56f
    const val PAPER_CURL_LIGHT_STOP = 0.8f
    const val PAPER_CURL_EDGE_ALPHA = 0.32f
    const val PAPER_CURL_SHADOW_ALPHA = 0.32f
    const val PAPER_CURL_SHADOW_FADE = 0.35f

    // The scroll roll's shading on the cylinder and on its end face, and its spiral end: how many
    // turns, how smoothly each is drawn, how far in (of the face's radius) it ends, and how far round
    // from the top, toward the outer side, its loose end lies.
    const val SCROLL_SHADE_ALPHA = 0.32f
    const val SCROLL_CAP_ALPHA = 0.16f
    const val SCROLL_CURL_TURNS = 3
    const val SCROLL_CURL_STEPS_PER_TURN = 48
    const val SCROLL_CURL_CORE = 0.15f
    const val SCROLL_CURL_LOOSE_END_DEGREES = 60f

    // A read-only tag's `#`, muted against its name.
    const val TAG_GLYPH_ALPHA = 0.6f
    // The patch of page behind a tag on a highlighted row: enough to read the tag, letting a
    // little of the highlight show through.
    const val TAG_BACKING_ALPHA = 0.8f
}

internal val ParchmentShape = RoundedCornerShape(ParchmentDefaults.CornerRadius)

// The tab's top corners only, like a ledger's index tab.
internal val ParchmentTabShape = RoundedCornerShape(topStart = ParchmentDefaults.CornerRadius, topEnd = ParchmentDefaults.CornerRadius)

// Cinzel (SIL Open Font License) - see app/shared/licenses/Cinzel-OFL.txt. It has capitals only
// (its lowercase are small capitals), so a title set in it reads as inscribed capitals without
// being uppercased - TalkBack still gets the text as written.
@Composable
private fun parchmentTitleFontFamily(): FontFamily = FontFamily(
    Font(Res.font.cinzel_regular, FontWeight.Normal),
    Font(Res.font.cinzel_bold, FontWeight.Bold)
)

/** [base] set in Cinzel, bold and letter-spaced - for Parchment's titles only. */
@Composable
internal fun parchmentTitleStyle(base: TextStyle): TextStyle = base.copy(
    fontFamily = parchmentTitleFontFamily(),
    fontWeight = FontWeight.Bold,
    letterSpacing = ParchmentDefaults.TitleLetterSpacing
)

/**
 * Draws [content] in the current palette's dark colors, whatever the theme mode - for Parchment's
 * chrome (the walnut dock and the wax seal on it), which stays dark on a light page. Still the
 * palette's own Material roles, just from its night side. Under dynamic color, where there's no
 * fixed palette to take a night side from, [content] keeps the current colors.
 */
@Composable
internal fun ParchmentNightColors(content: @Composable () -> Unit) {
    val night = LocalColorPaletteColors.current?.dark ?: MaterialTheme.colorScheme
    MaterialTheme(colorScheme = night, content = content)
}

/**
 * A horizontal rule at [y] from [startX] to [endX], broken in the middle by a diamond fleuron:
 * the rule in [ruleColor], the diamond in [fleuronColor].
 */
internal fun DrawScope.drawFleuronRule(
    y: Float,
    ruleColor: Color,
    fleuronColor: Color,
    startX: Float = 0f,
    endX: Float = size.width
) {
    val stroke = ParchmentDefaults.HairlineWidth.toPx()
    val half = ParchmentDefaults.FleuronSize.toPx() / 2
    val gap = ParchmentDefaults.FleuronGap.toPx()
    val centerX = (startX + endX) / 2
    drawLine(ruleColor, Offset(startX, y), Offset(centerX - half - gap, y), strokeWidth = stroke)
    drawLine(ruleColor, Offset(centerX + half + gap, y), Offset(endX, y), strokeWidth = stroke)
    val diamond = Path().apply {
        moveTo(centerX, y - half)
        lineTo(centerX + half, y)
        lineTo(centerX, y + half)
        lineTo(centerX - half, y)
        close()
    }
    drawPath(diamond, fleuronColor)
}

/**
 * A full-width rule broken in the middle by a fleuron - a diamond, or [ParchmentDefaults.END_FLEURON]
 * when [end] (the rule closing a list). Decoration only - TalkBack skips it.
 */
@Composable
fun ParchmentFleuronDivider(modifier: Modifier = Modifier, end: Boolean = false) {
    val ruleColor = MaterialTheme.colorScheme.outlineVariant
    val fleuronColor = MaterialTheme.colorScheme.outline
    if (end) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .clearAndSetSemantics { },
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), thickness = ParchmentDefaults.HairlineWidth, color = ruleColor)
            Text(
                text = ParchmentDefaults.END_FLEURON,
                style = MaterialTheme.typography.labelLarge,
                color = fleuronColor,
                modifier = Modifier.padding(horizontal = ParchmentDefaults.FleuronGap)
            )
            HorizontalDivider(modifier = Modifier.weight(1f), thickness = ParchmentDefaults.HairlineWidth, color = ruleColor)
        }
    } else {
        Canvas(
            modifier = modifier
                .fillMaxWidth()
                .height(ParchmentDefaults.FleuronSize)
                .clearAndSetSemantics { }
        ) {
            drawFleuronRule(size.height / 2, ruleColor, fleuronColor)
        }
    }
}
