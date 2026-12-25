package com.honoursigbeku.studyhubapp.ui.screen.notes

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.honoursigbeku.studyhubapp.R
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.presentation.folders.FolderListItem
import com.honoursigbeku.studyhubapp.presentation.notes.NoteEditorUiState
import com.honoursigbeku.studyhubapp.presentation.notes.SaveStatus
import com.honoursigbeku.studyhubapp.ui.components.badge.EditorialPillBadge
import com.honoursigbeku.studyhubapp.ui.components.badge.StatusDot
import com.honoursigbeku.studyhubapp.ui.components.button.BackNavigationButton
import com.honoursigbeku.studyhubapp.ui.components.dialog.ConfirmationDialog
import com.honoursigbeku.studyhubapp.ui.components.feedback.EditorialLoadingBox
import com.honoursigbeku.studyhubapp.ui.components.feedback.ErrorBanner
import com.honoursigbeku.studyhubapp.ui.components.sheet.EditorialModalBottomSheet
import com.honoursigbeku.studyhubapp.ui.components.sheet.FlashcardFormBottomSheet
import com.honoursigbeku.studyhubapp.ui.mapper.toUserMessage
import com.honoursigbeku.studyhubapp.ui.theme.FolderAccentPalette
import com.honoursigbeku.studyhubapp.ui.theme.StudyHubTheme

@Composable
fun NoteEditorScreen(
    uiState: NoteEditorUiState,
    onNavigateBack: () -> Unit,
    onTitleChange: (String) -> Unit,
    onContentChange: (String) -> Unit,
    onFlushPendingSave: () -> Unit,
    onTogglePin: () -> Unit,
    onMoveToFolder: (FolderId) -> Unit,
    onMoveToTrash: () -> Unit,
    onOpenFlashcardsClick: () -> Unit,
    onQuickAddFlashcard: (prompt: String, answer: String) -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimensions = StudyHubTheme.dimensions
    var isMoveFolderSheetVisible by rememberSaveable { mutableStateOf(false) }
    var isQuickAddCardSheetVisible by rememberSaveable { mutableStateOf(false) }
    var isTrashConfirmationVisible by rememberSaveable { mutableStateOf(false) }
    val bodyFocusRequester = remember { FocusRequester() }

    val handleBackNavigation = {
        onFlushPendingSave()
        onNavigateBack()
    }

    BackHandler(onBack = handleBackNavigation)

    DisposableEffect(Unit) {
        onDispose {
            onFlushPendingSave()
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        onFlushPendingSave()
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            NoteEditorTopBar(
                saveStatus = uiState.saveStatus,
                isPinned = uiState.isPinned,
                isInTrash = uiState.isInTrash,
                isNoteAvailable = !uiState.isNoteMissing && !uiState.isLoading,
                onNavigateBack = handleBackNavigation,
                onTogglePin = onTogglePin,
                onOpenMoveFolderSheet = { isMoveFolderSheetVisible = true },
                onMoveToTrashClick = { isTrashConfirmationVisible = true },
            )
        },
        bottomBar = {
            if (!uiState.isLoading && !uiState.isNoteMissing) {
                NoteEditorBottomBar(
                    flashcardCount = uiState.flashcardCount,
                    isInTrash = uiState.isInTrash,
                    onOpenFlashcardsClick = {
                        onFlushPendingSave()
                        onOpenFlashcardsClick()
                    },
                    onAddCardClick = { isQuickAddCardSheetVisible = true },
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            uiState.error?.let { domainError ->
                ErrorBanner(
                    message = domainError.toUserMessage(),
                    onDismiss = onDismissError,
                    modifier = Modifier.padding(
                        horizontal = dimensions.spacingXxl,
                        vertical = dimensions.spacingSm,
                    ),
                )
            }

            when {
                uiState.isLoading -> {
                    EditorialLoadingBox(modifier = Modifier.fillMaxSize())
                }
                uiState.isNoteMissing -> {
                    MissingNoteContent(onNavigateBack = onNavigateBack)
                }
                else -> {
                    val currentFolder = uiState.availableFolders.firstOrNull { it.id == uiState.folderId }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(
                                start = dimensions.spacingXxl,
                                end = dimensions.spacingXxl,
                                top = dimensions.spacingSm,
                                bottom = dimensions.spacingXxxl,
                            ),
                        verticalArrangement = Arrangement.spacedBy(dimensions.spacingLg),
                    ) {
                        EditorMetadataRow(
                            currentFolder = currentFolder,
                            isInTrash = uiState.isInTrash,
                            wordCount = uiState.wordCount,
                            onFolderClick = {
                                if (!uiState.isInTrash) {
                                    isMoveFolderSheetVisible = true
                                }
                            },
                        )

                        BasicTextField(
                            value = uiState.title,
                            onValueChange = onTitleChange,
                            readOnly = uiState.isInTrash,
                            textStyle = MaterialTheme.typography.headlineMedium.copy(
                                color = MaterialTheme.colorScheme.onBackground,
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                                imeAction = ImeAction.Next,
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = { bodyFocusRequester.requestFocus() },
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            decorationBox = { innerTextField ->
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    if (uiState.title.isEmpty()) {
                                        Text(
                                            text = stringResource(R.string.editor_title_placeholder),
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = MaterialTheme.colorScheme.outline,
                                        )
                                    }
                                    innerTextField()
                                }
                            },
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        BasicTextField(
                            value = uiState.content,
                            onValueChange = onContentChange,
                            readOnly = uiState.isInTrash,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onBackground,
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = dimensions.editorBodyMinHeight)
                                .focusRequester(bodyFocusRequester),
                            decorationBox = { innerTextField ->
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    if (uiState.content.isEmpty()) {
                                        Text(
                                            text = stringResource(R.string.editor_content_placeholder),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.outline,
                                        )
                                    }
                                    innerTextField()
                                }
                            },
                        )
                    }
                }
            }
        }
    }

    if (isMoveFolderSheetVisible) {
        MoveToFolderBottomSheet(
            folders = uiState.availableFolders,
            currentFolderId = uiState.folderId,
            onSelectFolder = { targetFolderId ->
                onMoveToFolder(targetFolderId)
                isMoveFolderSheetVisible = false
            },
            onDismiss = { isMoveFolderSheetVisible = false },
        )
    }

    if (isQuickAddCardSheetVisible) {
        FlashcardFormBottomSheet(
            title = stringResource(R.string.flashcards_sheet_create_title),
            confirmLabel = stringResource(R.string.common_create),
            onConfirm = { prompt, answer ->
                onQuickAddFlashcard(prompt, answer)
                isQuickAddCardSheetVisible = false
            },
            onDismiss = { isQuickAddCardSheetVisible = false },
        )
    }

    if (isTrashConfirmationVisible) {
        ConfirmationDialog(
            title = stringResource(R.string.editor_trash_dialog_title),
            body = stringResource(R.string.editor_trash_dialog_body),
            confirmLabel = stringResource(R.string.notes_action_move_to_trash),
            onConfirm = {
                isTrashConfirmationVisible = false
                onMoveToTrash()
            },
            onDismiss = { isTrashConfirmationVisible = false },
        )
    }
}

