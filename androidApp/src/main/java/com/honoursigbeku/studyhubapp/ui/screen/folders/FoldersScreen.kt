package com.honoursigbeku.studyhubapp.ui.screen.folders

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import com.honoursigbeku.studyhubapp.R
import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.library.FolderType
import com.honoursigbeku.studyhubapp.domain.workspace.ThemePreference
import com.honoursigbeku.studyhubapp.presentation.folders.FolderListItem
import com.honoursigbeku.studyhubapp.presentation.folders.FoldersUiState
import com.honoursigbeku.studyhubapp.ui.components.badge.EditorialPillBadge
import com.honoursigbeku.studyhubapp.ui.components.badge.EditorialPillBadgeSize
import com.honoursigbeku.studyhubapp.ui.components.badge.StatusDot
import com.honoursigbeku.studyhubapp.ui.components.button.EditorialSheetActions
import com.honoursigbeku.studyhubapp.ui.components.dialog.ConfirmationDialog
import com.honoursigbeku.studyhubapp.ui.components.feedback.EditorialEmptyStateCard
import com.honoursigbeku.studyhubapp.ui.components.feedback.EditorialLoadingBox
import com.honoursigbeku.studyhubapp.ui.components.feedback.ErrorBanner
import com.honoursigbeku.studyhubapp.ui.components.search.EditorialSearchBar
import com.honoursigbeku.studyhubapp.ui.components.sheet.EditorialModalBottomSheet
import com.honoursigbeku.studyhubapp.ui.mapper.toUserMessage
import com.honoursigbeku.studyhubapp.ui.theme.FolderAccentOption
import com.honoursigbeku.studyhubapp.ui.theme.FolderAccentPalette
import com.honoursigbeku.studyhubapp.ui.theme.StudyHubTheme

private sealed interface FolderSheetMode {
    data object Create : FolderSheetMode
    data class Rename(val folderId: FolderId, val currentName: String) : FolderSheetMode
}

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

