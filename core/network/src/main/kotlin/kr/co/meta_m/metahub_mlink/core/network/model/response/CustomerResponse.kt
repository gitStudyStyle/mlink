@file:OptIn(InternalSerializationApi::class)

package kr.co.meta_m.metahub_mlink.core.network.model.response

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kr.co.meta_m.metahub_mlink.core.common.Constants.NOT_AVAILABLE
import kr.co.meta_m.metahub_mlink.core.common.util.formatTimestamp
import kr.co.meta_m.metahub_mlink.core.model.customer.Customer
import kr.co.meta_m.metahub_mlink.core.model.customer.CustomerInfo

@Serializable
data class CustomerResponse(
    @SerialName("list")
    val customerList: List<CustomerItemResponse> = emptyList(),
    val pageNo: String = "0",
    val pageRow: String = "0",
    val totalRows: String = "0",
    val totalPages: String = "0"
)

fun CustomerResponse.toDomain(): Customer =
    Customer(
        customerInfoList = customerList.map { it.toDomain() },
        pageNo = pageNo,
        pageRow = pageRow,
        totalRows = totalRows,
        totalPages = totalPages
    )

@Serializable
data class CustomerItemResponse(
    val custId: String = "",
    val name: String = NOT_AVAILABLE,
    val phone: String = "",
    val etcPhone: String = "",
    val lastCallResName: String = "",
    val lastCallDate: String = "",
    val customerMemo: String = ""
)

fun CustomerItemResponse.toDomain() =
    CustomerInfo(
        customerId = custId,
        customerName = name,
        phoneNumber = phone,
        etcPhoneNumber = etcPhone,
        lastCallResourceName = lastCallResName,
        lastCallDate = formatTimestamp(lastCallDate),
        customerMemo = customerMemo
    )