package com.honoursigbeku.studyhubapp.di.library

import com.honoursigbeku.studyhubapp.data.repository.OfflineFolderRepository
import com.honoursigbeku.studyhubapp.di.library.usecases.LibraryUseCases
import com.honoursigbeku.studyhubapp.domain.library.FolderRepository
import com.honoursigbeku.studyhubapp.presentation.folders.FoldersViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val libraryModule = module {
    single<FolderRepository> { OfflineFolderRepository(get()) }
    single {
        LibraryUseCases(
            folderRepository = get(),
            idGenerator = get(),
            clockProvider = get(),
        )
    }
    viewModel {
        FoldersViewModel(
            folderRepository = get(),
            workspaceRepository = get(),
            libraryUseCases = get(),
        )
    }
}
