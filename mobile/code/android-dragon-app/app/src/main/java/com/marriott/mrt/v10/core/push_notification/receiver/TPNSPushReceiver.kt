package com.marriott.mrt.v10.core.push_notification.receiver

import android.content.Context
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.push.PushHostComponent
import com.marriott.mrt.core.push.PushNotificationModel
import com.marriott.mrt.core.push.PushNotificationProvider
import com.tencent.android.tpush.XGPushBaseReceiver
import com.tencent.android.tpush.XGPushClickedResult
import com.tencent.android.tpush.XGPushRegisterResult
import com.tencent.android.tpush.XGPushShowedResult
import com.tencent.android.tpush.XGPushTextMessage

class TPNSPushReceiver : XGPushBaseReceiver() {

    private val tag: String? by lazy { TPNSPushReceiver::class.simpleName }

    override fun onRegisterResult(p0: Context?, p1: Int, p2: XGPushRegisterResult?) {
        //no-op
    }

    override fun onUnregisterResult(p0: Context?, p1: Int) {
        //no-op
    }

    override fun onSetTagResult(p0: Context?, p1: Int, p2: String?) {
        //no-op
    }

    override fun onDeleteTagResult(p0: Context?, p1: Int, p2: String?) {
        //no-op
    }

    override fun onSetAccountResult(p0: Context?, p1: Int, p2: String?) {
        //no-op
    }

    override fun onDeleteAccountResult(p0: Context?, p1: Int, p2: String?) {
        //no-op
    }

    override fun onSetAttributeResult(p0: Context?, p1: Int, p2: String?) {
        //no-op
    }

    override fun onQueryTagsResult(p0: Context?, p1: Int, p2: String?, p3: String?) {
        //no-op
    }

    override fun onDeleteAttributeResult(p0: Context?, p1: Int, p2: String?) {
        //no-op
    }

    override fun onTextMessage(context: Context?, pushMessage: XGPushTextMessage?) {
        TLogger.d(tag, "OnTextMessage Received:::$pushMessage")
        if (context != null && pushMessage != null) {
            buildPushNotificationModel(pushMessage)?.let { model ->
                val pushHostComponent = context.applicationContext as PushHostComponent
                val callback =
                        pushHostComponent.providePushNotificationProvider() as? PushNotificationCallback
                callback?.onMessageReceived(model)
            } ?: let {
                TLogger.e(tag, "No push content available")
            }
        }
    }

    // Build a push notification
    private fun buildPushNotificationModel(pushMessage: XGPushTextMessage): PushNotificationModel? =
            pushMessage.content?.let {
                Gson().fromJson(it, PushPayload::class.java).let { payload ->
                    PushNotificationModel(
                            deliveryId = payload.deliveryId,
                            logId = payload.logId,
                            title = payload.title,
                            body = payload.body,
                            sn = payload.sn,
                            actionLocKey = payload.actionLocKey,
                            lockKey = payload.lockKey,
                            actionId = payload.actionId,
                            altCustId = payload.altCustId,
                            registrationToken = payload.registrationToken,
                            serviceRequestId = payload.serviceRequestId,
                            destinationUrl = payload.destinationUrl,
                            tUrl = payload.tUrl,
                            url = payload.url,
                            brandCode = payload.brandCode,
                            mutableContent = payload.mutableContent,
                            programName = payload.programName,
                            campaignKey = payload.campaignKey,
                            confirmationNumber = payload.confirmationNumber,
                            category = payload.category,
                            badge = payload.badge,
                            timeMessageReceived = System.currentTimeMillis(),
                            sourceId = payload.sourceId,
                            sentTime = payload.sentTime,
                            sound = payload.sound,
                            customerKey = payload.customerKey,
                            propertyCode = payload.propertyCode,
                            analyticsActionName = payload.analyticsActionName,
                            rawPayload = it
                    )
                }
            }

    override fun onNotificationClickedResult(p0: Context?, p1: XGPushClickedResult?) {
        // no-op
    }

    override fun onNotificationShowedResult(p0: Context?, p1: XGPushShowedResult?) {
        //no-op
    }

    /**
     * An interface to receive the push event from this receiver.We are using this interface in [PushNotificationProviderImpl]
     */
    interface PushNotificationCallback {

        fun onMessageReceived(model: PushNotificationModel)
    }

    /**
     * Push load sent by TPNS
     */
    private class PushPayload(
            @SerializedName(PushNotificationProvider.DELIVERY_ID_KEY) val deliveryId: String?,
            @SerializedName(PushNotificationProvider.BROAD_LOG_ID_KEY) val logId: String?,
            @SerializedName(PushNotificationProvider.TITLE_KEY) val title: String?,
            @SerializedName(PushNotificationProvider.BODY_KEY) val body: String?,
            @SerializedName(PushNotificationProvider.SN_KEY) val sn: String?,
            @SerializedName(PushNotificationProvider.ACTION_LOC_KEY) val actionLocKey: String?,
            @SerializedName(PushNotificationProvider.LOC_KEY) val lockKey: String?,
            @SerializedName(PushNotificationProvider.BADGE_KEY) val badge: String?,
            @SerializedName(PushNotificationProvider.CATEGORY_KEY) val category: String?,
            @SerializedName(PushNotificationProvider.SOUND_KEY) val sound: String?,
            @SerializedName(
                    PushNotificationProvider.REGISTRATION_TOKEN_KEY
            ) val registrationToken: String?,
            @SerializedName(PushNotificationProvider.CUSTOMER_KEY) val customerKey: String?,
            @SerializedName(PushNotificationProvider.SENT_TIME_KEY) val sentTime: String?,
            @SerializedName(
                    PushNotificationProvider.SERVICE_REQUEST_ID_KEY
            ) val serviceRequestId: String?,
            @SerializedName(PushNotificationProvider.TURL_KEY) val tUrl: String?,
            @SerializedName(PushNotificationProvider.DESTINATION_URL) val destinationUrl: String?,
            @SerializedName(
                    PushNotificationProvider.MUTABLE_CONTENT_KEY
            ) val mutableContent: String?,
            @SerializedName(PushNotificationProvider.PROPERTY_CODE_KEY) val propertyCode: String?,
            @SerializedName(PushNotificationProvider.ALT_CUST_ID_KEY) val altCustId: String?,
            @SerializedName(PushNotificationProvider.BRAND_CODE_KEY) val brandCode: String?,
            @SerializedName(PushNotificationProvider.ACTION_ID_KEY) val actionId: String?,
            @SerializedName(PushNotificationProvider.URL_KEY) val url: String?,
            @SerializedName(PushNotificationProvider.PROGRAM_NAME) val programName: String?,
            @SerializedName(PushNotificationProvider.CAMPAIGN_KEY) val campaignKey: String?,
            @SerializedName(
                    PushNotificationProvider.CONFIRMATION_NUMBER_KEY
            ) val confirmationNumber: String?,
            @SerializedName(PushNotificationProvider.SOURCE_ID_KEY) val sourceId: String?,
            @SerializedName(PushNotificationProvider.TRACK_ACTION) val analyticsActionName: String?
    )
}
