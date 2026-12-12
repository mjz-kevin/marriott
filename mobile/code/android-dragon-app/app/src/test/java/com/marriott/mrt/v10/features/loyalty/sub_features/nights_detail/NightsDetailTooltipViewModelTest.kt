package com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.tooltip.view_model.NightsDetailTooltipEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.tooltip.view_model.NightsDetailTooltipState
import com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.tooltip.view_model.NightsDetailTooltipViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.tooltip.view_model.NightsDetailsTooltipAnalytics
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class NightsDetailTooltipViewModelTest : MarriottBaseViewModelTest<NightsDetailTooltipState, NightsDetailTooltipEvent, NightsDetailTooltipViewModel>() {

    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val analytics: NightsDetailsTooltipAnalytics = mockk(relaxed = true)

    override fun viewModelProvider() = NightsDetailTooltipViewModel(
            contentResolver = contentResolver,
            configRepository = configRepository,
            analytics = analytics
    )

    @Test
    fun `given viewModel is initialized when building initial state then initial state build correctly`() {
        //given
        setupViewModel()

        //when
        val nightsDetailTooltipState = viewModel.buildInitialState()

        //then
        nightsDetailTooltipState.nightsDetailTooltipHeaderTitleTextRes.isEqualTo(null)
        nightsDetailTooltipState.nightsDetailTooltipBodyTextRes.isEqualTo(null)
        nightsDetailTooltipState.shouldDisplayMissingStayReasons.isFalse()
        nightsDetailTooltipState.missingStayReasonsList.isEmpty()
    }

    @Test
    fun `given updatingNightsDetailTooltipStateObject is called when headerLabel is Missing a past stay then verify trackStateNightDetailsMissingStayToolTip called`() {
        //given
        setupViewModel()

        //when
        viewModel.updatingNightsDetailTooltipStateObject(R.string.TRIPS_MISSING_A_PAST_STAY)

        //then
        currentState.shouldDisplayMissingStayReasons.isEqualTo(true)
        verify { analytics.trackStateNightDetailsMissingStayToolTip() }
    }

    @Test
    fun `given updatingNightsDetailTooltipStateObject is called when headerLabel is Bonus Night then verify state is updated correctly`() {
        //given
        setupViewModel()

        //when
        viewModel.updatingNightsDetailTooltipStateObject(R.string.NIGHTS_DETAIL_BONUS_NIGHTS)

        //then
        currentState.shouldDisplayMissingStayReasons.isEqualTo(false)
        currentState.nightsDetailTooltipBodyTextRes.isEqualTo(R.string.NIGHTS_DETAIL_TOOLTIP_BONUS_NIGHTS_DESCRIPTION)
    }

    @Test
    fun `given updatingNightsDetailTooltipStateObject is called when headerLabel is Nights Stayed then verify state is updated correctly`() {
        //given
        setupViewModel()

        //when
        viewModel.updatingNightsDetailTooltipStateObject(R.string.NIGHTS_DETAIL_NIGHTS_STAYED)

        //then
        currentState.shouldDisplayMissingStayReasons.isEqualTo(false)
        currentState.nightsDetailTooltipBodyTextRes.isEqualTo(R.string.NIGHTS_DETAIL_TOOLTIP_NIGHTS_STAYED_DESCRIPTION)
    }

    @Test
    fun `given updatingNightsDetailTooltipStateObject is called when headerLabel is Total Qualified Spend then verify state is updated correctly`() {
        //given
        setupViewModel()

        //when
        viewModel.updatingNightsDetailTooltipStateObject(R.string.NIGHTS_DETAIL_TOTAL_QUALIFIED_SPEND_LABEL)

        //then
        currentState.shouldDisplayMissingStayReasons.isEqualTo(false)
        currentState.nightsDetailTooltipBodyTextRes.isEqualTo(
            R.string.NIGHTS_DETAIL_TOOLTIP_TOTAL_QUALIFIED_SPEND_DESCRIPTION
        )
    }

    @Test
    fun `given updatingNightsDetailTooltipStateObject is called when headerLabel is none of the above then verify state is updated correctly`() {
        //given
        setupViewModel()

        //when
        viewModel.updatingNightsDetailTooltipStateObject(R.string.NIGHTS_DETAIL_TOOLTIP_BONUS_NIGHTS_DESCRIPTION)

        //then
        currentState.shouldDisplayMissingStayReasons.isEqualTo(false)
        currentState.nightsDetailTooltipBodyTextRes.isEqualTo(R.string.NIGHTS_DETAIL_TOOLTIP_BONUS_NIGHTS_DESCRIPTION)
    }

    @Test
    fun `given on back is clicked when sending the event then correct event is captured`() {
        //given
        setupViewModel()

        //when
        viewModel.onBackClicked()

        //then
        verifyEvent(NightsDetailTooltipEvent.NavigateBack)
    }

    @Test
    fun `given on clicking Report a Missing Stay when sending the event then correct event is captured`() {
        //given
        every {
            configRepository.config()
        } returns flowOf(
                DataDefaults.defaultData<ConfigModel>().copy(
                        mobileNativeAppLinks = mapOf(
                                Pair(ConfigModelKeys.KEY_MISSING_PAST_STAY_URL, "missing past stay url")
                        )
                )
        )
        setupViewModel()

        //when
        viewModel.reportMissingStay()

        //then
        verifyEvent(NightsDetailTooltipEvent.NavigateToMissingStayFillForm("missing past stay url"))
        verify { analytics.trackMissingStayFormLinkClicked() }
    }

}
