package kr.co.meta_m.metahub_mlink.core.data.repository

import kotlinx.coroutines.flow.first
import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.LoginPreferenceDataSource
import kr.co.meta_m.metahub_mlink.core.model.record.RecordingFile
import kr.co.meta_m.metahub_mlink.core.network.datasource.FileNetworkDataSource
import kr.co.meta_m.metahub_mlink.core.network.model.response.FileResponse
import javax.inject.Inject

internal class FileRepositoryImpl @Inject constructor(
    private val fileNetworkDataSource: FileNetworkDataSource,
    private val loginPreferenceDataSource: LoginPreferenceDataSource
) : FileRepository {
    override suspend fun uploadFaceToFaceFile(file: RecordingFile): Boolean {
        val loginId = loginPreferenceDataSource.getLoginId().first().split("@", limit = 2).first()
        val projCd = loginPreferenceDataSource.getProjCd().first()
        val response =
            fileNetworkDataSource.uploadFaceToFaceFile(
                projCd = projCd,
                fileName = file.name,
                contentUriString = file.contentUriString,
                dataPath = file.dataPath,
                loginId = loginId
            )
        return when (response) {
            is ApiResponse.Error<*> -> false
            is ApiResponse.Exception<*> -> false
            is ApiResponse.Success<*> -> {
                // FileResponse의 code를 확인하여 "ERROR"면 실패로 처리
                val fileResponse = response.data as? FileResponse
                fileResponse?.code == "OK"
            }
        }
    }

    override suspend fun uploadNormalFile(
        projCd: String,
        uid: String,
        recFileNm: String,
        uploadPath: String
    ): Boolean {
        val response =
            fileNetworkDataSource.uploadNormalFile(
                projCd = projCd,
                uid = uid,
                recFileNm = recFileNm,
                uploadPath = uploadPath
            )
        return when (response) {
            is ApiResponse.Error<*> -> false
            is ApiResponse.Exception<*> -> false
            is ApiResponse.Success<*> -> {
                // FileResponse의 code를 확인하여 "ERROR"면 실패로 처리
                val fileResponse = response.data as? FileResponse
                fileResponse?.code == "OK"
            }
        }
    }
}