package com.marriott.mrt.v10.features.loyalty.sub_features.member_card.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.core.network.services.config.response.ContentResponse
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.MemberCardScreen.TRANSACTION
import com.marriott.mrt.v10.core.freedompay.QRPoolRepository
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getRewardsLevel
import com.marriott.mrt.v10.core.util.RewardLevelTypes.toLevelType
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.account_hub.common.AccountHubUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.member_card.model.MemberCardEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.member_card.model.MemberCardIntent
import com.marriott.mrt.v10.features.loyalty.sub_features.member_card.model.MemberCardState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MemberCardViewModel @Inject constructor(
    userRepository: UserRepository,
    private val configRepository: ConfigRepository,
    private val qrPoolRepository: QRPoolRepository,
    private val featureFlagRepository: FeatureFlagRepository,
    private val contentResolver: MRTContentResolver,
    private val analytics: MemberCardAnalytics,
) : MarriottBaseComposeViewModel<MemberCardState, MemberCardEvents, MemberCardIntent>(analytics) {

    init {
        viewModelScope.launch {
            CrashReporter.startTransaction(TRANSACTION)

            val userInfoLoadingState = userRepository.userInfo.observeUser().filterTerminalValues().firstOrNull()
            val rewardsInfoLoadingState = userRepository.rewards.observeUser().filterTerminalValues().firstOrNull()

            if (userInfoLoadingState?.isSuccess == true && rewardsInfoLoadingState?.isSuccess == true) {
                val userInfoModel = userInfoLoadingState.value()
                val rewardsInfoModel = rewardsInfoLoadingState.value()
                updateState {
                    copy(
                        memberName = userInfoModel?.run { AccountHubUtils.userNameFormat(this) }.orEmpty(),
                        memberRewardNumber = rewardsInfoModel?.rewardsNumber.orEmpty(),
                        level = getRewardsLevel(rewardsInfoModel?.currentLevelType),
                    )
                }
                loadQRCode(userInfoModel)
            }
        }
    }

    override fun buildInitialState(): MemberCardState = MemberCardState()

    override fun processIntent(intent: MemberCardIntent) {
        when (intent) {
            MemberCardIntent.OnTooltipIconClicked -> sendEvent(MemberCardEvents.DisplayTooltipBottomSheet)
            MemberCardIntent.NavigateBack -> sendEvent(MemberCardEvents.NavigateBack)
            is MemberCardIntent.NavigateToBenefitsDetail ->
                sendEvent(MemberCardEvents.NavigateToProgramBenefits(levelCode = intent.level.toLevelType()))

            MemberCardIntent.NavigateToFAQ -> handleNavigateToFAQ()
        }
    }

    private fun handleNavigateToFAQ() {
        viewModelScope.launch {
            val config = configRepository.config().firstOrNull() ?: return@launch

            sendEvent(
                MemberCardEvents.NavigateToWeb(
                    url = config.getFullMobileNativeAppLink(
                        key = ContentResponse.KEY_LINK_EARN_AND_REDEEM_POINTS_FAQS_URL,
                        contentResolver = contentResolver,
                    ),
                ),
            )
        }
    }

    private suspend fun loadQRCode(userInfoModel: UserInfoModel?) {
        val configModel = configRepository.config().firstOrNull() ?: return

        val isMaglevEnabled = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MAGLEV)
        val qrData = if (isMaglevEnabled) {
            //When Maglev feature is ON, fetch the customer QrCode GQL response
            qrPoolRepository.fetchQRCode(
                customerId = userInfoModel?.customerId.orEmpty(),
                maxQRCount = configModel.qrCodePoolSize,
            )?.also { qrPoolRepository.markAsUsed(it) }?.qrCodeResponse.orEmpty()
        } else {
            currentState.memberRewardNumber
        }
        updateState { copy(qrCodeData = qrData) }
    }
}
