package com.marriott.mrt.v10.features.trips.sub_features.room_notification.adapter

import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 *
 * This GenericItem dynamically displays a custom view based on the push notification provided.
 *
 * @param mobileKeyVisibility if mobile key view components should be visible
 * @param header the overall title for the tile
 * @param mobileKeyTitle title for the mobile key icon
 * @param description the description for the room notification
 * @param dividerVisible - the divider below the room number
 */
data class RoomNotificationItem(
        val mobileKeyVisibility: Boolean = true,
        val header: String?,
        @StringRes val mobileKeyTitle: Int? = null,
        @StringRes val description: Int? = null,
        val action: RoomNotificationActionCallback,
        private val dividerVisible: Boolean = true
) : GenericItem() {
    override fun getLayoutId(): Int = R.layout.nomad_item_room_notification_10
    override fun getItemActionCallback(): GenericItemActionCallback = action

    override fun getHeaderLayoutId(): Int? =
            when (dividerVisible) {
                true -> R.layout.platform_item_divider_header_10
                false -> null
            }
}

interface RoomNotificationActionCallback : GenericItemActionCallback {
    fun navigateToMobileKeyTutorial()
}
