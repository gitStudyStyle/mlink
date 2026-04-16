package kr.co.meta_m.metahub_mlink.core.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kr.co.meta_m.metahub_mlink.core.data.datasource.RecordingsLocalDataSource
import kr.co.meta_m.metahub_mlink.core.data.datasource.RecordingsLocalDataSourceImpl
import kr.co.meta_m.metahub_mlink.core.data.repository.CallHistoryRepository
import kr.co.meta_m.metahub_mlink.core.data.repository.CallHistoryRepositoryImpl
import kr.co.meta_m.metahub_mlink.core.data.repository.CallProcessRepository
import kr.co.meta_m.metahub_mlink.core.data.repository.CallProcessRepositoryImpl
import kr.co.meta_m.metahub_mlink.core.data.repository.ConsultationsRepository
import kr.co.meta_m.metahub_mlink.core.data.repository.ConsultationsRepositoryImpl
import kr.co.meta_m.metahub_mlink.core.data.repository.CustomerRepository
import kr.co.meta_m.metahub_mlink.core.data.repository.CustomerRepositoryImpl
import kr.co.meta_m.metahub_mlink.core.data.repository.FileRepository
import kr.co.meta_m.metahub_mlink.core.data.repository.FileRepositoryImpl
import kr.co.meta_m.metahub_mlink.core.data.repository.HomeRepository
import kr.co.meta_m.metahub_mlink.core.data.repository.HomeRepositoryImpl
import kr.co.meta_m.metahub_mlink.core.data.repository.LoginRepository
import kr.co.meta_m.metahub_mlink.core.data.repository.LoginRepositoryImpl
import kr.co.meta_m.metahub_mlink.core.data.repository.MainRepository
import kr.co.meta_m.metahub_mlink.core.data.repository.MainRepositoryImpl
import kr.co.meta_m.metahub_mlink.core.data.repository.MessagesRepository
import kr.co.meta_m.metahub_mlink.core.data.repository.MessagesRepositoryImpl
import kr.co.meta_m.metahub_mlink.core.data.repository.PendingUploadRepository
import kr.co.meta_m.metahub_mlink.core.data.repository.PendingUploadRepositoryImpl
import kr.co.meta_m.metahub_mlink.core.data.repository.PermissionRepository
import kr.co.meta_m.metahub_mlink.core.data.repository.PermissionRepositoryImpl
import kr.co.meta_m.metahub_mlink.core.data.repository.RecordingsRepository
import kr.co.meta_m.metahub_mlink.core.data.repository.RecordingsRepositoryImpl
import kr.co.meta_m.metahub_mlink.core.data.repository.SettingsRepository
import kr.co.meta_m.metahub_mlink.core.data.repository.SettingsRepositoryImpl
import kr.co.meta_m.metahub_mlink.core.data.repository.SplashRepository
import kr.co.meta_m.metahub_mlink.core.data.repository.SplashRepositoryImpl
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
internal interface DataModule {
    @Singleton
    @Binds
    fun bindPermissionRepository(permissionRepository: PermissionRepositoryImpl): PermissionRepository

    @Singleton
    @Binds
    fun bindSplashRepository(splashRepository: SplashRepositoryImpl): SplashRepository

    @Singleton
    @Binds
    fun bindLoginRepository(loginRepository: LoginRepositoryImpl): LoginRepository

    @Singleton
    @Binds
    fun bindMainRepository(mainRepository: MainRepositoryImpl): MainRepository

    @Singleton
    @Binds
    fun bindHomeRepository(homeRepository: HomeRepositoryImpl): HomeRepository

    @Singleton
    @Binds
    fun bindSettingRepository(settingRepository: SettingsRepositoryImpl): SettingsRepository

    @Singleton
    @Binds
    fun bindRecordingsRepository(recordingsRepository: RecordingsRepositoryImpl): RecordingsRepository

    @Singleton
    @Binds
    fun bindMessagesRepository(messagesRepository: MessagesRepositoryImpl): MessagesRepository

    @Singleton
    @Binds
    fun bindCustomerRepository(customerRepository: CustomerRepositoryImpl): CustomerRepository

    @Singleton
    @Binds
    fun bindCallHistoryRepository(callHistoryRepository: CallHistoryRepositoryImpl): CallHistoryRepository

    @Singleton
    @Binds
    fun bindConsultationsRepository(consultationsRepository: ConsultationsRepositoryImpl): ConsultationsRepository

    @Singleton
    @Binds
    fun bindFileRepository(fileRepository: FileRepositoryImpl): FileRepository

    @Singleton
    @Binds
    fun bindCallProcessRepository(callProcessRepository: CallProcessRepositoryImpl): CallProcessRepository

    @Singleton
    @Binds
    fun bindPendingUploadRepository(pendingUploadRepository: PendingUploadRepositoryImpl): PendingUploadRepository

    @Binds
    fun bindRecordingsLocalDataSource(
        recordingsLocalDataSourceImpl: RecordingsLocalDataSourceImpl
    ): RecordingsLocalDataSource
}