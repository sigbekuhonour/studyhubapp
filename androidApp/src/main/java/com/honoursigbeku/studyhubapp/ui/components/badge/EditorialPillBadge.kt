package com.honoursigbeku.studyhubapp.ui.components.badge

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import com.honoursigbeku.studyhubapp.ui.theme.StudyHubTheme

enum class EditorialPillBadgeSize {
    Regular,
    Compact,
}

@Composable
fun EditorialPillBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    size: EditorialPillBadgeSize = EditorialPillBadgeSize.Regular,
    leadingContent: (@Composable () -> Unit)? = null,
) {
    val dimensions = StudyHubTheme.dimensions
    val horizontalPadding = when (size) {
        EditorialPillBadgeSize.Regular -> dimensions.spacingMd
        EditorialPillBadgeSize.Compact -> dimensions.spacingSm
    }
    val verticalPadding = when (size) {
        EditorialPillBadgeSize.Regular -> dimensions.spacingXs
        EditorialPillBadgeSize.Compact -> dimensions.spacingXxs
    }
    val textStyle = when (size) {
        EditorialPillBadgeSize.Regular -> MaterialTheme.typography.labelMedium
        EditorialPillBadgeSize.Compact -> MaterialTheme.typography.labelSmall
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(dimensions.radiusPill),
        color = containerColor,
        contentColor = contentColor,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Row(
                modifier = Modifier.padding(horizontal = horizontalPadding, vertical = verticalPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensions.spacingXs),
            ) {
                leadingContent?.invoke()
                Text(
                    text = text,
                    style = textStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
