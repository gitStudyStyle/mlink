package kr.co.meta_m.metahub_mlink.core.network.interceptor

import android.content.Context
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kr.co.meta_m.metahub_mlink.core.common.util.FileLogger
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okio.Buffer
import java.util.concurrent.atomic.AtomicBoolean

internal class RequestInterceptor(
    private val json: Json,
    private val context: Context,
    private val loginIdProvider: LoginIdProvider,
    private val fcmTokenProvider: FcmTokenProvider,
    private val fcmTokenCleaner: FcmTokenCleaner,
    private val projCdProvider: ProjCdProvider
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val url = original.url.encodedPath

        logRequestParameters(original)

        if (url.endsWith(LOGIN_API_PATH)) {
            return chain.proceed(original)
        }

        val loginId = runBlocking { loginIdProvider.getLoginId() }
        val fcmToken = runBlocking { fcmTokenProvider.getFcmToken() }
        val projCd = runBlocking { projCdProvider.getProjCd() }

        val headerValue =
            if (loginId.isNotBlank() && fcmToken.isNotBlank()) {
                "$projCd||$loginId||$fcmToken"
            } else {
                null
            }

        val request =
            if (headerValue != null) {
                original
                    .newBuilder()
                    .header(FCM_TOKEN_HEADER_KEY, headerValue)
                    .build()
            } else {
                original
            }

        return chain.proceed(request)
    }

    private fun logRequestParameters(request: Request) {
        val logMessage = buildString {
            append("[RequestInterceptor] Request Parameters\n")
            append("URL: ${request.url}\n")
            append("Method: ${request.method}\n")
            
            // Query Parameters
            val query = request.url.query
            if (!query.isNullOrEmpty()) {
                append("Query: $query\n")
            }
            
            // Request Body 내용 읽기
            val requestBody = request.body
            if (requestBody != null) {
                try {
                    val buffer = Buffer()
                    requestBody.writeTo(buffer)
                    val bodyString = buffer.readUtf8()
                    append("Body: $bodyString")
                } catch (e: Exception) {
                    append("Body: (읽기 실패: ${e.message})")
                }
            }
        }
        
//        runBlocking {
//            FileLogger.logToFile(context, logMessage)
//        }
    }


    companion object {
        private const val FCM_TOKEN_HEADER_KEY = "x-fcm-token"
        private const val LOGIN_API_PATH = "/api/v1/user/login"
        private val hasLoggedRequestParams = AtomicBoolean(false)
    }
}