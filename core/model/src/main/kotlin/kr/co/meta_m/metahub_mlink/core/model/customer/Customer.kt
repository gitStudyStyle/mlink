package kr.co.meta_m.metahub_mlink.core.model.customer

import kotlinx.serialization.Serializable

@Serializable
data class Customer(
    val customerInfoList: List<CustomerInfo>,
    val pageNo: String,
    val pageRow: String,
    val totalRows: String,
    val totalPages: String
)

@Serializable
data class CustomerInfo(
    val customerId: String,
    val customerName: String,
    val phoneNumber: String,
    val etcPhoneNumber: String,
    val lastCallResourceName: String,
    val lastCallDate: String,
    val customerMemo: String
)