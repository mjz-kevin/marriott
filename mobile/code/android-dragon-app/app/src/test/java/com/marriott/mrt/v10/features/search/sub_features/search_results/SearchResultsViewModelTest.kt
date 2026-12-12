package com.marriott.mrt.v10.features.search.sub_features.search_results

import android.content.res.Resources
import android.util.DisplayMetrics
import com.marriott.mrt.MainApplication
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.awaitThenVerify
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isInstanceOf
import com.marriott.mrt.v10.core.location.LocationManager
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.core.persistence.models.filter.FilterBrand
import com.marriott.mrt.v10.core.persistence.models.filter.FilterSortOrder
import com.marriott.mrt.v10.core.persistence.models.filter.UserFiltersModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.filter.FilterRepository
import com.marriott.mrt.v10.core.repositories.lowest_available_rate.LARRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.search.RecentBookingSearchRepository
import com.marriott.mrt.v10.core.repositories.search.RecentViewedRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.booking.common.MGPSearchUtils
import com.marriott.mrt.v10.features.booking.common.ReservationUtils
import com.marriott.mrt.v10.features.booking.common.SearchResultsUtils
import com.marriott.mrt.v10.features.booking.sub_features.category_search.CategorySearchUtils
import com.marriott.mrt.v10.features.booking.sub_features.mandatory_fees.MandatoryFeesUtils
import com.marriott.mrt.v10.features.booking.sub_features.search_options.view_model.SearchOptionsAnalytics
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.SearchResultsAnalytics
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.SearchResultsEvents
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.SearchResultsState
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.SearchResultsTracker
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.SearchResultsViewModel
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model.SearchResultsTileItemSkeleton
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.junit.Before
import org.junit.Test

