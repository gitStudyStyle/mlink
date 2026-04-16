package kr.co.meta_m.metahub_mlink.feature.messages.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MLinkTheme
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_BG
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Line01
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Text01
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Text02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MetahubMlinkTheme
import kr.co.meta_m.metahub_mlink.core.model.message.MessageHistoryItem
import kr.co.meta_m.metahub_mlink.core.model.message.MessageType

@Composable
internal fun MessageItem(
    message: MessageHistoryItem,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    onClick: () -> Unit
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .height(if (message.msgType == MessageType.SMS.type) 135.dp else 284.dp)
                .background(
                    color = if (isSelected) M_BG else M_White,
                    shape = RoundedCornerShape(10.dp)
                )
                .clip(RoundedCornerShape(10.dp))
                .border(
                    width = 1.dp,
                    color = M_Line01,
                    shape = RoundedCornerShape(10.dp)
                )
                .clickable {
                    onClick()
                }
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        top = 11.dp,
                        start = 13.dp,
                        end = 11.dp
                    )
        ) {
            Text(
                text = message.destNumber,
                modifier =
                    Modifier
                        .weight(1f),
                style = MLinkTheme.typography.notoSansRegular16,
                color = M_Text01,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = message.sendTime,
                modifier =
                    Modifier
                        .padding(
                            start = 10.dp,
                            top = 1.dp
                        ),
                style = MLinkTheme.typography.robotoMedium13,
                color = M_Text02
            )
        }

        Text(
            text = message.msg,
            modifier =
                Modifier
                    .padding(
                        start = 13.dp,
                        top = 17.dp,
                        end = 16.dp,
                        bottom = 20.dp
                    ),
            style = MLinkTheme.typography.notoSansRegular14,
            color = M_Text02,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview
@Composable
private fun MessageItemPreview() {
    MetahubMlinkTheme {
        Column(
            modifier =
                Modifier
                    .background(M_White)
                    .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MessageItem(
                message =
                    MessageHistoryItem(
                        sendTime = "2025.06.12  12:00:00",
                        sendNumber = "1588-0184",
                        destNumber = "1588-0184",
                        msgType = MessageType.SMS.type,
                        subject = "",
                        msg =
                            "[Web 발신] \n" +
                                    "엠링크를  이용해주시는 고객님께 감사드립니다.\n" +
                                    "판매자로부터 직거래를 요청받는 경우 각별한 주의를 부탁드립니다.\n" +
                                    "\n" +
                                    "직거래를 하는 경우 안전거래를 보장하는 “구매자보호시스템”의 보호를 받을 수 없습니다.\n" +
                                    "\n" +
                                    "안전한 거래를 위해 최선을 다하는 엠링크가 되겠습니다.",
                        senderNm = ""
                    )
            ) {
            }

//            MessageItem(
//                message =
//                    Message(
//                        id = 2L,
//                        address = "1588-0184",
//                        date = "2025.06.12  12:00:00",
//                        content =
//                            "[Web 발신] \n" +
//                                    "엠링크를  이용해주시는 고객님께 감사드립니다.\n" +
//                                    "판매자로부터 직거래를 요청받는 경우 각별한 주의를 부탁드립니다.\n" +
//                                    "\n" +
//                                    "직거래를 하는 경우 안전거래를 보장하는 “구매자보호시스템”의 보호를 받을 수 없습니다.\n" +
//                                    "\n" +
//                                    "안전한 거래를 위해 최선을 다하는 엠링크가 되겠습니다.",
//                        type = MessageType.MMS
//                    ),
//                isSelected = true
//            ) {
//            }
//
//            MessageItem(
//                message =
//                    Message(
//                        id = 3L,
//                        address = "1588-0184",
//                        date = "2025.06.12  12:00:00",
//                        content =
//                            "[Web 발신] \n" +
//                                    "엠링크를  이용해주시는 고객님께 감사드립니다.\n" +
//                                    "판매자로부터 직거래를 요청받는 경우 각별한 주의를 부탁드립니다.\n" +
//                                    "\n" +
//                                    "직거래를 하는 경우 안전거래를 보장하는 “구매자보호시스템”의 보호를 받을 수 없습니다.\n" +
//                                    "\n" +
//                                    "안전한 거래를 위해 최선을 다하는 엠링크가 되겠습니다.",
//                        type = MessageType.MMS
//                    )
//            ) {
//            }
        }
    }
}