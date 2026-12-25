package com.honoursigbeku.studyhubapp.domain.note

import com.honoursigbeku.studyhubapp.domain.common.ClockProvider
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.common.flatMap
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.library.FolderRepository
import com.honoursigbeku.studyhubapp.domain.library.requireFolder

class MoveNoteToFolderUseCase(
    private val noteRepository: NoteRepository,
    private val folderRepository: FolderRepository,
    private val clockProvider: ClockProvider,
) {
    suspend operator fun invoke(noteId: NoteId, targetFolderId: FolderId): DomainResult<Note> =
        folderRepository.requireFolder(targetFolderId)
            .flatMap { folder -> folder.ensureAcceptsActiveNotes() }
            .flatMap { folder ->
                noteRepository.updateNote(noteId) { note -> note.moveToFolder(folder.id, clockProvider.now()) }
            }
}
