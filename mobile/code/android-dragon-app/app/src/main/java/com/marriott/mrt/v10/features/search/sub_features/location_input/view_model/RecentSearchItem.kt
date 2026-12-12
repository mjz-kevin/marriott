package com.marriott.mrt.v10.features.search.sub_features.location_input.view_model

import com.marriott.mrt.R
import com.marriott.mrt.v10.core.persistence.models.search.RecentBookingSearchModel
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.formatNullableMs

data class RecentSearchItem(
        val recentLocationSearchId: String,
        val locationName: String,
        val uiStartDate: String?,
        val uiEndDate: String?,
        val isFlexDatesSearch: Boolean = false,
        val numOfRooms: Int = 1,
        val numOfGuests: Int = 1,
        val isPetsIncluded: Boolean = false,
) {
    val key = recentLocationSearchId.hashCode()
}

fun RecentBookingSearchModel.toRecentSearchItem(
        dateResolver: MRTDateResolver
): RecentSearchItem {
    return RecentSearchItem(
            recentLocationSearchId = id,
            locationName = location.locationName,
            uiStartDate = dateResolver.getDateFormatter(R.string.DATE_MONTH_DAY).formatNullableMs(startDate),
            uiEndDate = dateResolver.getDateFormatter(R.string.DATE_MONTH_DAY).formatNullableMs(endDate),
            isFlexDatesSearch = flexibleDate,
            numOfRooms = numberOfRooms,
            numOfGuests = numberOfGuests,
            isPetsIncluded = withPets,
    )
}


