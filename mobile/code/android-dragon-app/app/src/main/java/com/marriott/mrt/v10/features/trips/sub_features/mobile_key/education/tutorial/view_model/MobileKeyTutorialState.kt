package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.education.tutorial.view_model

import com.marriott.mrt.R
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.education.tutorial.adapter.MobileKeyTutorialExpandableItem

data class MobileKeyTutorialState(
        val mobileKeyTutorialList: List<MobileKeyTutorialExpandableItem> = listOf(),
        val isLocationAndNearbyDevicesText: Int = R.string.MOBILE_KEY_HELP_QUICK_GUIDE_NEARBY_DEVICES_SUBTITLE
)
