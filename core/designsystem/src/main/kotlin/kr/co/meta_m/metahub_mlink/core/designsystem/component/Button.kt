package kr.co.meta_m.metahub_mlink.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MLinkTheme
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Black
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Blue01
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Blue02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Line01
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MetahubMlinkTheme

@Composable
fun MlinkButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = M_Blue01,
    content: @Composable RowScope.() -> Unit
) {
    TextButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(0.dp),
        colors =
            ButtonDefaults.textButtonColors(
                containerColor = containerColor,
                disabledContainerColor = M_Line01,
                contentColor = M_White,
                disabledContentColor = M_Black
            ),
        content = content
    )
}

@Preview
@Composable
private fun MlinkButtonPreview() {
    MetahubMlinkTheme {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .background(Color.White)
                    .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            MlinkButton(
                onClick = {},
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(52.dp)
            ) {
                Text(
                    text = "확인",
                    style = MLinkTheme.typography.notoSansSemibold16
                )
            }

            MlinkButton(
                onClick = {},
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                enabled = false
            ) {
                Text(
                    text = "확인",
                    style = MLinkTheme.typography.notoSansSemibold16
                )
            }

            MlinkButton(
                onClick = {},
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                containerColor = M_Blue02
            ) {
                Text(
                    text = "로그인",
                    style = MLinkTheme.typography.notoSansMedium20
                )
            }

            MlinkButton(
                onClick = {},
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                containerColor = M_Blue02,
                enabled = false
            ) {
                Text(
                    text = "로그인",
                    style = MLinkTheme.typography.notoSansMedium20
                )
            }
        }
    }
}