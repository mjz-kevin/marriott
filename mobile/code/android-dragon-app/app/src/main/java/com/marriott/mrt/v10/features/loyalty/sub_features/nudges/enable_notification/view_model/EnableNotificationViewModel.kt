package com.marriott.mrt.v10.features.loyalty.sub_features.nudges.enable_notification.view_model

import android.content.SharedPreferences
import android.os.Build
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.push_notification.base.PushNotificationRepository
import com.marriott.mrt.v10.core.repositories.celebration.CelebrationRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common.NudgeUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Named

@HiltViewModel
class EnableNotificationViewModel @Inject constructor(
        private val applicationScope: CoroutineScope,
        val mrtContentResolver: MRTContentResolver,
        val lookupsRepository: LookupsRepository,
        val configRepository: ConfigRepository,
        private val authManager: AuthManager,
        private val userRepository: UserRepository,
        private val enableNotificationAnalytics: EnableNotificationAnalytics,
        private val pushNotificationRepository: PushNotificationRepository,
        private val celebrationRepository: CelebrationRepository,
        private val nudgeUtils: NudgeUtils,
        @Named(SharedPreferenceConstants.NotificationPrefs.NAME) private val notificationPreferences: SharedPreferences
) : MarriottBaseViewModel<EnableNotificationViewState, EnableNotificationViewEvent>(enableNotificationAnalytics) {

    companion object {
        private const val COUNTRY_USA = "US"
        private const val WAIT_TIME: Long = 500
    }
    object SDKUtil {
        fun getVersionSDKInt(): Int {
            return Build.VERSION.SDK_INT
        }
    }

    private var isStayPushNotificationGranted: Boolean = false

    override fun buildInitialState(): EnableNotificationViewState =
            EnableNotificationViewState(buttonTextResId = initializeAllowButtonTitle())

    init {
        setupAnalytics()
        viewModelScope.launch {
            userRepository.userInfo.observeUser().filterTerminalValues().first().value()?.let {
                initData(it)
            } ?: run {
                //Your here means User Info not yet initialized, it's required to wait for 500 millisecond.
                delay(WAIT_TIME)
                userRepository.userInfo.observeUser().filterTerminalValues().first().value()?.let {
                    initData(it)
                }
            }
        }
    }

    /**
     * Called when the user clicks the Close button ('x') or the Enable Notifications button. This
     * will store their push opt-in choice before telling the UI to dismiss the dialog. The opt-in
     * choice is persisted to the backend on the [applicationScope] by the [onDismissDialog] method
     * so it'll also happen if the user drags the dialog to dismiss it.
     */
    fun onCloseClicked(isStayPushNotificationGranted: Boolean) {
        if (isStayPushNotificationGranted.not()) {
            enableNotificationAnalytics.trackSkipState()
        }
        this.isStayPushNotificationGranted = isStayPushNotificationGranted
        sendEvent(EnableNotificationViewEvent.DismissDialog)
    }

    /**
     * Called by the dialog's onDismiss() method to run the push notification setup process in the
     * [applicationScope] so it won't be cancelled after the dialog is closed.
     *
     * This can be triggered either by the user clicking the Close button ('x'), clicking the Enable
     * Notifications button, or by swiping down on the dialog.
     */
    fun onDismissDialog() {
        applicationScope.launch {
            if (authManager.customerId?.isNotEmpty() == true) {
                signUpPushNotification(
                        authManager.customerIdOrEmpty,
                        isStayPushNotificationGranted
                )
            }
        }
    }

    /**
     * user has said they want notifications. Request the permission.
     */
    fun registerToPushNotifications() {
        enableNotificationAnalytics.trackEnableNotificationClick()
        updateState {
            copy(
                    hasTappedRegisterButton = true
            )
        }

        // isPermissionDeniedPermanently - will be true if button title is "Go to Settings",
        // in case of Android 13 and above if user Permanently denies notification,
        // button title will be changed to "Go to Settings".
        sendEvent(
                EnableNotificationViewEvent.RequestNotificationPermission(
                        isPermissionDeniedPermanently = currentState.buttonTextResId == R.string.GO_TO_SETTINGS
                )
        )
    }

    fun onOffersToggleClicked() {
        updateState { copy(isOffersSwitchEnabled = currentState.isOffersSwitchEnabled.not()) }
    }

    /**
     * Once user has signed out we unregister him from notifications
     * So after he logs in again we ask him if he wants to continue
     * receiving notifications if yes we register him again
     */
    fun notificationPermissionReceived(notificationPermissionGranted: Boolean) {
        enableNotificationAnalytics.trackNotificationToggleClick()
        if (!notificationPermissionGranted) return
        if (SDKUtil.getVersionSDKInt() >= Build.VERSION_CODES.TIRAMISU) {
            notificationPreferences.edit().putBoolean(
                    SharedPreferenceConstants.NotificationPrefs.Keys.IS_NOTIFICATION_PERMISSION_DENIED_PERMANENTLY,
                    false
            ).apply()
        }
        onCloseClicked(true)
    }

    /**
     * If Push notification permission is denied permanently so updating button title.
     */
    fun permissionDeniedPermanently() {
        notificationPreferences.edit().putBoolean(
                SharedPreferenceConstants.NotificationPrefs.Keys.IS_NOTIFICATION_PERMISSION_DENIED_PERMANENTLY,
                true
        ).apply()
        updateState {
            copy(buttonTextResId = R.string.GO_TO_SETTINGS)
        }
    }

    fun storeCurrentDateToSharedPrefs() {
        nudgeUtils.resetLastSeenPromotionNudgeTime()
    }

    // Initialize push notification service
    private suspend fun signUpPushNotification(
            customerId: String,
            stayPushValue: Boolean
    ) {
        sendEvent(EnableNotificationViewEvent.DisplayProgressLoader(true))

        // For US users by default isOffersSwitchEnabled is set to true. The user only actually
        // subscribe to offers if they have tapped the Register button.
        val isOffersSubscribed = currentState.hasTappedRegisterButton && currentState.isOffersSwitchEnabled
        if (pushNotificationRepository.initialize(
                        customerId,
                        stayPushValue,
                        marketingOptIn = isOffersSubscribed
                )
        ) {
            val guestServiceId = pushNotificationRepository.getGuestServiceId()
            userRepository.toggleStayPush(
                    stayPushInd = stayPushValue,
                    deviceId = DeviceUtils.Application.getDeviceId(),
                    guestServiceId = guestServiceId
            ).filterTerminalValues().first()

            userRepository.toggleOffersPush(
                    isOffersSubscribed = isOffersSubscribed,
                    customerId = customerId
            )
        }
    }

    private fun initializeAllowButtonTitle(): Int {
        return if (SDKUtil.getVersionSDKInt() >= Build.VERSION_CODES.TIRAMISU && notificationPreferences.getBoolean(SharedPreferenceConstants.NotificationPrefs.Keys.IS_NOTIFICATION_PERMISSION_DENIED_PERMANENTLY, false)) {
            R.string.GO_TO_SETTINGS
        } else if (celebrationRepository.getIsNewJoiner()) {
            R.string.ENABLE_NOTIFICATION_ALLOW_BUTTON_TITLE
        } else {
            R.string.ENABLE_NOTIFICATION_GET_NOTIFIED
        }
    }

    private fun initData(userInfoModel: UserInfoModel) {
        updateState {
            copy(
                    isOffersSwitchEnabled = getOffersSwitchEnabled(userInfoModel)
            )
        }
    }

    private fun getOffersSwitchEnabled(userInfoModel: UserInfoModel): Boolean =
            if (LocaleUtils.isMainlandChinaLocale()) {
                false
            } else {
                userInfoModel.isSubscribedForOffer || userInfoModel.addresses.firstOrNull()?.countryCode.equals(
                        COUNTRY_USA
                ) // flag decide default state of switch
            }

    private fun setupAnalytics() {
        if (celebrationRepository.getIsNewJoiner()) {
            enableNotificationAnalytics.setPageName(
                EnableNotificationAnalytics.EnableNotificationPageName.ON_BOARDING_PUSH
            )
        } else {
            enableNotificationAnalytics.setPageName(
                EnableNotificationAnalytics.EnableNotificationPageName.PUSH_NOTIFICATION_DUAL_NUDGE_SCREEN
            )
        }
    }
}
