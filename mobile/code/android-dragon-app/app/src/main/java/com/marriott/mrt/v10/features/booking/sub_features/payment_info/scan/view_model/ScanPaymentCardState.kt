package com.marriott.mrt.v10.features.booking.sub_features.payment_info.scan.view_model

import kotlinx.coroutines.flow.MutableStateFlow

data class ScanPaymentCardState(
    val resultFlow: MutableStateFlow<String>,
)
