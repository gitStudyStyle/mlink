package kr.co.meta_m.metahub_mlink.core.datastore.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kr.co.meta_m.metahub_mlink.core.datastore.crypto.CryptoManager
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.AppConfigPreferenceDataSource
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.AppConfigPreferenceDataSourceImpl
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.LoginPreferenceDataSource
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.LoginPreferenceDataSourceImpl
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
internal object DataStoreModule {
    private const val MLINK_PREFERENCES = "mlink_pref"

    private val Context.appDataStore: DataStore<Preferences> by preferencesDataStore(
        name = MLINK_PREFERENCES
    )

    @Singleton
    @Provides
    fun provideDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> = context.appDataStore

    @Singleton
    @Provides
    fun provideAppConfigPreferenceDataSource(
        mlinkDataStore: DataStore<Preferences>,
        cryptoManager: CryptoManager
    ): AppConfigPreferenceDataSource = AppConfigPreferenceDataSourceImpl(mlinkDataStore, cryptoManager)

    @Singleton
    @Provides
    fun provideLoginPreferenceDataSource(
        mlinkDataStore: DataStore<Preferences>,
        cryptoManager: CryptoManager
    ): LoginPreferenceDataSource = LoginPreferenceDataSourceImpl(mlinkDataStore, cryptoManager)
}