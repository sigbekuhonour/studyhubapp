package com.honoursigbeku.studyhubapp.domain.note

import com.honoursigbeku.studyhubapp.domain.common.ClockProvider
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.common.IdGenerator
import com.honoursigbeku.studyhubapp.domain.common.flatMap
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.library.FolderRepository
import com.honoursigbeku.studyhubapp.domain.library.requireFolder
import com.honoursigbeku.studyhubapp.domain.workspace.SystemFolderIds

class CreateNoteUseCase(
    private val noteRepository: NoteRepository,
    private val folderRepository: FolderRepository,
    private val idGenerator: IdGenerator,
    private val clockProvider: ClockProvider,
) {
    suspend operator fun invoke(
        folderId: FolderId = SystemFolderIds.quickNotesFolderId,
        title: String = "",
        content: String = "",
    ): DomainResult<Note> =
        folderRepository.requireFolder(folderId)
            .flatMap { folder -> folder.ensureAcceptsActiveNotes() }
            .flatMap { folder ->
                val note = Note.create(
                    id = NoteId(idGenerator.generate()),
                    folderId = folder.id,
                    title = title,
                    content = content,
                    createdAt = clockProvider.now(),
                )
                noteRepository.saveNote(note)
            }
}
