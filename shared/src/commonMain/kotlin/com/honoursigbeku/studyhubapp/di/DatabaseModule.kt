package com.honoursigbeku.studyhubapp.di

import com.honoursigbeku.studyhubapp.data.database.StudyHubDatabase
import com.honoursigbeku.studyhubapp.data.database.createStudyHubDatabase
import com.honoursigbeku.studyhubapp.domain.common.ClockProvider
import com.honoursigbeku.studyhubapp.domain.common.IdGenerator
import com.honoursigbeku.studyhubapp.domain.common.SystemClockProvider
import com.honoursigbeku.studyhubapp.domain.common.UuidIdGenerator
import org.koin.core.module.Module
import org.koin.dsl.module

expect val platformDatabaseModule: Module

val databaseModule = module {
    single<StudyHubDatabase> { createStudyHubDatabase(get()) }
    single { get<StudyHubDatabase>().workspaceSettingsDao() }
    single { get<StudyHubDatabase>().folderDao() }
    single { get<StudyHubDatabase>().noteDao() }
    single { get<StudyHubDatabase>().flashcardDao() }
    single<IdGenerator> { UuidIdGenerator() }
    single<ClockProvider> { SystemClockProvider() }
}
