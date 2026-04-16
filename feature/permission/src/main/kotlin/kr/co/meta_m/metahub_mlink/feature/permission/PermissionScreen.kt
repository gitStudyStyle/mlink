package kr.co.meta_m.metahub_mlink.feature.permission

import android.annotation.SuppressLint
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkButton
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkCommonDialog
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkTopAppBar
import kr.co.meta_m.metahub_mlink.core.designsystem.component.SingleScreenSurface
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MLinkTheme
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Line02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Text01
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Text02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MetahubMlinkTheme
import kr.co.meta_m.metahub_mlink.core.ui.DevicePreviews
import kr.co.meta_m.metahub_mlink.core.ui.permission.hasAllPermissions
import kr.co.meta_m.metahub_mlink.core.ui.permission.openAppPermissionSetting
import kr.co.meta_m.metahub_mlink.core.ui.permission.openOverlaySetting
import kr.co.meta_m.metahub_mlink.core.ui.permission.requiredPermissions

@Composable
fun PermissionScreen(
    modifier: Modifier = Modifier,
    onCompleted: () -> Unit,
    onNavigationBack: () -> Unit
) {
    val viewModel: PermissionViewModel = hiltViewModel()
    SingleScreenSurface(modifier = modifier) {
        PermissionScreenContents(
            onCompleted = onCompleted,
            onNavigationBack = onNavigationBack,
            onSetFirstExecutionState = { viewModel.setFirstExecutionState() }
        )
    }
}

@Composable
private fun PermissionScreenContents(
    onCompleted: () -> Unit = {},
    onNavigationBack: () -> Unit = {},
    onSetFirstExecutionState: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isPreview = LocalInspectionMode.current

    val runtimePermissionList = getRuntimePermissionList()
    val requestPermission = requiredPermissions()

    var overlayGranted by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    var openedSettings by remember { mutableStateOf(false) }
    var openedOverlaySettings by remember { mutableStateOf(false) }
    var showDeniedDialog by remember { mutableStateOf(false) }
    var showOverlayDeniedDialog by remember { mutableStateOf(false) }

    val runtimePermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { result ->
            val allGranted = result.all { it.value }
            if (!allGranted) {
                showDeniedDialog = true
                return@rememberLauncherForActivityResult
            }

            overlayGranted = Settings.canDrawOverlays(context)

            if (!overlayGranted) {
                showOverlayDeniedDialog = true
                return@rememberLauncherForActivityResult
            }

            onSetFirstExecutionState()
            onCompleted()
        }

    if (!isPreview) {
        DisposableEffect(lifecycleOwner) {
            val observer =
                LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        overlayGranted = Settings.canDrawOverlays(context)
                        val runtimePermissionGranted = hasAllPermissions(context, requestPermission)

                        if (runtimePermissionGranted && overlayGranted) {
                            onSetFirstExecutionState()
                            onCompleted()
                            return@LifecycleEventObserver
                        }

                        if (openedOverlaySettings) {
                            openedOverlaySettings = false
                            if (overlayGranted) {
                                onSetFirstExecutionState()
                                onCompleted()
                            } else {
                                showOverlayDeniedDialog = true
                            }
                        }

                        if (openedSettings) {
                            openedSettings = false
                            if (runtimePermissionGranted) {
                                if (overlayGranted) {
                                    onSetFirstExecutionState()
                                    onCompleted()
                                } else {
                                    showOverlayDeniedDialog = true
                                }
                            }
                        }
                    }
                }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }
    }

    BackHandler {
        onNavigationBack()
    }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(M_White)
    ) {
        MlinkTopAppBar(
            title = stringResource(R.string.feature_permission_title),
            isShowNavigationIcon = true
        ) {
            onNavigationBack()
        }

        Text(
            text = stringResource(R.string.feature_permission_description),
            modifier =
                Modifier
                    .padding(horizontal = 20.dp)
                    .padding(top = 10.dp),
            color = M_Text01,
            style = MLinkTheme.typography.notoSansMedium15
        )

        LazyColumn(
            modifier =
                Modifier
                    .weight(1f)
                    .padding(top = 20.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
        ) {
            listItemHeaderText(R.string.feature_permission_runtime_permission)

            permissionContentList(runtimePermissionList)

            listItemHeaderText(R.string.feature_permission_appear_on_top)

            item {
                PermissionInfoText(
                    label = stringResource(R.string.feature_permission_appear_on_top),
                    text = stringResource(R.string.feature_permission_appear_on_top_description),
                    modifier =
                        Modifier
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                )
            }
        }

        MlinkButton(
            onClick = {
                openedSettings = false
                openedOverlaySettings = false
                showDeniedDialog = false
                showOverlayDeniedDialog = false
                if (!isPreview) {
                    runtimePermissionLauncher.launch(requestPermission.toTypedArray())
                }
            },
            modifier =
                Modifier
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 14.dp)
                    .fillMaxWidth()
                    .height(52.dp)
        ) {
            Text(
                text = stringResource(R.string.feature_permission_confirm),
                style = MLinkTheme.typography.notoSansSemibold16,
                color = M_White
            )
        }
    }

    if (showDeniedDialog) {
        MlinkCommonDialog(
            title = stringResource(R.string.feature_permission_dialog_runtime_title),
            text = stringResource(R.string.feature_permission_dialog_runtime_text),
            confirmButtonText = stringResource(R.string.feature_permission_confirm),
            onConfirmButtonClick = {
                showDeniedDialog = false
                if (!isPreview) {
                    openAppPermissionSetting(context)
                    openedSettings = true
                }
            }
        )
    }

    if (showOverlayDeniedDialog) {
        MlinkCommonDialog(
            title = stringResource(R.string.feature_permission_dialog_overlay_title),
            text = stringResource(R.string.feature_permission_dialog_overlay_text),
            confirmButtonText = stringResource(R.string.feature_permission_confirm),
            onConfirmButtonClick = {
                showOverlayDeniedDialog = false
                if (!isPreview) {
                    openOverlaySetting(context)
                    openedOverlaySettings = true
                }
            }
        )
    }
}