@Composable
private fun NoteEditorTopBar(
    saveStatus: SaveStatus,
    isPinned: Boolean,
    isInTrash: Boolean,
    isNoteAvailable: Boolean,
    onNavigateBack: () -> Unit,
    onTogglePin: () -> Unit,
    onOpenMoveFolderSheet: () -> Unit,
    onMoveToTrashClick: () -> Unit,
) {
    val dimensions = StudyHubTheme.dimensions

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = dimensions.spacingSm, vertical = dimensions.spacingXs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BackNavigationButton(onClick = onNavigateBack)

        SaveStatusPill(saveStatus = saveStatus)

        Spacer(modifier = Modifier.weight(1f))

        if (isNoteAvailable && !isInTrash) {
            IconButton(
                onClick = onTogglePin,
                modifier = Modifier.defaultMinSize(
                    minWidth = dimensions.minTouchTarget,
                    minHeight = dimensions.minTouchTarget,
                ),
            ) {
                Icon(
                    painter = painterResource(
                        if (isPinned) R.drawable.pin_filled else R.drawable.pin_outline
                    ),
                    contentDescription = stringResource(
                        if (isPinned) R.string.editor_unpin_cd else R.string.editor_pin_cd
                    ),
                    modifier = Modifier.size(dimensions.iconMd),
                    tint = if (isPinned) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }

            IconButton(
                onClick = onOpenMoveFolderSheet,
                modifier = Modifier.defaultMinSize(
                    minWidth = dimensions.minTouchTarget,
                    minHeight = dimensions.minTouchTarget,
                ),
            ) {
                Icon(
                    painter = painterResource(R.drawable.folder_icon),
                    contentDescription = stringResource(R.string.editor_move_folder_cd),
                    modifier = Modifier.size(dimensions.iconMd),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            IconButton(
                onClick = onMoveToTrashClick,
                modifier = Modifier.defaultMinSize(
                    minWidth = dimensions.minTouchTarget,
                    minHeight = dimensions.minTouchTarget,
                ),
            ) {
                Icon(
                    painter = painterResource(R.drawable.delete_icon),
                    contentDescription = stringResource(R.string.editor_move_trash_cd),
                    modifier = Modifier.size(dimensions.iconMd),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SaveStatusPill(saveStatus: SaveStatus) {
    val dimensions = StudyHubTheme.dimensions
    val editorialColors = StudyHubTheme.colors

    val (containerColor, contentColor, labelResId) = when (saveStatus) {
        SaveStatus.IDLE -> return
        SaveStatus.SAVING -> Triple(
            editorialColors.savingBadgeContainer,
            editorialColors.onSavingBadge,
            R.string.editor_save_status_saving,
        )
        SaveStatus.SAVED -> Triple(
            editorialColors.savedBadgeContainer,
            editorialColors.onSavedBadge,
            R.string.editor_save_status_saved,
        )
        SaveStatus.ERROR -> Triple(
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
            R.string.editor_save_status_error,
        )
    }

    EditorialPillBadge(
        text = stringResource(labelResId),
        containerColor = containerColor,
        contentColor = contentColor,
        leadingContent = if (saveStatus == SaveStatus.SAVED) {
            {
                Icon(
                    painter = painterResource(R.drawable.check),
                    contentDescription = null,
                    modifier = Modifier.size(dimensions.iconXs),
                )
            }
        } else {
            null
        },
    )
}

@Composable
private fun EditorMetadataRow(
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
private fun NoteEditorBottomBar(
    flashcardCount: Int,
    isInTrash: Boolean,
    onOpenFlashcardsClick: () -> Unit,
    onAddCardClick: () -> Unit,
) {
    val dimensions = StudyHubTheme.dimensions

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = dimensions.elevationSubtle,
        border = BorderStroke(dimensions.hairline, MaterialTheme.colorScheme.outlineVariant),
    ) {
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

@Composable
private fun MissingNoteContent(onNavigateBack: () -> Unit) {
    val dimensions = StudyHubTheme.dimensions

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensions.spacingXxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimensions.spacingMd, Alignment.CenterVertically),
    ) {
        Text(
            text = stringResource(R.string.editor_missing_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = stringResource(R.string.editor_missing_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(
            onClick = onNavigateBack,
            shape = RoundedCornerShape(dimensions.radiusMd),
            modifier = Modifier.defaultMinSize(minHeight = dimensions.minTouchTarget),
        ) {
            Text(stringResource(R.string.common_back_cd))
        }
    }
}

@Composable
private fun MoveToFolderBottomSheet(
    folders: List<FolderListItem>,
    currentFolderId: FolderId?,
    onSelectFolder: (FolderId) -> Unit,
    onDismiss: () -> Unit,
) {
    val dimensions = StudyHubTheme.dimensions

    EditorialModalBottomSheet(
        title = stringResource(R.string.editor_move_sheet_title),
        onDismiss = onDismiss,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(dimensions.spacingSm)) {
            folders.forEach { folder ->
                val isSelected = folder.id == currentFolderId
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(dimensions.radiusMd))
                        .clickable(role = Role.Button) { onSelectFolder(folder.id) },
                    shape = RoundedCornerShape(dimensions.radiusMd),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    border = BorderStroke(
                        width = dimensions.hairline,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = dimensions.minTouchTarget)
                            .padding(horizontal = dimensions.spacingLg, vertical = dimensions.spacingMd),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(dimensions.spacingMd),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.folder_icon),
                                contentDescription = null,
                                modifier = Modifier.size(dimensions.iconMd),
                            )
                            Text(
                                text = folder.name,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        if (isSelected) {
                            Icon(
                                painter = painterResource(R.drawable.check),
                                contentDescription = null,
                                modifier = Modifier.size(dimensions.iconMd),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }
            }
        }
    }
}
