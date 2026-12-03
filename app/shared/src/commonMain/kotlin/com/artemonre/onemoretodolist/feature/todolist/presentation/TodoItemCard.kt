package com.artemonre.onemoretodolist.feature.todolist.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.tooling.preview.Preview
import com.artemonre.onemoretodolist.core.designsystem.components.AppListItemCard
import com.artemonre.onemoretodolist.core.designsystem.components.AppListItemCardContentPadding
import com.artemonre.onemoretodolist.core.designsystem.components.appListItemCardHorizontalContentPadding
import com.artemonre.onemoretodolist.core.designsystem.components.CloudSegment
import com.artemonre.onemoretodolist.core.designsystem.components.cloudTexture
import com.artemonre.onemoretodolist.core.designsystem.theme.AppSpacing
import com.artemonre.onemoretodolist.core.designsystem.theme.AppTheme
import com.artemonre.onemoretodolist.core.designsystem.theme.LocalColorPalette
import com.artemonre.onemoretodolist.core.theme.domain.ColorPaletteOption
import com.artemonre.onemoretodolist.core.theme.domain.ThemeConfig
import com.artemonre.onemoretodolist.feature.todolist.domain.TodoTag
import com.artemonre.onemoretodolist.feature.todolist.domain.TopTodoAttention
import kotlin.time.Instant

/**
 * A single todo item, built from the domain-agnostic [AppListItemCard] plus todo-specific
 * [TodoItemCardContent]. Feature-specific composition lives here, not in `core.designsystem`.
 *
 * [cloudSegment] is this card's slice of the shared cloud texture (see CloudTexture.kt), drawn
 * only with the Default palette - trying this out per user request, not a finalized design. Null
 * draws no texture.
 */
@Composable
fun TodoItemCard(
    text: String,
    isDone: Boolean,
    formattedDate: String,
    onToggleDone: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    attention: TopTodoAttention = TopTodoAttention.None,
    tags: List<TodoTag> = emptyList(),
    checklistDone: Int = 0,
    checklistTotal: Int = 0,
    nextReminder: Instant? = null,
    cloudSegment: CloudSegment? = null,
    customActions: List<CustomAccessibilityAction> = emptyList()
) {
    AppListItemCard(
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = modifier,
        containerColor = attention.containerColor(),
        accent = nextReminder != null,
        customActions = customActions
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (cloudSegment != null && LocalColorPalette.current == ColorPaletteOption.Default) {
                        Modifier.cloudTexture(
                            cloudSegment = cloudSegment,
                            color = MaterialTheme.colorScheme.background,
                            bleed = AppListItemCardContentPadding,
                            horizontalBleed = appListItemCardHorizontalContentPadding()
                        )
                    } else {
                        Modifier
                    }
                )
        ) {
            TodoItemCardContent(
                text = text,
                isDone = isDone,
                formattedDate = formattedDate,
                onToggleDone = onToggleDone,
                tags = tags,
                checklistDone = checklistDone,
                checklistTotal = checklistTotal,
                nextReminder = nextReminder
            )
        }
    }
}

@Composable
internal fun TopTodoAttention.containerColor(): Color? = when (this) {
    TopTodoAttention.None -> null
    TopTodoAttention.Primary -> MaterialTheme.colorScheme.primary
    TopTodoAttention.PrimaryContainer -> MaterialTheme.colorScheme.primaryContainer
    TopTodoAttention.Error -> MaterialTheme.colorScheme.error
}

@Preview(widthDp = 360, heightDp = 100)
@Composable
private fun TodoItemCardPreview() {
    AppTheme(themeConfig = ThemeConfig()) {
        TodoItemCard(
            text = "Buy groceries",
            isDone = false,
            formattedDate = "24 Aug 2026",
            onToggleDone = {},
            onClick = {},
            cloudSegment = CloudSegment(cloudIndex = 0, segment = 2),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.s)
        )
    }
}

@Preview(widthDp = 360, heightDp = 100)
@Composable
private fun TodoItemCardAttentionPreview() {
    AppTheme(themeConfig = ThemeConfig()) {
        TodoItemCard(
            text = "Water the plants",
            isDone = false,
            formattedDate = "24 Aug 2026",
            onToggleDone = {},
            onClick = {},
            cloudSegment = CloudSegment(cloudIndex = 0, segment = 2),
            attention = TopTodoAttention.Error,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.s)
        )
    }
}
