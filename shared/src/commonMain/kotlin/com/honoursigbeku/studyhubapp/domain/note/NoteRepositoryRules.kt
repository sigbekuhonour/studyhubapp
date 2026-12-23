package com.honoursigbeku.studyhubapp.domain.note

import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.common.failIfNull
import com.honoursigbeku.studyhubapp.domain.common.flatMap
import com.honoursigbeku.studyhubapp.domain.common.map

internal suspend fun NoteRepository.requireNote(noteId: NoteId): DomainResult<Note> =
    getNoteById(noteId).failIfNull(DomainError.RuleViolation.NoteNotFound)

internal suspend fun NoteRepository.saveNote(note: Note): DomainResult<Note> =
    upsertNote(note).map { note }

internal suspend inline fun NoteRepository.updateNote(
    noteId: NoteId,
    transform: (Note) -> Note,
): DomainResult<Note> = requireNote(noteId).flatMap { note -> saveNote(transform(note)) }
