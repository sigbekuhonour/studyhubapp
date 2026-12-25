package com.honoursigbeku.studyhubapp.ui.components.badge

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.honoursigbeku.studyhubapp.ui.theme.StudyHubTheme

@Composable
fun StatusDot(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(StudyHubTheme.dimensions.statusDot)
            .clip(CircleShape)
            .background(color),
    )
}
