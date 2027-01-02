package com.honoursigbeku.studyhubapp.ui.screen.notes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import com.honoursigbeku.studyhubapp.R
import com.honoursigbeku.studyhubapp.presentation.notes.NoteListItem
import com.honoursigbeku.studyhubapp.ui.components.badge.EditorialPillBadge
import com.honoursigbeku.studyhubapp.ui.components.badge.EditorialPillBadgeSize
import com.honoursigbeku.studyhubapp.ui.formatter.TimestampFormatter
import com.honoursigbeku.studyhubapp.ui.theme.StudyHubTheme

@Composable
internal fun EditorialNoteCard(
    note: NoteListItem,
    isTrash: Boolean,
    onOpenClick: () -> Unit,
    onTogglePin: () -> Unit,
    onMoveToTrash: () -> Unit,
    onRestoreNote: () -> Unit,
    onDeletePermanentlyClick: () -> Unit,
) {
    val dimensions = StudyHubTheme.dimensions
    val editorialColors = StudyHubTheme.colors
    var isMenuExpanded by remember { mutableStateOf(false) }

    val displayTitle = note.title.ifBlank { stringResource(R.string.notes_untitled) }
    val displayPreview = note.contentPreview.ifBlank { stringResource(R.string.notes_no_preview) }
    val formattedDate = remember(note.updatedAtEpochMilliseconds) {
        TimestampFormatter.formatShortDate(note.updatedAtEpochMilliseconds)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimensions.radiusLg))
            .clickable(role = Role.Button, onClick = onOpenClick),
        shape = RoundedCornerShape(dimensions.radiusLg),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            width = if (note.isPinned && !isTrash) dimensions.activeBorder else dimensions.hairline,
            color = if (note.isPinned && !isTrash) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = dimensions.spacingLg,
                    end = dimensions.spacingSm,
                    top = dimensions.spacingMd,
                    bottom = dimensions.spacingLg,
                ),
            verticalArrangement = Arrangement.spacedBy(dimensions.spacingSm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(dimensions.spacingXs),
                ) {
                    if (note.isPinned && !isTrash) {
                        EditorialPillBadge(
                            text = stringResource(R.string.notes_pinned_badge),
                            containerColor = editorialColors.pinnedContainer,
                            contentColor = editorialColors.onPinnedContainer,
                            size = EditorialPillBadgeSize.Compact,
                            leadingContent = {
                                Icon(
                                    painter = painterResource(R.drawable.pin_filled),
                                    contentDescription = null,
                                    modifier = Modifier.size(dimensions.iconXs),
                                )
                            },
                        )
                    }

                    Text(
                        text = displayTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = if (note.title.isBlank()) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Box {
                    IconButton(
                        onClick = { isMenuExpanded = true },
                        modifier = Modifier.defaultMinSize(
                            minWidth = dimensions.minTouchTarget,
                            minHeight = dimensions.minTouchTarget,
                        ),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.more_vert),
                            contentDescription = stringResource(
                                R.string.common_more_actions_cd,
                                displayTitle,
                            ),
                            modifier = Modifier.size(dimensions.iconMd),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    DropdownMenu(
                        expanded = isMenuExpanded,
                        onDismissRequest = { isMenuExpanded = false },
                    ) {
                        if (isTrash) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.notes_action_restore)) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.restore_icon),
                                        contentDescription = null,
                                        modifier = Modifier.size(dimensions.iconSm),
                                    )
                                },
                                onClick = {
                                    isMenuExpanded = false
                                    onRestoreNote()
                                },
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = stringResource(R.string.notes_action_delete_permanently),
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.delete_icon),
                                        contentDescription = null,
                                        modifier = Modifier.size(dimensions.iconSm),
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                },
                                onClick = {
                                    isMenuExpanded = false
                                    onDeletePermanentlyClick()
                                },
                            )
                        } else {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = if (note.isPinned) {
                                            stringResource(R.string.notes_action_unpin)
                                        } else {
                                            stringResource(R.string.notes_action_pin)
                                        },
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(
                                            if (note.isPinned) R.drawable.pin_outline else R.drawable.pin_filled
                                        ),
                                        contentDescription = null,
                                        modifier = Modifier.size(dimensions.iconSm),
                                    )
                                },
                                onClick = {
                                    isMenuExpanded = false
                                    onTogglePin()
                                },
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = stringResource(R.string.notes_action_move_to_trash),
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.delete_icon),
                                        contentDescription = null,
                                        modifier = Modifier.size(dimensions.iconSm),
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                },
                                onClick = {
                                    isMenuExpanded = false
                                    onMoveToTrash()
                                },
                            )
                        }
                    }
                }
            }

            Text(
                text = displayPreview,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = dimensions.spacingMd),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = dimensions.spacingMd),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline,
                )

                if (note.flashcardCount > 0) {
                    EditorialPillBadge(
                        text = pluralStringResource(
                            R.plurals.flashcard_count_plural,
                            note.flashcardCount,
                            note.flashcardCount,
                        ),
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        size = EditorialPillBadgeSize.Compact,
                        leadingContent = {
                            Icon(
                                painter = painterResource(R.drawable.flashcards_icon),
                                contentDescription = null,
                                modifier = Modifier.size(dimensions.iconXs),
                            )
                        },
                    )
                }
            }
        }
    }
}
