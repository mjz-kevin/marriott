package com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.nested_view_model.check_in_page_one.adapter_model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.v10.model.property.PropertyInfoModel

/**
 * @param rewardsLevel: user's reward level
 * @param headerText: text that appears at the top of the booking details
 * @param confirmationNumber: trip confirmation number
 * @param roomDetailsText: combination of room name and room description
 * @param guestsText: text representing number of guests
 * @param propertyInfo: information on the property
 * @param stayDateAndNights: text to show the range of dates for the trip and number of nights
 * @param isComplimentaryUpgradeEligible: true if we should show a complimentary upgrade rewards message
 * @param actions: actions for the booking details section
 */
data class CheckInBookingDetailsItem(
        val rewardsLevel: String,
        val headerText: String,
        val confirmationNumber: String,
        val roomDetailsText: String,
        val guestsText: String,
        val propertyInfo: PropertyInfoModel,
        val stayDateAndNights: String,
        val isComplimentaryUpgradeEligible: Boolean,
        val actions: CheckInBookingDetailsItemActions
) : GenericItem() {
    override fun getLayoutId(): Int = R.layout.nomad_item_check_in_booking_details_10
    override fun getHeaderLayoutId(): Int = R.layout.platform_item_divider_section_header_10

    private val _isMoreDetailsShown = MutableLiveData(false)
    val isMoreDetailsShown: LiveData<Boolean> = _isMoreDetailsShown

    fun onToggleMoreBookingDetails() {
        _isMoreDetailsShown.value = !(_isMoreDetailsShown.value ?: false)
    }
}

interface CheckInBookingDetailsItemActions : GenericItemActionCallback {
    fun onPropertyBenefitsClicked()
}
