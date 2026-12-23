package com.honoursigbeku.studyhubapp.domain.note

import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.common.flatMap

class DeleteNotePermanentlyUseCase(
    private val noteRepository: NoteRepository,
) {
    suspend operator fun invoke(noteId: NoteId): DomainResult<Unit> =
        noteRepository.requireNote(noteId).flatMap { note -> noteRepository.deleteNotePermanently(note.id) }
}
