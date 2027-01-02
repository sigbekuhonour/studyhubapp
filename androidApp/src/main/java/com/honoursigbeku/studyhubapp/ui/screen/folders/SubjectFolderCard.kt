package com.honoursigbeku.studyhubapp.ui.screen.folders

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import com.honoursigbeku.studyhubapp.presentation.folders.FolderListItem
import com.honoursigbeku.studyhubapp.ui.components.badge.EditorialPillBadge
import com.honoursigbeku.studyhubapp.ui.components.badge.EditorialPillBadgeSize
import com.honoursigbeku.studyhubapp.ui.theme.FolderAccentPalette
import com.honoursigbeku.studyhubapp.ui.theme.StudyHubTheme

@Composable
internal fun SubjectFolderCard(
    folder: FolderListItem,
    onOpenClick: () -> Unit,
    onRenameClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val dimensions = StudyHubTheme.dimensions
    val accentColors = FolderAccentPalette.resolve(
        accentKey = folder.accentKey,
        fallbackSeed = folder.id.value,
    )
    var isMenuExpanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = dimensions.folderCardMinHeight)
            .clip(RoundedCornerShape(dimensions.radiusLg))
            .clickable(role = Role.Button, onClick = onOpenClick),
        shape = RoundedCornerShape(dimensions.radiusLg),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(dimensions.hairline, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(dimensions.subjectStripeWidth)
                    .fillMaxHeight()
                    .background(accentColors.accent),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = dimensions.spacingLg,
                        end = dimensions.spacingSm,
                        top = dimensions.spacingLg,
                        bottom = dimensions.spacingLg,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensions.spacingLg),
            ) {
                Surface(
                    modifier = Modifier.size(dimensions.badgeIconBox),
                    shape = RoundedCornerShape(dimensions.radiusSm),
                    color = accentColors.container,
                    contentColor = accentColors.onContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(R.drawable.folder_icon),
                            contentDescription = null,
                            modifier = Modifier.size(dimensions.iconMd),
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(dimensions.spacingXs),
                ) {
                    Text(
                        text = folder.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(dimensions.spacingMd),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = pluralStringResource(
                                R.plurals.note_count_plural,
                                folder.noteCount,
                                folder.noteCount,
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        EditorialPillBadge(
                            text = pluralStringResource(
                                R.plurals.flashcard_count_plural,
                                folder.flashcardCount,
                                folder.flashcardCount,
                            ),
                            containerColor = accentColors.container,
                            contentColor = accentColors.onContainer,
                            size = EditorialPillBadgeSize.Compact,
                        )
                    }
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
                                folder.name,
                            ),
                            modifier = Modifier.size(dimensions.iconMd),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    DropdownMenu(
                        expanded = isMenuExpanded,
                        onDismissRequest = { isMenuExpanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.folders_rename_action)) },
                            onClick = {
                                isMenuExpanded = false
                                onRenameClick()
                            },
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(R.string.folders_delete_action),
                                    color = MaterialTheme.colorScheme.error,
                                )
                            },
                            onClick = {
                                isMenuExpanded = false
                                onDeleteClick()
                            },
                        )
                    }
                }
            }
        }
    }
}
