package kr.co.meta_m.metahub_mlink.feature.messages.ui

import android.os.Build
import android.telephony.SmsManager
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import kotlinx.coroutines.flow.flowOf
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkButton
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MLinkTheme
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.MetahubMlinkTheme
import kr.co.meta_m.metahub_mlink.core.model.message.MessageHistoryItem
import kr.co.meta_m.metahub_mlink.core.ui.DevicePreviews
import kr.co.meta_m.metahub_mlink.core.ui.MlinkEmptyView
import kr.co.meta_m.metahub_mlink.feature.messages.R
import timber.log.Timber

@Composable
fun MessageList(
    modifier: Modifier = Modifier,
    pagingItems: LazyPagingItems<MessageHistoryItem>,
    onItemSelected: (MessageHistoryItem) -> Unit = {},
    onSendMessage: (MessageHistoryItem) -> Unit = {}
) {
    val context = LocalContext.current
    var selectedIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    Box(
        modifier =
            modifier
                .background(M_White)
    ) {
        if (pagingItems.itemCount == 0) {
            MlinkEmptyView()
        } else {
            Column {
                LazyColumn(
                    modifier =
                        Modifier
                            .weight(1f, fill = false)
                ) {
                    items(pagingItems.itemCount) { index ->
                        val message = pagingItems[index]
                        if (message != null) {
                            val isSelected = (index == selectedIndex)
                            MessageItem(
                                message = message,
                                isSelected = isSelected,
                                modifier = Modifier
                            ) {
                                selectedIndex = if (isSelected) null else index
                                onItemSelected(message)
                            }
                        }
                    }
                }
                if (selectedIndex != null) {
                    MlinkButton(
                        onClick = {
                            val message = selectedIndex?.let { pagingItems[it] }
                            message?.let { selectedMessage ->
                                val destNumber = selectedMessage.destNumber
                                if (destNumber.isNotEmpty()) {
                                    val smsManager =
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                            context.getSystemService(SmsManager::class.java)
                                        } else {
                                            SmsManager.getDefault()
                                        }

                                    runCatching {
                                        val parts = smsManager.divideMessage(selectedMessage.msg)
                                        if (parts.size > 1) {
                                            smsManager.sendMultipartTextMessage(
                                                selectedMessage.destNumber,
                                                null,
                                                parts,
                                                null,
                                                null
                                            )
                                        } else {
                                            smsManager.sendTextMessage(
                                                selectedMessage.destNumber,
                                                null,
                                                selectedMessage.msg,
                                                null,
                                                null
                                            )
                                        }
                                        onSendMessage(selectedMessage)
                                        selectedIndex = null
                                        Toast
                                            .makeText(
                                                context,
                                                R.string.feature_messages_send_complete,
                                                Toast.LENGTH_SHORT
                                            ).show()
                                    }.onFailure { Timber.e(it, "sendMessage failed") }
                                } else {
                                    Timber.e("sendMessage failed // destNumber is empty")
                                    Toast
                                        .makeText(
                                            context,
                                            R.string.feature_messages_empty_destination_number,
                                            Toast.LENGTH_SHORT
                                        ).show()
                                }
                            }
                        },
                        modifier =
                            Modifier
                                .padding(
                                    horizontal = 20.dp,
                                    vertical = 14.dp
                                )
                                .fillMaxWidth()
                                .height(52.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.feature_messages_send_message),
                            style = MLinkTheme.typography.notoSansSemibold16,
                            color = M_White
                        )
                    }
                }
            }
        }
    }
}

@DevicePreviews
@Composable
private fun MMSMessagesScreenPreview() {
    MetahubMlinkTheme {
        val emptyList = flowOf(PagingData.empty<MessageHistoryItem>()).collectAsLazyPagingItems()
        MessageList(
            pagingItems = emptyList
        )
    }
}