package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view_model

import com.marriott.mrt.v10.core.analytics.constants.TrackingConstants.BUTTON_TYPE_DEFAULT
import com.marriott.mrt.v10.core.analytics.constants.TrackingConstants.BUTTON_TYPE_PICTURE
import com.marriott.mrt.v10.core.analytics.constants.TrackingConstants.EVENT_CODE_CLICK
import com.marriott.mrt.v10.core.analytics.constants.TrackingConstants.PARAM_BUTTON_NAME
import com.marriott.mrt.v10.core.analytics.constants.TrackingConstants.PARAM_BUTTON_TYPE
import com.marriott.mrt.v10.core.analytics.constants.TrackingConstants.PARAM_MARSHA_CODE
import com.marriott.mrt.v10.core.analytics.constants.TrackingConstants.PARAM_ROOM_TYPE
import com.marriott.mrt.v10.core.analytics.service.TrackingService
import com.marriott.mrt.v10.core.analytics.tracker.BaseTracker
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject

const val ROOM_LIST_TRACKING_PAGE_NAME = "one_page_rlm_group_booking"
private const val RLM_ONE_PAGE_BUTTON_HOTEL_DETAILS = "hotel_details"
private const val RLM_ONE_PAGE_BUTTON_ROOM_CARD = "room_card"
private const val RLM_ONE_PAGE_BUTTON_ROOM_DETAILS = "room_details"
private const val RLM_ONE_PAGE_BUTTON_RATE_DETAILS = "rate_details"
private const val RLM_ONE_PAGE_BUTTON_BOOK = "book"
private const val RLM_ONE_PAGE_BUTTON_DATE_SELECTOR = "date_selector"
private const val RLM_ONE_PAGE_BUTTON_ROOMS_AND_GUEST = "rooms_and_guest"

class RoomRateListOnePageTracker @Inject constructor(
    trackingService: TrackingService,
    applicationScope: CoroutineScope
) : BaseTracker(trackingService, applicationScope) {

    override val pageName = ROOM_LIST_TRACKING_PAGE_NAME

    private val marshaFlow = MutableStateFlow("")

    fun trackMarshaCode(marshaCode: String) {
        marshaFlow.value = marshaCode
        setPageProperty {
            put(PARAM_MARSHA_CODE, marshaCode)
        }
    }

    fun trackRoomCardClick(roomDescription: String?) {
        trackClickEvent(
            buttonName = RLM_ONE_PAGE_BUTTON_ROOM_CARD,
            buttonType = BUTTON_TYPE_PICTURE,
            roomType = roomDescription
        )
    }

    fun trackRoomDetailClick(roomModel: RoomProductModel?) {
        val roomType = roomModel?.roomDescription
        trackClickEvent(buttonName = RLM_ONE_PAGE_BUTTON_ROOM_DETAILS, roomType = roomType)
    }

    fun trackRateDetailClick() {
        trackClickEvent(buttonName = RLM_ONE_PAGE_BUTTON_RATE_DETAILS)
    }

    fun trackBookClick(roomDescription: String?) {
        trackClickEvent(
            buttonName = RLM_ONE_PAGE_BUTTON_BOOK,
            roomType = roomDescription
        )
    }

    fun trackHotelDetailsClick() {
        trackClickEvent(RLM_ONE_PAGE_BUTTON_HOTEL_DETAILS)
    }

    fun trackCalendarClick() {
        trackClickEvent(RLM_ONE_PAGE_BUTTON_DATE_SELECTOR)
    }

    fun trackRoomsAndGuestClick() {
        trackClickEvent(RLM_ONE_PAGE_BUTTON_ROOMS_AND_GUEST)
    }

    private fun trackClickEvent(
        buttonName: String,
        buttonType: String? = null,
        roomType: String? = null
    ) {
        trackEvent(EVENT_CODE_CLICK) {
            put(PARAM_BUTTON_TYPE, buttonType ?: BUTTON_TYPE_DEFAULT)
            put(PARAM_BUTTON_NAME, buttonName)
            roomType?.let {
                put(PARAM_ROOM_TYPE, roomType)
            }
        }
    }
}
