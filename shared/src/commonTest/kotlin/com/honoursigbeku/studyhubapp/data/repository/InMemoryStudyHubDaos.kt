package com.honoursigbeku.studyhubapp.data.repository

import com.honoursigbeku.studyhubapp.data.dao.FlashcardDao
import com.honoursigbeku.studyhubapp.data.dao.FolderDao
import com.honoursigbeku.studyhubapp.data.dao.FolderSummaryRow
import com.honoursigbeku.studyhubapp.data.dao.NoteDao
import com.honoursigbeku.studyhubapp.data.dao.NoteSummaryRow
import com.honoursigbeku.studyhubapp.data.dao.WorkspaceSettingsDao
import com.honoursigbeku.studyhubapp.data.entity.FlashcardEntity
import com.honoursigbeku.studyhubapp.data.entity.FolderEntity
import com.honoursigbeku.studyhubapp.data.entity.NoteEntity
import com.honoursigbeku.studyhubapp.data.entity.WorkspaceSettingsEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class DaoFailureController {
    var throwableToThrow: Throwable? = null

    fun checkFailure() {
        throwableToThrow?.let { throw it }
    }
}

class InMemoryDaoStore(
    val failureController: DaoFailureController = DaoFailureController(),
) {
    val settingsState = MutableStateFlow<Map<Int, WorkspaceSettingsEntity>>(emptyMap())
    val foldersState = MutableStateFlow<Map<String, FolderEntity>>(emptyMap())
    val notesState = MutableStateFlow<Map<String, NoteEntity>>(emptyMap())
    val flashcardsState = MutableStateFlow<Map<String, FlashcardEntity>>(emptyMap())

    val workspaceSettingsDao: WorkspaceSettingsDao = object : WorkspaceSettingsDao {
        override fun observeSettings(id: Int): Flow<WorkspaceSettingsEntity?> =
            settingsState.map { it[id] }

        override suspend fun getSettings(id: Int): WorkspaceSettingsEntity? {
            failureController.checkFailure()
            return settingsState.value[id]
        }

        override suspend fun upsertSettings(settings: WorkspaceSettingsEntity) {
            failureController.checkFailure()
            settingsState.update { current -> current + (settings.id to settings) }
        }

        override suspend fun updateThemePreference(themePreference: String, id: Int) {
            failureController.checkFailure()
            settingsState.update { current ->
                val existing = current[id] ?: return@update current
                current + (id to existing.copy(themePreference = themePreference))
            }
        }

        override suspend fun upsertFolders(folders: List<FolderEntity>) {
            failureController.checkFailure()
            foldersState.update { current -> current + folders.associateBy { it.id } }
        }
    }

    val folderDao: FolderDao = object : FolderDao {
        override fun observeFolderSummaries(): Flow<List<FolderSummaryRow>> =
            combine(foldersState, notesState, flashcardsState) { folders, notes, flashcards ->
                folders.values
                    .sortedWith(compareBy<FolderEntity> { it.sortOrder }.thenBy { it.createdAtEpochMillis }.thenBy { it.id })
                    .map { folder ->
                        val matchingNotes = notes.values.filter { note ->
                            note.folderId == folder.id &&
                                if (folder.folderType == "TRASH") {
                                    note.deletedAtEpochMillis != null
                                } else {
                                    note.deletedAtEpochMillis == null
                                }
                        }
                        val matchingNoteIds = matchingNotes.map { it.id }.toSet()
                        val matchingFlashcardsCount = flashcards.values.count { it.noteId in matchingNoteIds }
                        FolderSummaryRow(
                            folder = folder,
                            noteCount = matchingNotes.size,
                            flashcardCount = matchingFlashcardsCount,
                        )
                    }
            }

        override suspend fun getFolderById(folderId: String): FolderEntity? {
            failureController.checkFailure()
            return foldersState.value[folderId]
        }

        override suspend fun existsByName(name: String, excludingFolderId: String?): Boolean {
            failureController.checkFailure()
            val normalizedTarget = name.trim()
            return foldersState.value.values.any { folder ->
                (excludingFolderId == null || folder.id != excludingFolderId) &&
                    folder.name.trim().equals(normalizedTarget, ignoreCase = true)
            }
        }

        override suspend fun insertFolder(folder: FolderEntity) {
            failureController.checkFailure()
            if (folder.id in foldersState.value) {
                throw IllegalStateException("Duplicate folder id=${folder.id}")
            }
            foldersState.update { current -> current + (folder.id to folder) }
        }

        override suspend fun updateFolder(folder: FolderEntity) {
            failureController.checkFailure()
            if (folder.id in foldersState.value) {
                foldersState.update { current -> current + (folder.id to folder) }
            }
        }

        override suspend fun moveNotesInFolderToTrash(
            folderId: String,
            trashFolderId: String,
            deletedAtEpochMillis: Long,
        ) {
            failureController.checkFailure()
            notesState.update { current ->
                current.mapValues { (_, note) ->
                    if (note.folderId == folderId) {
                        note.copy(
                            folderId = trashFolderId,
                            originalFolderId = folderId,
                            deletedAtEpochMillis = deletedAtEpochMillis,
                            updatedAtEpochMillis = deletedAtEpochMillis,
                        )
                    } else {
                        note
                    }
                }
            }
        }

        override suspend fun deleteFolderById(folderId: String) {
            failureController.checkFailure()
            if (notesState.value.values.any { it.folderId == folderId }) {
                throw IllegalStateException("FOREIGN KEY constraint failed for folderId=$folderId")
            }
            foldersState.update { current -> current - folderId }
        }
    }

    val noteDao: NoteDao = object : NoteDao {
        override fun observeNotesInFolderByUpdatedDesc(
            folderId: String,
            escapedSearchQuery: String,
        ): Flow<List<NoteSummaryRow>> = observeFilteredNotes(
            predicate = { note ->
                note.folderId == folderId &&
                    note.deletedAtEpochMillis == null &&
                    matchesEscapedQuery(note, escapedSearchQuery)
            },
            comparator = compareByDescending<NoteEntity> { it.isPinned }
                .thenByDescending { it.updatedAtEpochMillis }
                .thenBy { it.id },
        )

        override fun observeNotesInFolderByTitleAsc(
            folderId: String,
            escapedSearchQuery: String,
        ): Flow<List<NoteSummaryRow>> = observeFilteredNotes(
            predicate = { note ->
                note.folderId == folderId &&
                    note.deletedAtEpochMillis == null &&
                    matchesEscapedQuery(note, escapedSearchQuery)
            },
            comparator = compareByDescending<NoteEntity> { it.isPinned }
                .thenBy { it.title.lowercase() }
                .thenByDescending { it.updatedAtEpochMillis }
                .thenBy { it.id },
        )

        override fun observeTrashNotes(escapedSearchQuery: String): Flow<List<NoteSummaryRow>> =
            observeFilteredNotes(
                predicate = { note ->
                    note.deletedAtEpochMillis != null &&
                        matchesEscapedQuery(note, escapedSearchQuery)
                },
                comparator = compareByDescending<NoteEntity> { it.deletedAtEpochMillis ?: Long.MIN_VALUE }
                    .thenByDescending { it.updatedAtEpochMillis }
                    .thenBy { it.id },
            )

        override fun observeNoteById(noteId: String): Flow<NoteEntity?> =
            notesState.map { it[noteId] }

        override suspend fun getNoteById(noteId: String): NoteEntity? {
            failureController.checkFailure()
            return notesState.value[noteId]
        }

        override suspend fun upsertNote(note: NoteEntity) {
            failureController.checkFailure()
            if (note.folderId !in foldersState.value) {
                throw IllegalStateException("FOREIGN KEY constraint failed for folderId=${note.folderId}")
            }
            notesState.update { current -> current + (note.id to note) }
        }

        override suspend fun deleteNotePermanently(noteId: String) {
            failureController.checkFailure()
            notesState.update { current -> current - noteId }
            flashcardsState.update { current -> current.filterValues { it.noteId != noteId } }
        }

        override suspend fun emptyTrash(trashFolderId: String) {
            failureController.checkFailure()
            val deletedNoteIds = notesState.value.values
                .filter { it.folderId == trashFolderId || it.deletedAtEpochMillis != null }
                .map { it.id }
                .toSet()
            notesState.update { current -> current - deletedNoteIds }
            flashcardsState.update { current -> current.filterValues { it.noteId !in deletedNoteIds } }
        }

        private fun observeFilteredNotes(
            predicate: (NoteEntity) -> Boolean,
            comparator: Comparator<NoteEntity>,
        ): Flow<List<NoteSummaryRow>> = combine(notesState, flashcardsState) { notes, flashcards ->
            notes.values
                .filter(predicate)
                .sortedWith(comparator)
                .map { note ->
                    NoteSummaryRow(
                        note = note,
                        flashcardCount = flashcards.values.count { it.noteId == note.id },
                    )
                }
        }
    }

    val flashcardDao: FlashcardDao = object : FlashcardDao {
        override fun observeFlashcardsForNote(noteId: String): Flow<List<FlashcardEntity>> =
            flashcardsState.map { cards ->
                cards.values
                    .filter { it.noteId == noteId }
                    .sortedWith(compareBy<FlashcardEntity> { it.createdAtEpochMillis }.thenBy { it.id })
            }

        override fun observeFlashcardCount(noteId: String): Flow<Int> =
            flashcardsState.map { cards -> cards.values.count { it.noteId == noteId } }

        override suspend fun getFlashcardById(flashcardId: String): FlashcardEntity? {
            failureController.checkFailure()
            return flashcardsState.value[flashcardId]
        }

        override suspend fun upsertFlashcard(flashcard: FlashcardEntity) {
            failureController.checkFailure()
            if (flashcard.noteId !in notesState.value) {
                throw IllegalStateException("FOREIGN KEY constraint failed for noteId=${flashcard.noteId}")
            }
            flashcardsState.update { current -> current + (flashcard.id to flashcard) }
        }

        override suspend fun deleteFlashcard(flashcardId: String) {
            failureController.checkFailure()
            flashcardsState.update { current -> current - flashcardId }
        }
    }

    private fun matchesEscapedQuery(note: NoteEntity, escapedSearchQuery: String): Boolean {
        if (escapedSearchQuery.isEmpty()) return true
        val unescaped = unescapeSqliteLikePattern(escapedSearchQuery)
        return note.title.contains(unescaped, ignoreCase = true) ||
            note.content.contains(unescaped, ignoreCase = true)
    }

    private fun unescapeSqliteLikePattern(escaped: String): String =
        escaped
            .replace("\\%", "%")
            .replace("\\_", "_")
            .replace("\\\\", "\\")
}
