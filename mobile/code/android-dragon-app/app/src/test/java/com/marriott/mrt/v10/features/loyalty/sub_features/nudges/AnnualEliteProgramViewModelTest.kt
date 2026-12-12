package com.marriott.mrt.v10.features.loyalty.sub_features.nudges

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.annaul_elite_program.view_model.AnnualEliteProgramAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.annual_elite_program.view_model.AnnualEliteProgramEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.annual_elite_program.view_model.AnnualEliteProgramState
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.annual_elite_program.view_model.AnnualEliteProgramViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common.AnnualEliteProgramRepository
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class AnnualEliteProgramViewModelTest : MarriottBaseViewModelTest<AnnualEliteProgramState, AnnualEliteProgramEvent, AnnualEliteProgramViewModel>() {
    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val annualEliteProgramAnalytics: AnnualEliteProgramAnalytics = mockk(relaxed = true)
    private val annualEliteProgramRepository: AnnualEliteProgramRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val userRewardsModelState: MRTCustomerModelState<UserRewardsModel> = mockk(relaxed = true)

    override fun viewModelProvider() = AnnualEliteProgramViewModel(
            mrtContentResolver,
            userRepository,
            annualEliteProgramAnalytics,
            annualEliteProgramRepository,
            configRepository
    )

    @Test
    fun `initial state check`() {
        mockData()
        setupViewModel()
        viewModel.buildInitialState() isEqualTo AnnualEliteProgramState()
    }

    @Test
    fun `initial state check - verify actual values`() {
        mockData()
        setupViewModel()
        viewModel.buildInitialState() isEqualTo AnnualEliteProgramState()
        val annualEliteProgramState = viewModel.viewState.value
        R.drawable.bg_annual_elite_rewards_level_silver_10 isEqualTo annualEliteProgramState?.backgroundDrawable
    }

    @Test
    fun `verify storeCurrentDateToSharedPrefs called`() {
        mockData()
        setupViewModel()
        viewModel.storeCurrentDateToSharedPrefs()
        verify { annualEliteProgramRepository.setLastSeenAnnualEliteProgramNudgeTime() }
    }

    @Test
    fun `verify onClose button clicked`() {
        mockData()
        setupViewModel()
        viewModel.onCloseClicked()
        verifyEvent(AnnualEliteProgramEvent.DismissDialog)
    }

    @Test
    fun `verify promotions and offers clicked`() {
        mockData()
        setupViewModel()
        viewModel.onPromotionsAndOffersClicked()
        verify {
            annualEliteProgramAnalytics.trackPromotionClick()
        }
        verifyEvent(AnnualEliteProgramEvent.PromotionAndOffersClicked)
    }

    @Test
    fun `verify on creditCard clicked`() {
        mockData()
        setupViewModel()
        viewModel.onCreditCardClicked()
        verify {
            annualEliteProgramAnalytics.trackCreditCardClick()
        }
        verifyEvent(AnnualEliteProgramEvent.CreditCardClicked(url = "https://www.marriott.com/credit-cards.mi"), 1)
    }

    @Test
    fun `verify on learnMore clicked`() {
        mockData()
        setupViewModel()
        viewModel.onLearnMoreClicked()
        verify {
            annualEliteProgramAnalytics.trackFAQClick()
        }
        verifyEvent(
                AnnualEliteProgramEvent.LearnMoreClicked(url = "https://help.marriott.com/s/article/Article-34363"),
                0
        )
    }

    private fun mockData() {
        every { userRewardsModelState.observeUser() } returns flowOf(
                LoadingState.Success(
                        FakeModels.userRewardsModel(
                                rewardsNumber = "123456",
                                currentLevelType = SILVER_ACHIEVER_MEMBER
                        )
                )
        )
        every { userRepository.rewards } returns userRewardsModelState
        every {
            mrtContentResolver.getString(R.string.ANNUAL_ELITE_PROGRAM_HEADER_TITLE, any())
        } returns ("2024")
        every {
            mrtContentResolver.getString(R.string.ANNUAL_ELITE_PROGRAM_HEADER_DESCRIPTION, any())
        } returns ("Your 2024 qualifying activity, including spend, nights stayed, and bonus nights earned through a promotion.")
        every {
            configRepository.config()
        } returns flowOf(FakeModels.configModel(creditCardsUrl = "https://www.marriott.com/credit-cards.mi"))
    }
}
