package com.honoursigbeku.studyhubapp.di.workspace

import com.honoursigbeku.studyhubapp.data.repository.OfflineWorkspaceRepository
import com.honoursigbeku.studyhubapp.di.workspace.usecases.WorkspaceUseCases
import com.honoursigbeku.studyhubapp.domain.workspace.WorkspaceRepository
import com.honoursigbeku.studyhubapp.presentation.app.AppEntryViewModel
import com.honoursigbeku.studyhubapp.presentation.onboarding.OnboardingViewModel
import com.honoursigbeku.studyhubapp.presentation.onboarding.StarterFolderNames
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val workspaceModule = module {
    single<WorkspaceRepository> { OfflineWorkspaceRepository(get()) }
    single {
        WorkspaceUseCases(
            workspaceRepository = get(),
            idGenerator = get(),
            clockProvider = get(),
        )
    }
    viewModel { AppEntryViewModel(workspaceRepository = get()) }
    viewModel {
        OnboardingViewModel(
            completeOnboardingUseCase = get<WorkspaceUseCases>().completeOnboarding,
            starterFolderNames = StarterFolderNames.defaults,
        )
    }
}
