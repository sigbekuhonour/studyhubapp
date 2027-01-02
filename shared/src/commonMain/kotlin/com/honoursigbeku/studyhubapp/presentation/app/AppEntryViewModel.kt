package com.honoursigbeku.studyhubapp.presentation.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.honoursigbeku.studyhubapp.domain.workspace.ThemePreference
import com.honoursigbeku.studyhubapp.domain.workspace.WorkspaceRepository
import com.honoursigbeku.studyhubapp.domain.workspace.WorkspaceSettings
import com.honoursigbeku.studyhubapp.presentation.common.reportErrorsTo
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AppEntryViewModel(
    private val workspaceRepository: WorkspaceRepository,
) : ViewModel() {

    private val mutableUiState = MutableStateFlow<AppEntryUiState>(AppEntryUiState.Loading)
    val uiState: StateFlow<AppEntryUiState> = mutableUiState.asStateFlow()

    private val mutableThemePreference = MutableStateFlow(ThemePreference.SYSTEM)
    val themePreference: StateFlow<ThemePreference> = mutableThemePreference.asStateFlow()

    private var settingsObservationJob: Job? = null

    init {
        observeSettings()
    }

    fun retry() {
        mutableUiState.value = AppEntryUiState.Loading
        observeSettings()
    }

    private fun observeSettings() {
        settingsObservationJob?.cancel()
        settingsObservationJob = viewModelScope.launch {
            workspaceRepository.observeSettings()
                .reportErrorsTo { error -> mutableUiState.value = AppEntryUiState.Failed(error) }
                .collect { settings -> applySettings(settings) }
        }
    }

    private fun applySettings(settings: WorkspaceSettings?) {
        mutableThemePreference.value = settings?.themePreference ?: ThemePreference.SYSTEM
        mutableUiState.value = entryStateFor(settings)
    }

    private fun entryStateFor(settings: WorkspaceSettings?): AppEntryUiState =
        if (settings?.hasCompletedOnboarding == true) AppEntryUiState.Ready else AppEntryUiState.NeedsOnboarding
}
