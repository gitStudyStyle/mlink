package kr.co.meta_m.metahub_mlink.core.data.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kr.co.meta_m.metahub_mlink.core.data.util.firstOrEmpty
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.AppConfigPreferenceDataSource
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.LoginPreferenceDataSource
import kr.co.meta_m.metahub_mlink.core.network.interceptor.FcmTokenCleaner
import kr.co.meta_m.metahub_mlink.core.network.interceptor.FcmTokenProvider
import kr.co.meta_m.metahub_mlink.core.network.interceptor.LoginIdProvider
import kr.co.meta_m.metahub_mlink.core.network.interceptor.ProjCdProvider
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
internal object NetworkHeaderModule {
    @Provides
    @Singleton
    fun provideLoginIdProvider(loginPreferenceDataSource: LoginPreferenceDataSource): LoginIdProvider =
        object : LoginIdProvider {
            override suspend fun getLoginId(): String {
                val fullLoginId = loginPreferenceDataSource.getLoginId().firstOrEmpty()
                // @projCd 부분을 제거하여 순수 userId만 반환
                return fullLoginId.split("@", limit = 2).first()
            }
        }

    @Provides
    @Singleton
    fun provideFcmTokenProvider(appConfigPreferenceDataSource: AppConfigPreferenceDataSource): FcmTokenProvider =
        object : FcmTokenProvider {
            override suspend fun getFcmToken(): String = appConfigPreferenceDataSource.getFCMToken().firstOrEmpty()
        }

    @Provides
    @Singleton
    fun provideFcmTokenCleaner(appConfigPreferenceDataSource: AppConfigPreferenceDataSource): FcmTokenCleaner =
        object : FcmTokenCleaner {
            override suspend fun clearFcmToken() {
                appConfigPreferenceDataSource.saveFCMToken("")
            }
        }

    @Provides
    @Singleton
    fun provideProjCdProvider(loginPreferenceDataSource: LoginPreferenceDataSource): ProjCdProvider =
        object : ProjCdProvider {
            override suspend fun getProjCd(): String = loginPreferenceDataSource.getProjCd().firstOrEmpty()
        }
}