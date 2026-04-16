package kr.co.meta_m.metahub_mlink.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kr.co.meta_m.metahub_mlink.core.designsystem.R
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MLinkTheme
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_BG
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Text02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MetahubMlinkTheme

@Composable
fun MlinkLabel(
    title: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(39.dp)
                .background(color = M_BG)
    ) {
        Text(
            text = title,
            modifier = Modifier.align(Alignment.Center),
            style = MLinkTheme.typography.notoSansMedium16,
            color = M_Text02
        )
    }
}

@Preview
@Composable
private fun MlinkLabelPreview() {
    MetahubMlinkTheme {
        Column(
            modifier =
                Modifier
                    .background(color = M_White)
                    .padding(10.dp)
        ) {
            MlinkLabel(
                stringResource(R.string.core_designsystem_string_holder)
            )
        }
    }
}