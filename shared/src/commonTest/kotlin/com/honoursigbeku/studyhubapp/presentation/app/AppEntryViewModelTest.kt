package com.honoursigbeku.studyhubapp.presentation.app

import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.fakes.FakeWorkspaceRepository
import com.honoursigbeku.studyhubapp.domain.fakes.fixtureInstant
import com.honoursigbeku.studyhubapp.domain.workspace.ThemePreference
import com.honoursigbeku.studyhubapp.domain.workspace.WorkspaceSettings
import com.honoursigbeku.studyhubapp.presentation.MainDispatcherTest
import com.honoursigbeku.studyhubapp.presentation.StubWorkspaceRepository
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class AppEntryViewModelTest : MainDispatcherTest() {

    private val workspaceRepository = FakeWorkspaceRepository()

    @Test
    fun startsLoadingBeforeSettingsArrive() = runTest(testDispatcher) {
        val viewModel = AppEntryViewModel(workspaceRepository)
        assertEquals(AppEntryUiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun missingSettingsRequireOnboarding() = runTest(testDispatcher) {
        val viewModel = AppEntryViewModel(workspaceRepository)
        advanceUntilIdle()
        assertEquals(AppEntryUiState.NeedsOnboarding, viewModel.uiState.value)
    }

    @Test
    fun incompleteOnboardingRequiresOnboarding() = runTest(testDispatcher) {
        val settings = WorkspaceSettings(
            hasCompletedOnboarding = false,
            themePreference = ThemePreference.LIGHT,
            createdAt = fixtureInstant,
        )
        val viewModel = AppEntryViewModel(StubWorkspaceRepository(flowOf(settings)))
        advanceUntilIdle()
        assertEquals(AppEntryUiState.NeedsOnboarding, viewModel.uiState.value)
    }

    @Test
    fun completingOnboardingSwitchesToReady() = runTest(testDispatcher) {
        val viewModel = AppEntryViewModel(workspaceRepository)
        advanceUntilIdle()
        workspaceRepository.completeOnboarding(emptyList(), emptyList(), ThemePreference.DARK, fixtureInstant)
        advanceUntilIdle()
        assertEquals(AppEntryUiState.Ready, viewModel.uiState.value)
    }

    @Test
    fun themePreferenceDefaultsToSystemUntilSettingsLoad() = runTest(testDispatcher) {
        val viewModel = AppEntryViewModel(workspaceRepository)
        advanceUntilIdle()
        assertEquals(ThemePreference.SYSTEM, viewModel.themePreference.value)
    }

    @Test
    fun themePreferenceFollowsStoredSettings() = runTest(testDispatcher) {
        val viewModel = AppEntryViewModel(workspaceRepository)
        workspaceRepository.completeOnboarding(emptyList(), emptyList(), ThemePreference.DARK, fixtureInstant)
        advanceUntilIdle()
        workspaceRepository.updateThemePreference(ThemePreference.LIGHT)
        advanceUntilIdle()
        assertEquals(ThemePreference.LIGHT, viewModel.themePreference.value)
    }

    @Test
    fun settingsFailureIsReportedAsFailedState() = runTest(testDispatcher) {
        val failingSettings = flow<WorkspaceSettings?> { throw IllegalStateException("disk unavailable") }
        val viewModel = AppEntryViewModel(StubWorkspaceRepository(failingSettings))
        advanceUntilIdle()
        assertEquals(
            AppEntryUiState.Failed(DomainError.StorageError("disk unavailable")),
            viewModel.uiState.value,
        )
    }

    @Test
    fun retryRecoversFromSettingsFailure() = runTest(testDispatcher) {
        var attempt = 0
        val settings = WorkspaceSettings(
            hasCompletedOnboarding = true,
            themePreference = ThemePreference.DARK,
            createdAt = fixtureInstant,
        )
        val flakySettings = flow {
            attempt += 1
            if (attempt == 1) {
                throw IllegalStateException("temporary disk lock")
            }
            emit(settings)
        }
        val viewModel = AppEntryViewModel(StubWorkspaceRepository(flakySettings))
        advanceUntilIdle()
        assertEquals(
            AppEntryUiState.Failed(DomainError.StorageError("temporary disk lock")),
            viewModel.uiState.value,
        )

        viewModel.retry()
        advanceUntilIdle()

        assertEquals(AppEntryUiState.Ready, viewModel.uiState.value)
        assertEquals(ThemePreference.DARK, viewModel.themePreference.value)
    }
}
