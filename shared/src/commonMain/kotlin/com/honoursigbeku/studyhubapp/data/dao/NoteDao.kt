package com.honoursigbeku.studyhubapp.data.dao

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Query
import androidx.room.Upsert
import com.honoursigbeku.studyhubapp.data.entity.NoteEntity
import kotlinx.coroutines.flow.Flow

data class NoteSummaryRow(
    @Embedded val note: NoteEntity,
    val flashcardCount: Int,
)

internal const val OBSERVE_NOTES_IN_FOLDER_UPDATED_DESC_SQL = """
    SELECT
        notes.id AS id,
        notes.folderId AS folderId,
        notes.title AS title,
        notes.content AS content,
        notes.isPinned AS isPinned,
        notes.originalFolderId AS originalFolderId,
        notes.deletedAtEpochMillis AS deletedAtEpochMillis,
        notes.createdAtEpochMillis AS createdAtEpochMillis,
        notes.updatedAtEpochMillis AS updatedAtEpochMillis,
        COUNT(flashcards.id) AS flashcardCount
    FROM notes
    LEFT JOIN flashcards ON flashcards.noteId = notes.id
    WHERE notes.folderId = :folderId
    AND notes.deletedAtEpochMillis IS NULL
    AND (
        :escapedSearchQuery = ''
        OR notes.title LIKE '%' || :escapedSearchQuery || '%' ESCAPE '\'
        OR notes.content LIKE '%' || :escapedSearchQuery || '%' ESCAPE '\'
    )
    GROUP BY notes.id
    ORDER BY notes.isPinned DESC, notes.updatedAtEpochMillis DESC, notes.id ASC
"""

internal const val OBSERVE_NOTES_IN_FOLDER_TITLE_ASC_SQL = """
    SELECT
        notes.id AS id,
        notes.folderId AS folderId,
        notes.title AS title,
        notes.content AS content,
        notes.isPinned AS isPinned,
        notes.originalFolderId AS originalFolderId,
        notes.deletedAtEpochMillis AS deletedAtEpochMillis,
        notes.createdAtEpochMillis AS createdAtEpochMillis,
        notes.updatedAtEpochMillis AS updatedAtEpochMillis,
        COUNT(flashcards.id) AS flashcardCount
    FROM notes
    LEFT JOIN flashcards ON flashcards.noteId = notes.id
    WHERE notes.folderId = :folderId
    AND notes.deletedAtEpochMillis IS NULL
    AND (
        :escapedSearchQuery = ''
        OR notes.title LIKE '%' || :escapedSearchQuery || '%' ESCAPE '\'
        OR notes.content LIKE '%' || :escapedSearchQuery || '%' ESCAPE '\'
    )
    GROUP BY notes.id
    ORDER BY notes.isPinned DESC, notes.title COLLATE NOCASE ASC, notes.updatedAtEpochMillis DESC, notes.id ASC
"""

internal const val OBSERVE_TRASH_NOTES_SQL = """
    SELECT
        notes.id AS id,
        notes.folderId AS folderId,
        notes.title AS title,
        notes.content AS content,
        notes.isPinned AS isPinned,
        notes.originalFolderId AS originalFolderId,
        notes.deletedAtEpochMillis AS deletedAtEpochMillis,
        notes.createdAtEpochMillis AS createdAtEpochMillis,
        notes.updatedAtEpochMillis AS updatedAtEpochMillis,
        COUNT(flashcards.id) AS flashcardCount
    FROM notes
    LEFT JOIN flashcards ON flashcards.noteId = notes.id
    WHERE notes.deletedAtEpochMillis IS NOT NULL
    AND (
        :escapedSearchQuery = ''
        OR notes.title LIKE '%' || :escapedSearchQuery || '%' ESCAPE '\'
        OR notes.content LIKE '%' || :escapedSearchQuery || '%' ESCAPE '\'
    )
    GROUP BY notes.id
    ORDER BY notes.deletedAtEpochMillis DESC, notes.updatedAtEpochMillis DESC, notes.id ASC
"""

internal const val EMPTY_TRASH_SQL = """
    DELETE FROM notes
    WHERE folderId = :trashFolderId OR deletedAtEpochMillis IS NOT NULL
"""

internal fun escapeSqliteLikeQuery(rawSearchQuery: String): String =
    rawSearchQuery.trim()
        .replace("\\", "\\\\")
        .replace("%", "\\%")
        .replace("_", "\\_")

@Dao
interface NoteDao {
    @Query(OBSERVE_NOTES_IN_FOLDER_UPDATED_DESC_SQL)
    fun observeNotesInFolderByUpdatedDesc(
        folderId: String,
        escapedSearchQuery: String,
    ): Flow<List<NoteSummaryRow>>

    @Query(OBSERVE_NOTES_IN_FOLDER_TITLE_ASC_SQL)
    fun observeNotesInFolderByTitleAsc(
        folderId: String,
        escapedSearchQuery: String,
    ): Flow<List<NoteSummaryRow>>

    @Query(OBSERVE_TRASH_NOTES_SQL)
    fun observeTrashNotes(escapedSearchQuery: String): Flow<List<NoteSummaryRow>>

    @Query("SELECT * FROM notes WHERE id = :noteId LIMIT 1")
    fun observeNoteById(noteId: String): Flow<NoteEntity?>

    @Query("SELECT * FROM notes WHERE id = :noteId LIMIT 1")
    suspend fun getNoteById(noteId: String): NoteEntity?

    @Upsert
    suspend fun upsertNote(note: NoteEntity)

    @Query("DELETE FROM notes WHERE id = :noteId")
    suspend fun deleteNotePermanently(noteId: String)

    @Query(EMPTY_TRASH_SQL)
    suspend fun emptyTrash(trashFolderId: String)
}
