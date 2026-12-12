package com.marriott.mrt.v10.features.search.sub_features.flex.view_model

import com.marriott.mrt.v10.core.util.StringConstants
import com.marriott.mrt.v10.features.booking.common.CalendarOfferDetails

/**
 * State for the flex calendar
 */
data class FlexBookingCalendarState(
        val hotelName: String = "",
        val formattedStartEndDate: String = "",
        val rate: String = StringConstants.DASH_STRING,
        val formattedCurrency: String = "",
        val selectButtonContentDescription: String = "",
        val includeTaxesAndFees: Boolean = false,
        val formattedStartDate: String = "",
        val formattedEndDate: String? = null,
        val focusCta: Boolean = false,
        val offerDetails: CalendarOfferDetails? = null
)
