package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.amenities.view_model

import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import javax.inject.Inject

class HotelAmenitiesAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "Hotel Info|Amenities"
}
