@file:OptIn(InternalSerializationApi::class)

package kr.co.meta_m.metahub_mlink.core.network.model.response

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kr.co.meta_m.metahub_mlink.core.model.record.RecordingFile

@Serializable
data class RecordingsResponse(
    @SerialName("list")
    val recordingList: List<RecordingItemResponse> = emptyList(),
    val pageNo: Int = 0,
    val pageRow: Int = 0,
    val totalRows: Int = 0,
    val totalPages: Int = 0
)

@Serializable
data class RecordingItemResponse(
    val projCd: String = "",
    val uid: String = "",
    @SerialName("recFileNm")
    val recFileName: String = "",
    val uploadFlag: String = "",
    val uploadPath: String = ""
)

fun RecordingItemResponse.toDomain(): RecordingFile {
    // uid를 Long으로 변환 시도, 실패시 해시값 사용
    val mediaId = uid.toLongOrNull() ?: uid.hashCode().toLong()
    
    // 파일명에서 날짜 추출 시도 (예: 01097723004_251121_145408.m4a)
    // 형식: 전화번호_YYMMDD_HHMMSS.확장자
    val dateAddedSec = try {
        val parts = recFileName.split("_")
        if (parts.size >= 2) {
            val dateStr = parts[1] // YYMMDD
            if (dateStr.length == 6) {
                val year = 2000 + dateStr.substring(0, 2).toInt()
                val month = dateStr.substring(2, 4).toInt()
                val day = dateStr.substring(4, 6).toInt()
                val timeStr = if (parts.size >= 3) parts[2].substringBefore(".") else "000000"
                val hour = if (timeStr.length >= 2) timeStr.substring(0, 2).toInt() else 0
                val minute = if (timeStr.length >= 4) timeStr.substring(2, 4).toInt() else 0
                val second = if (timeStr.length >= 6) timeStr.substring(4, 6).toInt() else 0
                
                java.util.Calendar.getInstance().apply {
                    set(year, month - 1, day, hour, minute, second)
                }.timeInMillis / 1000
            } else {
                System.currentTimeMillis() / 1000
            }
        } else {
            System.currentTimeMillis() / 1000
        }
    } catch (e: Exception) {
        System.currentTimeMillis() / 1000
    }
    
    return RecordingFile(
        mediaId = mediaId,
        name = recFileName,
        durationMillis = 0L, // API에서 제공되지 않음
        dateAddedSec = dateAddedSec,
        relativePath = uploadPath,
        dataPath = null,
        contentUriString = null
    )
}

