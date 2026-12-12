package com.marriott.mrt.v10.features.loyalty.celebration

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.repositories.celebration.CelebrationRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.features.common.main.MainViewModel
import com.marriott.mrt.v10.features.loyalty.celebration.view_model.MRTCelebrationAnalytics
import com.marriott.mrt.v10.features.loyalty.celebration.view_model.MRTCelebrationEvents
import com.marriott.mrt.v10.features.loyalty.celebration.view_model.MRTCelebrationViewModel
import com.marriott.mrt.v10.features.loyalty.celebration.view_model.MRTCelebrationViewState
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

class MRTCelebrationViewModelTest :
    MarriottBaseViewModelTest<MRTCelebrationViewState, MRTCelebrationEvents, MRTCelebrationViewModel>() {

    private val userRepository: UserRepository = mockk(relaxed = true)
    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)
    private val celebrationRepository: CelebrationRepository = mockk(relaxed = true)
    private val mrtCelebrationAnalytics: MRTCelebrationAnalytics = mockk(relaxed = true)

    override fun viewModelProvider(): MRTCelebrationViewModel =
            MRTCelebrationViewModel(
                    userRepository = userRepository,
                    mrtContentResolver = mrtContentResolver,
                    celebrationRepository = celebrationRepository,
                    mrtCelebrationAnalytics = mrtCelebrationAnalytics
            )

    override fun setup() {
        super.setup()
        coEvery { userRepository.userInfo.observeUser() } returns
                flowOf(
                        LoadingState.Success(
                                FakeModels.userInfoModel(
                                        givenName = "birthdaycelebration"
                                )
                        )
                )
    }

    @Test
    fun `initial state check`() {
        setupViewModel()
        viewModel.buildInitialState() isEqualTo MRTCelebrationViewState()
    }

    @Test
    fun `verify basic events`() {
        setupViewModel()
        viewModel.onClickClose()
        viewModel.onClickShare()

        verifyEvents(
                MRTCelebrationEvents.NavigateBack,
                MRTCelebrationEvents.NavigateToShare("")
        )
    }

    @Test
    fun `given celebration type when button clicked then verify explore hotels event triggered`() {
        //given
        returnDataForRewardLevel("SLR")
        setupViewModel()
        viewModel.setCelebrationType(MainViewModel.CelebrationTypes.BIRTHDAY_CELEBRATION.name)
        //when
        viewModel.onClickButton()
        //then
        verifyEvents(MRTCelebrationEvents.NavigateToExploreHotels)
    }

    @Test
    fun `given celebration type when button clicked then verify program benefits`() {
        //given
        returnDataForRewardLevel("SLR")
        setupViewModel()
        viewModel.setCelebrationType(
                MainViewModel.CelebrationTypes.LIFETIME_ACHIEVEMENT_CELEBRATION.name
        )
        //when
        viewModel.onClickButton()
        //then
        verifyEvents(MRTCelebrationEvents.NavigateToBenefitsFragment("SLR"))
    }

    @Test
    fun `given viewmodel initialized when celebration type is birthday then verify the state is properly initialized`() =
            runTest {
                //given
                returnDataForRewardLevel("SLR")
                setupViewModel()
                //when
                viewModel.setCelebrationType(
                        MainViewModel.CelebrationTypes.BIRTHDAY_CELEBRATION.name
                )
                //then
                currentState.memberName.filterNot { it == ',' } isEqualTo "birthdaycelebration"
                currentState.celebrationImage isEqualTo R.drawable.bg_birthday_celebration_silver_10
                currentState.buttonText isEqualTo R.string.CELEBRATORY_MOMENT_BIRTHDAY_BUTTON_TITLE
            }

    @Test
    fun `given viewmodel initialized when celebration type is lifetime achievement then verify the state is properly initialized`() =
            runTest {
                //given
                returnDataForRewardLevel(eliteLifetimeCode = "GLR")
                setupViewModel()
                //when
                viewModel.setCelebrationType(
                        MainViewModel.CelebrationTypes.LIFETIME_ACHIEVEMENT_CELEBRATION.name
                )
                //then
                currentState.memberName isEqualTo "birthdaycelebration"
                currentState.celebrationImage isEqualTo R.drawable.ic_lifetime_gold_elite_celebration_10
                currentState.buttonText isEqualTo R.string.EXPLORE_YOUR_BENEFITS
            }

    private fun returnDataForRewardLevel(
            currentLevelType: String = "SLR",
        eliteLifetimeCode: String = "GLR"
    ) =
            coEvery { userRepository.rewards.observeUser() } returns
                    flowOf(
                            LoadingState.Success(
                                    FakeModels.userRewardsModel(
                                            currentLevelType = currentLevelType,
                                            eliteLifetimeCode = eliteLifetimeCode
                                    )
                            )
                    )

}
