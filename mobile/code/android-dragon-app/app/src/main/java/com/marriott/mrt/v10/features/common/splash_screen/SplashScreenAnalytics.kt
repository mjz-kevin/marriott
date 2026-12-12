package com.marriott.mrt.v10.features.common.splash_screen

import com.adobe.marketing.mobile.CampaignClassic
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.push.PushNotificationProvider
import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants.TRANSACTIONAL_PUSH_ACTION_CLICK
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants.TRANSACTIONAL_PUSH_EVENT_DEV_KEY
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants.TRANSACTIONAL_PUSH_EVENT_KEY
import okhttp3.internal.toHexString
import javax.inject.Inject

class SplashScreenAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
    BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = ""

    override fun onViewCreated() = Unit

    fun trackDLHomeShortcut() {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(Value.PAGE_NAME_SHORTCUT).apply {
                    uri(Value.LOC_3D_TOUCH, "Home")
                }
        )
    }

    fun trackDLTripsShortcut() {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(Value.PAGE_NAME_SHORTCUT).apply {
                    uri(Value.LOC_3D_TOUCH, "My Reservations")
                }
        )
    }

    fun trackDLAccountShortcut() {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(Value.PAGE_NAME_SHORTCUT).apply {
                    uri(Value.LOC_3D_TOUCH, "My Account")
                }
        )
    }

    fun trackCampaignInformation(campaignKey: String, customerKey: String) {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(Value.PAGE_NAME_ADOBE_CAMPAIGN).apply {
                    adobeCampaign(campaignKey, customerKey)
                }
        )
    }

    fun trackMarketingPush(
            broadLogId: String,
            deliveryId: String,
            actionId: String
    ) = CampaignClassic.trackNotificationClick(
            mapOf(
                    PushNotificationProvider.BROAD_LOG_ID_KEY_MHR to broadLogId,
                    PushNotificationProvider.DELIVERY_ID_KEY_MHR to deliveryId,
                    PushNotificationProvider.BROAD_LOG_ID_KEY to broadLogId,
                    PushNotificationProvider.DELIVERY_ID_KEY to deliveryId,
                    PushNotificationProvider.PUSH_LAUNCH to Value.VAL_1,
                    PushNotificationProvider.PUSH_TYPE to actionId
            )
    )

    fun trackTransactionalPush(
            trackActionId: String,
            broadLogId: String,
            deliveryId: String,
            actionId: String
    ) {
        val action = trackActionId.orNull() ?: if (BuildConfig.IS_PROD) {
            TRANSACTIONAL_PUSH_EVENT_KEY
        } else {
            TRANSACTIONAL_PUSH_EVENT_DEV_KEY
        }

        // For Adobe RT tracking, it's required to convert the long string to hex string
        // Hex string format must always be in lowercase
        val broadLogHexId = broadLogId.toLong().toHexString().lowercase()

        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), action = action).apply {
                    contextData[PushNotificationProvider.BROAD_LOG_ID_KEY_LONG] = broadLogHexId
                    contextData[PushNotificationProvider.DELIVERY_ID_KEY_LONG] = deliveryId
                    contextData[PushConstants.TRANSACTIONAL_PUSH_ACTION_KEY] =
                            TRANSACTIONAL_PUSH_ACTION_CLICK
                    contextData[PushNotificationProvider.PUSH_LAUNCH] = Value.VAL_1
                    contextData[PushNotificationProvider.ACTION_ID_KEY] = actionId
                    contextData[PushNotificationProvider.PUSH_TYPE] = actionId
                }
        )
    }
}
