package com.honoursigbeku.studyhubapp.data.mapper

import com.honoursigbeku.studyhubapp.data.dao.FolderSummaryRow
import com.honoursigbeku.studyhubapp.data.entity.FolderEntity
import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.common.flatMap
import com.honoursigbeku.studyhubapp.domain.common.map
import com.honoursigbeku.studyhubapp.domain.library.Folder
import com.honoursigbeku.studyhubapp.domain.library.FolderId
import com.honoursigbeku.studyhubapp.domain.library.FolderName
import com.honoursigbeku.studyhubapp.domain.library.FolderSummary
import com.honoursigbeku.studyhubapp.domain.library.FolderType
import kotlin.time.Instant

object FolderEntityMapper {
    fun toEntity(folder: Folder): FolderEntity = FolderEntity(
        id = folder.id.value,
        name = folder.name.value,
        folderType = folder.type.name,
        accentKey = folder.accentKey,
        sortOrder = folder.sortOrder,
        createdAtEpochMillis = folder.createdAt.toEpochMilliseconds(),
        updatedAtEpochMillis = folder.updatedAt.toEpochMilliseconds(),
    )

    fun toDomain(entity: FolderEntity): DomainResult<Folder> =
        parseFolderName(entity.name, entity.id).flatMap { folderName ->
            parseFolderType(entity.folderType, entity.id).map { folderType ->
                Folder(
                    id = FolderId(entity.id),
                    name = folderName,
                    type = folderType,
                    accentKey = entity.accentKey,
                    sortOrder = entity.sortOrder,
                    createdAt = Instant.fromEpochMilliseconds(entity.createdAtEpochMillis),
                    updatedAt = Instant.fromEpochMilliseconds(entity.updatedAtEpochMillis),
                )
            }
        }

    fun toSummaryDomain(row: FolderSummaryRow): DomainResult<FolderSummary> =
        toDomain(row.folder).map { folder ->
            FolderSummary(
                folder = folder,
                noteCount = row.noteCount,
                flashcardCount = row.flashcardCount,
            )
        }

    private fun parseFolderName(rawName: String, folderId: String): DomainResult<FolderName> =
        when (val result = FolderName.create(rawName)) {
            is DomainResult.Success -> result
            is DomainResult.Failure -> DomainResult.Failure(
                DomainError.StorageError("Invalid stored folder name for folder id=$folderId"),
            )
        }

    private fun parseFolderType(rawType: String, folderId: String): DomainResult<FolderType> {
        val matchingType = FolderType.entries.firstOrNull { it.name == rawType }
        return if (matchingType != null) {
            DomainResult.Success(matchingType)
        } else {
            DomainResult.Failure(
                DomainError.StorageError("Invalid stored folder type '$rawType' for folder id=$folderId"),
            )
        }
    }
}
