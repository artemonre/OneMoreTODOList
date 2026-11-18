package com.artemonre.onemoretodolist.core.designsystem.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.artemonre.onemoretodolist.core.designsystem.components.holo.HoloDivider
import com.artemonre.onemoretodolist.core.designsystem.components.parchment.ParchmentDivider
import com.artemonre.onemoretodolist.core.designsystem.components.parchment.ParchmentFleuronDivider
import com.artemonre.onemoretodolist.core.designsystem.theme.AppSpacing
import com.artemonre.onemoretodolist.core.designsystem.theme.LocalUiStyle
import com.artemonre.onemoretodolist.core.theme.domain.UiStyleOption

/**
 * A thin horizontal line between rows, drawn in every style - Material3's [HorizontalDivider] by
 * default. Unlike [AppSectionDivider], which only some styles draw.
 */
@Composable
fun AppDivider(modifier: Modifier = Modifier) {
    when (LocalUiStyle.current) {
        UiStyleOption.Material -> HorizontalDivider(modifier = modifier)
        UiStyleOption.Holo -> HoloDivider(modifier = modifier)
        UiStyleOption.Parchment -> ParchmentDivider(modifier = modifier)
    }
}

/**
 * The divider under a row of a list of [AppListItemCard]s, for the current [LocalUiStyle].
 * Material and Holo draw none - their cards and spacing already separate the rows. Parchment
 * writes its rows on the surface, so it rules each one off with a fleuron, closing the list
 * ([isLast]) with a leaf instead. Decoration only - TalkBack skips it.
 */
@Composable
fun AppListItemDivider(isLast: Boolean, modifier: Modifier = Modifier) {
    when (LocalUiStyle.current) {
        UiStyleOption.Material, UiStyleOption.Holo -> Unit
        // Spaced off the row above as far as from the row below (the list's own gap).
        UiStyleOption.Parchment -> ParchmentFleuronDivider(modifier.padding(top = AppSpacing.s), end = isLast)
    }
}
