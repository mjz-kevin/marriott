package com.marriott.mrt.v10.core.persistence.models.trips

/**
 * The type of item in the stay details lineup.
 */
enum class TripDetailsItemType(val value: String) {
    DATES_ROOM_NUMBER("datesAndRoomNumber"),
    HOTEL_DETAILS("hotelDetails"),
    PROPERTY_CONTACT_INFO("hotelContactInfo"),
    QUICK_ACTION("quickAction"),
    RESERVATION_DETAILS("reservationDetails"),
    ROOM_DETAILS("roomDetails"),
    WHAT_TO_EXPECT("whatToExpect"),
    UNKNOWN("");

    companion object {

        /**
         * Maps a json value to TripDetailsItemType.
         *
         * @param jsonValue the TripDetailsItemType value.
         */
        fun from(jsonValue: String?): TripDetailsItemType {
            return values().find { itemType -> itemType.value.equals(jsonValue, ignoreCase = true) }
                    ?: UNKNOWN
        }
    }
}

enum class TripDetailsItemSubType(val value: String) {

    UNKNOWN(""),

    /* Dates and Room Number */
    CHECK_IN_CHECK_OUT("checkInCheckOut"),
    CHECK_OUT_ROOM_NUMBER("checkOutRoomNumber"),
    ROOM_NUMBER("roomNumber"),

    /* Hotel Contact Info */
    ADDRESS_ONLY("address"),
    ADDRESS_MAP("addressMap"),

    /* Quick Actions */
    ADD_TO_CALENDAR("addCalendarAction"),
    BOOK_AGAIN("bookAgainAction"),
    CALL_PROPERTY("callPropertyAction"),
    CHAT_FRONT_DESK("chatFrontDeskAction"),
    CHECK_IN("checkIn"),
    CHECK_IN_EDIT("checkInEditAction"),
    CHECK_OUT("checkOutAction"),
    HOTEL_SHUTTLE("hotelShuttleAction"),
    MOBILE_DINING("diningAction"),
    MOBILE_KEY("mobileKeyAction"),
    ROOM_DIRECTIONS("roomDirectionsAction"),
    SERVICE_REQUEST("stayServicesAction");

    companion object {

        /**
         * Maps a json value to TripDetailsActionType.
         *
         * @param jsonValue the TripDetailsActionType value.
         */
        fun from(jsonValue: String?): TripDetailsItemSubType {
            return values().find { itemType -> itemType.value.equals(jsonValue, ignoreCase = true) }
                    ?: UNKNOWN
        }
    }
}

enum class TripDetailsItemTag(val value: String) {

    END_SECTION("endSection"),
    START_SECTION("startSection"),
    HIGHLIGHT_BRAND("highlightBrand");

    companion object {
        /**
         * Maps a json value to TripDetailsItemTag.
         *
         * @param jsonValue the TripDetailsItemTag value.
         */
        fun from(jsonValue: String?): TripDetailsItemTag? {
            return values()
                    .find { itemTag -> itemTag.value.equals(jsonValue, ignoreCase = true) }
        }
    }
}
