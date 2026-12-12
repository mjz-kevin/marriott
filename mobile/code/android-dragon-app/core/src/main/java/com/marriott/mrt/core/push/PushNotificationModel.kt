package com.marriott.mrt.core.push

import android.os.Parcelable
import kotlinx.parcelize.IgnoredOnParcel
import kotlinx.parcelize.Parcelize

/**
 * Class represents the push notification data.
 */
@Parcelize
data class PushNotificationModel(
        // Delivery ID provided by Adobe Campaign, needed for tracking
        val deliveryId: String? = null,
        // Broad Log ID provided by Adobe Campaign, needed for tracking
        val logId: String? = null,
        // Push Notification Title Text
        val title: String? = null,
        // Push body message
        val body: String? = null,
        // iOS-parity field: This is an unknown field for both iOS and Android. We are keeping it for potential future use.
        val sn: String? = null,
        // Right-button action for mobile key
        val actionLocKey: String? = null,
        // Required for mobile key
        val lockKey: String? = null,
        // Type of push (i.e. room-ready, check-in, chat, etc.)
        val actionId: String? = null,
        // iOS-parity field
        val badge: String? = null,
        // iOS-parity field
        val category: String? = null,
        // iOS-parity field
        val sound: String? = null,
        // confirmation number
        val confirmationNumber: String? = null,
        // Adobe Campaign Identifier
        val campaignKey: String? = null,
        // Push source is always "adobe"
        val sourceId: String? = null,
        // Registration token from Adobe registration
        val registrationToken: String? = null,
        // Adobe Campaign customer identifier
        val customerKey: String? = null,
        // Adobe Campaign - use marketing or message center URL
        val tUrl: String? = null,
        // Survey URL
        val url: String? = null,
        // Program Name
        val programName: String? = null,
        // Destination URL
        val destinationUrl: String? = null,
        // Rich (mutable) Content
        val mutableContent: String? = null,
        // Property/MARSHA code
        val propertyCode: String? = null,
        // Alt Customer ID
        val altCustId: String? = null,
        // Brand Code
        val brandCode: String? = null,
        // Shared Key Token
        val sharedToken: String? = null,
        // Marriott-specific data members
        val sentTime: String? = null,
        val serviceRequestId: String? = null,
        val timeMessageReceived: Long = 0,
        // Survey Form ID which is currently used with Medallia
        val surveyId: String? = null,
        val analyticsActionName: String? = null,
        // Raw JSON payload as received from the push service. Debug-only, used by the push console.
        val rawPayload: String? = null
) : Parcelable {

    // CHECK-IN AND CHECK-OUT NOTIFICATIONS
    @IgnoredOnParcel
    val isCheckInNotification by lazy {
        actionId.equals(NotificationTypes.CheckInNotification.type, true)
    }

    @IgnoredOnParcel
    val isCheckOutNotification by lazy {
        actionId.equals(NotificationTypes.CheckOutNotification.type, true)
    }

    // ROOM READY NOTIFICATIONS
    @IgnoredOnParcel
    val isRoomReadyNotification by lazy {
        actionId.equals(NotificationTypes.RoomReadyNotification.type, true)
    }

    @IgnoredOnParcel
    val isRoomUpgradeNotification by lazy {
        actionId.equals(NotificationTypes.RoomUpgradeNotification.type, true)
    }

    @IgnoredOnParcel
    val isRoomReadyUpgradeSkipFrontDeskNotification by lazy {
        actionId.equals(NotificationTypes.RoomReadyUpgradeSkipFrontDeskNotification.type, true)
    }

    @IgnoredOnParcel
    val isRoomReadyUpgradeSeeFrontDeskNotification by lazy {
        actionId.equals(NotificationTypes.RoomReadyUpgradeSeeFrontDeskNotification.type, true)
    }

    // CHAT NOTIFICATIONS
    @IgnoredOnParcel
    val isChatNotification by lazy {
        actionId.equals(NotificationTypes.ChatNotification.type, true)
    }

    // MOBILE KEY NOTIFICATIONS
    @IgnoredOnParcel
    val isRoomReadySeeFrontDeskNotification by lazy {
        actionId.equals(NotificationTypes.RoomReadySeeFrontDeskNotification.type, true)
    }

    @IgnoredOnParcel
    val isMobileKeyReadySkipFrontDeskNotification by lazy {
        actionId.equals(NotificationTypes.MobileKeyReadySkipFrontDeskNotification.type, true)
    }

    @IgnoredOnParcel
    val isMobileKeyReadySeeFrontDeskNotification by lazy {
        actionId.equals(NotificationTypes.MobileKeyReadySeeFrontDeskNotification.type, true)
    }

    @IgnoredOnParcel
    val isRoomReadyMobileKeyReadySkipFrontDeskNotification by lazy {
        actionId.equals(
                NotificationTypes.RoomReadyMobileKeyReadySkipFrontDeskNotification.type,
                true
        )
    }

    @IgnoredOnParcel
    val isRoomReadyMobileKeyReadySeeFrontDeskNotification by lazy {
        actionId.equals(
                NotificationTypes.RoomReadyMobileKeyReadySeeFrontDeskNotification.type,
                true
        )
    }

    @IgnoredOnParcel
    val isSNAGuaranteedNotification by lazy {
        actionId.equals(NotificationTypes.SNAGuaranteedNotification.type, true)
    }

    @IgnoredOnParcel
    val isSNADeniedNotification by lazy {
        actionId.equals(NotificationTypes.SNADeniedNotification.type, true)
    }

    @IgnoredOnParcel
    val isProactiveSurveyNotification by lazy {
        actionId.equals(NotificationTypes.ProactiveSurveyNotification.type, true)
    }

    @IgnoredOnParcel
    val isRequestSharedMobileKeyAccessNotification by lazy {
        actionId.equals(NotificationTypes.SharedMobileKeyAccessRequestNotification.type, true)
    }

}
