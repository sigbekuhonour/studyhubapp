package com.honoursigbeku.studyhubapp.presentation.app

import com.honoursigbeku.studyhubapp.domain.common.DomainError

sealed interface AppEntryUiState {
    data object Loading : AppEntryUiState
    data object NeedsOnboarding : AppEntryUiState
    data object Ready : AppEntryUiState
    data class Failed(val error: DomainError) : AppEntryUiState
}
