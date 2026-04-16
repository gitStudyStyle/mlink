package kr.co.meta_m.metahub_mlink.core.network.datasource

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.core.net.toUri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.AppConfigPreferenceDataSource
import kr.co.meta_m.metahub_mlink.core.network.model.request.RecordUpdateRequest
import kr.co.meta_m.metahub_mlink.core.network.model.response.BaseResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.FileResponse
import kr.co.meta_m.metahub_mlink.core.network.service.FileApiService
import kr.co.meta_m.metahub_mlink.core.network.util.toPlain
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import kotlin.random.Random

internal class FileNetworkDataSourceImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val fileApiService: FileApiService,
    private val appConfigPreferenceDataSource: AppConfigPreferenceDataSource
) : FileNetworkDataSource {
    override suspend fun uploadFaceToFaceFile(
        projCd: String,
        fileName: String,
        contentUriString: String?,
        dataPath: String?,
        loginId: String
    ): ApiResponse<FileResponse> {
        val uid = "UID" + Random.nextInt(0, 100_000_000).toString().padStart(8, '0')
        val parts =
            mapOf(
                "projCd" to projCd.toPlain(),
                "uid" to uid.toPlain(),
                "loginUserId" to loginId.toPlain()
            )

        val (name, body) =
            buildFilePart(fileName, contentUriString, dataPath) ?: return ApiResponse.Error(
                code = "400",
                message = "Invalid file"
            )
        val filePart = MultipartBody.Part.createFormData("file", name, body)

        return fileApiService.uploadFaceToFaceRecordFile(parts, filePart)
    }

    override suspend fun uploadNormalFile(
        projCd: String,
        uid: String,
        recFileNm: String,
        uploadPath: String
    ): ApiResponse<FileResponse> {
        val parts = mapOf(
            "projCd" to projCd.toPlain(),
            "uid" to uid.toPlain(),
            "recFileNm" to recFileNm.toPlain(),
            "uploadPath" to uploadPath.toPlain()
        )

        // recFileNm으로 파일 찾기
        val fileUri = findFileUriByFileName(recFileNm)
            ?: return ApiResponse.Error("400", "File not found: $recFileNm")

        // 파일을 RequestBody로 변환
        val (name, body) = buildFilePartFromUri(fileUri, recFileNm)
            ?: return ApiResponse.Error("400", "Failed to read file: $recFileNm")

        val filePart = MultipartBody.Part.createFormData("file", name, body)

        return fileApiService.uploadNormalRecordFile(parts, filePart)
    }

    override suspend fun updateRecord(
        projCd: String,
        uid: String,
        recFileNm: String,
        updatedAt: String
    ): ApiResponse<BaseResponse<FileResponse>> {
        val request = RecordUpdateRequest(
            projCd = projCd,
            uid = uid,
            recFileNm = recFileNm,
            updatedAt = updatedAt
        )
        return fileApiService.updateRecord(request)
    }

    private fun findFileUriByFileName(fileName: String): Uri? {
        val contentUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val recordFilePath = runBlocking {
            appConfigPreferenceDataSource.getRecordFilePath().first()
        }.trimStart('/')

        // Android Q 이상: RELATIVE_PATH + DISPLAY_NAME으로 검색
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val projection = arrayOf(MediaStore.Audio.Media._ID)
            val selection = "${MediaStore.Audio.Media.RELATIVE_PATH} LIKE ? AND ${MediaStore.Audio.Media.DISPLAY_NAME} = ?"
            val selectionArgs = arrayOf("%$recordFilePath%", fileName)

            runCatching {
                context.contentResolver.query(
                    contentUri,
                    projection,
                    selection,
                    selectionArgs,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID))
                        return ContentUris.withAppendedId(contentUri, id)
                    }
                }
            }
        } else {
            // Android Q 미만: DATA 경로로 검색
            val projection = arrayOf(MediaStore.Audio.Media._ID)
            val selection = "${MediaStore.Audio.Media.DATA} LIKE ? AND ${MediaStore.Audio.Media.DISPLAY_NAME} = ?"
            val selectionArgs = arrayOf("%$recordFilePath%", fileName)

            runCatching {
                context.contentResolver.query(
                    contentUri,
                    projection,
                    selection,
                    selectionArgs,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID))
                        return ContentUris.withAppendedId(contentUri, id)
                    }
                }
            }
        }

        // 경로로 못 찾으면 파일명만으로 재검색
        val fallbackProjection = arrayOf(MediaStore.Audio.Media._ID)
        val fallbackSelection = "${MediaStore.Audio.Media.DISPLAY_NAME} = ?"
        val fallbackArgs = arrayOf(fileName)

        return runCatching {
            context.contentResolver.query(
                contentUri,
                fallbackProjection,
                fallbackSelection,
                fallbackArgs,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID))
                    ContentUris.withAppendedId(contentUri, id)
                } else {
                    null
                }
            }
        }.getOrNull()
    }

    private fun buildFilePartFromUri(uri: Uri, fileName: String): Pair<String, RequestBody>? {
        val safeName = fileName.ifBlank { "record.m4a" }
        val tempFile = File.createTempFile("upload_", "_$safeName", context.cacheDir)
        
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(tempFile).use { output -> input.copyTo(output) }
        } ?: return null
        
        val mime = context.contentResolver.getType(uri) ?: "audio/*"
        return safeName to tempFile.asRequestBody(mime.toMediaTypeOrNull())
    }

    private fun buildFilePart(
        fileName: String,
        contentUriString: String?,
        dataPath: String?
    ): Pair<String, RequestBody>? {
        val safeName = fileName.ifBlank { "record.m4a" }
        contentUriString?.let { uriString ->
            val uri = uriString.toUri()
            val tempFile = File.createTempFile("upload_", "_$safeName", context.cacheDir)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempFile).use { output -> input.copyTo(output) }
            } ?: return null
            val mime = context.contentResolver.getType(uri) ?: "audio/*"
            return safeName to tempFile.asRequestBody(mime.toMediaTypeOrNull())
        }
        dataPath?.let { path ->
            val file = File(path)
            if (!file.exists()) return null
            return safeName to file.asRequestBody("audio/*".toMediaTypeOrNull())
        }
        return null
    }
}