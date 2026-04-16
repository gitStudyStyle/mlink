package kr.co.meta_m.metahub_mlink.core.network.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kr.co.meta_m.metahub_mlink.core.network.datasource.CallHistoryNetworkDataSource
import kr.co.meta_m.metahub_mlink.core.network.datasource.CallHistoryNetworkDataSourceImpl
import kr.co.meta_m.metahub_mlink.core.network.datasource.CallProcessNetworkDataSource
import kr.co.meta_m.metahub_mlink.core.network.datasource.CallProcessNetworkDataSourceImpl
import kr.co.meta_m.metahub_mlink.core.network.datasource.CustomerNetworkDataSource
import kr.co.meta_m.metahub_mlink.core.network.datasource.CustomerNetworkDataSourceImpl
import kr.co.meta_m.metahub_mlink.core.network.datasource.FileNetworkDataSource
import kr.co.meta_m.metahub_mlink.core.network.datasource.FileNetworkDataSourceImpl
import kr.co.meta_m.metahub_mlink.core.network.datasource.LoginNetworkDataSource
import kr.co.meta_m.metahub_mlink.core.network.datasource.LoginNetworkDataSourceImpl
import kr.co.meta_m.metahub_mlink.core.network.datasource.MessageNetworkDataSource
import kr.co.meta_m.metahub_mlink.core.network.datasource.MessageNetworkDataSourceImpl
import kr.co.meta_m.metahub_mlink.core.network.datasource.RecordingsNetworkDataSource
import kr.co.meta_m.metahub_mlink.core.network.datasource.RecordingsNetworkDataSourceImpl
import kr.co.meta_m.metahub_mlink.core.network.service.CallHistoryApiService
import kr.co.meta_m.metahub_mlink.core.network.service.CallProcessApiService
import kr.co.meta_m.metahub_mlink.core.network.service.CustomerApiService
import kr.co.meta_m.metahub_mlink.core.network.service.FileApiService
import kr.co.meta_m.metahub_mlink.core.network.service.LoginApiService
import kr.co.meta_m.metahub_mlink.core.network.service.MessageApiService
import kr.co.meta_m.metahub_mlink.core.network.service.RecordingsApiService
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.AppConfigPreferenceDataSource
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.LoginPreferenceDataSource
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DataSourceModule {
    @Provides
    @Singleton
    fun providesLoginDataSource(loginApiService: LoginApiService): LoginNetworkDataSource =
        LoginNetworkDataSourceImpl(loginApiService)

    @Provides
    @Singleton
    fun providesCustomerDataSource(customerApiService: CustomerApiService): CustomerNetworkDataSource =
        CustomerNetworkDataSourceImpl(customerApiService)

    @Provides
    @Singleton
    fun providesCallHistoryDataSource(callHistoryApiService: CallHistoryApiService): CallHistoryNetworkDataSource =
        CallHistoryNetworkDataSourceImpl(callHistoryApiService)

    @Provides
    @Singleton
    fun providesMessageDataSource(messageApiService: MessageApiService): MessageNetworkDataSource =
        MessageNetworkDataSourceImpl(messageApiService)

    @Provides
    @Singleton
    fun providesFileDataSource(
        @ApplicationContext context: Context,
        fileApiService: FileApiService,
        appConfigPreferenceDataSource: AppConfigPreferenceDataSource
    ): FileNetworkDataSource = FileNetworkDataSourceImpl(context, fileApiService, appConfigPreferenceDataSource)

    @Provides
    @Singleton
    fun providesCallProcessNetworkDataSource(
        @ApplicationContext context: Context,
        callProcessApiService: CallProcessApiService,
        loginPreferenceDataSource: LoginPreferenceDataSource
    ): CallProcessNetworkDataSource = CallProcessNetworkDataSourceImpl(context, callProcessApiService, loginPreferenceDataSource)

    @Provides
    @Singleton
    fun providesRecordingsNetworkDataSource(
        recordingsApiService: RecordingsApiService
    ): RecordingsNetworkDataSource = RecordingsNetworkDataSourceImpl(recordingsApiService)
}