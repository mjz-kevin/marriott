package com.marriott.mrt.v10.core.push_notification.base

import android.content.SharedPreferences
import android.os.Build
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.work.WorkManager
import com.adobe.marketing.mobile.CampaignClassic
import com.adobe.marketing.mobile.MobileCore
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.push.CampaignConfig
import com.marriott.mrt.core.push.NotificationTypes
import com.marriott.mrt.core.push.PushEvents
import com.marriott.mrt.core.push.PushNotificationModel
import com.marriott.mrt.core.push.PushNotificationProvider
import com.marriott.mrt.core.push.PushNotificationProvider.Companion.BROAD_LOG_ID_KEY_LONG
import com.marriott.mrt.core.push.PushNotificationProvider.Companion.DELIVERY_ID_KEY_LONG
import com.marriott.mrt.core.push.PushNotificationProvider.Companion.PUSH_RECEIVED
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.LocaleToLanguageHeaderString
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants.TRANSACTIONAL_PUSH_ACTION_OPEN
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants.TRANSACTIONAL_PUSH_EVENT_DEV_KEY
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants.TRANSACTIONAL_PUSH_EVENT_KEY
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants.TURL_MARKETING_PUSH
import com.marriott.mrt.v10.core.push_notification.push_handling.PushConstants.TURL_TRANSACTIONAL_PUSH
import com.marriott.mrt.v10.core.push_notification.push_handling.handleNotification
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.internal.toHexString
import java.util.Locale
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class PushNotificationRepository @Inject constructor(
        val pushNotificationProvider: PushNotificationProvider,
        val applicationScope: CoroutineScope,
        val authManager: AuthManager,
        val okHttpClient: OkHttpClient,
        private val workManager: WorkManager,
        private val debugRepository: DebugRepository,
        @Named(SharedPreferenceConstants.NotificationPrefs.NAME) val notificationPreferences: SharedPreferences
) : LifecycleEventObserver {

    private val tag: String? by lazy { PushNotificationRepository::class.simpleName }
    private val receiveAllPushFlow: MutableSharedFlow<PushNotificationModel> by lazy { MutableSharedFlow() }
    private var isAppVisible = false

    // The objective of this variable is to use for initialize function only .
    // We should not use this variable for any other purpose
    private var stayPushValue = false

    /**
     * Map is used to store the flow references created for each push notification.
     */
    private val map: MutableMap<String, MutableSharedFlow<PushNotificationModel>> by lazy {
        mutableMapOf()
    }

    private val tokenFlow: MutableSharedFlow<Pair<String, Boolean>> by lazy {
        MutableSharedFlow()
    }

    // This variable tells the stay push notification subscription status
    var shouldUpdateStayNotificationFromSharedPrefs
        get() = notificationPreferences.getBoolean(
                SharedPreferenceConstants.NotificationPrefs.Keys.SHOULD_UPDATE_STAY_PUSH_STATUS,
                false
        )
        set(value) = notificationPreferences.edit().putBoolean(
                SharedPreferenceConstants.NotificationPrefs.Keys.SHOULD_UPDATE_STAY_PUSH_STATUS,
                value
        ).apply()

    init {
        // Listen for push notification event
        applicationScope.launch {
            pushNotificationProvider.onPushNotificationReceivedEvent().collect {
                when (it) {
                    is PushEvents.PushNotificationEvent -> {
                        receiveMessage(it.pushNotificationModel)
                    }

                    is PushEvents.PushRegistrationTokenEvent -> {
                        onTokenRefreshed(it.token)
                    }
                }
            }
        }
    }

    /**
     * Method is called when lifecycle state is changed
     */
    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        isAppVisible = event.targetState.isAtLeast(Lifecycle.State.RESUMED)
    }

    /**
     * Method is called when token is refreshed. It is just used for
     * Firebase.
     */
    private suspend fun onTokenRefreshed(newToken: String) {
        TLogger.d(tag, "OnNewTokenReceived onTokenRefreshed:$newToken")
        authManager.customerId?.let { customerId ->
            if (customerId.isNotEmpty()) {
                (registerToAdobeCampaign(customerId, newToken))
                tokenFlow.emit(Pair(newToken, stayPushValue))
            }
        }
    }

    fun setStayPushValue(stayPushValue: Boolean) {
        this.stayPushValue = stayPushValue
    }

    /** Method initializes the push notification service. */
    suspend fun initialize(
            customerId: String,
            stayPushValue: Boolean,
            marketingOptIn: Boolean = false
    ): Boolean {
        this.stayPushValue = stayPushValue
        return if (pushNotificationProvider.isServiceReady()) {
            TLogger.d(tag, "Push Registration Success")
            registerToAdobeCampaign(
                    customerId = customerId,
                    isStayPushOptIn = stayPushValue,
                    isMarketingOptIn = marketingOptIn
            )
        } else {
            false
        }
    }

    /** Method registers the device to Adobe Campaign */
    suspend fun registerToAdobeCampaign(
            customerId: String,
            token: String = "",
            isMarketingOptIn: Boolean = false,
            isStayPushOptIn: Boolean = true
    ): Boolean {
        val newToken = token.takeIf { it.isNotEmpty() }
                ?: pushNotificationProvider.getRegistrationToken()
        return if (!newToken.isNullOrEmpty()) {
            pushNotificationProvider.registerToAdobeCampaign(
                    CampaignConfig(
                            customerId = customerId,
                            language = LocaleToLanguageHeaderString.getLanguageHeaderString(Locale.CHINA),
                            osVersion = Build.VERSION.SDK_INT.toString(),
                            clientToken = newToken,
                            appVersion = BuildConfig.VERSION_NAME,
                            isProd = BuildConfig.IS_PROD,
                            isMarketingOptIn = isMarketingOptIn,
                            isOptIn = isStayPushOptIn,
                            okHttpClient = okHttpClient
                    )
            )
        } else {
            false
        }
    }

    /**
     * Method allows to receive the push notification
     */
    @ExperimentalCoroutinesApi
    fun onPushNotificationEvent(vararg pushType: NotificationTypes): Flow<PushNotificationModel> =
            when {
                pushType.isEmpty() -> {
                    receiveAllPushFlow
                }

                pushType.size == 1 -> {
                    map.computeIfAbsent(pushType[0].type) {
                        MutableSharedFlow(0)
                    }
                }

                else -> {
                    merge(
                            *pushType.map {
                                map.computeIfAbsent(it.type) {
                                    MutableSharedFlow(0)
                                }
                            }.toTypedArray()
                    )
                }
            }

    suspend fun getGuestServiceId() = pushNotificationProvider.getGuestServiceDeviceId()

    fun onTokenRefreshedEvent(): Flow<Pair<String, Boolean>> = tokenFlow

    /**
     * Method processes the push notification and delivers to appropriate channel
     */
    private suspend fun receiveMessage(pushNotificationModel: PushNotificationModel) {
        // Record the raw payload for the debug push notification console (in-memory, debug only).
        if (BuildConfig.DEBUG) {
            debugRepository.addPushPayload(pushNotificationModel.rawPayload)
        }
        // Process Message received
        when (pushNotificationModel.tUrl) {
            TURL_TRANSACTIONAL_PUSH -> {
                //Required for Campaign V8.
                val action = pushNotificationModel.analyticsActionName?.orNull()
                        ?: if (BuildConfig.IS_PROD) {
                            TRANSACTIONAL_PUSH_EVENT_KEY
                        } else {
                            TRANSACTIONAL_PUSH_EVENT_DEV_KEY
                        }

                val deliveryId = pushNotificationModel.deliveryId
                // For Adobe RT tracking, it's required to convert the long string to hex string
                // Hex string format must always be in lowercase
                val logId = pushNotificationModel.logId?.toLong() ?: 0
                val hexLogId = logId.toHexString().lowercase()
                MobileCore.trackAction(
                        action,
                        mapOf(
                                BROAD_LOG_ID_KEY_LONG to hexLogId,
                                DELIVERY_ID_KEY_LONG to deliveryId,
                                PUSH_RECEIVED to Value.VAL_1,
                                PushConstants.TRANSACTIONAL_PUSH_ACTION_KEY to TRANSACTIONAL_PUSH_ACTION_OPEN
                        )
                )
            }

            TURL_MARKETING_PUSH -> {
                // Send click event to Campaign
                CampaignClassic.trackNotificationReceive(
                        mapOf(
                                PushNotificationProvider.BROAD_LOG_ID_KEY_MHR to pushNotificationModel.logId,
                                PushNotificationProvider.DELIVERY_ID_KEY_MHR to pushNotificationModel.deliveryId,
                                PushNotificationProvider.BROAD_LOG_ID_KEY to pushNotificationModel.logId,
                                PushNotificationProvider.DELIVERY_ID_KEY to pushNotificationModel.deliveryId,
                                PUSH_RECEIVED to Value.VAL_1
                        )
                )
            }
        }

        if (isAppVisible) {
            // Send pushes if someone is subscribing for all pushes
            receiveAllPushFlow.let {
                if (it.subscriptionCount.value > 0) {
                    it.emit(pushNotificationModel)
                }
            }
            // Send the push to the subscriber if any
            map[pushNotificationModel.actionId].run {
                when {
                    this?.subscriptionCount?.value.getOrDefault(0) > 0 -> this?.emit(
                            pushNotificationModel
                    )

                    else -> {
                        workManager.handleNotification(pushNotificationModel)
                    }
                }
            }
        } else {
            //handle pushes if App is in background
            workManager.handleNotification(pushNotificationModel)
        }
        TLogger.d(tag, "Message Received")
    }

    /**
     * @return true if the push service (FCM or TPNS) is enabled. This means a token can be accessed.
     */
    suspend fun isServiceEnabled(): Boolean = pushNotificationProvider.isServiceEnabled()

    suspend fun onSignOut(): Boolean = authManager.customerId?.let {
        pushNotificationProvider.unregisterFromAdobeCampaign(
                okHttpClient = okHttpClient,
                customerId = it,
                isProd = BuildConfig.IS_PROD
        )
    } ?: false

    suspend fun isPushServiceEnabled() = pushNotificationProvider.isServiceEnabled()

    fun onServiceInitialized() = pushNotificationProvider.onServiceInitialized()

}
