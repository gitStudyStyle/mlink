package kr.co.meta_m.metahub_mlink.core.network.interceptor

/**
 * FCM 토큰을 삭제하기 위한 인터페이스
 * RequestInterceptor에서 토큰 만료 시 FCM 토큰을 클리어하기 위해 사용
 */
interface FcmTokenCleaner {
    suspend fun clearFcmToken()
}
