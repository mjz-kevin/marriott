package com.marriott.mrt.core.push

import kotlinx.coroutines.flow.Flow
import okhttp3.OkHttpClient

/**
 * This interface provides the functions to integrate the Push notification service into the application.
 */
interface PushNotificationProvider {

    /**
     * A Constant object holds the json keys used in push payload. We should not modify any of these
     * keys without a thorough evaluation.
     */
    companion object {
        const val PUSH_NOTIFICATION_REGISTRATION_TOKEN = "push_notification_registration_token"
        const val PUSH_NOTIFICATION_DEVICE_ID = "push_notification_device_id"
        const val DELIVERY_ID_KEY_MHR = "mhr.campaign.did"
        const val BROAD_LOG_ID_KEY_MHR = "mhr.campaign.mid"
        const val DELIVERY_ID_KEY = "_dId"
        const val BROAD_LOG_ID_KEY = "_mId"
        const val DELIVERY_ID_KEY_LONG = "deliveryId"
        const val BROAD_LOG_ID_KEY_LONG = "broadlogId"
        const val TITLE_KEY = "title"
        const val BODY_KEY = "_msg"
        const val SN_KEY = "SN"
        const val ACTION_LOC_KEY = "actionLocKey"
        const val LOC_KEY = "loc-key"
        const val ACTION_ID_KEY = "action_id"
        const val BADGE_KEY = "badge"
        const val CATEGORY_KEY = "category"
        const val SOUND_KEY = "sound"
        const val CONFIRMATION_NUMBER_KEY = "cnum"
        const val CAMPAIGN_KEY = "ck"
        const val SOURCE_ID_KEY = "sourceId"
        const val REGISTRATION_TOKEN_KEY = "registrationToken"
        const val CUSTOMER_KEY = "nck"
        const val SENT_TIME_KEY = "google.sent_time"
        const val SERVICE_REQUEST_ID_KEY = "srid"
        const val TURL_KEY = "turl"
        const val URL_KEY = "url"
        const val SHARE_TOKEN_KEY = "shareToken"
        const val PROGRAM_NAME = "programName"
        const val DESTINATION_URL = "destinationUrl"
        const val SURVEY_ID_KEY = "surveyId"
        const val PUSH_RECEIVED = "mhr.pushReceived"
        const val PUSH_LAUNCH = "mhr.pushLaunch"
        const val PUSH_TYPE = "mhr.pushType"

        // following Constant is used for analytics
        const val TRACK_ACTION = "trackAction"

        // Rich Message
        const val MUTABLE_CONTENT_KEY = "mutable-content"
        const val PROPERTY_CODE_KEY = "property-code"
        const val ALT_CUST_ID_KEY = "alt-cust-id"
        const val BRAND_CODE_KEY = "brand-code"
    }

    /**
     * Method is used to check if the push service is ready for registration with MPG and other backend systems.
     */
    suspend fun isServiceReady(): Boolean

    /**
     * Method provides the [Flow] to receive the push notification. Caller needs to [Flow.collect] the push notification from this flow
     *
     * @return [Flow]
     */
    fun onPushNotificationReceivedEvent(): Flow<PushEvents>

    /**
     * Method returns the registration token. If the service is not registered then it returns NULL
     *
     * @return registration token or NULL
     */
    suspend fun getRegistrationToken(): String?

    /**
     * Returns the Adobe Campaign mobile app UUID (APP_UUID) for the current build environment.
     */
    fun getMobileAppUuid(): String

    /**
     * Method registers the push notification service with Adobe Campaign
     */
    suspend fun registerToAdobeCampaign(campaignConfig: CampaignConfig): Boolean

    /**
     * Returns the device Id
     */
    suspend fun getGuestServiceDeviceId(): String

    /**
     * Method unregisters the app from Adobe campaign
     */
    suspend fun unregisterFromAdobeCampaign(
            okHttpClient: OkHttpClient,
            customerId: String,
            isProd: Boolean
    ): Boolean

    /**
     * Method tells if the push service is enabled or disabled.This method should NOT be used to determine the user's
     * discretion to receive the push.
     */
    suspend fun isServiceEnabled(): Boolean

    /**
     * Methods gets called by push repository to initialize the push service
     */
    fun onServiceInitialized()

}

/**
 * Class holds the values require to send Adobe Campaign
 */
data class CampaignConfig(
        val customerId: String,
        val clientToken: String,
        val osVersion: String,
        val language: String,
        val appVersion: String,
        val okHttpClient: OkHttpClient,
        val isProd: Boolean,
        val isMarketingOptIn: Boolean = true,
        val isOptIn: Boolean = true
)
