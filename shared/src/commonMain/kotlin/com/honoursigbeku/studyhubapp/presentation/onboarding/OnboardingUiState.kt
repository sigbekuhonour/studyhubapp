package com.honoursigbeku.studyhubapp.presentation.onboarding

import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.workspace.ThemePreference

enum class OnboardingStep {
    WELCOME,
    FOLDERS,
    APPEARANCE,
}

data class StarterFolderOption(
    val name: String,
    val isSelected: Boolean,
)

data class OnboardingUiState(
    val currentStep: OnboardingStep,
    val starterFolders: List<StarterFolderOption>,
    val customFolderInput: String,
    val themePreference: ThemePreference,
    val isSubmitting: Boolean,
    val isCompleted: Boolean,
    val error: DomainError?,
) {
    val selectedFolderNames: List<String>
        get() = starterFolders.filter { it.isSelected }.map { it.name }

    val canAddCustomFolder: Boolean
        get() = customFolderInput.isNotBlank()

    companion object {
        fun initial(starterFolderNames: List<String>): OnboardingUiState = OnboardingUiState(
            currentStep = OnboardingStep.WELCOME,
            starterFolders = starterFolderNames.map { name -> StarterFolderOption(name = name, isSelected = false) },
            customFolderInput = "",
            themePreference = ThemePreference.SYSTEM,
            isSubmitting = false,
            isCompleted = false,
            error = null,
        )
    }
}

object StarterFolderNames {
    val defaults: List<String> = listOf("Lectures", "Assignments", "Exam Prep", "Reading List", "Research")
}
