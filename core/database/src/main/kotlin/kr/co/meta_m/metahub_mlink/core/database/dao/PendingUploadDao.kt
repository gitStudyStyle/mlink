package kr.co.meta_m.metahub_mlink.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import kr.co.meta_m.metahub_mlink.core.database.entiry.PendingUploadEntity
import kr.co.meta_m.metahub_mlink.core.model.upload.PendingNormalUpload

@Dao
interface PendingUploadDao {
    @Query("SELECT * FROM pending_uploads ORDER BY id DESC")
    fun observeAll(): Flow<List<PendingNormalUpload>>

    @Query("SELECT * FROM pending_uploads ORDER BY id DESC")
    suspend fun getAll(): List<PendingNormalUpload>

    suspend fun upsert(item: PendingNormalUpload): Long = upsertEntity(item.toEntity())

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEntity(entity: PendingUploadEntity): Long

    suspend fun delete(item: PendingNormalUpload) {
        deleteByIds(listOf(item.id))
    }

    @Query("DELETE FROM pending_uploads WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)
}

private fun PendingNormalUpload.toEntity(): PendingUploadEntity =
    PendingUploadEntity(
        id = id,
        projCd = projCd,
        uid = uid,
        recFileNm = recFileNm,
        uploadPath = uploadPath
    )