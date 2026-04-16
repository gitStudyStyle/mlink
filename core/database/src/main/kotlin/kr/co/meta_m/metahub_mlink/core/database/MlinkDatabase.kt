package kr.co.meta_m.metahub_mlink.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import kr.co.meta_m.metahub_mlink.core.database.Constants.DATABASE_VERSION
import kr.co.meta_m.metahub_mlink.core.database.dao.PendingUploadDao
import kr.co.meta_m.metahub_mlink.core.database.entiry.PendingUploadEntity

@Database(
    entities = [PendingUploadEntity::class],
    version = DATABASE_VERSION,
    exportSchema = true
)
abstract class MlinkDatabase : RoomDatabase() {
    abstract fun pendingUploadDao(): PendingUploadDao
}