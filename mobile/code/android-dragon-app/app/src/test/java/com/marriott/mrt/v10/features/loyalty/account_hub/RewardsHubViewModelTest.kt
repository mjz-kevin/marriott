package com.marriott.mrt.v10.features.loyalty.account_hub

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isNotEqualTo
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.user.MyProgramPartners
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.RewardDetailTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.RewardsHubAnalytics
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.RewardsHubEvent
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.RewardsHubState
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.RewardsHubViewModel
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.adapter_model.RewardTypeToExplore
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class RewardsHubViewModelTest :
    MarriottBaseViewModelTest<RewardsHubState, RewardsHubEvent, RewardsHubViewModel>() {
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val analytics: RewardsHubAnalytics = mockk(relaxed = true)
    private val creditCardUrlTestData = "https://www.marriott.com/credit-cards.mi"
    private val userRewardsModelState: MRTCustomerModelState<UserRewardsModel> = mockk(
            relaxed = true
    )

    override fun viewModelProvider(): RewardsHubViewModel = RewardsHubViewModel(
            contentResolver,
            dateResolver,
            userRepository,
            configRepository,
            authManager,
            analytics
    )

    @Test
    fun `Initial state check`() {
        //given
        setupInitialMocks()
        setupViewModel()
        //when
        val viewState = viewModel.buildInitialState()
        //then
        viewState isEqualTo RewardsHubState(
                isScreenLoading = true,
                rewardSections = null,
                rewardsLevelType = null,
                isCoBrandUser = false,
                creditCardUrl = null
        )
    }

    @Test
    fun `Verify basic events`() {
        //given
        setupConfigModelMocks(
                configModel = FakeModels.configModel().copy(creditCardsUrl = creditCardUrlTestData)
        )
        setupInitialMocks(mockConfig = false)
        setupViewModel()
        val rewardDetailTileItemTestData = RewardDetailTileItem(
                rewardTypeIcon = R.drawable.ic_suite_night_awards_10,
                rewardName = "rewardName",
                expiryMessage = "expiryMessage",
                isExpiring = true
        )
        //when
        viewModel.onBackClicked()
        viewModel.onNoRewardsCTAClicked()
        viewModel.onRewardsTileItemClicked(RewardTypeToExplore.FREE_NIGHT_AWARDS)
        viewModel.onRewardsTileItemClicked(RewardTypeToExplore.MARRIOTT_GIFT_CARDS)
        viewModel.onRewardsTileItemClicked(RewardTypeToExplore.ANNUAL_CHOICE_BENEFIT)
        viewModel.onRewardsTileItemClicked(RewardTypeToExplore.NIGHTLY_UPGRADE_AWARDS)
        viewModel.onRewardDetailTileItemClicked(rewardDetailTileItemTestData)
        //then
        verifyEvents(
                RewardsHubEvent.NavigateBack,
                RewardsHubEvent.NavigateToPromotionLanding,
                RewardsHubEvent.NavigateToExploreRewardsTooltip(
                        RewardTypeToExplore.FREE_NIGHT_AWARDS
                ),
                RewardsHubEvent.NavigateToExploreRewardsTooltip(
                        RewardTypeToExplore.MARRIOTT_GIFT_CARDS
                ),
                RewardsHubEvent.NavigateToExploreRewardsTooltip(
                        RewardTypeToExplore.ANNUAL_CHOICE_BENEFIT
                ),
                RewardsHubEvent.NavigateToExploreRewardsTooltip(
                        RewardTypeToExplore.NIGHTLY_UPGRADE_AWARDS
                ),
                RewardsHubEvent.ShowRewardDetailBottomSheet(
                        R.drawable.ic_suite_night_awards_10,
                        "",
                        "rewardName",
                        "expiryMessage"
                )
        )
    }

    @Test
    fun `Verify navigate to web view event`() {
        //given
        setupConfigModelMocks(
                configModel = FakeModels.configModel().copy(creditCardsUrl = creditCardUrlTestData)
        )
        setupUserDataMocks(myProgramPartners = FakeModels.programPartnerModel().copy(
                cobrandPartners = null
        ))
        setupInitialMocks(mockConfig = false, mockUserData = false)
        setupViewModel()
        //when
        viewModel.onNoRewardsCTAClicked()
        //then
        verifyEvents(
                RewardsHubEvent.NavigateToWebView(creditCardUrlTestData)
        )
    }

    @Test
    fun `Given rewards hub screen is loaded, when user has rewards then rewardsListItem should not be null`() {
        //given
        setupInitialMocks()
        setupViewModel()
        // when
        //then
        currentState.rewardSections isNotEqualTo null
        currentState.rewardSections!!.isEmpty() isEqualTo false
    }

    @Test
    fun `Given rewards hub screen is loaded, when user pull to refresh then rewards data should be loaded`() {
        //given
        setupInitialMocks()
        setupViewModel()
        // when
        viewModel.refreshUserRewards()
        //then
        currentState.isScreenLoading isEqualTo true
    }

    private fun setupInitialMocks(
            mockUserData: Boolean = true,
            mockConfig: Boolean = true
    ) {
        if (mockConfig) {
            setupConfigModelMocks()
        }
        if (mockUserData) {
            setupUserDataMocks()
        }

        every {
            authManager.customerIdOrEmpty
        } returns "id"

        every {
            contentResolver.getString(
                    R.string.NO_ACTIVE_REWARDS_NO_CO_BRAND_CARD_CTA
            )
        } returns "Learn More"

    }

    private fun setupConfigModelMocks(
            configModel: ConfigModel? = null
    ) {
        val configModelMock = configModel ?: DataDefaults.defaultData<ConfigModel>()
        every {
            configRepository.config()
        } returns flowOf(configModelMock)
    }

    private fun setupUserDataMocks(
            myProgramPartners: MyProgramPartners? = null,
            userRewardsModel: UserRewardsModel? = null
    ) {
        val myProgramPartnersMockData = myProgramPartners ?: FakeModels.programPartnerModel()
        every { userRepository.programPartners.observeUser() } returns flowOf(
                LoadingState.Success(myProgramPartnersMockData)
        )

        every { userRepository.rewards } returns userRewardsModelState
        val userRewardsModelMock = userRewardsModel ?: FakeModels.userRewardsModel()
        every { userRewardsModelState.observeUser() } returns flowOf(
                LoadingState.Success(userRewardsModelMock)
        )
    }
}
