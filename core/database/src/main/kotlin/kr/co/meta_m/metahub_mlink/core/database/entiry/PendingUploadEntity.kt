package kr.co.meta_m.metahub_mlink.core.database.entiry

import androidx.room.Entity
import androidx.room.PrimaryKey
import kr.co.meta_m.metahub_mlink.core.database.Constants.TABLE_NAME
import kr.co.meta_m.metahub_mlink.core.model.upload.PendingNormalUpload

@Entity(tableName = TABLE_NAME)
data class PendingUploadEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projCd: String,
    val uid: String,
    val recFileNm: String,
    val uploadPath: String
)

fun PendingUploadEntity.toDomain(): PendingNormalUpload =
    PendingNormalUpload(
        id = id,
        projCd = projCd,
        uid = uid,
        recFileNm = recFileNm,
        uploadPath = uploadPath
    )