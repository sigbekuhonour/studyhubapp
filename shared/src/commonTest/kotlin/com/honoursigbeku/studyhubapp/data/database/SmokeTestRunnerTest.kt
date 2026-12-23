package com.honoursigbeku.studyhubapp.data.database

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SmokeTestRunnerTest {

    @Test
    fun runInsertsAndReadsBackSmokeTestRow() = runTest {
        val fakeDao = InMemorySmokeTestDao()
        val runner = SmokeTestRunner(fakeDao)

        val result = runner.run(
            id = "test-id",
            message = "Offline verification passed"
        )

        val stored = fakeDao.getById("test-id")
        assertNotNull(stored)
        assertEquals("Offline verification passed", stored.message)
        assertTrue(result.contains("Offline verification passed"))
        assertTrue(result.contains("test-id"))
    }

    @Test
    fun observeAllReturnsInsertedEntitiesOrderedByTimestampDescending() = runTest {
        val fakeDao = InMemorySmokeTestDao()
        fakeDao.upsert(SmokeTestEntity(id = "first", message = "First", createdAtEpochMillis = 100L))
        fakeDao.upsert(SmokeTestEntity(id = "second", message = "Second", createdAtEpochMillis = 200L))

        val observed = fakeDao.observeAll().first()

        assertEquals(listOf("second", "first"), observed.map { it.id })
    }

    private class InMemorySmokeTestDao : SmokeTestDao {
        private val rows = MutableStateFlow<Map<String, SmokeTestEntity>>(emptyMap())

        override suspend fun upsert(entity: SmokeTestEntity) {
            rows.value = rows.value + (entity.id to entity)
        }

        override suspend fun getById(id: String): SmokeTestEntity? = rows.value[id]

        override fun observeAll(): Flow<List<SmokeTestEntity>> =
            rows.map { map -> map.values.sortedByDescending { it.createdAtEpochMillis } }
    }
}
