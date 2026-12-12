package com.marriott.mrt.v10.features.loyalty.sub_features.promotion_details

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.defaultDataList
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.PromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPromotionsModel
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.LocaleUtils.isChineseLocale
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model.PromotionsDetailsAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model.RegisteredNotInProgressPromotionEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model.RegisteredNotInProgressPromotionViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model.RegisteredNotInProgressPromotionViewState
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils.formatPointsEarned
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils.getBaseUrlForPromotions
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils.getPromotionTitleText
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils.shouldHideBonusPoints
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils.shouldShowBonusEliteNightCredits
import com.marriott.mrt.v10.utils.mockCustomerModelStateSuccess
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import org.junit.Test

class RegisteredNotInProgressPromotionViewModelTest :
    MarriottBaseViewModelTest<RegisteredNotInProgressPromotionViewState, RegisteredNotInProgressPromotionEvents, RegisteredNotInProgressPromotionViewModel>() {
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val analytics: PromotionsDetailsAnalytics = mockk(relaxed = true)

    override fun viewModelProvider() = RegisteredNotInProgressPromotionViewModel(
            userRepository,
            mrtContentResolver,
            featureFlagRepository,
            analytics
    )

    override fun setup() {
        super.setup()
        mockkObject(PromotionUtils)
        mockkObject(LocaleUtils)
        setupMockData()
    }

    override fun tearDown() {
        unmockkAll()
        clearAllMocks()
        super.tearDown()
    }

    @Test
    fun `given viewmodel is initialized when building the initial state then expect initial state objects are available`() {
        //given
        setupViewModel()

        //when
        val registeredNotInProgressPromotionViewState = viewModel.buildInitialState()

        //then
        with(registeredNotInProgressPromotionViewState) {
            this.promotionDetailTitle isEqualTo ""
            this.promotionDetailSubTitle isEqualTo ""
            this.promotionDetailImageUrl isEqualTo ""
            this.promotionDetailImageADA isEqualTo ""
            this.promotionDetailBody isEqualTo ""
            this.promotionDetailSubBody isEqualTo ""
            this.promotionDetailEarnedPoints isEqualTo null
            this.promotionDetailHurdleAchieved isEqualTo null
            this.promotionDetailEarnedPointsTitle isEqualTo null
            this.isGlobalPromotion isEqualTo false
            this.isTasteOfGoldPromotion isEqualTo false
            this.promotionBaseUrl isEqualTo null
        }
    }

    @Test
    fun `given any promotion id when requesting for registered not in progress promotion details then expect promotion details correctly updated into current state`() {
        //given
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId")

        //then
        currentState.promotionDetailTitle isEqualTo "titleText"
        currentState.promotionDetailSubTitle isEqualTo "shortDescription"
        currentState.promotionDetailBody isEqualTo "description"
        currentState.promotionDetailSubBody isEqualTo "termsAndConditions"
        currentState.promotionDetailImageUrl isEqualTo "imageUrl"
        currentState.promotionDetailImageADA isEqualTo "imageAlternateText"
        currentState.promotionDetailSubTitle isEqualTo "shortDescription"
        currentState.promotionDetailSubTitle isEqualTo "shortDescription"
        currentState.promotionDetailEarnedPoints isEqualTo "176,000"
        currentState.promotionDetailHurdleAchieved isEqualTo "10"
        currentState.promotionDetailEarnedPointsTitle isEqualTo R.string.BONUS_POINTS_EARNED
        currentState.isGlobalPromotion isEqualTo false
        currentState.isTasteOfGoldPromotion isEqualTo false
        currentState.promotionBaseUrl isEqualTo "https://www.marriott.com/"
    }

    @Test
    fun `given any promotion id and promotionState = {PEMA} when requesting for registered not in progress promotion details then expect promotion details correctly updated into current state`() {
        //given
        every {
            mrtContentResolver.getString(
                    R.string.PROMOTIONS_TITLE_SUFFIX_ACHIEVED
            )
        } returns "Achieved"
        setupMockData(promotionState = "PEMA")
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId")

        //then
        currentState.promotionDetailTitle isEqualTo "titleText - Achieved"
        currentState.promotionDetailSubTitle isEqualTo "shortDescription"
        currentState.promotionDetailBody isEqualTo "description"
        currentState.promotionDetailSubBody isEqualTo "termsAndConditions"
        currentState.promotionDetailImageUrl isEqualTo "imageUrl"
        currentState.promotionDetailImageADA isEqualTo "imageAlternateText"
        currentState.promotionDetailSubTitle isEqualTo "shortDescription"
        currentState.promotionDetailSubTitle isEqualTo "shortDescription"
        currentState.promotionDetailEarnedPoints isEqualTo "176,000"
        currentState.promotionDetailHurdleAchieved isEqualTo "10"
        currentState.promotionDetailEarnedPointsTitle isEqualTo R.string.BONUS_POINTS_EARNED
        currentState.isGlobalPromotion isEqualTo false
        currentState.isTasteOfGoldPromotion isEqualTo false
        currentState.promotionBaseUrl isEqualTo "https://www.marriott.com/"
    }

    @Test
    fun `given any promotion id and promotionState = {PENE} when requesting for registered not in progress promotion details then expect promotion details correctly updated into current state`() {
        //given
        every {
            mrtContentResolver.getString(
                    R.string.PROMOTIONS_TITLE_SUFFIX_CLOSED
            )
        } returns "Closed"
        setupMockData(promotionState = "PENE")
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId")

        //then
        currentState.promotionDetailTitle isEqualTo "titleText - Closed"
        currentState.promotionDetailSubTitle isEqualTo "shortDescription"
        currentState.promotionDetailBody isEqualTo "description"
        currentState.promotionDetailSubBody isEqualTo "termsAndConditions"
        currentState.promotionDetailImageUrl isEqualTo "imageUrl"
        currentState.promotionDetailImageADA isEqualTo "imageAlternateText"
        currentState.promotionDetailSubTitle isEqualTo "shortDescription"
        currentState.promotionDetailSubTitle isEqualTo "shortDescription"
        currentState.promotionDetailEarnedPoints isEqualTo "176,000"
        currentState.promotionDetailHurdleAchieved isEqualTo "10"
        currentState.promotionDetailEarnedPointsTitle isEqualTo R.string.BONUS_POINTS_EARNED
        currentState.isGlobalPromotion isEqualTo false
        currentState.isTasteOfGoldPromotion isEqualTo false
        currentState.promotionBaseUrl isEqualTo "https://www.marriott.com/"
    }

    @Test
    fun `given any promotion id when requesting for registered not in progress promotion details and isChineseLocale = {false} then expect subsequent url`() {
        //given
        every { isChineseLocale() } returns false
        every { getBaseUrlForPromotions() } returns "https://www.marriott.com/"
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId")

        //then
        currentState.promotionBaseUrl isEqualTo "https://www.marriott.com/"
    }

    @Test
    fun `given any promotion id when requesting for registered not in progress promotion details and isChineseLocale = {true} then expect subsequent url`() {
        //given
        every { isChineseLocale() } returns true
        every { getBaseUrlForPromotions() } returns "https://www.marriott.com.cn/"
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId")

        //then
        currentState.promotionBaseUrl isEqualTo "https://www.marriott.com.cn/"
    }

    @Test
    fun `given viewmodel is initialized when clicked on share button then expect OnSharePromotions event being triggered`() {
        //given
        every {
            mrtContentResolver.getString(
                    R.string.PROMOTIONS_TITLE_SUFFIX_CLOSED
            )
        } returns "Closed"
        every { analytics.pageName() } returns "pageName"
        setupMockData(promotionState = "PEPE")
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId")
        viewModel.onSharePromotions()

        //then
        verifyEvent(
                RegisteredNotInProgressPromotionEvents.OnSharePromotions(
                        promotionTitle = "titleText - Closed",
                        promotionId = "promotionId",
                        promotionImageUrl = "imageUrl",
                        isBypassInterruptEnabled = false,
                        analyticsPageName = "pageName"
                )
        )
    }

    @Test
    fun `given viewmodel is initialized when clicked on back button then expect OnBackClicked event being triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onBackClicked()

        //then
        verifyEvent(RegisteredNotInProgressPromotionEvents.OnBackClicked)
    }

    private fun setupMockData(promotionState: String = "promotionState") {
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_BYPASS_INTERRUPT_DEEPLINK_FEATURE
            )
        } returns false
        every { userRepository.promotions } returns mockCustomerModelStateSuccess(
                defaultData<UserPromotionsModel>().copy(
                        customerId = "customerId",
                        promotions = defaultDataList<PromotionsModel>(size = 1) { _, obj ->
                            obj.copy(
                                    promotionId = "promotionId",
                                    promotionState = promotionState,
                                    titleText = "titleText",
                                    shortDescription = "shortDescription",
                                    description = "description",
                                    termsAndConditions = "termsAndConditions",
                                    imageUrl = "imageUrl",
                                    imageAlternateText = "imageAlternateText",
                                    pointsEarned = 176000,
                                    hurdleAchieved = 10
                            )
                        }
                )
        )
        every {
            getPromotionTitleText(defaultData<PromotionsModel>(), mrtContentResolver)
        } returns "titleText"
        every { shouldShowBonusEliteNightCredits("promotionId") } returns false
        every { shouldHideBonusPoints("promotionId") } returns false
        every { formatPointsEarned(176000) } returns "176,000"
        every { getBaseUrlForPromotions() } returns "https://www.marriott.com/"
        every { isChineseLocale() } returns false
    }
}
