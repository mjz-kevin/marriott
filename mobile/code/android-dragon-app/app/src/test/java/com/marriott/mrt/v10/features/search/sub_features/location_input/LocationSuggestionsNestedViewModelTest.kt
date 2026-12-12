package com.marriott.mrt.v10.features.search.sub_features.location_input

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseNestedViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.search.AreaModel
import com.marriott.mrt.v10.core.persistence.models.search.LocationModel
import com.marriott.mrt.v10.core.persistence.models.search.LocationSuggestionModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchLocationsModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.search.SearchRepository
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.LocationInputEvents
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.LocationInputState
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.LocationSuggestionsActions
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.LocationSuggestionsNestedViewModel
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class LocationSuggestionsNestedViewModelTest :
        MarriottBaseNestedViewModelTest<LocationInputState, LocationSuggestionsNestedViewModel>() {

    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val searchRepository: SearchRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk()
    private val featureFlagRepository: FeatureFlagRepository = mockk()
    private val actions: LocationSuggestionsActions = mockk(relaxed = true)
    private val locationModelState: MRTModelState<LocationModel> = mockk()
    private val searchLocationsModelState: MRTModelState<SearchLocationsModel> = mockk()

    override fun viewModelProvider(): LocationSuggestionsNestedViewModel {
        every {
            actions.nestedScope
        } returns testScope
        return LocationSuggestionsNestedViewModel(
                bookingRepository = bookingRepository,
                searchRepository = searchRepository,
                configRepository = configRepository,
                contentResolver = contentResolver,
                actions = actions
        )
    }

    @Before
    fun setUpMocks() {
        coEvery { bookingRepository.saveToDisk(any()) } returns Unit
        every { contentResolver.getString(any()) } returns "testString"
        every { configRepository.config() } returns flowOf(defaultData<ConfigModel>())
    }

    @Test
    fun `initial state`() {
        setupViewModel()

        viewModel.getLayoutId() isEqualTo -1
        currentState.searchQuery.isEmpty() isEqualTo true
        currentState.locationInputListItems.isEmpty() isEqualTo true
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `given user enters a search query when the API fails then the user sees an error`() {
        val searchQuery = "Marriott"

        featureFlagMocks()

        coEvery {
            searchRepository.getSearchLocations(searchQuery)
        } returns searchLocationsModelState

        coEvery { searchLocationsModelState.observe(any(), any()) } returns flowOf(
                LoadingState.Error()
        )

        setupViewModel()

        runTest {
            viewModel.onLocationInputQueryTextChange(searchQuery)
            advanceTimeBy(600)
            coVerify {
                actions.sendEvent(
                        LocationInputEvents.DisplayErrorMessage(
                                "testString",
                                navigateBack = false
                        )
                )
            }
        }

    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `given user enters a search query when the API is successful then auto-suggestions are updated`() {
        val searchQuery = "Marriott"
        val searchLocationsModel = defaultData<SearchLocationsModel>().copy(
                searchQuery,
                listOf(LocationSuggestionModel("Marriott Marquis", "Chicago"))
        )

        featureFlagMocks()

        coEvery {
            searchRepository.getSearchLocations(searchQuery)
        } returns searchLocationsModelState

        coEvery { searchLocationsModelState.observe(any(), any()) } returns flowOf(
                LoadingState.Success(searchLocationsModel)
        )

        setupViewModel()

        runTest {
            viewModel.onLocationInputQueryTextChange(searchQuery)
            advanceTimeBy(600)

            currentState.searchQuery isEqualTo searchQuery
            currentState.locationInputOptionItems.isNotEmpty() isEqualTo true
        }

    }

    @Test
    fun `given user encounters API error when selecting an auto-suggested location, then user sees error message and does not navigate back`() {
        val placeId = "ChIJMzICLVFT2YARpkExcmNjeWg"
        val headline = "Marriott Marquis San Diego Marina"

        featureFlagMocks()
        coEvery { locationModelState.observe(any(), any()) } returns flowOf(
                LoadingState.Error()
        )

        coEvery {
            searchRepository.getLocation(placeId = placeId, locationName = headline)
        } returns locationModelState

        setupViewModel()

        runTest {
            viewModel.onTileItemSelected(
                    placeId = placeId,
                    headline = headline
            )

            coVerify {
                actions.sendEvent(LocationInputEvents.DisplayFullScreenProgressLoader(true))
            }

            coVerify {
                actions.sendEvent(
                        LocationInputEvents.DisplayErrorMessage(
                                "testString",
                                navigateBack = false
                        )
                )
            }
        }

    }

    @Test
    fun `given user searches with no dates when user selects auto-suggested property then user is sent to standard calendar {Your Search OFF}, {Search Modals OFF}`() {
        val lambdaCapture = slot<SearchModel.() -> SearchModel>()
        val locationModel = FakeModels.locationModel(
            locationName = "Marriott Marquis San Diego Marina",
            propertyCode = "SANDT"
        )

        every {
            bookingRepository.booking()
        } returns flowOf(
                BookingModel(
                        search = SearchModel(
                                area = AreaModel(
                                        property = locationModel.propertyCode?.let {
                                            SelectedPropertyModel(
                                                    it, locationModel.locationName
                                            )
                                        }
                                )
                        )
                )
        )

        coEvery {
            bookingRepository.updateStaging(any(), capture(lambdaCapture))
        } just Runs

        featureFlagMocks()
        getLocationModelMock(
                "ChIJMzICLVFT2YARpkExcmNjeWg",
                "Marriott Marquis San Diego Marina",
                locationModel
        )

        setupViewModel()

        runTest {
            viewModel.onTileItemSelected(
                    placeId = "ChIJMzICLVFT2YARpkExcmNjeWg",
                    headline = "Marriott Marquis San Diego Marina"
            )

            coVerify {
                actions.sendEvent(LocationInputEvents.DisplayFullScreenProgressLoader(true))
            }

            coVerify {
                searchRepository.refreshSearchLocationSessionID()
                bookingRepository.updateStaging(shouldSave = false, capture(lambdaCapture))
            }

            coVerify {
                bookingRepository.saveToDisk(any())
                actions.sendEvent(LocationInputEvents.DisplayFullScreenProgressLoader(false))
                actions.sendEvent(LocationInputEvents.NavigateToCalendar)
            }

            lambdaCapture.captured.invoke(
                    SearchModel()
            ).area.location?.locationName isEqualTo locationModel.locationName
        }
    }

    @Test
    fun `given user searches with no dates when the user user selects an auto-suggestion location then user is sent to YourSearch {Your Search ON}`() {
        val lambdaCapture = slot<SearchModel.() -> SearchModel>()
        val locationModel = FakeModels.locationModel(locationName = "Miami Beach, FL, USA", isAutoSuggestion = true)

        every {
            bookingRepository.booking()
        } returns flowOf(
                BookingModel(
                        staging = SearchModel(
                                area = AreaModel(
                                        location = locationModel
                                )
                        )
                )
        )

        coEvery {
            bookingRepository.updateStaging(any(), capture(lambdaCapture))
        } just Runs

        featureFlagMocks(yourSearch = true)
        getLocationModelMock(
                "ChIJud3-Kxem2YgR62OUJUEXvjc",
                "Miami Beach, FL, USA",
                locationModel
        )

        setupViewModel()

        runTest {
            viewModel.onTileItemSelected(
                    placeId = "ChIJud3-Kxem2YgR62OUJUEXvjc",
                    headline = "Miami Beach, FL, USA"
            )
        }

        coVerify {
            actions.sendEvent(LocationInputEvents.DisplayFullScreenProgressLoader(true))
        }

        coVerify {
            searchRepository.refreshSearchLocationSessionID()
            bookingRepository.updateStaging(shouldSave = false, capture(lambdaCapture))
        }

        coVerify {
            bookingRepository.saveToDisk(any())
            actions.sendEvent(LocationInputEvents.DisplayFullScreenProgressLoader(false))
            actions.sendEvent(LocationInputEvents.NavigateToCalendar)
        }

        lambdaCapture.captured.invoke(
                SearchModel()
        ).area.location isEqualTo locationModel
    }

    private fun getLocationModelMock(
            placeId: String,
            headline: String,
            locationModel: LocationModel = FakeModels.locationModel()
    ) {
        every { locationModelState.observe(any(), any()) } returns flowOf(
                LoadingState.Success(locationModel)
        )

        every {
            searchRepository.getLocation(
                    placeId = placeId, locationName = headline
            )
        } returns locationModelState

        every { searchRepository.refreshSearchLocationSessionID() } returns Unit

    }

    private fun featureFlagMocks(
            yourSearch: Boolean = false,
            searchModals: Boolean = false,
            searchByMarsha: Boolean = false
    ) {
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MGP_YOUR_SEARCH_REDESIGN
            )
        } returns yourSearch

        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MGP_SEARCH_MODALS_REDESIGN
            )
        } returns searchModals

        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MARSHA_CODE_SEARCH_FEATURE
            )
        } returns searchByMarsha
    }
}
