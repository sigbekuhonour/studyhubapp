package com.honoursigbeku.studyhubapp.data.mapper

import com.honoursigbeku.studyhubapp.data.dao.NoteSummaryRow
import com.honoursigbeku.studyhubapp.data.entity.NoteEntity
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.note.Note
import com.honoursigbeku.studyhubapp.domain.note.NoteId
import com.honoursigbeku.studyhubapp.domain.note.NoteSummary
import kotlin.time.Instant

object NoteEntityMapper {
    fun toEntity(note: Note): NoteEntity = NoteEntity(
        id = note.id.value,
        folderId = note.folderId.value,
        title = note.title,
        content = note.content,
        isPinned = note.isPinned,
        originalFolderId = note.originalFolderId?.value,
        deletedAtEpochMillis = note.deletedAt?.toEpochMilliseconds(),
        createdAtEpochMillis = note.createdAt.toEpochMilliseconds(),
        updatedAtEpochMillis = note.updatedAt.toEpochMilliseconds(),
    )

    fun toDomain(entity: NoteEntity): Note = Note(
        id = NoteId(entity.id),
        folderId = FolderId(entity.folderId),
        title = entity.title,
        content = entity.content,
        isPinned = entity.isPinned,
        originalFolderId = entity.originalFolderId?.let(::FolderId),
        deletedAt = entity.deletedAtEpochMillis?.let(Instant::fromEpochMilliseconds),
        createdAt = Instant.fromEpochMilliseconds(entity.createdAtEpochMillis),
        updatedAt = Instant.fromEpochMilliseconds(entity.updatedAtEpochMillis),
    )

    fun toSummaryDomain(row: NoteSummaryRow): NoteSummary = NoteSummary(
        note = toDomain(row.note),
        flashcardCount = row.flashcardCount,
    )
}
