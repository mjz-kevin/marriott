package com.marriott.mrt.v10.core.networking.graphql_services.extensions.booking

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelRoomAvailabilityAttributes

/**
 * Wraps some logic that either uses the value or the type.code to determine the category code.
 */
fun AndroidHotelRoomAvailabilityAttributes?.getCategoryCodeFromAttribute(): String? =
        this?.productRateCategory?.value ?: this?.productRateCategory?.typeCode
