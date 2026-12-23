package com.honoursigbeku.studyhubapp.data.repository

import com.honoursigbeku.studyhubapp.data.dao.NoteDao
import com.honoursigbeku.studyhubapp.data.dao.escapeSqliteLikeQuery
import com.honoursigbeku.studyhubapp.data.mapper.NoteEntityMapper
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.note.Note
import com.honoursigbeku.studyhubapp.domain.note.NoteId
import com.honoursigbeku.studyhubapp.domain.note.NoteRepository
import com.honoursigbeku.studyhubapp.domain.note.NoteSortOrder
import com.honoursigbeku.studyhubapp.domain.note.NoteSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OfflineNoteRepository(
    private val noteDao: NoteDao,
) : NoteRepository {

    override fun observeNotesInFolder(
        folderId: FolderId,
        searchQuery: String,
        sortOrder: NoteSortOrder,
    ): Flow<List<NoteSummary>> {
        val escapedQuery = escapeSqliteLikeQuery(searchQuery)
        val rowsFlow = when (sortOrder) {
            NoteSortOrder.UPDATED_DESC -> noteDao.observeNotesInFolderByUpdatedDesc(
                folderId = folderId.value,
                escapedSearchQuery = escapedQuery,
            )
            NoteSortOrder.TITLE_ASC -> noteDao.observeNotesInFolderByTitleAsc(
                folderId = folderId.value,
                escapedSearchQuery = escapedQuery,
            )
        }
        return rowsFlow.map { rows -> rows.map(NoteEntityMapper::toSummaryDomain) }
    }

    override fun observeTrashNotes(searchQuery: String): Flow<List<NoteSummary>> {
        val escapedQuery = escapeSqliteLikeQuery(searchQuery)
        return noteDao.observeTrashNotes(escapedQuery).map { rows ->
            rows.map(NoteEntityMapper::toSummaryDomain)
        }
    }

    override fun observeNoteById(noteId: NoteId): Flow<Note?> =
        noteDao.observeNoteById(noteId.value).map { entity ->
            entity?.let(NoteEntityMapper::toDomain)
        }

    override suspend fun getNoteById(noteId: NoteId): DomainResult<Note?> = runStorageOperation {
        val entity = noteDao.getNoteById(noteId.value)
        DomainResult.Success(entity?.let(NoteEntityMapper::toDomain))
    }

    override suspend fun upsertNote(note: Note): DomainResult<Unit> = runStorageOperation {
        noteDao.upsertNote(NoteEntityMapper.toEntity(note))
        DomainResult.Success(Unit)
    }

    override suspend fun deleteNotePermanently(noteId: NoteId): DomainResult<Unit> =
        runStorageOperation {
            noteDao.deleteNotePermanently(noteId.value)
            DomainResult.Success(Unit)
        }

    override suspend fun emptyTrash(trashFolderId: FolderId): DomainResult<Unit> =
        runStorageOperation {
            noteDao.emptyTrash(trashFolderId.value)
            DomainResult.Success(Unit)
        }
}
