package com.marriott.mrt.v10.features.trips.sub_features.customize_your_stay.view_model

import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isInstanceOf
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProductTypeEnum
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.features.trips.common.usecases.ModifyTripNonRoomProductsUseCase
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem
import com.marriott.mrt.v10.utils.FakeModels
import com.marriott.mrt.v10.utils.mockCustomerModelStateSuccess
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.flow.flowOf
import org.junit.After
import org.junit.Before
import org.junit.Test

class CustomizeYourStayViewModelTest :
    MarriottBaseViewModelTest<CustomizeYourStayState, CustomizeYourStayEvents, CustomizeYourStayViewModel>() {

    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val modifyTripUseCase: ModifyTripNonRoomProductsUseCase = mockk(relaxed = true)
    private val confirmationNumber = "confirmationNumber"
    private val propertyCode = "DALTX"
    private val brandCode = "MR"

    // build mock NRPs from enum values
    private val defaultAllNrps: List<NonRoomProduct> = NonRoomProductTypeEnum.entries.map {
        DataDefaults.defaultData<NonRoomProduct>()
                .copy( // TODO: add a dummy fee amount here for the mocks
                        id = it.inventoryTypeCode,
                        name = it.name,
                        inventoryTypeCode = it.inventoryTypeCode
                )
    }

    override fun viewModelProvider(): CustomizeYourStayViewModel = CustomizeYourStayViewModel(
            tripsRepository = tripsRepository,
            contentResolver = contentResolver,
            configRepository = configRepository,
            modifyTripUseCase = modifyTripUseCase
    )

    @Before
    fun setUp() {
        super.setup()
        clearAllMocks()
        unmockkAll()
    }

    @After
    override fun tearDown() {
        clearAllMocks()
        unmockkAll()
        super.tearDown()
    }

    @Test
    fun `Given when view model starts up then the skeleton loader loads up`() {
        setupViewModel()
        val list = viewModel.buildInitialState().nrpCardList
        list.size isEqualTo 3
        list.forEach {
            it isInstanceOf SkeletonLoaderItem::class.java
        }
    }

    @Test
    fun `Given the user dismisses the modal, then the modal closes`() {
        setupViewModel()
        viewModel.onBackClicked()
        verifyEvent(CustomizeYourStayEvents.NavigateUp)
    }

    @Test
    fun `Given the init is called Available NRPs are loaded to the state correctly`() {
        setupViewModel()
        mockTripDetailsModel(
                FakeModels.tripDetailsMock().copy(
                        nonRoomProductsAvailable = defaultAllNrps,
                )
        )
        viewModel.init(
                confirmationNumber = confirmationNumber,
                propertyCode = propertyCode,
                brandCode = brandCode
        )

        currentState.availableNRPs.size isEqualTo defaultAllNrps.size
        currentState.nrpCardList.forEachIndexed { index, genericItem ->
            currentState.availableNRPs[index] isEqualTo defaultAllNrps[index]
        }
    }

    @Test
    fun `Given when a Pet nrp is displayed then the user clicks on link and navigate to web url`() {
        val nativeAppLink = "https://Marriott"
        val configModel = FakeModels.configModel(
                primaryKey = ConfigModelKeys.KEY_PET_POLICY_MARRIOTT_URL
        )
        coEvery { configRepository.config() } returns flowOf(configModel)
        mockkStatic(ConfigModel::getFullMobileNativeAppLink)
        every { configModel.getFullMobileNativeAppLink(any(), any()) } returns nativeAppLink

        setupViewModel()
        viewModel.onPetLinkClicked()

        verifyEvent(CustomizeYourStayEvents.NavigateToWebView(nativeAppLink))
    }

    private fun mockTripDetailsModel(tripDetailsModel: TripDetailsModel) {
        every {
            tripsRepository.getTripDetails(
                    confirmationNumber
            )
        } returns mockCustomerModelStateSuccess(
                tripDetailsModel
        )
    }
}
