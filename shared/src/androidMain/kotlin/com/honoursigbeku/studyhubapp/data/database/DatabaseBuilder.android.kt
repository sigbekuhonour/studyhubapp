package com.honoursigbeku.studyhubapp.data.database

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase

actual class DatabaseFactory(private val context: Context) {
    actual fun createBuilder(): RoomDatabase.Builder<StudyHubDatabase> {
        val applicationContext = context.applicationContext
        val databaseFile = applicationContext.getDatabasePath(STUDY_HUB_DATABASE_NAME)
        return Room.databaseBuilder<StudyHubDatabase>(
            context = applicationContext,
            name = databaseFile.absolutePath
        )
    }
}
