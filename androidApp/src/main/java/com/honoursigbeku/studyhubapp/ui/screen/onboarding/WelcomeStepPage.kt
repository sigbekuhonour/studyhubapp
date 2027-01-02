package com.honoursigbeku.studyhubapp.ui.screen.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.honoursigbeku.studyhubapp.R
import com.honoursigbeku.studyhubapp.ui.components.badge.EditorialPillBadge
import com.honoursigbeku.studyhubapp.ui.theme.StudyHubTheme

@Composable
internal fun WelcomeStepPage() {
    val dimensions = StudyHubTheme.dimensions
    val editorialColors = StudyHubTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensions.spacingXxl, vertical = dimensions.spacingLg),
        verticalArrangement = Arrangement.spacedBy(dimensions.spacingXl),
    ) {
        EditorialPillBadge(
            text = stringResource(R.string.onboarding_welcome_badge),
            containerColor = editorialColors.offlineBadgeContainer,
            contentColor = editorialColors.onOfflineBadge,
            leadingContent = {
                Icon(
                    painter = painterResource(R.drawable.offline_shield),
                    contentDescription = null,
                    modifier = Modifier.size(dimensions.iconXs),
                    tint = editorialColors.offlineDot,
                )
            },
        )

        Column(verticalArrangement = Arrangement.spacedBy(dimensions.spacingMd)) {
            Text(
                text = stringResource(R.string.onboarding_welcome_title),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = stringResource(R.string.onboarding_welcome_body),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(dimensions.spacingMd)) {
            EditorialFeatureCard(
                iconResId = R.drawable.folder_icon,
                title = stringResource(R.string.onboarding_feature_folders_title),
                description = stringResource(R.string.onboarding_feature_folders_body),
            )
            EditorialFeatureCard(
                iconResId = R.drawable.add_notes,
                title = stringResource(R.string.onboarding_feature_notes_title),
                description = stringResource(R.string.onboarding_feature_notes_body),
            )
            EditorialFeatureCard(
                iconResId = R.drawable.flashcards_icon,
                title = stringResource(R.string.onboarding_feature_cards_title),
                description = stringResource(R.string.onboarding_feature_cards_body),
            )
        }
    }
}

@Composable
private fun EditorialFeatureCard(
    iconResId: Int,
    title: String,
    description: String,
) {
    val dimensions = StudyHubTheme.dimensions

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensions.radiusLg),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(dimensions.hairline, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(dimensions.spacingLg),
            horizontalArrangement = Arrangement.spacedBy(dimensions.spacingLg),
            verticalAlignment = Alignment.Top,
        ) {
            Surface(
                modifier = Modifier.size(dimensions.badgeIconBox),
                shape = RoundedCornerShape(dimensions.radiusSm),
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(iconResId),
                        contentDescription = null,
                        modifier = Modifier.size(dimensions.iconMd),
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(dimensions.spacingXs)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
