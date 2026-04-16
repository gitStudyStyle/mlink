package kr.co.meta_m.metahub_mlink.core.network.di

import android.content.Context
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import dagger.Lazy
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import kr.co.meta_m.metahub_mlink.core.network.BuildConfig
import kr.co.meta_m.metahub_mlink.core.network.api_call_adapter.ApiResponseCallAdapterFactory
import kr.co.meta_m.metahub_mlink.core.network.interceptor.FcmTokenCleaner
import kr.co.meta_m.metahub_mlink.core.network.interceptor.FcmTokenProvider
import kr.co.meta_m.metahub_mlink.core.network.interceptor.LoginIdProvider
import kr.co.meta_m.metahub_mlink.core.network.interceptor.MultipartLoggingInterceptor
import kr.co.meta_m.metahub_mlink.core.network.interceptor.ProjCdProvider
import kr.co.meta_m.metahub_mlink.core.network.interceptor.RequestInterceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import timber.log.Timber
import javax.inject.Singleton
import kotlin.time.Duration.Companion.seconds

@Module
@InstallIn(SingletonComponent::class)
internal object NetworkModule {
    private val TIMEOUT = 30.seconds

    @Provides
    @Singleton
    fun providesNetworkJson(): Json =
        Json {
            ignoreUnknownKeys = true
            explicitNulls = false
            encodeDefaults = true
            coerceInputValues = true
        }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        @ApplicationContext context: Context,
        loginIdProvider: Lazy<LoginIdProvider>,
        fcmTokenProvider: Lazy<FcmTokenProvider>,
        fcmTokenCleaner: Lazy<FcmTokenCleaner>,
        projCdProvider: Lazy<ProjCdProvider>
    ): OkHttpClient {
        val loggingInterceptor =
            HttpLoggingInterceptor(object : HttpLoggingInterceptor.Logger {
                override fun log(message: String) {
                    // multipart 요청은 MultipartLoggingInterceptor에서 처리하므로
                    // 여기서는 multipart 관련 로그를 필터링
                    if (!message.contains("multipart") && !message.contains("Content-Disposition")) {
                        Timber.tag("OkHttp").d(message)
                    }
                }
            }).apply {
                level =
                    if (BuildConfig.DEBUG) {
                        HttpLoggingInterceptor.Level.BODY
                    } else {
                        HttpLoggingInterceptor.Level.NONE
                    }
            }
        
        val networkJson = providesNetworkJson()
        val requestInterceptor = RequestInterceptor(
            networkJson,
            context,
            loginIdProvider.get(),
            fcmTokenProvider.get(),
            fcmTokenCleaner.get(),
            projCdProvider.get()
        )
        val builder = OkHttpClient
            .Builder()
            .connectTimeout(TIMEOUT)
            .readTimeout(TIMEOUT)
            .writeTimeout(TIMEOUT)
            .addInterceptor(requestInterceptor)
        
        if (BuildConfig.DEBUG) {
            val multipartLoggingInterceptor = MultipartLoggingInterceptor()
            builder.addInterceptor(multipartLoggingInterceptor)
        }
        
        return builder
            .addInterceptor(loggingInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofitBuilder(
        @ApplicationContext context: Context,
        networkJson: Json,
        okHttpClient: OkHttpClient
    ): Retrofit.Builder =
        Retrofit
            .Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(
                networkJson.asConverterFactory(
                    "application/json".toMediaType()
                )
            )
            .addCallAdapterFactory(ApiResponseCallAdapterFactory.create(context))
}