package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.analytics

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Key
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.MHR
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info.GuestExperienceQuickActions
import javax.inject.Inject

class GuestExperienceAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {
    //https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/942702798/Guest+Experience+Adobe+Analytics+Tagging
    companion object {
        const val PAGE_NAME = "Active Stay|Guest Experience"
        private const val GUEST_EXPERIENCE_MASTER_TAG = "Guest Experience"
        private const val CTA_PREFIX = "CTA"
        private const val QUICK_ACTION_PREFIX = "Guest Experience|Quick Action"
        const val WHILE_HERE_GOLF = "Golf"
        const val WHILE_HERE_SPA = "Spa"
        const val WHILE_HERE_FITNESS = "Fitness"
        const val WHILE_HERE_ATTRACTIONS = "Attractions"
        const val WHILE_HERE_DINING = "Dining"
        const val WHILE_HERE_LINK_HOTEL_DETAILS = "Hotel Details"
        const val WHILE_HERE_LINK_PARKING_AND_TRANSIT = "Parking & Transit"
        const val WHILE_HERE_LINK_PLAN_YOUR_STAY = "Plan Your Stay"
        const val RESERVATION_HUB_VIEW_DETAILS = "View Details"
        const val RESERVATION_HUB_REQUEST_UPGRADE = "Request Upgrade"
        const val RESERVATION_HUB_MODIFY_OR_CANCEL_RESERVATION = "Modify or Cancel Reservation"
        const val RESERVATION_HUB_REQUEST_MOBILE_KEY = "Request Mobile Key"
        const val RESERVATION_HUB_MOBILE_KEY = "Mobile Key"
        const val RESERVATION_HUB_ROOM_UPGRADE = "Room Upgrade"
        const val RESERVATION_HUB_CUSTOMIZE_YOUR_STAY = "Customize Your Stay"
    }

    /**
     * Guest Experience Quick Actions mapping to Analytics Tag
     */
    private val guestExperienceQuickActionsConstants by lazy {
        mutableMapOf<GuestExperienceQuickActions, String>().apply {
            put(GuestExperienceQuickActions.UNLOCK_DOOR, "$QUICK_ACTION_PREFIX|Unlock Door")
            put(GuestExperienceQuickActions.ADD_TO_CALENDAR, "$QUICK_ACTION_PREFIX|Add to Calendar")
            put(
                    GuestExperienceQuickActions.MODIFY_RESERVATION,
                    "$QUICK_ACTION_PREFIX|Modify Reservation"
            )
            put(GuestExperienceQuickActions.GET_DIRECTIONS, "$QUICK_ACTION_PREFIX|Get Directions")
            put(
                    GuestExperienceQuickActions.REQUEST_SERVICES,
                    "$QUICK_ACTION_PREFIX|Request Services"
            )
            put(GuestExperienceQuickActions.MESSAGE, "$QUICK_ACTION_PREFIX|Message")
            put(GuestExperienceQuickActions.TRACK_SHUTTLE, "$QUICK_ACTION_PREFIX|Track Shuttle")
            put(GuestExperienceQuickActions.CALL, "$QUICK_ACTION_PREFIX|Call")
            put(GuestExperienceQuickActions.ADD_TO_WISHLIST, "$QUICK_ACTION_PREFIX|Wishlist")
            put(GuestExperienceQuickActions.SHARE, "$QUICK_ACTION_PREFIX|Share")
            put(GuestExperienceQuickActions.ORDER_FOOD, "$QUICK_ACTION_PREFIX|Order Food")
            put(GuestExperienceQuickActions.RESERVE_RIDE, "$QUICK_ACTION_PREFIX|Request Uber")
            put(GuestExperienceQuickActions.CONTACT_SONDER, "$QUICK_ACTION_PREFIX|Contact Sonder")
        }
    }

    private val guestExperienceContextData: HashMap<String, String> = HashMap()

    override fun pageName(): String = PAGE_NAME

