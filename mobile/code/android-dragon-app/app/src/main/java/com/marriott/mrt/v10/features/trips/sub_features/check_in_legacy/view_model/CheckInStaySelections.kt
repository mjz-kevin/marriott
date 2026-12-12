package com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.view_model

import com.marriott.mrt.core.extensions.toNumericDigitsOnly
import com.marriott.mrt.v10.core.persistence.models.trips.TripsParkingModel
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.LateCheckoutTimes
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.LateCheckoutTimes.LATE_CHECKOUT_TIME_11_AM

/**
 * The stay options selected by the guest during check-in.
 *
 * @property arrivalTime the selected arrival time.
 * @property lateCheckoutTime the requested late checkout time, if applicable.
 * @property parkingOption the selected parking option.
 * @property currencySelection the selected currency option.
 * @property isMobileKeyAdded whether the guest has requested mobile key.
 */
@Deprecated("Remove when MRTCheckInRefreshFeature feature flag is removed.")
data class CheckInStaySelections(
        var arrivalTime: String = "",
        var timeMode: String = "",
        var lateCheckoutTime: LateCheckoutTimes = LATE_CHECKOUT_TIME_11_AM,
        var parkingOption: TripsParkingModel? = null,
        var housekeepingOption: Boolean = false,
        var currencySelection: CurrencySelection = CurrencySelection.LOCAL,
        var isMobileKeyAdded: Boolean = false
) {

    val arrivalTimeHour: Int?
        get() = arrivalTime.split(":").firstOrNull()?.toNumericDigitsOnly()?.toIntOrNull()

    val arrivalTimeMinute: Int?
        get() = arrivalTime.split(":").getOrNull(1)?.toNumericDigitsOnly()?.toIntOrNull()
}
