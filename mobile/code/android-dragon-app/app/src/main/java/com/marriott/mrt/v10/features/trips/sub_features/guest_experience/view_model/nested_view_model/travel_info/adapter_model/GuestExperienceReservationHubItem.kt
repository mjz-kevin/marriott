package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.travel_info.adapter_model

import android.view.View
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.trips.common.CoachMessage
import com.marriott.mrt.v10.features.trips.common.Coachable
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.GuestExperienceCategory

/**
 * My Reservation hub section in GuestExperience page.
 */
data class GuestExperienceReservationHubItem(
        override val message: CoachMessage? = null,
        val brandCode: String?,
        val roomImage: String? = null,
        val nightsGuestsInfo: String? = null,
        val roomName: String? = null,
        val nonRoomProducts: String? = null,
        val isMobileKeyVisible: Boolean = false,
        val isRequestMobileKeyVisible: Boolean = false,
        val isRequestUpgradeVisible: Boolean = false,
        val isCustomizeYourStayVisible: Boolean = false,
        val action: GuestExperienceReservationHubActions,
        val isInitialRoomUpgradeVisible: Boolean = false
) : GenericItem(), Coachable {

    private val _isRoomUpgradeVisible = MutableLiveData(isInitialRoomUpgradeVisible)
    val isRoomUpgradeVisible: LiveData<Boolean> = _isRoomUpgradeVisible

    override fun getLayoutId() = R.layout.trips_item_guest_experience_reservation_hub_10
    override fun getItemActionCallback(): GenericItemActionCallback = action
    override fun getHeaderLayoutId(): Int = R.layout.platform_item_divider_section_header_10

    override fun sectionMatcher(): Int = GuestExperienceCategory.TRAVEL_INFO.ordinal

    fun setRoomUpgradeVisibility(isVisible: Boolean) {
        _isRoomUpgradeVisible.value = isVisible
    }

    fun isRequestUpgradeRowVisible(): Int =
            if (isRequestUpgradeVisible) View.VISIBLE else View.GONE

    fun isRequestMobileKeyRowVisible(): Int =
            if (isRequestMobileKeyVisible) View.VISIBLE else View.GONE

    fun isMobileKeyRowVisible(): Int = if (isMobileKeyVisible) View.VISIBLE else View.GONE
}

/**
 * The actions supported by [GuestExperienceReservationHubItem].
 */
interface GuestExperienceReservationHubActions : GenericItemActionCallback {
    fun onReservationHubViewDetailsClicked()
    fun onModifyOrCancelReservationLinkClicked()
    fun onRequestUpgradeLinkClicked()
    fun onRoomUpgradeClicked()
    fun onCustomizeYourStayClicked()
    fun onRequestMobileKeyLinkClicked()
    fun onMobileKeyLinkClicked()
}
