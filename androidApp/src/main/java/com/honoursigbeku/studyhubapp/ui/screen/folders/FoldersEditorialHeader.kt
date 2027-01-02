package com.honoursigbeku.studyhubapp.ui.screen.folders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.honoursigbeku.studyhubapp.R
import com.honoursigbeku.studyhubapp.ui.components.badge.EditorialPillBadge
import com.honoursigbeku.studyhubapp.ui.components.badge.StatusDot
import com.honoursigbeku.studyhubapp.ui.theme.StudyHubTheme

@Composable
internal fun FoldersEditorialHeader(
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
