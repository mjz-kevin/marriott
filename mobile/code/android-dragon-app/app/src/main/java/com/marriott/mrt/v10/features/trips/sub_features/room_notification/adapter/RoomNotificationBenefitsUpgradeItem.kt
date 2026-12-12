package com.marriott.mrt.v10.features.trips.sub_features.room_notification.adapter

import androidx.annotation.ColorRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * This genericItem displays a banner with the users upgraded member level and the member color
 * to match.
 */
data class RoomNotificationBenefitsUpgradeItem(
        @ColorRes val rewardLevelColor: Int,
        val eliteStatus: String
) : GenericItem() {

    override fun getLayoutId(): Int = R.layout.trips_item_room_notification_benefits_upgrade_10

}
