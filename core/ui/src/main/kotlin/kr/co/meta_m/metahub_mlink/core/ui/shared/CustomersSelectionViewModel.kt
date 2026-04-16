package kr.co.meta_m.metahub_mlink.core.ui.shared

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kr.co.meta_m.metahub_mlink.core.model.customer.CustomerInfo
import javax.inject.Inject

@HiltViewModel
class CustomersSelectionViewModel @Inject constructor() : ViewModel() {
    private val _selectedCustomers = MutableStateFlow<CustomerInfo?>(null)
    val selectedCustomers = _selectedCustomers.asStateFlow()

    fun selected(customer: CustomerInfo) {
        _selectedCustomers.value = customer
    }

    fun clear() {
        _selectedCustomers.value = null
    }
}