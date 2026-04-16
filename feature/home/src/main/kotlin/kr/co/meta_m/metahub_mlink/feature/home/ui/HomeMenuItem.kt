package kr.co.meta_m.metahub_mlink.feature.home.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.rememberAsyncImagePainter
import coil3.request.ImageRequest
import coil3.size.Size
import coil3.svg.SvgDecoder
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MLinkTheme
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_BG
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Text01
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MetahubMlinkTheme
import kr.co.meta_m.metahub_mlink.feature.home.R

private const val MENU_ICON_ORIGIN_SIZE_PX = 50

@Composable
internal fun HomeMenuItem(
    menuName: String,
    menuIconUrl: String = "",
    onClickItem: () -> Unit = {}
) {
    Box(
        modifier =
            Modifier
                .aspectRatio(147f / 139f)
                .fillMaxWidth()
                .background(
                    color = M_BG,
                    shape = RoundedCornerShape(size = 20.dp)
                )
                .clip(RoundedCornerShape(size = 20.dp))
                .clickable { onClickItem() }
                .padding(
                    top = 19.dp,
                    start = 17.dp,
                    end = 16.dp,
                    bottom = 15.dp
                )
    ) {
        val isPreview = LocalInspectionMode.current

        Text(
            text = menuName,
            style = MLinkTheme.typography.notoSansMedium16,
            color = M_Text01
        )

        Image(
            painter =
                if (isPreview) {
                    painterResource(R.drawable.feature_home_menu_placeholder)
                } else {
                    rememberAsyncImagePainter(
                        ImageRequest
                            .Builder(LocalContext.current)
                            .data(menuIconUrl)
                            .size(Size.ORIGINAL)
                            .decoderFactory { result, options, _ ->
                                SvgDecoder(
                                    source = result.source,
                                    options =
                                        options.copy(
                                            size =
                                                Size(
                                                    width = MENU_ICON_ORIGIN_SIZE_PX * 3,
                                                    height = MENU_ICON_ORIGIN_SIZE_PX * 3
                                                )
                                        )
                                )
                            }
                            .build()
                    )
                },
            contentDescription = null,
            modifier =
                Modifier
                    .align(Alignment.BottomEnd)
                    .fillMaxSize(0.4f)
                    .aspectRatio(1f)
        )
    }
}

@Preview
@Composable
private fun HomeMenuItemPreview() {
    MetahubMlinkTheme {
        Box(
            modifier =
                Modifier
                    .background(M_White)
                    .padding(20.dp)
        ) {
            HomeMenuItem(
                menuName = stringResource(R.string.feature_home_greeting)
            ) {}
        }
    }
}