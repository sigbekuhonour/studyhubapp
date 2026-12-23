package com.honoursigbeku.studyhubapp.domain.library

import com.honoursigbeku.studyhubapp.domain.common.ClockProvider
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.common.flatMap
import com.honoursigbeku.studyhubapp.domain.workspace.SystemFolderIds

class DeleteFolderUseCase(
    private val folderRepository: FolderRepository,
    private val clockProvider: ClockProvider,
) {
    suspend operator fun invoke(folderId: FolderId): DomainResult<Unit> =
        folderRepository.requireFolder(folderId)
            .flatMap { folder -> folder.ensureNotSystemFolder() }
            .flatMap { folder ->
                folderRepository.deleteCustomFolderMovingNotesToTrash(
                    folderId = folder.id,
                    trashFolderId = SystemFolderIds.trashFolderId,
                    deletedAt = clockProvider.now(),
                )
            }
}
