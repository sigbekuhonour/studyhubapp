package com.honoursigbeku.studyhubapp.di.library.usecases

import com.honoursigbeku.studyhubapp.domain.common.ClockProvider
import com.honoursigbeku.studyhubapp.domain.common.IdGenerator
import com.honoursigbeku.studyhubapp.domain.library.CreateFolderUseCase
import com.honoursigbeku.studyhubapp.domain.library.DeleteFolderUseCase
import com.honoursigbeku.studyhubapp.domain.library.FolderRepository
import com.honoursigbeku.studyhubapp.domain.library.RenameFolderUseCase

class LibraryUseCases(
    folderRepository: FolderRepository,
    idGenerator: IdGenerator,
    clockProvider: ClockProvider,
) {
    val createFolder: CreateFolderUseCase = CreateFolderUseCase(
        folderRepository = folderRepository,
        idGenerator = idGenerator,
        clockProvider = clockProvider,
    )

    val renameFolder: RenameFolderUseCase = RenameFolderUseCase(
        folderRepository = folderRepository,
        clockProvider = clockProvider,
    )

    val deleteFolder: DeleteFolderUseCase = DeleteFolderUseCase(
        folderRepository = folderRepository,
        clockProvider = clockProvider,
    )
}
