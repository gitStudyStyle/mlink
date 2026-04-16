package kr.co.meta_m.metahub_mlink.feature.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MLinkTheme
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Blue01
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Text01
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Text02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MetahubMlinkTheme
import kr.co.meta_m.metahub_mlink.core.model.menu.Menu
import kr.co.meta_m.metahub_mlink.core.ui.DevicePreviews
import kr.co.meta_m.metahub_mlink.core.ui.LocalScreenWidth
import kr.co.meta_m.metahub_mlink.core.ui.ScreenSize
import kr.co.meta_m.metahub_mlink.core.ui.getMlinkLogoSpannableString
import kr.co.meta_m.metahub_mlink.feature.home.ui.HomeMenuItem

private const val GRID_CELL_NORMAL_SCREEN_COUNT = 2
private const val GRID_CELL_LARGE_SCREEN_COUNT = 3

@Composable
fun HomeScreen(
    userName: String,
    menuList: List<Menu>,
    onMenuOpen: () -> Unit,
    onNavigateTo: (String) -> Unit,
    onNavigateToLogViewer: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val viewModel: HomeViewModel = hiltViewModel()
    val companyName by viewModel.companyName.collectAsStateWithLifecycle()

    HomeScreenContents(
        modifier = modifier,
        userName = userName,
        companyName = companyName,
        menuList = menuList,
        onMenuOpen = onMenuOpen,
        onNavigateTo = onNavigateTo,
        onNavigateToLogViewer = onNavigateToLogViewer
    )
}

@Composable
private fun HomeScreenContents(
    modifier: Modifier = Modifier,
    userName: String = "",
    companyName: String = "",
    menuList: List<Menu> = emptyList(),
    onMenuOpen: () -> Unit = {},
    onNavigateTo: (String) -> Unit = {},
    onNavigateToLogViewer: () -> Unit = {}
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(M_White)
    ) {
        HomeTopAppBar(
            onMenuOpen = onMenuOpen,
            onNavigateToLogViewer = onNavigateToLogViewer
        )

        UserName(userName = userName)

        HomeMenuList(
            menuList = menuList,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
        ) { onNavigateTo(it) }

        AppName(companyName = companyName)
    }
}

@Composable
private fun HomeTopAppBar(
    onMenuOpen: () -> Unit,
    onNavigateToLogViewer: () -> Unit = {}
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(start = 28.dp, end = 21.8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = getMlinkLogoSpannableString(),
            modifier =
                Modifier
                    .padding(top = 22.dp),
            style = MLinkTheme.typography.robotoBold26
        )
        Row(
            modifier =
                Modifier
                    .fillMaxHeight(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            // 로그 확인 버튼
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "로그",
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onNavigateToLogViewer() },
                tint = M_Blue01
            )
            Image(
                painter = painterResource(R.drawable.feature_home_alarm_ic),
                contentDescription = null,
                modifier =
                    Modifier
                        .size(24.dp)
            )
            Image(
                painter = painterResource(R.drawable.feature_home_menu_ic),
                contentDescription = null,
                modifier =
                    Modifier
                        .size(16.4.dp)
                        .clickable {
                            onMenuOpen()
                        }
            )
        }
    }
}

@Composable
private fun UserName(userName: String) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(top = 31.dp)
                .padding(horizontal = 27.dp)
    ) {
        Text(
            text = userName,
            modifier = Modifier.weight(1f, fill = false),
            maxLines = 1,
            overflow = TextOverflow.MiddleEllipsis,
            style = MLinkTheme.typography.notoSansSemibold18,
            color = M_Text01
        )
        Text(
            text = stringResource(R.string.feature_home_user_name_postfix),
            style = MLinkTheme.typography.notoSansMedium18,
            color = M_Text01
        )
        Text(
            text = stringResource(R.string.feature_home_greeting),
            modifier = Modifier.padding(start = 18.dp),
            style = MLinkTheme.typography.notoSansRegular18,
            color = M_Text02
        )
    }
}

@Composable
private fun HomeMenuList(
    menuList: List<Menu>,
    modifier: Modifier = Modifier,
    onNavigateTo: (String) -> Unit = {}
) {
    val screenWidthDp = LocalScreenWidth.current
    val gridColumns =
        if (ScreenSize.isTablet(screenWidthDp)) {
            GRID_CELL_LARGE_SCREEN_COUNT
        } else {
            GRID_CELL_NORMAL_SCREEN_COUNT
        }

    LazyVerticalGrid(
        columns = GridCells.Fixed(gridColumns),
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 21.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        items(menuList) { menuItem ->
            HomeMenuItem(
                menuName = menuItem.menuName,
                menuIconUrl = menuItem.menuIconUrl
            ) {
                onNavigateTo(menuItem.menuRoute)
            }
        }
    }
}

@Composable
private fun AppName(companyName: String) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(53.dp)
                .background(
                    color = M_Blue01,
                    shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
                )
                .padding(horizontal = 30.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
    ) {
        Text(
            text = companyName.ifEmpty { stringResource(R.string.feature_home_default_company_name) },
            modifier = Modifier.weight(1f, fill = false),
            style = MLinkTheme.typography.robotoBold20,
            color = M_White,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1
        )
        Text(
            text = getMlinkLogoSpannableString(isWhiteLogo = true),
            style = MLinkTheme.typography.robotoBold20,
            maxLines = 1
        )
    }
}

@DevicePreviews
@Composable
private fun HomeScreenPreview() {
    val menuList =
        listOf(
            Menu(
                menuName = "메뉴1",
                menuIconUrl = "",
                menuRoute = ""
            ),
            Menu(
                menuName = "메뉴2",
                menuIconUrl = "",
                menuRoute = ""
            ),
            Menu(
                menuName = "메뉴3",
                menuIconUrl = "",
                menuRoute = ""
            ),
            Menu(
                menuName = "메뉴4",
                menuIconUrl = "",
                menuRoute = ""
            )
        )

    MetahubMlinkTheme {
        HomeScreenContents(
            userName = "메타엠",
            menuList = menuList,
            onMenuOpen = {},
            onNavigateTo = {}
        )
    }
}