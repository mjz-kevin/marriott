package com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.adapter

import android.view.View
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.view_model.CheckInStaySelections
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.view_model.CurrencySelection

@Deprecated("Remove when MRTCheckInRefreshFeature feature flag is removed.")
class CheckInCustomizationsItem(
        checkInStaySelections: CheckInStaySelections,
        propertyCurrency: String,
        contentResolver: MRTContentResolver,
        val checkoutTime: String,
        val housekeepingAvailable: Boolean
) : GenericItem() {

    private val parkingLocation = checkInStaySelections.parkingOption?.location.orEmpty()
    private val parkingPrice = checkInStaySelections.parkingOption?.price.orEmpty()

    val parkingString = R.string.STAY_CHECK_IN_VALET_PARKING_SUBTITLE
    val parkingPlaceholderValues = listOf(parkingLocation, parkingPrice, propertyCurrency)

    val checkInTime: String = checkInStaySelections.arrivalTime // Required

    val housekeeping = if (checkInStaySelections.housekeepingOption) {
        R.string.HOUSEKEEPING_CHECKIN_ACCEPTED_BODY
    } else {
        R.string.HOUSEKEEPING_CHECKIN_DECLINED_BODY
    }

    val currency: String = when (checkInStaySelections.currencySelection) {
        CurrencySelection.NONE -> {
            ""
        }

        CurrencySelection.LOCAL -> {
            contentResolver.getString(R.string.STAY_CHECK_IN_CONFIRMATION_CUSTOMIZATION_PARKING_LOCAL)
        }

        else -> {
            contentResolver.getString(R.string.STAY_CHECK_IN_CONFIRMATION_CUSTOMIZATION_PARKING_ALTERNATE)
        }
    }

    val checkInTimeVisibility = when (checkInTime.isEmpty()) {
        true -> View.GONE
        false -> View.VISIBLE
    }

    // Parking should only show when location has a value.
    val parkingVisibility = when (checkInStaySelections.parkingOption?.code.isNullOrBlank()) {
        true -> View.GONE
        false -> View.VISIBLE
    }

    val checkOutTimeVisibility = when (checkoutTime.isEmpty()) {
        true -> View.GONE
        false -> View.VISIBLE
    }

    val currencyVisibility = when (currency.isEmpty()) {
        true -> View.GONE
        false -> View.VISIBLE
    }

    // Show and hide is mobile key added row
    val mobileKeyVisibility = if (checkInStaySelections.isMobileKeyAdded) View.VISIBLE else View.GONE

    override fun getLayoutId(): Int = R.layout.nomad_item_check_in_customizations_old_10
}
