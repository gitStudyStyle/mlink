package kr.co.meta_m.metahub_mlink.feature.main.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkNavigationBar
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkNavigationBarItem
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MLinkTheme
import kr.co.meta_m.metahub_mlink.core.ui.navigation.NavigationRoutes
import kr.co.meta_m.metahub_mlink.feature.main.R

@Composable
internal fun BottomNavigationBar(
    currentRoute: String = NavigationRoutes.HOME.route,
    onClick: (String) -> Unit
) {
    val navigationItem =
        NavigationRoutes.MainNavigationRoutes.map { navigationRoute ->
            NavigationItem(
                route = navigationRoute.route,
                icon =
                    when (navigationRoute) {
                        NavigationRoutes.HOME -> R.drawable.feature_main_ic_navigation_home
                        NavigationRoutes.CUSTOMERS -> R.drawable.feature_main_ic_navigation_customers
                        NavigationRoutes.CALL_HISTORY -> R.drawable.feature_main_ic_navigation_call_history
                        NavigationRoutes.RECORDINGS -> R.drawable.feature_main_ic_navigation_recordings
                        else -> R.drawable.feature_main_ic_navigation_recorder
                    },
                label =
                    when (navigationRoute) {
                        NavigationRoutes.HOME -> R.string.feature_main_navigation_home
                        NavigationRoutes.CUSTOMERS -> R.string.feature_main_navigation_customers
                        NavigationRoutes.CALL_HISTORY -> R.string.feature_main_navigation_call_history
                        NavigationRoutes.RECORDINGS -> R.string.feature_main_navigation_recordings
                        else -> R.string.feature_main_navigation_recorder
                    }
            )
        }

    MlinkNavigationBar {
        navigationItem.forEachIndexed { index, item ->
            MlinkNavigationBarItem(
                icon = {
                    Icon(
                        painter = painterResource(item.icon),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                label = {
                    Text(
                        text = stringResource(item.label),
                        style = MLinkTheme.typography.notoSansMedium12
                    )
                },
                selected = currentRoute == item.route,
                onClick = { onClick(item.route) }
            )
        }
    }
}

private data class NavigationItem(
    val route: String,
    @param:DrawableRes val icon: Int,
    @param:StringRes val label: Int
)