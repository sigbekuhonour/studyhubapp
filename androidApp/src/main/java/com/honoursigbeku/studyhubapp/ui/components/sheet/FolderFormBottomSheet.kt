package com.honoursigbeku.studyhubapp.ui.components.sheet

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.honoursigbeku.studyhubapp.R
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.ui.components.badge.StatusDot
import com.honoursigbeku.studyhubapp.ui.components.button.EditorialSheetActions
import com.honoursigbeku.studyhubapp.ui.theme.FolderAccentOption
import com.honoursigbeku.studyhubapp.ui.theme.FolderAccentPalette
import com.honoursigbeku.studyhubapp.ui.theme.StudyHubTheme

internal sealed interface FolderSheetMode {
    data object Create : FolderSheetMode
    data class Rename(val folderId: FolderId, val currentName: String) : FolderSheetMode
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FolderEditorBottomSheet(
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
