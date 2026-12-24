package com.honoursigbeku.studyhubapp.ui.components.button

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.honoursigbeku.studyhubapp.R
import com.honoursigbeku.studyhubapp.ui.theme.StudyHubTheme

@Composable
fun BackNavigationButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimensions = StudyHubTheme.dimensions

    IconButton(
        onClick = onClick,
        modifier = modifier.defaultMinSize(
            minWidth = dimensions.minTouchTarget,
            minHeight = dimensions.minTouchTarget,
        ),
    ) {
        Icon(
            painter = painterResource(R.drawable.arrow_back),
            contentDescription = stringResource(R.string.common_back_cd),
            modifier = Modifier.size(dimensions.iconMd),
        )
    }
}
