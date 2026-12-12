package com.marriott.mrt.v10.features.booking.sub_features.rate_list.view_model

import com.marriott.mrt.v10.core.analytics.service.TrackingService
import com.marriott.mrt.v10.core.analytics.tracker.BaseTracker
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.RoomTypeLowestRate
import kotlinx.coroutines.CoroutineScope
import javax.inject.Inject

const val RATE_LIST_TRACKING_PAGE_NAME = "Rate_List"
private const val EVENT_CODE_RATE_LIST_SELECT_BUTTON_CLICK = "rate_list_select_button_click"

class RateListTracker @Inject constructor(
    trackingService: TrackingService,
    applicationScope: CoroutineScope
) : BaseTracker(trackingService, applicationScope) {

    override val pageName = RATE_LIST_TRACKING_PAGE_NAME

    fun trackMarshaAndRoom(marsha: String?, selectedRoomType: RoomTypeLowestRate?) {
        selectedRoomType?.let { roomType ->
            setPageProperty {
                val type = roomType.roomProducts.firstOrNull()?.roomDescription.orEmpty()
                put("marsha_code", marsha ?: "")
                put("room_type", type)
            }
        }
    }

    fun trackRateSelected() {
        trackEvent(EVENT_CODE_RATE_LIST_SELECT_BUTTON_CLICK) {
            put("button_type", "button")
            put("button_name", "select")
        }
    }

}
