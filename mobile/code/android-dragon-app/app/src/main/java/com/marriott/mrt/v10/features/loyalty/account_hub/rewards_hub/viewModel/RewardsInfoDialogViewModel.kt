package com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RewardsInfoDialogViewModel @Inject constructor(
        private val featureFlagRepository: FeatureFlagRepository,
        private val bookingRepository: BookingRepository,
        private val rewardsAnalytics: RewardsHubAnalytics,
        private val configRepository: ConfigRepository,
        private val contentResolver: MRTContentResolver
) : MarriottBaseViewModel<RewardsInfoDialogState, RewardsInfoDialogEvent>() {

    override fun buildInitialState() = RewardsInfoDialogState()

    fun buildDialogItem(
            rewardsTypeIcon: Int,
            rewardLevelCode: String?,
            rewardName: String,
            expireDate: String
    ) {
        viewModelScope.launch {
            if (rewardsTypeIcon == R.drawable.ic_suite_night_awards_10) {
                val isNUAFiveDayWindowEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_LOYALTY_ENABLE_NUA_FIVE_DAY_WINDOW
                )
                updateState(
                    RewardsInfoDialogState(
                        icon = rewardsTypeIcon,
                        rewardLevelCode = rewardLevelCode,
                        title = rewardName,
                        subtitle = expireDate,
                        howToRedeemTitle = R.string.REWARDS_HOW_TO_REDEEM,
                        howToRedeemBody = R.string.REWARDS_NUA_HOW_TO_REDEEM_BODY,
                        noteText = contentResolver.getString(
                            if (isNUAFiveDayWindowEnabled) R.string.REWARDS_NUA_NOTE_FIVE_DAYS else R.string.REWARDS_NUA_NOTE
                        ),
                        buttonVisibility = false
                    )
                )
                rewardsAnalytics.trackNUACertificateClick()
            } else {
                val fnaTopOffPoints = configRepository.config().first().fnaTopOffPoints
                updateState(
                    RewardsInfoDialogState(
                        icon = rewardsTypeIcon, rewardLevelCode = rewardLevelCode,
                        title = rewardName,
                        subtitle = expireDate,
                        howToRedeemTitle = R.string.REWARDS_HOW_TO_REDEEM,
                        howToRedeemBody = R.string.REWARDS_FNA_HOW_TO_REDEEM_BODY,
                        noteText = contentResolver.getString(R.string.REWARDS_FNA_NOTE, fnaTopOffPoints.orEmpty()),
                        buttonText = R.string.REWARDS_FNA_BOOK_REDEEM_NOW,
                        buttonVisibility = true
                    )
                )
                rewardsAnalytics.trackFNACertificateClick()
            }
        }
    }

    fun onBackPressed() {
        sendEvent(RewardsInfoDialogEvent.DismissDialog)
    }

    fun onBookFreeNightsPressed() = viewModelScope.launch {
        val isMGPLocationSearchRedesignEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MGP_SEARCH_LOCATION_REDESIGN
        )
        bookingRepository.createDeepLinkBookingModelWithPointsRates()
        sendEvent(
                RewardsInfoDialogEvent.NavigateToBooking(isMGPLocationSearchRedesignEnabled)
        )
    }
}
