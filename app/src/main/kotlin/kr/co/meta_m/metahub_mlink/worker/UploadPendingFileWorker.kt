package kr.co.meta_m.metahub_mlink.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.hilt.android.EntryPointAccessors
import kr.co.meta_m.metahub_mlink.di.UploadEntryPoint

class UploadPendingFileWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val entryPoint = EntryPointAccessors.fromApplication(applicationContext, UploadEntryPoint::class.java)
        val repo = entryPoint.pendingUploadRepository()
        repo.uploadAllPending()
        return Result.success()
    }
}