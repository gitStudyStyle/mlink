package kr.co.meta_m.metahub_mlink.core.common.network

sealed interface ApiResponse<T : Any> {
    data class Success<T : Any>(
        val data: T
    ) : ApiResponse<T>

    data class Error<T : Any>(
        val code: String,
        val message: String?
    ) : ApiResponse<T>

    data class Exception<T : Any>(
        val e: Throwable
    ) : ApiResponse<T>
}

suspend fun <T : Any> ApiResponse<T>.onSuccess(action: suspend (T) -> Unit): ApiResponse<T> =
    apply {
        if (this is ApiResponse.Success<T>) {
            action(data)
        }
    }

suspend fun <T : Any> ApiResponse<T>.onError(action: suspend (code: String, message: String?) -> Unit): ApiResponse<T> =
    apply {
        if (this is ApiResponse.Error<T>) {
            action(code, message)
        }
    }

suspend fun <T : Any> ApiResponse<T>.onException(action: suspend (e: Throwable) -> Unit): ApiResponse<T> =
    apply {
        if (this is ApiResponse.Exception<T>) {
            action(e)
        }
    }