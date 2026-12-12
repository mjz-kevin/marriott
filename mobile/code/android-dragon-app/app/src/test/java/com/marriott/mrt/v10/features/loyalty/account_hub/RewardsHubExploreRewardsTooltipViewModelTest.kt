package com.marriott.mrt.v10.features.loyalty.account_hub

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys.KEY_ANNUAL_CHOICE_BENEFIT_LEARN_MORE_URL
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys.KEY_FREE_NIGHT_AWARDS_LEARN_MORE_URL
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys.KEY_MARRIOTT_GIFT_CARD_BROWSING_URL
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys.KEY_NIGHTLY_UPGRADE_AWARDS_LEARN_MORE_URL
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.RewardsHubExploreRewardsTooltipEvent
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.RewardsHubExploreRewardsTooltipState
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.RewardsHubExploreRewardsTooltipViewModel
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.adapter_model.RewardTypeToExplore
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class RewardsHubExploreRewardsTooltipViewModelTest :
    MarriottBaseViewModelTest<RewardsHubExploreRewardsTooltipState, RewardsHubExploreRewardsTooltipEvent, RewardsHubExploreRewardsTooltipViewModel>() {
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    override fun viewModelProvider(): RewardsHubExploreRewardsTooltipViewModel =
            RewardsHubExploreRewardsTooltipViewModel(
                    configRepository,
                    contentResolver
            )

    @Test
    fun `Initial state check`() {
        //given
        setupViewModel()
        //when
        viewModel.buildInitialState()
        //then
        currentState isEqualTo RewardsHubExploreRewardsTooltipState(
                exploreRewardsIcon = R.drawable.rewards_fna_10,
                exploreRewardsTitleText = R.string.ACCOUNT_TAB_REWARDS_FREE_NIGHT_AWARDS_TITLE,
                exploreRewardsSubTitleText = R.string.ACCOUNT_TAB_REWARDS_FREE_NIGHT_AWARDS_SUB_TITLE,
                exploreRewardsHowToEarnText = R.string.ACCOUNT_TAB_REWARDS_FREE_NIGHT_AWARDS_HOW_TO_EARN_DESC,
                exploreRewardsHowToEarnHeaderText = R.string.ACCOUNT_TAB_REWARDS_HUB_TOOLTIP_HOW_TO_EARN_TITLE,
                exploreRewardsButtonText = R.string.LEARN_MORE,
                isGiftCard = true
        )
    }

    @Test
    fun `Verify basic Events`() {
        //given
        setupConfigModelMocks(
                FakeModels.configModel(
                        mobileNativeAppLinks = mapOf(
                                Pair(
                                        KEY_FREE_NIGHT_AWARDS_LEARN_MORE_URL,
                                        KEY_FREE_NIGHT_AWARDS_LEARN_MORE_URL
                                ),
                                Pair(
                                        KEY_NIGHTLY_UPGRADE_AWARDS_LEARN_MORE_URL,
                                        KEY_NIGHTLY_UPGRADE_AWARDS_LEARN_MORE_URL
                                ),
                                Pair(
                                        KEY_MARRIOTT_GIFT_CARD_BROWSING_URL,
                                        KEY_MARRIOTT_GIFT_CARD_BROWSING_URL
                                ),
                                Pair(
                                        KEY_ANNUAL_CHOICE_BENEFIT_LEARN_MORE_URL,
                                        KEY_ANNUAL_CHOICE_BENEFIT_LEARN_MORE_URL
                                )
                        )
                )
        )

        setupViewModel()
        //when
        viewModel.dismissTooltip()
        viewModel.rewardTypeToExplore = RewardTypeToExplore.FREE_NIGHT_AWARDS
        viewModel.clickOnExploreRewardsButton()
        viewModel.rewardTypeToExplore = RewardTypeToExplore.NIGHTLY_UPGRADE_AWARDS
        viewModel.clickOnExploreRewardsButton()
        viewModel.rewardTypeToExplore = RewardTypeToExplore.ANNUAL_CHOICE_BENEFIT
        viewModel.clickOnExploreRewardsButton()
        viewModel.rewardTypeToExplore = RewardTypeToExplore.MARRIOTT_GIFT_CARDS
        viewModel.clickOnExploreRewardsButton()

        verifyEvents(
                RewardsHubExploreRewardsTooltipEvent.DismissTooltip,
                RewardsHubExploreRewardsTooltipEvent.NavigateToWebView(
                        KEY_FREE_NIGHT_AWARDS_LEARN_MORE_URL
                ),
                RewardsHubExploreRewardsTooltipEvent.NavigateToWebView(
                        KEY_NIGHTLY_UPGRADE_AWARDS_LEARN_MORE_URL
                ),
                RewardsHubExploreRewardsTooltipEvent.NavigateToWebView(
                        KEY_ANNUAL_CHOICE_BENEFIT_LEARN_MORE_URL
                ),
                RewardsHubExploreRewardsTooltipEvent.NavigateToWebView(
                        KEY_MARRIOTT_GIFT_CARD_BROWSING_URL
                )
        )
    }

    @Test
    fun `given viewmodel initialized when method called with reward type as free night awards then tooltip bottom sheet has initialized properly`() {
        //Given
        setupViewModel()
        //when
        viewModel.buildTooltipContent(RewardTypeToExplore.FREE_NIGHT_AWARDS)
        //then
        currentState.exploreRewardsIcon isEqualTo R.drawable.rewards_fna_10
        currentState.exploreRewardsTitleText isEqualTo R.string.ACCOUNT_TAB_REWARDS_FREE_NIGHT_AWARDS_TITLE
        currentState.exploreRewardsSubTitleText isEqualTo R.string.ACCOUNT_TAB_REWARDS_FREE_NIGHT_AWARDS_SUB_TITLE
        currentState.exploreRewardsHowToEarnText isEqualTo R.string.ACCOUNT_TAB_REWARDS_FREE_NIGHT_AWARDS_HOW_TO_EARN_DESC
        currentState.isGiftCard isEqualTo false
        currentState.exploreRewardsButtonText isEqualTo R.string.LEARN_MORE
    }

    @Test
    fun `given viewmodel initialized when method called with reward type as nightly upgrade awards then tooltip bottom sheet has initialized properly`() {
        //Given
        setupViewModel()
        //when
        viewModel.buildTooltipContent(RewardTypeToExplore.NIGHTLY_UPGRADE_AWARDS)
        //then
        currentState.exploreRewardsIcon isEqualTo R.drawable.rewards_nua_10
        currentState.exploreRewardsTitleText isEqualTo R.string.ACCOUNT_TAB_REWARDS_NIGHTLY_UPGRADE_AWARDS_TITLE
        currentState.exploreRewardsSubTitleText isEqualTo R.string.ACCOUNT_TAB_REWARDS_NIGHTLY_UPGRADE_AWARDS_SUB_TITLE
        currentState.exploreRewardsHowToEarnText isEqualTo R.string.ACCOUNT_TAB_REWARDS_NIGHTLY_UPGRADE_AWARDS_SUB_HOW_TO_EARN_DESC
        currentState.isGiftCard isEqualTo false
        currentState.exploreRewardsButtonText isEqualTo R.string.LEARN_MORE
    }

    @Test
    fun `given viewmodel initialized when method called with reward type as annual choice benefits then tooltip bottom sheet has initialized properly`() {
        //Given
        setupViewModel()
        //when
        viewModel.buildTooltipContent(RewardTypeToExplore.ANNUAL_CHOICE_BENEFIT)
        //then
        currentState.exploreRewardsIcon isEqualTo R.drawable.rewards_acb_10
        currentState.exploreRewardsTitleText isEqualTo R.string.ACCOUNT_TAB_REWARDS_ANNUAL_CHOICE_BENEFIT_TITLE
        currentState.exploreRewardsSubTitleText isEqualTo R.string.ACCOUNT_TAB_REWARDS_ANNUAL_CHOICE_BENEFIT_SUB_TITLE
        currentState.exploreRewardsHowToEarnText isEqualTo R.string.ACCOUNT_TAB_REWARDS_ANNUAL_CHOICE_BENEFIT_SUB_HOW_TO_EARN_DESC
        currentState.isGiftCard isEqualTo false
        currentState.exploreRewardsButtonText isEqualTo R.string.LEARN_MORE
    }

    @Test
    fun `given viewmodel initialized when method called with reward type as marriott gift cards then tooltip bottom sheet has initialized properly`() {
        //Given
        setupViewModel()
        //when
        viewModel.buildTooltipContent(RewardTypeToExplore.MARRIOTT_GIFT_CARDS)
        //then
        currentState.exploreRewardsIcon isEqualTo R.drawable.rewards_card_gift_10
        currentState.exploreRewardsTitleText isEqualTo R.string.ACCOUNT_TAB_REWARDS_MARRIOTT_GIFT_CARDS_TITLE
        currentState.exploreRewardsSubTitleText isEqualTo R.string.ACCOUNT_TAB_REWARDS_MARRIOTT_GIFT_CARDS_SUB_TITLE
        currentState.exploreRewardsHowToEarnText isEqualTo R.string.ACCOUNT_TAB_REWARDS_FREE_NIGHT_AWARDS_HOW_TO_EARN_DESC
        currentState.isGiftCard isEqualTo true
        currentState.exploreRewardsButtonText isEqualTo R.string.ACCOUNT_TAB_REWARDS_BROWSE_GIFT_CARD
    }

    private fun setupConfigModelMocks(
            configModel: ConfigModel? = null
    ) {
        val configModelMock = configModel ?: DataDefaults.defaultData<ConfigModel>()
        every {
            configRepository.config()
        } returns flowOf(configModelMock)
    }
}