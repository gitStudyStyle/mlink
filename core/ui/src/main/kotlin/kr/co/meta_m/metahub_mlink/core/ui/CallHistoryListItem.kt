package kr.co.meta_m.metahub_mlink.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kr.co.meta_m.metahub_mlink.core.common.util.formatTimestamp
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkRadioButton
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MLinkTheme
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Blue02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Gray
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Line02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Text01
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Text02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MetahubMlinkTheme
import kr.co.meta_m.metahub_mlink.core.model.call.CallHistoryItem

@Composable
fun CallHistoryListItem(
    callHistory: CallHistoryItem,
    modifier: Modifier = Modifier,
    isChecked: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier =
            modifier
                .clickable { onClick() }
                .fillMaxWidth()
                .height(50.dp)
                .padding(start = 6.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(0.5f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = callHistory.phoneNumber.toPhoneNumberFormat(),
                style = MLinkTheme.typography.robotoRegular14,
                color = M_Text01
            )
            Text(
                text = formatTimestamp(callHistory.callEndDate),
                modifier = Modifier.padding(top = 3.dp),
                style = MLinkTheme.typography.robotoLight12,
                color = M_Text02
            )
        }
        Row(
            modifier = Modifier.weight(0.5f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = callHistory.userName,
                style = MLinkTheme.typography.notoSansLight13,
                color = M_Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(80.dp)
            )
            Spacer(
                modifier = Modifier.weight(1f)
            )
            Text(
                text = if (callHistory.callInOut == "I") "IN" else "OUT",
                style = MLinkTheme.typography.robotoRegular13,
                color = M_Blue02
            )
            Spacer(
                modifier = Modifier.weight(1f)
            )
            MlinkRadioButton(
                checked = isChecked,
                modifier =
                    Modifier
                        .size(20.dp)
            )
        }
    }
}

@DevicePreviews
@Composable
private fun CallHistoryListItemPreview() {
    val callHistoryList =
        (1..50)
            .map {
                CallHistoryItem(
                    phoneNumber = "010-1234-5678",
                    userName = "메타엠",
                    callInOut = "I",
                    callStartDate = "",
                    callEndDate = "20250811134023",
                    custId = "custId"
                )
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
                items(callHistoryList.size) { index ->
                    CallHistoryListItem(
                        callHistory = callHistoryList[index],
                        onClick = {}
                    )
                    if (index < callHistoryList.size - 1) {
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