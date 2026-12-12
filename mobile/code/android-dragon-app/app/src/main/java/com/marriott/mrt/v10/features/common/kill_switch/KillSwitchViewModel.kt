package com.marriott.mrt.v10.features.common.kill_switch

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.kill_switch.KillFlagKeys
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.kill_switch.KillSwitchRepository
import com.marriott.mrt.v10.core.repositories.kill_switch.observeKillSwitch
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.KeyFlagUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the Kill Switch screen that's shown when the kill switch is turned on. This
 * handles refreshing the kill switch status when the app is resumed and navigating back to the app.
 */
@HiltViewModel
class KillSwitchViewModel @Inject constructor(
        killSwitchRepository: KillSwitchRepository,
        private val configRepository: ConfigRepository,
        private val mrtContentResolver: MRTContentResolver,
        private val keyFlagUtils: KeyFlagUtils
) : MarriottBaseViewModel<KillSwitchState, KillSwitchEvents>() {

    private val refreshIntervalSeconds = 10 * 1000
    private var lastRefreshTime = DeviceUtils.Application.currentSystemTimeInMillis()
    private val killSwitchModelState = killSwitchRepository.killSwitch()

    override fun buildInitialState() = KillSwitchState(
            message = mrtContentResolver.getString(R.string.MAINTENANCE_MESSAGE_APOLOGY)
    )

    init {
        viewModelScope.launch {
            // observe kill switch state - will be updated by refreshKillSwitchStatus() below
            killSwitchModelState
                    .observeKillSwitch()
                    .collect {
                        when (it) {
                            is LoadingState.Success -> {
                                if (it.value.isKillSwitchOn()) {
                                    updateState {
                                        copy(
                                                message = keyFlagUtils.getValue(
                                                        KillFlagKeys.KEY_MESSAGE,
                                                        it.value.killFlagsMessages
                                                )
                                                        ?: mrtContentResolver.getString(R.string.MAINTENANCE_MESSAGE_APOLOGY),
                                                isLoading = false
                                        )
                                    }
                                } else {
                                    // kill switch has been turned off - navigate back to the app
                                    sendEvent(KillSwitchEvents.NavigateToApp)
                                }
                            }

                            is LoadingState.Loading -> {
                                updateState { copy(isLoading = true) }
                            }

                            is LoadingState.Error -> {
                                updateState { copy(isLoading = false) }
                            }
                        }
                    }
        }
    }

    /**
     * Force update the kill switch status if the time since the last refresh is greater than the
     * set interval.
     */
    fun refreshKillSwitchStatus() {
        if (DeviceUtils.Application.currentSystemTimeInMillis() - lastRefreshTime > refreshIntervalSeconds) {
            lastRefreshTime = DeviceUtils.Application.currentSystemTimeInMillis()
            killSwitchModelState.forceUpdate()
        }
    }

    /**
     * Get the Marriott.com URL from config and fire an event to navigate to it.
     */
    fun bookOnWeb() {
        viewModelScope.launch {
            val url = configRepository.config().first().baseUrl
            sendEvent(KillSwitchEvents.NavigateToBookOnWeb(url))
        }
    }
}
