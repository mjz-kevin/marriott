package com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail

import android.content.Context
import android.content.SharedPreferences
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.isDarkModeEnabled
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants.CelebrationConfettiPrefs
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.UserPreviousYearsNightsDetailSummaryModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.celebration.CelebrationRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.LevelType
import com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.view_model.NightsDetailAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.view_model.NightsDetailEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.view_model.NightsDetailState
import com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.view_model.NightsDetailViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkObject
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test
import javax.inject.Named

class NightsDetailViewModelTest :
    MarriottBaseViewModelTest<NightsDetailState, NightsDetailEvent, NightsDetailViewModel>() {

    private val userRepository: UserRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val celebrationRepository: CelebrationRepository = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val nightsDetailAnalytics: NightsDetailAnalytics = mockk(relaxed = true)

    @Named(CelebrationConfettiPrefs.NAME)
    private val celebrationConfettiPreferences: SharedPreferences = mockk(relaxed = true)

    override fun viewModelProvider(): NightsDetailViewModel = NightsDetailViewModel(
            userRepository,
            configRepository,
            celebrationRepository,
            featureFlagRepository,
            contentResolver,
            nightsDetailAnalytics
    )

    override fun setup() {
        super.setup()
        setUpFeatureFlagMocks()
        mockkObject(RewardLevelTypes)
    }

    override fun tearDown() {
        super.tearDown()
        unmockkObject(RewardLevelTypes)
    }

    @Test
    fun `given viewModel is initialized when back button is clicked then event shall be NavigateBack`() {
        //given
        setupViewModel()

        //when
        viewModel.onNightsDetailDone()

        //then
        verifyEvent(NightsDetailEvent.NavigateBack)
    }

    @Test
    fun `given account hub ff is true when user is renewing current level then event shall be NavigateToBenefits`() =
            runTest {
                //given
                setUpFeatureFlagMocks()

                setUpConfigModelMocks()

                buildUserRewardsModel(
                        currentLevelType = LevelType.SILVER_ACHIEVER_MEMBER,
                        eliteLifetimeCode = LevelType.SILVER_ACHIEVER_MEMBER,
                        eliteNightsToRenewCurrent = 1
                )

                setupViewModel()

                // when
                viewModel.navigateToBenefits()

                // then
                verifyEvent(NightsDetailEvent.NavigateToBenefits(LevelType.SILVER_ACHIEVER_MEMBER))
            }

    @Test
    fun `given account hub ff is true when user is is achieving next level then event shall be NavigateToBenefits`() =
            runTest {
                //given
                setUpFeatureFlagMocks()

                setUpConfigModelMocks()

                buildUserRewardsModel(
                        currentLevelType = LevelType.SILVER_ACHIEVER_MEMBER,
                        currentLevelTypeDescription = "Silver Elite",
                        eliteLifetimeCode = "",
                        nextLevelTypeCode = LevelType.GOLD_ACHIEVER_MEMBER,
                        nextLevelTypeDescription = "Gold Elite",
                        eliteNightsToRenewCurrent = 0,
                        eliteNightsToAchieveNext = 1
                )

                setupViewModel()

                // when
                viewModel.navigateToBenefits()

                // then
                verifyEvent(NightsDetailEvent.NavigateToBenefits(LevelType.GOLD_ACHIEVER_MEMBER))
            }

    @Test
    fun `given account hub ff is true when user is not renewing or achieving then event shall be NavigateToBenefits`() =
            runTest {
                //given
                setUpFeatureFlagMocks()

                setUpConfigModelMocks()

                buildUserRewardsModel(
                        currentLevelType = LevelType.SILVER_ACHIEVER_MEMBER,
                        eliteLifetimeCode = LevelType.SILVER_ACHIEVER_MEMBER,
                        eliteNightsToRenewCurrent = 0,
                        nightsForNextLevel = 0
                )

                setupViewModel()

                // when
                viewModel.navigateToBenefits()

                // then
                verifyEvent(NightsDetailEvent.NavigateToBenefits(LevelType.SILVER_ACHIEVER_MEMBER))
            }

    @Test
    fun `given viewModel is initialized when missing a past stay is clicked then event shall be OpenMissingStayTooltip`() {
        //given
        setupViewModel()

        //when
        viewModel.openNightsDetailMissingStayTooltip()

        //then
        verifyEvent(NightsDetailEvent.OpenMissingStayTooltip(R.string.TRIPS_MISSING_A_PAST_STAY))
    }

    @Test
    fun `given viewModel is initialized when see lifetime status progress clicked then event shall be NavigateToLifetimeStatus`() {
        // given
        setupViewModel()

        //when
        viewModel.navigateToLifetimeStatus()

        //then
        verifyEvent(NightsDetailEvent.NavigateToLifetimeStatus)
    }

    @Test
    fun `given viewModel is initialized when see all account activity clicked then event shall be NavigateToAccountActivity`() {
        // given
        setupViewModel()

        //when
        viewModel.navigateToAccountActivity()

        //then
        verifyEvent(NightsDetailEvent.NavigateToAccountActivity)
    }

    @Test
    fun `given viewModel is initialized when bonus night clicked then event shall be OpenNightsDetailTooltip`() {
        //given
        setupViewModel()

        //when
        viewModel.openNightsDetailNightsBonusTooltip()

        //then
        verify {
            nightsDetailAnalytics.trackBonusNightsClick()
        }
        verifyEvent(NightsDetailEvent.OpenNightsDetailTooltip(R.string.NIGHTS_DETAIL_BONUS_NIGHTS))

    }

    @Test
    fun `given viewModel is initialized when open night details night Stayed ToolTip is clicked then event shall be OpenNightsDetailTooltip`() {
        //given
        setupViewModel()

        //when
        viewModel.openNightsDetailNightsStayedTooltip()

        //then
        verify {
            nightsDetailAnalytics.trackNightsStayedClick()
        }
        verifyEvent(NightsDetailEvent.OpenNightsDetailTooltip(R.string.NIGHTS_DETAIL_NIGHTS_STAYED))
    }

    @Test
    fun `given viewModel is initialized when night details bear with us messaging learn more is clicked then event shall be NightsDetailBearWithUsMessagingLearnMore`() {
        //given
        setUpConfigModelMocks(
                DataDefaults.defaultData<ConfigModel>().copy(
                        mobileNativeAppLinks = mapOf(
                                Pair(
                                        ConfigModelKeys.KEY_NIGHTS_DETAIL_BEAR_WITH_US_MESSAGING_LEARN_MORE_URL,
                                        "bearWithUsUrl"
                                )
                        )
                )
        )
        setupViewModel()

        //when
        viewModel.nightsDetailBearWithUsMessagingLearnMore()
        //then
        verifyEvent(NightsDetailEvent.NightsDetailBearWithUsMessagingLearnMore("bearWithUsUrl"))

    }

    @Test
    fun `given previous night year details successful when updating the state verifying the state is correct`() {
        //given
        coEvery {
            userRepository.fetchPreviousYearsNightsDetailsSummary(
                    any(), any()
            )
        } returns LoadingState.Success(
                DataDefaults.defaultData<UserPreviousYearsNightsDetailSummaryModel>().copy(
                        year = 2024,
                        nonStayNights = 12,
                        paidNights = 12,
                        redemptionNights = 32,
                        stayNights = 56,
                        totalNights = 45,
                        totalRevenue = 43,
                        promotional = 37,
                        creditCardRewards = 45,
                        rewardsEvents = 34,
                        promotionalDescription = "New Promotion",
                        creditCardRewardsDescription = "new Card",
                        rewardsEventsDescription = "Description",

                        )
        )
        setupViewModel()
        //when
        viewModel.onYearSelected(1)

        //then
        currentState.nightsDetailNightsStayed isEqualTo "56"
        currentState.nightsDetailPaid isEqualTo "12"
        currentState.nightsDetailRedeemed isEqualTo "32"
        currentState.nightsDetailTotalNights isEqualTo "45"
        currentState.displayNightsDetailYear isEqualTo "2024"
        currentState.nightsDetailPromotional isEqualTo "37"
        currentState.nightsDetailRewardsCreditCard isEqualTo "45"
        currentState.nightsDetailRewardsEvents isEqualTo "34"
        currentState.nightsDetailPromotionalDescription isEqualTo "New Promotion"
        currentState.nightsDetailRewardsCreditCardDescription isEqualTo "new Card"
        currentState.nightsDetailRewardsEventsDescription isEqualTo "Description"
        currentState.totalQualifiedSpend isEqualTo "$43 USD"
        currentState.selectedYear isEqualTo 1
    }

    @Test
    fun `given previous night year details successful when updating the state for empty then verifying state is correct`() {
        //given
        coEvery {
            userRepository.fetchPreviousYearsNightsDetailsSummary(
                    any(), any()
            )
        } returns LoadingState.Success(
                DataDefaults.defaultData<UserPreviousYearsNightsDetailSummaryModel>().copy(
                        year = 2024,
                        promotionalDescription = "",
                        creditCardRewardsDescription = "",
                        rewardsEventsDescription = ""

                )
        )
        setupViewModel()
        //when
        viewModel.onYearSelected(2024)

        //then
        currentState.displayNightsDetailYear isEqualTo "2024"
        currentState.nightsDetailPromotionalDescription isEqualTo contentResolver.getString(
                R.string.NIGHTS_DETAIL_PROMOTIONAL
        )
        currentState.nightsDetailRewardsCreditCardDescription isEqualTo contentResolver.getString(
                R.string.NIGHTS_DETAIL_REWARDS_CREDIT_CARD
        )
        currentState.nightsDetailRewardsEventsDescription isEqualTo contentResolver.getString(
                R.string.NIGHTS_DETAIL_REWARDS_EVENTS
        )
    }

    @Test
    fun `given previous night year details Error when updating the state then verifying NightsDetailOnFirstFailureEvent is correct`() {
        //given
        coEvery {
            userRepository.fetchPreviousYearsNightsDetailsSummary(
                    any(), any()
            )
        } returns LoadingState.Error(error = ApiError(message = "error", httpStatus = 401))
        setupViewModel()
        //when
        viewModel.onYearSelected(1)
        //then
        verifyEvent(
                NightsDetailEvent.NightsDetailOnFirstFailureEvent(
                        "error"
                )
        )
    }

    @Test
    fun `given user is GOLD_LIFETIME_MEMBER when stored member level code is blank or empty then expect suppression of Congratulation message`() {
        //given
        setUpFeatureFlagMocks()
        setUpConfigModelMocks()
        buildUserRewardsModel(
                currentLevelType = LevelType.GOLD_LIFETIME_MEMBER,
                eliteLifetimeCode = LevelType.GOLD_LIFETIME_MEMBER
        )
        every { celebrationConfettiPreferences.getString(any(), any()) } returns ""
        every { celebrationRepository.getNightsDetailMemberLevelCode() } returns ""
        every { RewardLevelTypes.getRewardsLevel(LevelType.GOLD_LIFETIME_MEMBER).toString() } returns "GLR"

        // when
        setupViewModel()

        // then
        currentState.isDisplayNightsDetailsEliteLevelCongratulations isEqualTo false
    }

    @Test
    fun `given user is GOLD_LIFETIME_MEMBER when stored member level code is GOLD_LIFETIME_MEMBER = GLR then expect suppression of Congratulation message`() {
        //given
        setUpFeatureFlagMocks()
        setUpConfigModelMocks()
        buildUserRewardsModel(
                currentLevelType = LevelType.GOLD_LIFETIME_MEMBER,
                eliteLifetimeCode = LevelType.GOLD_LIFETIME_MEMBER
        )
        every { celebrationConfettiPreferences.getString(any(), any()) } returns "GLR"
        every { celebrationRepository.getNightsDetailMemberLevelCode() } returns "GLR"
        every { RewardLevelTypes.getRewardsLevel(LevelType.GOLD_LIFETIME_MEMBER).toString() } returns "GLR"

        // when
        setupViewModel()

        // then
        currentState.isDisplayNightsDetailsEliteLevelCongratulations isEqualTo false
    }

    @Test
    fun `given achieveLevelReasonCode = {L7} when current user level upgraded and stored member level code is GOLD_ACHIEVER_MEMBER = {GAC} then expect visibility of Congratulation message`() {
        //given
        setUpFeatureFlagMocks()
        setUpConfigModelMocks()
        buildUserRewardsModel(
                currentLevelType = LevelType.PLATINUM_ACHIEVER_MEMBER,
                eliteLifetimeCode = LevelType.PLATINUM_ACHIEVER_MEMBER,
                achieveLevelReasonCode = "L7"
        )
        every { celebrationConfettiPreferences.getString(any(), any()) } returns "GAC"
        every { celebrationRepository.getNightsDetailMemberLevelCode() } returns "GAC"
        every { RewardLevelTypes.getRewardsLevel(LevelType.PLATINUM_ACHIEVER_MEMBER).toString() } returns "PAC"
        every { RewardLevelTypes.isUserLevelDowngraded("L7") } returns false
        every { RewardLevelTypes.isLifeTimeAchieved("PAC") } returns false

        // when
        setupViewModel()

        // then
        currentState.isDisplayNightsDetailsEliteLevelCongratulations isEqualTo true
    }

    @Test
    fun `given achieveLevelReasonCode = {DN} when current user level downgraded and stored member level code is PLATINUM_ACHIEVER_MEMBER = {PAC} then expect suppression of Congratulation message`() {
        //given
        setUpFeatureFlagMocks()
        setUpConfigModelMocks()
        buildUserRewardsModel(
                currentLevelType = LevelType.GOLD_ACHIEVER_MEMBER,
                eliteLifetimeCode = LevelType.GOLD_ACHIEVER_MEMBER,
                achieveLevelReasonCode = "DN"
        )
        every { celebrationConfettiPreferences.getString(any(), any()) } returns "PAC"
        every { celebrationRepository.getNightsDetailMemberLevelCode() } returns "PAC"
        every { RewardLevelTypes.getRewardsLevel(LevelType.GOLD_ACHIEVER_MEMBER).toString() } returns "GAC"
        every { RewardLevelTypes.isUserLevelDowngraded("DN") } returns true
        every { RewardLevelTypes.isLifeTimeAchieved("GAC") } returns false

        // when
        setupViewModel()

        // then
        currentState.isDisplayNightsDetailsEliteLevelCongratulations isEqualTo false
    }

    @Test
    fun `given achieveLevelReasonCode = {L7} when current user level upgraded and stored member level code is GOLD_ACHIEVER_MEMBER = {GAC} then expect suppression of Congratulation message`() {
        //given
        setUpFeatureFlagMocks()
        setUpConfigModelMocks()
        buildUserRewardsModel(
                currentLevelType = LevelType.PLATINUM_LIFETIME_MEMBER,
                eliteLifetimeCode = LevelType.PLATINUM_LIFETIME_MEMBER,
                achieveLevelReasonCode = "L7"
        )
        every { celebrationConfettiPreferences.getString(any(), any()) } returns "GAC"
        every { celebrationRepository.getNightsDetailMemberLevelCode() } returns "GAC"
        every { RewardLevelTypes.getRewardsLevel(LevelType.PLATINUM_LIFETIME_MEMBER).toString() } returns "PLR"
        every { RewardLevelTypes.isUserLevelDowngraded("L7") } returns false
        every { RewardLevelTypes.isLifeTimeAchieved("PLR") } returns true

        // when
        setupViewModel()

        // then
        currentState.isDisplayNightsDetailsEliteLevelCongratulations isEqualTo false
    }

    private fun setUpFeatureFlagMocks(
            isUnitedSpendTrackerEnabled: Boolean = FeatureFlagEntry.MRT_UNITED_SPEND_TRACKER.defaultValueAsBoolean,
            renewNightsFeatureFlag: Boolean = FeatureFlagEntry.SHOW_REWARDS_RENEW_NIGHTS_COPY_FEATURE.defaultValueAsBoolean,
            nightsDetailBearWithUsMessagingFeatureFlag: Boolean = FeatureFlagEntry.BEAR_WITH_US_MESSAGING.defaultValueAsBoolean
    ) {
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_UNITED_SPEND_TRACKER
            )
        } returns isUnitedSpendTrackerEnabled

        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.SHOW_REWARDS_RENEW_NIGHTS_COPY_FEATURE
            )
        } returns renewNightsFeatureFlag

        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.BEAR_WITH_US_MESSAGING
            )
        } returns nightsDetailBearWithUsMessagingFeatureFlag
    }

    private fun setUpConfigModelMocks(configModel: ConfigModel = DataDefaults.defaultData()) {
        coEvery { configRepository.config() } returns flowOf(
                configModel
        )
    }

    private fun buildUserRewardsModel(
            currentLevelType: String = LevelType.BASIC_MRD_MEMBER,
            currentLevelTypeDescription: String = RewardLevelTypes.LevelDescription.BASIC,
            nextLevelTypeDescription: String = RewardLevelTypes.LevelDescription.BASIC,
            eliteLifetimeCode: String = LevelType.SILVER_ACHIEVER_MEMBER,
            achieveLevelReasonCode: String = "",
            nextLevelTypeCode: String = LevelType.GOLD_ACHIEVER_MEMBER,
            eliteNightsToRenewCurrent: Int = 0,
            eliteNightsToAchieveNext: Int = 0,
            nightsForNextLevel: Int = 0,
            totalRevenue: Int = 0,
    ) {
        coEvery {
            userRepository.rewards.observeUser()
        } returns flowOf(
                LoadingState.Success(
                        DataDefaults.defaultData<UserRewardsModel>().copy(
                                altCustomerId = "customerId",
                                currentLevelType = currentLevelType,
                                currentLevelTypeDescription = currentLevelTypeDescription,
                                nextLevelTypeCode = nextLevelTypeCode,
                                nextLevelTypeDescription = nextLevelTypeDescription,
                                eliteNightsToAchieveNext = eliteNightsToAchieveNext,
                                eliteNightsToRenewCurrent = eliteNightsToRenewCurrent,
                                nightsForNextLevel = nightsForNextLevel,
                                eliteLifetimeCode = eliteLifetimeCode,
                                achieveLevelReasonCode = achieveLevelReasonCode,
                                totalRevenue = totalRevenue
                        )
                )
        )

    }

    private fun setupDarkModeMock(darkMode: Boolean) {
        mockkObject(MainApplication)
        val mockedApp = mockk<MainApplication>(relaxed = true)
        val mockedContext = mockk<Context>(relaxed = true)
        every { MainApplication.instance } returns mockedApp
        every { mockedApp.applicationContext } returns mockedContext
        mockkStatic(Context::isDarkModeEnabled)
        every { mockedContext.isDarkModeEnabled() } returns darkMode
    }
}
