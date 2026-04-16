package kr.co.meta_m.metahub_mlink.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kr.co.meta_m.metahub_mlink.core.designsystem.R
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MLinkTheme
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_BG
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MetahubMlinkTheme

@Composable
fun MlinkTopAppBar(
    title: String,
    isShowNavigationIcon: Boolean = false,
    modifier: Modifier = Modifier,
    color: Color = M_White,
    onNavigationClick: () -> Unit = {}
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(60.dp)
                .background(color = color)
                .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isShowNavigationIcon) {
            Image(
                painter = painterResource(R.drawable.core_designsystem_ic_topappbar_arrow_back),
                contentDescription = null,
                modifier =
                    Modifier
                        .padding(end = 16.dp)
                        .size(28.dp)
                        .clickable {
                            onNavigationClick()
                        },
                contentScale = ContentScale.FillBounds
            )
        }

        Text(
            text = title,
            style = MLinkTheme.typography.notoSansMedium18
        )
    }
}

@Preview
@Composable
private fun MlinkTopAppBarPreview() {
    MetahubMlinkTheme {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .background(M_BG)
                    .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MlinkTopAppBar(
                title = stringResource(R.string.core_designsystem_string_holder),
                onNavigationClick = {}
            )

            MlinkTopAppBar(
                title = stringResource(R.string.core_designsystem_string_holder),
                isShowNavigationIcon = true,
                onNavigationClick = {}
            )
        }
    }
}