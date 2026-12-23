package com.honoursigbeku.studyhubapp.domain.note

import com.honoursigbeku.studyhubapp.domain.common.ClockProvider
import com.honoursigbeku.studyhubapp.domain.common.DomainResult

class SaveNoteUseCase(
    private val noteRepository: NoteRepository,
    private val clockProvider: ClockProvider,
) {
    suspend operator fun invoke(noteId: NoteId, title: String, content: String): DomainResult<Note> =
        noteRepository.updateNote(noteId) { note ->
            note.updateContent(title = title, content = content, updatedAt = clockProvider.now())
        }
}
