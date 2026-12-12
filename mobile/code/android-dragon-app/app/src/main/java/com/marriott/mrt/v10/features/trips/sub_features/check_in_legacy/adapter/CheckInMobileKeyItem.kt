package com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.MobileKeyViewType.MOBILE_KEY_REQUESTED_LABEL
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.MobileKeyViewType.TOGGLE_DISABLED
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.MobileKeyViewType.TOGGLE_ENABLED
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter.MobileKeyViewType.VISIT_FRONT_DESK

/**
 * Mobile Key Section that appears on the Check In Screen
 *
 * @param mobileKeyViewType - the UI state which we should show for the mobile key section
 * @param isMobileKeyChecked - whether the mobile key toggle is currently enabled or disabled.
 *  This only applies with the [TOGGLE_ENABLED] or [TOGGLE_DISABLED] view type.
 * @param brandCode - brand code used to color icon
 * @param actions - callback to handle onClick functionality of tool tip and mobile key toggle
 */
@Deprecated("Remove when MRTCheckInRefreshFeature feature flag is removed.")
data class CheckInMobileKeyItem(
        val mobileKeyViewType: MobileKeyViewType,
        val isMobileKeyChecked: Boolean,
        val brandCode: String?,
        private val actions: MobileKeyItemActionCallBack
) : GenericItem() {
    val isToolTipVisible: Boolean = mobileKeyViewType != MOBILE_KEY_REQUESTED_LABEL

    val guideText: Int? =
            when (mobileKeyViewType) {
                TOGGLE_ENABLED, TOGGLE_DISABLED -> R.string.STAY_CHECK_IN_REQUEST_MOBILE_KEY_BODY
                VISIT_FRONT_DESK -> R.string.ROOM_NOTIFICATION_STOP_BY_FRONT_DESK_MESSAGE
                MOBILE_KEY_REQUESTED_LABEL -> null
            }

    val isToggleVisible: Boolean = when (mobileKeyViewType) {
        TOGGLE_ENABLED, TOGGLE_DISABLED -> true
        else -> false
    }
    val toggleLabel: Int = if (isMobileKeyChecked) {
        R.string.STAY_CHECK_IN_MOBILE_KEY_ADDED_LABEL
    } else {
        R.string.STAY_CHECK_IN_ADD_MOBILE_KEY_LABEL
    }

    val isToggleEnabled: Boolean = mobileKeyViewType == TOGGLE_ENABLED

    val toggleAlpha: Float = if (mobileKeyViewType == TOGGLE_ENABLED) 1f else 0.5f

    val isRequestedLabelVisible: Boolean = mobileKeyViewType == MOBILE_KEY_REQUESTED_LABEL

    override fun getLayoutId(): Int = R.layout.nomad_item_check_in_mobile_key_old_10
    override fun getItemActionCallback() = actions
}

interface MobileKeyItemActionCallBack : GenericItemActionCallback {
    fun onMobileKeyToolTipClicked()
    fun onToggleMobileKey()
}

/**
 * View type to control how mobile key should be displayed on Check-in.
 *
 * [TOGGLE_ENABLED] - Actionable state allowing user to toggle their mobile key opt-in.
 * [TOGGLE_DISABLED] - Non-actionable opt-in state that displays [TOGGLE_ENABLED] as visually disabled.
 * [VISIT_FRONT_DESK] - Non-actionable opt-in state notifying user to visit front desk for mobile key.
 * [MOBILE_KEY_REQUESTED_LABEL] - Non-actionable opt-in state indicating mobile key is already requested.
 */
enum class MobileKeyViewType {
    TOGGLE_ENABLED,
    TOGGLE_DISABLED,
    VISIT_FRONT_DESK,
    MOBILE_KEY_REQUESTED_LABEL
}
