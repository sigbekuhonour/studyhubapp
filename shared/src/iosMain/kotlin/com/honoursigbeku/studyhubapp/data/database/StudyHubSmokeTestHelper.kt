package com.honoursigbeku.studyhubapp.data.database

class StudyHubSmokeTestHelper {
    suspend fun runSmokeTest(): String {
        val database = createStudyHubDatabase(DatabaseFactory())
        return try {
            SmokeTestRunner(database.smokeTestDao()).run()
        } finally {
            database.close()
        }
    }
}
