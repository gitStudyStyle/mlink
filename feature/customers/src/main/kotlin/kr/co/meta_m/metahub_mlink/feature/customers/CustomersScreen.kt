package kr.co.meta_m.metahub_mlink.feature.customers

import androidx.activity.ComponentActivity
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkOutlinedTextField
import kr.co.meta_m.metahub_mlink.core.designsystem.component.MlinkTopAppBar
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_Line02
import kr.co.meta_m.metahub_mlink.core.designsystem.theme.M_White
import kr.co.meta_m.metahub_mlink.core.model.consultation.Consultation
import kr.co.meta_m.metahub_mlink.core.model.customer.CustomerInfo
import kr.co.meta_m.metahub_mlink.core.ui.ConsultationItem
import kr.co.meta_m.metahub_mlink.core.ui.MlinkEmptyView
import kr.co.meta_m.metahub_mlink.core.ui.navigation.NavigationRoutes
import kr.co.meta_m.metahub_mlink.core.ui.shared.CustomersSelectionViewModel

@Composable
fun CustomersScreen(
    modifier: Modifier = Modifier,
    onNavigateTo: (String) -> Unit
) {
    val sharedViewModel: CustomersSelectionViewModel = viewModel(LocalContext.current as ComponentActivity)
    val viewModel: CustomersViewModel = hiltViewModel()

    val pagingItems = viewModel.paging.collectAsLazyPagingItems()

    CustomersScreenContents(
        modifier = modifier,
        pagingItems = pagingItems,
        onSearch = {
            val customerName = it.trim()
            viewModel.searchByName(customerName)
        },
        onClearSearch = {
            viewModel.resetSearch()
        }
    ) { customerInfo ->
        sharedViewModel.selected(customerInfo)
        onNavigateTo(NavigationRoutes.CUSTOMER_MANAGEMENT.route)
    }
}

@Composable
private fun CustomersScreenContents(
    modifier: Modifier = Modifier,
    pagingItems: LazyPagingItems<CustomerInfo>,
    onSearch: (String) -> Unit = {},
    onClearSearch: () -> Unit = {},
    onSelectedItem: (CustomerInfo) -> Unit = {}
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(M_White)
    ) {
        MlinkTopAppBar(
            title = stringResource(R.string.feature_customers_title)
        )
        MlinkOutlinedTextField(
            placeholder = stringResource(R.string.feature_customers_search_textfield_placeholder),
            onSearch = onSearch,
            onClear = onClearSearch
        )
        CustomerList(
            pagingItems = pagingItems,
            modifier = Modifier.weight(1f)
        ) {
            onSelectedItem(it)
        }
    }
}

@Composable
private fun CustomerList(
    pagingItems: LazyPagingItems<CustomerInfo>,
    modifier: Modifier = Modifier,
    onSelectedItem: (CustomerInfo) -> Unit = {}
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
                    val customerInfo = pagingItems[index]
                    customerInfo?.let {
                        ConsultationItem(
                            consultation =
                                Consultation(
                                    name = customerInfo.customerName,
                                    consultationName = customerInfo.lastCallResourceName,
                                    consultationDate = customerInfo.lastCallDate
                                )
                        ) {
                            onSelectedItem(customerInfo)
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