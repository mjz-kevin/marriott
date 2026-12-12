package com.marriott.mrt.v10.features.trips.sub_features.sonder_prearrival.view_model

import com.marriott.mrt.bonvoy_components.theme.brand.BrandConstants

data class TripsSonderPreArrivalBottomSheetState(
        val brandCode: String = BrandConstants.BRAND_SN,
        val propertyCode: String? = null,
        val hasUniqueLogo: Boolean? = null,
)
