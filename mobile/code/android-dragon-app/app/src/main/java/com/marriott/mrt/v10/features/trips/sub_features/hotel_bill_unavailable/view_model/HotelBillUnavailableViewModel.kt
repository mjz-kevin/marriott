package com.marriott.mrt.v10.features.trips.sub_features.hotel_bill_unavailable.view_model

import com.marriott.mrt.R
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Calendar
import javax.inject.Inject

/**
 * View model to display hotel bill unavailable message to contact hotel
 */
@HiltViewModel
class HotelBillUnavailableViewModel @Inject constructor(
        val dateResolver: MRTDateResolver
) : MarriottBaseViewModel<HotelBillUnavailableState, HotelBillUnavailableEvents>() {

    override fun buildInitialState(): HotelBillUnavailableState = HotelBillUnavailableState()

    fun init(
            propertyName: String,
            phoneNumber: String,
            brandCode: String,
            endDate: String
    ) {
        val tripEndCalendar = dateResolver.stringToCalendar(endDate)
        val sixMonthAgoCalendar = DateUtils.getTodayCalendar().apply {
            add(Calendar.MONTH, -6)
        }

        val subtitleRes = if (sixMonthAgoCalendar.before(tripEndCalendar)) {
            R.string.HOTEL_BILL_UNAVAILABLE_SUBTITLE
        } else {
            R.string.HOTEL_BILL_UNAVAILABLE_PAST_SIX_MONTHS_SUBTITLE
        }

        updateState {
            copy(
                    subtitleRes = subtitleRes,
                    propertyName = propertyName,
                    phoneNumber = phoneNumber,
                    brandCode = brandCode
            )
        }
    }

    fun onBackClicked() = sendEvent(HotelBillUnavailableEvents.NavigateBack)

    fun onPhoneNumberClicked() = sendEvent(HotelBillUnavailableEvents.NavigateToDialer(currentState.phoneNumber))

}
