package com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view_model

import com.marriott.mrt.v10.features.booking.common.CalendarOfferDetails

/**
 * State for the calendar
 *
 * - start/end date are for the header and are formatted: Thu, July 8
 * - bookForTonightButton is a boolean to change the text of the button to book for tonight
 * - numberOfNights is a count of the number of nights between start and end - min of 1
 * - flexibleDate - boolean to handle the flexible date checkbox
 * - isGroupEventBooing - boolean to indicate whether we are in a group booking flow
 */
data class BookingCalendarState(
        val formattedStartDate: String,
        val formattedEndDate: String?,
        val buttonLabel: String = "",
        val buttonContentDescription: String = "",
        val numberOfNights: Int = 1,
        val flexibleDate: Boolean = false,
        val isGroupEventBooking: Boolean = false,
        val focusCta: Boolean = false,
        val offerDetails: CalendarOfferDetails? = null
)
