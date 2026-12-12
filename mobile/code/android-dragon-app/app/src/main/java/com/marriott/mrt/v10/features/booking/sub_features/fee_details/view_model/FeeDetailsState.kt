package com.marriott.mrt.v10.features.booking.sub_features.fee_details.view_model

import com.marriott.mrt.v10.features.booking.sub_features.fee_details.view.adapter_items.FeeDetailsInfoItem

data class FeeDetailsState(
        val feeDetails: List<FeeDetailsInfoItem>? = null
)
