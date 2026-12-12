package com.marriott.mrt.v10.features.loyalty.sub_features.view_terms

import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.features.loyalty.sub_features.view_terms.view_model.ViewTermsWebViewEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.view_terms.view_model.ViewTermsWebViewState
import com.marriott.mrt.v10.features.loyalty.sub_features.view_terms.view_model.ViewTermsWebViewViewModel
import org.junit.Test

class ViewTermsWebViewViewModelTest : MarriottBaseViewModelTest<ViewTermsWebViewState, ViewTermsWebViewEvent, ViewTermsWebViewViewModel>() {

    override fun viewModelProvider(): ViewTermsWebViewViewModel = ViewTermsWebViewViewModel()

    @Test
    fun `given view model is initialized when building initial state then state build correctly`() {
        //given
        setupViewModel()
        //when
        val viewState = viewModel.buildInitialState()
        //then
        viewState.showButton isEqualTo true
    }

    @Test
    fun `given view model is initialized when Agree button clicked then verify AgreeClickEvent`() {
        //given
        setupViewModel()
        //when
        viewModel.onAgreeClicked()
        //then
        verifyEvents(
                ViewTermsWebViewEvent.AgreeClickEvent
        )
    }

    @Test
    fun `given view model is initialized when handleButton true called then verify showButton value in state`() {
        //given
        setupViewModel()
        //when
        viewModel.handleButton(true)
        //then
        currentState.showButton isEqualTo true
    }

    @Test
    fun `given view model is initialized when handleButton false called then verify showButton value in state`() {
        //given
        setupViewModel()
        //when
        viewModel.handleButton(false)
        //then
        currentState.showButton isEqualTo false
    }
}
