package kr.co.meta_m.metahub_mlink.feature.customer.management

import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import kotlinx.coroutines.launch
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkTab
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkTabRow
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkTopAppBar
import kr.co.meta_m.metahub_mlink.core.designsystem.component.SingleScreenSurface
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.model.call.CallHistoryItem
import kr.co.meta_m.metahub_mlink.core.model.customer.CustomerInfo
import kr.co.meta_m.metahub_mlink.core.playercontroller.PlaybackUiState
import kr.co.meta_m.metahub_mlink.core.ui.shared.CustomersSelectionViewModel
import kr.co.meta_m.metahub_mlink.feature.customer.management.ui.CallHistoryScreen
import kr.co.meta_m.metahub_mlink.feature.customer.management.ui.CustomerInfoScreen

private const val TAB_INDEX_CUSTOMER_INFO = 0

private const val TAB_INDEX_CALL_HISTORY = 1

@Composable
fun CustomerManagementScreen(
    modifier: Modifier = Modifier,
    onNavigationBack: () -> Unit,
    onNavigateMainTo: (String) -> Unit
) {
    val sharedViewModel: CustomersSelectionViewModel = viewModel(LocalContext.current as ComponentActivity)
    val viewModel: CustomerManagementViewModel = hiltViewModel()

    sharedViewModel.selectedCustomers.collectAsState().value?.let { customer ->
        LaunchedEffect(customer.phoneNumber) {
            viewModel.setPhoneNumber(customer.phoneNumber)
        }
        val pagingItems = viewModel.paging.collectAsLazyPagingItems()
        val playback = viewModel.playback.collectAsState().value
        val context = LocalContext.current

        LaunchedEffect(viewModel) {
            viewModel.events.collect { event ->
                if (event is CustomerManagementViewModel.Event.RecordingNotFound) {
                    Toast
                        .makeText(
                            context,
                            R.string.feature_customer_management_not_found_recording_file,
                            Toast.LENGTH_SHORT
                        ).show()
                }
            }
        }

        SingleScreenSurface(modifier = modifier) {
            CustomerManagementScreenContents(
                customer = customer,
                pagingItems = pagingItems,
                playback = playback,
                onClickCallItem = {
                    viewModel.playFromCall(it)
                },
                onToggle = {
                    viewModel.togglePlayPause()
                },
                onNavigationBack = {
                    onNavigationBack()
                },
                onNavigateMainTo = {
                    onNavigateMainTo(it)
                },
                onStopByLifecycle = {
                    viewModel.onStop()
                }
            )
        }
    } ?: run {
        Toast
            .makeText(
                LocalContext.current,
                stringResource(R.string.feature_customer_management_invalid_customer),
                Toast.LENGTH_SHORT
            ).show()
        onNavigationBack()
    }
}

@Composable
private fun CustomerManagementScreenContents(
    customer: CustomerInfo,
    pagingItems: LazyPagingItems<CallHistoryItem>,
    playback: PlaybackUiState?,
    onToggle: () -> Unit = {},
    onClickCallItem: (CallHistoryItem) -> Unit = {},
    onNavigationBack: () -> Unit = {},
    onNavigateMainTo: (String) -> Unit = {},
    onStopByLifecycle: () -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()
    val tabs = stringArrayResource(id = R.array.feature_customer_management_tabs)
    val pagerState =
        rememberPagerState(
            pageCount = { tabs.size },
            initialPageOffsetFraction = 0f,
            initialPage = 0
        )
    val tabIndex = pagerState.currentPage

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(color = M_White)
    ) {
        MlinkTopAppBar(
            title = stringResource(id = R.string.feature_customer_management_title),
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

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { pageIndex ->
            when (pageIndex) {
                TAB_INDEX_CUSTOMER_INFO ->
                    CustomerInfoScreen(
                        customerInfo = customer
                    ) {
                        onNavigateMainTo(it)
                    }

                TAB_INDEX_CALL_HISTORY ->
                    CallHistoryScreen(
                        pagingItems = pagingItems,
                        playback = playback ?: PlaybackUiState(),
                        onClickCallItem = onClickCallItem,
                        onToggle = onToggle,
                        onStopByLifecycle = onStopByLifecycle
                    )
            }
        }
    }
}