private fun LazyListScope.listItemHeaderText(
    @StringRes textId: Int
) {
    item {
        Text(
            text = stringResource(textId),
            modifier = Modifier.padding(vertical = 10.dp),
            style = MLinkTheme.typography.notoSansRegular14,
            color = M_Text02
        )
    }
}

private fun LazyListScope.permissionContentList(permissionDataList: List<PermissionData>) {
    itemsIndexed(permissionDataList) { index, permission ->
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(25.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(permission.icon),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                colorFilter = ColorFilter.tint(M_Text02)
            )
            PermissionInfoText(
                label = permission.title,
                text = permission.description,
                modifier = Modifier.weight(1f)
            )
        }

        if (index < permissionDataList.size - 1) {
            HorizontalDivider(
                thickness = 0.5.dp,
                color = M_Line02
            )
        }
    }
}

@Composable
private fun PermissionInfoText(
    label: String,
    text: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier =
            modifier
                .fillMaxHeight(),
        verticalArrangement =
            Arrangement.spacedBy(
                3.dp,
                Alignment.CenterVertically
            )
    ) {
        Text(
            text = label,
            modifier = Modifier.fillMaxWidth(),
            style = MLinkTheme.typography.notoSansMedium16,
            color = M_Text01,
            maxLines = 1
        )
        Text(
            text = text,
            modifier = Modifier.fillMaxWidth(),
            style = MLinkTheme.typography.notoSansRegular13,
            color = M_Text02,
            maxLines = 2
        )
    }
}

@SuppressLint("InlinedApi")
@Composable
private fun getRuntimePermissionList(): List<PermissionData> {
    val runtimePermissionIconList =
        listOf(
            R.drawable.feature_permission_ic_audio,
            R.drawable.feature_permission_ic_call,
            R.drawable.feature_permission_ic_call_log,
            R.drawable.feature_permission_ic_contact,
            R.drawable.feature_permission_ic_mic,
            R.drawable.feature_permission_ic_sms,
            R.drawable.feature_permission_ic_notification
        )
    val runtimePermissionStringList =
        stringArrayResource(R.array.feature_permission_runtime_permission_list).toList()
    val runtimePermissionDescriptionList =
        stringArrayResource(R.array.feature_permission_runtime_permission_description_list).toList()

    val mediaReadPermission =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            android.Manifest.permission.READ_MEDIA_AUDIO
        } else {
            android.Manifest.permission.READ_EXTERNAL_STORAGE
        }
    val runtimePermissionList =
        listOf(
            mediaReadPermission,
            android.Manifest.permission.CALL_PHONE,
            android.Manifest.permission.READ_CALL_LOG,
            android.Manifest.permission.READ_CONTACTS,
            android.Manifest.permission.RECORD_AUDIO,
            android.Manifest.permission.SEND_SMS,
            android.Manifest.permission.POST_NOTIFICATIONS
        )

    return PermissionData.getPermissionList(
        permissionIconList = runtimePermissionIconList,
        permissionNameList = runtimePermissionStringList,
        permissionDescriptionList = runtimePermissionDescriptionList,
        permissionList = runtimePermissionList
    )
}

@DevicePreviews
@Composable
private fun PermissionScreenPreview() {
    MetahubMlinkTheme {
        PermissionScreenContents()
    }
}