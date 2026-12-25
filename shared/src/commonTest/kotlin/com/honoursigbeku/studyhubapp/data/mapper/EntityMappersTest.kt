package com.honoursigbeku.studyhubapp.data.mapper

import com.honoursigbeku.studyhubapp.data.dao.FolderSummaryRow
import com.honoursigbeku.studyhubapp.data.dao.NoteSummaryRow
import com.honoursigbeku.studyhubapp.data.entity.FlashcardEntity
import com.honoursigbeku.studyhubapp.data.entity.FolderEntity
import com.honoursigbeku.studyhubapp.data.entity.NoteEntity
import com.honoursigbeku.studyhubapp.data.entity.WorkspaceSettingsEntity
import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.common.errorOrNull
import com.honoursigbeku.studyhubapp.domain.common.getOrNull
import com.honoursigbeku.studyhubapp.domain.flashcard.CardAnswer
import com.honoursigbeku.studyhubapp.domain.flashcard.CardPrompt
import com.honoursigbeku.studyhubapp.domain.flashcard.Flashcard
import com.honoursigbeku.studyhubapp.domain.flashcard.FlashcardId
import com.honoursigbeku.studyhubapp.domain.library.Folder
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.library.FolderName
import com.honoursigbeku.studyhubapp.domain.library.FolderType
import com.honoursigbeku.studyhubapp.domain.note.Note
import com.honoursigbeku.studyhubapp.domain.note.NoteId
import com.honoursigbeku.studyhubapp.domain.workspace.ThemePreference
import com.honoursigbeku.studyhubapp.domain.workspace.WorkspaceSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Instant

class EntityMappersTest {

    private val createdInstant = Instant.fromEpochMilliseconds(1_700_000_000_000L)
    private val updatedInstant = Instant.fromEpochMilliseconds(1_700_000_060_000L)

    @Test
    fun workspaceSettingsMapperRoundTripsValidSettings() {
        val domain = WorkspaceSettings(
            hasCompletedOnboarding = true,
            themePreference = ThemePreference.DARK,
            createdAt = createdInstant,
        )

        val entity = WorkspaceSettingsEntityMapper.toEntity(domain)
        val restored = WorkspaceSettingsEntityMapper.toDomain(entity)

        assertEquals(WorkspaceSettingsEntity.SINGLETON_ID, entity.id)
        assertEquals(DomainResult.Success(domain), restored)
    }

    @Test
    fun workspaceSettingsMapperMapsUnknownThemePreferenceToStorageError() {
        val corruptEntity = WorkspaceSettingsEntity(
            id = WorkspaceSettingsEntity.SINGLETON_ID,
            hasCompletedOnboarding = true,
            themePreference = "SOLARIZED",
            createdAtEpochMillis = createdInstant.toEpochMilliseconds(),
        )

        val result = WorkspaceSettingsEntityMapper.toDomain(corruptEntity)

        assertIs<DomainError.StorageError>(result.errorOrNull())
    }

    @Test
    fun folderMapperRoundTripsCustomFolderWithAccentKey() {
        val folderName = requireNotNull(FolderName.create("Organic Chemistry").getOrNull())
        val domain = Folder(
            id = FolderId("folder-chem"),
            name = folderName,
            type = FolderType.CUSTOM,
            accentKey = "sage",
            sortOrder = 2,
            createdAt = createdInstant,
            updatedAt = updatedInstant,
        )

        val entity = FolderEntityMapper.toEntity(domain)
        val restored = FolderEntityMapper.toDomain(entity)

        assertEquals(DomainResult.Success(domain), restored)
    }

    @Test
    fun folderMapperMapsSummaryRowPreservingCounts() {
        val entity = FolderEntity(
            id = "folder-bio",
            name = "Biology",
            folderType = "CUSTOM",
            accentKey = null,
            sortOrder = 1,
            createdAtEpochMillis = createdInstant.toEpochMilliseconds(),
            updatedAtEpochMillis = updatedInstant.toEpochMilliseconds(),
        )

        val summary = FolderEntityMapper.toSummaryDomain(
            FolderSummaryRow(folder = entity, noteCount = 4, flashcardCount = 11),
        ).getOrNull()

        assertEquals(4, summary?.noteCount)
        assertEquals(11, summary?.flashcardCount)
        assertEquals("Biology", summary?.folder?.name?.value)
    }

    @Test
    fun folderMapperConvertsBlankStoredNameIntoStorageError() {
        val corruptEntity = FolderEntity(
            id = "folder-corrupt",
            name = "   ",
            folderType = "CUSTOM",
            accentKey = null,
            sortOrder = 1,
            createdAtEpochMillis = createdInstant.toEpochMilliseconds(),
            updatedAtEpochMillis = updatedInstant.toEpochMilliseconds(),
        )

        val result = FolderEntityMapper.toDomain(corruptEntity)

        assertIs<DomainError.StorageError>(result.errorOrNull())
    }

