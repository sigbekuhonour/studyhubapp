package com.honoursigbeku.studyhubapp.presentation.onboarding

import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.fakes.FakeWorkspaceRepository
import com.honoursigbeku.studyhubapp.domain.fakes.FixedClockProvider
import com.honoursigbeku.studyhubapp.domain.fakes.SequentialIdGenerator
import com.honoursigbeku.studyhubapp.domain.workspace.CompleteOnboardingUseCase
import com.honoursigbeku.studyhubapp.domain.workspace.ThemePreference
import com.honoursigbeku.studyhubapp.presentation.MainDispatcherTest
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class OnboardingViewModelTest : MainDispatcherTest() {

    private val workspaceRepository = FakeWorkspaceRepository()
    private val completeOnboarding = CompleteOnboardingUseCase(
        workspaceRepository = workspaceRepository,
        idGenerator = SequentialIdGenerator("folder"),
        clockProvider = FixedClockProvider(),
    )

    private fun createViewModel(): OnboardingViewModel =
        OnboardingViewModel(completeOnboarding, starterFolderNames = listOf("Lectures", "Exam Prep"))

    private fun completedFolderNames(): List<String>? =
        workspaceRepository.lastCompletion?.starterFolders?.map { it.name.value }

    @Test
    fun startsOnWelcomeStepWithNoStarterFolderSelected() {
        val state = createViewModel().uiState.value
        assertEquals(OnboardingStep.WELCOME, state.currentStep)
        assertEquals(listOf(false, false), state.starterFolders.map { it.isSelected })
    }

    @Test
    fun selectStepMovesToRequestedStep() {
        val viewModel = createViewModel()
        viewModel.selectStep(OnboardingStep.APPEARANCE)
        assertEquals(OnboardingStep.APPEARANCE, viewModel.uiState.value.currentStep)
    }

    @Test
    fun toggleStarterFolderSelectsUnselectedFolder() {
        val viewModel = createViewModel()
        viewModel.toggleStarterFolder("Lectures")
        assertEquals(listOf("Lectures"), viewModel.uiState.value.selectedFolderNames)
    }

    @Test
    fun toggleStarterFolderTwiceDeselectsFolder() {
        val viewModel = createViewModel()
        viewModel.toggleStarterFolder("Lectures")
        viewModel.toggleStarterFolder("Lectures")
        assertEquals(emptyList(), viewModel.uiState.value.selectedFolderNames)
    }

    @Test
    fun addCustomFolderAppendsSelectedTrimmedFolderAndClearsInput() {
        val viewModel = createViewModel()
        viewModel.updateCustomFolderInput("  Chemistry  ")
        viewModel.addCustomFolder()
        val state = viewModel.uiState.value
        assertEquals(StarterFolderOption("Chemistry", isSelected = true), state.starterFolders.last())
        assertEquals("", state.customFolderInput)
    }

    @Test
    fun addCustomFolderMatchingExistingOptionSelectsItWithoutDuplicating() {
        val viewModel = createViewModel()
        viewModel.updateCustomFolderInput("lectures")
        viewModel.addCustomFolder()
        val state = viewModel.uiState.value
        assertEquals(listOf("Lectures", "Exam Prep"), state.starterFolders.map { it.name })
        assertEquals(listOf("Lectures"), state.selectedFolderNames)
    }

    @Test
    fun addCustomFolderWithBlankInputReportsValidationError() {
        val viewModel = createViewModel()
        viewModel.updateCustomFolderInput("   ")
        viewModel.addCustomFolder()
        assertEquals(DomainError.ValidationError.BlankFolderName, viewModel.uiState.value.error)
    }

    @Test
    fun canAddCustomFolderOnlyWhenInputHasText() {
        val viewModel = createViewModel()
        assertFalse(viewModel.uiState.value.canAddCustomFolder)
        viewModel.updateCustomFolderInput("Physics")
        assertTrue(viewModel.uiState.value.canAddCustomFolder)
    }

    @Test
    fun completeOnboardingPersistsSelectedFoldersAndTheme() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        viewModel.toggleStarterFolder("Exam Prep")
        viewModel.updateCustomFolderInput("Physics")
        viewModel.addCustomFolder()
        viewModel.selectThemePreference(ThemePreference.DARK)
        viewModel.completeOnboarding()
        advanceUntilIdle()
        assertEquals(listOf("Exam Prep", "Physics"), completedFolderNames())
        assertEquals(ThemePreference.DARK, workspaceRepository.lastCompletion?.themePreference)
    }

    @Test
    fun completeOnboardingMarksStateCompleted() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        viewModel.completeOnboarding()
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertTrue(state.isCompleted)
        assertFalse(state.isSubmitting)
    }

    @Test
    fun completeOnboardingIsSubmittingUntilFinished() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        viewModel.completeOnboarding()
        assertTrue(viewModel.uiState.value.isSubmitting)
    }

    @Test
    fun skipCompletesWithoutStarterFoldersButKeepsChosenTheme() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        viewModel.toggleStarterFolder("Lectures")
        viewModel.selectThemePreference(ThemePreference.LIGHT)
        viewModel.skip()
        advanceUntilIdle()
        assertEquals(emptyList(), completedFolderNames())
        assertEquals(ThemePreference.LIGHT, workspaceRepository.lastCompletion?.themePreference)
        assertTrue(viewModel.uiState.value.isCompleted)
    }

    @Test
    fun skipUsesSystemThemeByDefault() = runTest(testDispatcher) {
        createViewModel().skip()
        advanceUntilIdle()
        assertEquals(ThemePreference.SYSTEM, workspaceRepository.lastCompletion?.themePreference)
    }

    @Test
    fun completeOnboardingFailureReportsErrorAndStopsSubmitting() = runTest(testDispatcher) {
        val storageError = DomainError.StorageError("write failed")
        workspaceRepository.storageFailureSwitch.failure = storageError
        val viewModel = createViewModel()
        viewModel.completeOnboarding()
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertEquals(storageError, state.error)
        assertFalse(state.isSubmitting)
        assertFalse(state.isCompleted)
    }

    @Test
    fun dismissErrorClearsError() {
        val viewModel = createViewModel()
        viewModel.addCustomFolder()
        viewModel.dismissError()
        assertNull(viewModel.uiState.value.error)
    }
}
