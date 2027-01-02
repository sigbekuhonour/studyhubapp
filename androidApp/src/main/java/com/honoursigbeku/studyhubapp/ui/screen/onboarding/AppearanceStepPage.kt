package com.honoursigbeku.studyhubapp.ui.screen.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.honoursigbeku.studyhubapp.R
import com.honoursigbeku.studyhubapp.domain.workspace.ThemePreference
import com.honoursigbeku.studyhubapp.ui.theme.EditorialColors
import com.honoursigbeku.studyhubapp.ui.theme.StudyHubTheme

@Composable
internal fun AppearanceStepPage(
    selectedPreference: ThemePreference,
    onSelectThemePreference: (ThemePreference) -> Unit,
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
                text = stringResource(R.string.onboarding_appearance_overline),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.onboarding_appearance_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = stringResource(R.string.onboarding_appearance_body),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        EditorialLivePreviewCard()

        Column(
            modifier = Modifier.selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(dimensions.spacingMd),
        ) {
            ThemeOptionCard(
                preference = ThemePreference.SYSTEM,
                title = stringResource(R.string.theme_system),
                subtitle = stringResource(R.string.theme_system_subtitle),
                isSelected = selectedPreference == ThemePreference.SYSTEM,
                onClick = { onSelectThemePreference(ThemePreference.SYSTEM) },
            )
            ThemeOptionCard(
                preference = ThemePreference.LIGHT,
                title = stringResource(R.string.theme_light),
                subtitle = stringResource(R.string.theme_light_subtitle),
                isSelected = selectedPreference == ThemePreference.LIGHT,
                onClick = { onSelectThemePreference(ThemePreference.LIGHT) },
            )
            ThemeOptionCard(
                preference = ThemePreference.DARK,
                title = stringResource(R.string.theme_dark),
                subtitle = stringResource(R.string.theme_dark_subtitle),
                isSelected = selectedPreference == ThemePreference.DARK,
                onClick = { onSelectThemePreference(ThemePreference.DARK) },
            )
        }
    }
}

@Composable
private fun EditorialLivePreviewCard() {
    val dimensions = StudyHubTheme.dimensions

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensions.radiusLg),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(dimensions.hairline, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            Box(
                modifier = Modifier
                    .width(dimensions.subjectStripeWidth)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.primary),
            )
            Column(
                modifier = Modifier.padding(dimensions.spacingLg),
                verticalArrangement = Arrangement.spacedBy(dimensions.spacingXs),
            ) {
                Text(
                    text = stringResource(R.string.onboarding_preview_card_overline),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(R.string.onboarding_preview_card_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.onboarding_preview_card_meta),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ThemeOptionCard(
    preference: ThemePreference,
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val dimensions = StudyHubTheme.dimensions
    val editorialColors = StudyHubTheme.colors
    val borderColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    val borderWidth = if (isSelected) dimensions.activeBorder else dimensions.hairline

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimensions.radiusLg))
            .selectable(
                selected = isSelected,
                onClick = onClick,
                role = Role.RadioButton,
            ),
        shape = RoundedCornerShape(dimensions.radiusLg),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(borderWidth, borderColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensions.spacingLg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensions.spacingLg),
        ) {
            ThemeSwatchThumbnail(
                preference = preference,
                editorialColors = editorialColors,
            )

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

@Composable
private fun ThemeSwatchThumbnail(
    preference: ThemePreference,
    editorialColors: EditorialColors,
) {
    val dimensions = StudyHubTheme.dimensions

    Surface(
        modifier = Modifier.size(
            width = dimensions.previewSwatchHeight,
            height = dimensions.badgeIconBox,
        ),
        shape = RoundedCornerShape(dimensions.radiusSm),
        border = BorderStroke(dimensions.hairline, MaterialTheme.colorScheme.outlineVariant),
    ) {
        when (preference) {
            ThemePreference.LIGHT -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(editorialColors.previewLightSurface)
                    .padding(dimensions.spacingSm),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensions.spacingSm)
                        .clip(RoundedCornerShape(dimensions.radiusXs))
                        .background(editorialColors.previewLightText),
                )
            }
            ThemePreference.DARK -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(editorialColors.previewDarkSurface)
                    .padding(dimensions.spacingSm),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensions.spacingSm)
                        .clip(RoundedCornerShape(dimensions.radiusXs))
                        .background(editorialColors.previewDarkText),
                )
            }
            ThemePreference.SYSTEM -> Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(editorialColors.previewLightSurface),
                )
                Spacer(
                    modifier = Modifier
                        .width(dimensions.hairline)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.outlineVariant),
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(editorialColors.previewDarkSurface),
                )
            }
        }
    }
}
