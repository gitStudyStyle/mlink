package kr.co.meta_m.metahub_mlink.core.network.datasource

import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.BaseResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.FileResponse

interface FileNetworkDataSource {
    suspend fun uploadFaceToFaceFile(
        projCd: String,
        fileName: String,
        contentUriString: String?,
        dataPath: String?,
        loginId: String
    ): ApiResponse<FileResponse>

    suspend fun uploadNormalFile(
        projCd: String,
        uid: String,
        recFileNm: String,
        uploadPath: String
    ): ApiResponse<FileResponse>

    suspend fun updateRecord(
        projCd: String,
        uid: String,
        recFileNm: String,
        updatedAt: String
    ): ApiResponse<BaseResponse<FileResponse>>
}