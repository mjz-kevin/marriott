package com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model

import com.marriott.mrt.v10.core.analytics.service.TrackingService
import com.marriott.mrt.v10.core.analytics.tracker.BaseTracker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import javax.inject.Inject

const val HOTEL_DETAILS_TRACKING_PAGE_NAME = "Hotel_Details"
private const val EVENT_CODE_HOTEL_DETAILS_SELECT_ROOM_CLICK = "hotel_details_select_room_click"
private const val EVENT_CODE_HOTEL_DETAILS_CHECK_AVAILABILITY_CLICK = "hotel_details_check_availability_click"

class HotelDetailsTracker @Inject constructor(
    trackingService: TrackingService,
    applicationScope: CoroutineScope
) : BaseTracker(trackingService, applicationScope) {

    override val pageName = HOTEL_DETAILS_TRACKING_PAGE_NAME

    private val marshaFlow = MutableStateFlow("")

    fun trackMarsha(marshaCode: String) {
        marshaFlow.value = marshaCode
        setPageProperty {
            put("marsha_code", marshaCode)
        }
    }

    fun trackSelectRoomClick() {
        trackButtonClickEvent(
            eventCode = EVENT_CODE_HOTEL_DETAILS_SELECT_ROOM_CLICK,
            buttonName = "select room type"
        )
    }

    fun trackContinueClick() {
        trackButtonClickEvent(
            eventCode = EVENT_CODE_HOTEL_DETAILS_CHECK_AVAILABILITY_CLICK,
            buttonName = "check availability"
        )
    }

    private fun trackButtonClickEvent(eventCode: String, buttonName: String) {
        trackEvent(eventCode) {
            put("button_type", "button")
            put("button_name", buttonName)
            val marshaCode = marshaFlow.first { it.isNotEmpty() }
            put("marsha_code", marshaCode)
        }
    }
}
