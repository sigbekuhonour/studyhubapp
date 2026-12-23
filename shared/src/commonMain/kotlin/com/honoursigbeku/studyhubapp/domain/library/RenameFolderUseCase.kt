package com.honoursigbeku.studyhubapp.domain.library

import com.honoursigbeku.studyhubapp.domain.common.ClockProvider
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import com.honoursigbeku.studyhubapp.domain.common.flatMap
import com.honoursigbeku.studyhubapp.domain.common.map

class RenameFolderUseCase(
    private val folderRepository: FolderRepository,
    private val clockProvider: ClockProvider,
) {
    suspend operator fun invoke(folderId: FolderId, rawName: String): DomainResult<Folder> =
        folderRepository.requireFolder(folderId)
            .flatMap { folder -> folder.ensureNotSystemFolder() }
            .flatMap { folder -> renameIfAvailable(folder, rawName) }

    private suspend fun renameIfAvailable(folder: Folder, rawName: String): DomainResult<Folder> =
        FolderName.create(rawName)
            .flatMap { name -> folderRepository.ensureNameAvailable(name, excludingFolderId = folder.id) }
            .flatMap { name -> folder.rename(name, clockProvider.now()) }
            .flatMap { renamed -> folderRepository.updateFolder(renamed).map { renamed } }
}