    enum class GuestExperienceActions(val key: String) {
        CHECK_IN_CTA(key = "$GUEST_EXPERIENCE_MASTER_TAG|$CTA_PREFIX|Check In"),
        EDIT_CHECK_IN_CTA(key = "$GUEST_EXPERIENCE_MASTER_TAG|$CTA_PREFIX|Edit Check In"),
        CHECK_OUT_CTA(key = "$GUEST_EXPERIENCE_MASTER_TAG|$CTA_PREFIX|Check Out"),
        HERO_BACK(key = "$GUEST_EXPERIENCE_MASTER_TAG|Hero|Back"),
        HERO_UPDATES(key = "$GUEST_EXPERIENCE_MASTER_TAG|Hero|Updates"),
        ROOM_NUMBER_TOGGLE(key = "$GUEST_EXPERIENCE_MASTER_TAG|Room Number|Toggle"),
        DINING_VIEW_ALL(key = "$GUEST_EXPERIENCE_MASTER_TAG|Dining|View All"),
        DINING_CARD(key = "$GUEST_EXPERIENCE_MASTER_TAG|Dining|Dining Option"),
        DINING_NEARBY(key = "$GUEST_EXPERIENCE_MASTER_TAG|Dining|Nearby"),
        WHILE_HERE_CARD(key = "$GUEST_EXPERIENCE_MASTER_TAG|While You're Here|Tile"),
        WHILE_HERE_LIST_LINK(key = "$GUEST_EXPERIENCE_MASTER_TAG|While You're Here|List Link"),
        RESERVATION_HUB_LIST_LINK(key = "$GUEST_EXPERIENCE_MASTER_TAG|Reservation Hub|"),
        TRAVELERS_CONTENT(key = "$GUEST_EXPERIENCE_MASTER_TAG|Traveler's Content|Explore")
    }

    /**
     * Tracks AJO page view for Guest Experience during pre-arrival.
     *
     * AJO page view events are used to dynamically display marketing content using the Adobe SDK,
     * differing from our standard page view calls. If AJO content is setup in Adobe for [pageName],
     * then this call will result in page content being displayed overtop the page this is called from.
     */
    fun trackAJOPageOpen(
            propertyName: String,
            propertyCode: String,
            brandCode: String,
    ) {
        val customPageData = mutableMapOf<String, Any>().apply {
            put(Key.PROPERTY_NAME, propertyName)
            put(Key.PROPERTY_CODE, propertyCode)
            put(Key.BRAND_CODE, brandCode)
            put(Key.STAY_STATUS, Value.PRE_ARRIVAL)
        }

        marriottAnalytics.trackAJOPageView(pageName(), customPageData)
    }

    /**
     * Adds property information to contextData. This needs to be passed for all GE analytics calls
     */
    fun addPropertyData(
            propertyCode: String,
            brandCode: String,
            propertyCity: String,
            propertyCountry: String
    ) {
        guestExperienceContextData["mrt.propertyCode"] = propertyCode
        guestExperienceContextData["mrt.brandCode"] = brandCode
        guestExperienceContextData["mrt.propertyCity"] = propertyCity
        guestExperienceContextData["mrt.propertyCountry"] = propertyCountry
    }

    /**
     * Adds trip related information to contextData. This needs to be passed for all GE analytics calls
     */
    fun addTripData(
            endDate: String,
            daysToCheckin: String,
            isSMB: String,
            tripStatus: String
    ) {
        guestExperienceContextData["mrt.endDate"] = endDate
        guestExperienceContextData["mrt.daysToCheckin"] = daysToCheckin
        guestExperienceContextData["mrt.isSMB"] = isSMB
        guestExperienceContextData["mrt.tripStatus"] = tripStatus
    }

    /**
     * Tracks Action click events
     * @param action - Action  from GuestExperienceActions
     */
    fun trackGuestExperienceAction(action: GuestExperienceActions) {
        val actionEvent = AnalyticsEvent.Action(pageName(), action.key).apply {
            contextData.putAll(guestExperienceContextData)
        }
        marriottAnalytics.trackAction(actionEvent)
    }

    /**
     * Tracks Trip Updates (Bell icon) click event
     * @param hasUpdates - true if any unread updates.
     */
    fun trackTripUpdatesClick(hasUpdates: Boolean) {
        val actionEvent = AnalyticsEvent.Action(
                pageName(),
                GuestExperienceActions.HERO_UPDATES.key
        ).apply {
            contextData[MHR + "hasUpdate"] = hasUpdates.toString()
            contextData.putAll(guestExperienceContextData)
        }
        marriottAnalytics.trackAction(actionEvent)
    }

    /**
     * Tracks Room Number Toggle event
     * @param showNumber - true if the umber is shown
     */
    fun trackRoomNumberToggle(showNumber: Boolean) {
        val actionEvent = AnalyticsEvent.Action(
                pageName(),
                GuestExperienceActions.ROOM_NUMBER_TOGGLE.key
        ).apply {
            contextData[MHR + "rn.show"] = showNumber.toString()
            contextData.putAll(guestExperienceContextData)
        }
        marriottAnalytics.trackAction(actionEvent)
    }

