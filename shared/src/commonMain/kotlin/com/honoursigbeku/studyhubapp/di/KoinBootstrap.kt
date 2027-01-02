package com.honoursigbeku.studyhubapp.di

import com.honoursigbeku.studyhubapp.di.flashcard.flashcardModule
import com.honoursigbeku.studyhubapp.di.library.libraryModule
import com.honoursigbeku.studyhubapp.di.note.noteModule
import com.honoursigbeku.studyhubapp.di.workspace.workspaceModule
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration
import org.koin.mp.KoinPlatformTools

fun featureModules(): List<Module> = listOf(
    workspaceModule,
    libraryModule,
    noteModule,
    flashcardModule,
)

fun studyHubModules(): List<Module> = listOf(
    platformDatabaseModule,
    databaseModule,
) + featureModules()

fun initKoin(appDeclaration: KoinAppDeclaration = {}): KoinApplication? {
    if (KoinPlatformTools.defaultContext().getOrNull() != null) {
        return null
    }
    return startKoin {
        appDeclaration()
        modules(studyHubModules())
    }
}
