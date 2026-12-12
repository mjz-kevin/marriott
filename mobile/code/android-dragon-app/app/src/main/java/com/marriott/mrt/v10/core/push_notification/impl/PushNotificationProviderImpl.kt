package com.marriott.mrt.v10.core.push_notification.impl

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.provider.Settings
import com.google.gson.Gson
import com.huawei.hms.push.HmsMessaging
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.core.config.AppConfig.BASE_PUSH_REGISTER_URL
import com.marriott.mrt.core.config.AppConfig.BASE_PUSH_UNREGISTER_URL
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.push.CampaignConfig
import com.marriott.mrt.core.push.PushEvents
import com.marriott.mrt.core.push.PushNotificationModel
import com.marriott.mrt.core.push.PushNotificationProvider
import com.marriott.mrt.core.push.PushNotificationProvider.Companion.PUSH_NOTIFICATION_DEVICE_ID
import com.marriott.mrt.v10.core.push_notification.receiver.TPNSPushReceiver
import com.tencent.android.tpush.XGIOperateCallback
import com.tencent.android.tpush.XGPushConfig
import com.tencent.android.tpush.XGPushManager
import com.tencent.tpns.baseapi.base.util.ChannelUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.UUID

class PushNotificationProviderImpl constructor(
        val context: Context? = null,
        val sharedPreferences: SharedPreferences,
        private val consentRequired: () -> Boolean,
        private val applicationScope: CoroutineScope,
) : PushNotificationProvider, TPNSPushReceiver.PushNotificationCallback {

    private companion object {
        const val MOBILE_APP_UUID_DEV = "e65d4a85-fae6-4a19-bff0-0e4482b3502f"
        const val MOBILE_APP_UUID_PROD = "5e1f8315-df74-45ac-98c2-fe46a97b6d5a"

        private const val PARAM_MOBILE_APP_UUID = "mobileAppUuid"
        private const val PARAM_APP_VERSION = "appVersion"
        private const val PARAM_OPT_IN_IND = "optInInd"
        private const val PARAM_REGISTRATION_TOKEN = "registrationToken"
        private const val PARAM_USER_KEY = "userKey"
        private const val PARAM_OS_LANGUAGE = "osl"
        private const val PARAM_APP_LANGUAGE = "appLang"
        private const val PARAM_OS_VERSION = "osv"
        private const val PARAM_OS = "os"
        private const val PARAM_MOBILE_DEVICE_ID = "mobileDeviceId"
        private const val PARAM_DEVICE_BRAND = "deviceBrand"
        private const val PARAM_DEVICE_NAME = "deviceName"
        private const val PARAM_MARKETING_OPT_IN_INDICATOR = "mobileMarketingOptInInd"
        private const val DEVICE_ID_MAX_LENGTH = 22
    }

    private val tag: String? by lazy { PushNotificationProviderImpl::class.simpleName }
    private var guestServiceId: String? = null

    private val consumerFlow: MutableSharedFlow<PushEvents> by lazy { MutableSharedFlow() }

    /**
     * Method to retrieve mobile app UUID
     */
    private val mobileAppUuid =
            fun(isProd: Boolean) = if (isProd) MOBILE_APP_UUID_PROD else MOBILE_APP_UUID_DEV

    /**
     * Method returns the stream to receive the push notification
     */
    override fun onPushNotificationReceivedEvent(): Flow<PushEvents> = consumerFlow

    override suspend fun getRegistrationToken(): String? = XGPushConfig.getToken(context)

    override fun getMobileAppUuid(): String = mobileAppUuid(BuildConfig.IS_PROD)

    override fun onMessageReceived(model: PushNotificationModel) {
        TLogger.d(tag, "Message Received>>>>>$model")
        applicationScope.launch {
            consumerFlow.emit(PushEvents.PushNotificationEvent(model))
        }
    }

    override suspend fun isServiceEnabled(): Boolean = !getRegistrationToken().isNullOrEmpty()

    override fun onServiceInitialized() {
        TLogger.d(tag, "TPush:OnAppResume")
        setVendorKeys()
        XGPushManager.registerPush(
            context,
            object : XGIOperateCallback {
            override fun onSuccess(token: Any?, p1: Int) {
                if (token is String) {
                    // Save Registration token
                    TLogger.d(tag, "TPush: RegistrationToken:$token")
                }
            }

            override fun onFail(data: Any?, errorCode: Int, message: String?) {
                TLogger.e(tag, "Registration Failed: $data\n $errorCode\n $message")
            }

        }
        )

    }

    private fun setVendorKeys() {
        XGPushConfig.enableDebug = BuildConfig.DEBUG
        XGPushConfig.setHuaweiDebug(BuildConfig.DEBUG)
        if (ChannelUtils.isBrandHuaWei()) {
            HmsMessaging.getInstance(context).isAutoInitEnabled = true
        } else if (ChannelUtils.isBrandXiaoMi()) {
            XGPushConfig.setMiPushAppId(context, BuildConfig.MI_PUSH_APP_ID)
            XGPushConfig.setMiPushAppKey(context, BuildConfig.MI_PUSH_APP_KEY)
        } else if (isBrandOppo()) {
            XGPushConfig.setOppoPushAppId(context, BuildConfig.OPPO_PUSH_APP_ID)
            XGPushConfig.setOppoPushAppKey(context, BuildConfig.OPPO_PUSH_APP_KEY)
        }
        XGPushConfig.enableOtherPush(context, true)
    }

    override suspend fun isServiceReady(): Boolean = !getRegistrationToken().isNullOrEmpty()

    override suspend fun registerToAdobeCampaign(campaignConfig: CampaignConfig) = withContext(Dispatchers.IO) {
        try {
            val body: RequestBody = Gson().toJson(
                    mapOf(
                            PARAM_REGISTRATION_TOKEN to getRegistrationToken(),
                            PARAM_MOBILE_APP_UUID to mobileAppUuid(campaignConfig.isProd),
                            PARAM_USER_KEY to campaignConfig.customerId,
                            PARAM_APP_LANGUAGE to campaignConfig.language,
                            PARAM_DEVICE_NAME to Build.MODEL,
                            PARAM_DEVICE_BRAND to Build.BRAND,
                            PARAM_OS to "android",
                            PARAM_OS_LANGUAGE to campaignConfig.language,
                            PARAM_OS_VERSION to Build.VERSION.SDK_INT,
                            PARAM_APP_VERSION to campaignConfig.appVersion,
                            PARAM_MOBILE_DEVICE_ID to getGuestServiceDeviceId(),
                            PARAM_MARKETING_OPT_IN_INDICATOR to if (campaignConfig.isMarketingOptIn) 1 else 0,
                            PARAM_OPT_IN_IND to if (campaignConfig.isOptIn) 1 else 0
                    )
            ).toRequestBody("application/json".toMediaType())
            val response = campaignConfig.okHttpClient.newCall(
                    Request.Builder()
                            .url(BASE_PUSH_REGISTER_URL)
                            .post(body)
                            .build()
            ).execute()
            val isSuccess = response.code / 100 == 2
            response.close()
            isSuccess
        } catch (e: Exception) {
            TLogger.e(tag, e.message, e)
            false
        }
    }

    override suspend fun getGuestServiceDeviceId(): String {
        return guestServiceId ?: run {
            generateGuestServiceDeviceId().also { id ->
                guestServiceId = id
            }
        }
    }

    private suspend fun generateGuestServiceDeviceId() =
            sharedPreferences.getString(PUSH_NOTIFICATION_DEVICE_ID, null).let { id ->
                if (id.isNullOrEmpty()) {
                    val deviceId = getRegistrationToken().let { token ->
                        //Guest service id should not be more than 22 characters so we are picking first 22 characters from
                        // registration token to create a unique guest id per login/installation
                        if (!token.isNullOrEmpty() && token.length > DEVICE_ID_MAX_LENGTH) {
                            token.substring(0, DEVICE_ID_MAX_LENGTH)
                        } else if (!consentRequired()) {
                            Settings.Secure.getString(
                                    context?.contentResolver,
                                    Settings.Secure.ANDROID_ID
                            ).run {
                                //Android ID is up to 16 characters. Append random alphanumeric for a total length of 22
                                plus(randomAlphanumeric(DEVICE_ID_MAX_LENGTH - this.length))
                            }
                        } else {
                            /*
                                Fallback that should never happen. The consent dialog should block any of these from
                                firing, but adding just as a precaution.
                             */
                            UUID.randomUUID().toString()
                        }
                    }
                    sharedPreferences.edit().putString(PUSH_NOTIFICATION_DEVICE_ID, deviceId).apply()
                    deviceId
                } else {
                    id
                }
            }

    /**
     * Generates a random alphanumeric string
     *
     * @param length the size of the random string
     */
    private fun randomAlphanumeric(length: Int): String {
        val alphaNumeric = ('A'..'Z') + ('a'..'z') + ('0'..'9')
        return (1..length)
                .map { alphaNumeric.random() }
                .joinToString("")
    }

    /**
     * Method to register the service with Campaign
     */
    override suspend fun unregisterFromAdobeCampaign(
            okHttpClient: OkHttpClient,
            customerId: String,
            isProd: Boolean
    ): Boolean = withContext(Dispatchers.IO) {
        if (isServiceEnabled()) {
            val body: RequestBody = Gson().toJson(
                    mapOf(
                            PARAM_MOBILE_APP_UUID to mobileAppUuid(isProd),
                            PARAM_USER_KEY to customerId,
                            PARAM_REGISTRATION_TOKEN to getRegistrationToken(),
                    )
            ).toRequestBody("application/json".toMediaType())
            val request: Request = Request.Builder()
                    .url(BASE_PUSH_UNREGISTER_URL)
                    .post(body)
                    .build()
            val response = runCatching {
                okHttpClient.newCall(request).execute()
            }.getOrNull() ?: return@withContext false

            val isSuccess = response.code / 100 == 2
            response.close()
            isSuccess
        } else {
            false
        }
    }

    private fun isBrandOppo() = "oppo".equals(Build.BRAND, true) || "oppo".equals(Build.MANUFACTURER, true)
}