    /**
     * Tracks different quick action events in GE
     * @param action - QuickAction type clicked
     * @param isPrimaryAction - true if it is a primary quick action (Unlock Door)
     * @param isWishListed - true if the property is wishlisted - needed for Add to Wishlist
     */
    fun trackQuickActionClick(
            action: GuestExperienceQuickActions,
            isPrimaryAction: Boolean = false,
            isWishListed: Boolean = false
    ) {
        val actionEvent = AnalyticsEvent.Action(
                pageName(),
                guestExperienceQuickActionsConstants[action].orEmpty()
        ).apply {
            contextData[MHR + "qac.isPrimaryAction"] = isPrimaryAction.toString()
            if (action == GuestExperienceQuickActions.ADD_TO_WISHLIST) {
                contextData[MHR + "qac.isWishlisted"] = isWishListed.toString()
            }
            contextData.putAll(guestExperienceContextData)
        }
        marriottAnalytics.trackAction(actionEvent)
    }

    /**
     * Tracks Dining Card click event
     * @param diningName - name of the restaurant
     * @param hasImage - true if the dining has an associated image
     */
    fun trackDiningCardClick(diningName: String, hasImage: Boolean) {
        val actionEvent = AnalyticsEvent.Action(
                pageName(),
                GuestExperienceActions.DINING_CARD.key
        ).apply {
            contextData[MHR + "dining.name"] = diningName
            contextData[MHR + "dining.hasImage"] = hasImage.toString()
            contextData.putAll(guestExperienceContextData)
        }
        marriottAnalytics.trackAction(actionEvent)
    }

    /**
     * Tracks Dining nearByCard Click event
     * @param nearByCount - count of nearBy restaurants
     */
    fun trackNearByCardClick(nearByCount: String) {
        val actionEvent = AnalyticsEvent.Action(
                pageName(),
                GuestExperienceActions.DINING_NEARBY.key
        ).apply {
            contextData[MHR + "dining.nearbyCount"] = nearByCount
            contextData.putAll(guestExperienceContextData)
        }
        marriottAnalytics.trackAction(actionEvent)
    }

    /**
     * Tracks While You're Here Card click event
     * @param tileType - type of the tile - spa, golf, fitness etc
     * @param hasImage - true if the card has an associated image
     */
    fun trackWhileHereCardClick(tileType: String, hasImage: Boolean) {
        val actionEvent = AnalyticsEvent.Action(
                pageName(),
                GuestExperienceActions.WHILE_HERE_CARD.key
        ).apply {
            contextData[MHR + "wyh.tile.type"] = tileType
            contextData[MHR + "wyh.tile.hasImage"] = hasImage.toString()
            contextData.putAll(guestExperienceContextData)
        }
        marriottAnalytics.trackAction(actionEvent)
    }

    /**
     * Tracks While You're Here List Link click event
     * @param linkTitle - link title - parking, hotel amenities, plan your stay
     */
    fun trackWhileHereListLinkClick(linkTitle: String) {
        val actionEvent = AnalyticsEvent.Action(
                pageName(),
                GuestExperienceActions.WHILE_HERE_LIST_LINK.key
        ).apply {
            contextData[MHR + "wyh.link.title"] = linkTitle
            contextData.putAll(guestExperienceContextData)
        }
        marriottAnalytics.trackAction(actionEvent)
    }

    /**
     * Tracks ReservationHub List Link click event
     * @param linkTitle - link title - Reservation Details, Request Upgrade, Modify etc
     */
    fun trackReservationHubLinkClick(linkTitle: String) {
        val actionEvent = AnalyticsEvent.Action(
                pageName(),
                GuestExperienceActions.RESERVATION_HUB_LIST_LINK.key + linkTitle
        ).apply {
            contextData.putAll(guestExperienceContextData)
        }
        marriottAnalytics.trackAction(actionEvent)
    }

    /**
     * Tracks Traveler's Content click event
     * @param location - location of the content
     * @param isCityDestination - isCity
     */
    fun trackTravelersContentClick(location: String, isCityDestination: Boolean) {
        val actionEvent = AnalyticsEvent.Action(
                pageName(),
                GuestExperienceActions.TRAVELERS_CONTENT.key
        ).apply {
            contextData[MHR + "tc.location"] = location
            contextData[MHR + "tc.isCityDestination"] = isCityDestination.toString()
            contextData.putAll(guestExperienceContextData)
        }
        marriottAnalytics.trackAction(actionEvent)
    }
}
