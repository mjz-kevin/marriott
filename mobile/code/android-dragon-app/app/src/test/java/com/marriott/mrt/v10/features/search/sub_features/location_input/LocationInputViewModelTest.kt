package com.marriott.mrt.v10.features.search.sub_features.location_input

import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.location.LocationManager
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.search.AreaModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.properties.PreLoadPropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.ratetype.RateTypeRepository
import com.marriott.mrt.v10.core.repositories.rooms_rates.RoomRateRepository
import com.marriott.mrt.v10.core.repositories.search.PickUpWhereYouLeftOffRepository
import com.marriott.mrt.v10.core.repositories.search.RecentBookingSearchRepository
import com.marriott.mrt.v10.core.repositories.search.RecentViewedRepository
import com.marriott.mrt.v10.core.repositories.search.SearchRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import com.marriott.mrt.v10.features.booking.common.SearchResultsUtils
import com.marriott.mrt.v10.features.booking.sub_features.search_location.view_model.SearchLocationAnalytics
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.CityPickListAnalytics
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.LocationInputAnalytics
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.LocationInputEvents
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.LocationInputState
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.LocationInputViewModel
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.utils.mockModelStateError
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Test
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
class LocationInputViewModelTest @Inject constructor() :
    MarriottBaseViewModelTest<LocationInputState, LocationInputEvents, LocationInputViewModel>() {

    private val bookingRepository: BookingRepository = mockk()
    private val searchRepository: SearchRepository = mockk()
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val tripsContentProvider: TripsContentProvider = mockk(relaxed = true)
    private val locationManager: LocationManager = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val pickUpWhereYouLeftOffRepository: PickUpWhereYouLeftOffRepository = mockk(relaxed = true)
    private val tripsRepository: TripsRepository = mockk(relaxed = true)

    private val recentBookingSearchRepository: RecentBookingSearchRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val preLoadPropertyRepository: PreLoadPropertyRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val recentViewedRepository: RecentViewedRepository = mockk(relaxed = true)
    private val searchLocationAnalytics: SearchLocationAnalytics = mockk(relaxed = true)
    private val analytics: LocationInputAnalytics = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val searchResultsUtils: SearchResultsUtils = mockk(relaxed = true)
    private val cityPickListAnalytics: CityPickListAnalytics = mockk(relaxed = true)

    private val roomRateRepository: RoomRateRepository = mockk(relaxed = true)
    private val rateTypeRepository: RateTypeRepository = mockk(relaxed = true)
    private val dttBookingUtils: DTTBookingUtils = mockk(relaxed = true)

    override fun viewModelProvider() = LocationInputViewModel(
        bookingRepository,
        searchRepository,
        contentResolver,
        tripsContentProvider,
        pickUpWhereYouLeftOffRepository,
        propertyRepository,
        tripsRepository,
        roomRateRepository,
        rateTypeRepository,
        dttBookingUtils,
        preLoadPropertyRepository,
        configRepository,
        analytics,
        searchLocationAnalytics,
        authManager,
        locationManager,
        dateResolver,
        recentBookingSearchRepository,
        recentViewedRepository,
        featureFlagRepository,
        searchResultsUtils,
        cityPickListAnalytics
    )

    @Before
    fun setUpMocks() {
        every { configRepository.config() } returns flowOf(DataDefaults.defaultData<ConfigModel>())
    }

    @Test
    fun `initial state`() {
        every { recentViewedRepository.getRecentViewedPropertyIdsFlow() } returns flowOf(emptyList())
        every {
            bookingRepository.booking()
        } returns flowOf(
            BookingModel()
        )

        every {
            propertyRepository.getPropertyInformation(
                propertyCodeList = any(), sortOrderList = any(), sort = any()
            )
        } returns mockModelStateError()

        setupViewModel()

        currentState.searchQuery.isEmpty().isTrue()
    }

    @Test
    fun `given a user is done searching when a user clicks cancel then they navigate back`() {
        every { recentViewedRepository.getRecentViewedPropertyIdsFlow() } returns flowOf(emptyList())
        every {
            bookingRepository.booking()
        } returns flowOf(
            BookingModel()
        )

        every {
            propertyRepository.getPropertyInformation(
                propertyCodeList = any(), sortOrderList = any(), sort = any()
            )
        } returns mockModelStateError()

        setupViewModel()

        viewModel.onCancelSearchClicked()

        verifyEvents(LocationInputEvents.OnCancelSearch)
    }

    @Test
    fun `given a user enters a query when the user hits the clear button then the text is cleared`() {
        val stubbedSelectedPropertyModel = DataDefaults.defaultData<SelectedPropertyModel>().copy(
            propertyName = "Marriott Marquis San Diego"
        )

        every { recentViewedRepository.getRecentViewedPropertyIdsFlow() } returns flowOf(emptyList())
        every {
            bookingRepository.booking()
        } returns flowOf(
            BookingModel(
                search = SearchModel(
                    AreaModel(
                        property = stubbedSelectedPropertyModel
                    )
                )
            )
        )

        every {
            propertyRepository.getPropertyInformation(
                propertyCodeList = any(), sortOrderList = any(), sort = any()
            )
        } returns mockModelStateError()

        setupViewModel()

        viewModel.onLocationInputQueryTextChanged("Marriott Marquis San Diego")

        viewModel.onClearQueryTextClicked()

        currentState.searchQuery.isEmpty() isEqualTo true
    }

}
