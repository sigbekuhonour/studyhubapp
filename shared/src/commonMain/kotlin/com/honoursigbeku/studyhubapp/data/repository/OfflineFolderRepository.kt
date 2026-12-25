package com.honoursigbeku.studyhubapp.data.repository

import com.honoursigbeku.studyhubapp.data.dao.FolderDao
import com.honoursigbeku.studyhubapp.data.mapper.FolderEntityMapper
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.library.Folder
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.library.FolderName
import com.honoursigbeku.studyhubapp.domain.library.FolderRepository
import com.honoursigbeku.studyhubapp.domain.library.FolderSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Instant

class OfflineFolderRepository(
    private val folderDao: FolderDao,
) : FolderRepository {

    override fun observeFolderSummaries(): Flow<List<FolderSummary>> =
        folderDao.observeFolderSummaries().map { rows ->
            rows.map { row -> unwrapOrThrowStorageException(FolderEntityMapper.toSummaryDomain(row)) }
        }

    override suspend fun getFolderById(folderId: FolderId): DomainResult<Folder?> =
        runStorageOperation {
            val entity = folderDao.getFolderById(folderId.value)
            if (entity == null) {
                DomainResult.Success(null)
            } else {
                FolderEntityMapper.toDomain(entity)
            }
        }

    override suspend fun existsByName(
        name: FolderName,
        excludingFolderId: FolderId?,
    ): DomainResult<Boolean> = runStorageOperation {
        val exists = folderDao.existsByName(
            name = name.value,
            excludingFolderId = excludingFolderId?.value,
        )
        DomainResult.Success(exists)
    }

    override suspend fun createFolder(folder: Folder): DomainResult<Unit> = runStorageOperation {
        folderDao.insertFolder(FolderEntityMapper.toEntity(folder))
        DomainResult.Success(Unit)
    }

    override suspend fun updateFolder(folder: Folder): DomainResult<Unit> = runStorageOperation {
        folderDao.updateFolder(FolderEntityMapper.toEntity(folder))
        DomainResult.Success(Unit)
    }

    override suspend fun deleteCustomFolderMovingNotesToTrash(
        folderId: FolderId,
        trashFolderId: FolderId,
        deletedAt: Instant,
    ): DomainResult<Unit> = runStorageOperation {
        folderDao.deleteCustomFolderMovingNotesToTrash(
            folderId = folderId.value,
            trashFolderId = trashFolderId.value,
            deletedAtEpochMillis = deletedAt.toEpochMilliseconds(),
        )
        DomainResult.Success(Unit)
    }
}
