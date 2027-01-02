package com.honoursigbeku.studyhubapp.ui.screen.folders

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextOverflow
import com.honoursigbeku.studyhubapp.R
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.library.FolderType
import com.honoursigbeku.studyhubapp.presentation.folders.FolderListItem
import com.honoursigbeku.studyhubapp.ui.theme.StudyHubTheme

@Composable
internal fun QuickAccessSection(
    folders: List<FolderListItem>,
    onOpenFolder: (FolderId) -> Unit,
) {
    val dimensions = StudyHubTheme.dimensions

    Column(verticalArrangement = Arrangement.spacedBy(dimensions.spacingMd)) {
        Text(
            text = stringResource(R.string.folders_quick_access_section),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimensions.spacingMd),
        ) {
            folders.forEach { folder ->
                QuickAccessFolderCard(
                    folder = folder,
                    onClick = { onOpenFolder(folder.id) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun QuickAccessFolderCard(
    folder: FolderListItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimensions = StudyHubTheme.dimensions
    val isTrash = folder.type == FolderType.TRASH
    val iconResId = if (isTrash) R.drawable.deleted_folder else R.drawable.add_notes
    val iconContainer = if (isTrash) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }
    val iconTint = if (isTrash) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }

    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = dimensions.quickAccessCardMinHeight)
            .clip(RoundedCornerShape(dimensions.radiusLg))
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(dimensions.radiusLg),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(dimensions.hairline, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(dimensions.spacingLg),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                modifier = Modifier.size(dimensions.badgeIconBox),
                shape = RoundedCornerShape(dimensions.radiusSm),
                color = iconContainer,
                contentColor = iconTint,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(iconResId),
                        contentDescription = null,
                        modifier = Modifier.size(dimensions.iconMd),
                    )
                }
            }

            Spacer(modifier = Modifier.height(dimensions.spacingMd))

            Column(verticalArrangement = Arrangement.spacedBy(dimensions.spacingXxs)) {
                Text(
                    text = folder.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = pluralStringResource(
                        R.plurals.note_count_plural,
                        folder.noteCount,
                        folder.noteCount,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
