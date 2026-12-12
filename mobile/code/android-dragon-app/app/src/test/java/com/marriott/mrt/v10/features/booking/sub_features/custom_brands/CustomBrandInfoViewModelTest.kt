package com.marriott.mrt.v10.features.booking.sub_features.custom_brands

import com.marriott.mrt.R
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.features.booking.sub_features.custom_brands.view_model.CustomBrandAnalytics
import com.marriott.mrt.v10.features.booking.sub_features.custom_brands.view_model.CustomBrandInfoEvents
import com.marriott.mrt.v10.features.booking.sub_features.custom_brands.view_model.CustomBrandInfoState
import com.marriott.mrt.v10.features.booking.sub_features.custom_brands.view_model.CustomBrandInfoViewModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Test

class CustomBrandInfoViewModelTest :
        MarriottBaseViewModelTest<CustomBrandInfoState, CustomBrandInfoEvents, CustomBrandInfoViewModel>() {

    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val customBrandAnalytics: CustomBrandAnalytics = mockk(relaxed = true)

    override fun viewModelProvider(): CustomBrandInfoViewModel = CustomBrandInfoViewModel(
        configRepository,
        customBrandAnalytics
    )

    @Before
    override fun setup() {
        setupConfigMock()
    }

    @Test
    fun `given we display the custom brand info fragment, when we load the view, then we should see data corresponding to the selected property custom brand`() {
        setupViewModel()

        viewModel.initializeCustomBrandInfo("SN", "Room list", true)

        currentState.headerTextResource isEqualTo R.string.SONDER_HEADER
        currentState.subheaderTextResource isEqualTo R.string.SONDER_SUB_HEADER
    }

    @Test
    fun `given we display the custom brand info fragment, when we tap the close button, then the view should be dismissed`() {
        setupViewModel()

        viewModel.initializeCustomBrandInfo("SN", "Room list", true)

        viewModel.onDismiss()

        verifyEvent(CustomBrandInfoEvents.Dismiss)
    }

    @Test
    fun `given we display the custom brand info fragment, when we tap the property details button, then we should navigate to hotel details`() {
        setupViewModel()

        viewModel.initializeCustomBrandInfo("SN", "Room list", true)

        viewModel.onViewPropertyDetails()

        verifyEvent(CustomBrandInfoEvents.NavigateToHotelDetails)
    }

    private fun setupConfigMock() {
        coEvery { configRepository.config() } returns flowOf(
                defaultData(ConfigModel::class).copy(customBrands = listOf("SN"))
        )
    }
}
