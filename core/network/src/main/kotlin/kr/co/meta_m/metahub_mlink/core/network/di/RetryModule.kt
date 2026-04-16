package kr.co.meta_m.metahub_mlink.core.network.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kr.co.meta_m.metahub_mlink.core.network.retry.NetworkAwareQueue
import kr.co.meta_m.metahub_mlink.core.network.retry.NetworkMonitor
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RetryScope

@Module
@InstallIn(SingletonComponent::class)
object RetryModule {

    @Provides
    @Singleton
    fun provideNetworkMonitor(
        @ApplicationContext context: Context
    ): NetworkMonitor = NetworkMonitor(context)

    @Provides
    @Singleton
    @RetryScope
    fun provideRetryCoroutineScope(): CoroutineScope =
        CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Provides
    @Singleton
    fun provideNetworkAwareQueue(
        @ApplicationContext context: Context,
        networkMonitor: NetworkMonitor,
        @RetryScope scope: CoroutineScope
    ): NetworkAwareQueue = NetworkAwareQueue(context, networkMonitor, scope)
}