class SearchResultsViewModelTest :
    MarriottBaseViewModelTest<SearchResultsState, SearchResultsEvents, SearchResultsViewModel>() {

    private val applicationScope: CoroutineScope = mockk(relaxed = true)
    private val bookingRepository: BookingRepository = mockk(relaxed = false)
    private val larRepository: LARRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val recentViewedRepository: RecentViewedRepository = mockk(relaxed = true)
    private val recentBookingSearchRepository: RecentBookingSearchRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val tripsContentProvider: TripsContentProvider = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val analytics: SearchResultsAnalytics = mockk(relaxed = true)
    private val tracker: SearchResultsTracker = mockk(relaxed = true)
    private val searchOptionsAnalytics: SearchOptionsAnalytics = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val brandInfo: BrandInfo = mockk(relaxed = true)
    private val mandatoryFeesUtils: MandatoryFeesUtils = mockk(relaxed = true)
    private val locationManager: LocationManager = mockk(relaxed = true)
    private val searchResultsUtils: SearchResultsUtils = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val wishlistRepository: WishlistRepository = mockk(relaxed = true)
    private val filterRepository: FilterRepository = mockk(relaxed = true)
    private val categorySearchUtils: CategorySearchUtils = mockk(relaxed = true)
    private val mainApplication: MainApplication = mockk(relaxed = true)
    private val resources: Resources = mockk(relaxed = true)
    private val displayMetrics: DisplayMetrics = mockk(relaxed = true)
    private val reservationUtils: ReservationUtils = mockk(relaxed = true)

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun viewModelProvider(): SearchResultsViewModel =
        SearchResultsViewModel(
            applicationScope, bookingRepository, larRepository, propertyRepository,
            recentViewedRepository, recentBookingSearchRepository, userRepository,
            authManager, contentResolver, dateResolver, analytics, tracker,
            featureFlagRepository, brandInfo, mandatoryFeesUtils, locationManager,
            searchResultsUtils, configRepository, wishlistRepository, filterRepository,
            categorySearchUtils, searchOptionsAnalytics, UnconfinedTestDispatcher()
        )

    val testCustomerId = "testCustomerId"

    @Before
    fun setUp() {
        mockkObject(MainApplication)
        every { MainApplication.instance } returns mainApplication
        every { MainApplication.getInstance() } returns mainApplication
        every { mainApplication.resources } returns resources
        every { resources.displayMetrics } returns displayMetrics
        every { authManager.customerIdFlow } returns flowOf(testCustomerId)
        every { authManager.customerIdOrEmpty } returns testCustomerId

        coEvery { bookingRepository.updateSearch(any()) } returns Unit
        coEvery { bookingRepository.updateBooking(any()) } returns Unit
        coEvery { bookingRepository.updateStaging(any(), any()) } returns Unit

        coEvery { larRepository.findLowestRates(any()) } returns LoadingState.Success(
            listOf(
                FakeModels.larItem(),
                FakeModels.larItem(),
                FakeModels.larItem(),
                FakeModels.larItem(),
                FakeModels.larItem()
            )
        )
    }

    //@Test TODO Fix commenting out flaky test
    fun `initial state check`() {
        every { bookingRepository.booking() } returns flowOf(BookingModel())
        every { contentResolver.getString(any()) } returns ""
        setupViewModel()
        val initialState = viewModel.buildInitialState()

        initialState.resultsListItems.forEach {
            it.isInstanceOf(SearchResultsTileItemSkeleton::class.java)
        }

        initialState.isYourSearchVisible isEqualTo false
    }

    @Test
    fun `verify basic events`() {
        val bookingModel = BookingModel(
            search = SearchModel(
                filters = UserFiltersModel(
                    customerId = "",
                    sortOrder = FilterSortOrder.DISTANCE
                )
            )
        )

        every { bookingRepository.booking() } returns flowOf(bookingModel)
        every { contentResolver.getString(any()) } returns ""
        coEvery {
            featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MGP_YOUR_SEARCH_REDESIGN
            )
        } returns false

        setupViewModel()
    }

    /* @OptIn(ExperimentalCoroutinesApi::class)
     @Test
     fun `verify YourSearchUI will NEVER be displayed if YourSearch FF OFF`() {
         Dispatchers.setMain(Dispatchers.Unconfined)
         every { bookingRepository.booking() } returns flowOf(BookingModel())
         coEvery {
             featureFlagRepository.isFlagEnabled(
                     FeatureFlagEntry.MGP_YOUR_SEARCH_REDESIGN
             )
         } returns false
         setupViewModel()

         viewModel.viewState.value?.isYourSearchVisible.isFalse()
         viewModel.toggleYourSearchVisibility(true)
         viewModel.viewState.value?.isYourSearchVisible.isFalse()
     }*/

    private fun setupMGPSearchUtils() {
        mockkObject(MGPSearchUtils)
        coEvery {
            MGPSearchUtils.maximumSelectableRateCodes(configRepository)
        } returns MGPSearchUtils.MAX_SELECTABLE_RATES_DEFAULT
    }

    @Test
    fun `verify filter text badge updates with filter selections`() {
        val bookingModel = BookingModel(
            search = SearchModel(
                filters = UserFiltersModel(
                    customerId = "",
                    amenities = listOf(Amenity.PETS),
                    brands = listOf(FilterBrand.AR),
                    propertyTypes = listOf(Amenity.EXTENDED_STAY)
                )
            )
        )

        setupMGPSearchUtils()
        every { contentResolver.getString(any()) } returns ""
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MGP_YOUR_SEARCH_REDESIGN) } returns false
        coEvery { MGPSearchUtils.maximumSelectableRateCodes(configRepository) } returns 5
        every { bookingRepository.booking() } returns flowOf(bookingModel)

        setupViewModel()
        viewModel.startSearching()
        viewModel.viewState.awaitThenVerify {
            it?.activeFilterCount isEqualTo 3
        }
    }

    @Test
    fun `verify default sort text`() {
        val bookingModel = BookingModel(
            search = SearchModel(
                filters = UserFiltersModel(
                    customerId = "",
                    sortOrder = FilterSortOrder.DISTANCE
                )
            )
        )

        setupMGPSearchUtils()
        coEvery { MGPSearchUtils.maximumSelectableRateCodes(configRepository) } returns 5
        every { bookingRepository.booking() } returns flowOf(bookingModel)
        every { contentResolver.getString(FilterSortOrder.DISTANCE.textResId) } returns "Distance"

        setupViewModel()

        viewModel.startSearching()
        viewModel.viewState.awaitThenVerify {
            it?.activeSortType isEqualTo "Distance"
        }
    }

    //TODO update flaky unit tests in https://marriottcloud.atlassian.net/browse/APP-41510
    /* @Test
     fun `verify sort text matches selected sort type`() {
         val bookingModel = BookingModel(
                 search = SearchModel(
                         filters = UserFiltersModel(
                                 customerId = "",
                                 sortOrder = FilterSortOrder.LOWEST_PRICE
                         )
                 )
         )

         every { bookingRepository.booking() } returns flowOf(bookingModel)
         every { contentResolver.getString(any()) } returns ""
         every {
             contentResolver.getString(
                     FilterSortOrder.LOWEST_PRICE.textResId
             )
         } returns "Lowest Price"

         setupViewModel()

         viewModel.startSearching()
         viewModel.viewState.awaitThenVerify {
             it?.activeSortType isEqualTo "Lowest Price"
         }
     }*/

    /**
    @Test
    fun `verify YourSearchUI visible if YourSearch FF ON`() {
    coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MGP_YOUR_SEARCH_REDESIGN) } returns true
    setupViewModel()

    viewModel.viewState.value?.isYourSearchVisible.isFalse()
    viewModel.toggleYourSearchVisibility(true)
    viewModel.viewState.value?.isYourSearchVisible.isTrue()
    }

    @Test
    fun `verify onApplySearchButtonClicked() applies staged criteria and starts search when YourSearch FF ON`() {
    coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MGP_YOUR_SEARCH_REDESIGN) } returns true
    setupViewModel()

    // your search is displayed to begin
    viewModel.toggleYourSearchVisibility(true)
    viewModel.viewState.value?.isYourSearchVisible.isTrue()

    // user clicks button
    viewModel.onApplySearchButtonClicked()

    coVerify {
    bookingRepository.applyStagedChanges()
    larRepository.larResults // search started
    }
    viewModel.viewState.value?.isYourSearchVisible.isFalse()
    }

    @Test
    fun `verify onBackClicked() navigates back when YourSearch FF OFF`() {
    coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MGP_YOUR_SEARCH_REDESIGN) } returns false
    setupViewModel()

    viewModel.viewState.value?.isYourSearchVisible.isFalse()

    viewModel.onBackClicked()

    verifyEvents(SearchResultsEvents.NavigateBack)
    }

    @Test
    fun `verify onBackClicked() navigates back when YourSearch FF ON but UI not visible`() {
    coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MGP_YOUR_SEARCH_REDESIGN) } returns true
    setupViewModel()

    viewModel.viewState.value?.isYourSearchVisible.isFalse()

    viewModel.onBackClicked()

    verifyEvents(SearchResultsEvents.NavigateBack)
    }

    @Test
    fun `verify onBackClicked() just dismisses YourSearch UI when its visible and FF ON`() {
    coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MGP_YOUR_SEARCH_REDESIGN) } returns true
    setupViewModel()

    // your search is displayed to begin
    viewModel.toggleYourSearchVisibility(true)
    viewModel.viewState.value?.isYourSearchVisible.isTrue()

    viewModel.onBackClicked()

    viewModel.viewState.value?.isYourSearchVisible.isFalse()
    verifyEvents()
    }
     */

}
