package kr.co.meta_m.metahub_mlink.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkCheckBox
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkRadioButton
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MLinkTheme
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Line02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MetahubMlinkTheme

@Composable
fun FileListItem(
    fileName: String,
    modifier: Modifier = Modifier,
    checker: FileListItemChecker = FileListItemChecker.CheckBox,
    isChecked: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(50.dp)
                .clickable { onClick() }
                .padding(start = 8.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = fileName,
            modifier =
                Modifier
                    .weight(1f)
                    .padding(end = 13.dp),
            style = MLinkTheme.typography.robotoMedium14,
            maxLines = 1,
            overflow = TextOverflow.MiddleEllipsis
        )
        if (checker is FileListItemChecker.CheckBox) {
            MlinkCheckBox(
                checked = isChecked,
                modifier = Modifier.size(20.dp)
            )
        } else {
            MlinkRadioButton(
                checked = isChecked,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

sealed interface FileListItemChecker {
    object CheckBox : FileListItemChecker

    object RadioButton : FileListItemChecker
}

@DevicePreviews
@Composable
private fun FileListItemPreview() {
    val fileList =
        (1..20)
            .map {
                "$it: Mlink 20250610_1234567890.m4a"
            }.toList()

    MetahubMlinkTheme {
        Box(
            modifier =
                Modifier
                    .background(M_White)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
            ) {
                items(fileList.size) { index ->
                    FileListItem(
                        fileName = fileList[index],
                        onClick = {}
                    )
                    if (index < fileList.size - 1) {
                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = M_Line02
                        )
                    }
                }
            }
        }
    }
}