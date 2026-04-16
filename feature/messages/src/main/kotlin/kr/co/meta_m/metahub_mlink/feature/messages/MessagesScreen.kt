package kr.co.meta_m.metahub_mlink.feature.messages

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import androidx.annotation.RequiresPermission
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import kotlinx.coroutines.launch
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkTab
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkTabRow
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkTopAppBar
import kr.co.meta_m.metahub_mlink.core.designsystem.component.SingleScreenSurface
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.model.message.MessageHistoryItem
import kr.co.meta_m.metahub_mlink.feature.messages.ui.MessageList

private const val TAB_INDEX_SMS = 0

@Composable
fun MessagesScreen(
    modifier: Modifier = Modifier,
    onNavigationBack: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: MessagesViewModel = hiltViewModel()
    val myNumber = remember { readLine1Number(context) ?: "" }
    SingleScreenSurface(
        modifier = modifier
    ) {
        val smsPaging = viewModel.smsPaging.collectAsLazyPagingItems()
        val lmsPaging = viewModel.lmsPaging.collectAsLazyPagingItems()
        MessagesScreenContents(
            smsPaging = smsPaging,
            lmsPaging = lmsPaging,
            onNavigationBack = onNavigationBack
        ) {
            viewModel.sendMessageLog(myNumber, it)
        }
    }
}

@Composable
private fun MessagesScreenContents(
    smsPaging: LazyPagingItems<MessageHistoryItem>,
    lmsPaging: LazyPagingItems<MessageHistoryItem>,
    onNavigationBack: () -> Unit = {},
    onSendMessage: (MessageHistoryItem) -> Unit = {}
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(M_White)
    ) {
        val coroutineScope = rememberCoroutineScope()
        val tabs = stringArrayResource(R.array.feature_messages_tabs)
        val pagerState =
            rememberPagerState(
                pageCount = { tabs.size },
                initialPageOffsetFraction = 0f,
                initialPage = 0
            )
        val tabIndex = pagerState.currentPage

        MlinkTopAppBar(
            title = stringResource(R.string.feature_messages_title),
            isShowNavigationIcon = true
        ) {
            onNavigationBack()
        }

        MlinkTabRow {
            tabs.forEachIndexed { index, title ->
                MlinkTab(
                    title = title,
                    selected = index == tabIndex,
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(index)
                        }
                    }
                )
            }
        }

        MessagesPager(
            pagerState = pagerState,
            smsPaging = smsPaging,
            lmsPaging = lmsPaging,
            modifier = Modifier.weight(1f)
        ) {
            onSendMessage(it)
        }
    }
}

@Composable
private fun MessagesPager(
    pagerState: PagerState,
    smsPaging: LazyPagingItems<MessageHistoryItem>,
    lmsPaging: LazyPagingItems<MessageHistoryItem>,
    modifier: Modifier = Modifier,
    onSendMessage: (MessageHistoryItem) -> Unit = {}
) {
    HorizontalPager(
        state = pagerState,
        modifier = modifier
    ) { pageIndex ->
        if (pageIndex == TAB_INDEX_SMS) {
            MessageList(pagingItems = smsPaging) {
                onSendMessage(it)
            }
        } else {
            MessageList(pagingItems = lmsPaging) {
                onSendMessage(it)
            }
        }
    }
}

@RequiresPermission(Manifest.permission.READ_PHONE_STATE)
@SuppressLint("HardwareIds")
private fun readLine1Number(context: Context): String? {
    val telephonyManager =
        context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
    val subManager =
        if (Build.VERSION.SDK_INT > -Build.VERSION_CODES.LOLLIPOP_MR1) {
            context.getSystemService(SubscriptionManager::class.java)
        } else {
            null
        }
    val subId = subManager?.activeSubscriptionInfoList?.firstOrNull()?.subscriptionId

    val targetTelephonyManager =
        if (subId != null) {
            telephonyManager.createForSubscriptionId(subId)
        } else {
            telephonyManager
        }

    val digits = targetTelephonyManager.line1Number.orEmpty().filter { it.isDigit() }

    return runCatching {
        if (digits.startsWith("82") && digits.length > 2) {
            val national = digits.drop(2)
            if (national.startsWith("0")) national else "0$national"
        } else {
            digits
        }
    }.getOrNull()
}