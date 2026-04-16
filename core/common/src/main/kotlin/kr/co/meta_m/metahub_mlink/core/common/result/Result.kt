package kr.co.meta_m.metahub_mlink.core.common.result

import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse

sealed interface Result<out T> {
    data class Success<T>(
        val data: T
    ) : Result<T>

    data class Failure(
        val errorMessage: String,
        val code: String
    ) : Result<Nothing>

    object Loading : Result<Nothing>

    object Empty : Result<Nothing>
}

suspend fun <T> Result<T>.onSuccess(action: suspend (T) -> Unit): Result<T> =
    apply {
        if (this is Result.Success) {
            action(data)
        }
    }

suspend fun Result<*>.onFailure(action: suspend (errorMessage: String, code: String) -> Unit): Result<*> =
    apply {
        if (this is Result.Failure) {
            action(errorMessage, code)
        }
    }

suspend fun Result<*>.onEmpty(action: suspend () -> Unit): Result<*> =
    apply {
        if (this is Result.Empty) {
            action()
        }
    }

suspend fun <T : Any, R> ApiResponse<T>.toResultModel(transform: suspend (T) -> R?): Result<R> =
    when (this) {
        is ApiResponse.Success -> {
            val transformedResult = runCatching { transform(data) }.getOrNull()
            if (transformedResult != null) {
                Result.Success(transformedResult)
            } else {
                Result.Failure("Transformation resulted in null", "-1")
            }
        }

        is ApiResponse.Error -> Result.Failure(message ?: "Error", code)
        is ApiResponse.Exception -> Result.Failure("Api Exception: ${e.message}", "-1")
    }