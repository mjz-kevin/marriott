package com.marriott.mrt.v10.features.booking.sub_features.customize_your_stay

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isInstanceOf
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationModel
import com.marriott.mrt.v10.core.persistence.models.booking.RoomRateModel
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.carts.CartModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProductTypeEnum
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductExtrasModel
import com.marriott.mrt.v10.core.persistence.models.search.AreaModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.carts.CartsRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.products.ProductsRepository
import com.marriott.mrt.v10.features.booking.sub_features.customize_your_stay.view_model.CustomizeYourStayEvents
import com.marriott.mrt.v10.features.booking.sub_features.customize_your_stay.view_model.CustomizeYourStayState
import com.marriott.mrt.v10.features.booking.sub_features.customize_your_stay.view_model.CustomizeYourStayViewModel
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.slot
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Test

class CustomizeYourStayViewModelTest :
    MarriottBaseViewModelTest<
            CustomizeYourStayState,
            CustomizeYourStayEvents,
            CustomizeYourStayViewModel
            >() {

    private val bookingRepository: BookingRepository = mockk()
    private val productsRepository: ProductsRepository = mockk()
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val cartsRepository: CartsRepository = mockk()
    private val configRepository: ConfigRepository = mockk(relaxed = true)

    private val allNrpsState: MRTModelState<ProductExtrasModel> = mockk()
    private val noNrpsState: MRTModelState<ProductExtrasModel> = mockk()

    // build mock NRPs from enum values
    private val defaultAllNrps: List<NonRoomProduct> = NonRoomProductTypeEnum.entries.map {
        DataDefaults.defaultData<NonRoomProduct>()
                .copy( // TODO: add a dummy fee amount here for the mocks
                        id = it.inventoryTypeCode,
                        name = it.name,
                        inventoryTypeCode = it.inventoryTypeCode
                )
    }

    private val defaultBookingModel = DataDefaults.defaultData<BookingModel>().copy(
            roomRate = DataDefaults.defaultData<RoomRateModel>().copy(
                    productId = "defaultAllNrps"
            ),
            search = DataDefaults.defaultData<SearchModel>().copy(
                    area = DataDefaults.defaultData<AreaModel>().copy(
                            property = DataDefaults.defaultData<SelectedPropertyModel>()
                                    .copy(propertyCode = "def")
                    )
            )
    )

    override fun viewModelProvider(): CustomizeYourStayViewModel = CustomizeYourStayViewModel(
            bookingRepository = bookingRepository,
            productsRepository = productsRepository,
            contentResolver = contentResolver,
            cartsRepository = cartsRepository,
            configRepository = configRepository
    )

    @Before
    override fun setup() {
        // default product extras mock returns all NRPs available
        coEvery { allNrpsState.observe(any(), any()) } returns flowOf(
                LoadingState.Success(
                        DataDefaults.defaultData<ProductExtrasModel>()
                                .copy(nonRoomProducts = defaultAllNrps)
                )
        )
        coEvery {
            productsRepository.getProductExtras(
                    productId = "defaultAllNrps",
                    propertyId = any()
            )
        } returns allNrpsState

        // default NO NRPs product extras mock returns NO NRPs
        coEvery { noNrpsState.observe(any(), any()) } returns flowOf(
                LoadingState.Success(
                        DataDefaults.defaultData<ProductExtrasModel>()
                                .copy(nonRoomProducts = emptyList())
                )
        )

        coEvery {
            productsRepository.getProductExtras(
                    productId = "noNRPs",
                    propertyId = any()
            )
        } returns noNrpsState

        // default BookingModel has NO NRPs selected
        every { bookingRepository.booking() } returns flowOf(defaultBookingModel)

        // writes to BookingModel don't do anything
        coEvery { bookingRepository.saveToDisk(any()) } returns Unit
        val lambdaCapture = slot<ReservationModel.() -> ReservationModel>()
        coEvery {
            bookingRepository.updateReservation(capture(lambdaCapture))
        } just Runs
    }

    @Test
    fun `Given when view model starts up then the skeleton loader loads up`() {
        setupViewModel()
        val list = viewModel.buildInitialState().nrpCardList
        list.size isEqualTo 0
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

    @Test
    fun `GIVEN productExtras successfully returns NRPs WHEN VM is initialized THEN viewState will have a card displayed for each NRP`() {
        setupViewModel()

        currentState.availableNRPs.size isEqualTo defaultAllNrps.size

        // verify each card on UI shown matches the NRPs provided to mocks
        currentState.nrpCardList.forEachIndexed { index, genericItem ->
            currentState.availableNRPs[index] isEqualTo defaultAllNrps[index]
        }
    }

    @Test
    fun `GIVEN user selects an NRP AND existingCart is null WHEN user clicks continue button THEN BookingModel is updated AND user is navigated to ReviewRes`() {
        // GIVEN - mocks
        every { cartsRepository.getExistingCart() } returns null
        coEvery { cartsRepository.updateCartNonRoomProducts(any()) } returns null

        setupViewModel() // initialize VM

        // user clicks continue button
        viewModel.goToReviewReservation()
        currentState.isLoading.isTrue()

        // booking.reservation is updated
        val lambdaCapture = slot<ReservationModel.() -> ReservationModel>()
        coVerify { bookingRepository.updateReservation(capture(lambdaCapture)) }

        // update cart NEVER called
        coVerify(exactly = 0) { cartsRepository.updateCartNonRoomProducts(any()) }

        // user is navigated to ReviewRes
        coVerify { bookingRepository.saveToDisk(any()) }
        verifyEvent(CustomizeYourStayEvents.NavigateToReviewReservation)
    }

    @Test
    fun `Given when the cart is not null then update cart and then update booking`() {
        // Define a cartModel to test with
        val cartModel = DataDefaults.defaultData<CartModel>().copy(
                id = "cart1",
                lineItemGroupId = "1"
        )

        every { cartsRepository.getExistingCart() } returns cartModel
        coEvery { cartsRepository.updateCartNonRoomProducts(any()) } returns LoadingState.Success(cartModel)

        setupViewModel()

        viewModel.goToReviewReservation()

        currentState.isLoading.isTrue()

        verifyEvent(CustomizeYourStayEvents.NavigateUp)

        coVerify(exactly = 0) { cartsRepository.updateCartNonRoomProducts(any()) }

        coVerify(exactly = 0) { bookingRepository.saveToDisk(any()) }
        verifyEvent(CustomizeYourStayEvents.NavigateUp)
    }

    // TODO: UT for if a non-pet NRP was already selected (aka in BookingModel) then the card.isSelected initializes selected
    // TODO: UT for if user is searching with Pets then the pet NRP is pre-selected by default
}
