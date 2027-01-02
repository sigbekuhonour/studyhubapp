package com.honoursigbeku.studyhubapp.ui.screen.notes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.honoursigbeku.studyhubapp.R
import com.honoursigbeku.studyhubapp.presentation.folders.FolderListItem
import com.honoursigbeku.studyhubapp.ui.components.badge.EditorialPillBadge
import com.honoursigbeku.studyhubapp.ui.components.badge.StatusDot
import com.honoursigbeku.studyhubapp.ui.theme.FolderAccentPalette
import com.honoursigbeku.studyhubapp.ui.theme.StudyHubTheme

@Composable
internal fun EditorMetadataRow(
    currentFolder: FolderListItem?,
    isInTrash: Boolean,
    wordCount: Int,
    onFolderClick: () -> Unit,
) {
    val dimensions = StudyHubTheme.dimensions

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        if (isInTrash) {
            EditorialPillBadge(
                text = stringResource(R.string.editor_trash_readonly_badge),
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
            )
        } else {
            val accentColors = if (currentFolder != null && !currentFolder.isSystemFolder) {
                FolderAccentPalette.resolve(currentFolder.accentKey, currentFolder.id.value)
            } else {
                null
            }

            EditorialPillBadge(
                text = currentFolder?.name ?: stringResource(R.string.editor_folder_chip_fallback),
                containerColor = accentColors?.container ?: MaterialTheme.colorScheme.surfaceContainer,
                contentColor = accentColors?.onContainer ?: MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .defaultMinSize(
                        minWidth = dimensions.minTouchTarget,
                        minHeight = dimensions.minTouchTarget,
                    )
                    .clip(RoundedCornerShape(dimensions.radiusPill))
                    .clickable(role = Role.Button, onClick = onFolderClick),
                leadingContent = {
                    if (accentColors != null) {
                        StatusDot(color = accentColors.accent)
                    } else {
                        Icon(
                            painter = painterResource(R.drawable.folder_icon),
                            contentDescription = null,
                            modifier = Modifier.size(dimensions.iconXs),
                        )
                    }
                },
            )
        }

        Text(
            text = pluralStringResource(
                R.plurals.word_count_plural,
                wordCount,
                wordCount,
            ),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
internal fun NoteEditorBottomBar(
    flashcardCount: Int,
    isInTrash: Boolean,
    onOpenFlashcardsClick: () -> Unit,
    onAddCardClick: () -> Unit,
) {
    val dimensions = StudyHubTheme.dimensions

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = dimensions.elevationSubtle,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(
                thickness = dimensions.hairline,
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = dimensions.spacingLg, vertical = dimensions.spacingSm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensions.spacingMd),
            ) {
                FilledTonalButton(
                    onClick = onOpenFlashcardsClick,
                    shape = RoundedCornerShape(dimensions.radiusPill),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = dimensions.minTouchTarget),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.flashcards_icon),
                        contentDescription = null,
                        modifier = Modifier.size(dimensions.iconSm),
                    )
                    Spacer(modifier = Modifier.width(dimensions.spacingSm))
                    Text(
                        text = stringResource(R.string.editor_study_cards_pill, flashcardCount),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                if (!isInTrash) {
                    OutlinedButton(
                        onClick = onAddCardClick,
                        shape = RoundedCornerShape(dimensions.radiusPill),
                        modifier = Modifier.defaultMinSize(minHeight = dimensions.minTouchTarget),
                    ) {
                        Text(
                            text = stringResource(R.string.editor_add_card_action),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}
