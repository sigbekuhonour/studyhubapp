package com.honoursigbeku.studyhubapp.domain.note

import com.honoursigbeku.studyhubapp.domain.common.ClockProvider
import com.honoursigbeku.studyhubapp.domain.common.DomainResult

class TogglePinNoteUseCase(
    private val noteRepository: NoteRepository,
    private val clockProvider: ClockProvider,
) {
    suspend operator fun invoke(noteId: NoteId): DomainResult<Note> =
        noteRepository.updateNote(noteId) { note -> note.togglePin(clockProvider.now()) }
}
