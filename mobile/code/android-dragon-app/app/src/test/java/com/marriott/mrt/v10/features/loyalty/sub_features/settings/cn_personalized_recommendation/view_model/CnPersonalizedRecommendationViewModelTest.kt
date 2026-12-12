package com.marriott.mrt.v10.features.loyalty.sub_features.settings.cn_personalized_recommendation.view_model

import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.repositories.user.CnPersonalizedRecommendationRepository
import io.mockk.mockk
import io.mockk.verify
import org.junit.Test

class CnPersonalizedRecommendationViewModelTest :
    MarriottBaseViewModelTest<CnPersonalizedRecommendationViewState, CnPersonalizedRecommendationEvents, CnPersonalizedRecommendationViewModel>() {
    private val repository: CnPersonalizedRecommendationRepository = mockk(relaxed = true)

    override fun viewModelProvider(): CnPersonalizedRecommendationViewModel =
            CnPersonalizedRecommendationViewModel(
                    repository
            )

    @Test
    fun `given viewModel is initialized when building initial state then verify state build correctly`() {
        //given
        setupViewModel()
        //when
        val viewState = viewModel.buildInitialState()
        //then
        viewState.isChecked isEqualTo false
    }

    @Test
    fun `given viewModel is initialized when onBackClicked called then verify state build correctly`() {
        //given
        setupViewModel()
        //when
        viewModel.onBackClicked()
        //then
        verifyEvent(CnPersonalizedRecommendationEvents.NavigateBack)
    }

    @Test
    fun `given viewModel is initialized when onCheckedChanged with true called then verify state build values`() {
        //given
        setupViewModel()
        //when
        viewModel.onCheckedChanged(true)
        //then
        currentState.isChecked isEqualTo true
        verify { repository.savePersonalizedRecommendationChecked(true) }
    }

    @Test
    fun `given viewModel is initialized when onCheckedChanged with false called then verify state build correctly`() {
        //given
        setupViewModel()
        //when
        viewModel.onCheckedChanged(false)
        //then
        currentState.isChecked isEqualTo false
        verify { repository.savePersonalizedRecommendationChecked(false) }
    }
}
