package com.honoursigbeku.studyhubapp.domain.workspace

import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.fakes.FakeWorkspaceRepository
import com.honoursigbeku.studyhubapp.domain.fakes.FixedClockProvider
import com.honoursigbeku.studyhubapp.domain.fakes.OnboardingCompletion
import com.honoursigbeku.studyhubapp.domain.fakes.SequentialIdGenerator
import com.honoursigbeku.studyhubapp.domain.fakes.assertFailure
import com.honoursigbeku.studyhubapp.domain.fakes.assertSuccess
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.library.FolderSortOrders
import com.honoursigbeku.studyhubapp.domain.library.FolderType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class CompleteOnboardingUseCaseTest {

    private val clock = FixedClockProvider()
    private val workspaceRepository = FakeWorkspaceRepository()
    private val completeOnboarding =
        CompleteOnboardingUseCase(workspaceRepository, SequentialIdGenerator("folder"), clock)

    private suspend fun completeWith(names: List<String>): OnboardingCompletion {
        completeOnboarding(names, ThemePreference.DARK).assertSuccess()
        return assertNotNull(workspaceRepository.lastCompletion)
    }

    @Test
    fun seedsQuickNotesAndTrashWithStableIds() = runTest {
        val completion = completeWith(emptyList())
        assertEquals(
            listOf(SystemFolderIds.quickNotesFolderId, SystemFolderIds.trashFolderId),
            completion.systemFolders.map { it.id },
        )
    }

    @Test
    fun seedsSystemFolderTypes() = runTest {
        val completion = completeWith(emptyList())
        assertEquals(listOf(FolderType.QUICK_NOTES, FolderType.TRASH), completion.systemFolders.map { it.type })
    }

    @Test
    fun seedsSystemFolderNames() = runTest {
        val completion = completeWith(emptyList())
        assertEquals(
            listOf(SystemFolderNames.QUICK_NOTES, SystemFolderNames.TRASH),
            completion.systemFolders.map { it.name.value },
        )
    }

    @Test
    fun placesQuickNotesFirstAndTrashLast() = runTest {
        val completion = completeWith(emptyList())
        assertEquals(
            listOf(FolderSortOrders.QUICK_NOTES, FolderSortOrders.TRASH),
            completion.systemFolders.map { it.sortOrder },
        )
    }

    @Test
    fun createsCustomStarterFoldersWithGeneratedIdsInOrder() = runTest {
        val completion = completeWith(listOf("Biology", "History"))
        assertEquals(
            listOf(FolderId("folder-1") to 1, FolderId("folder-2") to 2),
            completion.starterFolders.map { it.id to it.sortOrder },
        )
    }

    @Test
    fun starterFoldersAreCustomFolders() = runTest {
        val completion = completeWith(listOf("Biology"))
        assertEquals(listOf(FolderType.CUSTOM), completion.starterFolders.map { it.type })
    }

    @Test
    fun trimsStarterFolderNames() = runTest {
        val completion = completeWith(listOf("  Biology  "))
        assertEquals(listOf("Biology"), completion.starterFolders.map { it.name.value })
    }

    @Test
    fun removesDuplicateStarterNamesIgnoringCaseKeepingFirst() = runTest {
        val completion = completeWith(listOf("Biology", "biology ", "History", "BIOLOGY"))
        assertEquals(listOf("Biology", "History"), completion.starterFolders.map { it.name.value })
    }

    @Test
    fun removesStarterNamesThatCollideWithSystemFolders() = runTest {
        val completion = completeWith(listOf("quick notes", "Biology", "TRASH"))
        assertEquals(listOf("Biology"), completion.starterFolders.map { it.name.value })
    }

    @Test
    fun passesThemePreferenceAndCompletionTime() = runTest {
        val completion = completeWith(emptyList())
        assertEquals(ThemePreference.DARK to clock.now(), completion.themePreference to completion.completedAt)
    }

    @Test
    fun marksOnboardingAsCompleted() = runTest {
        completeWith(emptyList())
        assertEquals(true, workspaceRepository.observeSettings().first()?.hasCompletedOnboarding)
    }

    @Test
    fun rejectsBlankStarterName() = runTest {
        completeOnboarding(listOf("Biology", " "), ThemePreference.SYSTEM)
            .assertFailure(DomainError.ValidationError.BlankFolderName)
    }

    @Test
    fun rejectsTooLongStarterName() = runTest {
        completeOnboarding(listOf("a".repeat(61)), ThemePreference.SYSTEM)
            .assertFailure(DomainError.ValidationError.FolderNameTooLong)
    }

    @Test
    fun doesNotPersistAnythingWhenValidationFails() = runTest {
        completeOnboarding(listOf(""), ThemePreference.SYSTEM)
        assertNull(workspaceRepository.lastCompletion)
    }

    @Test
    fun propagatesStorageFailure() = runTest {
        val storageError = DomainError.StorageError("transaction failed")
        workspaceRepository.storageFailureSwitch.failure = storageError
        completeOnboarding(listOf("Biology"), ThemePreference.LIGHT).assertFailure(storageError)
    }
}
