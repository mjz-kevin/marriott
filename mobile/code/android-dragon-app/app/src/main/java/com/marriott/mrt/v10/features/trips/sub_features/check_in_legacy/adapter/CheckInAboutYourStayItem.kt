package com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

@Deprecated("Remove when MRTCheckInRefreshFeature feature flag is removed.")
class CheckInAboutYourStayItem(
        val hotelName: String,
        val stayNights: String,
        val stayRooms: String,
        val guestRooms: String
) : GenericItem() {
    override fun getLayoutId(): Int = R.layout.nomad_item_check_in_about_your_stay_old_10
}
