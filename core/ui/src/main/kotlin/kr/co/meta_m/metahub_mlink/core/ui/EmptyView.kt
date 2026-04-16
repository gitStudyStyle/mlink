package kr.co.meta_m.metahub_mlink.core.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MLinkTheme
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MetahubMlinkTheme

@Composable
fun MlinkEmptyView(
    @StringRes descriptionResId: Int = R.string.core_ui_empty_list
) {
    Box(
        modifier =
            Modifier
                .fillMaxSize()
    ) {
        Text(
            text = stringResource(descriptionResId),
            modifier =
                Modifier.align(Alignment.Center),
            textAlign = TextAlign.Center,
            style = MLinkTheme.typography.notoSansMedium20
        )
    }
}

@DevicePreviews
@Composable
private fun MlinkEmptyListScreenPreview() {
    MetahubMlinkTheme {
        MlinkEmptyView()
    }
}