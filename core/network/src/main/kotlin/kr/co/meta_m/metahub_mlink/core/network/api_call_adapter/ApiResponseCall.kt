package kr.co.meta_m.metahub_mlink.core.network.api_call_adapter

import android.content.Context
import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import okhttp3.Request
import okio.Timeout
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

internal class ApiResponseCall<T : Any>(
    private val call: Call<T>,
    private val context: Context
) : Call<ApiResponse<T>> {
    override fun enqueue(callback: Callback<ApiResponse<T>>) {
        call.enqueue(
            object : Callback<T> {
                override fun onResponse(
                    call: Call<T>,
                    response: Response<T>
                ) {
                    val apiResponse = handleApi(context) { response }
                    callback.onResponse(this@ApiResponseCall, Response.success(apiResponse))
                }

                override fun onFailure(
                    call: Call<T>,
                    t: Throwable
                ) {
                    val apiResponse = ApiResponse.Exception<T>(t)
                    callback.onResponse(this@ApiResponseCall, Response.success(apiResponse))
                }
            }
        )
    }

    override fun execute(): Response<ApiResponse<T>> = throw NotImplementedError()

    override fun clone(): Call<ApiResponse<T>> = ApiResponseCall(call.clone(), context)

    override fun request(): Request = call.request()

    override fun timeout(): Timeout = call.timeout()

    override fun isExecuted(): Boolean = call.isExecuted

    override fun isCanceled(): Boolean = call.isCanceled

    override fun cancel() {
        call.cancel()
    }
}