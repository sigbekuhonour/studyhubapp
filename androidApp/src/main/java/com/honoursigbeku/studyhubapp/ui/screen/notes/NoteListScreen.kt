package com.honoursigbeku.studyhubapp.ui.screen.notes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import com.honoursigbeku.studyhubapp.R
import com.honoursigbeku.studyhubapp.domain.note.NoteId
import com.honoursigbeku.studyhubapp.domain.note.NoteSortOrder
import com.honoursigbeku.studyhubapp.presentation.notes.NoteListItem
import com.honoursigbeku.studyhubapp.presentation.notes.NoteListUiState
import com.honoursigbeku.studyhubapp.ui.components.button.BackNavigationButton
import com.honoursigbeku.studyhubapp.ui.components.dialog.ConfirmationDialog
import com.honoursigbeku.studyhubapp.ui.components.feedback.EditorialEmptyStateCard
import com.honoursigbeku.studyhubapp.ui.components.feedback.EditorialLoadingBox
import com.honoursigbeku.studyhubapp.ui.components.feedback.ErrorBanner
import com.honoursigbeku.studyhubapp.ui.components.search.EditorialSearchBar
import com.honoursigbeku.studyhubapp.ui.mapper.toUserMessage
import com.honoursigbeku.studyhubapp.ui.theme.StudyHubTheme

@Composable
fun NoteListScreen(
    uiState: NoteListUiState,
    onNavigateBack: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleSortOrder: () -> Unit,
    onOpenNote: (NoteId) -> Unit,
    onCreateNoteClick: () -> Unit,
    onTogglePin: (NoteId) -> Unit,
    onMoveToTrash: (NoteId) -> Unit,
    onRestoreNote: (NoteId) -> Unit,
    onDeletePermanently: (NoteId) -> Unit,
    onEmptyTrash: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimensions = StudyHubTheme.dimensions
    var notePendingPermanentDeletion by remember { mutableStateOf<NoteListItem?>(null) }
    var isEmptyTrashDialogVisible by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            NoteListTopBar(
                folderName = uiState.folderName,
                isTrash = uiState.isTrash,
                hasNotes = uiState.notes.isNotEmpty(),
                sortOrder = uiState.sortOrder,
                onNavigateBack = onNavigateBack,
                onToggleSortOrder = onToggleSortOrder,
                onEmptyTrashClick = { isEmptyTrashDialogVisible = true },
            )
        },
        floatingActionButton = {
            if (!uiState.isTrash) {
                FloatingActionButton(
                    onClick = onCreateNoteClick,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(dimensions.radiusLg),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.new_notes),
                        contentDescription = stringResource(R.string.notes_create_fab_cd),
                        modifier = Modifier.size(dimensions.iconLg),
                    )
                }
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = dimensions.spacingXxl,
                end = dimensions.spacingXxl,
                top = dimensions.spacingSm,
                bottom = dimensions.fabClearance,
            ),
            verticalArrangement = Arrangement.spacedBy(dimensions.spacingMd),
        ) {
            if (uiState.isTrash) {
                item(key = "trash_banner") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(dimensions.radiusMd),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(dimensions.hairline, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Row(
                            modifier = Modifier.padding(dimensions.spacingMd),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(dimensions.spacingSm),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.deleted_folder),
                                contentDescription = null,
                                modifier = Modifier.size(dimensions.iconMd),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = stringResource(R.string.notes_trash_banner),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            item(key = "search_bar") {
                EditorialSearchBar(
                    query = uiState.searchQuery,
                    placeholder = stringResource(R.string.notes_search_placeholder, uiState.folderName),
                    onQueryChange = onSearchQueryChange,
                )
            }

            uiState.error?.let { domainError ->
                item(key = "error_banner") {
                    ErrorBanner(
                        message = domainError.toUserMessage(),
                        onDismiss = onDismissError,
                    )
                }
            }

            when {
                uiState.isLoading -> {
                    item(key = "loading") {
                        EditorialLoadingBox(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = dimensions.spacingHero),
                        )
                    }
                }
                uiState.isEmpty -> {
                    item(key = "empty") {
                        EmptyNotesState(
                            isTrash = uiState.isTrash,
                            hasSearchQuery = uiState.searchQuery.isNotBlank(),
                            onCreateNoteClick = onCreateNoteClick,
                        )
                    }
                }
                else -> {
                    items(
                        items = uiState.notes,
                        key = { note -> note.id.value },
                    ) { note ->
                        EditorialNoteCard(
                            note = note,
                            isTrash = uiState.isTrash,
                            onOpenClick = { onOpenNote(note.id) },
                            onTogglePin = { onTogglePin(note.id) },
                            onMoveToTrash = { onMoveToTrash(note.id) },
                            onRestoreNote = { onRestoreNote(note.id) },
                            onDeletePermanentlyClick = { notePendingPermanentDeletion = note },
                        )
                    }
                }
            }
        }
    }

    notePendingPermanentDeletion?.let { note ->
        ConfirmationDialog(
            title = stringResource(R.string.notes_delete_permanent_title),
            body = stringResource(R.string.notes_delete_permanent_body),
            confirmLabel = stringResource(R.string.common_delete),
            onConfirm = {
                onDeletePermanently(note.id)
                notePendingPermanentDeletion = null
            },
            onDismiss = { notePendingPermanentDeletion = null },
        )
    }

    if (isEmptyTrashDialogVisible) {
        ConfirmationDialog(
            title = stringResource(R.string.notes_empty_trash_dialog_title),
            body = stringResource(R.string.notes_empty_trash_dialog_body),
            confirmLabel = stringResource(R.string.notes_empty_trash_action),
            onConfirm = {
                onEmptyTrash()
                isEmptyTrashDialogVisible = false
            },
            onDismiss = { isEmptyTrashDialogVisible = false },
        )
    }
}

