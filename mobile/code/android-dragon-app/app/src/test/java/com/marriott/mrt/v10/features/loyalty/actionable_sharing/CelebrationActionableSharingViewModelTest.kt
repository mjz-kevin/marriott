package com.marriott.mrt.v10.features.loyalty.actionable_sharing

import android.content.Context
import android.graphics.Bitmap
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isNotEqualTo
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.DiskCacheUtils
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.LevelType
import com.marriott.mrt.v10.features.common.main.MainViewModel
import com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model.ActionableShareAnalytics
import com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model.CelebrationActionableSharingEvents
import com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model.CelebrationActionableSharingState
import com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model.CelebrationActionableSharingViewModel
import com.marriott.mrt.v10.utils.FakeModels
import io.branch.indexing.BranchUniversalObject
import io.branch.referral.Branch
import io.branch.referral.util.LinkProperties
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.mockkObject
import io.mockk.runs
import io.mockk.slot
import io.mockk.unmockkConstructor
import io.mockk.unmockkObject
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Test

class CelebrationActionableSharingViewModelTest :
    MarriottBaseViewModelTest<CelebrationActionableSharingState, CelebrationActionableSharingEvents, CelebrationActionableSharingViewModel>() {
    private val applicationContext: Context = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)
    private val diskCacheUtils: DiskCacheUtils = mockk(relaxed = true)
    private val actionableShareAnalytics: ActionableShareAnalytics = mockk(relaxed = true)
    private val bitmap: Bitmap = mockk(relaxed = true)

    override fun viewModelProvider(): CelebrationActionableSharingViewModel =
            CelebrationActionableSharingViewModel(
                userRepository,
                mrtContentResolver,
                diskCacheUtils,
                    actionableShareAnalytics
            )

    override fun setup() {
        super.setup()
        mockkObject(RewardLevelTypes)
        mockkObject(LevelType)
        mockkConstructor(BranchUniversalObject::class)
        MainApplication.instance = mockk(relaxed = true)
        setupUserMocks()
    }

    override fun tearDown() {
        super.tearDown()
        unmockkObject(RewardLevelTypes)
        unmockkObject(LevelType)
        unmockkConstructor(BranchUniversalObject::class)
    }

    @Test
    fun `given viewModel is initialized when building initial state then check initial state build correctly`() {
        //given
        setupViewModel()

        //when
        val celebrationActionableSharingState = viewModel.buildInitialState()

        //then
        celebrationActionableSharingState.bodyTitle isEqualTo null
        celebrationActionableSharingState.subHeader isEqualTo null
        celebrationActionableSharingState.subTitle isEqualTo null
        celebrationActionableSharingState.cardBackground isEqualTo R.drawable.ic_card_basic_celebration_10
        celebrationActionableSharingState.imageBackground isEqualTo R.drawable.ic_ico_elitestatus_10
        celebrationActionableSharingState.imageBackgroundColor isEqualTo R.color.base_20
        celebrationActionableSharingState.chooserTitle isEqualTo null
        celebrationActionableSharingState.intentType isEqualTo ""
        celebrationActionableSharingState.subject isEqualTo null
        celebrationActionableSharingState.text isEqualTo null
    }

    @Test
    fun `given member is BASIC_MRD_MEMBER when celebrationType is WELCOME_JOIN then check state correctly updated`() {
        //given
        setupUserMocks(LevelType.BASIC_MRD_MEMBER)
        setCelebrationTypeMock(MainViewModel.CelebrationTypes.WELCOME_JOIN.name)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(MainViewModel.CelebrationTypes.WELCOME_JOIN.name)

        //then
        currentState.cardBackground isEqualTo R.drawable.ic_card_basic_celebration_10
        currentState.bodyTitle isEqualTo "Feel free to brag a little! Invite others to explore with you."
        currentState.subHeader isEqualTo "I've joined Marriott Bonvoy"
        currentState.subTitle isEqualTo "Exploring everywhere with exclusive offers at the world's largest travel company."
        currentState.imageBackground isEqualTo R.drawable.ic_ico_elitestatus_10
        currentState.imageBackgroundColor isEqualTo R.color.icon_default_dark
    }

    @Test
    fun `given member is BASIC_MGD_MEMBER when celebrationType is WELCOME_JOIN then check state correctly updated`() {
        //given
        setupUserMocks(LevelType.BASIC_MGD_MEMBER)
        setCelebrationTypeMock(MainViewModel.CelebrationTypes.WELCOME_JOIN.name)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(MainViewModel.CelebrationTypes.WELCOME_JOIN.name)

        //then
        currentState.cardBackground isEqualTo R.drawable.ic_card_basic_celebration_10
        currentState.bodyTitle isEqualTo "Feel free to brag a little! Invite others to explore with you."
        currentState.subHeader isEqualTo "I've joined Marriott Bonvoy"
        currentState.subTitle isEqualTo "Exploring everywhere with exclusive offers at the world's largest travel company."
        currentState.imageBackground isEqualTo R.drawable.ic_ico_elitestatus_10
        currentState.imageBackgroundColor isEqualTo R.color.icon_default_dark
    }

    @Test
    fun `given member is SILVER_LIFETIME_MEMBER when celebrationType is WELCOME_JOIN then check state correctly updated`() {
        //given
        setupUserMocks(LevelType.SILVER_LIFETIME_MEMBER)
        setCelebrationTypeMock(MainViewModel.CelebrationTypes.WELCOME_JOIN.name)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(MainViewModel.CelebrationTypes.WELCOME_JOIN.name)

        //then
        currentState.cardBackground isEqualTo R.drawable.ic_card_silver_celebration_10
        currentState.bodyTitle isEqualTo "Feel free to brag a little! Invite others to explore with you."
        currentState.subHeader isEqualTo "I've joined Marriott Bonvoy"
        currentState.subTitle isEqualTo "Exploring everywhere with exclusive offers at the world's largest travel company."
        currentState.imageBackground isEqualTo R.drawable.ic_ico_elitestatus_10
        currentState.imageBackgroundColor isEqualTo R.color.icon_default_dark
    }

    @Test
    fun `given member is GOLD_LIFETIME_MEMBER when celebrationType is WELCOME_JOIN then check state correctly updated`() {
        //given
        setupUserMocks(LevelType.GOLD_LIFETIME_MEMBER)
        setCelebrationTypeMock(MainViewModel.CelebrationTypes.WELCOME_JOIN.name)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(MainViewModel.CelebrationTypes.WELCOME_JOIN.name)

        //then
        currentState.cardBackground isEqualTo R.drawable.ic_card_gold_celebration_10
        currentState.bodyTitle isEqualTo "Feel free to brag a little! Invite others to explore with you."
        currentState.subHeader isEqualTo "I've joined Marriott Bonvoy"
        currentState.subTitle isEqualTo "Exploring everywhere with exclusive offers at the world's largest travel company."
        currentState.imageBackground isEqualTo R.drawable.ic_ico_elitestatus_10
        currentState.imageBackgroundColor isEqualTo R.color.icon_default_dark
    }

    @Test
    fun `given member is PLATINUM_LIFETIME_MEMBER when celebrationType is WELCOME_JOIN then check state correctly updated`() {
        //given
        setupUserMocks(LevelType.PLATINUM_LIFETIME_MEMBER)
        setCelebrationTypeMock(MainViewModel.CelebrationTypes.WELCOME_JOIN.name)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(MainViewModel.CelebrationTypes.WELCOME_JOIN.name)

        //then
        currentState.cardBackground isEqualTo R.drawable.ic_card_platinum_celebration_10
        currentState.bodyTitle isEqualTo "Feel free to brag a little! Invite others to explore with you."
        currentState.subHeader isEqualTo "I've joined Marriott Bonvoy"
        currentState.subTitle isEqualTo "Exploring everywhere with exclusive offers at the world's largest travel company."
        currentState.imageBackground isEqualTo R.drawable.ic_ico_elitestatus_10
        currentState.imageBackgroundColor isEqualTo R.color.icon_default_dark
    }

    @Test
    fun `given member is TITANIUM_ACHIEVER_MEMBER when celebrationType is WELCOME_JOIN then check state correctly updated`() {
        //given
        setupUserMocks(LevelType.TITANIUM_ACHIEVER_MEMBER)
        setCelebrationTypeMock(MainViewModel.CelebrationTypes.WELCOME_JOIN.name)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(MainViewModel.CelebrationTypes.WELCOME_JOIN.name)

        //then
        currentState.cardBackground isEqualTo R.drawable.ic_card_titanium_celebration_10
        currentState.bodyTitle isEqualTo "Feel free to brag a little! Invite others to explore with you."
        currentState.subHeader isEqualTo "I've joined Marriott Bonvoy"
        currentState.subTitle isEqualTo "Exploring everywhere with exclusive offers at the world's largest travel company."
        currentState.imageBackground isEqualTo R.drawable.ic_ico_elitestatus_10
        currentState.imageBackgroundColor isEqualTo R.color.icon_default_dark
    }

    @Test
    fun `given member is AMBASSADOR_ACHIEVER_MEMBER when celebrationType is WELCOME_JOIN then check state correctly updated`() {
        //given
        setupUserMocks(LevelType.AMBASSADOR_ACHIEVER_MEMBER)
        setCelebrationTypeMock(MainViewModel.CelebrationTypes.WELCOME_JOIN.name)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(MainViewModel.CelebrationTypes.WELCOME_JOIN.name)

        //then
        currentState.cardBackground isEqualTo R.drawable.ic_card_ambassador_celebration_10
        currentState.bodyTitle isEqualTo "Feel free to brag a little! Invite others to explore with you."
        currentState.subHeader isEqualTo "I've joined Marriott Bonvoy"
        currentState.subTitle isEqualTo "Exploring everywhere with exclusive offers at the world's largest travel company."
        currentState.imageBackground isEqualTo R.drawable.ic_ico_elitestatus_10
        currentState.imageBackgroundColor isEqualTo R.color.icon_default_dark
    }

    @Test
    fun `given member is BASIC_MGD_MEMBER when celebrationType is WELCOME_ELITE_LEVEL then check state correctly updated`() {
        //given
        setupUserMocks(LevelType.BASIC_MGD_MEMBER)
        setCelebrationTypeMock(MainViewModel.CelebrationTypes.WELCOME_ELITE_LEVEL.name)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(
                MainViewModel.CelebrationTypes.WELCOME_ELITE_LEVEL.name
        )

        //then
        currentState.cardBackground isEqualTo R.drawable.ic_card_basic_celebration_10
        currentState.bodyTitle isEqualTo "Feel free to brag a little! Let others know you achieved currentLevelDescription status."
        currentState.subHeader isEqualTo "I've achieved currentLevelDescription"
        currentState.subTitle isEqualTo "Loyalty pays off! I've achieved currentLevelDescription status with Marriott Bonvoy."
        currentState.imageBackground isEqualTo R.drawable.ic_ico_elitestatus_10
        currentState.imageBackgroundColor isEqualTo R.color.icon_basic_light
    }

    @Test
    fun `given member is SILVER_LIFETIME_MEMBER when celebrationType is WELCOME_ELITE_LEVEL then check state correctly updated`() {
        //given
        setupUserMocks(LevelType.SILVER_LIFETIME_MEMBER)
        setCelebrationTypeMock(MainViewModel.CelebrationTypes.WELCOME_ELITE_LEVEL.name)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(
                MainViewModel.CelebrationTypes.WELCOME_ELITE_LEVEL.name
        )

        //then
        currentState.cardBackground isEqualTo R.drawable.ic_card_silver_celebration_10
        currentState.bodyTitle isEqualTo "Feel free to brag a little! Let others know you achieved currentLevelDescription status."
        currentState.subHeader isEqualTo "I've achieved currentLevelDescription"
        currentState.subTitle isEqualTo "Loyalty pays off! I've achieved currentLevelDescription status with Marriott Bonvoy."
        currentState.imageBackground isEqualTo R.drawable.ic_ico_elitestatus_10
        currentState.imageBackgroundColor isEqualTo R.color.icon_silver_light
    }

    @Test
    fun `given member is GOLD_LIFETIME_MEMBER when celebrationType is WELCOME_ELITE_LEVEL then check state correctly updated`() {
        //given
        setupUserMocks(LevelType.GOLD_LIFETIME_MEMBER)
        setCelebrationTypeMock(MainViewModel.CelebrationTypes.WELCOME_ELITE_LEVEL.name)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(
                MainViewModel.CelebrationTypes.WELCOME_ELITE_LEVEL.name
        )

        //then
        currentState.cardBackground isEqualTo R.drawable.ic_card_gold_celebration_10
        currentState.bodyTitle isEqualTo "Feel free to brag a little! Let others know you achieved currentLevelDescription status."
        currentState.subHeader isEqualTo "I've achieved currentLevelDescription"
        currentState.subTitle isEqualTo "Loyalty pays off! I've achieved currentLevelDescription status with Marriott Bonvoy."
        currentState.imageBackground isEqualTo R.drawable.ic_ico_elitestatus_10
        currentState.imageBackgroundColor isEqualTo R.color.icon_gold_light
    }

    @Test
    fun `given member is PLATINUM_LIFETIME_MEMBER when celebrationType is WELCOME_ELITE_LEVEL then check state correctly updated`() {
        //given
        setupUserMocks(LevelType.PLATINUM_LIFETIME_MEMBER)
        setCelebrationTypeMock(MainViewModel.CelebrationTypes.WELCOME_ELITE_LEVEL.name)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(
                MainViewModel.CelebrationTypes.WELCOME_ELITE_LEVEL.name
        )

        //then
        currentState.cardBackground isEqualTo R.drawable.ic_card_platinum_celebration_10
        currentState.bodyTitle isEqualTo "Feel free to brag a little! Let others know you achieved currentLevelDescription status."
        currentState.subHeader isEqualTo "I've achieved currentLevelDescription"
        currentState.subTitle isEqualTo "Loyalty pays off! I've achieved currentLevelDescription status with Marriott Bonvoy."
        currentState.imageBackground isEqualTo R.drawable.ic_ico_elitestatus_10
        currentState.imageBackgroundColor isEqualTo R.color.icon_platinum_light
    }

    @Test
    fun `given member is TITANIUM_ACHIEVER_MEMBER when celebrationType is WELCOME_ELITE_LEVEL then check state correctly updated`() {
        //given
        setupUserMocks(LevelType.TITANIUM_ACHIEVER_MEMBER)
        setCelebrationTypeMock(MainViewModel.CelebrationTypes.WELCOME_ELITE_LEVEL.name)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(
                MainViewModel.CelebrationTypes.WELCOME_ELITE_LEVEL.name
        )

        //then
        currentState.cardBackground isEqualTo R.drawable.ic_card_titanium_celebration_10
        currentState.bodyTitle isEqualTo "Feel free to brag a little! Let others know you achieved currentLevelDescription status."
        currentState.subHeader isEqualTo "I've achieved currentLevelDescription"
        currentState.subTitle isEqualTo "Loyalty pays off! I've achieved currentLevelDescription status with Marriott Bonvoy."
        currentState.imageBackground isEqualTo R.drawable.ic_ico_elitestatus_10
        currentState.imageBackgroundColor isEqualTo R.color.icon_titanium_light
    }

    @Test
    fun `given member is AMBASSADOR_ACHIEVER_MEMBER when celebrationType is WELCOME_ELITE_LEVEL then check state correctly updated`() {
        //given
        setupUserMocks(LevelType.AMBASSADOR_ACHIEVER_MEMBER)
        setCelebrationTypeMock(MainViewModel.CelebrationTypes.WELCOME_ELITE_LEVEL.name)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(
                MainViewModel.CelebrationTypes.WELCOME_ELITE_LEVEL.name
        )

        //then
        currentState.cardBackground isEqualTo R.drawable.ic_card_ambassador_celebration_10
        currentState.bodyTitle isEqualTo "Feel free to brag a little! Let others know you achieved currentLevelDescription status."
        currentState.subHeader isEqualTo "I've achieved currentLevelDescription"
        currentState.subTitle isEqualTo "Loyalty pays off! I've achieved currentLevelDescription status with Marriott Bonvoy."
        currentState.imageBackground isEqualTo R.drawable.ic_ico_elitestatus_10
        currentState.imageBackgroundColor isEqualTo R.color.icon_ambassador_light
    }

    @Test
    fun `given member is BASIC_MRD_MEMBER when celebrationType is WELCOME_RENEWED_LEVEL then check state correctly updated`() {
        //given
        setupUserMocks(LevelType.BASIC_MRD_MEMBER)
        setCelebrationTypeMock(MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(
                MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name
        )

        //then
        currentState.cardBackground isEqualTo R.drawable.ic_card_basic_celebration_10
        currentState.bodyTitle isEqualTo "Feel free to brag a little! Let others know you renewed currentLevelDescription status."
        currentState.subHeader isEqualTo "I've renewed currentLevelDescription"
        currentState.subTitle isEqualTo "Here to stay! I've renewed currentLevelDescription status with Marriott Bonvoy."
        currentState.imageBackground isEqualTo R.drawable.ic_suite_night_awards_10
        currentState.imageBackgroundColor isEqualTo R.color.icon_basic_light
    }

    @Test
    fun `given member is SILVER_LIFETIME_MEMBER when celebrationType is WELCOME_RENEWED_LEVEL then check state correctly updated`() {
        //given
        setupUserMocks(LevelType.SILVER_LIFETIME_MEMBER)
        setCelebrationTypeMock(MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(
                MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name
        )

        //then
        currentState.cardBackground isEqualTo R.drawable.ic_card_silver_celebration_10
        currentState.bodyTitle isEqualTo "Feel free to brag a little! Let others know you renewed currentLevelDescription status."
        currentState.subHeader isEqualTo "I've renewed currentLevelDescription"
        currentState.subTitle isEqualTo "Here to stay! I've renewed currentLevelDescription status with Marriott Bonvoy."
        currentState.imageBackground isEqualTo R.drawable.ic_suite_night_awards_10
        currentState.imageBackgroundColor isEqualTo R.color.icon_silver_light
    }

    @Test
    fun `given member is GOLD_LIFETIME_MEMBER when celebrationType is WELCOME_RENEWED_LEVEL then check state correctly updated`() {
        //given
        setupUserMocks(LevelType.GOLD_LIFETIME_MEMBER)
        setCelebrationTypeMock(MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(
                MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name
        )

        //then
        currentState.cardBackground isEqualTo R.drawable.ic_card_gold_celebration_10
        currentState.bodyTitle isEqualTo "Feel free to brag a little! Let others know you renewed currentLevelDescription status."
        currentState.subHeader isEqualTo "I've renewed currentLevelDescription"
        currentState.subTitle isEqualTo "Here to stay! I've renewed currentLevelDescription status with Marriott Bonvoy."
        currentState.imageBackground isEqualTo R.drawable.ic_suite_night_awards_10
        currentState.imageBackgroundColor isEqualTo R.color.icon_gold_light
    }

    @Test
    fun `given member is PLATINUM_LIFETIME_MEMBER when celebrationType is WELCOME_RENEWED_LEVEL then check state correctly updated`() {
        //given
        setupUserMocks(LevelType.PLATINUM_LIFETIME_MEMBER)
        setCelebrationTypeMock(MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(
                MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name
        )

        //then
        currentState.cardBackground isEqualTo R.drawable.ic_card_platinum_celebration_10
        currentState.bodyTitle isEqualTo "Feel free to brag a little! Let others know you renewed currentLevelDescription status."
        currentState.subHeader isEqualTo "I've renewed currentLevelDescription"
        currentState.subTitle isEqualTo "Here to stay! I've renewed currentLevelDescription status with Marriott Bonvoy."
        currentState.imageBackground isEqualTo R.drawable.ic_suite_night_awards_10
        currentState.imageBackgroundColor isEqualTo R.color.icon_platinum_light
    }

    @Test
    fun `given member is TITANIUM_ACHIEVER_MEMBER when celebrationType is WELCOME_RENEWED_LEVEL then check state correctly updated`() {
        //given
        setupUserMocks(LevelType.TITANIUM_ACHIEVER_MEMBER)
        setCelebrationTypeMock(MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(
                MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name
        )

        //then
        currentState.cardBackground isEqualTo R.drawable.ic_card_titanium_celebration_10
        currentState.bodyTitle isEqualTo "Feel free to brag a little! Let others know you renewed currentLevelDescription status."
        currentState.subHeader isEqualTo "I've renewed currentLevelDescription"
        currentState.subTitle isEqualTo "Here to stay! I've renewed currentLevelDescription status with Marriott Bonvoy."
        currentState.imageBackground isEqualTo R.drawable.ic_suite_night_awards_10
        currentState.imageBackgroundColor isEqualTo R.color.icon_titanium_light
    }

    @Test
    fun `given member is AMBASSADOR_ACHIEVER_MEMBER when celebrationType is WELCOME_RENEWED_LEVEL then check state correctly updated`() {
        //given
        setupUserMocks(LevelType.AMBASSADOR_ACHIEVER_MEMBER)
        setCelebrationTypeMock(MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(
                MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name
        )

        //then
        currentState.cardBackground isEqualTo R.drawable.ic_card_ambassador_celebration_10
        currentState.bodyTitle isEqualTo "Feel free to brag a little! Let others know you renewed currentLevelDescription status."
        currentState.subHeader isEqualTo "I've renewed currentLevelDescription"
        currentState.subTitle isEqualTo "Here to stay! I've renewed currentLevelDescription status with Marriott Bonvoy."
        currentState.imageBackground isEqualTo R.drawable.ic_suite_night_awards_10
        currentState.imageBackgroundColor isEqualTo R.color.icon_ambassador_light
    }

    @Test
    fun `given member is BASIC_MGD_MEMBER when celebrationType is LIFETIME_ACHIEVEMENT_CELEBRATION then check state correctly updated`() {
        //given
        setupUserMocks(LevelType.BASIC_MGD_MEMBER)
        setCelebrationTypeMock(MainViewModel.CelebrationTypes.LIFETIME_ACHIEVEMENT_CELEBRATION.name)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(
                MainViewModel.CelebrationTypes.LIFETIME_ACHIEVEMENT_CELEBRATION.name
        )

        //then
        currentState.cardBackground isEqualTo R.drawable.ic_card_basic_celebration_10
        currentState.bodyTitle isEqualTo "Feel free to brag a little! Let others know you achieved currentLevelDescription status."
        currentState.subHeader isEqualTo "I've achieved currentLevelDescription"
        currentState.subTitle isEqualTo "Loyalty pays off! I've achieved currentLevelDescription status with Marriott Bonvoy."
        currentState.imageBackground isEqualTo R.drawable.ic_lifetime_10
        currentState.imageBackgroundColor isEqualTo R.color.icon_basic_light
    }

    @Test
    fun `given member is SILVER_LIFETIME_MEMBER when celebrationType is LIFETIME_ACHIEVEMENT_CELEBRATION then check state correctly updated`() {
        //given
        setupUserMocks(LevelType.SILVER_LIFETIME_MEMBER)
        setCelebrationTypeMock(MainViewModel.CelebrationTypes.LIFETIME_ACHIEVEMENT_CELEBRATION.name)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(
                MainViewModel.CelebrationTypes.LIFETIME_ACHIEVEMENT_CELEBRATION.name
        )

        //then
        currentState.cardBackground isEqualTo R.drawable.ic_card_silver_celebration_10
        currentState.bodyTitle isEqualTo "Feel free to brag a little! Let others know you achieved currentLevelDescription status."
        currentState.subHeader isEqualTo "I've achieved currentLevelDescription"
        currentState.subTitle isEqualTo "Loyalty pays off! I've achieved currentLevelDescription status with Marriott Bonvoy."
        currentState.imageBackground isEqualTo R.drawable.ic_lifetime_10
        currentState.imageBackgroundColor isEqualTo R.color.icon_silver_light
    }

    @Test
    fun `given member is GOLD_LIFETIME_MEMBER when celebrationType is LIFETIME_ACHIEVEMENT_CELEBRATION then check state correctly updated`() {
        //given
        setupUserMocks(LevelType.GOLD_LIFETIME_MEMBER)
        setCelebrationTypeMock(MainViewModel.CelebrationTypes.LIFETIME_ACHIEVEMENT_CELEBRATION.name)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(
                MainViewModel.CelebrationTypes.LIFETIME_ACHIEVEMENT_CELEBRATION.name
        )

        //then
        currentState.cardBackground isEqualTo R.drawable.ic_card_gold_celebration_10
        currentState.bodyTitle isEqualTo "Feel free to brag a little! Let others know you achieved currentLevelDescription status."
        currentState.subHeader isEqualTo "I've achieved currentLevelDescription"
        currentState.subTitle isEqualTo "Loyalty pays off! I've achieved currentLevelDescription status with Marriott Bonvoy."
        currentState.imageBackground isEqualTo R.drawable.ic_lifetime_10
        currentState.imageBackgroundColor isEqualTo R.color.icon_gold_light
    }

    @Test
    fun `given member is PLATINUM_LIFETIME_MEMBER when celebrationType is LIFETIME_ACHIEVEMENT_CELEBRATION then check state correctly updated`() {
        //given
        setupUserMocks(LevelType.PLATINUM_LIFETIME_MEMBER)
        setCelebrationTypeMock(MainViewModel.CelebrationTypes.LIFETIME_ACHIEVEMENT_CELEBRATION.name)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(
                MainViewModel.CelebrationTypes.LIFETIME_ACHIEVEMENT_CELEBRATION.name
        )

        //then
        currentState.cardBackground isEqualTo R.drawable.ic_card_platinum_celebration_10
        currentState.bodyTitle isEqualTo "Feel free to brag a little! Let others know you achieved currentLevelDescription status."
        currentState.subHeader isEqualTo "I've achieved currentLevelDescription"
        currentState.subTitle isEqualTo "Loyalty pays off! I've achieved currentLevelDescription status with Marriott Bonvoy."
        currentState.imageBackground isEqualTo R.drawable.ic_lifetime_10
        currentState.imageBackgroundColor isEqualTo R.color.icon_platinum_light
    }

    @Test
    fun `given member is TITANIUM_REFERRAL_MEMBER when celebrationType is LIFETIME_ACHIEVEMENT_CELEBRATION then check state correctly updated`() {
        //given
        setupUserMocks(LevelType.TITANIUM_REFERRAL_MEMBER)
        setCelebrationTypeMock(MainViewModel.CelebrationTypes.LIFETIME_ACHIEVEMENT_CELEBRATION.name)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(
                MainViewModel.CelebrationTypes.LIFETIME_ACHIEVEMENT_CELEBRATION.name
        )

        //then
        currentState.cardBackground isEqualTo R.drawable.ic_card_titanium_celebration_10
        currentState.bodyTitle isEqualTo "Feel free to brag a little! Let others know you achieved currentLevelDescription status."
        currentState.subHeader isEqualTo "I've achieved currentLevelDescription"
        currentState.subTitle isEqualTo "Loyalty pays off! I've achieved currentLevelDescription status with Marriott Bonvoy."
        currentState.imageBackground isEqualTo R.drawable.ic_lifetime_10
        currentState.imageBackgroundColor isEqualTo R.color.icon_titanium_light
    }

    @Test
    fun `given member is TITANIUM_LIFETIME_ELITE_MEMBER when celebrationType is LIFETIME_ACHIEVEMENT_CELEBRATION then check state correctly updated`() {
        //given
        setupUserMocks(LevelType.TITANIUM_LIFETIME_ELITE_MEMBER)
        setCelebrationTypeMock(MainViewModel.CelebrationTypes.LIFETIME_ACHIEVEMENT_CELEBRATION.name)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(
                MainViewModel.CelebrationTypes.LIFETIME_ACHIEVEMENT_CELEBRATION.name
        )

        //then
        currentState.cardBackground isEqualTo R.drawable.ic_card_titanium_celebration_10
        currentState.bodyTitle isEqualTo "Feel free to brag a little! Let others know you achieved currentLevelDescription status."
        currentState.subHeader isEqualTo "I've achieved currentLevelDescription"
        currentState.subTitle isEqualTo "Loyalty pays off! I've achieved currentLevelDescription status with Marriott Bonvoy."
        currentState.imageBackground isEqualTo R.drawable.ic_lifetime_10
        currentState.imageBackgroundColor isEqualTo R.color.icon_ambassador_light
    }

    @Test
    fun `given member is AMBASSADOR_ACHIEVER_MEMBER when celebrationType is LIFETIME_ACHIEVEMENT_CELEBRATION then check state correctly updated`() {
        //given
        setupUserMocks(LevelType.AMBASSADOR_ACHIEVER_MEMBER)
        setCelebrationTypeMock(MainViewModel.CelebrationTypes.LIFETIME_ACHIEVEMENT_CELEBRATION.name)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI(
                MainViewModel.CelebrationTypes.LIFETIME_ACHIEVEMENT_CELEBRATION.name
        )

        //then
        currentState.cardBackground isEqualTo R.drawable.ic_card_ambassador_celebration_10
        currentState.bodyTitle isEqualTo "Feel free to brag a little! Let others know you achieved currentLevelDescription status."
        currentState.subHeader isEqualTo "I've achieved currentLevelDescription"
        currentState.subTitle isEqualTo "Loyalty pays off! I've achieved currentLevelDescription status with Marriott Bonvoy."
        currentState.imageBackground isEqualTo R.drawable.ic_lifetime_10
        currentState.imageBackgroundColor isEqualTo R.color.icon_ambassador_light
    }

    @Test
    fun `given viewmodel initialized when clicked on close button then verify the event correctly invoked`() {
        //given
        setupViewModel()

        //when
        viewModel.onCloseClicked()

        //then
        verifyEvents(CelebrationActionableSharingEvents.NavigateCloseEvent)
    }

    @Test
    fun `given viewmodel initialized when clicked on share button then verify the event and state correctly updated`() {
        every {
            mrtContentResolver.getString(R.string.SHARE_ACHIEVEMENTS_TITLE)
        } returns "Share The Excitement"

        every {
            mrtContentResolver.getString(R.string.SHARE_ACHIEVEMENTS_SHARECARD_TEXT)
        } returns "Check out my Marriott Bonvoy achievements!"

        every { actionableShareAnalytics.pageName() } returns null

        val capturedCallback = slot<Branch.BranchLinkCreateListener>()
        every {
            anyConstructed<BranchUniversalObject>().generateShortUrl(any<Context>(), any<LinkProperties>(), capture(capturedCallback))
        } just runs

        //given
        setupViewModel()

        //when
        viewModel.onShareClicked(bitmap)
        capturedCallback.captured.onLinkCreate("CelebrationActionableSharingURL", null)
        actionableShareAnalytics.trackActionOpenShare(pageName = "pageName")

        //then
        currentState.chooserTitle isEqualTo "Share The Excitement"
        currentState.intentType isEqualTo "image/*"
        currentState.subject isEqualTo "Check out my Marriott Bonvoy achievements!"
        currentState.text isEqualTo "\nCelebrationActionableSharingURL"

        verify {
            actionableShareAnalytics.trackActionOpenShare(pageName = "pageName")
        }
        verifyEvents(
                CelebrationActionableSharingEvents.ShareEvent(
                        pageName = "Account|Share Achievements",
                        description = "",
                        bitmap = bitmap
                )
        )
    }

    @Test
    fun `given bitmap image when the Bitmap URI requested then check the URI correctly returning`() {
        //given
        setupViewModel()

        //when
        val uri = viewModel.getBitmapUri(bitmap)

        //then
        uri isNotEqualTo null
    }

    private fun setupUserMocks(currentLevelType: String = LevelType.BASIC_MRD_MEMBER) {
        coEvery {
            userRepository.rewards.observeUser()
        } returns flowOf(LoadingState.Success(buildUserRewardsModel(currentLevelType)))

        coEvery {
            userRepository.userInfo.observeUser()
        } returns flowOf(LoadingState.Success(buildUserInfoModel()))

        every {
            mrtContentResolver.getString(
                    R.string.SHARE_ACHIEVEMENTS_BIRTHDAY_SUBHEADER,
                    buildUserInfoModel().givenName
            )
        } returns "Happy Birthday,\nAmit"
    }

    private fun setCelebrationTypeMock(celebrationType: String) {
        when (celebrationType) {
            MainViewModel.CelebrationTypes.WELCOME_JOIN.name -> {
                setWelcomeJoinMockData()
            }

            MainViewModel.CelebrationTypes.WELCOME_ELITE_LEVEL.name -> {
                setWelcomeEliteLevelMockData()
            }

            MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name -> {
                setWelcomeRenewalLevelMockData()
            }

            MainViewModel.CelebrationTypes.LIFETIME_ACHIEVEMENT_CELEBRATION.name -> {
                setLifetimeAchievementCelebrationMockData()
            }
        }
    }

    private fun setWelcomeJoinMockData() {
        every {
            mrtContentResolver.getString(
                    R.string.SHARE_ACHIEVEMENTS_CELEBRATORY_MOMENT_WELCOME_BODY_TITLE
            )
        } returns "Feel free to brag a little! Invite others to explore with you."
        every {
            mrtContentResolver.getString(
                    R.string.CELEBRATORY_MOMENT_JOINED_SUBHEADER
            )
        } returns "I've joined Marriott Bonvoy"
        every {
            mrtContentResolver.getString(
                    R.string.SHARE_ACHIEVEMENTS_CELEBRATORY_MOMENT_WELCOME_SUBTITLE
            )
        } returns "Exploring everywhere with exclusive offers at the world's largest travel company."
    }

    private fun setWelcomeEliteLevelMockData() {
        every {
            mrtContentResolver.getString(
                    R.string.SHARE_ACHIEVEMENTS_CELEBRATORY_MOMENT_BODY_TITLE,
                    buildUserRewardsModel().currentLevelTypeDescription
            )
        } returns "Feel free to brag a little! Let others know you achieved currentLevelDescription status."
        every {
            mrtContentResolver.getString(
                    R.string.SHARE_ACHIEVEMENTS_CELEBRATORY_MOMENT_NEXT_LEVEL_CARD_TITLE,
                    buildUserRewardsModel().currentLevelTypeDescription
            )
        } returns "I've achieved currentLevelDescription"
        every {
            mrtContentResolver.getString(
                    R.string.SHARE_ACHIEVEMENTS_CELEBRATORY_MOMENT_ACHIEVED_SUBTITLE,
                    buildUserRewardsModel().currentLevelTypeDescription
            )
        } returns "Loyalty pays off! I've achieved currentLevelDescription status with Marriott Bonvoy."
    }

    private fun setWelcomeRenewalLevelMockData() {
        every {
            mrtContentResolver.getString(
                    R.string.SHARE_ACHIEVEMENTS_CELEBRATORY_MOMENT_RENEWAL_BODY_TITLE,
                    buildUserRewardsModel().currentLevelTypeDescription
            )
        } returns "Feel free to brag a little! Let others know you renewed currentLevelDescription status."
        every {
            mrtContentResolver.getString(
                    R.string.CELEBRATORY_MOMENT_STATUS_RENEWED_SUBHEADER,
                    buildUserRewardsModel().currentLevelTypeDescription
            )
        } returns "I've renewed currentLevelDescription"
        every {
            mrtContentResolver.getString(
                    R.string.SHARE_ACHIEVEMENTS_CELEBRATORY_MOMENT_RENEWED_SUBTITLE,
                    buildUserRewardsModel().currentLevelTypeDescription
            )
        } returns "Here to stay! I've renewed currentLevelDescription status with Marriott Bonvoy."
    }

    private fun setLifetimeAchievementCelebrationMockData() {
        every {
            mrtContentResolver.getString(
                    R.string.SHARE_ACHIEVEMENTS_CELEBRATORY_MOMENT_BODY_TITLE,
                    buildUserRewardsModel().currentLevelTypeDescription
            )
        } returns "Feel free to brag a little! Let others know you achieved currentLevelDescription status."
        every {
            mrtContentResolver.getString(
                    R.string.SHARE_ACHIEVEMENTS_CELEBRATORY_MOMENT_NEXT_LEVEL_CARD_TITLE,
                    buildUserRewardsModel().currentLevelTypeDescription
            )
        } returns "I've achieved currentLevelDescription"
        every {
            mrtContentResolver.getString(
                    R.string.SHARE_ACHIEVEMENTS_CELEBRATORY_MOMENT_ACHIEVED_SUBTITLE,
                    buildUserRewardsModel().currentLevelTypeDescription
            )
        } returns "Loyalty pays off! I've achieved currentLevelDescription status with Marriott Bonvoy."
    }

    private fun buildUserRewardsModel(
            currentLevelType: String = LevelType.BASIC_MRD_MEMBER
    ) = DataDefaults.defaultData<UserRewardsModel>().copy(
            altCustomerId = "customerId",
            currentLevelType = currentLevelType,
            currentLevelDescription = "currentLevelDescription",
    )

    private fun buildUserInfoModel() = FakeModels.userInfoModel(
            customerId = "customerId",
            givenName = "Amit",
    )


    @Test
    fun `given user is (Silver Lifetime Member) when data updated to state then check imageBackground and birthdayMessage`() {
        //given
        setupUserMocks(LevelType.SILVER_LIFETIME_MEMBER)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI("BIRTHDAY_CELEBRATION")

        //then
        currentState.imageBackground isEqualTo R.drawable.bg_birthday_celebration_silver_10
        currentState.subHeader isEqualTo "Happy Birthday,\nAmit"
    }

    @Test
    fun `given user is (Silver Achiever Member) when data updated to state then check imageBackground and birthdayMessage`() {
        //given
        setupUserMocks(LevelType.SILVER_ACHIEVER_MEMBER)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI("BIRTHDAY_CELEBRATION")

        //then
        currentState.imageBackground isEqualTo R.drawable.bg_birthday_celebration_silver_10
        currentState.subHeader isEqualTo "Happy Birthday,\nAmit"
    }

    @Test
    fun `given user is (Silver Referral Member) when data updated to state then check imageBackground and birthdayMessage`() {
        //given
        setupUserMocks(LevelType.SILVER_REFERRAL_MEMBER)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI("BIRTHDAY_CELEBRATION")

        //then
        currentState.imageBackground isEqualTo R.drawable.bg_birthday_celebration_silver_10
        currentState.subHeader isEqualTo "Happy Birthday,\nAmit"
    }

    @Test
    fun `given user is (Gold Lifetime Member) when data updated to state then check imageBackground and birthdayMessage`() {
        //given
        setupUserMocks(LevelType.GOLD_LIFETIME_MEMBER)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI("BIRTHDAY_CELEBRATION")

        //then
        currentState.imageBackground isEqualTo R.drawable.bg_birthday_celebration_gold_10
        currentState.subHeader isEqualTo "Happy Birthday,\nAmit"
    }

    @Test
    fun `given user is (Gold Achiever Member) when data updated to state then check imageBackground and birthdayMessage`() {
        //given
        setupUserMocks(LevelType.GOLD_ACHIEVER_MEMBER)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI("BIRTHDAY_CELEBRATION")

        //then
        currentState.imageBackground isEqualTo R.drawable.bg_birthday_celebration_gold_10
        currentState.subHeader isEqualTo "Happy Birthday,\nAmit"
    }

    @Test
    fun `given user is (Gold Referral Member) when data updated to state then check imageBackground and birthdayMessage`() {
        //given
        setupUserMocks(LevelType.GOLD_REFERRAL_MEMBER)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI("BIRTHDAY_CELEBRATION")

        //then
        currentState.imageBackground isEqualTo R.drawable.bg_birthday_celebration_gold_10
        currentState.subHeader isEqualTo "Happy Birthday,\nAmit"
    }

    @Test
    fun `given user is (Platinum Lifetime Member) when data updated to state then check imageBackground and birthdayMessage`() {
        //given
        setupUserMocks(LevelType.PLATINUM_LIFETIME_MEMBER)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI("BIRTHDAY_CELEBRATION")

        //then
        currentState.imageBackground isEqualTo R.drawable.bg_birthday_celebration_platinum_10
        currentState.subHeader isEqualTo "Happy Birthday,\nAmit"
    }

    @Test
    fun `given user is (Platinum Achiever Member) when data updated to state then check imageBackground and birthdayMessage`() {
        //given
        setupUserMocks(LevelType.PLATINUM_ACHIEVER_MEMBER)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI("BIRTHDAY_CELEBRATION")

        //then
        currentState.imageBackground isEqualTo R.drawable.bg_birthday_celebration_platinum_10
        currentState.subHeader isEqualTo "Happy Birthday,\nAmit"
    }

    @Test
    fun `given user is (Platinum Referral Member) when data updated to state then check imageBackground and birthdayMessage`() {
        //given
        setupUserMocks(LevelType.PLATINUM_REFERRAL_MEMBER)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI("BIRTHDAY_CELEBRATION")

        //then
        currentState.imageBackground isEqualTo R.drawable.bg_birthday_celebration_platinum_10
        currentState.subHeader isEqualTo "Happy Birthday,\nAmit"
    }

    @Test
    fun `given user is (Titanium Lifetime Elite Member) when data updated to state then check imageBackground and birthdayMessage`() {
        //given
        setupUserMocks(LevelType.TITANIUM_LIFETIME_ELITE_MEMBER)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI("BIRTHDAY_CELEBRATION")

        //then
        currentState.imageBackground isEqualTo R.drawable.bg_birthday_celebration_titanium_10
        currentState.subHeader isEqualTo "Happy Birthday,\nAmit"
    }

    @Test
    fun `given user is (Titanium Achiever Member) when data updated to state then check imageBackground and birthdayMessage`() {
        //given
        setupUserMocks(LevelType.TITANIUM_ACHIEVER_MEMBER)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI("BIRTHDAY_CELEBRATION")

        //then
        currentState.imageBackground isEqualTo R.drawable.bg_birthday_celebration_titanium_10
        currentState.subHeader isEqualTo "Happy Birthday,\nAmit"
    }

    @Test
    fun `given user is (Titanium Referral Member) when data updated to state then check imageBackground and birthdayMessage`() {
        //given
        setupUserMocks(LevelType.TITANIUM_REFERRAL_MEMBER)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI("BIRTHDAY_CELEBRATION")

        //then
        currentState.imageBackground isEqualTo R.drawable.bg_birthday_celebration_titanium_10
        currentState.subHeader isEqualTo "Happy Birthday,\nAmit"
    }

    @Test
    fun `given user is (Ambassador Achiever Member) when data updated to state then check imageBackground and birthdayMessage`() {
        //given
        setupUserMocks(LevelType.AMBASSADOR_ACHIEVER_MEMBER)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI("BIRTHDAY_CELEBRATION")

        //then
        currentState.imageBackground isEqualTo R.drawable.bg_birthday_celebration_ambassador_10
        currentState.subHeader isEqualTo "Happy Birthday,\nAmit"
    }

    @Test
    fun `given user is (Ambassador Referral Member) when data updated to state then check imageBackground and birthdayMessage`() {
        //given
        setupUserMocks(LevelType.AMBASSADOR_REFERRAL_MEMBER)
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI("BIRTHDAY_CELEBRATION")

        //then
        currentState.imageBackground isEqualTo R.drawable.bg_birthday_celebration_ambassador_10
        currentState.subHeader isEqualTo "Happy Birthday,\nAmit"
    }

    @Test
    fun `given user is (Basic Member) when data updated to state then check imageBackground and birthdayMessage`() {
        //given
        setupUserMocks("BASIC_MEMBER")
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI("BIRTHDAY_CELEBRATION")

        //then
        currentState.imageBackground isEqualTo R.drawable.bg_birthday_celebration_member_10
        currentState.subHeader isEqualTo "Happy Birthday,\nAmit"
    }

    @Test
    fun `given any elite level member info when on clicked share button then check the state correctly updated`() = runTest {
        every {
            mrtContentResolver.getString(R.string.SHARE_EXCITEMENT_TITLE)
        } returns "Share The Excitement"

        every { actionableShareAnalytics.pageName() } returns null

        val capturedCallback = slot<Branch.BranchLinkCreateListener>()
        every {
            anyConstructed<BranchUniversalObject>().generateShortUrl(any<Context>(), any<LinkProperties>(), capture(capturedCallback))
        } just runs

        //given
        setupUserMocks("ANY_ELITE_LEVEL_MEMBER")
        setupViewModel()

        //when
        viewModel.setCelebrationTypeAndUpdateUI("BIRTHDAY_CELEBRATION")
        viewModel.onShareClicked(bitmap)
        advanceTimeBy(600)
        capturedCallback.captured.onLinkCreate("CelebrationActionableSharingURL", null)
        actionableShareAnalytics.trackActionOpenShare(pageName = "pageName")

        //then
        currentState.chooserTitle isEqualTo "Share The Excitement"
        currentState.intentType isEqualTo "image/*"
        currentState.text isEqualTo "Happy Birthday, Amit"

        verify {
            actionableShareAnalytics.trackActionOpenShare(pageName = "pageName")
        }

        verifyEvents(
                CelebrationActionableSharingEvents.ShareEvent(
                        pageName = "Account|Share Achievements",
                        description = "birthday",
                        bitmap = bitmap
                )
        )
    }





}