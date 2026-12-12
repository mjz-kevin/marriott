package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.mfa.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.celebration.CelebrationRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.common.mfa.view.UpdateMobileNumberFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common.NudgeUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common.NudgeViewType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProtectYourAccountDialogViewModel @Inject constructor(
        val userRepository: UserRepository,
        private val celebrationRepository: CelebrationRepository,
        private val protectYourAccountAnalytics: ProtectYourAccountAnalytics,
        private val nudgeUtils: NudgeUtils,
        private val featureFlagRepository: FeatureFlagRepository
) : MarriottBaseViewModel<ProtectYourAccountDialogState, ProtectYourAccountDialogEvent>(protectYourAccountAnalytics) {

    val userInfo = userRepository.userInfo.observeUser().filterTerminalValues()
    private val nudgeDelayTimeMillis: Long = 1000L

    init {
        setupAnalytics()
    }

    fun onCloseClicked() {
        protectYourAccountAnalytics.trackSkipClicked()
        viewModelScope.launch {
            userInfo.takeIf {
                it.first().isSuccess
            }?.first()?.value()?.let { userInfo ->
                val isDualNudgeEnabled = featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_SHOW_DUAL_NUDGE
                )
                val isMarketingNudgeEnabled = featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_SHOW_MARKETING_NUDGE
                )
                when (nudgeUtils.getNudgeViewType(userInfo, isDualNudgeEnabled, isMarketingNudgeEnabled)) {
                    NudgeViewType.DUAL_NUDGE -> {
                        delay(nudgeDelayTimeMillis)
                        sendEvent(ProtectYourAccountDialogEvent.NavigateToNotificationModalFragment)
                    }

                    NudgeViewType.MARKETING_NUDGE -> {
                        delay(nudgeDelayTimeMillis)
                        sendEvent(ProtectYourAccountDialogEvent.NavigateToMarketingConsentFragment)
                    }

                    NudgeViewType.NONE -> {
                        sendEvent(ProtectYourAccountDialogEvent.NavigateCloseEvent)
                    }
                }
            }
        }

    }

    fun onGetStartedClicked() {
        protectYourAccountAnalytics.trackEnableClicked()
        viewModelScope.launch {
            val userInfoModel = userInfo.first().value()
            val phoneNumber = userInfoModel?.phones?.firstOrNull()?.phoneNumber
            sendEvent(
                    ProtectYourAccountDialogEvent.NavigateToMFAFragment(
                            navigateTo = if (phoneNumber.isNullOrEmpty()) {
                                UpdateMobileNumberFragment::class.simpleName
                            } else {
                                ""
                            }
                    )
            )

        }

    }

    override fun buildInitialState(): ProtectYourAccountDialogState = ProtectYourAccountDialogState()

    private fun setupAnalytics() {
        if (celebrationRepository.getIsNewJoiner()) {
            protectYourAccountAnalytics.setState(
                    ProtectYourAccountState.MFA_ONBOARDING_SCREEN
            )
        } else {
            protectYourAccountAnalytics.setState(
                    ProtectYourAccountState.MFA_NUDGE
            )
        }
    }

}
