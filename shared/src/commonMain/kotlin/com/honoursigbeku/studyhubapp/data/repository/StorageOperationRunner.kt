package com.honoursigbeku.studyhubapp.data.repository

import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import kotlinx.coroutines.CancellationException

internal suspend inline fun <T> runStorageOperation(
    operation: () -> DomainResult<T>,
): DomainResult<T> = try {
    operation()
} catch (cancellationException: CancellationException) {
    throw cancellationException
} catch (exception: Exception) {
    DomainResult.Failure(
        DomainError.StorageError(
            message = exception.message ?: exception::class.simpleName ?: "Unknown database error",
        ),
    )
}

internal fun <T> unwrapOrThrowStorageException(result: DomainResult<T>): T = when (result) {
    is DomainResult.Success -> result.value
    is DomainResult.Failure -> {
        val message = when (val error = result.error) {
            is DomainError.StorageError -> error.message
            else -> error.toString()
        }
        throw IllegalStateException(message)
    }
}
