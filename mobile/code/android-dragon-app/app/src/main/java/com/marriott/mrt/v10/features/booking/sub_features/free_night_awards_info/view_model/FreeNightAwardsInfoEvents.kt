package com.marriott.mrt.v10.features.booking.sub_features.free_night_awards_info.view_model

sealed class FreeNightAwardsInfoEvents {
    object NavigateBack : FreeNightAwardsInfoEvents()
    object DisplayErrorMessage : FreeNightAwardsInfoEvents()
}
