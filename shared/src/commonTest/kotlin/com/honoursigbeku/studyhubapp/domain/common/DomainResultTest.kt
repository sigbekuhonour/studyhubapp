package com.honoursigbeku.studyhubapp.domain.common

import com.honoursigbeku.studyhubapp.domain.fakes.SequentialIdGenerator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

class DomainResultTest {

    private val storageError = DomainError.StorageError("disk full")

    @Test
    fun mapTransformsSuccessValue() {
        assertEquals(DomainResult.Success(4), DomainResult.Success(2).map { it * 2 })
    }

    @Test
    fun mapKeepsFailureUnchanged() {
        val failure: DomainResult<Int> = DomainResult.Failure(storageError)
        assertEquals(failure, failure.map { it * 2 })
    }

    @Test
    fun flatMapChainsSuccessIntoNextResult() {
        assertEquals(DomainResult.Success("2"), DomainResult.Success(2).flatMap { DomainResult.Success(it.toString()) })
    }

    @Test
    fun getOrNullReturnsValueForSuccess() {
        assertEquals(7, DomainResult.Success(7).getOrNull())
    }

    @Test
    fun getOrNullReturnsNullForFailure() {
        assertNull(DomainResult.Failure(storageError).getOrNull())
    }

    @Test
    fun errorOrNullReturnsErrorForFailure() {
        assertEquals(storageError, DomainResult.Failure(storageError).errorOrNull())
    }

    @Test
    fun errorOrNullReturnsNullForSuccess() {
        assertNull(DomainResult.Success(1).errorOrNull())
    }

    @Test
    fun failIfNullTurnsMissingValueIntoGivenError() {
        val missing: DomainResult<String?> = DomainResult.Success(null)
        assertEquals(
            DomainResult.Failure(DomainError.RuleViolation.NoteNotFound),
            missing.failIfNull(DomainError.RuleViolation.NoteNotFound),
        )
    }

    @Test
    fun allOrFirstFailureCollectsAllSuccessValues() {
        val results = listOf(DomainResult.Success(1), DomainResult.Success(2))
        assertEquals(DomainResult.Success(listOf(1, 2)), results.allOrFirstFailure())
    }

    @Test
    fun allOrFirstFailureReturnsFirstFailure() {
        val results = listOf(
            DomainResult.Success(1),
            DomainResult.Failure(DomainError.ValidationError.BlankFolderName),
            DomainResult.Failure(storageError),
        )
        assertEquals(DomainResult.Failure(DomainError.ValidationError.BlankFolderName), results.allOrFirstFailure())
    }
}

class IdGeneratorTest {

    @Test
    fun uuidIdGeneratorProducesDistinctIds() {
        val generator = UuidIdGenerator()
        assertNotEquals(generator.generate(), generator.generate())
    }

    @Test
    fun uuidIdGeneratorProducesCanonicalUuidLength() {
        assertEquals(36, UuidIdGenerator().generate().length)
    }

    @Test
    fun sequentialIdGeneratorIsDeterministic() {
        val generator = SequentialIdGenerator(prefix = "note")
        assertEquals(listOf("note-1", "note-2"), listOf(generator.generate(), generator.generate()))
    }
}
