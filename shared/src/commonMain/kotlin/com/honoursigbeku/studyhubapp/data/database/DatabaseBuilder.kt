package com.honoursigbeku.studyhubapp.data.database

import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

const val STUDY_HUB_DATABASE_NAME = "studyhub_local.db"

expect class DatabaseFactory {
    fun createBuilder(): RoomDatabase.Builder<StudyHubDatabase>
}

fun createStudyHubDatabase(factory: DatabaseFactory): StudyHubDatabase {
    return factory.createBuilder()
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}
