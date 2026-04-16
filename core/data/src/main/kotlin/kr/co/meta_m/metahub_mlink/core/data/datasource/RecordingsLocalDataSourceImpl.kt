package kr.co.meta_m.metahub_mlink.core.data.datasource

import android.content.ContentUris
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kr.co.meta_m.metahub_mlink.core.datastore.datasource.AppConfigPreferenceDataSource
import kr.co.meta_m.metahub_mlink.core.model.record.RecordingFile
import javax.inject.Inject

internal class RecordingsLocalDataSourceImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val appConfig: AppConfigPreferenceDataSource
) : RecordingsLocalDataSource {
    override fun getRecordFilePath(): Flow<String> = appConfig.getRecordFilePath()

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
            val idxRelPath = c.getColumnIndexOrNull(MediaStore.Audio.Media.RELATIVE_PATH)
            val idxData = c.getColumnIndexOrNull(MediaStore.Audio.Media.DATA)

            val id = c.getLong(idxId)
            val name = c.getString(idxName) ?: ""
            val duration = idxDuration?.let { runCatching { c.getLong(it) }.getOrDefault(0L) } ?: 0L
            val dateAdded = runCatching { c.getLong(idxDateAdded) }.getOrDefault(0L)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val relPath = idxRelPath?.takeIf { it >= 0 }?.let { c.getString(it) }
                val uri = ContentUris.withAppendedId(contentUri, id)
                RecordingFile(id, name, duration, dateAdded, relPath, null, uri.toString())
            } else {
                val dataPath = idxData?.takeIf { it >= 0 }?.let { c.getString(it) }
                RecordingFile(id, name, duration, dateAdded, null, dataPath, null)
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
            context.contentResolver.query(uri, projection, selection, selectionArgs, null)
        }.getOrNull()

    private inline fun <T> Cursor?.useAndMap(block: (Cursor) -> T): List<T> {
        val list = mutableListOf<T>()
        this?.use { c -> while (c.moveToNext()) list += block(c) }
        return list
    }

    private fun Cursor.getColumnIndexOrNull(columnName: String): Int? =
        runCatching { getColumnIndex(columnName) }.getOrNull()?.takeIf { it >= 0 }
}