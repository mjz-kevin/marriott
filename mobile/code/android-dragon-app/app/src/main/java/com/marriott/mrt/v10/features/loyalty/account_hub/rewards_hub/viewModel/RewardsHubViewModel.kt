package com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.DateUtils.isWithinXDays
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterSignedIn
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.adapter_model.RewardTypeToExplore
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils.parseDate
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RewardsHubViewModel @Inject constructor(
        private val contentResolver: MRTContentResolver,
        private val dateResolver: MRTDateResolver,
        private val userRepository: UserRepository,
        private val configRepository: ConfigRepository,
        private val authManager: AuthManager,
        private val analytics: RewardsHubAnalytics
) : MarriottBaseViewModel<RewardsHubState, RewardsHubEvent>(analytics) {

    companion object {
        private const val REWARDS_EXPIRE_LIMIT = 90
    }

    private val programPartnerModelState by lazy {
        userRepository.programPartners.observeUser()
                .addTransactionTimerProperty(
                        CrashReporter.CrashReporterConstants.AccountScreen.TRANSACTION,
                        CrashReporter.CrashReporterConstants.PROPERTY_TIMER_PROGRAM_PARTNER
                )
                .filterTerminalValues()
                .filterSignedIn(authManager)
    }

    init {
        loadRewardsHubDetails()
    }

    override fun buildInitialState() = RewardsHubState()

    fun onNoRewardsCTAClicked() {
        if (!currentState.isCoBrandUser) {
            currentState.creditCardUrl?.let {
                analytics.trackLearnMoreClick()
                sendEvent(RewardsHubEvent.NavigateToWebView(it))
            }
        } else {
            analytics.trackViewPromotionAndOffersClick()
            sendEvent(RewardsHubEvent.NavigateToPromotionLanding)
        }
    }

    fun onRewardsTileItemClicked(rewardTypeToExplore: RewardTypeToExplore) {
        analytics.trackRewardsExploreItemClicks(rewardTypeToExplore)
        sendEvent(RewardsHubEvent.NavigateToExploreRewardsTooltip(rewardTypeToExplore))
    }

    fun onBackClicked() {
        sendEvent(RewardsHubEvent.NavigateBack)
    }

    fun onRewardDetailTileItemClicked(item: RewardDetailTileItem) {
        sendEvent(
                RewardsHubEvent.ShowRewardDetailBottomSheet(
                        rewardsImage = item.rewardTypeIcon,
                        rewardLevelType = currentState.rewardsLevelType,
                        rewardName = item.rewardName,
                        expireDate = item.expiryMessage
                )
        )
    }

    /**
     * Force refreshing the rewards data, it will observing the rewards loading state
     * after API call and getting results back to collect, if there any new data come across then it will
     * reflect in UI within this [loadRewardsHubDetails] function
     */
    fun refreshUserRewards() {
        updateState { copy(isScreenLoading = true) }
        userRepository.rewards.forceUpdate()
    }

    private fun loadRewardsHubDetails() = viewModelScope.launch {
        val creditCardsUrl = configRepository.config().first().creditCardsUrl
        userRepository.rewards.observeUser().collect { loadingState ->
            when (loadingState) {
                is LoadingState.Success -> {
                    val isCoBrandUser = programPartnerModelState.first().value()?.hasCoBrandPartners() ?: false
                    val userRewards = loadingState.value()
                    val sectionList = userRewards?.let { buildSectionList(it) } ?: emptyList()

                    updateState {
                        copy(
                                isScreenLoading = false,
                                rewardsLevelType = userRewards?.currentLevelType,
                                isCoBrandUser = isCoBrandUser,
                                rewardSections = sectionList,
                                creditCardUrl = creditCardsUrl
                        )
                    }
                }

                is LoadingState.Error -> {
                    updateState {
                        copy(isScreenLoading = false)
                    }
                }

                else -> {
                    //Do nothing
                }
            }
        }
    }

    private fun buildSectionList(userRewards: UserRewardsModel): List<RewardsSection> {
        val fnaCount = userRewards.certificates?.details?.size.getOrDefault()
        val nuaCount = userRewards.availableSNA?.count.getOrDefault()

        val fnaSection = RewardsSection(
                R.string.ACCOUNT_TAB_REWARDS_FREE_NIGHT_AWARDS_TITLE,
                fnaCount,
                buildFNAList(userRewards)
        )
        val nuaSection = RewardsSection(
                R.string.ACCOUNT_TAB_REWARDS_NIGHTLY_UPGRADE_AWARDS_TITLE,
                nuaCount,
                buildNUAList(userRewards)
        )

        return if (fnaCount == 0) {
            listOf(nuaSection, fnaSection)
        } else {
            listOf(fnaSection, nuaSection)
        }
    }

    private fun buildNUAList(userRewards: UserRewardsModel): List<RewardDetailTileItem> {
                val awardTypDescription = contentResolver.getString(R.string.NUA_ABOUT_HEADER)

                val availableSNADetails =
                        userRewards.availableSNA?.details?.takeIf { it.isNotEmpty() }
                return availableSNADetails?.map { details ->
                        val parseDate = parseDate(details.expirationDate, dateResolver)
                        val expireDate = parseDate?.let {
                            dateResolver.dateToString(
                                    it,
                                    R.string.MONTH_DATE_YEAR_MM_DD_YYYY
                            ).getOrDefault()
                        }

                        RewardDetailTileItem(
                                rewardTypeIcon = R.drawable.ic_suite_night_awards_10,
                                rewardName = details.count.toString() + " " + awardTypDescription,
                                expiryMessage = contentResolver.getString(
                                        R.string.REWARDS_SUITE_NIGHT_AWARDS_EXPIRATION_DATE,
                                        expireDate.getOrDefault()
                                ),
                                isExpiring = parseDate?.time?.isWithinXDays(
                                        REWARDS_EXPIRE_LIMIT
                                ).getOrDefault(),
                        )
                } ?: emptyList()
            }

    private fun buildFNAList(userRewards: UserRewardsModel): List<RewardDetailTileItem> {
                val certificateDetails = userRewards.certificates?.details
                return certificateDetails?.map { freeNightAwardModel ->
                        val expiredDate = dateResolver.dateToString(
                                freeNightAwardModel.expirationDate,
                                R.string.MONTH_DATE_YEAR_MM_DD_YYYY
                        ).getOrDefault()
                        RewardDetailTileItem(
                                rewardTypeIcon = R.drawable.ic_free_night_certificates_10,
                                rewardName = freeNightAwardModel.awardTypeDescription,
                                expiryMessage = contentResolver.getString(
                                        R.string.REWARDS_SUITE_NIGHT_AWARDS_EXPIRATION_DATE,
                                        expiredDate
                                ),
                                isExpiring = freeNightAwardModel.expirationDate.time.isWithinXDays(
                                        REWARDS_EXPIRE_LIMIT
                                )
                        )
                    } ?: emptyList()
            }
}
