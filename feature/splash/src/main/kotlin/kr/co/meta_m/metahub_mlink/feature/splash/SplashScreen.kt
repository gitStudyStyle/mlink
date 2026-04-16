package kr.co.meta_m.metahub_mlink.feature.splash

import android.os.SystemClock
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkCommonDialog
import kr.co.meta_m.metahub_mlink.core.designsystem.component.SingleScreenSurface
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MLinkTheme
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Blue01
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MetahubMlinkTheme
import kr.co.meta_m.metahub_mlink.core.ui.DevicePreviews
import kr.co.meta_m.metahub_mlink.core.ui.getMlinkLogoSpannableString
import kr.co.meta_m.metahub_mlink.core.ui.permission.canDrawOverlays
import kr.co.meta_m.metahub_mlink.core.ui.permission.hasAllPermissions
import kr.co.meta_m.metahub_mlink.core.ui.permission.openAppPermissionSetting
import kr.co.meta_m.metahub_mlink.core.ui.permission.openOverlaySetting
import kr.co.meta_m.metahub_mlink.core.ui.permission.requiredPermissions
import timber.log.Timber

private const val SPLASH_DELAY = 1500L

@Composable
fun SplashScreen(
    onNavigationToPermission: () -> Unit,
    onNavigationToLogin: () -> Unit,
    finishActivity: () -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: SplashViewModel = hiltViewModel()
    val companyName by viewModel.companyName.collectAsState()
    val isFirstExecution by viewModel.firstExecutionState.collectAsState()
    val fcmToken by viewModel.fcmToken.collectAsState()

    SingleScreenSurface(
        modifier = modifier,
        color = M_Blue01
    ) {
        SplashScreenContents(
            companyName = companyName,
            fcmToken = fcmToken,
            isFirstExecution = isFirstExecution,
            onSaveFCMToken = { viewModel.saveFCMToken(it) },
            onEnsureLoggedOut = { viewModel.ensureLoggedOutOnServer() },
            onNavigationToPermission = onNavigationToPermission,
            onNavigationToLogin = onNavigationToLogin,
            finishActivity = finishActivity
        )
    }
}

