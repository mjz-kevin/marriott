package com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view_model

import com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view.adapter_items.SelectPaymentInfoItem

data class SelectPaymentInfoState(
    val listItems: List<SelectPaymentInfoItem> = emptyList(),
    val selectedPaymentMethodId: String? = null,
    val scrollToTop: Boolean = false,
)
