package kr.co.meta_m.metahub_mlink

import android.app.Application
import android.content.Intent
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

@HiltAndroidApp
class MlinkApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)

        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
    }






        // val constraints =
        //     Constraints
        //         .Builder()
        //         .setRequiredNetworkType(NetworkType.CONNECTED)
        //         .build()

        // WorkManager.getInstance(this).enqueueUniqueWork(
        //     "upload-pending-on-start",
        //     ExistingWorkPolicy.KEEP,
        //     OneTimeWorkRequestBuilder<UploadPendingFileWorker>()
        //         .setConstraints(constraints)
        //         .build()
        // )

        // // 최소 인터벌 15분, 그 이하로 설정 시 정상동작이 어려움.
        // WorkManager.getInstance(this).enqueueUniquePeriodicWork(
        //     "upload-pending-periodic",
        //     ExistingPeriodicWorkPolicy.KEEP,
        //     PeriodicWorkRequestBuilder<UploadPendingFileWorker>(FILE_UPLOAD_REPEAT_INTERVAL_MINUTE, TimeUnit.MINUTES)
        //         .setConstraints(constraints)
        //         .build()
        // )
}