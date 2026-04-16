package kr.co.meta_m.metahub_mlink.core.ui.permission

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings

fun requiredPermissions(): List<String> =
    buildList {
        add(android.Manifest.permission.ANSWER_PHONE_CALLS)
        add(android.Manifest.permission.CALL_PHONE)
        add(android.Manifest.permission.READ_CALL_LOG)
        add(android.Manifest.permission.READ_PHONE_STATE)
        add(android.Manifest.permission.READ_CONTACTS)
        add(android.Manifest.permission.RECORD_AUDIO)
        add(android.Manifest.permission.SEND_SMS)
        add(android.Manifest.permission.READ_SMS)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            add(android.Manifest.permission.READ_MEDIA_AUDIO)
            add(android.Manifest.permission.POST_NOTIFICATIONS)
            add(android.Manifest.permission.READ_PHONE_NUMBERS)
        } else {
            add(android.Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

fun hasAllPermissions(
    context: Context,
    permissions: List<String>
): Boolean = permissions.all { context.checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }

fun openAppPermissionSetting(context: Context) {
    val intent =
        Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null)
        )
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}

fun canDrawOverlays(context: Context): Boolean = Settings.canDrawOverlays(context)

@SuppressLint("UseKtx")
fun openOverlaySetting(context: Context) {
    if (!canDrawOverlays(context)) {
        val intent =
            Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${context.packageName}")
            )
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}