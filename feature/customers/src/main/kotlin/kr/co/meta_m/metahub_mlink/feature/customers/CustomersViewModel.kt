package kr.co.meta_m.metahub_mlink.feature.customers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kr.co.meta_m.metahub_mlink.core.data.repository.CustomerRepository
import kr.co.meta_m.metahub_mlink.core.model.customer.CustomerInfo
import javax.inject.Inject

@HiltViewModel
internal class CustomersViewModel @Inject constructor(
    private val customerRepository: CustomerRepository
) : ViewModel() {
    private val query = MutableStateFlow("")
    val paging: Flow<PagingData<CustomerInfo>> =
        query
            .flatMapLatest { name -> customerRepository.fetchCustomerList(name) }
            .cachedIn(viewModelScope)

    fun searchByName(name: String) {
        query.value = name
    }

    fun resetSearch() {
        query.value = ""
    }
}