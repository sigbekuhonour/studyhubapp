package com.honoursigbeku.studyhubapp.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.library.FolderName
import com.honoursigbeku.studyhubapp.domain.workspace.CompleteOnboardingUseCase
import com.honoursigbeku.studyhubapp.domain.workspace.ThemePreference
import com.honoursigbeku.studyhubapp.presentation.common.launchDomainOperation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class OnboardingViewModel(
    private val completeOnboardingUseCase: CompleteOnboardingUseCase,
    starterFolderNames: List<String>,
) : ViewModel() {

    private val mutableUiState = MutableStateFlow(OnboardingUiState.initial(starterFolderNames))
    val uiState: StateFlow<OnboardingUiState> = mutableUiState.asStateFlow()

    fun selectStep(step: OnboardingStep) {
        mutableUiState.update { it.copy(currentStep = step) }
    }

    fun toggleStarterFolder(name: String) {
        mutableUiState.update { state ->
            state.copy(starterFolders = state.starterFolders.map { option -> toggledIfNamed(option, name) })
        }
    }

    fun updateCustomFolderInput(value: String) {
        mutableUiState.update { it.copy(customFolderInput = value) }
    }

    fun addCustomFolder() {
        when (val result = FolderName.create(mutableUiState.value.customFolderInput)) {
            is DomainResult.Success -> addSelectedFolder(result.value.value)
            is DomainResult.Failure -> mutableUiState.update { it.copy(error = result.error) }
        }
    }

    fun selectThemePreference(preference: ThemePreference) {
        mutableUiState.update { it.copy(themePreference = preference) }
    }

    fun skip() {
        submit(starterFolderNames = emptyList())
    }

    fun completeOnboarding() {
        submit(starterFolderNames = mutableUiState.value.selectedFolderNames)
    }

    fun dismissError() {
        mutableUiState.update { it.copy(error = null) }
    }

    private fun toggledIfNamed(option: StarterFolderOption, name: String): StarterFolderOption =
        if (option.name == name) option.copy(isSelected = !option.isSelected) else option

    private fun addSelectedFolder(name: String) {
        mutableUiState.update { state ->
            state.copy(starterFolders = withSelectedFolder(state.starterFolders, name), customFolderInput = "")
        }
    }

    private fun withSelectedFolder(options: List<StarterFolderOption>, name: String): List<StarterFolderOption> {
        val alreadyListed = options.any { it.name.equals(name, ignoreCase = true) }
        return if (alreadyListed) {
            options.map { option ->
                if (option.name.equals(name, ignoreCase = true)) option.copy(isSelected = true) else option
            }
        } else {
            options + StarterFolderOption(name = name, isSelected = true)
        }
    }

    private fun submit(starterFolderNames: List<String>) {
        if (mutableUiState.value.isSubmitting) return
        mutableUiState.update { it.copy(isSubmitting = true, error = null) }
        val themePreference = mutableUiState.value.themePreference
        viewModelScope.launchDomainOperation(
            operation = { completeOnboardingUseCase(starterFolderNames, themePreference) },
            onFailure = { error -> mutableUiState.update { it.copy(isSubmitting = false, error = error) } },
            onSuccess = { mutableUiState.update { it.copy(isSubmitting = false, isCompleted = true) } },
        )
    }
}
