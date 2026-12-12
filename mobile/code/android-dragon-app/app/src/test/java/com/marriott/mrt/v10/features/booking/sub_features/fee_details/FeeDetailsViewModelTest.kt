package com.marriott.mrt.v10.features.booking.sub_features.fee_details

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.features.booking.sub_features.fee_details.view_model.FeeDetailsEvents
import com.marriott.mrt.v10.features.booking.sub_features.fee_details.view_model.FeeDetailsState
import com.marriott.mrt.v10.features.booking.sub_features.fee_details.view_model.FeeDetailsViewModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class FeeDetailsViewModelTest : MarriottBaseViewModelTest<FeeDetailsState, FeeDetailsEvents, FeeDetailsViewModel>() {

    private val propertyRepo: PropertyRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val propertyInfoState: MRTModelState<PropertyInfoModel> = mockk(relaxed = true)

    override fun viewModelProvider(): FeeDetailsViewModel = FeeDetailsViewModel(
            propertyRepository = propertyRepo,
            contentResolver = contentResolver
    )

    @Test
    fun `initial state check`() {
        setupViewModel()
        val list = viewModel.buildInitialState().feeDetails
        list isEqualTo null
    }

    @Test
    fun `verify fee details loaded with destination fee`() {
        val propertyCode = "abc"
        val title = "Destination Fee"

        every { propertyInfoState.observe(any(), any()) } returns flowOf(
                LoadingState.Success(
                        FakeModels.propertyInfoModel(
                                destinationFeeText = "Item 1 | Item 2, Item 3"
                        )
                )
        )
        coEvery { propertyRepo.getPropertyInformation(propertyCode = propertyCode) } returns propertyInfoState

        coEvery { contentResolver.getString(R.string.MANDATORY_FEE_DESTINATION_FEE) } returns title

        setupViewModel()

        viewModel.initializeFeeDetails(propertyCode)

        viewModel.viewState.value?.feeDetails?.forEach { feeDetail ->
            feeDetail.title isEqualTo title
            feeDetail.bullets.size isEqualTo 3
            feeDetail.bullets[0].featureBulletDetailText isEqualTo "Item 1"
            feeDetail.bullets[1].featureBulletDetailText isEqualTo "Item 2"
            feeDetail.bullets[2].featureBulletDetailText isEqualTo "Item 3"
        }
    }

    @Test
    fun `verify fee details loaded with resort fee`() {
        val propertyCode = "abc"
        val title = "Resort Fee"

        every { propertyInfoState.observe(any(), any()) } returns flowOf(
                LoadingState.Success(
                        FakeModels.propertyInfoModel(
                                resortFeeText = "Item 1 | Item 2, Item 3"
                        )
                )
        )
        coEvery { propertyRepo.getPropertyInformation(propertyCode = propertyCode) } returns propertyInfoState

        coEvery { contentResolver.getString(R.string.MANDATORY_FEE_RESORT_FEE) } returns title

        setupViewModel()

        viewModel.initializeFeeDetails(propertyCode)

        viewModel.viewState.value?.feeDetails?.forEach { feeDetail ->
            feeDetail.title isEqualTo title
            feeDetail.bullets.size isEqualTo 3
            feeDetail.bullets[0].featureBulletDetailText isEqualTo "Item 1"
            feeDetail.bullets[1].featureBulletDetailText isEqualTo "Item 2"
            feeDetail.bullets[2].featureBulletDetailText isEqualTo "Item 3"
        }
    }

    @Test
    fun `verify fee details loaded with surcharge ordinance fee`() {
        val propertyCode = "abc"
        val title = "Surcharge for Ordinance Costs"
        val description = "Surcharge for Ordinance Costs"

        every { propertyInfoState.observe(any(), any()) } returns flowOf(
                LoadingState.Success(
                        FakeModels.propertyInfoModel(
                                surchargeOrdinanceCostText = description
                        )
                )
        )
        coEvery { propertyRepo.getPropertyInformation(propertyCode = propertyCode) } returns propertyInfoState

        coEvery { contentResolver.getString(R.string.MANDATORY_FEE_SURCHARGE_ORDINANCE_FEE) } returns title

        setupViewModel()

        viewModel.initializeFeeDetails(propertyCode)

        viewModel.viewState.value?.feeDetails?.forEach { feeDetail ->
            feeDetail.title isEqualTo title
            feeDetail.description isEqualTo description
        }
    }

    @Test
    fun `verify fee details loaded with default fee`() {
        val propertyCode = "abc"
        val description = "We’re having trouble getting this information. Please try again later."

        every { propertyInfoState.observe(any(), any()) } returns flowOf(
                LoadingState.Success(
                        FakeModels.propertyInfoModel()
                )
        )
        coEvery { propertyRepo.getPropertyInformation(propertyCode = propertyCode) } returns propertyInfoState

        coEvery { contentResolver.getString(R.string.GENERAL_RETRY_MESSAGE) } returns description

        setupViewModel()

        viewModel.initializeFeeDetails(propertyCode)

        viewModel.viewState.value?.feeDetails?.forEach { feeDetail ->
            feeDetail.description isEqualTo description
        }
    }

    @Test
    fun `verify fee details loaded with multiple fees`() {
        val propertyCode = "abc"
        val resortTitle = "Resort Fee"
        val destinationTitle = "Destination Fee"
        val surchargeOrdinanceCostTitle = "Surcharge for Ordinance Costs"
        val surchargeOrdinanceCostText = "Surcharge for Ordinance Costs"

        every { propertyInfoState.observe(any(), any()) } returns flowOf(
                LoadingState.Success(
                        FakeModels.propertyInfoModel(
                                destinationFeeText = "Item 1 | Item 2, Item 3",
                                resortFeeText = "Item 1 | Item 2, Item 3",
                                surchargeOrdinanceCostText = surchargeOrdinanceCostText
                        )
                )
        )
        coEvery { propertyRepo.getPropertyInformation(propertyCode = propertyCode) } returns propertyInfoState

        coEvery { contentResolver.getString(R.string.MANDATORY_FEE_RESORT_FEE) } returns resortTitle

        coEvery { contentResolver.getString(R.string.MANDATORY_FEE_DESTINATION_FEE) } returns destinationTitle

        coEvery {
            contentResolver.getString(R.string.MANDATORY_FEE_SURCHARGE_ORDINANCE_FEE)
        } returns surchargeOrdinanceCostTitle

        setupViewModel()

        viewModel.initializeFeeDetails(propertyCode)

        val feeDetails = viewModel.viewState.value?.feeDetails

        val destinationFeeDetail = feeDetails!![0]
        destinationFeeDetail.title isEqualTo destinationTitle
        destinationFeeDetail.bullets.size isEqualTo 3
        val destinationBullets = destinationFeeDetail.bullets
        destinationBullets[0].featureBulletDetailText isEqualTo "Item 1"
        destinationBullets[1].featureBulletDetailText isEqualTo "Item 2"
        destinationBullets[2].featureBulletDetailText isEqualTo "Item 3"

        val resortFeeDetail = feeDetails[1]
        resortFeeDetail.title isEqualTo resortTitle
        resortFeeDetail.bullets.size isEqualTo 3
        val resortBullets = resortFeeDetail.bullets
        resortBullets[0].featureBulletDetailText isEqualTo "Item 1"
        resortBullets[1].featureBulletDetailText isEqualTo "Item 2"
        resortBullets[2].featureBulletDetailText isEqualTo "Item 3"

        val laCountyFeeDetail = feeDetails[2]
        laCountyFeeDetail.title isEqualTo surchargeOrdinanceCostTitle
        laCountyFeeDetail.description isEqualTo surchargeOrdinanceCostText

    }

    @Test
    fun `verify basic events`() {
        setupViewModel()
        viewModel.onBackClicked()
        viewModel.onCloseButtonClicked()

        verifyEvent(FeeDetailsEvents.NavigateBack, exactly = 2)
    }
}
