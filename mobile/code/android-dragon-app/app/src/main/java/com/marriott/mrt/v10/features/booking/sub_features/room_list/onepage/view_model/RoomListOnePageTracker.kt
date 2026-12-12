package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model

import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.toBinary
import com.marriott.mrt.v10.core.analytics.constants.TrackingConstants.BUTTON_TYPE_DEFAULT
import com.marriott.mrt.v10.core.analytics.constants.TrackingConstants.BUTTON_TYPE_PICTURE
import com.marriott.mrt.v10.core.analytics.constants.TrackingConstants.EVENT_CODE_CLICK
import com.marriott.mrt.v10.core.analytics.constants.TrackingConstants.EVENT_CODE_IMPRESSION
import com.marriott.mrt.v10.core.analytics.constants.TrackingConstants.PARAM_BUTTON_NAME
import com.marriott.mrt.v10.core.analytics.constants.TrackingConstants.PARAM_BUTTON_TYPE
import com.marriott.mrt.v10.core.analytics.constants.TrackingConstants.PARAM_RATE_NAME
import com.marriott.mrt.v10.core.analytics.constants.TrackingConstants.PARAM_ROOM_TYPE
import com.marriott.mrt.v10.core.analytics.service.TrackingService
import com.marriott.mrt.v10.core.analytics.tracker.BaseTracker
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomAttribute
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel
import com.marriott.mrt.v10.core.util.DateUtils.calculateNumberOfNights
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.formatMs
import com.marriott.mrt.v10.core.util.formatSpecialRate
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items.OnePageRateCardItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import javax.inject.Inject

const val ROOM_LIST_TRACKING_PAGE_NAME = "one_page_rlm"
private const val RLM_ONE_PAGE_BUTTON_SEARCH = "one_page_rlm_search"
private const val RLM_ONE_PAGE_BUTTON_HOTEL_DETAILS = "hotel_details"
private const val RLM_ONE_PAGE_BUTTON_ROOM_CARD = "room_card"
private const val RLM_ONE_PAGE_BUTTON_ROOM_TYPE = "room_type"
private const val RLM_ONE_PAGE_BUTTON_ROOM_DETAILS = "room_details"
private const val RLM_ONE_PAGE_BUTTON_RATE_DETAILS = "rate_details"
private const val RLM_ONE_PAGE_BUTTON_COLLAPSE_RATE_LIST = "collapse_rate_list"
private const val RLM_ONE_PAGE_BUTTON_EXPAND_RATE_LIST = "expand_rate_list"
private const val RLM_ONE_PAGE_BUTTON_VIEW_MORE_RATES = "view_more_rates"
private const val RLM_ONE_PAGE_BUTTON_BOOK = "book"
private const val RLM_ONE_PAGE_BUTTON_BACK_TO_TOP = "back_to_top"
private const val RLM_ONE_PAGE_BUTTON_DATE_SELECTOR = "date_selector"
private const val RLM_ONE_PAGE_BUTTON_USE_POINTS = "use_points"
private const val RLM_ONE_PAGE_BUTTON_TAXES_AND_FEES = "taxes_and_fees"
private const val RLM_ONE_PAGE_BUTTON_SPECIAL_RATES = "special_rates"
private const val RLM_ONE_PAGE_BUTTON_ROOMS_AND_GUEST = "rooms_and_guest"
private const val RLM_ONE_PAGE_CHIP_STATE_CHECKED = "_checked"
private const val RLM_ONE_PAGE_CHIP_STATE_UNCHECKED = "_unchecked"
private const val RLM_ONE_PAGE_PARAM_OFFER_NAME = "associated_offer_name"
private const val RLM_ONE_PAGE_PARAM_PAGE_TYPE = "page_type"
private const val RLM_ONE_PAGE_MBOP_PAGE_ALL = "all_room_list"
private const val RLM_ONE_PAGE_MBOP_PAGE_OFFER = "valid_offer_list"

