package com.honoursigbeku.studyhubapp.domain.fakes

import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.common.DomainResult

class StorageFailureSwitch {
    var failure: DomainError.StorageError? = null

    fun <T> runWrite(write: () -> T): DomainResult<T> {
        val currentFailure = failure
        return if (currentFailure == null) DomainResult.Success(write()) else DomainResult.Failure(currentFailure)
    }
}