    @Test
    fun folderMapperConvertsTooLongStoredNameIntoStorageError() {
        val corruptEntity = FolderEntity(
            id = "folder-long",
            name = "A".repeat(FolderName.MAX_LENGTH + 1),
            folderType = "CUSTOM",
            accentKey = null,
            sortOrder = 1,
            createdAtEpochMillis = createdInstant.toEpochMilliseconds(),
            updatedAtEpochMillis = updatedInstant.toEpochMilliseconds(),
        )

        val result = FolderEntityMapper.toDomain(corruptEntity)

        assertIs<DomainError.StorageError>(result.errorOrNull())
    }

    @Test
    fun folderMapperConvertsUnknownFolderTypeIntoStorageError() {
        val corruptEntity = FolderEntity(
            id = "folder-unknown",
            name = "Archive",
            folderType = "ARCHIVED",
            accentKey = null,
            sortOrder = 1,
            createdAtEpochMillis = createdInstant.toEpochMilliseconds(),
            updatedAtEpochMillis = updatedInstant.toEpochMilliseconds(),
        )

        val result = FolderEntityMapper.toDomain(corruptEntity)

        assertIs<DomainError.StorageError>(result.errorOrNull())
    }

    @Test
    fun noteMapperRoundTripsActiveAndTrashedNotes() {
        val trashedNote = Note(
            id = NoteId("note-1"),
            folderId = FolderId("system-trash"),
            title = "Cell Division",
            content = "Mitosis phases",
            isPinned = true,
            originalFolderId = FolderId("folder-bio"),
            deletedAt = updatedInstant,
            createdAt = createdInstant,
            updatedAt = updatedInstant,
        )

        val entity = NoteEntityMapper.toEntity(trashedNote)
        val restored = NoteEntityMapper.toDomain(entity)

        assertEquals(trashedNote, restored)
    }

    @Test
    fun noteMapperMapsSummaryRowWithFlashcardCount() {
        val entity = NoteEntity(
            id = "note-2",
            folderId = "system-quick-notes",
            title = "Quick idea",
            content = "Content",
            isPinned = false,
            originalFolderId = null,
            deletedAtEpochMillis = null,
            createdAtEpochMillis = createdInstant.toEpochMilliseconds(),
            updatedAtEpochMillis = updatedInstant.toEpochMilliseconds(),
        )

        val summary = NoteEntityMapper.toSummaryDomain(
            NoteSummaryRow(note = entity, flashcardCount = 7),
        )

        assertEquals(7, summary.flashcardCount)
        assertEquals(NoteId("note-2"), summary.note.id)
    }

    @Test
    fun flashcardMapperRoundTripsValidFlashcard() {
        val prompt = requireNotNull(CardPrompt.create("What is ATP?").getOrNull())
        val answer = requireNotNull(CardAnswer.create("Adenosine triphosphate").getOrNull())
        val flashcard = Flashcard(
            id = FlashcardId("card-1"),
            noteId = NoteId("note-1"),
            prompt = prompt,
            answer = answer,
            createdAt = createdInstant,
            updatedAt = updatedInstant,
        )

        val entity = FlashcardEntityMapper.toEntity(flashcard)
        val restored = FlashcardEntityMapper.toDomain(entity)

        assertEquals(DomainResult.Success(flashcard), restored)
    }

    @Test
    fun flashcardMapperConvertsBlankStoredPromptIntoStorageError() {
        val corruptEntity = FlashcardEntity(
            id = "card-corrupt-prompt",
            noteId = "note-1",
            prompt = "   ",
            answer = "Valid answer",
            createdAtEpochMillis = createdInstant.toEpochMilliseconds(),
            updatedAtEpochMillis = updatedInstant.toEpochMilliseconds(),
        )

        val result = FlashcardEntityMapper.toDomain(corruptEntity)

        assertIs<DomainError.StorageError>(result.errorOrNull())
    }

    @Test
    fun flashcardMapperConvertsBlankStoredAnswerIntoStorageError() {
        val corruptEntity = FlashcardEntity(
            id = "card-corrupt-answer",
            noteId = "note-1",
            prompt = "Valid prompt",
            answer = "",
            createdAtEpochMillis = createdInstant.toEpochMilliseconds(),
            updatedAtEpochMillis = updatedInstant.toEpochMilliseconds(),
        )

        val result = FlashcardEntityMapper.toDomain(corruptEntity)

        assertIs<DomainError.StorageError>(result.errorOrNull())
    }
}
