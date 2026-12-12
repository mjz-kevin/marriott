package com.marriott.mrt.v10.features.common.debug.sub_features.clear_room_db.view_model

/**
 * List of tables and optional fields to be used to clear records from the Room Model DB
 *
 * @param roomDBTableName human readable name for the table
 * @param fields optional list of fields that can be used to filter the records removed
 */
enum class RoomDBTable(val roomDBTableName: String, val fields: List<String> = emptyList()) {
    BOOKING_MODEL(roomDBTableName = "Booking Model", fields = listOf()),
    LOCATION(roomDBTableName = "Location", fields = listOf()),
    RATE_TYPE(roomDBTableName = "Rate Type", fields = listOf("rateName", "customerId")),
    RECENT_BOOKING_SEARCH(roomDBTableName = "Recent Booking Search", fields = listOf()),
    RECENT_VIEWED(roomDBTableName = "Recent Viewed", fields = listOf())
}
