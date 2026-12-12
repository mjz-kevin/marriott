package com.marriott.mrt.v10.features.loyalty.celebration

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.celebration.CelebrationRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.LevelType
import com.marriott.mrt.v10.features.common.main.MainViewModel
import com.marriott.mrt.v10.features.loyalty.celebration.adapter_model.WelcomeCelebrationEliteLevelItem
import com.marriott.mrt.v10.features.loyalty.celebration.adapter_model.WelcomeCelebrationHeaderItem
import com.marriott.mrt.v10.features.loyalty.celebration.adapter_model.WelcomeCelebrationMarriottBonvoyItem
import com.marriott.mrt.v10.features.loyalty.celebration.view_model.MRTCelebrationAnalytics
import com.marriott.mrt.v10.features.loyalty.celebration.view_model.WelcomeCelebrationEvents
import com.marriott.mrt.v10.features.loyalty.celebration.view_model.WelcomeCelebrationViewModel
import com.marriott.mrt.v10.features.loyalty.celebration.view_model.WelcomeCelebrationViewState
import io.mockk.coEvery
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class WelcomeCelebrationViewModelTest :
    MarriottBaseViewModelTest<WelcomeCelebrationViewState, WelcomeCelebrationEvents, WelcomeCelebrationViewModel>() {
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val celebrationRepository: CelebrationRepository = mockk(relaxed = true)
    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)
    private val mrtCelebrationAnalytics: MRTCelebrationAnalytics = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)

    override fun viewModelProvider(): WelcomeCelebrationViewModel = WelcomeCelebrationViewModel(
            userRepository,
        celebrationRepository,
        mrtContentResolver,
        mrtCelebrationAnalytics,
            featureFlagRepository
    )

    override fun setup() {
        super.setup()
        mockkObject(RewardLevelTypes)
        mockkObject(LevelType)
        setupUserMocks()
        setupFeatureFlagMocks()
    }

    override fun tearDown() {
        super.tearDown()
        unmockkObject(RewardLevelTypes)
        unmockkObject(LevelType)
    }

    @Test
    fun `given celebration type is WELCOME_JOIN when user joining from trips then check buttonText correctly updated into the state`() {
        //given
        every { celebrationRepository.getIsNewJoinerFromTrips() } returns true
        every {
            mrtContentResolver.getString(
                    R.string.BOOK_A_TRIP_BUTTON_TITLE
            )
        } returns "Book a Trip"
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(MainViewModel.CelebrationTypes.WELCOME_JOIN.name)

        //then
        currentState.buttonText isEqualTo "Book a Trip"
    }

    @Test
    fun `given celebration type is WELCOME_JOIN when user not joining from trips then check buttonText correctly updated into the state`() {
        //given
        every { celebrationRepository.getIsNewJoinerFromTrips() } returns false
        every {
            mrtContentResolver.getString(
                    R.string.EXPLORE_HOTELS
            )
        } returns "Explore Hotels"
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(MainViewModel.CelebrationTypes.WELCOME_JOIN.name)

        //then
        currentState.buttonText isEqualTo "Explore Hotels"
    }

    @Test
    fun `given viewmodel is initialized when celebration type is WELCOME_ELITE_LEVEL then check buttonText correctly updated into the state`() {
        //given
        every {
            mrtContentResolver.getString(
                    R.string.EXPLORE_YOUR_BENEFITS
            )
        } returns "Explore Your Benefits"
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(
                MainViewModel.CelebrationTypes.WELCOME_ELITE_LEVEL.name
        )

        //then
        currentState.buttonText isEqualTo "Explore Your Benefits"
    }

    @Test
    fun `given viewmodel is initialized when celebration type is WELCOME_RENEWED_LEVEL then check buttonText correctly updated into the state`() {
        //given
        every {
            mrtContentResolver.getString(
                    R.string.EXPLORE_YOUR_BENEFITS
            )
        } returns "Explore Your Benefits"
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(
                MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name
        )

        //then
        currentState.buttonText isEqualTo "Explore Your Benefits"
    }

    @Test
    fun `given viewmodel is initialized when celebration type is BIRTHDAY_CELEBRATION then check buttonText correctly updated into the state`() {
        //given
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(
                MainViewModel.CelebrationTypes.BIRTHDAY_CELEBRATION.name
        )

        //then
        currentState.buttonText isEqualTo null
    }

    @Test
    fun `given member is BASIC when celebration type is WELCOME_JOIN then check celebrationList correctly updated into the state `() {
        //given
        every {
            mrtContentResolver.getString(
                    R.string.MARRIOTT_PREFERRED_PROGRAM_TITLE
            )
        } returns "Marriott Bonvoy"
        setupCelebrationTypeHeaderMocks(MainViewModel.CelebrationTypes.WELCOME_JOIN.name)
        setupCelebrationTypeBodyMocks(MainViewModel.CelebrationTypes.WELCOME_JOIN.name)
        setupUserRewardsMocks(LevelType.BASIC_MRD_MEMBER)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(MainViewModel.CelebrationTypes.WELCOME_JOIN.name)

        //then
        currentState.celebrationList.isNotEmpty() isEqualTo true
        val welcomeCelebrationHeaderItem =
                currentState.celebrationList[0] as WelcomeCelebrationHeaderItem
        val welcomeCelebrationMarriottBonvoyItem =
                currentState.celebrationList[1] as WelcomeCelebrationMarriottBonvoyItem

        welcomeCelebrationHeaderItem.rewardsNumber isEqualTo "12345678"
        welcomeCelebrationHeaderItem.rewardsNumberADA isEqualTo "Member Number, 12345678"
        welcomeCelebrationHeaderItem.memberNameOnCard isEqualTo "Amit"
        welcomeCelebrationHeaderItem.memberName isEqualTo "Amit,"
        welcomeCelebrationHeaderItem.headerText isEqualTo "Welcome to currentLevelDescription!"
        welcomeCelebrationHeaderItem.memberLevel isEqualTo "Marriott Bonvoy"
        welcomeCelebrationHeaderItem.backgroundDrawable isEqualTo R.drawable.ic_member_card_basic_10
        welcomeCelebrationMarriottBonvoyItem.bodyPartOneText isEqualTo "This is your member card. Access it anytime from the Account tab."
        welcomeCelebrationMarriottBonvoyItem.bodyPartTwoText isEqualTo "Book today and enjoy all the benefits of being a Marriott Bonvoy Member. Start earning and redeem your points for free nights, events, concerts and more."
    }

    @Test
    fun `given member is SILVER when celebration type is WELCOME_ELITE_LEVEL then check celebrationList correctly updated into the state `() {
        //given
        setupUserRewardsMocks(LevelType.SILVER_LIFETIME_MEMBER)
        setupCelebrationTypeHeaderMocks(MainViewModel.CelebrationTypes.WELCOME_ELITE_LEVEL.name)
        setupSilverMemberBenefitsMock()
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(
                MainViewModel.CelebrationTypes.WELCOME_ELITE_LEVEL.name
        )

        //then
        currentState.celebrationList.isNotEmpty() isEqualTo true
        val welcomeCelebrationHeaderItem =
                currentState.celebrationList[0] as WelcomeCelebrationHeaderItem
        val welcomeCelebrationEliteLevelItem =
                currentState.celebrationList[1] as WelcomeCelebrationEliteLevelItem

        welcomeCelebrationHeaderItem.rewardsNumber isEqualTo "12345678"
        welcomeCelebrationHeaderItem.rewardsNumberADA isEqualTo "Member Number, 12345678"
        welcomeCelebrationHeaderItem.memberNameOnCard isEqualTo "Amit"
        welcomeCelebrationHeaderItem.memberName isEqualTo "Amit,"
        welcomeCelebrationHeaderItem.headerText isEqualTo "Welcome to currentLevelDescription!"
        welcomeCelebrationHeaderItem.memberLevel isEqualTo "currentLevelTypeDescription"
        welcomeCelebrationHeaderItem.backgroundDrawable isEqualTo R.drawable.ic_member_card_silver_10
        welcomeCelebrationEliteLevelItem.benefitIconResourceId1 isEqualTo R.drawable.ic_confetti_silver_clock_10
        welcomeCelebrationEliteLevelItem.benefitText1 isEqualTo "Enjoy Priority Late Checkout"
        welcomeCelebrationEliteLevelItem.benefitIconResourceId2 isEqualTo R.drawable.ic_confetti_silver_points_10
        welcomeCelebrationEliteLevelItem.benefitText2 isEqualTo "Earn 10% Bonus Points on stays"
        welcomeCelebrationEliteLevelItem.benefitIconResourceId3 isEqualTo R.drawable.ic_confetti_silver_wifi_10
        welcomeCelebrationEliteLevelItem.benefitText3 isEqualTo "Enjoy free in-room Wi-Fi & Member Rates"
    }

    @Test
    fun `given member is GOLD when celebration type is WELCOME_RENEWED_LEVEL then check celebrationList correctly updated into the state `() {
        //given
        setupUserRewardsMocks(LevelType.GOLD_ACHIEVER_MEMBER)
        setupCelebrationTypeHeaderMocks(MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name)
        setupCelebrationTypeBodyMocks(MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name)
        setupGoldMemberBenefitsMock()
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(
                MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name
        )

        //then
        currentState.celebrationList.isNotEmpty() isEqualTo true
        val welcomeCelebrationHeaderItem =
                currentState.celebrationList[0] as WelcomeCelebrationHeaderItem
        val welcomeCelebrationMarriottBonvoyItem =
                currentState.celebrationList[1] as WelcomeCelebrationMarriottBonvoyItem
        val welcomeCelebrationEliteLevelItem =
                currentState.celebrationList[2] as WelcomeCelebrationEliteLevelItem

        welcomeCelebrationHeaderItem.rewardsNumber isEqualTo "12345678"
        welcomeCelebrationHeaderItem.rewardsNumberADA isEqualTo "Member Number, 12345678"
        welcomeCelebrationHeaderItem.memberNameOnCard isEqualTo "Amit"
        welcomeCelebrationHeaderItem.memberName isEqualTo "Amit,"
        welcomeCelebrationHeaderItem.headerText isEqualTo "You've Renewed \ncurrentLevelDescription!"
        welcomeCelebrationHeaderItem.memberLevel isEqualTo "currentLevelTypeDescription"
        welcomeCelebrationHeaderItem.backgroundDrawable isEqualTo R.drawable.ic_member_card_gold_10
        welcomeCelebrationMarriottBonvoyItem.bodyPartOneText isEqualTo "Congrats! Enjoy another year of currentLevelTypeDescription benefits. Next up, nextTypeLevelDescription."
        welcomeCelebrationMarriottBonvoyItem.bodyPartTwoText isEqualTo null
        welcomeCelebrationEliteLevelItem.benefitIconResourceId1 isEqualTo R.drawable.ic_confetti_gold_room_upgrade_10
        welcomeCelebrationEliteLevelItem.benefitText1 isEqualTo "You’re eligible for Enhanced Room Upgrade"
        welcomeCelebrationEliteLevelItem.benefitIconResourceId2 isEqualTo R.drawable.ic_confetti_gold_points_10
        welcomeCelebrationEliteLevelItem.benefitText2 isEqualTo "Earn 25% Bonus Points on stays"
        welcomeCelebrationEliteLevelItem.benefitIconResourceId3 isEqualTo R.drawable.ic_confetti_check_out_10
        welcomeCelebrationEliteLevelItem.benefitText3 isEqualTo "You get a 2 PM Late Checkout based on availability"
    }

    @Test
    fun `given member is PLATINUM when celebration type is WELCOME_RENEWED_LEVEL then check celebrationList correctly updated into the state `() {
        //given
        setupUserRewardsMocks(LevelType.PLATINUM_LIFETIME_MEMBER)
        setupCelebrationTypeHeaderMocks(MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name)
        setupCelebrationTypeBodyMocks(MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name)
        setupPlatinumMemberBenefitsMock()
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(
                MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name
        )

        //then
        currentState.celebrationList.isNotEmpty() isEqualTo true
        val welcomeCelebrationHeaderItem =
                currentState.celebrationList[0] as WelcomeCelebrationHeaderItem
        val welcomeCelebrationMarriottBonvoyItem =
                currentState.celebrationList[1] as WelcomeCelebrationMarriottBonvoyItem
        val welcomeCelebrationEliteLevelItem =
                currentState.celebrationList[2] as WelcomeCelebrationEliteLevelItem

        welcomeCelebrationHeaderItem.rewardsNumber isEqualTo "12345678"
        welcomeCelebrationHeaderItem.rewardsNumberADA isEqualTo "Member Number, 12345678"
        welcomeCelebrationHeaderItem.memberNameOnCard isEqualTo "Amit"
        welcomeCelebrationHeaderItem.memberName isEqualTo "Amit,"
        welcomeCelebrationHeaderItem.headerText isEqualTo "You've Renewed \ncurrentLevelDescription!"
        welcomeCelebrationHeaderItem.memberLevel isEqualTo "currentLevelTypeDescription"
        welcomeCelebrationHeaderItem.backgroundDrawable isEqualTo R.drawable.ic_member_card_platinum_10
        welcomeCelebrationMarriottBonvoyItem.bodyPartOneText isEqualTo "Congrats! Enjoy another year of currentLevelTypeDescription benefits. Next up, nextTypeLevelDescription."
        welcomeCelebrationMarriottBonvoyItem.bodyPartTwoText isEqualTo null
        welcomeCelebrationEliteLevelItem.benefitIconResourceId1 isEqualTo R.drawable.ic_confetti_platinum_room_upgrade_10
        welcomeCelebrationEliteLevelItem.benefitText1 isEqualTo "You’re eligible for Enhanced Room Upgrade, including select suites"
        welcomeCelebrationEliteLevelItem.benefitIconResourceId2 isEqualTo R.drawable.ic_confetti_platinum_points_10
        welcomeCelebrationEliteLevelItem.benefitText2 isEqualTo "Earn 50% Bonus Points on stays"
        welcomeCelebrationEliteLevelItem.benefitIconResourceId3 isEqualTo R.drawable.ic_confetti_platinum_gift_10
        welcomeCelebrationEliteLevelItem.benefitText3 isEqualTo "Choose your Elite Welcome Gift at check-in"
    }

    @Test
    fun `given member is TITANIUM when celebration type is WELCOME_RENEWED_LEVEL then check celebrationList correctly updated into the state `() {
        //given
        setupUserRewardsMocks(LevelType.TITANIUM_REFERRAL_MEMBER)
        setupCelebrationTypeHeaderMocks(MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name)
        setupCelebrationTypeBodyMocks(MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name)
        setupTitaniumMemberBenefitsMock()
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(
                MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name
        )

        //then
        currentState.celebrationList.isNotEmpty() isEqualTo true
        val welcomeCelebrationHeaderItem =
                currentState.celebrationList[0] as WelcomeCelebrationHeaderItem
        val welcomeCelebrationMarriottBonvoyItem =
                currentState.celebrationList[1] as WelcomeCelebrationMarriottBonvoyItem
        val welcomeCelebrationEliteLevelItem =
                currentState.celebrationList[2] as WelcomeCelebrationEliteLevelItem

        welcomeCelebrationHeaderItem.rewardsNumber isEqualTo "12345678"
        welcomeCelebrationHeaderItem.rewardsNumberADA isEqualTo "Member Number, 12345678"
        welcomeCelebrationHeaderItem.memberNameOnCard isEqualTo "Amit"
        welcomeCelebrationHeaderItem.memberName isEqualTo "Amit,"
        welcomeCelebrationHeaderItem.headerText isEqualTo "You've Renewed \ncurrentLevelDescription!"
        welcomeCelebrationHeaderItem.memberLevel isEqualTo "currentLevelTypeDescription"
        welcomeCelebrationHeaderItem.backgroundDrawable isEqualTo R.drawable.ic_member_card_titanium_10
        welcomeCelebrationMarriottBonvoyItem.bodyPartOneText isEqualTo "Congrats! Enjoy another year of currentLevelTypeDescription benefits. Next up, nextTypeLevelDescription."
        welcomeCelebrationMarriottBonvoyItem.bodyPartTwoText isEqualTo null
        welcomeCelebrationEliteLevelItem.benefitIconResourceId1 isEqualTo R.drawable.ic_confetti_titanium_room_upgrades_10
        welcomeCelebrationEliteLevelItem.benefitText1 isEqualTo "You’re eligible for Enhanced Room Upgrade, including select suites"
        welcomeCelebrationEliteLevelItem.benefitIconResourceId2 isEqualTo R.drawable.ic_confetti_titanium_points_10
        welcomeCelebrationEliteLevelItem.benefitText2 isEqualTo "Earn 75% Bonus Points on stays"
        welcomeCelebrationEliteLevelItem.benefitIconResourceId3 isEqualTo R.drawable.ic_confetti_titanium_gift_10
        welcomeCelebrationEliteLevelItem.benefitText3 isEqualTo "Choose your Elite Welcome Gift at check-in"
    }

    @Test
    fun `given member is AMBASSADOR when celebration type is WELCOME_RENEWED_LEVEL then check celebrationList correctly updated into the state `() {
        //given
        setupUserRewardsMocks(LevelType.AMBASSADOR_ACHIEVER_MEMBER)
        setupCelebrationTypeHeaderMocks(MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name)
        setupCelebrationTypeBodyMocks(
                MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name,
                RewardLevelTypes.RewardsLevels.AMBASSADOR
        )
        setupAmbassadorMemberBenefitsMock()
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(
                MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name
        )

        //then
        currentState.celebrationList.isNotEmpty() isEqualTo true
        val welcomeCelebrationHeaderItem =
                currentState.celebrationList[0] as WelcomeCelebrationHeaderItem
        val welcomeCelebrationMarriottBonvoyItem =
                currentState.celebrationList[1] as WelcomeCelebrationMarriottBonvoyItem
        val welcomeCelebrationEliteLevelItem =
                currentState.celebrationList[2] as WelcomeCelebrationEliteLevelItem

        welcomeCelebrationHeaderItem.rewardsNumber isEqualTo "12345678"
        welcomeCelebrationHeaderItem.rewardsNumberADA isEqualTo "Member Number, 12345678"
        welcomeCelebrationHeaderItem.memberNameOnCard isEqualTo "Amit"
        welcomeCelebrationHeaderItem.memberName isEqualTo "Amit,"
        welcomeCelebrationHeaderItem.headerText isEqualTo "You've Renewed \ncurrentLevelDescription!"
        welcomeCelebrationHeaderItem.memberLevel isEqualTo "currentLevelTypeDescription"
        welcomeCelebrationHeaderItem.backgroundDrawable isEqualTo R.drawable.ic_member_card_ambassador_10
        welcomeCelebrationMarriottBonvoyItem.bodyPartOneText isEqualTo "Congrats! Enjoy another year of currentLevelTypeDescription benefits."
        welcomeCelebrationMarriottBonvoyItem.bodyPartTwoText isEqualTo null
        welcomeCelebrationEliteLevelItem.benefitIconResourceId1 isEqualTo R.drawable.ic_confetti_ambassador_cash_point_10
        welcomeCelebrationEliteLevelItem.benefitText1 isEqualTo "Earn 75% Bonus Points on stays"
        welcomeCelebrationEliteLevelItem.benefitIconResourceId2 isEqualTo R.drawable.ic_confetti_ambassador_person_10
        welcomeCelebrationEliteLevelItem.benefitText2 isEqualTo "Ambassador Service with personal Ambassador"
        welcomeCelebrationEliteLevelItem.benefitIconResourceId3 isEqualTo R.drawable.ic_confetti_ambassador_flexi_check_out_10
        welcomeCelebrationEliteLevelItem.benefitText3 isEqualTo "Flexible check-in and checkout with Your24™"
    }

    @Test
    fun `given celebration type is ANY when user joining from trips then verify the event correctly invoked`() {
        //given
        setupViewModel()

        //when
        justRun {
            mrtCelebrationAnalytics.trackState("")
        }
        viewModel.setCelebrationTypeAndUpdateUI("")

        //then
        verify { mrtCelebrationAnalytics.trackState("") }
    }

    @Test
    fun `given viewmodel is initialized when clicked on close button then verify the event correctly invoked`() {
        //given
        setupViewModel()

        //when
        viewModel.onClickClose()

        //then
        verifyEvents(WelcomeCelebrationEvents.NavigateBack)
    }

    @Test
    fun `given celebration type is WELCOME_RENEWED_LEVEL when clicked on share button then verify the event correctly invoked`() {
        //given
        setupViewModel()

        //when
        viewModel.onClickShare()

        //then
        verifyEvents(WelcomeCelebrationEvents.NavigateToShare(""))
    }

    @Test
    fun `given member is BASIC when requested for raw animation resource file and celeb moment event then check following requests correctly returning`() {
        //given
        setupUserRewardsMocks(LevelType.BASIC_MRD_MEMBER)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI("")
        val basicMemberAnimRes = viewModel.getRawAnimationFileBasedOnEliteLevel()

        //then
        basicMemberAnimRes isEqualTo R.raw.basic_member_celebration_confetti_10
    }

    @Test
    fun `given member is SILVER when requested for raw animation resource file and celeb moment event then check following requests correctly returning`() {
        //given
        setupUserRewardsMocks(LevelType.SILVER_LIFETIME_MEMBER)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI("")
        val silverMemberAnimRes = viewModel.getRawAnimationFileBasedOnEliteLevel()

        //then
        silverMemberAnimRes isEqualTo R.raw.silver_member_celebration_confetti_10
    }

    @Test
    fun `given member is GOLD when requested for raw animation resource file and celeb moment event then check following requests correctly returning`() {
        //given
        setupUserRewardsMocks(LevelType.GOLD_LIFETIME_MEMBER)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI("")
        val goldMemberAnimRes = viewModel.getRawAnimationFileBasedOnEliteLevel()

        //then
        goldMemberAnimRes isEqualTo R.raw.gold_member_celebration_confetti_10
    }

    @Test
    fun `given member is PLATINUM when requested for raw animation resource file and celeb moment event then check following requests correctly returning`() {
        //given
        setupUserRewardsMocks(LevelType.PLATINUM_LIFETIME_MEMBER)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI("")
        val platinumMemberAnimRes = viewModel.getRawAnimationFileBasedOnEliteLevel()

        //then
        platinumMemberAnimRes isEqualTo R.raw.platinum_member_celebration_confetti_10
    }

    @Test
    fun `given member is TITANIUM when requested for raw animation resource file and celeb moment event then check following requests correctly returning`() {
        //given
        setupUserRewardsMocks(LevelType.TITANIUM_ACHIEVER_MEMBER)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI("")
        val titaniumMemberAnimRes = viewModel.getRawAnimationFileBasedOnEliteLevel()

        //then
        titaniumMemberAnimRes isEqualTo R.raw.titanium_member_celebration_confetti_10
    }

    @Test
    fun `given member is AMBASSADOR when requested for raw animation resource file and celeb moment event then check following requests correctly returning`() {
        //given
        setupUserRewardsMocks(LevelType.AMBASSADOR_REFERRAL_MEMBER)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI("")
        val ambassadorMemberAnimRes = viewModel.getRawAnimationFileBasedOnEliteLevel()

        //then
        ambassadorMemberAnimRes isEqualTo R.raw.ambassador_member_celebration_confetti_10
    }

    @Test
    fun `given celebrationType is WELCOME_JOIN when member is joining from trips and clicked on Explore Hotels button then check event correctly invoked`() {
        //given
        every { celebrationRepository.getIsNewJoinerFromTrips() } returns true
        setupViewModel()

        //when
        justRun {
            mrtCelebrationAnalytics.trackExploreHotelsClick()
        }
        viewModel.setCelebrationTypeAndUpdateUI(MainViewModel.CelebrationTypes.WELCOME_JOIN.name)
        viewModel.onClickExploreHotels()

        //then
        verify { mrtCelebrationAnalytics.trackExploreHotelsClick() }
        verifyEvent(WelcomeCelebrationEvents.NavigateToBookATrip(false))
    }

    @Test
    fun `given celebrationType is WELCOME_JOIN when member is not joining from trips and clicked on Explore Hotels button then check event correctly invoked`() {
        //given
        every { celebrationRepository.getIsNewJoinerFromTrips() } returns false
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(MainViewModel.CelebrationTypes.WELCOME_JOIN.name)
        viewModel.onClickExploreHotels()
        mrtCelebrationAnalytics.trackExploreHotelsClick()

        //then
        verify { mrtCelebrationAnalytics.trackExploreHotelsClick() }
        verifyEvent(WelcomeCelebrationEvents.NavigateToExploreHotels)
    }

    @Test
    fun `given celebrationType is WELCOME_ELITE_LEVEL when clicked on Explore Hotels button then check event correctly invoked`() {
        //given
        setupUserRewardsMocks(LevelType.SILVER_LIFETIME_MEMBER)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(MainViewModel.CelebrationTypes.WELCOME_ELITE_LEVEL.name)
        viewModel.onClickExploreHotels()
        mrtCelebrationAnalytics.trackAccountDetailsNavigation()

        //then
        verify { mrtCelebrationAnalytics.trackAccountDetailsNavigation() }
        verifyEvent(WelcomeCelebrationEvents.NavigateToBenefits(LevelType.SILVER_LIFETIME_MEMBER))
    }

    private fun setupUserRewardsMocks(currentLevelType: String = LevelType.BASIC_MRD_MEMBER) {
        coEvery { userRepository.rewards.observeUser() } returns flowOf(
                LoadingState.Success(buildUserRewardsModel(currentLevelType))
        )
    }

    private fun setupUserMocks() {
        coEvery { userRepository.rewards.observeUser() } returns flowOf(
                LoadingState.Success(buildUserRewardsModel())
        )
        coEvery { userRepository.userInfo.observeUser() } returns flowOf(
                LoadingState.Success(buildUserInfoModel())
        )
        every {
            mrtContentResolver.getString(
                    R.string.STAY_FOLIO_TEXT_MEMBER_NUMBER
            )
        } returns "Member Number"
    }

    private fun setupFeatureFlagMocks() {
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MGP_SEARCH_LOCATION_REDESIGN
            )
        } returns false
    }

    private fun setupSilverMemberBenefitsMock() {
        every {
            mrtContentResolver.getString(
                    R.string.ENJOY_PRIORITY_LATE_CHECKOUT
            )
        } returns "Enjoy Priority Late Checkout"
        every {
            mrtContentResolver.getString(
                    R.string.EARN_10_MORE_POINTS_ON_STAY
            )
        } returns "Earn 10% Bonus Points on stays"
        every {
            mrtContentResolver.getString(
                    R.string.ENJOY_FREE_WIFI_MEMBER_RATES
            )
        } returns "Enjoy free in-room Wi-Fi & Member Rates"
    }

    private fun setupGoldMemberBenefitsMock() {
        every {
            mrtContentResolver.getString(
                    R.string.YOU_ARE_ELIGIBLE_ENHANCE_ROOM_UPGRADE
            )
        } returns "You’re eligible for Enhanced Room Upgrade"
        every {
            mrtContentResolver.getString(
                    R.string.EARN_25PC_MORE_POINTS_ON_STAY
            )
        } returns "Earn 25% Bonus Points on stays"
        every {
            mrtContentResolver.getString(
                    R.string.YOU_GET_2PM_LATE_CHECKOUT_IF_AVAILABLE
            )
        } returns "You get a 2 PM Late Checkout based on availability"
    }

    private fun setupPlatinumMemberBenefitsMock() {
        every {
            mrtContentResolver.getString(
                    R.string.YOU_ARE_ELIGIBLE_FOR_ENHANCED_ROOM_UPGRADE_INC_SUITES
            )
        } returns "You’re eligible for Enhanced Room Upgrade, including select suites"
        every {
            mrtContentResolver.getString(
                    R.string.EARN_50PC_MORE_POINTS_ON_STAY
            )
        } returns "Earn 50% Bonus Points on stays"
        every {
            mrtContentResolver.getString(
                    R.string.CHOOSE_YOUR_WELCOME_GIFT_AT_CHECKIN
            )
        } returns "Choose your Elite Welcome Gift at check-in"
    }

    private fun setupTitaniumMemberBenefitsMock() {
        every {
            mrtContentResolver.getString(
                    R.string.YOU_ARE_ELIGIBLE_FOR_ENHANCED_ROOM_UPGRADE_INC_SUITES
            )
        } returns "You’re eligible for Enhanced Room Upgrade, including select suites"
        every {
            mrtContentResolver.getString(
                    R.string.EARN_75PC_MORE_POINTS_ON_STAY
            )
        } returns "Earn 75% Bonus Points on stays"
        every {
            mrtContentResolver.getString(
                    R.string.CHOOSE_YOUR_WELCOME_GIFT_AT_CHECKIN
            )
        } returns "Choose your Elite Welcome Gift at check-in"
    }

    private fun setupAmbassadorMemberBenefitsMock() {
        every {
            mrtContentResolver.getString(
                    R.string.EARN_75PC_MORE_POINTS_ON_STAY
            )
        } returns "Earn 75% Bonus Points on stays"
        every {
            mrtContentResolver.getString(
                    R.string.AMBASSADOR_SERVICE_WITH_PERSONAL_AMBASSADOR
            )
        } returns "Ambassador Service with personal Ambassador"
        every {
            mrtContentResolver.getString(
                    R.string.AMBASSADOR_SERVICES_FLEXIBLE_CHECK_IN_CHECK_OUT
            )
        } returns "Flexible check-in and checkout with Your24™"
    }

    private fun setupCelebrationTypeBodyMocks(
            celebrationType: String,
            memberLevel: RewardLevelTypes.RewardsLevels = RewardLevelTypes.RewardsLevels.BASIC
    ) {
        when (celebrationType) {
            MainViewModel.CelebrationTypes.WELCOME_JOIN.name -> {
                every {
                    mrtContentResolver.getString(
                            R.string.CELEBRATORY_MOMENT_WELCOME_PART_ONE_BODY
                    )
                } returns "This is your member card. Access it anytime from the Account tab."
                every {
                    mrtContentResolver.getString(
                            R.string.CELEBRATORY_MOMENT_WELCOME_PART_TWO_BODY
                    )
                } returns "Book today and enjoy all the benefits of being a Marriott Bonvoy Member. Start earning and redeem your points for free nights, events, concerts and more."
            }

            else -> {
                when (memberLevel) {
                    RewardLevelTypes.RewardsLevels.AMBASSADOR -> {
                        every {
                            mrtContentResolver.getString(
                                    R.string.CELEBRATORY_MOMENT_RENEWING_TOP_LEVEL_BODY,
                                    "currentLevelTypeDescription"
                            )
                        } returns "Congrats! Enjoy another year of currentLevelTypeDescription benefits."
                    }

                    else -> {
                        every {
                            mrtContentResolver.getString(
                                    R.string.CELEBRATORY_MOMENT_RENEWING_BODY,
                                    any(),
                                    any()
                            )
                        } returns "Congrats! Enjoy another year of currentLevelTypeDescription benefits. Next up, nextTypeLevelDescription."
                    }
                }
            }
        }
    }

    private fun setupCelebrationTypeHeaderMocks(celebrationType: String) {
        when (celebrationType) {
            MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name -> {
                every {
                    String.format(
                            mrtContentResolver.getString(
                                    R.string.CELEBRATORY_MOMENT_RENEWING_SUBHEADER
                            ),
                                "currentLevelDescription"
                    )
                } returns "You've Renewed \ncurrentLevelDescription!"
            }

            else -> {
                every {
                    String.format(
                            mrtContentResolver.getString(
                                    R.string.CELEBRATORY_MOMENT_WELCOME_PART_ONE_SUBHEADER
                            ),
                                "currentLevelDescription"
                    )
                } returns "Welcome to currentLevelDescription!"
            }

        }
    }

    private fun buildUserInfoModel() = DataDefaults.defaultData<UserInfoModel>().copy(
            customerId = "customerId",
            givenName = "Amit",
            lastName = "Roy",
            localizedGivenName = "Amit",
            localizedLastName = "Roy"
    )

    private fun buildUserRewardsModel(
            currentLevelType: String = LevelType.BASIC_MRD_MEMBER
    ) = DataDefaults.defaultData<UserRewardsModel>().copy(
            altCustomerId = "customerId",
            currentLevelType = currentLevelType,
            rewardsNumber = "12345678",
            currentLevelTypeDescription = "currentLevelTypeDescription",
            nextLevelTypeDescription = "nextLevelTypeDescription"
    )
}
