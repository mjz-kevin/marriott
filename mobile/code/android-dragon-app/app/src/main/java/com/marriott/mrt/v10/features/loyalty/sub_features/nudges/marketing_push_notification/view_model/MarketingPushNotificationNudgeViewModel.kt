package com.marriott.mrt.v10.features.loyalty.sub_features.nudges.marketing_push_notification.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.push_notification.base.PushNotificationRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common.NudgeUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/** View model for the promotion Nudge Push Consent fragment */
@HiltViewModel
class MarketingPushNotificationNudgeViewModel @Inject constructor(
        private val pushNotificationRepository: PushNotificationRepository,
        private val userRepository: UserRepository,
        private val authManager: AuthManager,
        private val marketingAnalytics: MarketingPushNotificationNudgeAnalytics,
        private val nudgeUtils: NudgeUtils
) : MarriottBaseViewModel<MarketingPushNotificationNudgeState, MarketingPushNotificationNudgeEvents>() {

    override fun buildInitialState(): MarketingPushNotificationNudgeState {
        return MarketingPushNotificationNudgeState()
    }

    private val userInfo = userRepository.userInfo.observeUser().filterTerminalValues()

    /**
     * user has said they want notifications. Request the permission.
     */
    fun registerToPushNotification() {
        sendEvent(MarketingPushNotificationNudgeEvents.RequestNotificationPermission)
    }

    /**
     * This fun is for registering Push for marketing offers,deals and more .
     */
    fun notificationPermissionReceived(notificationPermissionGranted: Boolean) {
        if (!notificationPermissionGranted) {
            return //TODO, maybe show error to the user. For now, do nothing. They can select again or close prompt
        }

        marketingAnalytics.trackPushConsentNotificationAllowClick() // analytics for capturing push consent
        updateState { copy(isAllowNotificationButtonLoading = true) }
        viewModelScope.launch {
            val isNotificationSubscribed = userInfo.first().value()?.isNotificationSubscribed
                    ?: false
            if (pushNotificationRepository.initialize(
                            authManager.customerIdOrEmpty,
                            stayPushValue = isNotificationSubscribed,
                            marketingOptIn = true
                    )
            ) {
                userRepository.toggleOffersPush(
                        isOffersSubscribed = true,
                        customerId = authManager.customerIdOrEmpty
                )
                updateState { copy(isAllowNotificationButtonLoading = false) }
                onCloseClicked()
            }
        }
    }

    fun storeCurrentDateToSharedPrefs() {
        nudgeUtils.resetLastSeenPromotionNudgeTime()
    }

    fun onCloseClicked() {
        marketingAnalytics.trackSkipState()
        sendEvent(MarketingPushNotificationNudgeEvents.ClosePromotionNudgeDialog)
    }

    /**
     * If Push notification permission is denied permanently send event to display App Settings.
     */
    fun permissionDeniedPermanently() {
        sendEvent(MarketingPushNotificationNudgeEvents.DisplayNavigateToAppSettings)
    }

}