// Search
private const val PARAM_MARSHA_CODE = "marsha_code"
private const val PARAM_SEARCH_CHECK_IN = "search_checkin"
private const val PARAM_SEARCH_CHECKOUT = "search_checkout"
private const val PARAM_SEARCH_STAY_LENGTH = "search_staylength"
private const val PARAM_SEARCH_ROOM_COUNT = "search_roomcount"
private const val PARAM_SEARCH_ADULTS = "search_adults"
private const val PARAM_SEARCH_CHILDREN = "search_children"
private const val PARAM_SEARCH_PET = "search_pet"
private const val PARAM_SEARCH_USE_POINTS = "search_use_points"
private const val PARAM_SEARCH_SPECIAL_RAT = "search_special_rate"
private const val PARAM_SEARCH_ROOM_TYPE = "search_room_type"
private const val PARAM_SEARCH_RESULT_COUNT = "search_resultcount"

class RoomListOnePageTracker @Inject constructor(
    trackingService: TrackingService,
    applicationScope: CoroutineScope,
    private val dateResolver: MRTDateResolver,
) : BaseTracker(trackingService, applicationScope) {

    override val pageName = ROOM_LIST_TRACKING_PAGE_NAME
    private val dateFormatter by lazy {
        dateResolver.getDateFormatter(R.string.MONTH_DATE_YEAR)
    }

    private val marshaFlow = MutableStateFlow("")
    private val activeExposureRoomIds = mutableSetOf<String>()

    fun trackMarshaCode(marshaCode: String) {
        marshaFlow.value = marshaCode
        setPageProperty {
            put(PARAM_MARSHA_CODE, marshaCode)
        }
    }

    fun trackMBopOffer(offerName: String, isOfferPage: Boolean = true) {
        val pageType = if (isOfferPage) {
            RLM_ONE_PAGE_MBOP_PAGE_OFFER
        } else {
            RLM_ONE_PAGE_MBOP_PAGE_ALL
        }
        setPageProperty {
            put(RLM_ONE_PAGE_PARAM_OFFER_NAME, offerName)
            put(RLM_ONE_PAGE_PARAM_PAGE_TYPE, pageType)
        }
    }

    fun trackRoomListInfo(
        roomSize: Int,
        booking: BookingModel,
        selectedAttributes: List<RoomAttribute>
    ) {
        trackEvent(RLM_ONE_PAGE_BUTTON_SEARCH) {
            val searchModel = booking.staging
            val startDate = searchModel.startDate.getOrDefault().toCalendar()
            val endDate = searchModel.endDate.getOrDefault().toCalendar()
            val children = searchModel.childAges.size
            val isSearchingWithPets = searchModel.isSearchingWithPets
            val adults = searchModel.numberOfGuests - children

            put(PARAM_MARSHA_CODE, marshaFlow.first { it.isNotEmpty() })
            put(PARAM_SEARCH_CHECK_IN, dateFormatter.formatMs(searchModel.startDate))
            put(PARAM_SEARCH_CHECKOUT, dateFormatter.formatMs(searchModel.endDate))
            put(PARAM_SEARCH_STAY_LENGTH, "${startDate.calculateNumberOfNights(endDate)}")
            put(PARAM_SEARCH_ROOM_COUNT, "${searchModel.numberOfRooms}")
            put(PARAM_SEARCH_ADULTS, "$adults")
            put(PARAM_SEARCH_CHILDREN, "$children")
            put(PARAM_SEARCH_PET, "${isSearchingWithPets.toBinary()}")
            put(PARAM_SEARCH_USE_POINTS, "${searchModel.isSearchingWithPoints().toBinary()}")
            put(PARAM_SEARCH_SPECIAL_RAT, formatSpecialRate(searchModel))
            put(PARAM_SEARCH_ROOM_TYPE, getSelectedRoomType(selectedAttributes))
            put(PARAM_SEARCH_RESULT_COUNT, "$roomSize")
        }
    }

    fun trackRoomTypeClick() {
        trackClickEvent(RLM_ONE_PAGE_BUTTON_ROOM_TYPE)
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

    fun trackRateDetailClick(rateCardItem: OnePageRateCardItem) {
        val rateTitle = rateCardItem.rateTitle
        trackClickEvent(buttonName = RLM_ONE_PAGE_BUTTON_RATE_DETAILS, rateName = rateTitle)
    }

    fun trackExpandRateList(wasExpanded: Boolean, roomModel: RoomProductModel?) {
        val roomType = roomModel?.roomDescription
        val buttonName = if (wasExpanded) {
            RLM_ONE_PAGE_BUTTON_COLLAPSE_RATE_LIST
        } else {
            RLM_ONE_PAGE_BUTTON_EXPAND_RATE_LIST
        }
        trackClickEvent(buttonName = buttonName, roomType = roomType)
    }

    fun trackRateSectionExpanded() {
        trackClickEvent(RLM_ONE_PAGE_BUTTON_VIEW_MORE_RATES)
    }

    fun trackBookClick(rateCardItem: OnePageRateCardItem) {
        trackClickEvent(
            buttonName = RLM_ONE_PAGE_BUTTON_BOOK,
            rateName = rateCardItem.rateTitle
        )
    }

    fun trackBackToTop() {
        trackClickEvent(RLM_ONE_PAGE_BUTTON_BACK_TO_TOP)
    }

    fun trackHotelDetailsClick() {
        trackClickEvent(RLM_ONE_PAGE_BUTTON_HOTEL_DETAILS)
    }

    fun trackCalendarClick() {
        trackClickEvent(RLM_ONE_PAGE_BUTTON_DATE_SELECTOR)
    }

    fun trackPointsClick(isPointsChecked: Boolean) {
        val buttonName = if (isPointsChecked) {
            RLM_ONE_PAGE_BUTTON_USE_POINTS + RLM_ONE_PAGE_CHIP_STATE_CHECKED
        } else {
            RLM_ONE_PAGE_BUTTON_USE_POINTS + RLM_ONE_PAGE_CHIP_STATE_UNCHECKED
        }
        trackClickEvent(buttonName)
    }

    fun trackIncludeTaxesAndFeesClick(isChecked: Boolean) {
        val buttonName = if (isChecked) {
            RLM_ONE_PAGE_BUTTON_TAXES_AND_FEES + RLM_ONE_PAGE_CHIP_STATE_CHECKED
        } else {
            RLM_ONE_PAGE_BUTTON_TAXES_AND_FEES + RLM_ONE_PAGE_CHIP_STATE_UNCHECKED
        }
        trackClickEvent(buttonName)
    }

    fun trackSpecialRatesClick() {
        trackClickEvent(RLM_ONE_PAGE_BUTTON_SPECIAL_RATES)
    }

    fun trackRoomsAndGuestClick() {
        trackClickEvent(RLM_ONE_PAGE_BUTTON_ROOMS_AND_GUEST)
    }

    private fun getSelectedRoomType(attributes: List<RoomAttribute>): String {
        return attributes.joinToString(",") { it.name ?: "" }
    }

    fun trackRoomExposureStart(roomTypeId: String, roomType: String?) {
        if (roomTypeId.isEmpty() || roomTypeId in activeExposureRoomIds) return
        activeExposureRoomIds.add(roomTypeId)
        trackEventStart(
            eventCode = EVENT_CODE_IMPRESSION,
            timerKey = roomTypeId,
        ) {
            put(PARAM_MARSHA_CODE, marshaFlow.first { it.isNotEmpty() })
            put(PARAM_ROOM_TYPE, roomType.orEmpty())
        }
    }

    fun trackRoomExposureEnd(roomTypeId: String) {
        if (roomTypeId.isEmpty() || roomTypeId !in activeExposureRoomIds) return
        activeExposureRoomIds.remove(roomTypeId)
        trackEventEnd(
            eventCode = EVENT_CODE_IMPRESSION,
            timerKey = roomTypeId
        )
    }

    fun trackAllRoomExposureEnd() {
        activeExposureRoomIds.toList().forEach(::trackRoomExposureEnd)
    }

    private fun trackClickEvent(
        buttonName: String,
        buttonType: String? = null,
        roomType: String? = null,
        rateName: String? = null
    ) {
        trackEvent(EVENT_CODE_CLICK) {
            put(PARAM_BUTTON_NAME, buttonName)
            put(PARAM_BUTTON_TYPE, buttonType ?: BUTTON_TYPE_DEFAULT)
            roomType?.let {
                put(PARAM_ROOM_TYPE, roomType)
            }
            rateName?.let {
                put(PARAM_RATE_NAME, rateName)
            }
        }
    }
}
