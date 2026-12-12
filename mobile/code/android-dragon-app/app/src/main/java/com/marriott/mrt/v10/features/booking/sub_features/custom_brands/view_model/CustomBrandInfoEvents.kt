package com.marriott.mrt.v10.features.booking.sub_features.custom_brands.view_model

/**
 * Events fired from the [CustomBrandInfoViewModel].
 */
sealed class CustomBrandInfoEvents {
    data object Dismiss : CustomBrandInfoEvents()
    data object NavigateToHotelDetails : CustomBrandInfoEvents()
}
