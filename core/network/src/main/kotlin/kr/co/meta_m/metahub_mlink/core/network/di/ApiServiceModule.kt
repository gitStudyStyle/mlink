package kr.co.meta_m.metahub_mlink.core.network.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kr.co.meta_m.metahub_mlink.core.network.service.CallHistoryApiService
import kr.co.meta_m.metahub_mlink.core.network.service.CallProcessApiService
import kr.co.meta_m.metahub_mlink.core.network.service.CustomerApiService
import kr.co.meta_m.metahub_mlink.core.network.service.FileApiService
import kr.co.meta_m.metahub_mlink.core.network.service.LoginApiService
import kr.co.meta_m.metahub_mlink.core.network.service.MessageApiService
import kr.co.meta_m.metahub_mlink.core.network.service.RecordingsApiService
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object ApiServiceModule {
    @Provides
    @Singleton
    fun providesLoginApiService(retrofit: Retrofit.Builder): LoginApiService =
        retrofit
            .build()
            .create(LoginApiService::class.java)

    @Provides
    @Singleton
    fun providesCustomerApiService(retrofit: Retrofit.Builder): CustomerApiService =
        retrofit
            .build()
            .create(CustomerApiService::class.java)

    @Provides
    @Singleton
    fun providesCallHistoryApiService(retrofit: Retrofit.Builder): CallHistoryApiService =
        retrofit
            .build()
            .create(CallHistoryApiService::class.java)

    @Provides
    @Singleton
    fun providesMessageApiService(retrofit: Retrofit.Builder): MessageApiService =
        retrofit
            .build()
            .create(MessageApiService::class.java)

    @Provides
    @Singleton
    fun providesFileApiService(retrofit: Retrofit.Builder): FileApiService =
        retrofit
            .build()
            .create(FileApiService::class.java)

    @Provides
    @Singleton
    fun providesCallProcessApiService(retrofit: Retrofit.Builder): CallProcessApiService =
        retrofit
            .build()
            .create(CallProcessApiService::class.java)

    @Provides
    @Singleton
    fun providesRecordingsApiService(retrofit: Retrofit.Builder): RecordingsApiService =
        retrofit
            .build()
            .create(RecordingsApiService::class.java)
}