@Composable
private fun NoteListTopBar(
    folderName: String,
    isTrash: Boolean,
    hasNotes: Boolean,
    sortOrder: NoteSortOrder,
    onNavigateBack: () -> Unit,
    onToggleSortOrder: () -> Unit,
    onEmptyTrashClick: () -> Unit,
) {
    val dimensions = StudyHubTheme.dimensions
    val sortDescription = stringResource(R.string.notes_sort_toggle_cd)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(
                start = dimensions.spacingSm,
                end = dimensions.spacingLg,
                top = dimensions.spacingSm,
                bottom = dimensions.spacingSm,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensions.spacingXs),
    ) {
        BackNavigationButton(onClick = onNavigateBack)

        Text(
            text = folderName,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )

        if (isTrash) {
            if (hasNotes) {
                TextButton(
                    onClick = onEmptyTrashClick,
                    modifier = Modifier.defaultMinSize(minHeight = dimensions.minTouchTarget),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.notes_empty_trash_action),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        } else {
            TextButton(
                onClick = onToggleSortOrder,
                modifier = Modifier
                    .defaultMinSize(minHeight = dimensions.minTouchTarget)
                    .semantics { contentDescription = sortDescription },
            ) {
                Icon(
                    painter = painterResource(R.drawable.sort_icon),
                    contentDescription = null,
                    modifier = Modifier.size(dimensions.iconSm),
                )
                Spacer(modifier = Modifier.width(dimensions.spacingXs))
                Text(
                    text = when (sortOrder) {
                        NoteSortOrder.UPDATED_DESC -> stringResource(R.string.notes_sort_updated)
                        NoteSortOrder.TITLE_ASC -> stringResource(R.string.notes_sort_title)
                    },
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun EmptyNotesState(
    isTrash: Boolean,
    hasSearchQuery: Boolean,
    onCreateNoteClick: () -> Unit,
) {
    val dimensions = StudyHubTheme.dimensions
    val titleRes = when {
        hasSearchQuery -> R.string.notes_empty_search_title
        isTrash -> R.string.notes_empty_trash_title
        else -> R.string.notes_empty_folder_title
    }
    val bodyRes = when {
        hasSearchQuery -> R.string.notes_empty_search_body
        isTrash -> R.string.notes_empty_trash_body
        else -> R.string.notes_empty_folder_body
    }
    val canCreateNote = !isTrash && !hasSearchQuery

    EditorialEmptyStateCard(
        iconResId = if (isTrash) R.drawable.deleted_folder else R.drawable.note_icon,
        title = stringResource(titleRes),
        body = stringResource(bodyRes),
        modifier = Modifier.padding(top = dimensions.spacingLg),
        actionLabel = if (canCreateNote) stringResource(R.string.notes_create_fab_cd) else null,
        onActionClick = if (canCreateNote) onCreateNoteClick else null,
    )
}
