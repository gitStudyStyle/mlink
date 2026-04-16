package kr.co.meta_m.metahub_mlink.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kr.co.meta_m.metahub_mlink.core.designsystem.R
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MLinkTheme
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_B01
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_BG
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Blue01
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Text01
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MetahubMlinkTheme

@Composable
fun MlinkTabRow(
    modifier: Modifier = Modifier,
    tabs: @Composable () -> Unit
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(80.dp)
                .background(color = M_BG),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement =
            Arrangement.spacedBy(
                8.dp,
                Alignment.CenterHorizontally
            )
    ) {
        tabs()
    }
}

@Composable
fun MlinkTab(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    useLightBackground: Boolean = false,
    useAutoWidth: Boolean = false
) {
    val backgroundColor = if (selected) {
        if (useLightBackground) M_BG else M_Blue01
    } else {
        M_B01
    }
    
    val textColor = if (selected) {
        if (useLightBackground) M_Text01 else M_White
    } else {
        M_White
    }
    
    val widthModifier = if (useAutoWidth) {
        Modifier.wrapContentWidth()
    } else {
        Modifier.width(92.dp)
    }
    
    val paddingModifier = if (useAutoWidth) {
        Modifier.padding(horizontal = 16.dp, vertical = 5.5.dp)
    } else {
        Modifier.padding(vertical = 5.5.dp)
    }
    
    Text(
        text = title,
        style = MLinkTheme.typography.notoSansMedium14,
        color = textColor,
        maxLines = 1,
        textAlign = TextAlign.Center,
        modifier =
            modifier
                .then(widthModifier)
                .background(
                    color = backgroundColor,
                    shape = RoundedCornerShape(75.dp)
                ).clip(RoundedCornerShape(75.dp))
                .clickable {
                    onClick()
                }
                .then(paddingModifier)
    )
}

@Preview
@Composable
private fun MlinkTabsPreview() {
    MetahubMlinkTheme {
        val titles =
            listOf(
                R.string.core_designsystem_tab_all,
                R.string.core_designsystem_tab_normal,
                R.string.core_designsystem_tab_face_to_face
            )

        var tabSelectedState by remember { mutableIntStateOf(0) }

        MlinkTabRow {
            titles.forEachIndexed { index, titleId ->
                MlinkTab(
                    title = stringResource(titleId),
                    selected = index == tabSelectedState,
                    onClick = { tabSelectedState = index }
                )
            }
        }
    }
}