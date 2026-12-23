package com.honoursigbeku.studyhubapp.domain.library

import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.common.failIfNull
import com.honoursigbeku.studyhubapp.domain.common.flatMap

internal suspend fun FolderRepository.requireFolder(folderId: FolderId): DomainResult<Folder> =
    getFolderById(folderId).failIfNull(DomainError.RuleViolation.FolderNotFound)

internal suspend fun FolderRepository.ensureNameAvailable(
    name: FolderName,
    excludingFolderId: FolderId? = null,
): DomainResult<FolderName> = existsByName(name, excludingFolderId).flatMap { exists ->
    if (exists) {
        DomainResult.Failure(DomainError.ValidationError.DuplicateFolderName)
    } else {
        DomainResult.Success(name)
    }
}
