package kr.co.meta_m.metahub_mlink.core.network.interceptor

interface LoginIdProvider {
    suspend fun getLoginId(): String
}