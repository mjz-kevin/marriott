package com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.adapter_model.RewardTypeToExplore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RewardsHubExploreRewardsTooltipViewModel @Inject constructor(
        private val configRepository: ConfigRepository,
        private val contentResolver: MRTContentResolver
) : MarriottBaseViewModel<RewardsHubExploreRewardsTooltipState, RewardsHubExploreRewardsTooltipEvent>() {
    lateinit var rewardTypeToExplore: RewardTypeToExplore

    override fun buildInitialState() = RewardsHubExploreRewardsTooltipState()

    /**
     * Building bottom sheet tooltip UI content
     * @param rewardTypeToExplore
     */
    fun buildTooltipContent(rewardTypeToExplore: RewardTypeToExplore) {
        this.rewardTypeToExplore = rewardTypeToExplore
        when (rewardTypeToExplore) {
            RewardTypeToExplore.FREE_NIGHT_AWARDS -> {
                setTooltipContent(
                        exploreRewardsIcon = R.drawable.rewards_fna_10,
                        exploreRewardsTitleText = R.string.ACCOUNT_TAB_REWARDS_FREE_NIGHT_AWARDS_TITLE,
                        exploreRewardsSubTitleText = R.string.ACCOUNT_TAB_REWARDS_FREE_NIGHT_AWARDS_SUB_TITLE,
                        exploreRewardsHowToEarnText = R.string.ACCOUNT_TAB_REWARDS_FREE_NIGHT_AWARDS_HOW_TO_EARN_DESC
                )
            }

            RewardTypeToExplore.NIGHTLY_UPGRADE_AWARDS -> {
                setTooltipContent(
                        exploreRewardsIcon = R.drawable.rewards_nua_10,
                        exploreRewardsTitleText = R.string.ACCOUNT_TAB_REWARDS_NIGHTLY_UPGRADE_AWARDS_TITLE,
                        exploreRewardsSubTitleText = R.string.ACCOUNT_TAB_REWARDS_NIGHTLY_UPGRADE_AWARDS_SUB_TITLE,
                        exploreRewardsHowToEarnText = R.string.ACCOUNT_TAB_REWARDS_NIGHTLY_UPGRADE_AWARDS_SUB_HOW_TO_EARN_DESC
                )
            }

            RewardTypeToExplore.ANNUAL_CHOICE_BENEFIT -> {
                setTooltipContent(
                        exploreRewardsIcon = R.drawable.rewards_acb_10,
                        exploreRewardsTitleText = R.string.ACCOUNT_TAB_REWARDS_ANNUAL_CHOICE_BENEFIT_TITLE,
                        exploreRewardsSubTitleText = R.string.ACCOUNT_TAB_REWARDS_ANNUAL_CHOICE_BENEFIT_SUB_TITLE,
                        exploreRewardsHowToEarnHeaderText = R.string.ACCOUNT_TAB_REWARDS_HUB_TOOLTIP_HOW_IT_WORKS_TITLE,
                        exploreRewardsHowToEarnText = R.string.ACCOUNT_TAB_REWARDS_ANNUAL_CHOICE_BENEFIT_SUB_HOW_TO_EARN_DESC
                )
            }

            RewardTypeToExplore.MARRIOTT_GIFT_CARDS -> {
                //Todo: Note - `exploreRewardsIcon` image has to be changed as soon as UX team will add the correct image in Figma
                setTooltipContent(
                        exploreRewardsIcon = R.drawable.rewards_card_gift_10,
                        exploreRewardsTitleText = R.string.ACCOUNT_TAB_REWARDS_MARRIOTT_GIFT_CARDS_TITLE,
                        exploreRewardsSubTitleText = R.string.ACCOUNT_TAB_REWARDS_MARRIOTT_GIFT_CARDS_SUB_TITLE,
                        isGiftCard = true
                )
            }
        }
    }

    /**
     * Click event action for bottom sheet tooltip explore button
     * @param rewardTypeToExplore
     */
    fun clickOnExploreRewardsButton() {
        when (rewardTypeToExplore) {
            RewardTypeToExplore.FREE_NIGHT_AWARDS -> {
                ConfigModelKeys.KEY_FREE_NIGHT_AWARDS_LEARN_MORE_URL.processUrl()
            }

            RewardTypeToExplore.NIGHTLY_UPGRADE_AWARDS -> {
                ConfigModelKeys.KEY_NIGHTLY_UPGRADE_AWARDS_LEARN_MORE_URL.processUrl()
            }

            RewardTypeToExplore.ANNUAL_CHOICE_BENEFIT -> {
                ConfigModelKeys.KEY_ANNUAL_CHOICE_BENEFIT_LEARN_MORE_URL.processUrl()
            }

            RewardTypeToExplore.MARRIOTT_GIFT_CARDS -> {
                ConfigModelKeys.KEY_MARRIOTT_GIFT_CARD_BROWSING_URL.processUrl()
            }
        }
    }

    fun dismissTooltip() {
        sendEvent(RewardsHubExploreRewardsTooltipEvent.DismissTooltip)
    }

    private fun setTooltipContent(
            exploreRewardsIcon: Int,
            exploreRewardsTitleText: Int,
            exploreRewardsSubTitleText: Int,
            exploreRewardsHowToEarnHeaderText: Int = R.string.ACCOUNT_TAB_REWARDS_HUB_TOOLTIP_HOW_TO_EARN_TITLE,
            exploreRewardsHowToEarnText: Int = R.string.ACCOUNT_TAB_REWARDS_FREE_NIGHT_AWARDS_HOW_TO_EARN_DESC,
            isGiftCard: Boolean = false
    ) {
        updateState {
            copy(
                    exploreRewardsIcon = exploreRewardsIcon,
                    exploreRewardsTitleText = exploreRewardsTitleText,
                    exploreRewardsSubTitleText = exploreRewardsSubTitleText,
                    exploreRewardsHowToEarnText = exploreRewardsHowToEarnText,
                    exploreRewardsHowToEarnHeaderText = exploreRewardsHowToEarnHeaderText,
                    exploreRewardsButtonText = if (isGiftCard) {
                        R.string.ACCOUNT_TAB_REWARDS_BROWSE_GIFT_CARD
                    } else {
                        R.string.LEARN_MORE
                    },
                    isGiftCard = isGiftCard
            )
        }
    }

    private fun String.processUrl() = viewModelScope.launch {
        val configModel = configRepository.config().first()
        val url = configModel.getFullMobileNativeAppLink(
                key = this@processUrl,
                contentResolver = contentResolver
        )
        sendEvent(RewardsHubExploreRewardsTooltipEvent.NavigateToWebView(url))
    }
}
