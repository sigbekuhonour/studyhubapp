package com.honoursigbeku.studyhubapp.presentation.common

import com.honoursigbeku.studyhubapp.domain.common.DomainError
import com.honoursigbeku.studyhubapp.domain.common.DomainResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

internal suspend fun <T> runDomainOperation(operation: suspend () -> DomainResult<T>): DomainResult<T> =
    try {
        operation()
    } catch (cancellationException: CancellationException) {
        throw cancellationException
    } catch (exception: Exception) {
        DomainResult.Failure(exception.toStorageError())
    }

internal fun <T> CoroutineScope.launchDomainOperation(
    operation: suspend () -> DomainResult<T>,
    onFailure: (DomainError) -> Unit,
    onSuccess: (T) -> Unit = {},
): Job = launch {
    when (val result = runDomainOperation(operation)) {
        is DomainResult.Success -> onSuccess(result.value)
        is DomainResult.Failure -> onFailure(result.error)
    }
}

internal fun <T> Flow<T>.reportErrorsTo(onError: (DomainError) -> Unit): Flow<T> = catch { throwable ->
    if (throwable is CancellationException) throw throwable
    onError(throwable.toStorageError())
}

private fun Throwable.toStorageError(): DomainError.StorageError =
    DomainError.StorageError(message = message ?: toString())
