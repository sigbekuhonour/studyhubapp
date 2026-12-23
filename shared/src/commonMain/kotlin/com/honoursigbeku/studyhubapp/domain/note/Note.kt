package com.honoursigbeku.studyhubapp.domain.note

import com.honoursigbeku.studyhubapp.domain.library.FolderId
import kotlin.time.Instant

data class Note(
    val id: NoteId,
    val folderId: FolderId,
    val title: String,
    val content: String,
    val isPinned: Boolean,
    val originalFolderId: FolderId?,
    val deletedAt: Instant?,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    val isInTrash: Boolean
        get() = deletedAt != null

    fun moveToTrash(trashFolderId: FolderId, deletedAt: Instant): Note =
        if (isInTrash) {
            this
        } else {
            copy(
                folderId = trashFolderId,
                originalFolderId = folderId,
                deletedAt = deletedAt,
                updatedAt = deletedAt,
            )
        }

    fun restore(fallbackFolderId: FolderId, restoredAt: Instant, originalFolderExists: Boolean): Note =
        if (isInTrash) {
            copy(
                folderId = restoreDestination(fallbackFolderId, originalFolderExists),
                originalFolderId = null,
                deletedAt = null,
                updatedAt = restoredAt,
            )
        } else {
            this
        }

    fun togglePin(updatedAt: Instant): Note = copy(isPinned = !isPinned, updatedAt = updatedAt)

    fun moveToFolder(targetFolderId: FolderId, updatedAt: Instant): Note = copy(
        folderId = targetFolderId,
        originalFolderId = null,
        deletedAt = null,
        updatedAt = updatedAt,
    )

    fun updateContent(title: String, content: String, updatedAt: Instant): Note =
        copy(title = title, content = content, updatedAt = updatedAt)

    private fun restoreDestination(fallbackFolderId: FolderId, originalFolderExists: Boolean): FolderId =
        originalFolderId?.takeIf { originalFolderExists } ?: fallbackFolderId

    companion object {
        fun create(
            id: NoteId,
            folderId: FolderId,
            title: String,
            content: String,
            createdAt: Instant,
        ): Note = Note(
            id = id,
            folderId = folderId,
            title = title,
            content = content,
            isPinned = false,
            originalFolderId = null,
            deletedAt = null,
            createdAt = createdAt,
            updatedAt = createdAt,
        )
    }
}

data class NoteSummary(
    val note: Note,
    val flashcardCount: Int,
)
