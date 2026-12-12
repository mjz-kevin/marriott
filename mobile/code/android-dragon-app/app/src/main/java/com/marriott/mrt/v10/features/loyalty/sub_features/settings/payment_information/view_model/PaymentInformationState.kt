package com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view_model

import com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view.adapter_items.PaymentInformationItem

data class PaymentInformationState(
    val isMaxNumReached: Boolean = false,
    val listItems: List<PaymentInformationItem> = emptyList(),
)
