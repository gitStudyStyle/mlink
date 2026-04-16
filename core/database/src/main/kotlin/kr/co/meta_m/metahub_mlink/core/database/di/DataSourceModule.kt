package kr.co.meta_m.metahub_mlink.core.database.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kr.co.meta_m.metahub_mlink.core.database.datasource.PendingUploadLocalDataSource
import kr.co.meta_m.metahub_mlink.core.database.datasource.PendingUploadLocalDataSourceImpl

@Module
@InstallIn(SingletonComponent::class)
abstract class DataSourceModule {
    @Binds
    abstract fun bindPendingUploadLocalDataSource(impl: PendingUploadLocalDataSourceImpl): PendingUploadLocalDataSource
}