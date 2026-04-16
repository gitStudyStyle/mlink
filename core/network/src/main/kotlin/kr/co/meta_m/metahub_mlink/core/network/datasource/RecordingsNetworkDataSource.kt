package kr.co.meta_m.metahub_mlink.core.network.datasource

import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.BaseResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.RecordingsResponse

interface RecordingsNetworkDataSource {
    suspend fun fetchRecordings(
        projCd: String,
        counsId: String = "",
        pageNo: Int = 0,
        pageRow: Int = 50
    ): ApiResponse<BaseResponse<RecordingsResponse>>
}

