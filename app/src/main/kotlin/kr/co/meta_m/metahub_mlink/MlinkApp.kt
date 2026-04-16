package kr.co.meta_m.metahub_mlink

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.flow.Flow
import kr.co.meta_m.metahub_mlink.core.common.Constants.MAIN_ROUTE_NAVIGATE
import kr.co.meta_m.metahub_mlink.core.common.event.TokenExpiredEventBus
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkCommonDialog
import kr.co.meta_m.metahub_mlink.core.designsystem.component.NetworkOfflineOverlay
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MetahubMlinkTheme
import kr.co.meta_m.metahub_mlink.core.network.retry.NetworkMonitor
import kr.co.meta_m.metahub_mlink.core.ui.LocalScreenWidth
import kr.co.meta_m.metahub_mlink.core.ui.navigation.NavigationRoutes
import kr.co.meta_m.metahub_mlink.feature.consultations.ConsultationsScreen
import kr.co.meta_m.metahub_mlink.feature.customer.management.CustomerManagementScreen
import kr.co.meta_m.metahub_mlink.feature.login.LoginScreen
import kr.co.meta_m.metahub_mlink.feature.main.MainScreen
import kr.co.meta_m.metahub_mlink.feature.messages.MessagesScreen
import kr.co.meta_m.metahub_mlink.feature.permission.PermissionScreen
import kr.co.meta_m.metahub_mlink.feature.resend_files.ResendFilesScreen
import kr.co.meta_m.metahub_mlink.feature.settings.SettingsScreen
import kr.co.meta_m.metahub_mlink.feature.splash.SplashScreen
import timber.log.Timber

