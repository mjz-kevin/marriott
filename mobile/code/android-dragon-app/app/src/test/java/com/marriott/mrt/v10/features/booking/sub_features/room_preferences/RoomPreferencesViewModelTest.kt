package com.marriott.mrt.v10.features.booking.sub_features.room_preferences

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ReviewResScreenTimer.TRANSACTION_REVIEW_RES_TIMER
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationModel
import com.marriott.mrt.v10.core.persistence.models.carts.CartModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductExtrasModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.persistence.models.search.TravelerDetailsModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.carts.CartsRepository
import com.marriott.mrt.v10.core.repositories.products.ProductsRepository
import com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.RoomPreferencesAnalytics
import com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.RoomPreferencesEvents
import com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.RoomPreferencesIntent
import com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.RoomPreferencesState
import com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.RoomPreferencesViewModel
import com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.adapter_model.RoomPreferencesAllRoomsTileItem
import com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.adapter_model.RoomPreferencesRoomTileItem
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verifyOrder
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.util.concurrent.TimeUnit

class RoomPreferencesViewModelTest : MarriottBaseTest() {

    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val productsRepository: ProductsRepository = mockk(relaxed = true)
    private val cartsRepository: CartsRepository = mockk(relaxed = true)
    private val analytics: RoomPreferencesAnalytics = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val eventObserver: (RoomPreferencesEvents) -> Unit = mockk(relaxed = true)

    private lateinit var viewModel: RoomPreferencesViewModel

    private val currentState: RoomPreferencesState
        get() = viewModel.currentState

    private val petFriendlyRoomAddOn = defaultData<RoomAddOn>().copy(
            id = "P8",
            description = "Pet-friendly room",
    )

    @Before
    override fun setup() {
        super.setup()
        CrashReporter.startTransaction(TRANSACTION_REVIEW_RES_TIMER)
    }

    @After
    fun cleanup() {
        CrashReporter.endTransaction(TRANSACTION_REVIEW_RES_TIMER)
    }

    @Test
    fun `verify basic events`() {
        setupInitFlow()
        setupViewModel()
        viewModel.processIntent(RoomPreferencesIntent.OnBackClicked)
        verifyEvents(RoomPreferencesEvents.NavigateBack)
    }

    @Test
    fun `GIVEN user has made no changes WHEN save button is clicked THEN no update cart or update BookingModel occurs`() {
        setupInitFlow()
        setupViewModel()
        awaitStateVerify {
            it.sections.isNotEmpty()
        }
        currentState.isSaveButtonLoading.isFalse()
        viewModel.processIntent(RoomPreferencesIntent.OnSaveClicked)
        coVerify(exactly = 0) { cartsRepository.updateCartAddOns(any()) }
        coVerify(exactly = 0) { bookingRepository.updateReservation(any()) }
        currentState.isSaveButtonLoading.isTrue()
        verifyEvents(RoomPreferencesEvents.NavigateBack)
    }

    @Test
    fun `verify on default tab state`() {
        setupInitFlow(3)
        setupViewModel()
        awaitStateVerify {
            ((it.roomItems.size) > 0).isTrue()
        }
    }

    @Test
    fun `verify on tab state after clicking`() {
        setupInitFlow(3)
        setupViewModel()
        awaitStateVerify {
            ((it.roomItems.size) > 0).isTrue()
        }

        viewModel.onAllRoomsButtonClicked()

        awaitStateVerify {
            ((it.roomItems.size) > 0).isTrue()
            it.roomItems.forEach { item ->
                (item as? RoomPreferencesAllRoomsTileItem)?.let { tile ->
                    tile.isDisabled.value isEqualTo false
                }
                (item as? RoomPreferencesRoomTileItem)?.let { tile ->
                    tile.isEnabled.value isEqualTo false
                }
            }
        }
    }

    @Test
    fun `verify on tab state after clicking another room`() {
        setupInitFlow(3)
        setupViewModel()
        awaitStateVerify {
            ((it.roomItems.size) > 0).isTrue()
        }

        viewModel.onAllRoomsButtonClicked()
        viewModel.onRoomTileClicked(3)

        awaitStateVerify {
            ((it.roomItems.size) > 0).isTrue()
            it.roomItems.forEachIndexed { i, item ->
                (item as? RoomPreferencesAllRoomsTileItem)?.let { tile ->
                    tile.isDisabled.value isEqualTo true
                }
                (item as? RoomPreferencesRoomTileItem)?.let { tile ->
                    if (i == 3) {
                        tile.isEnabled.value isEqualTo true
                    } else {
                        tile.isEnabled.value isEqualTo false
                    }
                    tile.isClickable.value isEqualTo true
                }
            }
        }
    }

    private fun setupViewModel() {
        viewModel = RoomPreferencesViewModel(
                productsRepository = productsRepository,
                cartsRepository = cartsRepository,
                bookingRepository = bookingRepository,
                contentResolver = contentResolver,
                analytics = analytics,
        )
        testScope.launch {
            viewModel.events.collect { eventObserver(it) }
        }
    }

    private fun verifyEvents(vararg events: RoomPreferencesEvents) {
        verifyOrder {
            events.forEach { eventObserver.invoke(it) }
        }
    }

    private fun awaitStateVerify(
            time: Long = 2,
            timeUnit: TimeUnit = TimeUnit.SECONDS,
            verify: (RoomPreferencesState) -> Unit,
    ) {
        val deadline = System.currentTimeMillis() + timeUnit.toMillis(time)
        var lastError: AssertionError? = null
        while (System.currentTimeMillis() < deadline) {
            try {
                verify(viewModel.currentState)
                return
            } catch (error: AssertionError) {
                lastError = error
                Thread.sleep(50)
            }
        }
        throw lastError ?: AssertionError("State verification timed out")
    }

    private fun setupInitFlow(numberOfRooms: Int = 1, selectedAddOns: List<RoomAddOn>? = null) {
        every { productsRepository.getProductExtras(any(), any()) } returns mockModelStateSuccess(
                defaultData<ProductExtrasModel>().copy(
                        addOns = listOf(
                                petFriendlyRoomAddOn,
                                defaultData<RoomAddOn>().copy(
                                        id = "C2", description = "Crib or pack and play",
                                ),
                                defaultData<RoomAddOn>().copy(
                                        id = "B5", description = "Feather free room",
                                ),
                                defaultData<RoomAddOn>().copy(
                                        id = "R1", description = "Rollaway bed",
                                ),
                        ),
                ),
        )

        every { bookingRepository.booking() } returns flowOf(
                BookingModel(
                        search = SearchModel(
                                travelerDetails = TravelerDetailsModel(
                                        numberOfRooms = numberOfRooms,
                                ),
                        ),
                        staging = SearchModel(
                                travelerDetails = TravelerDetailsModel(
                                        numberOfRooms = numberOfRooms,
                                ),
                        ),
                        reservation = ReservationModel(
                                roomAddOns = selectedAddOns ?: emptyList(),
                        ),
                ),
        )
        coEvery { bookingRepository.updateReservation(any()) } returns Unit
        coEvery { cartsRepository.updateCartAddOns(any()) } returns LoadingState.Success(
                defaultData<CartModel>(),
        )
        every {
            contentResolver.getString(any())
        } returns "String"
    }
}
