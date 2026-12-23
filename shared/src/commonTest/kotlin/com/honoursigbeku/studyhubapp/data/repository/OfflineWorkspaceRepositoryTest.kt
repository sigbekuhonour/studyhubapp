package com.honoursigbeku.studyhubapp.data.repository

import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.common.errorOrNull
import com.honoursigbeku.studyhubapp.domain.fakes.customFolder
import com.honoursigbeku.studyhubapp.domain.fakes.quickNotesFolder
import com.honoursigbeku.studyhubapp.domain.fakes.trashFolder
import com.honoursigbeku.studyhubapp.domain.workspace.ThemePreference
import com.honoursigbeku.studyhubapp.domain.workspace.WorkspaceSettings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.time.Instant

class OfflineWorkspaceRepositoryTest {

    private val completedAt = Instant.fromEpochMilliseconds(1_700_000_000_000L)

    @Test
    fun observeSettingsEmitsNullBeforeOnboarding() = runTest {
        val store = InMemoryDaoStore()
        val repository = OfflineWorkspaceRepository(store.workspaceSettingsDao)

        assertNull(repository.observeSettings().first())
    }

    @Test
    fun completeOnboardingSeedsFoldersAndSettingsAtomically() = runTest {
        val store = InMemoryDaoStore()
        val workspaceRepository = OfflineWorkspaceRepository(store.workspaceSettingsDao)
        val folderRepository = OfflineFolderRepository(store.folderDao)
        val biology = customFolder("folder-bio", "Biology", sortOrder = 1)

        val result = workspaceRepository.completeOnboarding(
            starterFolders = listOf(biology),
            systemFolders = listOf(quickNotesFolder(), trashFolder()),
            themePreference = ThemePreference.DARK,
            completedAt = completedAt,
        )

        assertEquals(DomainResult.Success(Unit), result)
        assertEquals(
            WorkspaceSettings(
                hasCompletedOnboarding = true,
                themePreference = ThemePreference.DARK,
                createdAt = completedAt,
            ),
            workspaceRepository.observeSettings().first(),
        )
        assertEquals(
            listOf("Quick Notes", "Biology", "Trash"),
            folderRepository.observeFolderSummaries().first().map { it.folder.name.value },
        )
    }

    @Test
    fun updateThemePreferenceUpdatesStoredTheme() = runTest {
        val store = InMemoryDaoStore()
        val repository = OfflineWorkspaceRepository(store.workspaceSettingsDao)
        repository.completeOnboarding(
            starterFolders = emptyList(),
            systemFolders = listOf(quickNotesFolder(), trashFolder()),
            themePreference = ThemePreference.SYSTEM,
            completedAt = completedAt,
        )

        val updateResult = repository.updateThemePreference(ThemePreference.LIGHT)

        assertEquals(DomainResult.Success(Unit), updateResult)
        assertEquals(ThemePreference.LIGHT, repository.observeSettings().first()?.themePreference)
    }

    @Test
    fun completeOnboardingMapsDatabaseExceptionToStorageError() = runTest {
        val store = InMemoryDaoStore()
        store.failureController.throwableToThrow = IllegalStateException("disk full")
        val repository = OfflineWorkspaceRepository(store.workspaceSettingsDao)

        val result = repository.completeOnboarding(
            starterFolders = emptyList(),
            systemFolders = listOf(quickNotesFolder(), trashFolder()),
            themePreference = ThemePreference.SYSTEM,
            completedAt = completedAt,
        )

        val error = assertIs<DomainError.StorageError>(result.errorOrNull())
        assertEquals("disk full", error.message)
    }

    @Test
    fun updateThemePreferenceRethrowsCancellationException() = runTest {
        val store = InMemoryDaoStore()
        store.failureController.throwableToThrow = CancellationException("cancelled")
        val repository = OfflineWorkspaceRepository(store.workspaceSettingsDao)

        assertFailsWith<CancellationException> {
            repository.updateThemePreference(ThemePreference.DARK)
        }
    }
}
