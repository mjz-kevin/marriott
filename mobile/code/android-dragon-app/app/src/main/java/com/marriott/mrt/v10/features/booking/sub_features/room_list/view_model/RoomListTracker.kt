package com.marriott.mrt.v10.features.booking.sub_features.room_list.view_model

import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.toBinary
import com.marriott.mrt.v10.core.analytics.service.TrackingService
import com.marriott.mrt.v10.core.analytics.tracker.BaseTracker
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomAttribute
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.RoomTypeLowestRate
import com.marriott.mrt.v10.core.util.DateUtils.calculateNumberOfNights
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.formatMs
import com.marriott.mrt.v10.core.util.formatSpecialRate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import javax.inject.Inject

const val ROOM_LIST_TRACKING_PAGE_NAME = "Room_List"
private const val EVENT_CODE_ROOM_LIST = "room_list_search"
private const val EVENT_CODE_ROOM_LIST_CHECK_RATE_CLICK = "room_list_check_rate_click"

class RoomListTracker @Inject constructor(
    trackingService: TrackingService,
    applicationScope: CoroutineScope,
    private val dateResolver: MRTDateResolver,
) : BaseTracker(trackingService, applicationScope) {

    override val pageName = ROOM_LIST_TRACKING_PAGE_NAME
    private val dateFormatter by lazy {
        dateResolver.getDateFormatter(R.string.API_DEFAULT_FORMAT)
    }

    private val marshaFlow = MutableStateFlow("")

    fun trackMarshaCode(marshaCode: String) {
        marshaFlow.value = marshaCode
    }

    fun trackRoomListInfo(
        roomSize: Int,
        booking: BookingModel,
        selectedAttributes: List<RoomAttribute>
    ) {
        trackEvent(EVENT_CODE_ROOM_LIST) {
            val searchModel = booking.staging
            val startDate = searchModel.startDate.getOrDefault().toCalendar()
            val endDate = searchModel.endDate.getOrDefault().toCalendar()
            val children = searchModel.childAges.size
            val isSearchingWithPets = searchModel.isSearchingWithPets
            val adults = searchModel.numberOfGuests - children

            put("marsha_code", marshaFlow.first { it.isNotEmpty() })
            put("search_checkin", dateFormatter.formatMs(searchModel.startDate))
            put("search_checkout", dateFormatter.formatMs(searchModel.endDate))
            put("search_staylength", "${startDate.calculateNumberOfNights(endDate)}")
            put("search_roomcount", "${searchModel.numberOfRooms}")
            put("search_adults", "$adults")
            put("search_children", "$children")
            put("search_pet", "${isSearchingWithPets.toBinary()}")
            put("search_use_points", "${searchModel.isSearchingWithPoints().toBinary()}")
            put("search_special_rat", formatSpecialRate(searchModel))
            put("search_room_type", getSelectedRoomType(selectedAttributes))
            put("search_resultcount", "$roomSize")
        }
    }

    private fun getSelectedRoomType(attributes: List<RoomAttribute>): String {
        return attributes.joinToString(",") { it.name ?: "" }
    }

    fun trackRoomSelected(roomTypeLowestRate: RoomTypeLowestRate) {
        trackEvent(EVENT_CODE_ROOM_LIST_CHECK_RATE_CLICK) {
            val roomType = roomTypeLowestRate.roomProducts.firstOrNull()?.roomDescription ?: ""
            put("button_type", "button")
            put("button_name", "check rate")
            put("room_type", roomType)
        }
    }
}
