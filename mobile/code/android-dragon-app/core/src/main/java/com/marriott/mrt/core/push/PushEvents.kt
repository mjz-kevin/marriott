package com.marriott.mrt.core.push

/**
 * An event class used by the [PushNotificationProvider] to let its handler about the events occured.
 */
sealed class PushEvents {
    /**
     * Event when new push notification is received by service.
     */
    class PushNotificationEvent(val pushNotificationModel: PushNotificationModel) : PushEvents()

    /**
     * This event is triggered when new FCM/TPNS token is refreshed/created
     */
    class PushRegistrationTokenEvent(val token: String) :
            PushEvents()
}
