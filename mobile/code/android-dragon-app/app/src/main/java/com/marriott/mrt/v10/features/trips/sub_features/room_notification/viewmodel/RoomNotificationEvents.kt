package com.marriott.mrt.v10.features.trips.sub_features.room_notification.viewmodel

/**
 * RoomNotificationEvents
 */
sealed class RoomNotificationEvents {
    object HowToUseMobileKey : RoomNotificationEvents()
    object OnBackPressed : RoomNotificationEvents()
}