@Composable
private fun SplashScreenContents(
    companyName: String = "",
    fcmToken: String = "",
    isFirstExecution: Boolean? = null,
    onSaveFCMToken: suspend (String) -> Unit = {},
    onEnsureLoggedOut: suspend () -> Unit = {},
    onNavigationToPermission: () -> Unit = {},
    onNavigationToLogin: () -> Unit = {},
    finishActivity: () -> Unit = {}
) {
    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val splashStart = remember { SystemClock.elapsedRealtime() }
    val scope = rememberCoroutineScope()
    var navigated by remember { mutableStateOf(false) }

    suspend fun delaySplash() {
        val elapsed = SystemClock.elapsedRealtime() - splashStart
        val remain = (SPLASH_DELAY - elapsed).coerceAtLeast(0)
        if (remain > 0) delay(remain)
    }

    fun navigateAfterMinDelay(block: () -> Unit) {
        if (navigated) return
        navigated = true
        scope.launch {
            delaySplash()
            block()
        }
    }

    var splashState by remember { mutableStateOf(SplashState.Idle) }
    var overlayGranted by remember { mutableStateOf(canDrawOverlays(context)) }
    var permissionGranted by remember { mutableStateOf(hasAllPermissions(context, requiredPermissions())) }
    var showRuntimeDeniedDialog by remember { mutableStateOf(false) }
    var showOverlayDeniedDialog by remember { mutableStateOf(false) }
    var showFCMTokenErrorDialog by remember { mutableStateOf(false) }
    var resumeTrigger by remember { mutableIntStateOf(0) }

    DisposableEffect(Unit) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME && !isPreview) {
                    overlayGranted = canDrawOverlays(context)
                    permissionGranted = hasAllPermissions(context, requiredPermissions())
                    // 재진입 시 동일 상태여도 사이드이펙트를 재실행하기 위한 트리거
                    resumeTrigger += 1
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(isFirstExecution, fcmToken, permissionGranted, overlayGranted) {
        if (isPreview) return@LaunchedEffect
        if (isFirstExecution == null) return@LaunchedEffect

        splashState =
            if (isFirstExecution) {
                SplashState.FirstRun
            } else if (!permissionGranted) {
                SplashState.NeedRuntimePermission
            } else if (!overlayGranted) {
                SplashState.NeedOverlayPermission
            } else if (fcmToken.isEmpty()) {
                SplashState.NeedFcm
            } else {
                SplashState.GoLogin
            }
    }

    LaunchedEffect(splashState, resumeTrigger) {
    if (isPreview) return@LaunchedEffect

    when (splashState) {
        SplashState.FirstRun -> onNavigationToPermission()
        SplashState.NeedRuntimePermission -> showRuntimeDeniedDialog = true
        SplashState.NeedOverlayPermission -> showOverlayDeniedDialog = true
        SplashState.NeedFcm -> {
            if (navigated) return@LaunchedEffect
            FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                val token = task.result.orEmpty()
                if (task.isSuccessful && token.isNotEmpty()) {
                    Timber.e("FCM Token 발급!!! : $token")
                    scope.launch {
                        try {
                            onSaveFCMToken(token)
                            onEnsureLoggedOut()
                            // FCM 토큰 저장 완료 후 네비게이션
                            if (!navigated) {
                                navigated = true
                                delaySplash()
                                onNavigationToLogin()
                            }
                        } catch (e: Exception) {
                            Timber.e(e, "Failed to save FCM token")
                            showFCMTokenErrorDialog = true
                        }
                    }
                } else {
                    showFCMTokenErrorDialog = true
                }
            }
        }

        SplashState.GoLogin -> {
            scope.launch { onEnsureLoggedOut() }
            navigateAfterMinDelay { onNavigationToLogin() }
        }
        SplashState.Idle -> Unit
    }
}

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .paint(
                    painter = painterResource(id = R.drawable.feature_splash_background),
                    contentScale = ContentScale.FillBounds
                )
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(top = 272.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.feature_splash_slogan),
                style = MLinkTheme.typography.notoSansMedium14,
                color = M_White
            )
            Text(
                text =
                    companyName.ifEmpty {
                        stringResource(R.string.feature_splash_default_company_name)
                    },
                modifier =
                    Modifier
                        .padding(top = 10.dp)
                        .padding(horizontal = 32.dp),
                style = MLinkTheme.typography.robotoBold24,
                color = M_White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = getMlinkLogoSpannableString(isWhiteLogo = true),
                modifier = Modifier.padding(top = 8.dp),
                style = MLinkTheme.typography.robotoBold64
            )
        }

        Image(
            painter = painterResource(id = R.drawable.feature_splash_metam_logo),
            modifier =
                Modifier
                    .padding(bottom = 40.dp)
                    .size(width = 128.dp, height = 68.dp)
                    .align(Alignment.BottomCenter),
            contentDescription = null
        )
    }

    if (showRuntimeDeniedDialog) {
        MlinkCommonDialog(
            title = stringResource(R.string.feature_splash_permission_dialog_runtime_title),
            text = stringResource(R.string.feature_splash_permission_dialog_runtime_text),
            confirmButtonText = stringResource(R.string.feature_splash_permission_dialog_confirm),
            onConfirmButtonClick = {
                showRuntimeDeniedDialog = false
                if (!isPreview) {
                    openAppPermissionSetting(context)
                }
            }
        )
    }

    if (showOverlayDeniedDialog) {
        MlinkCommonDialog(
            title = stringResource(R.string.feature_splash_permission_dialog_overlay_title),
            text = stringResource(R.string.feature_splash_permission_dialog_overlay_text),
            confirmButtonText = stringResource(R.string.feature_splash_permission_dialog_confirm),
            onConfirmButtonClick = {
                showOverlayDeniedDialog = false
                if (!isPreview) {
                    openOverlaySetting(context)
                }
            }
        )
    }

    if (showFCMTokenErrorDialog) {
        MlinkCommonDialog(
            text = stringResource(R.string.feature_splash_fcm_token_error_dialog_text),
            confirmButtonText = stringResource(R.string.feature_splash_permission_dialog_confirm),
            onConfirmButtonClick = {
                finishActivity()
            }
        )
    }
}

@DevicePreviews
@Composable
private fun SplashScreenPreview() {
    MetahubMlinkTheme {
        SplashScreenContents()
    }
}