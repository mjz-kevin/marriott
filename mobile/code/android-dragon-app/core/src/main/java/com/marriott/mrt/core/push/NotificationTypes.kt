package com.marriott.mrt.core.push

import android.app.NotificationChannel
import android.app.NotificationManager

/**
 * This class represents all the push notification types app supports. This class holds the information about the
 * push notification type, its importance( priority) and the channel type they should be part of it.
 *
 */
sealed class NotificationTypes(
        val type: String,
        val importance: Int,
        val channelId: String = CHANNEL_ID_STAY
) {

    companion object {
        /**
         * Channel ID for Stay
         */
        const val CHANNEL_ID_STAY = "com.marriott.mrt.stay"

        /**
         * Channel id for other notifications. Other notifications can be notification to open the link in web
         */
        const val CHANNEL_ID_OTHER = "com.marriott.mrt.other"

        /**
         * Channel id for Survey notifications
         */
        const val CHANNEL_ID_SURVEY = "com.marriott.mrt.survey"

        /**
         * Channel id for Account related notifications.
         */
        const val CHANNEL_ID_ACCOUNT = "com.marriott.mrt.account"

        const val CHANNEL_ID_ON_DEVICE_MONITORING = "com.marriott.mrt.on.device.monitoring"

        /**
         * Returns [NotificationChannel] objects for all channels supported
         */
        fun getChannelTypes() = listOf(
                NotificationChannel(CHANNEL_ID_STAY, "", NotificationManager.IMPORTANCE_HIGH),
                NotificationChannel(CHANNEL_ID_OTHER, "", NotificationManager.IMPORTANCE_DEFAULT),
                NotificationChannel(CHANNEL_ID_SURVEY, "", NotificationManager.IMPORTANCE_DEFAULT),
                NotificationChannel(CHANNEL_ID_ACCOUNT, "", NotificationManager.IMPORTANCE_DEFAULT),
        )

        /**
         * This method returns the [NotificationTypes] object based on the [actionId] passed.
         */
        fun getNotificationType(actionId: String) = when (actionId.uppercase()) {
            ChatNotification.type -> ChatNotification
            CheckInNotification.type -> CheckInNotification
            CheckOutNotification.type -> CheckOutNotification
            RoomReadyMobileKeyReadySkipFrontDeskNotification.type -> RoomReadyMobileKeyReadySkipFrontDeskNotification
            RoomReadyMobileKeyReadySeeFrontDeskNotification.type -> RoomReadyMobileKeyReadySeeFrontDeskNotification
            RoomReadyUpgradeSkipFrontDeskNotification.type -> RoomReadyUpgradeSkipFrontDeskNotification
            RoomReadyUpgradeSeeFrontDeskNotification.type -> RoomReadyUpgradeSeeFrontDeskNotification
            RoomReadyNotification.type -> RoomReadyNotification
            RoomReadySeeFrontDeskNotification.type -> RoomReadySeeFrontDeskNotification
            RoomUpgradeNotification.type -> RoomUpgradeNotification
            DeeplinkNotification.type -> DeeplinkNotification
            ExternalDeepLinkNotification.type -> ExternalDeepLinkNotification
            InvalidStayNotification.type -> InvalidStayNotification
            ProactiveSurveyNotification.type -> ProactiveSurveyNotification
            SNADeniedNotification.type -> SNADeniedNotification
            SNAGuaranteedNotification.type -> SNAGuaranteedNotification
            SurveyNotification.type -> SurveyNotification
            ValidStayNotification.type -> ValidStayNotification
            YourAccountNotification.type -> YourAccountNotification
            MobileKeyReadySeeFrontDeskNotification.type -> MobileKeyReadySeeFrontDeskNotification
            MobileKeyReadySkipFrontDeskNotification.type -> MobileKeyReadySkipFrontDeskNotification
            SharedMobileKeyAccessRequestNotification.type -> SharedMobileKeyAccessRequestNotification
            SharedMobileKeyIdRequiredNotification.type -> SharedMobileKeyIdRequiredNotification
            SharedMobileKeyReadyNotification.type -> SharedMobileKeyReadyNotification
            else ->
                null
        }

    }

    data object CheckInNotification : NotificationTypes(
            "CIE",
            NotificationManager.IMPORTANCE_HIGH,
            CHANNEL_ID_STAY
    )

    /**
     * Notification represents check-out notification.
     * Action type COE
     */
    data object CheckOutNotification : NotificationTypes(
            "COE",
            NotificationManager.IMPORTANCE_HIGH,
            CHANNEL_ID_STAY
    )

    /**
     * Notification sent for valid stay. Action type is VALID
     */
    data object ValidStayNotification : NotificationTypes(
            "valid",
            NotificationManager.IMPORTANCE_DEFAULT,
            CHANNEL_ID_STAY
    )

    /**
     * Notification sent for invalid stay.Action type is INVALID
     */
    data object InvalidStayNotification : NotificationTypes(
            "invalid",
            NotificationManager.IMPORTANCE_DEFAULT,
            CHANNEL_ID_STAY
    )

    /**
     * Notification sent when the room is ready . Action type is RRN
     */
    data object RoomReadyNotification : NotificationTypes(
            "RRN",
            NotificationManager.IMPORTANCE_HIGH,
            CHANNEL_ID_STAY
    )

    /**
     * Notification sent when room is upgraded. Action type is RRU
     */
    data object RoomUpgradeNotification : NotificationTypes(
            "RRU",
            NotificationManager.IMPORTANCE_HIGH
    )

    /**
     * Notification is sent when Room upgrade is not required to stop by at front desk . Action type is RUS
     */
    data object RoomReadyUpgradeSkipFrontDeskNotification : NotificationTypes(
            "RUS",
            NotificationManager.IMPORTANCE_HIGH
    )

    /**
     * Notification is sent when guest is required to stop by at front desk at the time of Room upgrade. Action type is RUN
     */
    data object RoomReadyUpgradeSeeFrontDeskNotification : NotificationTypes(
            "RUN",
            NotificationManager.IMPORTANCE_HIGH
    )

    /**
     * Notification is sent when a new message by an associate is sent to the user. Action type is SFC
     */
    data object ChatNotification : NotificationTypes("SFC", NotificationManager.IMPORTANCE_HIGH)

    // Mobile Key
    data object RoomReadySeeFrontDeskNotification : NotificationTypes(
            "SFD",
            NotificationManager.IMPORTANCE_HIGH
    )

    /**
     * Notification is sent when Mobile key is ready but guest is not required to see front desk. Action type is MRS
     */
    data object MobileKeyReadySkipFrontDeskNotification : NotificationTypes(
            "MRS",
            NotificationManager.IMPORTANCE_HIGH
    )

    /**
     * Notification is sent when Mobile key is ready but guest is required to see front desk. Action type is MRN
     */
    data object MobileKeyReadySeeFrontDeskNotification : NotificationTypes(
            "MRN",
            NotificationManager.IMPORTANCE_HIGH
    )

    /**
     * Notification is sent when room and mobile key is ready but guest is not required to see at front desk. Action type is RMS
     */
    data object RoomReadyMobileKeyReadySkipFrontDeskNotification : NotificationTypes(
            "RMS",
            NotificationManager.IMPORTANCE_HIGH
    )

    /**
     * Notification is sent when room and mobile key is ready but guest is required to see at front desk. Action type is RMN
     */
    data object RoomReadyMobileKeyReadySeeFrontDeskNotification : NotificationTypes(
            "RMN",
            NotificationManager.IMPORTANCE_HIGH
    )

    /**
     * Notification is sent when guest's suite night award request is confirmed. Action type is SNAG
     */
    data object SNAGuaranteedNotification : NotificationTypes(
            "SNAG",
            NotificationManager.IMPORTANCE_HIGH
    )

    /**
     * Notification is sent when guest's suite night award request is denied. Action type is SNAD
     */
    data object SNADeniedNotification : NotificationTypes(
            "SNAD",
            NotificationManager.IMPORTANCE_HIGH
    )

    /**
     * Notification is send for submit survey . Action type is ISS
     */
    data object ProactiveSurveyNotification : NotificationTypes(
            "ISS",
            NotificationManager.IMPORTANCE_DEFAULT,
            CHANNEL_ID_SURVEY
    )

    data object DeeplinkNotification : NotificationTypes(
            "DL",
            NotificationManager.IMPORTANCE_DEFAULT,
            CHANNEL_ID_OTHER
    )

    data object ExternalDeepLinkNotification : NotificationTypes(
            "EL",
            NotificationManager.IMPORTANCE_DEFAULT,
            CHANNEL_ID_OTHER
    )

    data object SurveyNotification : NotificationTypes(
            "SL",
            NotificationManager.IMPORTANCE_DEFAULT,
            CHANNEL_ID_SURVEY
    )

    data object YourAccountNotification : NotificationTypes(
            "YA",
            NotificationManager.IMPORTANCE_DEFAULT,
            CHANNEL_ID_ACCOUNT
    )

    data object SharedMobileKeyAccessRequestNotification : NotificationTypes(
            "SKA",
            NotificationManager.IMPORTANCE_HIGH
    )

    data object SharedMobileKeyIdRequiredNotification : NotificationTypes(
            "SKS",
            NotificationManager.IMPORTANCE_HIGH
    )

    data object SharedMobileKeyReadyNotification : NotificationTypes(
            "SKR",
            NotificationManager.IMPORTANCE_HIGH
    )
}
