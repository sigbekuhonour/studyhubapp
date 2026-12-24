package com.honoursigbeku.studyhubapp.ui.components.button

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.honoursigbeku.studyhubapp.R
import com.honoursigbeku.studyhubapp.ui.theme.StudyHubTheme

@Composable
fun EditorialSheetActions(
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    isConfirmEnabled: Boolean = true,
) {
    val dimensions = StudyHubTheme.dimensions

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(dimensions.spacingMd, Alignment.End),
    ) {
        TextButton(
            onClick = onDismiss,
            modifier = Modifier.defaultMinSize(minHeight = dimensions.minTouchTarget),
        ) {
            Text(stringResource(R.string.common_cancel))
        }
        Button(
            onClick = onConfirm,
            enabled = isConfirmEnabled,
            shape = RoundedCornerShape(dimensions.radiusMd),
            modifier = Modifier.defaultMinSize(minHeight = dimensions.minTouchTarget),
        ) {
            Text(confirmLabel)
        }
    }
}
