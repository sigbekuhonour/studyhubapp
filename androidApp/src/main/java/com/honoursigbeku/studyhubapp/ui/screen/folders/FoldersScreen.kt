package com.honoursigbeku.studyhubapp.ui.screen.folders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.honoursigbeku.studyhubapp.R
import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.workspace.ThemePreference
import com.honoursigbeku.studyhubapp.presentation.folders.FolderListItem
import com.honoursigbeku.studyhubapp.presentation.folders.FoldersUiState
import com.honoursigbeku.studyhubapp.ui.components.dialog.ConfirmationDialog
import com.honoursigbeku.studyhubapp.ui.components.feedback.EditorialEmptyStateCard
import com.honoursigbeku.studyhubapp.ui.components.feedback.EditorialLoadingBox
import com.honoursigbeku.studyhubapp.ui.components.feedback.ErrorBanner
import com.honoursigbeku.studyhubapp.ui.components.search.EditorialSearchBar
import com.honoursigbeku.studyhubapp.ui.components.sheet.FolderEditorBottomSheet
import com.honoursigbeku.studyhubapp.ui.components.sheet.FolderSheetMode
import com.honoursigbeku.studyhubapp.ui.components.sheet.WorkspaceSettingsBottomSheet
import com.honoursigbeku.studyhubapp.ui.mapper.toUserMessage
import com.honoursigbeku.studyhubapp.ui.theme.StudyHubTheme

@Composable
fun FoldersScreen(
    uiState: FoldersUiState,
    onSearchQueryChange: (String) -> Unit,
    onOpenFolder: (FolderId) -> Unit,
    onCreateFolder: (name: String, accentKey: String?) -> Unit,
    onRenameFolder: (FolderId, String) -> Unit,
    onDeleteFolder: (FolderId) -> Unit,
    onThemePreferenceChange: (ThemePreference) -> Unit,
    onCreateQuickNoteClick: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
    externalError: DomainError? = null,
) {
    val dimensions = StudyHubTheme.dimensions
    var activeSheetMode by remember { mutableStateOf<FolderSheetMode?>(null) }
    var folderPendingDeletion by remember { mutableStateOf<FolderListItem?>(null) }
    var isSettingsSheetVisible by rememberSaveable { mutableStateOf(false) }

    val displayedError = uiState.error ?: externalError

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            FoldersEditorialHeader(
                onOpenSettingsClick = { isSettingsSheetVisible = true },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreateQuickNoteClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(dimensions.radiusLg),
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.new_notes),
                        contentDescription = null,
                        modifier = Modifier.size(dimensions.iconMd),
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.folders_quick_note_fab),
                        style = MaterialTheme.typography.labelLarge,
                    )
                },
            )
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
            verticalArrangement = Arrangement.spacedBy(dimensions.spacingLg),
        ) {
            item(key = "search_bar") {
                EditorialSearchBar(
                    query = uiState.searchQuery,
                    placeholder = stringResource(R.string.folders_search_placeholder),
                    onQueryChange = onSearchQueryChange,
                )
            }

            if (displayedError != null) {
                item(key = "error_banner") {
                    ErrorBanner(
                        message = displayedError.toUserMessage(),
                        onDismiss = onDismissError,
                    )
                }
            }

            if (uiState.isLoading) {
                item(key = "loading_state") {
                    EditorialLoadingBox(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = dimensions.spacingHero),
                    )
                }
            } else {
                if (uiState.quickAccessFolders.isNotEmpty()) {
                    item(key = "quick_access_section") {
                        QuickAccessSection(
                            folders = uiState.quickAccessFolders,
                            onOpenFolder = onOpenFolder,
                        )
                    }
                }

                item(key = "subjects_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = dimensions.spacingSm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.folders_subjects_section),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        TextButton(
                            onClick = { activeSheetMode = FolderSheetMode.Create },
                            modifier = Modifier.defaultMinSize(minHeight = dimensions.minTouchTarget),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.add_circle),
                                contentDescription = null,
                                modifier = Modifier.size(dimensions.iconSm),
                            )
                            Spacer(modifier = Modifier.width(dimensions.spacingXs))
                            Text(
                                text = stringResource(R.string.folders_new_folder_action),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }

                if (uiState.customFolders.isEmpty()) {
                    item(key = "empty_folders") {
                        val hasSearchQuery = uiState.searchQuery.isNotBlank()
                        EditorialEmptyStateCard(
                            iconResId = R.drawable.new_folder,
                            title = stringResource(
                                if (hasSearchQuery) R.string.folders_search_empty_title else R.string.folders_empty_title
                            ),
                            body = stringResource(
                                if (hasSearchQuery) R.string.folders_search_empty_body else R.string.folders_empty_body
                            ),
                            actionLabel = if (hasSearchQuery) null else stringResource(R.string.folders_new_folder_action),
                            onActionClick = if (hasSearchQuery) null else {
                                { activeSheetMode = FolderSheetMode.Create }
                            },
                        )
                    }
                } else {
                    items(
                        items = uiState.customFolders,
                        key = { folder -> folder.id.value },
                    ) { folder ->
                        SubjectFolderCard(
                            folder = folder,
                            onOpenClick = { onOpenFolder(folder.id) },
                            onRenameClick = {
                                activeSheetMode = FolderSheetMode.Rename(
                                    folderId = folder.id,
                                    currentName = folder.name,
                                )
                            },
                            onDeleteClick = { folderPendingDeletion = folder },
                        )
                    }
                }
            }
        }
    }

    activeSheetMode?.let { mode ->
        FolderEditorBottomSheet(
            mode = mode,
            onDismiss = { activeSheetMode = null },
            onCreateFolder = { name, accentKey ->
                onCreateFolder(name, accentKey)
                activeSheetMode = null
            },
            onRenameFolder = { folderId, newName ->
                onRenameFolder(folderId, newName)
                activeSheetMode = null
            },
        )
    }

    folderPendingDeletion?.let { folder ->
        ConfirmationDialog(
            title = stringResource(R.string.folder_delete_dialog_title, folder.name),
            body = stringResource(R.string.folder_delete_dialog_body),
            confirmLabel = stringResource(R.string.common_delete),
            onConfirm = {
                onDeleteFolder(folder.id)
                folderPendingDeletion = null
            },
            onDismiss = { folderPendingDeletion = null },
        )
    }

    if (isSettingsSheetVisible) {
        WorkspaceSettingsBottomSheet(
            selectedPreference = uiState.themePreference,
            onSelectThemePreference = onThemePreferenceChange,
            onDismiss = { isSettingsSheetVisible = false },
        )
    }
}
