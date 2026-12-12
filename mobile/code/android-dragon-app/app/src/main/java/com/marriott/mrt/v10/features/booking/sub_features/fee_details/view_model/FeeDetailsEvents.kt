package com.marriott.mrt.v10.features.booking.sub_features.fee_details.view_model

sealed class FeeDetailsEvents {
    object NavigateBack : FeeDetailsEvents()
    object DisplayErrorMessage : FeeDetailsEvents()
}
