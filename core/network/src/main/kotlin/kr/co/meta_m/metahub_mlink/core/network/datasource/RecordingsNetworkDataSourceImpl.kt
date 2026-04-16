package kr.co.meta_m.metahub_mlink.core.network.datasource

import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import kr.co.meta_m.metahub_mlink.core.network.model.request.RecordingsRequest
import kr.co.meta_m.metahub_mlink.core.network.model.response.BaseResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.RecordingsResponse
import kr.co.meta_m.metahub_mlink.core.network.service.RecordingsApiService
import javax.inject.Inject

internal class RecordingsNetworkDataSourceImpl @Inject constructor(
    private val recordingsApiService: RecordingsApiService
) : RecordingsNetworkDataSource {
    override suspend fun fetchRecordings(
        projCd: String,
        counsId: String,
        pageNo: Int,
        pageRow: Int
    ): ApiResponse<BaseResponse<RecordingsResponse>> {
        val requestBody =
            RecordingsRequest(
                projCd = projCd,
                counsId = counsId,
                pageNo = pageNo,
                pageRow = pageRow
            )
        return recordingsApiService.fetchRecordingsList(requestBody)
    }
}

