package com.honoursigbeku.studyhubapp.domain.fakes

import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.note.Note
import com.honoursigbeku.studyhubapp.domain.note.NoteId
import com.honoursigbeku.studyhubapp.domain.note.NoteRepository
import com.honoursigbeku.studyhubapp.domain.note.NoteSortOrder
import com.honoursigbeku.studyhubapp.domain.note.NoteSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlin.time.Instant

class FakeNoteRepository : NoteRepository {
    private val notesById = MutableStateFlow<Map<NoteId, Note>>(emptyMap())
    val storageFailureSwitch = StorageFailureSwitch()

    val allNotes: List<Note>
        get() = notesById.value.values.toList()

    fun seed(vararg notes: Note) {
        notesById.update { current -> current + notes.associateBy { it.id } }
    }

    fun storedNote(noteId: NoteId): Note? = notesById.value[noteId]

    fun moveNotesInFolderToTrash(folderId: FolderId, trashFolderId: FolderId, deletedAt: Instant) {
        notesById.update { current ->
            current.mapValues { (_, note) ->
                if (note.folderId == folderId) note.moveToTrash(trashFolderId, deletedAt) else note
            }
        }
    }

    override fun observeNotesInFolder(
        folderId: FolderId,
        searchQuery: String,
        sortOrder: NoteSortOrder,
    ): Flow<List<NoteSummary>> = notesById.map { notes ->
        notes.values
            .filter { it.folderId == folderId && !it.isInTrash && it.matches(searchQuery) }
            .sortedWith(comparatorFor(sortOrder))
            .map(::toSummary)
    }

    override fun observeTrashNotes(searchQuery: String): Flow<List<NoteSummary>> = notesById.map { notes ->
        notes.values.filter { it.isInTrash && it.matches(searchQuery) }.map(::toSummary)
    }

    override fun observeNoteById(noteId: NoteId): Flow<Note?> = notesById.map { it[noteId] }

    override suspend fun getNoteById(noteId: NoteId): DomainResult<Note?> =
        DomainResult.Success(notesById.value[noteId])

    override suspend fun upsertNote(note: Note): DomainResult<Unit> = storageFailureSwitch.runWrite {
        notesById.update { current -> current + (note.id to note) }
    }

    override suspend fun deleteNotePermanently(noteId: NoteId): DomainResult<Unit> = storageFailureSwitch.runWrite {
        notesById.update { current -> current - noteId }
    }

    override suspend fun emptyTrash(trashFolderId: FolderId): DomainResult<Unit> = storageFailureSwitch.runWrite {
        notesById.update { current -> current.filterValues { it.folderId != trashFolderId } }
    }

    private fun Note.matches(searchQuery: String): Boolean =
        title.contains(searchQuery, ignoreCase = true) || content.contains(searchQuery, ignoreCase = true)

    private fun comparatorFor(sortOrder: NoteSortOrder): Comparator<Note> = when (sortOrder) {
        NoteSortOrder.UPDATED_DESC -> compareByDescending { it.updatedAt }
        NoteSortOrder.TITLE_ASC -> compareBy { it.title.lowercase() }
    }

    private fun toSummary(note: Note): NoteSummary = NoteSummary(note = note, flashcardCount = 0)
}
