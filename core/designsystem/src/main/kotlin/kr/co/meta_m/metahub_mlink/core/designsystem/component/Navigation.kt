package kr.co.meta_m.metahub_mlink.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kr.co.meta_m.metahub_mlink.core.designsystem.R
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MLinkTheme
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_BG
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Black
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Blue02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Gray
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Text02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MetahubMlinkTheme

@Composable
fun MlinkNavigationBar(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Box(
        modifier =
            modifier
                .navigationBarsPadding()
                .fillMaxWidth()
                .height(80.dp)
                .background(M_White)
    ) {
        NavigationBar(
            modifier =
                Modifier.padding(horizontal = 11.dp),
            containerColor = M_White,
            tonalElevation = 0.dp,
            content = content
        )

        HorizontalDivider(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(0.5.dp),
            color = M_Gray
        )
    }
}

@Composable
fun RowScope.MlinkNavigationBarItem(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    label: @Composable () -> Unit
) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        icon = icon,
        label = label,
        colors =
            NavigationBarItemDefaults.colors(
                selectedTextColor = M_Black,
                unselectedTextColor = M_Text02,
                indicatorColor = M_Blue02,
                selectedIconColor = M_White,
                unselectedIconColor = M_Black
            )
    )
}

@Preview
@Composable
private fun MainNavigationBarPreview() {
    val items =
        listOf(
            R.string.core_designsystem_navigation_home,
            R.string.core_designsystem_navigation_customers,
            R.string.core_designsystem_navigation_calls,
            R.string.core_designsystem_navigation_recordings,
            R.string.core_designsystem_navigation_recorder
        )
    val resourceList =
        listOf(
            R.drawable.core_designsystem_ic_navigation_home,
            R.drawable.core_designsystem_ic_navigation_customers,
            R.drawable.core_designsystem_ic_navigation_call_history,
            R.drawable.core_designsystem_ic_navigation_recordings,
            R.drawable.core_designsystem_ic_navigation_recorder
        )
    MetahubMlinkTheme {
        var selectedItemIndex by remember { mutableIntStateOf(0) }
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(color = M_BG)
        ) {
            MlinkTopAppBar(stringResource(R.string.core_designsystem_string_holder))

            MlinkLabel(stringResource(R.string.core_designsystem_string_holder))

            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(color = M_White)
            )

            MlinkNavigationBar {
                items.forEachIndexed { index, item ->
                    MlinkNavigationBarItem(
                        icon = {
                            Icon(
                                painter = painterResource(resourceList[index]),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(items[index]),
                                style = MLinkTheme.typography.notoSansMedium12
                            )
                        },
                        selected = index == selectedItemIndex,
                        onClick = {
                            selectedItemIndex = index
                        }
                    )
                }
            }
        }
    }
}