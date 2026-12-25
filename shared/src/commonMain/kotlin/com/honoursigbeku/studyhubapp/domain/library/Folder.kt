package com.honoursigbeku.studyhubapp.domain.library

import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.common.map
import kotlin.time.Instant

data class Folder(
    val id: FolderId,
    val name: FolderName,
    val type: FolderType,
    val accentKey: String? = null,
    val sortOrder: Int,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    val isSystemFolder: Boolean
        get() = type != FolderType.CUSTOM

    fun rename(newName: FolderName, updatedAt: Instant): DomainResult<Folder> =
        ensureNotSystemFolder().map { it.copy(name = newName, updatedAt = updatedAt) }

    fun ensureNotSystemFolder(): DomainResult<Folder> =
        if (isSystemFolder) {
            DomainResult.Failure(DomainError.RuleViolation.SystemFolderProtected)
        } else {
            DomainResult.Success(this)
        }

    fun ensureAcceptsActiveNotes(): DomainResult<Folder> =
        if (type == FolderType.TRASH) {
            DomainResult.Failure(DomainError.RuleViolation.SystemFolderProtected)
        } else {
            DomainResult.Success(this)
        }

    companion object {
        fun custom(
            id: FolderId,
            name: FolderName,
            sortOrder: Int,
            createdAt: Instant,
            accentKey: String? = null,
        ): Folder = Folder(
            id = id,
            name = name,
            type = FolderType.CUSTOM,
            accentKey = accentKey,
            sortOrder = sortOrder,
            createdAt = createdAt,
            updatedAt = createdAt,
        )
    }
}

data class FolderSummary(
    val folder: Folder,
    val noteCount: Int,
    val flashcardCount: Int,
)
