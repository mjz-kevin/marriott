package com.marriott.mrt.v10.features.common.debug.sub_features.push_notification

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.core.push.PushNotificationProvider
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PushNotificationConsoleViewModel @Inject constructor(
    private val authManager: AuthManager,
    private val debugRepository: DebugRepository,
    private val pushNotificationProvider: PushNotificationProvider
) : MarriottBaseViewModel<PushNotificationConsoleState, PushNotificationConsoleEvents>() {

    override fun buildInitialState(): PushNotificationConsoleState = PushNotificationConsoleState()

    init {
        initialize()
        observePayloadHistory()
    }

    private fun initialize() = viewModelScope.launch {
        val pushServiceToken = pushNotificationProvider.getRegistrationToken()
        updateState {
            copy(
                appUuid = pushNotificationProvider.getMobileAppUuid(),
                pushServiceToken = pushServiceToken,
                customerId = authManager.customerIdOrEmpty,
                miPushAppId = BuildConfig.MI_PUSH_APP_ID,
                miPushAppKey = BuildConfig.MI_PUSH_APP_KEY,
                oppoPushAppId = BuildConfig.OPPO_PUSH_APP_ID,
                oppoPushAppKey = BuildConfig.OPPO_PUSH_APP_KEY,
            )
        }
    }

    private fun observePayloadHistory() = viewModelScope.launch {
        debugRepository.pushPayloadHistory.collect { payloads ->
            updateState { copy(payloads = payloads) }
        }
    }

    fun onClickShare(text: String) {
        sendEvent(PushNotificationConsoleEvents.ShowShareMenu(text))
    }

    fun setSystemPushEnabled(enabled: Boolean) {
        updateState { copy(systemPushEnabled = enabled) }
    }

    fun onClickBack() {
        sendEvent(PushNotificationConsoleEvents.NavigateBack)
    }
}
