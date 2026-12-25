package com.honoursigbeku.studyhubapp

import com.honoursigbeku.studyhubapp.domain.common.DomainError
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun storageErrorPreservesMessage() {
        val error = DomainError.StorageError("disk full")
        assertEquals("disk full", error.message)
    }
}
