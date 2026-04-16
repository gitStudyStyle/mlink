package kr.co.meta_m.metahub_mlink.core.network.api_call_adapter

import android.content.Context
import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import retrofit2.Call
import retrofit2.CallAdapter
import retrofit2.Retrofit
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type

internal class ApiResponseCallAdapterFactory private constructor(
    private val context: Context
) : CallAdapter.Factory() {
    override fun get(
        returnType: Type,
        annotations: Array<out Annotation?>,
        retrofit: Retrofit
    ): CallAdapter<*, *>? {
        if (getRawType(returnType) != Call::class.java) {
            return null
        }

        if (returnType !is ParameterizedType) {
            return null
        }
        val callType = getParameterUpperBound(0, returnType)

        if (getRawType(callType) != ApiResponse::class.java) {
            return null
        }

        if (callType !is ParameterizedType) {
            return null
        }
        val resultType = getParameterUpperBound(0, callType)
        return ApiResponseCallAdapter(resultType, context)
    }

    companion object {
        fun create(context: Context): ApiResponseCallAdapterFactory = ApiResponseCallAdapterFactory(context)
    }
}