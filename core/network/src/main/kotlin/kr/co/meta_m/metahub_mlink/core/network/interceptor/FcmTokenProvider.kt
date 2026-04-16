package kr.co.meta_m.metahub_mlink.core.network.interceptor

interface FcmTokenProvider {
    suspend fun getFcmToken(): String
}