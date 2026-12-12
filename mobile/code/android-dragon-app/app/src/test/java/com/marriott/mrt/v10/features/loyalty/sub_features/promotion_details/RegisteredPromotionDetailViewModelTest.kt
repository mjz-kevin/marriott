package com.marriott.mrt.v10.features.loyalty.sub_features.promotion_details

import android.content.SharedPreferences
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.defaultDataList
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.PromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.RewardLevelTypes.LevelType
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model.PromotionsDetailsAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model.RegisteredPromotionDetailEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model.RegisteredPromotionDetailState
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model.RegisteredPromotionDetailViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils
import com.marriott.mrt.v10.utils.mockCustomerModelStateSuccess
import io.mockk.coEvery
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class RegisteredPromotionDetailViewModelTest :
    MarriottBaseViewModelTest<RegisteredPromotionDetailState, RegisteredPromotionDetailEvents, RegisteredPromotionDetailViewModel>() {
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val analytics: PromotionsDetailsAnalytics = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val loyaltySharedPrefs: SharedPreferences = mockk(relaxed = true)

    override fun viewModelProvider() = RegisteredPromotionDetailViewModel(
            userRepository,
        contentResolver,
        authManager,
        analytics,
        featureFlagRepository,
            loyaltySharedPrefs
    )

    override fun setup() {
        super.setup()
        mockkObject(PromotionUtils)
        mockkObject(LevelType)
        mockkObject(LocaleUtils)
    }

    override fun tearDown() {
        super.tearDown()
        unmockkAll()
    }

    @Test
    fun `given viewmodel is initialized when building initial state then expect default initial state object`() {
        //given
        setupViewModel()

        //when
        val registeredPromotionDetailState = viewModel.buildInitialState()

        //then
        registeredPromotionDetailState.promotionDetailTitle isEqualTo ""
        registeredPromotionDetailState.promotionDetailSubTitle isEqualTo ""
        registeredPromotionDetailState.promotionDetailImageUrl isEqualTo ""
        registeredPromotionDetailState.promotionDetailImageADA isEqualTo ""
        registeredPromotionDetailState.promotionDetailBody isEqualTo ""
        registeredPromotionDetailState.promotionDetailSubBody isEqualTo ""
        registeredPromotionDetailState.promotionDetailEarnedPoints isEqualTo ""
        registeredPromotionDetailState.promotionDetailHurdleAchieved isEqualTo null
        registeredPromotionDetailState.promotionDetailHurdleAchievedString isEqualTo null
        registeredPromotionDetailState.rewardLevelType isEqualTo null
        registeredPromotionDetailState.promotionDetailMaxHurdle isEqualTo null
        registeredPromotionDetailState.promotionNoOfStays isEqualTo ""
        registeredPromotionDetailState.promotionDetailEarnedPointsTitle isEqualTo null
        registeredPromotionDetailState.promotionDetailIsProgressTracked isEqualTo false
        registeredPromotionDetailState.shouldDisplayPromotionDetailBody isEqualTo false
        registeredPromotionDetailState.isGlobalPromotion isEqualTo false
        registeredPromotionDetailState.promotionBaseUrl isEqualTo null
    }

    @Test
    fun `given any promotion id when requesting for registered promotion details then expect updated state object`() {
        //given
        setupDataMocks()
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId", false)

        //then
        currentState.promotionDetailSubTitle isEqualTo "shortDescription"
        currentState.promotionDetailBody isEqualTo "description"
        currentState.promotionDetailSubBody isEqualTo "termsAndConditions"
        currentState.promotionDetailImageUrl isEqualTo "https://imageUrl.jpge"
        currentState.promotionDetailImageADA isEqualTo "imageAlternateText"
        currentState.promotionDetailHurdleAchieved isEqualTo 10
        currentState.promotionDetailHurdleAchievedString isEqualTo "10"
        currentState.promotionDetailMaxHurdle isEqualTo 20
        currentState.promotionDetailEarnedPointsTitle isEqualTo R.string.BONUS_POINTS_EARNED
        currentState.promotionDetailEarnedPoints isEqualTo "176,000"
    }

    @Test
    fun `given any promotion id when requesting for registered promotion details then expect promotion title for promotionState = {PEMA}`() {
        //given
        every {
            contentResolver.getString(
                    R.string.PROMOTIONS_TITLE_SUFFIX_ACHIEVED
            )
        } returns "Achieved"
        setupDataMocks(promotionState = "PEMA")
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId", false)

        //then
        currentState.promotionDetailTitle isEqualTo "Registered Promotion - Achieved"
    }

    @Test
    fun `given any promotion id when requesting for registered promotion details then expect promotion title for promotionState = {RMA}`() {
        //given
        every {
            contentResolver.getString(
                    R.string.PROMOTIONS_TITLE_SUFFIX_ACHIEVED
            )
        } returns "Achieved"
        setupDataMocks(promotionState = "RMA")
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId", false)

        //then
        currentState.promotionDetailTitle isEqualTo "Registered Promotion - Achieved"
    }

    @Test
    fun `given any promotion id when requesting for registered promotion details then expect promotion title for promotionState = {PENE}`() {
        //given
        every {
            contentResolver.getString(
                    R.string.PROMOTIONS_TITLE_SUFFIX_CLOSED
            )
        } returns "Closed"
        setupDataMocks(promotionState = "PENE")
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId", false)

        //then
        currentState.promotionDetailTitle isEqualTo "Registered Promotion - Closed"
    }

    @Test
    fun `given any promotion id when requesting for registered promotion details then expect no of nights for HURDLE_TYPE_CODE = {nights}`() {
        //given
        every {
            contentResolver.getString(
                    R.string.PROMOTIONS_NIGHTS_MAXIMUM, any<Short>()
            )
        } returns "20 NIGHTS MAXIMUM"
        every {
            PromotionUtils.isNightsPromotion(
                    defaultData<PromotionsModel>().copy(
                            hurdleCode = "nights"
                    )
            )
        } returns true
        setupDataMocks(hurdleCode = "nights")
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId", false)

        //then
        currentState.promotionNoOfStays isEqualTo "20 NIGHTS MAXIMUM"
    }

    @Test
    fun `given any promotion id when requesting for registered promotion details then expect no of nights for HURDLE_TYPE_CODE = {others}`() {
        //given
        every {
            contentResolver.getString(
                    R.string.NUM_OF_STAYS, any<Short>(), any<Int>()
            )
        } returns "20 of 10 Stays"
        every {
            PromotionUtils.isNightsPromotion(
                    defaultData<PromotionsModel>().copy(
                            hurdleCode = "others"
                    )
            )
        } returns false
        setupDataMocks(hurdleCode = "others")
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId", false)

        //then
        currentState.promotionNoOfStays isEqualTo "20 of 10 Stays"
    }

    @Test
    fun `given any promotion id when requesting for registered promotion details then expect progressDrawable for BASIC_MGD_MEMBER`() {
        //given
        setupDataMocks()
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId", false)

        //then
        currentState.rewardLevelType isEqualTo LevelType.BASIC_MGD_MEMBER
    }

    @Test
    fun `given any promotion id when requesting for registered promotion details then expect progressDrawable for BASIC_MRD_MEMBER`() {
        //given
        setupDataMocks(LevelType.BASIC_MRD_MEMBER)
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId", false)

        //then
        currentState.rewardLevelType isEqualTo LevelType.BASIC_MRD_MEMBER
    }

    @Test
    fun `given any promotion id when requesting for registered promotion details then expect progressDrawable for SILVER_LIFETIME_MEMBER`() {
        //given
        setupDataMocks(LevelType.SILVER_LIFETIME_MEMBER)
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId", false)

        //then
        currentState.rewardLevelType isEqualTo LevelType.SILVER_LIFETIME_MEMBER
    }

    @Test
    fun `given any promotion id when requesting for registered promotion details then expect progressDrawable for GOLD_LIFETIME_MEMBER`() {
        //given
        setupDataMocks(LevelType.GOLD_LIFETIME_MEMBER)
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId", false)

        //then
        currentState.rewardLevelType isEqualTo LevelType.GOLD_LIFETIME_MEMBER
    }

    @Test
    fun `given any promotion id when requesting for registered promotion details then expect progressDrawable for PLATINUM_LIFETIME_MEMBER`() {
        //given
        setupDataMocks(LevelType.PLATINUM_LIFETIME_MEMBER)
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId", false)

        //then
        currentState.rewardLevelType isEqualTo LevelType.PLATINUM_LIFETIME_MEMBER
    }

    @Test
    fun `given any promotion id when requesting for registered promotion details then expect progressDrawable for TITANIUM_LIFETIME_ELITE_MEMBER`() {
        //given
        setupDataMocks(LevelType.TITANIUM_LIFETIME_ELITE_MEMBER)
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId", false)

        //then
        currentState.rewardLevelType isEqualTo LevelType.TITANIUM_LIFETIME_ELITE_MEMBER
    }

    @Test
    fun `given any promotion id when requesting for registered promotion details then expect progressDrawable for AMBASSADOR_ACHIEVER_MEMBER`() {
        //given
        setupDataMocks(LevelType.AMBASSADOR_ACHIEVER_MEMBER)
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId", false)

        //then
        currentState.rewardLevelType isEqualTo LevelType.AMBASSADOR_ACHIEVER_MEMBER
    }

    @Test
    fun `given any promotion id when requesting for registered promotion details and isChineseLocale = {true} then expect subsequent url`() {
        //given
        setupDataMocks()
        every { LocaleUtils.isChineseLocale() } returns true
        every { PromotionUtils.getBaseUrlForPromotions() } returns "https://www.marriott.com.cn/"
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId", false)

        //then
        currentState.promotionBaseUrl isEqualTo "https://www.marriott.com.cn/"
    }

    @Test
    fun `given any promotion id when requesting for registered promotion details and isChineseLocale = {false} then expect subsequent url`() {
        //given
        setupDataMocks()
        every { LocaleUtils.isChineseLocale() } returns false
        every { PromotionUtils.getBaseUrlForPromotions() } returns "https://www.marriott.com/"
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId", false)

        //then
        currentState.promotionBaseUrl isEqualTo "https://www.marriott.com/"
    }

    @Test
    fun `given promotion id when register button clicked and API returns success response then expect OnRegisterSuccess & DisplayFullScreenProgressLoader event being triggered`() {
        //given
        setupDataMocks(promotionId = "SN24")
        justRun {
            analytics.trackRegisterClick("Registered Promotion", "SN24")
        }
        coEvery { userRepository.registerPromotion("SN24") } returns flowOf(
                LoadingState.Success(buildUserPromotionModel(promotionId = "SN24"))
        )
        setupViewModel()

        //when
        viewModel.getPromotions("SN24", true)

        //then
        verifyEvents(
                RegisteredPromotionDetailEvents.DisplayFullScreenProgressLoader(false),
                RegisteredPromotionDetailEvents.OnRegisterSuccess
        )
        verify { analytics.trackRegisterClick("Registered Promotion", "SN24") }
        verify {
            loyaltySharedPrefs.edit().putString(
                    SharedPreferenceConstants.LoyaltyPrefs.Keys.REGISTERED_PROMOTION,
                    "SN24"
            ).apply()
        }
    }

    @Test
    fun `given promotion id when clicks register button and API returns failure response then expect OnRegisterFailed & DisplayFullScreenProgressLoader event being triggered`() {
        //given
        setupDataMocks(promotionId = "SN24")
        justRun {
            analytics.trackRegisterClick("Registered Promotion", "SN24")
        }
        coEvery { userRepository.registerPromotion("SN24") } returns flowOf(
                LoadingState.Error(null)
        )
        every {
            contentResolver.getString(
                    R.string.API_ERROR_API_IS_DOWN_MESSAGE
            )
        } returns "This service is temporarily unavailable, but we\'re on it. Please try again later."
        setupViewModel()

        //when
        viewModel.getPromotions("SN24", true)

        //then
        verifyEvents(
                RegisteredPromotionDetailEvents.DisplayFullScreenProgressLoader(false),
                RegisteredPromotionDetailEvents.OnRegisterFailed(
                        "This service is temporarily unavailable, but we\'re on it. Please try again later."
                )
        )
        verify { analytics.trackRegisterClick("Registered Promotion", "SN24") }
    }

    @Test
    fun `given viewmodel is initialized when clicks back button then expect OnBackClicked event`() {
        //given
        setupViewModel()

        //when
        viewModel.onBackClicked()

        //then
        verifyEvent(RegisteredPromotionDetailEvents.OnBackClicked)
    }

    @Test
    fun `given viewmodel is initialized when clicks promotion details then expect promotion details object state`() {
        //given
        setupDataMocks()
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId", false)
        viewModel.onDetailsClicked()

        //then
        currentState.promotionDetailSubTitle isEqualTo "shortDescription"
        currentState.promotionDetailBody isEqualTo "description"
        currentState.promotionDetailSubBody isEqualTo "termsAndConditions"
        currentState.promotionDetailImageUrl isEqualTo "https://imageUrl.jpge"
        currentState.promotionDetailImageADA isEqualTo "imageAlternateText"
        currentState.promotionDetailHurdleAchieved isEqualTo 10
        currentState.promotionDetailHurdleAchievedString isEqualTo "10"
        currentState.promotionDetailMaxHurdle isEqualTo 20
        currentState.promotionDetailEarnedPointsTitle isEqualTo R.string.BONUS_POINTS_EARNED
        currentState.promotionDetailEarnedPoints isEqualTo "176,000"
    }

    @Test
    fun `given viewmodel is initialized when clicks share promotion button then expect OnSharePromotions event being triggered`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_BYPASS_INTERRUPT_DEEPLINK_FEATURE
            )
        } returns true
        every { analytics.pageName() } returns "Rewards Summary|Promotions|Details"
        setupDataMocks()
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId", false)
        viewModel.onSharePromotions()

        //then
        verifyEvent(
                RegisteredPromotionDetailEvents.OnSharePromotions(
                        promotionTitle = "Registered Promotion",
                        promotionId = "promotionId",
                        promotionImageUrl = "https://imageUrl.jpge",
                        isBypassInterruptEnabled = true,
                        analyticsPageName = "Rewards Summary|Promotions|Details"
                )
        )
    }

    @Test
    fun `given promotion id = {SRG} when requesting promotion details then expect promotion tracking state should be hidden`() {
        //given
        setupDataMocks(promotionId = "SRG")
        every { PromotionUtils.shouldHideBonusPoints("SRG") } returns true
        setupViewModel()

        //when
        viewModel.getPromotions("SRG", false)

        //then
        currentState.promotionDetailIsProgressTracked isEqualTo false
    }

    @Test
    fun `given promotion id = {EYWR} when requesting promotion details then expect promotion tracking state should be hidden`() {
        //given
        setupDataMocks(promotionId = "EYWR")
        every { PromotionUtils.shouldHideBonusPoints("EYWR") } returns true
        setupViewModel()

        //when
        viewModel.getPromotions("EYWR", false)

        //then
        currentState.promotionDetailIsProgressTracked isEqualTo false
    }

    @Test
    fun `given any promotion id when requesting promotion details then expect promotion tracking state should be visible`() {
        //given
        setupDataMocks(isProgressTracked = true)
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId", false)

        //then
        currentState.promotionDetailIsProgressTracked isEqualTo true
    }

    private fun setupDataMocks(
            currentLevelType: String = LevelType.BASIC_MGD_MEMBER,
            hurdleCode: String = "hurdleCode",
            promotionId: String = "promotionId",
            promotionState: String = "promotionState",
            isProgressTracked: Boolean = false
    ) {
        every { authManager.customerIdOrEmpty } returns "customerId"

        every { userRepository.rewards } returns mockCustomerModelStateSuccess(
                buildUserRewardsModel(currentLevelType)
        )
        every { userRepository.promotions } returns mockCustomerModelStateSuccess(
                buildUserPromotionModel(promotionId, promotionState, hurdleCode, isProgressTracked)
        )
        every {
            PromotionUtils.formatPointsEarned(100)
        } returns "100"

        every {
            PromotionUtils.getPromotionTitleText(defaultData<PromotionsModel>(), contentResolver)
        } returns "TitleText"

        every {
            PromotionUtils.shouldShowPromotionDetailsDescription(
                    defaultData<PromotionsModel>()
            )
        } returns true

        every { LocaleUtils.isChineseLocale() } returns true

        every { PromotionUtils.shouldShowBonusEliteNightCredits("SN20") } returns true
    }

    private fun buildUserRewardsModel(
            currentLevelType: String = LevelType.BASIC_MGD_MEMBER
    ) = defaultData<UserRewardsModel>().copy(
            currentLevelType = currentLevelType
    )

    private fun buildUserPromotionModel(
            promotionId: String = "promotionId",
            promotionState: String = "promotionState",
            hurdleCode: String = "hurdleCode",
            isProgressTracked: Boolean = false
    ) = defaultData<UserPromotionsModel>().copy(
            customerId = "123456",
            promotions = defaultDataList<PromotionsModel>(1) { _, obj ->
                obj.copy(
                        promotionId = promotionId,
                        titleText = "Registered Promotion",
                        shortDescription = "shortDescription",
                        description = "description",
                        termsAndConditions = "termsAndConditions",
                        imageUrl = "https://imageUrl.jpge",
                        imageAlternateText = "imageAlternateText",
                        pointsEarned = 176000,
                        hurdleAchieved = 10,
                        maxHurdle = 20,
                        hurdleCode = hurdleCode,
                        promotionState = promotionState,
                        isProgressTracked = isProgressTracked
                )
            }
    )
}
