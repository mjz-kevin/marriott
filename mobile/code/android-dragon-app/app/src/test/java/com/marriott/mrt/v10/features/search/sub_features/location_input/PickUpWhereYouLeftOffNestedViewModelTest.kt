package com.marriott.mrt.v10.features.search.sub_features.location_input

import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseNestedViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.search.PickUpWhereYouLeftOffModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.ratetype.RateTypeRepository
import com.marriott.mrt.v10.core.repositories.rooms_rates.RoomRateRepository
import com.marriott.mrt.v10.core.repositories.search.PickUpWhereYouLeftOffRepository
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.PickUpWhereYouLeftOffActions
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.PickUpWhereYouLeftOffNestedViewModel
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.PickUpWhereYouLeftOffState
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Test

class PickUpWhereYouLeftOffNestedViewModelTest : MarriottBaseNestedViewModelTest<PickUpWhereYouLeftOffState, PickUpWhereYouLeftOffNestedViewModel>() {
    private val actions: PickUpWhereYouLeftOffActions = mockk(relaxed = true)
    private val tripsContentProvider: TripsContentProvider = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val pickUpWhereYouLeftOffRepository: PickUpWhereYouLeftOffRepository = mockk()
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val roomRateRepository: RoomRateRepository = mockk(relaxed = true)
    private val rateTypeRepository: RateTypeRepository = mockk(relaxed = true)
    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val dttBookingUtils: DTTBookingUtils = mockk(relaxed = true)

    private val customerId = "12345"

    override fun viewModelProvider(): PickUpWhereYouLeftOffNestedViewModel {
        every {
            actions.nestedScope
        } returns testScope
        return PickUpWhereYouLeftOffNestedViewModel(
                contentResolver = contentResolver,
                tripsContentProvider = tripsContentProvider,
                pickUpWhereYouLeftOffRepository = pickUpWhereYouLeftOffRepository,
                propertyRepository = propertyRepository,
                dateResolver = dateResolver,
                rateTypeRepository = rateTypeRepository,
                bookingRepository = bookingRepository,
                dttBookingUtils = dttBookingUtils,
                roomRateRepository = roomRateRepository,
                actions = actions
        )
    }

    @Before
    fun setUp() {
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.PICK_UP_WHERE_YOU_LEFT_OFF_SEARCH_FEATURE) } returns true
        coEvery { authManager.customerIdOrEmpty } returns customerId
    }

    @Test
    fun `initial state check`() {
        setupViewModel()

        viewModel.getLayoutId() isEqualTo -1
        currentState.puwyloTileItems.isEmpty() isEqualTo true
    }

    @Test
    fun `given puwylo tile items should be shown on location input, when the tile item is created, then it will contain the puwylo tile item`() {
        val propertyInfoModel =
                DataDefaults.defaultData<PropertyInfoModel>().copy(
                    propertyCode = "MIAJW"
                )

        val puwyloModel =
                DataDefaults.defaultData<PickUpWhereYouLeftOffModel>().copy(propertyCode = "MIAJW")

        coEvery {
            propertyRepository.getPropertyInformationFromDB(puwyloModel.propertyCode)
        } returns propertyInfoModel

        coEvery { pickUpWhereYouLeftOffRepository.getPickUpWhereYouLeftOffFlow() } returns flowOf(
                puwyloModel
        )

        setupViewModel()

        viewModel.buildInitialState()

        coVerify {
            pickUpWhereYouLeftOffRepository.getPickUpWhereYouLeftOffFlow()
            propertyRepository.getPropertyInformationFromDB(puwyloModel.propertyCode)
        }
        currentState.puwyloTileItems.isEmpty() isEqualTo false

    }
}
