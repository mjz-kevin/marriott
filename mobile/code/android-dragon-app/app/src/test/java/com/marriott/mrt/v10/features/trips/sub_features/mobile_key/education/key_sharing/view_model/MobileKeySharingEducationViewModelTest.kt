package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.education.key_sharing.view_model

import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isInstanceOf
import io.mockk.mockk
import org.junit.Before
import org.junit.Test

class MobileKeySharingEducationViewModelTest : MarriottBaseViewModelTest<MobileKeySharingEducationState, MobileKeySharingEducationEvents, MobileKeySharingEducationViewModel>() {

    private val mobileKeySharingEducationAnalytics: MobileKeySharingEducationAnalytics = mockk(relaxed = true)
    override fun viewModelProvider(): MobileKeySharingEducationViewModel =
            MobileKeySharingEducationViewModel(mobileKeySharingEducationAnalytics = mobileKeySharingEducationAnalytics)

    @Before
    fun initTests() {
        setupViewModel()
    }

    @Test
    fun `initial state check - verify default values for initial state`() {
        // Verify
        viewModel.buildInitialState() isInstanceOf MobileKeySharingEducationState::class.java
    }

    @Test
    fun `test given onCloseClicked, then NavigateBack event is sent`() {
        // Actions
        viewModel.onCloseClicked()

        // Events
        verifyEvent(MobileKeySharingEducationEvents.NavigateBack)
    }
}
