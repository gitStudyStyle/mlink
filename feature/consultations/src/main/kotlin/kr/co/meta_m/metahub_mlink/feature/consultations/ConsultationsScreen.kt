package kr.co.meta_m.metahub_mlink.feature.consultations

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import kr.co.meta_m.metahub_mlink.core.common.util.formatTimestamp
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkOutlinedTextField
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkTopAppBar
import kr.co.meta_m.metahub_mlink.core.designsystem.component.SingleScreenSurface
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Line02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.model.call.CallHistoryItem
import kr.co.meta_m.metahub_mlink.core.model.consultation.Consultation
import kr.co.meta_m.metahub_mlink.core.ui.ConsultationItem
import kr.co.meta_m.metahub_mlink.core.ui.MlinkEmptyView

@Composable
fun ConsultationsScreen(
    modifier: Modifier = Modifier,
    onNavigationBack: () -> Unit
) {
    val viewModel: ConsultationsViewModel = hiltViewModel()
    val pagingItems = viewModel.paging.collectAsLazyPagingItems()
    SingleScreenSurface(
        modifier = modifier
    ) {
        ConsultationsScreenContents(
            pagingItems = pagingItems,
            onSearch = {
                val customerName = it.trim()
                viewModel.searchByName(customerName)
            },
            onClearSearch = {
                viewModel.resetSearch()
            }
        ) {
            onNavigationBack()
        }
    }
}

@Composable
private fun ConsultationsScreenContents(
    pagingItems: LazyPagingItems<CallHistoryItem>,
    onSearch: (String) -> Unit = {},
    onClearSearch: () -> Unit = {},
    onNavigationBack: () -> Unit = {}
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(M_White)
    ) {
        MlinkTopAppBar(
            title = stringResource(R.string.feature_consultations_title),
            isShowNavigationIcon = true
        ) {
            onNavigationBack()
        }

        MlinkOutlinedTextField(
            placeholder = stringResource(R.string.feature_consultations_search_textfield_placeholder),
            onSearch = onSearch,
            onClear = onClearSearch
        )

        ConsultationList(
            pagingItems = pagingItems,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ConsultationList(
    pagingItems: LazyPagingItems<CallHistoryItem>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
    ) {
        if (pagingItems.itemCount == 0) {
            MlinkEmptyView()
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
            ) {
                items(pagingItems.itemCount) { index ->
                    val consultation = pagingItems[index]
                    consultation?.let {
                        ConsultationItem(
                            consultation =
                                Consultation(
                                    name = consultation.userName,
                                    consultationName = consultation.memo,
                                    consultationDate = formatTimestamp(consultation.callEndDate)
                                )
                        ) {
                        }
                    }

                    if (index < pagingItems.itemCount - 1) {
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