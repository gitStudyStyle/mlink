package kr.co.meta_m.metahub_mlink.core.network.api_call_adapter

import android.content.Context
import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import retrofit2.Call
import retrofit2.CallAdapter
import java.lang.reflect.Type

internal class ApiResponseCallAdapter(
    private val responseType: Type,
    private val context: Context
) : CallAdapter<Type, Call<ApiResponse<Type>>> {
    override fun responseType(): Type = responseType

    override fun adapt(call: Call<Type>): Call<ApiResponse<Type>> = ApiResponseCall(call, context)
}