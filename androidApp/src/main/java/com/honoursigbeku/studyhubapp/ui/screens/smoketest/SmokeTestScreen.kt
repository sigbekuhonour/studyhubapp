package com.honoursigbeku.studyhubapp.ui.screens.smoketest

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.honoursigbeku.studyhubapp.R

sealed interface SmokeTestUiState {
    data object Loading : SmokeTestUiState
    data class Success(val resultMessage: String) : SmokeTestUiState
    data class Error(val errorMessage: String) : SmokeTestUiState
}

@Composable
fun SmokeTestScreen(
    uiState: SmokeTestUiState,
    modifier: Modifier = Modifier
) {
    val statusDescription = stringResource(R.string.smoke_test_status_description)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
            .semantics { contentDescription = statusDescription },
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.smoke_test_title),
            style = MaterialTheme.typography.headlineSmall
        )

        when (uiState) {
            SmokeTestUiState.Loading -> {
                CircularProgressIndicator()
                Text(
                    text = stringResource(R.string.smoke_test_loading),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            is SmokeTestUiState.Success -> {
                Text(
                    text = uiState.resultMessage,
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            is SmokeTestUiState.Error -> {
                Text(
                    text = stringResource(R.string.smoke_test_error, uiState.errorMessage),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
