package com.honoursigbeku.studyhubapp.data.database

import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

actual class DatabaseFactory {
    actual fun createBuilder(): RoomDatabase.Builder<StudyHubDatabase> {
        val databaseFilePath = documentDirectory() + "/$STUDY_HUB_DATABASE_NAME"
        return Room.databaseBuilder<StudyHubDatabase>(
            name = databaseFilePath
        )
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun documentDirectory(): String {
        val documentDirectoryUrl = NSFileManager.defaultManager.URLForDirectory(
            directory = NSDocumentDirectory,
            inDomain = NSUserDomainMask,
            appropriateForURL = null,
            create = false,
            error = null
        )
        return requireNotNull(documentDirectoryUrl?.path)
    }
}
