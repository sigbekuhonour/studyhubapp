package com.honoursigbeku.studyhubapp.domain.note

import com.honoursigbeku.studyhubapp.domain.common.ClockProvider
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.common.flatMap
import com.honoursigbeku.studyhubapp.domain.common.map
import com.honoursigbeku.studyhubapp.domain.library.FolderRepository
import com.honoursigbeku.studyhubapp.domain.workspace.SystemFolderIds

class RestoreNoteUseCase(
    private val noteRepository: NoteRepository,
    private val folderRepository: FolderRepository,
    private val clockProvider: ClockProvider,
) {
    suspend operator fun invoke(noteId: NoteId): DomainResult<Note> =
        noteRepository.requireNote(noteId).flatMap { note ->
            originalFolderExists(note).flatMap { exists ->
                noteRepository.saveNote(
                    note.restore(
                        fallbackFolderId = SystemFolderIds.quickNotesFolderId,
                        restoredAt = clockProvider.now(),
                        originalFolderExists = exists,
                    ),
                )
            }
        }

    private suspend fun originalFolderExists(note: Note): DomainResult<Boolean> {
        val originalFolderId = note.originalFolderId ?: return DomainResult.Success(false)
        return folderRepository.getFolderById(originalFolderId).map { folder -> folder != null }
    }
}
