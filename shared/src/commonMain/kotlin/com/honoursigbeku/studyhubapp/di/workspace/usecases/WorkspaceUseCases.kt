package com.honoursigbeku.studyhubapp.di.workspace.usecases

import com.honoursigbeku.studyhubapp.domain.common.ClockProvider
import com.honoursigbeku.studyhubapp.domain.common.IdGenerator
import com.honoursigbeku.studyhubapp.domain.workspace.CompleteOnboardingUseCase
import com.honoursigbeku.studyhubapp.domain.workspace.WorkspaceRepository

class WorkspaceUseCases(
    workspaceRepository: WorkspaceRepository,
    idGenerator: IdGenerator,
    clockProvider: ClockProvider,
) {
    val completeOnboarding: CompleteOnboardingUseCase = CompleteOnboardingUseCase(
        workspaceRepository = workspaceRepository,
        idGenerator = idGenerator,
        clockProvider = clockProvider,
    )
}
