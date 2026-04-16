package kr.co.meta_m.metahub_mlink.core.database.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kr.co.meta_m.metahub_mlink.core.database.MlinkDatabase
import kr.co.meta_m.metahub_mlink.core.database.dao.PendingUploadDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): MlinkDatabase = Room.databaseBuilder(context, MlinkDatabase::class.java, "mlink.db")
        .fallbackToDestructiveMigration()
        .build()

    @Provides
    fun providePendingUploadDao(db: MlinkDatabase): PendingUploadDao = db.pendingUploadDao()
}