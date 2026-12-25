package com.honoursigbeku.studyhubapp.domain.note

import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    fun observeNotesInFolder(
        folderId: FolderId,
        searchQuery: String = "",
        sortOrder: NoteSortOrder = NoteSortOrder.UPDATED_DESC,
    ): Flow<List<NoteSummary>>

    fun observeTrashNotes(searchQuery: String = ""): Flow<List<NoteSummary>>

    fun observeNoteById(noteId: NoteId): Flow<Note?>

    suspend fun getNoteById(noteId: NoteId): DomainResult<Note?>

    suspend fun upsertNote(note: Note): DomainResult<Unit>

    suspend fun deleteNotePermanently(noteId: NoteId): DomainResult<Unit>

    suspend fun emptyTrash(trashFolderId: FolderId): DomainResult<Unit>
}
