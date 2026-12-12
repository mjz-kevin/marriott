package com.marriott.mrt.v10.features.loyalty.sub_features.lifetime_status

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import com.marriott.mrt.v10.core.persistence.models.user.EliteTenure
import com.marriott.mrt.v10.core.persistence.models.user.TenureDetails
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.LevelType
import com.marriott.mrt.v10.features.loyalty.sub_features.lifetime_status.view_model.LifetimeStatusAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.lifetime_status.view_model.LifetimeStatusEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.lifetime_status.view_model.LifetimeStatusViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.lifetime_status.view_model.LifetimeStatusViewState
import com.marriott.mrt.v10.utils.mockCustomerModelStateSuccess
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import io.mockk.verify
import org.junit.Test

class LifetimeStatusViewModelTest :
    MarriottBaseViewModelTest<LifetimeStatusViewState, LifetimeStatusEvents, LifetimeStatusViewModel>() {

    private val userRepository: UserRepository = mockk(relaxed = true)
    private val lookupsRepository: LookupsRepository = mockk(relaxed = true)
    private val lifetimeStatusAnalytics: LifetimeStatusAnalytics = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)

    override fun viewModelProvider() = LifetimeStatusViewModel(
        userRepository = userRepository,
        lookupsRepository = lookupsRepository,
        lifetimeStatusAnalytics = lifetimeStatusAnalytics,
        mrtContentResolver = contentResolver
    )

    override fun setup() {
        super.setup()
        mockkObject(RewardLevelTypes)
        setupInitialMocks()
    }

    override fun tearDown() {
        super.tearDown()
        unmockkObject(RewardLevelTypes)
    }

    @Test
    fun `given user has achieved LifeTimeLevel when viewmodel is initialized then expect screen title is blank`() {
        // given
        setupUserRewardsMocks(
            eliteLifetimeCode = LevelType.SILVER_LIFETIME_MEMBER
        )

        // when
        setupViewModel()

        // then
        currentState.screenTitle isEqualTo ""
    }

    @Test
    fun `given user hasn't achieved LifeTimeLevel when viewmodel is initialized then expect screen title is NIGHTS_DETAIL_LIFETIME_STATUS`() {
        // given
        setupUserRewardsMocks(
            eliteLifetimeCode = LevelType.SILVER_LIFETIME_MEMBER
        )

        // when
        setupViewModel()

        // then
        currentState.screenTitle isEqualTo contentResolver.getString(
            R.string.NIGHTS_DETAIL_LIFETIME_STATUS
        )
    }

    @Test
    fun `given currentLifetimeLevelCode is SILVER_LIFETIME_MEMBER when viewmodel is initialized then expect the year progress text is YEARS_AS_GOLD_ELITE_TITLE`() {
        // given
        setupUserRewardsMocks(
            eliteLifetimeCode = LevelType.SILVER_LIFETIME_MEMBER
        )

        // when
        setupViewModel()

        // then
        currentState.yearsProgressText isEqualTo R.string.YEARS_AS_GOLD_ELITE_TITLE
    }

    @Test
    fun `given currentLifetimeLevelCode is GOLD_LIFETIME_MEMBER when viewmodel is initialized then expect the year progress text is YEARS_AS_PLATINUM_ELITE_TITLE`() {
        // given
        setupUserRewardsMocks(
            eliteLifetimeCode = LevelType.GOLD_LIFETIME_MEMBER
        )

        // when
        setupViewModel()

        // then
        currentState.yearsProgressText isEqualTo R.string.YEARS_AS_PLATINUM_ELITE_TITLE
    }

    @Test
    fun `given currentLifetimeLevelCode is PLATINUM_LIFETIME_MEMBER when viewmodel is initialized then expect the year progress text is YEARS_AS_PLATINUM_ELITE_TITLE`() {
        // given
        setupUserRewardsMocks(
            eliteLifetimeCode = LevelType.PLATINUM_LIFETIME_MEMBER
        )

        // when
        setupViewModel()

        // then
        currentState.yearsProgressText isEqualTo R.string.YEARS_AS_PLATINUM_ELITE_TITLE
    }

    @Test
    fun `given currentLifetimeLevelCode is TITANIUM_LIFETIME_ELITE_MEMBER when viewmodel is initialized then expect the year progress text is YEARS_AS_TITANIUM_ELITE_TITLE`() {
        // given
        setupUserRewardsMocks(
            eliteLifetimeCode = LevelType.TITANIUM_LIFETIME_ELITE_MEMBER
        )

        // when
        setupViewModel()

        // then
        currentState.yearsProgressText isEqualTo R.string.YEARS_AS_TITANIUM_ELITE_TITLE
    }

    @Test
    fun `given eliteLifetimeCode is SILVER_LIFETIME_MEMBER when viewmodel is initialized then expect the nextTierText is Lifetime Gold Elite`() {
        // given
        setupUserRewardsMocks(
            eliteLifetimeCode = LevelType.SILVER_LIFETIME_MEMBER
        )
        setupLifetimeEliteStatusMessageMock()

        // when
        setupViewModel()

        // then
        currentState.nextTierText isEqualTo "Next Tier: Lifetime Gold Elite"
    }

    @Test
    fun `given eliteLifetimeCode is PLATINUM_LIFETIME_MEMBER when viewmodel is initialized then expect NextTierTextVisibility is FALSE`() {
        // given
        setupUserRewardsMocks(
            eliteLifetimeCode = LevelType.PLATINUM_LIFETIME_MEMBER
        )

        // when
        setupViewModel()

        // then
        currentState.isNextTierTextVisible isEqualTo false
    }

    @Test
    fun `given eliteLifetimeCode is TITANIUM_LIFETIME_ELITE_MEMBER when viewmodel is initialized then expect NextTierTextVisibility is FALSE`() {
        // given
        setupUserRewardsMocks(
            eliteLifetimeCode = LevelType.TITANIUM_LIFETIME_ELITE_MEMBER
        )

        // when
        setupViewModel()

        // then
        currentState.isNextTierTextVisible isEqualTo false
    }

    @Test
    fun `given eliteLifetimeCode is GOLD_LIFETIME_MEMBER when viewmodel is initialized then expect NextTierTextVisibility is TRUE`() {
        // given
        setupUserRewardsMocks(
            eliteLifetimeCode = LevelType.GOLD_LIFETIME_MEMBER
        )

        // when
        setupViewModel()

        // then
        currentState.isNextTierTextVisible isEqualTo true
    }

    @Test
    fun `given eliteLifetimeCode is SILVER_LIFETIME_MEMBER when viewmodel is initialized then expect the yearsProgressText is YEARS_AS_GOLD_ELITE_TITLE`() {
        // given
        setupUserRewardsMocks(
            eliteLifetimeCode = LevelType.SILVER_LIFETIME_MEMBER
        )

        // when
        setupViewModel()

        // then
        currentState.yearsProgressText isEqualTo R.string.YEARS_AS_GOLD_ELITE_TITLE
    }

    @Test
    fun `given eliteLifetimeCode is GOLD_LIFETIME_MEMBER when viewmodel is initialized then expect the yearsProgressText is YEARS_AS_PLATINUM_ELITE_TITLE`() {
        // given
        setupUserRewardsMocks(
            eliteLifetimeCode = LevelType.GOLD_LIFETIME_MEMBER
        )

        // when
        setupViewModel()

        // then
        currentState.yearsProgressText isEqualTo R.string.YEARS_AS_PLATINUM_ELITE_TITLE
    }

    @Test
    fun `given eliteLifetimeCode is PLATINUM_LIFETIME_MEMBER when viewmodel is initialized then expect the yearsProgressText is YEARS_AS_PLATINUM_ELITE_TITLE`() {
        // given
        setupUserRewardsMocks(
            eliteLifetimeCode = LevelType.PLATINUM_LIFETIME_MEMBER
        )

        // when
        setupViewModel()

        // then
        currentState.yearsProgressText isEqualTo R.string.YEARS_AS_PLATINUM_ELITE_TITLE
    }

    @Test
    fun `given eliteLifetimeCode is TITANIUM_LIFETIME_ELITE_MEMBER when viewmodel is initialized then expect the yearsProgressText is YEARS_AS_TITANIUM_ELITE_TITLE`() {
        // given
        setupUserRewardsMocks(
            eliteLifetimeCode = LevelType.TITANIUM_LIFETIME_ELITE_MEMBER
        )

        // when
        setupViewModel()

        // then
        currentState.yearsProgressText isEqualTo R.string.YEARS_AS_TITANIUM_ELITE_TITLE
    }

    @Test
    fun `given eliteLifetimeCode is BASIC_MRD_MEMBER when viewmodel is initialized then expect yearsProgressText is YEARS_AS_SILVER_ELITE_TITLE`() {
        // given
        setupUserRewardsMocks(
            eliteLifetimeCode = LevelType.BASIC_MRD_MEMBER
        )

        // when
        setupViewModel()

        // then
        currentState.yearsProgressText isEqualTo R.string.YEARS_AS_SILVER_ELITE_TITLE
    }

    @Test
    fun `given user eliteLifetimeCode is PLATINUM_ACHIEVER_MEMBER when viewmodel is initialized then expect totalNights is ZERO`() {
        // given
        setupUserRewardsMocks(
            eliteLifetimeCode = LevelType.PLATINUM_ACHIEVER_MEMBER
        )
        setupLookupsMocks(
            code = LevelType.PLATINUM_ACHIEVER_MEMBER
        )

        // when
        setupViewModel()

        // then
        currentState.totalNights isEqualTo 0
    }

    @Test
    fun `given user nightsStayed when viewmodel is initialized then expect nightsStayed is ZERO`() {
        // given
        setupUserRewardsMocks()

        // when
        setupViewModel()

        // then
        currentState.nightsStayed isEqualTo 0
    }

    @Test
    fun `given elite tenure is ELITE_GOLD_TENURE when viewmodel is initialized then expect currentLifeTimeYears is FIVE`() {
        // given
        setupUserRewardsMocks(
            eliteLifetimeCode = LevelType.SILVER_LIFETIME_MEMBER,
            eliteTenureYears = 5
        )

        // when
        setupViewModel()

        // then
        currentState.currentLifeTimeYears isEqualTo 5
    }

    @Test
    fun `given Required Nights For Next Level when viewmodel is initialized then expect NightsLimitTextViewVisible is TRUE`() {
        // given
        setupUserRewardsMocks(
            eliteLifetimeCode = LevelType.SILVER_LIFETIME_MEMBER,
            nightsStayed = 10
        )
        setupLookupsMocks(
            code = LevelType.GOLD_LIFETIME_MEMBER
        )

        // when
        setupViewModel()

        // then
        currentState.isNightsLimitTextViewVisible isEqualTo false
    }

    @Test
    fun `given viewModel is initialized when back button is clicked then expect NavigateBackEvent event`() {
        // given
        setupViewModel()

        // when
        viewModel.onBackClicked()

        // then
        verifyEvent(LifetimeStatusEvents.NavigateBackEvent)
    }

    @Test
    fun `given viewModel is initialized when share clicked then expect onShareClicked event`() {
        // given
        setupViewModel()

        // when
        viewModel.onShareClicked()

        // then
        verifyEvent(LifetimeStatusEvents.NavigateShareFragment)
    }

    @Test
    fun `given viewModel is initialized when GotItThanks clicked then expect NavigateBackEvent event and trackDoneButtonClick analytics`() {
        // given
        setupViewModel()

        // when
        viewModel.onGotItThanksClicked()

        // then
        verifyEvent(LifetimeStatusEvents.NavigateBackEvent)
        verify {
            lifetimeStatusAnalytics.trackDoneButtonClick()
        }
    }

    private fun setupInitialMocks() {
        every { lookupsRepository.rewardLevelTypes } returns mockModelStateSuccess(defaultData())
        setupUserRewardsMocks()
    }

    private fun setupLifetimeEliteStatusMessageMock() {
        every {
            contentResolver.getString(R.string.LIFETIME_GOLD_ELITE)
        } returns "Lifetime Gold Elite"
        every {
            String.format(
                contentResolver.getString(R.string.YOURE_ON_YOUR_WAY_TO_NEXT_LEVEL_REWARDS_FORMAT),
                "Lifetime Gold Elite"
            )
        } returns "Next Tier: Lifetime Gold Elite"
    }

    private fun setupLookupsMocks(
        code: String
    ) {
        every { lookupsRepository.rewardLevelTypes } returns mockModelStateSuccess(
            defaultData<LookupModel>().copy(
                dataItemList = listOf(
                    DataItem(
                        code = code,
                        label = "",
                        description = "",
                        country = "",
                        level = "",
                        nightsRequired = "0"
                    )
                )
            )
        )
    }

    private fun setupUserRewardsMocks(
        eliteLifetimeCode: String = LevelType.BASIC_MRD_MEMBER,
        nightsStayed: Int = 0,
        eliteTenureYears: Int = 0
    ) {
        every {
            userRepository.rewards
        } returns mockCustomerModelStateSuccess(
            defaultData<UserRewardsModel>().copy(
                altCustomerId = "customerId",
                eliteLifetimeCode = eliteLifetimeCode,
                totalLifeTimeNights = nightsStayed,
                eliteTenure = EliteTenure(
                    tenureDetailsList = listOf(
                        TenureDetails(
                            code = RewardLevelTypes.ELITE_GOLD_TENURE,
                            years = eliteTenureYears
                        )
                    )
                )
            )
        )

    }
}
