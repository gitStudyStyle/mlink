package kr.co.meta_m.metahub_mlink.feature.main.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.DrawerState
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MLinkTheme
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Text01
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.model.menu.Menu
import kr.co.meta_m.metahub_mlink.core.ui.LocalScreenWidth
import kr.co.meta_m.metahub_mlink.core.ui.ScreenSize
import kr.co.meta_m.metahub_mlink.core.ui.navigation.NavigationRoutes
import kr.co.meta_m.metahub_mlink.core.ui.noRippleClickable
import kr.co.meta_m.metahub_mlink.feature.main.R

@Composable
internal fun NavigationDrawer(
    menuList: List<Menu> = emptyList(),
    drawerState: DrawerState,
    scope: CoroutineScope,
    onNavigateTo: (String, Boolean) -> Unit,
    onLogout: () -> Unit = {},
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl
    ) {
        val screenWidthDp = LocalScreenWidth.current
        val drawerWidth =
            if (ScreenSize.isTablet(screenWidthDp)) {
                screenWidthDp.times(0.4f)
            } else {
                screenWidthDp.times(0.6f)
            }

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Column(
                        modifier =
                            Modifier
                                .width(drawerWidth)
                                .fillMaxHeight()
                                .noRippleClickable {}
                                .background(M_White)
                                .safeContentPadding()
                                .padding(horizontal = 24.dp)
                                .padding(top = 21.dp)
                    ) {
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.feature_main_menu_title),
                                style = MLinkTheme.typography.notoSansMedium20,
                                color = M_Text01
                            )
                            Icon(
                                painter = painterResource(R.drawable.feature_main_ic_menu_close),
                                contentDescription = null,
                                modifier =
                                    Modifier
                                        .size(28.dp)
                                        .clickable {
                                            scope.launch { drawerState.close() }
                                        }
                            )
                        }

                        LazyColumn(
                            modifier =
                                Modifier
                                    .padding(top = 65.dp)
                                    .fillMaxWidth()
                                    .weight(0.7f),
                            verticalArrangement = Arrangement.spacedBy(26.dp)
                        ) {
                            itemsIndexed(menuList) { index, menu ->
                                Text(
                                    text = menu.menuName,
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .clickable { onNavigateTo(menu.menuRoute, false) },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MLinkTheme.typography.notoSansMedium18,
                                    color = M_Text01
                                )
                            }
                        }

                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .weight(0.3f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.feature_main_menu_logout),
                                modifier =
                                    Modifier
                                        .clickable {
                                            onLogout()
                                            onNavigateTo(NavigationRoutes.LOGIN.route, true)
                                        },
                                textDecoration = TextDecoration.Underline,
                                style = MLinkTheme.typography.notoSansMedium16,
                                color = M_Text01
                            )
                        }
                    }
                }
            },
            gesturesEnabled = drawerState.isOpen
        ) {
            content()
        }
    }
}