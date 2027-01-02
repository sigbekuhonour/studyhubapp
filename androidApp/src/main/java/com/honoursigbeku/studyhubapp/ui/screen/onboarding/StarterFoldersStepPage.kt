package com.honoursigbeku.studyhubapp.ui.screen.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.honoursigbeku.studyhubapp.R
import com.honoursigbeku.studyhubapp.presentation.onboarding.StarterFolderOption
import com.honoursigbeku.studyhubapp.ui.theme.StudyHubTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun StarterFoldersStepPage(
    starterFolders: List<StarterFolderOption>,
    customFolderInput: String,
    canAddCustomFolder: Boolean,
    onToggleStarterFolder: (String) -> Unit,
    onCustomFolderInputChange: (String) -> Unit,
    onAddCustomFolder: () -> Unit,
) {
    val dimensions = StudyHubTheme.dimensions

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensions.spacingXxl, vertical = dimensions.spacingLg),
        verticalArrangement = Arrangement.spacedBy(dimensions.spacingXl),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(dimensions.spacingSm)) {
            Text(
                text = stringResource(R.string.onboarding_folders_overline),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.onboarding_folders_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = stringResource(R.string.onboarding_folders_body),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimensions.spacingSm),
            verticalArrangement = Arrangement.spacedBy(dimensions.spacingSm),
        ) {
            starterFolders.forEach { option ->
                FilterChip(
                    selected = option.isSelected,
                    onClick = { onToggleStarterFolder(option.name) },
                    modifier = Modifier.defaultMinSize(minHeight = dimensions.minTouchTarget),
                    shape = RoundedCornerShape(dimensions.radiusMd),
                    label = {
                        Text(
                            text = option.name,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                    leadingIcon = if (option.isSelected) {
                        {
                            Icon(
                                painter = painterResource(R.drawable.check),
                                contentDescription = null,
                                modifier = Modifier.size(dimensions.iconSm),
                            )
                        }
                    } else {
                        null
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(dimensions.spacingSm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = customFolderInput,
                onValueChange = onCustomFolderInputChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(dimensions.radiusMd),
                placeholder = {
                    Text(
                        text = stringResource(R.string.onboarding_custom_folder_placeholder),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (canAddCustomFolder) {
                            onAddCustomFolder()
                        }
                    },
                ),
            )

            FilledTonalButton(
                onClick = onAddCustomFolder,
                enabled = canAddCustomFolder,
                shape = RoundedCornerShape(dimensions.radiusMd),
                modifier = Modifier.defaultMinSize(
                    minWidth = dimensions.minTouchTarget,
                    minHeight = dimensions.minTouchTarget,
                ),
            ) {
                Text(
                    text = stringResource(R.string.onboarding_custom_folder_add),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