@Composable
private fun FoldersEditorialHeader(
    onOpenSettingsClick: () -> Unit,
) {
    val dimensions = StudyHubTheme.dimensions
    val editorialColors = StudyHubTheme.colors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(
                start = dimensions.spacingXxl,
                end = dimensions.spacingLg,
                top = dimensions.spacingMd,
                bottom = dimensions.spacingSm,
            ),
        verticalArrangement = Arrangement.spacedBy(dimensions.spacingXs),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            EditorialPillBadge(
                text = stringResource(R.string.folders_offline_badge),
                containerColor = editorialColors.offlineBadgeContainer,
                contentColor = editorialColors.onOfflineBadge,
                leadingContent = { StatusDot(color = editorialColors.offlineDot) },
            )

            IconButton(
                onClick = onOpenSettingsClick,
                modifier = Modifier.defaultMinSize(
                    minWidth = dimensions.minTouchTarget,
                    minHeight = dimensions.minTouchTarget,
                ),
            ) {
                Icon(
                    painter = painterResource(R.drawable.settings),
                    contentDescription = stringResource(R.string.folders_settings_cd),
                    modifier = Modifier.size(dimensions.iconLg),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        Text(
            text = stringResource(R.string.folders_title),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

@Composable
private fun QuickAccessSection(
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

@Composable
private fun SubjectFolderCard(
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FolderEditorBottomSheet(
    mode: FolderSheetMode,
    onDismiss: () -> Unit,
    onCreateFolder: (name: String, accentKey: String?) -> Unit,
    onRenameFolder: (FolderId, String) -> Unit,
) {
    val dimensions = StudyHubTheme.dimensions
    var nameInput by rememberSaveable(mode.toString()) {
        mutableStateOf(
            when (mode) {
                FolderSheetMode.Create -> ""
                is FolderSheetMode.Rename -> mode.currentName
            }
        )
    }
    var selectedAccent by rememberSaveable(mode.toString()) {
        mutableStateOf(FolderAccentOption.SAGE)
    }

    val submitAction = {
        when (mode) {
            FolderSheetMode.Create -> onCreateFolder(nameInput, selectedAccent.key)
            is FolderSheetMode.Rename -> onRenameFolder(mode.folderId, nameInput)
        }
    }

    EditorialModalBottomSheet(
        title = when (mode) {
            FolderSheetMode.Create -> stringResource(R.string.folder_sheet_create_title)
            is FolderSheetMode.Rename -> stringResource(R.string.folder_sheet_rename_title)
        },
        onDismiss = onDismiss,
    ) {
        OutlinedTextField(
            value = nameInput,
            onValueChange = { nameInput = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(dimensions.radiusMd),
            label = { Text(stringResource(R.string.folder_sheet_name_label)) },
            placeholder = { Text(stringResource(R.string.folder_sheet_name_placeholder)) },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    if (nameInput.isNotBlank()) {
                        submitAction()
                    }
                },
            ),
        )

        if (mode is FolderSheetMode.Create) {
            Column(verticalArrangement = Arrangement.spacedBy(dimensions.spacingSm)) {
                Text(
                    text = stringResource(R.string.folder_sheet_accent_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(dimensions.spacingSm),
                    verticalArrangement = Arrangement.spacedBy(dimensions.spacingSm),
                ) {
                    FolderAccentOption.entries.forEach { option ->
                        AccentSwatchOption(
                            option = option,
                            isSelected = option == selectedAccent,
                            onSelect = { selectedAccent = option },
                        )
                    }
                }
            }
        }

        EditorialSheetActions(
            confirmLabel = when (mode) {
                FolderSheetMode.Create -> stringResource(R.string.common_create)
                is FolderSheetMode.Rename -> stringResource(R.string.common_save)
            },
            onConfirm = submitAction,
            onDismiss = onDismiss,
            isConfirmEnabled = nameInput.isNotBlank(),
        )
    }
}

@Composable
private fun AccentSwatchOption(
    option: FolderAccentOption,
    isSelected: Boolean,
    onSelect: () -> Unit,
) {
    val dimensions = StudyHubTheme.dimensions
    val colors = FolderAccentPalette.colorsFor(option)
    val label = stringResource(option.labelResId)
    val selectDescription = stringResource(R.string.accent_select_cd, label)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimensions.spacingXxs),
    ) {
        Box(
            modifier = Modifier
                .size(dimensions.accentSwatchSize)
                .clip(CircleShape)
                .selectable(
                    selected = isSelected,
                    onClick = onSelect,
                    role = Role.RadioButton,
                )
                .semantics { contentDescription = selectDescription },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(dimensions.accentSwatchInner)
                    .clip(CircleShape)
                    .background(colors.container)
                    .border(
                        width = if (isSelected) dimensions.activeBorder else dimensions.hairline,
                        color = colors.accent,
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (isSelected) {
                    Icon(
                        painter = painterResource(R.drawable.check),
                        contentDescription = null,
                        modifier = Modifier.size(dimensions.iconSm),
                        tint = colors.onContainer,
                    )
                } else {
                    StatusDot(color = colors.accent)
                }
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isSelected) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
    }
}

@Composable
private fun WorkspaceSettingsBottomSheet(
    selectedPreference: ThemePreference,
    onSelectThemePreference: (ThemePreference) -> Unit,
    onDismiss: () -> Unit,
) {
    val dimensions = StudyHubTheme.dimensions
    val editorialColors = StudyHubTheme.colors

    EditorialModalBottomSheet(
        title = stringResource(R.string.settings_sheet_title),
        onDismiss = onDismiss,
    ) {
        Column(
            modifier = Modifier.selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(dimensions.spacingSm),
        ) {
            Text(
                text = stringResource(R.string.settings_appearance_section),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            SettingsThemeRow(
                title = stringResource(R.string.theme_system),
                subtitle = stringResource(R.string.theme_system_subtitle),
                isSelected = selectedPreference == ThemePreference.SYSTEM,
                onClick = { onSelectThemePreference(ThemePreference.SYSTEM) },
            )
            SettingsThemeRow(
                title = stringResource(R.string.theme_light),
                subtitle = stringResource(R.string.theme_light_subtitle),
                isSelected = selectedPreference == ThemePreference.LIGHT,
                onClick = { onSelectThemePreference(ThemePreference.LIGHT) },
            )
            SettingsThemeRow(
                title = stringResource(R.string.theme_dark),
                subtitle = stringResource(R.string.theme_dark_subtitle),
                isSelected = selectedPreference == ThemePreference.DARK,
                onClick = { onSelectThemePreference(ThemePreference.DARK) },
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Column(verticalArrangement = Arrangement.spacedBy(dimensions.spacingSm)) {
            Text(
                text = stringResource(R.string.settings_storage_section),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(dimensions.radiusLg),
                color = editorialColors.offlineBadgeContainer,
                contentColor = editorialColors.onOfflineBadge,
            ) {
                Row(
                    modifier = Modifier.padding(dimensions.spacingLg),
                    horizontalArrangement = Arrangement.spacedBy(dimensions.spacingMd),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.offline_shield),
                        contentDescription = null,
                        modifier = Modifier.size(dimensions.iconLg),
                        tint = editorialColors.offlineDot,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(dimensions.spacingXs)) {
                        Text(
                            text = stringResource(R.string.settings_storage_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = stringResource(R.string.settings_storage_body),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsThemeRow(
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val dimensions = StudyHubTheme.dimensions

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimensions.radiusMd))
            .selectable(
                selected = isSelected,
                onClick = onClick,
                role = Role.RadioButton,
            ),
        shape = RoundedCornerShape(dimensions.radiusMd),
        color = if (isSelected) {
            MaterialTheme.colorScheme.surfaceContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            width = if (isSelected) dimensions.activeBorder else dimensions.hairline,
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
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensions.spacingXxs),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            RadioButton(
                selected = isSelected,
                onClick = null,
            )
        }
    }
}