@Composable
fun MlinkApp(
    finishActivity: () -> Unit,
    initialMainRoute: String? = null,
    mainRouteEvents: Flow<String>? = null,
    networkMonitor: NetworkMonitor
) {
    val windowInfo = LocalWindowInfo.current
    val containerSize = windowInfo.containerSize
    val density = LocalDensity.current
    val screenWidthDp = with(density) { containerSize.width.toDp() }

    CompositionLocalProvider(
        LocalScreenWidth provides screenWidthDp
    ) {
        MetahubMlinkTheme {
            val navController = rememberNavController()
            var showAppFinishDialog by remember { mutableStateOf(false) }
            var showTokenExpiredDialog by remember { mutableStateOf(false) }
            var externalMainRoute by remember { mutableStateOf(initialMainRoute) }
            var isNetworkAvailable by remember { mutableStateOf(true) }
            
            LaunchedEffect(networkMonitor) {
                networkMonitor.networkAvailable.collect { available ->
                    isNetworkAvailable = available
                }
            }

            // 토큰 만료 이벤트 수신
            LaunchedEffect(Unit) {
                TokenExpiredEventBus.tokenExpiredEvent.collect {
                    showTokenExpiredDialog = true
                }
            }

            LaunchedEffect(mainRouteEvents) {
                mainRouteEvents?.let { flow ->
                    flow.collect { route ->
                        externalMainRoute = route
                        navigateToRoute(
                            navController = navController,
                            route = NavigationRoutes.MAIN.route,
                            clearBackStack = true
                        )
                    }
                }
            }

            val context = LocalContext.current
            
            NavHost(
                navController = navController,
                startDestination = NavigationRoutes.SPLASH.route,
                modifier = Modifier
            ) {
                composable(NavigationRoutes.SPLASH.route) {
                    SplashScreen(
                        onNavigationToLogin = {
                            navigateToRoute(
                                navController = navController,
                                route = NavigationRoutes.LOGIN.route,
                                clearBackStack = true
                            )
                        },
                        onNavigationToPermission = {
                            navigateToRoute(
                                navController = navController,
                                route = NavigationRoutes.PERMISSIONS.route
                            )
                        },
                        finishActivity = finishActivity
                    )
                }

                composable(NavigationRoutes.PERMISSIONS.route) {
                    PermissionScreen(
                        onCompleted = {
                            navController.navigateUp()
                        },
                        onNavigationBack = {
                            showAppFinishDialog = true
                        }
                    )
                }

                composable(NavigationRoutes.LOGIN.route) {
                    LoginScreen(
                        finishActivity = finishActivity,
                        onNavigationToMain = {
                            // 로그인 성공 시 FGS 시작 (세션 유지)
                            try {
                                ContextCompat.startForegroundService(
                                    context,
                                    Intent(context, AppKillDetectService::class.java)
                                )
                            } catch (e: Exception) {
                                Timber.e(e, "Failed to start AppKillDetectService FGS")
                            }
                            navigateToRoute(
                                navController = navController,
                                route = NavigationRoutes.MAIN.route,
                                clearBackStack = true
                            )
                        }
                    )
                }

                composable(NavigationRoutes.MAIN.route) { backStackEntry ->
                    val result =
                        backStackEntry.savedStateHandle
                            .get<String>(MAIN_ROUTE_NAVIGATE)
                            ?.let {
                                if (NavigationRoutes.isMainNavigationRoute(it)) {
                                    it
                                } else {
                                    null
                                }
                            }.also {
                                Timber.d("MAIN.route // savedStateHandle.result : $it")
                            }

                    MainScreen(
                        navigateMainRoute = result ?: externalMainRoute,
                        finishActivity = { showAppFinishDialog = true },
                        onNavigateTo = { route, clearBackStack ->
                            // 로그아웃 시 (LOGIN 화면으로 이동) FGS 중지
                            if (route == NavigationRoutes.LOGIN.route) {
                                try {
                                    context.stopService(
                                        Intent(context, AppKillDetectService::class.java)
                                    )
                                } catch (e: Exception) {
                                    Timber.e(e, "Failed to stop AppKillDetectService on logout")
                                }
                            }
                            navigateToRoute(
                                navController = navController,
                                route = route,
                                clearBackStack = clearBackStack
                            )
                        }
                    )

                    if (result?.isNotEmpty() == true) {
                        backStackEntry.savedStateHandle.remove<String>(MAIN_ROUTE_NAVIGATE)
                    }
                }

                composable(NavigationRoutes.CUSTOMER_MANAGEMENT.route) {
                    CustomerManagementScreen(
                        onNavigationBack = { navController.navigateUp() },
                        onNavigateMainTo = { route ->
                            navController.previousBackStackEntry?.savedStateHandle?.set(MAIN_ROUTE_NAVIGATE, route)
                            navController.navigateUp()
                        }
                    )
                }

                composable(NavigationRoutes.RESEND_FILES.route) {
                    ResendFilesScreen {
                        navController.navigateUp()
                    }
                }

                composable(NavigationRoutes.MESSAGES.route) {
                    MessagesScreen {
                        navController.navigateUp()
                    }
                }

                composable(NavigationRoutes.CONSULTATIONS.route) {
                    ConsultationsScreen {
                        navController.navigateUp()
                    }
                }

                composable(NavigationRoutes.SETTINGS.route) {
                    SettingsScreen {
                        navController.navigateUp()
                    }
                }

                composable(NavigationRoutes.LOG_VIEWER.route) {
                    kr.co.meta_m.metahub_mlink.ui.LogViewerScreen {
                        navController.navigateUp()
                    }
                }
            }

            if (showAppFinishDialog) {
                MlinkCommonDialog(
                    title = stringResource(R.string.app_common_dialog_title),
                    text = stringResource(R.string.app_finish_activity_text),
                    confirmButtonText = stringResource(R.string.app_common_dialog_confirm),
                    onConfirmButtonClick = finishActivity,
                    dismissButtonText = stringResource(R.string.app_common_dialog_cancel),
                    onDismissButtonClick = { showAppFinishDialog = false },
                    onDismissRequest = { showAppFinishDialog = false }
                )
            }

            // 토큰 만료 다이얼로그
            if (showTokenExpiredDialog) {
                MlinkCommonDialog(
                    title = stringResource(R.string.app_common_dialog_title),
                    text = stringResource(R.string.app_token_expired_text),
                    confirmButtonText = stringResource(R.string.app_common_dialog_confirm),
                    onConfirmButtonClick = {
                        showTokenExpiredDialog = false
                        navigateToRoute(
                            navController = navController,
                            route = NavigationRoutes.SPLASH.route,
                            clearBackStack = true
                        )
                    },
                    onDismissRequest = {
                        showTokenExpiredDialog = false
                        navigateToRoute(
                            navController = navController,
                            route = NavigationRoutes.SPLASH.route,
                            clearBackStack = true
                        )
                    }
                )
            }
            
            // 네트워크 끊김 오버레이
            NetworkOfflineOverlay(
                isNetworkAvailable = isNetworkAvailable,
                onRefreshClick = {
                    // 클릭 시 현재 네트워크 상태 다시 확인
                    isNetworkAvailable = networkMonitor.isCurrentlyConnected()
                }
            )
        }
    }
}

private fun navigateToRoute(
    navController: NavController,
    route: String,
    clearBackStack: Boolean = false
) {
    Timber.d("navigateToRoute // route : $route")
    if (NavigationRoutes.isNavigationRoute(route)) {
        navController.navigate(route) {
            launchSingleTop = true
            restoreState = true

            if (clearBackStack) {
                popUpTo(0) {
                    inclusive = true
                }
            }
        }
    }
}