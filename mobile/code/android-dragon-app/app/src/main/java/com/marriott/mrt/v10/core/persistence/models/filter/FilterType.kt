package com.marriott.mrt.v10.core.persistence.models.filter

import android.view.View
import com.marriott.mrt.R

/**
 * The [FilterType] Used to differentiate and display the amenities in their own sections.
 * @param headingResId
 */
enum class FilterType(val headingResId: Int = View.NO_ID) {
    AMENITIES,
    ACTIVITIES(R.string.SEARCH_FILTER_ACTIVITIES_HEADER_TITLE),
    TRANSPORTATION(R.string.SEARCH_FILTER_TRANSPORTATION_HEADER_TITLE),
    BUSINESS_AND_EVENTS(R.string.SEARCH_FILTER_BUSINESS_AND_EVENTS_HEADER_TITLE)
}
