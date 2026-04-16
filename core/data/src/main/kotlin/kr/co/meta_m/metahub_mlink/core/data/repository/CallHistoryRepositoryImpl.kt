package kr.co.meta_m.metahub_mlink.core.data.repository

import android.content.ContentUris
import android.content.Context
import android.database.Cursor
import android.os.Build
import android.provider.MediaStore
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kr.co.meta_m.metahub_mlink.core.common.Constants.PAGE_ROW_COUNT
import kr.co.meta_m.metahub_mlink.core.data.paging.CallHistoryPagingSource
import kr.co.meta_m.metahub_mlink.core.data.util.firstOrEmpty
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.AppConfigPreferenceDataSource
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.LoginPreferenceDataSource
import kr.co.meta_m.metahub_mlink.core.model.call.CallHistoryItem
import kr.co.meta_m.metahub_mlink.core.model.record.RecordingFile
import kr.co.meta_m.metahub_mlink.core.network.datasource.CallHistoryNetworkDataSource
import javax.inject.Inject

internal class CallHistoryRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val loginPreferenceDataSource: LoginPreferenceDataSource,
    private val callHistoryNetworkDataSource: CallHistoryNetworkDataSource,
    private val appConfigPreferenceDataSource: AppConfigPreferenceDataSource
) : CallHistoryRepository {
    override fun fetchCallHistoryList(
        phoneNumber: String,
        customerName: String
    ): Flow<PagingData<CallHistoryItem>> =
        Pager(
            config =
                PagingConfig(
                    pageSize = PAGE_ROW_COUNT.toInt(),
                    initialLoadSize = PAGE_ROW_COUNT.toInt(),
                    prefetchDistance = 1,
                    enablePlaceholders = false
                ),
            pagingSourceFactory = {
                CallHistoryPagingSource(
                    provideLoginId = { loginPreferenceDataSource.getLoginId().firstOrEmpty().split("@", limit = 2).first() },
                    provideProjCd = { loginPreferenceDataSource.getProjCd().firstOrEmpty() },
                    customerName = customerName,
                    phoneNumber = phoneNumber,
                    network = callHistoryNetworkDataSource
                )
            }
        ).flow

    override suspend fun findRecordingForCall(
        phoneNumber: String,
        callStartDate: String
    ): RecordingFile? {
        val recordPath = appConfigPreferenceDataSource.getRecordFilePath().first()
        val files = queryNormalRecordings(recordPath)
        return match(files, phoneNumber, callStartDate)
    }

    private suspend fun queryNormalRecordings(recordPath: String): List<RecordingFile> {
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
                    c.getColumnIndexOrNull(MediaStore.Audio.Media.DATA)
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

    private fun match(
        files: List<RecordingFile>,
        phoneNumber: String,
        callStartDate: String
    ): RecordingFile? {
        val phoneDigits = phoneNumber.filter { it.isDigit() }
        val fileTimeStamp = toFileTimeStampPattern(callStartDate)
        val keyFilePattern = "${phoneDigits}_$fileTimeStamp"
        return files.firstOrNull { it.name.contains(keyFilePattern) }
    }

    private fun toFileTimeStampPattern(callStartDate: String): String {
        val d = callStartDate.filter { it.isDigit() }.takeLast(14).padStart(14, '0')
        val yy = d.substring(2, 4)
        val MM = d.substring(4, 6)
        val dd = d.substring(6, 8)
        val HH = d.substring(8, 10)
        val mm = d.substring(10, 12)
        val ss = d.substring(12, 14)
        return "$yy$MM${dd}_${HH}$mm${ss}"
    }

    private fun query(
        uri: android.net.Uri,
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
        runCatching { getColumnIndex(columnName) }.getOrNull()?.takeIf { it >= 0 }

    private fun Cursor.getStringOrNull(index: Int): String? = if (index >= 0) getString(index) else null

    private fun safeGetLong(
        cursor: Cursor,
        index: Int
    ): Long = if (index >= 0) runCatching { cursor.getLong(index) }.getOrDefault(0L) else 0L
}