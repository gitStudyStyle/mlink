package kr.co.meta_m.metahub_mlink.core.data.repository

import android.content.ContentUris
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.AppConfigPreferenceDataSource
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.LoginPreferenceDataSource
import kr.co.meta_m.metahub_mlink.core.data.util.firstOrEmpty
import kr.co.meta_m.metahub_mlink.core.model.record.RecordingFile
import kr.co.meta_m.metahub_mlink.core.network.datasource.RecordingsNetworkDataSource
import kr.co.meta_m.metahub_mlink.core.network.model.response.RecordingItemResponse
import kr.co.meta_m.metahub_mlink.core.network.model.response.toDomain
import timber.log.Timber
import javax.inject.Inject

internal class RecordingsRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val appConfigPreferenceDataSource: AppConfigPreferenceDataSource,
    private val loginPreferenceDataSource: LoginPreferenceDataSource,
    private val recordingsNetworkDataSource: RecordingsNetworkDataSource
) : RecordingsRepository {
    override fun getRecordFilePath(): Flow<String> = appConfigPreferenceDataSource.getRecordFilePath()

    override suspend fun queryNormalRecordings(recordPath: String): List<RecordingFile> {
        val contentUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projectionQ =
            arrayOf(
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.DISPLAY_NAME,
                MediaStore.Audio.Media.DURATION,
                MediaStore.Audio.Media.DATE_ADDED,
                MediaStore.Audio.Media.RELATIVE_PATH
            )
        val projectionLegacy =
            arrayOf(
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.DISPLAY_NAME,
                MediaStore.Audio.Media.DURATION,
                MediaStore.Audio.Media.DATE_ADDED,
                MediaStore.Audio.Media.DATA
            )

        val (projection, selection, args) =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val rel = recordPath.trimStart('/')
                Triple(
                    projectionQ,
                    "${MediaStore.Audio.Media.RELATIVE_PATH} LIKE ? AND ${MediaStore.MediaColumns.IS_PENDING} = 0",
                    arrayOf("%$rel%")
                )
            } else {
                Triple(
                    projectionLegacy,
                    "${MediaStore.Audio.Media.DATA} LIKE ?",
                    arrayOf("%$recordPath%")
                )
            }

        return query(contentUri, projection, selection, args).useAndMap { c ->
            val idxId = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val idxName = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
            val idxDuration = c.getColumnIndexOrNull(MediaStore.Audio.Media.DURATION)
            val idxDateAdded = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
            val idxRelPath =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    c.getColumnIndexOrNull(MediaStore.Audio.Media.RELATIVE_PATH)
                } else {
                    -1
                }
            val idxData =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    c.getColumnIndexOrNull(MediaStore.Audio.Media.DATA)
                } else {
                    c.getColumnIndexOrNull(
                        MediaStore.Audio.Media.DATA
                    )
                }

            val id = c.getLong(idxId)
            val name = c.getString(idxName) ?: ""
            val duration = idxDuration?.let { safeGetLong(c, it) } ?: 0L
            val dateAdded = safeGetLong(c, idxDateAdded)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val relPath = if (idxRelPath != null && idxRelPath >= 0) c.getStringOrNull(idxRelPath) else null
                val uri = ContentUris.withAppendedId(contentUri, id)
                RecordingFile(
                    mediaId = id,
                    name = name,
                    durationMillis = duration,
                    dateAddedSec = dateAdded,
                    relativePath = relPath,
                    dataPath = null,
                    contentUriString = uri.toString()
                )
            } else {
                val dataPath = if (idxData != null && idxData >= 0) c.getStringOrNull(idxData) else null
                RecordingFile(
                    mediaId = id,
                    name = name,
                    durationMillis = duration,
                    dateAddedSec = dateAdded,
                    relativePath = null,
                    dataPath = dataPath,
                    contentUriString = null
                )
            }
        }
    }

    override suspend fun queryFaceToFaceRecordings(): List<RecordingFile> {
        val contentUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projectionQ =
            arrayOf(
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.DISPLAY_NAME,
                MediaStore.Audio.Media.DURATION,
                MediaStore.Audio.Media.DATE_ADDED,
                MediaStore.Audio.Media.RELATIVE_PATH
            )
        val projectionLegacy =
            arrayOf(
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.DISPLAY_NAME,
                MediaStore.Audio.Media.DURATION,
                MediaStore.Audio.Media.DATE_ADDED,
                MediaStore.Audio.Media.DATA
            )

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val selection =
                "${MediaStore.Audio.Media.RELATIVE_PATH} LIKE ? AND ${MediaStore.MediaColumns.IS_PENDING} = 0"
            val args = arrayOf("%Recordings/Mlink%")
            query(contentUri, projectionQ, selection, args).useAndMap { c ->
                val idxId = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val idxName = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
                val idxDuration = c.getColumnIndexOrNull(MediaStore.Audio.Media.DURATION)
                val idxDateAdded = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
                val idxRelPath = c.getColumnIndexOrNull(MediaStore.Audio.Media.RELATIVE_PATH)

                val id = c.getLong(idxId)
                val name = c.getString(idxName) ?: ""
                val duration = idxDuration?.let { safeGetLong(c, it) } ?: 0L
                val dateAdded = safeGetLong(c, idxDateAdded)
                val relPath = if (idxRelPath != null && idxRelPath >= 0) c.getStringOrNull(idxRelPath) else null
                val uri = ContentUris.withAppendedId(contentUri, id)

                RecordingFile(
                    mediaId = id,
                    name = name,
                    durationMillis = duration,
                    dateAddedSec = dateAdded,
                    relativePath = relPath,
                    dataPath = null,
                    contentUriString = uri.toString()
                )
            }
        } else {
            val base = context.getExternalFilesDir(Environment.DIRECTORY_MUSIC)?.absolutePath.orEmpty()
            val selection = "${MediaStore.Audio.Media.DATA} LIKE ? AND ${MediaStore.Audio.Media.DISPLAY_NAME} LIKE ?"
            val args = arrayOf("%$base%", "mlink_%")
            query(contentUri, projectionLegacy, selection, args).useAndMap { c ->
                val idxId = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val idxName = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
                val idxDuration = c.getColumnIndexOrNull(MediaStore.Audio.Media.DURATION)
                val idxDateAdded = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
                val idxData = c.getColumnIndexOrNull(MediaStore.Audio.Media.DATA)

                val id = c.getLong(idxId)
                val name = c.getString(idxName) ?: ""
                val duration = idxDuration?.let { safeGetLong(c, it) } ?: 0L
                val dateAdded = safeGetLong(c, idxDateAdded)
                val dataPath = if (idxData != null && idxData >= 0) c.getStringOrNull(idxData) else null

                RecordingFile(
                    mediaId = id,
                    name = name,
                    durationMillis = duration,
                    dateAddedSec = dateAdded,
                    relativePath = null,
                    dataPath = dataPath,
                    contentUriString = null
                )
            }
        }
    }

    private fun query(
        uri: Uri,
        projection: Array<String>,
        selection: String?,
        selectionArgs: Array<String>?
    ): Cursor? =
        runCatching {
            context.contentResolver.query(
                uri,
                projection,
                selection,
                selectionArgs,
                null
            )
        }.getOrNull()

    private inline fun <T> Cursor?.useAndMap(block: (Cursor) -> T): List<T> {
        val list = mutableListOf<T>()
        this?.use { c ->
            while (c.moveToNext()) list += block(c)
        }
        return list
    }

    private fun Cursor.getColumnIndexOrNull(columnName: String): Int? =
        runCatching {
            getColumnIndex(columnName)
        }.getOrNull()?.takeIf { it >= 0 }

    private fun Cursor.getStringOrNull(index: Int): String? =
        if (index >= 0) {
            getString(index)
        } else {
            null
        }

    private fun safeGetLong(
        cursor: Cursor,
        index: Int
    ): Long =
        if (index >= 0) {
            runCatching { cursor.getLong(index) }.getOrDefault(0L)
        } else {
            0L
        }

    override suspend fun fetchRecordingsFromApi(
        pageNo: Int,
        pageRow: Int
    ): List<RecordingFile> {
        val projCd = loginPreferenceDataSource.getProjCd().firstOrEmpty()
        val counsId = loginPreferenceDataSource.getLoginId().firstOrEmpty().split("@", limit = 2).first()
        
        return runCatching {
            val response = recordingsNetworkDataSource.fetchRecordings(
                projCd = projCd,
                counsId = counsId,
                pageNo = pageNo,
                pageRow = pageRow
            )
            
            when (response) {
                is kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse.Success -> {
                    response.data.data.recordingList.map { recordingItem: RecordingItemResponse -> 
                        recordingItem.toDomain() 
                    }
                }
                is kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse.Error -> {
                    Timber.e("Recordings API Error: ${response.code} - ${response.message}")
                    emptyList()
                }
                is kr.co.meta_m.metahub_mlink.core.common.network.ApiResponse.Exception -> {
                    Timber.e(response.e, "Recordings API Exception")
                    emptyList()
                }
            }
        }.getOrElse {
            Timber.e(it, "Failed to fetch recordings from API")
            emptyList()
        }
    }
}