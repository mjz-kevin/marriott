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
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model.PastPromotionDetailEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model.PastPromotionDetailState
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model.PastPromotionDetailViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model.PromotionsDetailsAnalytics
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class PastPromotionDetailsViewModelTest : MarriottBaseViewModelTest<
        PastPromotionDetailState,
        PastPromotionDetailEvents,
        PastPromotionDetailViewModel
        >() {
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val analytics: PromotionsDetailsAnalytics = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)

    override fun viewModelProvider() = PastPromotionDetailViewModel(
            userRepository,
            analytics,
            featureFlagRepository
    )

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
    }

    @Test
    fun `given viewmodel is initialized when promotionData is null then expect default verify the state object`() {
        //given
        setupDataMocks(
                "promotionId",
            defaultData<UserPromotionsModel>().copy(
                "customerId",
                emptyList()
        )
        )
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId")

        //then
        currentState.promotionDetailTitle isEqualTo ""
        currentState.promotionDetailSubTitle isEqualTo ""
        currentState.promotionDetailImageUrl isEqualTo ""
        currentState.promotionDetailImageADA isEqualTo ""
        currentState.promotionDetailBody isEqualTo ""
        currentState.promotionDetailSubBody isEqualTo ""
        currentState.promotionDetailEarnedPoints isEqualTo ""
    }

    @Test
    fun `given any UserPromotionsModel when requesting for past promotion details then expect updated state object`() {
        //given
        setupDataMocks("promotionId")
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId")

        //then
        currentState.promotionDetailTitle isEqualTo "past Promotion"
        currentState.promotionDetailSubTitle isEqualTo "shortDescription"
        currentState.promotionDetailImageUrl isEqualTo "https://imageUrl.jpge"
        currentState.promotionDetailImageADA isEqualTo "imageAlternateText"
        currentState.promotionDetailBody isEqualTo "max description"
        currentState.promotionDetailSubBody isEqualTo "description"
        currentState.promotionDetailEarnedPoints isEqualTo "176000"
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

        setupDataMocks("promotionId")
        setupViewModel()

        //when
        viewModel.getPromotions("promotionId")
        viewModel.onSharePromotions()

        //then
        verifyEvent(
                PastPromotionDetailEvents.OnSharePromotions(
                        promotionTitle = "past Promotion",
                    promotionId = "promotionId",
                        promotionImageUrl = "https://imageUrl.jpge",
                        isBypassInterruptEnabled = true,
                        analyticsPageName = "Rewards Summary|Promotions|Details"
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
        verifyEvent(PastPromotionDetailEvents.OnBackClicked)
    }

    private fun setupDataMocks(
            promotionId: String,
        promotionData: UserPromotionsModel = buildUserPromotionModel(
                    promotionId
            )
    ) {
        every { userRepository.promotions.observe(any(), any()) } returns flowOf(
                LoadingState.Success(promotionData)
        )
    }

    private fun buildUserPromotionModel(promotionId: String = "") = defaultData<UserPromotionsModel>().copy(
    customerId = "123456",
    promotions = defaultDataList<PromotionsModel>(1) { _, obj ->
        obj.copy(
                promotionId = promotionId,
                promotionName = "past Promotion",
                shortDescription = "shortDescription",
                description = "description",
                maxDescription = "max description",
                imageUrl = "https://imageUrl.jpge",
                imageAlternateText = "imageAlternateText",
                pointsEarned = 176000
        )
    }
    )
}
