package com.honoursigbeku.studyhubapp.domain.library

import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant

interface FolderRepository {
    fun observeFolderSummaries(): Flow<List<FolderSummary>>

    suspend fun getFolderById(folderId: FolderId): DomainResult<Folder?>

    suspend fun existsByName(name: FolderName, excludingFolderId: FolderId? = null): DomainResult<Boolean>

    suspend fun createFolder(folder: Folder): DomainResult<Unit>

    suspend fun updateFolder(folder: Folder): DomainResult<Unit>

    suspend fun deleteCustomFolderMovingNotesToTrash(
        folderId: FolderId,
        trashFolderId: FolderId,
        deletedAt: Instant,
    ): DomainResult<Unit>
}
