package com.honoursigbeku.studyhubapp.data.dao

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.honoursigbeku.studyhubapp.data.entity.FolderEntity
import kotlinx.coroutines.flow.Flow

data class FolderSummaryRow(
    @Embedded val folder: FolderEntity,
    val noteCount: Int,
    val flashcardCount: Int,
)

internal const val OBSERVE_FOLDER_SUMMARIES_SQL = """
    SELECT
        folders.id AS id,
        folders.name AS name,
        folders.folderType AS folderType,
        folders.accentKey AS accentKey,
        folders.sortOrder AS sortOrder,
        folders.createdAtEpochMillis AS createdAtEpochMillis,
        folders.updatedAtEpochMillis AS updatedAtEpochMillis,
        COUNT(DISTINCT notes.id) AS noteCount,
        COUNT(DISTINCT flashcards.id) AS flashcardCount
    FROM folders
    LEFT JOIN notes ON notes.folderId = folders.id AND (
        (folders.folderType = 'TRASH' AND notes.deletedAtEpochMillis IS NOT NULL)
        OR (folders.folderType != 'TRASH' AND notes.deletedAtEpochMillis IS NULL)
    )
    LEFT JOIN flashcards ON flashcards.noteId = notes.id
    GROUP BY folders.id
    ORDER BY folders.sortOrder ASC, folders.createdAtEpochMillis ASC, folders.id ASC
"""

internal const val EXISTS_FOLDER_BY_NAME_SQL = """
    SELECT EXISTS(
        SELECT 1
        FROM folders
        WHERE TRIM(name) = TRIM(:name) COLLATE NOCASE
        AND (:excludingFolderId IS NULL OR id != :excludingFolderId)
    )
"""

internal const val MOVE_FOLDER_NOTES_TO_TRASH_SQL = """
    UPDATE notes
    SET folderId = :trashFolderId,
        originalFolderId = :folderId,
        deletedAtEpochMillis = :deletedAtEpochMillis,
        updatedAtEpochMillis = :deletedAtEpochMillis
    WHERE folderId = :folderId
"""

@Dao
interface FolderDao {
    @Query(OBSERVE_FOLDER_SUMMARIES_SQL)
    fun observeFolderSummaries(): Flow<List<FolderSummaryRow>>

    @Query("SELECT * FROM folders WHERE id = :folderId LIMIT 1")
    suspend fun getFolderById(folderId: String): FolderEntity?

    @Query(EXISTS_FOLDER_BY_NAME_SQL)
    suspend fun existsByName(name: String, excludingFolderId: String?): Boolean

    @Insert
    suspend fun insertFolder(folder: FolderEntity)

    @Update
    suspend fun updateFolder(folder: FolderEntity)

    @Query(MOVE_FOLDER_NOTES_TO_TRASH_SQL)
    suspend fun moveNotesInFolderToTrash(
        folderId: String,
        trashFolderId: String,
        deletedAtEpochMillis: Long,
    )

    @Query("DELETE FROM folders WHERE id = :folderId")
    suspend fun deleteFolderById(folderId: String)

    @Transaction
    suspend fun deleteCustomFolderMovingNotesToTrash(
        folderId: String,
        trashFolderId: String,
        deletedAtEpochMillis: Long,
    ) {
        moveNotesInFolderToTrash(
            folderId = folderId,
            trashFolderId = trashFolderId,
            deletedAtEpochMillis = deletedAtEpochMillis,
        )
        deleteFolderById(folderId)
    }
}
