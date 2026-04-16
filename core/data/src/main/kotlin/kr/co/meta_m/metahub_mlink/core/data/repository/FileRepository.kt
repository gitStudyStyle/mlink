package kr.co.meta_m.metahub_mlink.core.data.repository

import kr.co.meta_m.metahub_mlink.core.model.record.RecordingFile

interface FileRepository {
    suspend fun uploadFaceToFaceFile(file: RecordingFile): Boolean

    suspend fun uploadNormalFile(
        projCd: String,
        uid: String,
        recFileNm: String,
        uploadPath: String
    ): Boolean
}