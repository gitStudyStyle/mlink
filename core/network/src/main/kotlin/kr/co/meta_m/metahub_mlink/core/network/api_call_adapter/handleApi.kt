package kr.co.meta_m.metahub_mlink.core.network.api_call_adapter

import android.content.Context
import kotlinx.coroutines.runBlocking
import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import kr.co.meta_m.metahub_mlink.core.common.util.FileLogger
import kr.co.meta_m.metahub_mlink.core.network.model.response.BaseResponse
import retrofit2.HttpException
import retrofit2.Response

private const val RESPONSE_CODE_SUCCESS = "OK"

internal fun <T : Any> handleApi(context: Context, execute: () -> Response<T>): ApiResponse<T> =
    try {
        val response = execute()
        val body = response.body()
        if (response.isSuccessful && body != null) {
            when (body) {
                is BaseResponse<*> -> {
                    if (body.code == RESPONSE_CODE_SUCCESS) {
                        ApiResponse.Success(body as T)
                    } else {
                        ApiResponse.Error(code = body.code, message = body.message)
                    }
                }

                else -> {
                    ApiResponse.Success(body as T)
                }
            }
        } else {
            runBlocking {
                FileLogger.logToFile(context, "handleApi - response not Successful or body is null")
            }
            ApiResponse.Error(code = response.code().toString(), message = response.message())
        }
    } catch (e: HttpException) {
        runBlocking {
            FileLogger.logToFile(context, "handleApi - Error HttpException code : ${e.code()} message : ${e.message}")
        }
        ApiResponse.Error(code = e.code().toString(), message = e.message())
    } catch (e: Throwable) {
        runBlocking {
            FileLogger.logToFile(context, "handleApi - Exception message : ${e.message}")
        }
        ApiResponse.Exception(e)
    }