package com.honoursigbeku.studyhubapp.data.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor

@Database(
    entities = [SmokeTestEntity::class],
    version = 1,
    exportSchema = true
)
@ConstructedBy(StudyHubDatabaseConstructor::class)
abstract class StudyHubDatabase : RoomDatabase() {
    abstract fun smokeTestDao(): SmokeTestDao
}

@Suppress("KotlinNoActualForExpect", "NO_ACTUAL_FOR_EXPECT")
expect object StudyHubDatabaseConstructor : RoomDatabaseConstructor<StudyHubDatabase> {
    override fun initialize(): StudyHubDatabase
}
