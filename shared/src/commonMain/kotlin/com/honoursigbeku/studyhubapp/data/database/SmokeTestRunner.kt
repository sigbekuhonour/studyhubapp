package com.honoursigbeku.studyhubapp.data.database

import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class SmokeTestRunner(private val smokeTestDao: SmokeTestDao) {
    @OptIn(ExperimentalTime::class)
    suspend fun run(
        id: String = DEFAULT_SMOKE_TEST_ID,
        message: String = DEFAULT_SMOKE_TEST_MESSAGE
    ): String {
        val entity = SmokeTestEntity(
            id = id,
            message = message,
            createdAtEpochMillis = Clock.System.now().toEpochMilliseconds()
        )
        smokeTestDao.upsert(entity)
        val stored = smokeTestDao.getById(id)
            ?: throw IllegalStateException("Smoke test row not found for id=$id")
        return "Room KMP OK: ${stored.message} (id=${stored.id})"
    }

    companion object {
        const val DEFAULT_SMOKE_TEST_ID = "day1-smoke-test"
        const val DEFAULT_SMOKE_TEST_MESSAGE = "StudyHub offline database ready"
    }
}
