package com.marriott.mrt.v10.features.loyalty.account_hub

import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.AmbassadorSpentToolTipViewModel
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.AmbassadorSpentTooltipEvents
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.AmbassadorSpentTooltipViewState
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import org.junit.Test

class AmbassadorSpentToolTipViewModelTest :
    MarriottBaseViewModelTest<AmbassadorSpentTooltipViewState, AmbassadorSpentTooltipEvents, AmbassadorSpentToolTipViewModel>() {
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    override fun viewModelProvider(): AmbassadorSpentToolTipViewModel =
            AmbassadorSpentToolTipViewModel(
                    contentResolver
            )

    override fun setupViewModel() {
        mockkStatic(MainApplication::class)
        super.setupViewModel()
    }

    override fun tearDown() {
        unmockkAll()
        super.tearDown()
    }

    @Test
    fun `given account spent tool tip is loaded when building initial state then current state is correct`() {
        //given
        setupViewModel()
        //when
        val viewState = viewModel.buildInitialState()
        //then
        viewState isEqualTo AmbassadorSpentTooltipViewState(
                bodyText = contentResolver.getString(R.string.ANNUAL_QUALIFYING_SPENT_INFO)
        )
    }

    @Test
    fun `given account spent tool tip is loaded when user click on dismiss then dismiss event is received`() {
        //given
        setupViewModel()
        //when
        viewModel.onDismiss()
        //then
        verifyEvent(AmbassadorSpentTooltipEvents.DismissToolTip)
    }
}
