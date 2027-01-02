package com.honoursigbeku.studyhubapp.ui.components.sheet

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.honoursigbeku.studyhubapp.R
import com.honoursigbeku.studyhubapp.domain.workspace.ThemePreference
import com.honoursigbeku.studyhubapp.ui.theme.StudyHubTheme

@Composable
internal fun WorkspaceSettingsBottomSheet(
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
