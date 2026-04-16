package kr.co.meta_m.metahub_mlink.feature.main

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MetahubMlinkTheme
import kr.co.meta_m.metahub_mlink.core.model.menu.Menu
import kr.co.meta_m.metahub_mlink.core.ui.DevicePreviews
import kr.co.meta_m.metahub_mlink.core.ui.navigation.NavigationRoutes
import kr.co.meta_m.metahub_mlink.feature.callhistory.CallHistoryScreen
import kr.co.meta_m.metahub_mlink.feature.customers.CustomersScreen
import kr.co.meta_m.metahub_mlink.feature.home.HomeScreen
import kr.co.meta_m.metahub_mlink.feature.main.ui.BottomNavigationBar
import kr.co.meta_m.metahub_mlink.feature.main.ui.NavigationDrawer
import kr.co.meta_m.metahub_mlink.feature.recorder.RecorderScreen
import kr.co.meta_m.metahub_mlink.feature.recordings.RecordingsScreen
import timber.log.Timber

@Composable
fun MainScreen(
    navigateMainRoute: String?,
    finishActivity: () -> Unit,
    onNavigateTo: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Timber.d("navigateMainRoute : $navigateMainRoute")

    val viewModel: MainViewModel = hiltViewModel()
    viewModel.menuData.collectAsStateWithLifecycle().value?.let {
        MainScreenContents(
            modifier = modifier,
            userName = it.userName,
            menuList = it.menuList,
            navigateMainRoute = navigateMainRoute,
            finishActivity = finishActivity,
            onNavigateTo = onNavigateTo,
            onLogout = { viewModel.logout() }
        )
    }
}

@Composable
private fun MainScreenContents(
    modifier: Modifier = Modifier,
    userName: String = "",
    menuList: List<Menu> = emptyList(),
    navigateMainRoute: String? = null,
    finishActivity: () -> Unit = {},
    onNavigateTo: (String, Boolean) -> Unit = { _, _ -> },
    onLogout: () -> Unit = {}
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    BackHandler(enabled = currentRoute == NavigationRoutes.HOME.route) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            finishActivity()
        }
    }

    LaunchedEffect(key1 = navigateMainRoute) {
        navigateMainRoute?.let {
            navController.navigate(it) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    fun handleNavigation(
        route: String,
        clearBackStack: Boolean = false
    ) {
        if (NavigationRoutes.isMainNavigationRoute(route)) {
            // MainScreen에서 관리하는 route인 경우
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        } else {
            // MainScreen 외부에서 관리하는 route인 경우
            onNavigateTo(route, clearBackStack)
        }
    }

    MetahubMlinkTheme {
        NavigationDrawer(
            menuList = menuList,
            drawerState = drawerState,
            scope = scope,
            onNavigateTo = { route, clearBackStack ->
                scope.launch {
                    drawerState.close()
                }
                handleNavigation(route, clearBackStack)
            },
            onLogout = onLogout
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Scaffold(
                    containerColor = M_White,
                    bottomBar = {
                        BottomNavigationBar(
                            currentRoute = currentRoute ?: NavigationRoutes.HOME.route
                        ) { route ->
                            navController.navigate(route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                ) { contentPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = NavigationRoutes.HOME.route,
                        modifier = modifier.padding(contentPadding)
                    ) {
                        composable(NavigationRoutes.HOME.route) {
                            HomeScreen(
                                userName = userName,
                                menuList = menuList.filter { it.mainMenuFlag },
                                onMenuOpen = {
                                    scope.launch { drawerState.open() }
                                },
                                onNavigateTo = { route ->
                                    handleNavigation(route)
                                },
                                onNavigateToLogViewer = {
                                    handleNavigation(NavigationRoutes.LOG_VIEWER.route)
                                }
                            )
                        }
                        composable(NavigationRoutes.CUSTOMERS.route) {
                            CustomersScreen {
                                handleNavigation(it)
                            }
                        }
                        composable(NavigationRoutes.CALL_HISTORY.route) {
                            CallHistoryScreen()
                        }
                        composable(NavigationRoutes.RECORDINGS.route) {
                            RecordingsScreen()
                        }
                        composable(NavigationRoutes.RECORDER.route) {
                            RecorderScreen()
                        }
                    }
                }
            }
        }
    }
}

@DevicePreviews
@Composable
private fun MainScreenPreview() {
    MetahubMlinkTheme {
        MainScreenContents()
    }
}