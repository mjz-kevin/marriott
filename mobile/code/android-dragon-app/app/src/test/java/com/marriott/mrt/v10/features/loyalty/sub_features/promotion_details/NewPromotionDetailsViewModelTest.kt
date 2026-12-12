package com.marriott.mrt.v10.features.loyalty.sub_features.promotion_details

import com.marriott.mrt.bonvoy_api.network.LoadingState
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
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model.NewPromotionDetailEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model.NewPromotionDetailState
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model.NewPromotionDetailViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model.PromotionsDetailsAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils
import com.marriott.mrt.v10.utils.mockCustomerModelStateSuccess
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class NewPromotionDetailsViewModelTest : MarriottBaseViewModelTest<
        NewPromotionDetailState,
        NewPromotionDetailEvents,
        NewPromotionDetailViewModel
        >() {
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val analytics: PromotionsDetailsAnalytics = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)

    override fun viewModelProvider() = NewPromotionDetailViewModel(
            userRepository,
            analytics,
            featureFlagRepository
    )

    override fun setup() {
        super.setup()
        mockkObject(PromotionUtils)
        mockkObject(LocaleUtils)
    }

    override fun tearDown() {
        super.tearDown()
        unmockkObject(PromotionUtils)
        unmockkObject(LocaleUtils)
    }

    @Test
    fun `given viewmodel is initialized when building initial state then expect default initial state object`() {
        //given
        setupViewModel()

        //when
        val pastPromotionDetailState = viewModel.buildInitialState()

        //then
        pastPromotionDetailState.promotionDetailTitle isEqualTo null
        pastPromotionDetailState.promotionDetailSubTitle isEqualTo null
        pastPromotionDetailState.promotionDetailImageUrl isEqualTo null
        pastPromotionDetailState.promotionDetailImageADA isEqualTo null
        pastPromotionDetailState.promotionDetailBody isEqualTo null
        pastPromotionDetailState.promotionDetailSubBody isEqualTo null
        pastPromotionDetailState.isRegistered isEqualTo false
        pastPromotionDetailState.promotionBaseUrl isEqualTo null
    }

    @Test
    fun `given any promotion id when requesting for new promotion details and isChineseLocale = {false} then expect subsequent url`() {
        //given
        setupDataMocks("promotionId")
        every { LocaleUtils.isChineseLocale() } returns false
        every { PromotionUtils.getBaseUrlForPromotions() } returns "https://www.marriott.com/"
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId", false)

        //then
        currentState.promotionBaseUrl isEqualTo "https://www.marriott.com/"
    }

    @Test
    fun `given any promotion id when requesting for new promotion details and isChineseLocale = {true} then expect subsequent url`() {
        //given
        setupDataMocks("promotionId")
        every { LocaleUtils.isChineseLocale() } returns true
        every { PromotionUtils.getBaseUrlForPromotions() } returns "https://www.marriott.com.cn/"
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId", false)

        //then
        currentState.promotionBaseUrl isEqualTo "https://www.marriott.com.cn/"
    }

    @Test
    fun `given any UserPromotionsModel when requesting for new promotion details then expect updated state object`() {
        //given
        setupDataMocks("promotionId")
        every { PromotionUtils.getBaseUrlForPromotions() } returns "https://www.marriott.com/"
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId", false)

        //then
        currentState.promotionDetailTitle isEqualTo "new promotion"
        currentState.promotionDetailSubTitle isEqualTo "short Description"
        currentState.promotionDetailBody isEqualTo "description"
        currentState.promotionDetailImageUrl isEqualTo "https://imageUrl.jpge"
        currentState.promotionDetailImageADA isEqualTo "imageAlternateText"
        currentState.promotionBaseUrl isEqualTo "https://www.marriott.com/"
        coVerify(exactly = 0) { userRepository.registerPromotion("promotionId") }
    }

    @Test
    fun `given any UserPromotionsModel and registerNewPromotion is true and API returns success response then verify OnRegisterSuccess is triggered`() {
        //given
        setupDataMocks("promotionId")
        coEvery { userRepository.registerPromotion("promotionId") } returns flowOf(
                LoadingState.Success(buildUserPromotionModel(promotionId = "promotionId"))
        )
        every { PromotionUtils.getBaseUrlForPromotions() } returns "https://www.marriott.com/"
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId", true)

        //then
        currentState.promotionDetailTitle isEqualTo "new promotion"
        currentState.promotionDetailSubTitle isEqualTo "short Description"
        currentState.promotionDetailBody isEqualTo "description"
        currentState.promotionDetailImageUrl isEqualTo "https://imageUrl.jpge"
        currentState.promotionDetailImageADA isEqualTo "imageAlternateText"
        currentState.promotionBaseUrl isEqualTo "https://www.marriott.com/"
        coVerify(exactly = 1) { userRepository.registerPromotion("promotionId") }

        verify { analytics.trackRegisterClick("new promotion", "promotionId") }

        verifyEvent(NewPromotionDetailEvents.OnRegisterSuccess)
    }

    @Test
    fun `given any UserPromotionsModel and registerNewPromotion is true and API returns failure response then verify OnRegisterFailed is triggered`() {
        //given
        setupDataMocks("promotionId")
        coEvery { userRepository.registerPromotion("promotionId") } returns flowOf(
                LoadingState.Error(null)
        )
        every { PromotionUtils.getBaseUrlForPromotions() } returns "https://www.marriott.com/"
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId", true)

        //then
        currentState.promotionDetailTitle isEqualTo "new promotion"
        currentState.promotionDetailSubTitle isEqualTo "short Description"
        currentState.promotionDetailBody isEqualTo "description"
        currentState.promotionDetailImageUrl isEqualTo "https://imageUrl.jpge"
        currentState.promotionDetailImageADA isEqualTo "imageAlternateText"
        currentState.promotionBaseUrl isEqualTo "https://www.marriott.com/"
        verify { analytics.trackRegisterClick("new promotion", "promotionId") }

        verifyEvent(
                NewPromotionDetailEvents.OnRegisterFailed(
                        ""
                )
        )
    }

    @Test
    fun `given viewmodel is initialized when clicks back button then Verify OnBackClicked event is triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onBackClicked()

        //then
        verifyEvent(NewPromotionDetailEvents.OnBackClicked)
    }

    @Test
    fun `given viewmodel is initialized when clicks share new promotion button then expect OnSharePromotions event being triggered`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_BYPASS_INTERRUPT_DEEPLINK_FEATURE
            )
        } returns true
        every { analytics.pageName() } returns "Rewards Summary|Promotions|Details"
        every { PromotionUtils.getBaseUrlForPromotions() } returns "https://www.marriott.com/"
        setupDataMocks("promotionId")
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId", false)
        viewModel.onSharePromotions()

        //then
        verifyEvent(
                NewPromotionDetailEvents.OnSharePromotions(
                        promotionTitle = "new promotion",
                        promotionId = "promotionId",
                        promotionImageUrl = "https://imageUrl.jpge",
                        isBypassInterruptEnabled = true,
                        analyticsPageName = "Rewards Summary|Promotions|Details"
                )
        )
    }

    private fun setupDataMocks(
            promotionId: String
    ) {
        every { userRepository.promotions } returns mockCustomerModelStateSuccess(
                buildUserPromotionModel(promotionId)
        )
    }

    private fun buildUserPromotionModel(promotionId: String = "") =
            defaultData<UserPromotionsModel>().copy(
                    customerId = "123456",
                    promotions = defaultDataList<PromotionsModel>(1) { _, obj ->
                        obj.copy(
                                promotionId = promotionId,
                                titleText = "new promotion",
                                shortDescription = "short Description",
                                description = "description",
                                termsAndConditions = "terms",
                                imageUrl = "https://imageUrl.jpge",
                                imageAlternateText = "imageAlternateText",
                        )
                    }
            )
}
