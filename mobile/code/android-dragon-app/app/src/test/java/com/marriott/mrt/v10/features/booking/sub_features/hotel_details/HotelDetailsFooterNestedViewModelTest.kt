package com.marriott.mrt.v10.features.booking.sub_features.hotel_details

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseNestedViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isNotNull
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.filter.CurrencyType
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.LARItem
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.LARRateModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.search.AreaModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.ExchangeRateRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.convertRatePrice
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.lowest_available_rate.LARRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_POINTS
import com.marriott.mrt.v10.features.booking.common.SearchResultsReason
import com.marriott.mrt.v10.features.booking.common.SearchResultsUtils
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.HotelDetailsFooterActions
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.HotelDetailsFooterNestedViewModel
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.HotelDetailsFooterState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.HotelDetailsTracker
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.slot
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class HotelDetailsFooterNestedViewModelTest :
    MarriottBaseNestedViewModelTest<HotelDetailsFooterState, HotelDetailsFooterNestedViewModel>() {

    private val bookingRepository: BookingRepository = mockk()
    private val contentResolver: MRTContentResolver = mockk()
    private val featureFlagRepository: FeatureFlagRepository = mockk()
    private val larRepository: LARRepository = mockk()
    private val propertyRepository: PropertyRepository = mockk()
    private val exchangeRateRepository: ExchangeRateRepository = mockk(relaxed = true)
    private val searchResultsUtils: SearchResultsUtils = mockk()
    private val dateResolver: MRTDateResolver = mockk()
    private val actions: HotelDetailsFooterActions = mockk()
    private val tracker: HotelDetailsTracker = mockk()
    private val propertyInfoState: MRTModelState<PropertyInfoModel> = mockk(relaxed = true)

    override fun viewModelProvider(): HotelDetailsFooterNestedViewModel {
        every {
            actions.nestedScope
        } returns testScope

        return HotelDetailsFooterNestedViewModel(
                bookingRepository = bookingRepository,
                contentResolver = contentResolver,
                featureFlagRepository = featureFlagRepository,
                larRepository = larRepository,
                propertyRepository = propertyRepository,
                exchangeRateRepository = exchangeRateRepository,
                searchResultsUtils = searchResultsUtils,
                dateResolver = dateResolver,
                actions = actions,
                tracker = tracker
        )
    }

    @Test
    fun `initial state check`() {
        setupFFMocks()

        every { bookingRepository.booking() } returns flowOf(BookingModel("emptyBookingModel"))

        setupViewModel()

        val initialState = viewModel.buildInitialState()

        initialState.rateLabel isEqualTo null
        initialState.currency isEqualTo null
        initialState.showSkeletonLoader isEqualTo true
        initialState.buttonText isEqualTo R.string.PROPERTY_RESULTS_CHECK_AVAILABILITY
        initialState.isPermutation isEqualTo false
        initialState.permutationMessageText isEqualTo null
        initialState.rateAda isEqualTo null
    }

    @Test
    fun `given footer is shown when property code is missing then show nothing`() {
        setupFFMocks()
        setupContentMocks()

        every { bookingRepository.booking() } returns flowOf(BookingModel("emptyBookingModel"))
        setupViewModel()

        coVerify(exactly = 0) {
            searchResultsUtils.getSearchResultsReason(any())
            larRepository.findLowestRateForPropertyId(any())
        }
    }

    @Test
    fun `given footer is shown when dates are missing then show check availability`() {
        setupFFMocks()
        setupContentMocks()

        every { bookingRepository.booking() } returns flowOf(
                defaultData<BookingModel>().copy(
                        search = defaultData<SearchModel>().copy(
                                area = defaultData<AreaModel>().copy(
                                        property = defaultData<SelectedPropertyModel>().copy(
                                                propertyCode = "ABCDE"
                                        )
                                )
                        )
                )
        )

        setupViewModel()

        coVerify(exactly = 0) {
            searchResultsUtils.getSearchResultsReason(any())
            larRepository.findLowestRateForPropertyId(any())
        }

        val state = viewModel.viewState.value

        state.isNotNull()
        state!!.rateLabel isEqualTo ""
        state.currency isEqualTo ""
        state.showSkeletonLoader isEqualTo false
        state.buttonText isEqualTo R.string.PROPERTY_RESULTS_CHECK_AVAILABILITY
        state.isPermutation isEqualTo false
        state.permutationMessageText isEqualTo null
        state.rateAda isEqualTo null
    }

    @Test
    fun `given footer is shown when searching with points then show points rate`() {
        setupFFMocks()
        setupContentMocks()

        val booking = defaultData<BookingModel>().copy(
                search = defaultData<SearchModel>().copy(
                        area = defaultData<AreaModel>().copy(
                                property = defaultData<SelectedPropertyModel>().copy(
                                        propertyCode = "ABCDE",
                                        larModel = defaultData<SelectedPropertyModel.PropertyLARModel>().copy(
                                                points = 10000,
                                        )
                                )
                        ),
                        startDate = DateUtils.getDayFromToday(1).timeInMillis,
                        endDate = DateUtils.getDayFromToday(2).timeInMillis,
                        rateNameCodes = listOf(Pair("REDEMPTION", CODE_POINTS))
                )
        )

        every { bookingRepository.booking() } returns flowOf(
                booking
        )

        every {
            searchResultsUtils.getSearchResultsReason(
                    search = booking.search
            )
        } returns SearchResultsReason.HAS_RATES

        setupViewModel()

        coVerify(exactly = 1) {
            searchResultsUtils.getSearchResultsReason(booking.search)
        }

        val state = viewModel.viewState.value

        state.isNotNull()
        state!!.rateLabel isEqualTo "10,000"
        state.currency isEqualTo "Points / Stay"
        state.showSkeletonLoader isEqualTo false
        state.buttonText isEqualTo R.string.VIEW_RATES
        state.isPermutation isEqualTo false
        state.permutationMessageText isEqualTo null
        state.rateAda isEqualTo "From 10,000 Points / Stay"
    }

    @Test
    fun `given footer is shown when searching without points and use search currency then show cash rate`() {
        setupFFMocks()
        setupContentMocks()

        val booking = defaultData<BookingModel>().copy(
                search = defaultData<SearchModel>().copy(
                        area = defaultData<AreaModel>().copy(
                                property = defaultData<SelectedPropertyModel>().copy(
                                        propertyCode = "ABCDE",
                                        displayRate = 159
                                )
                        ),
                        startDate = DateUtils.getDayFromToday(1).timeInMillis,
                        endDate = DateUtils.getDayFromToday(2).timeInMillis,
                        currencyCode = CurrencyType.USD
                )
        )

        every { bookingRepository.booking() } returns flowOf(
                booking
        )

        every {
            searchResultsUtils.getSearchResultsReason(
                    search = booking.search
            )
        } returns SearchResultsReason.HAS_RATES

        setupViewModel()

        coVerify(exactly = 1) {
            searchResultsUtils.getSearchResultsReason(booking.search)
        }

        val state = viewModel.viewState.value

        state.isNotNull()
        state!!.rateLabel isEqualTo "159"
        state.currency isEqualTo "USD / Night"
        state.showSkeletonLoader isEqualTo false
        state.buttonText isEqualTo R.string.VIEW_RATES
        state.isPermutation isEqualTo false
        state.permutationMessageText isEqualTo null
        state.rateAda isEqualTo "From 159 USD / Night"
    }

    @Test
    fun `given footer is shown when searching without points and use property currency then show cash rate`() {
        setupFFMocks()
        setupContentMocks()

        val booking = defaultData<BookingModel>().copy(
                search = defaultData<SearchModel>().copy(
                        area = defaultData<AreaModel>().copy(
                                property = defaultData<SelectedPropertyModel>().copy(
                                        propertyCode = "ABCDE",
                                        displayRate = 159,
                                        displayCurrency = "USD / Night"
                                )
                        ),
                        startDate = DateUtils.getDayFromToday(1).timeInMillis,
                        endDate = DateUtils.getDayFromToday(2).timeInMillis,

                        )
        )

        every { bookingRepository.booking() } returns flowOf(
                booking
        )

        every {
            searchResultsUtils.getSearchResultsReason(
                    search = booking.search
            )
        } returns SearchResultsReason.HAS_RATES

        setupViewModel()

        coVerify(exactly = 1) {
            searchResultsUtils.getSearchResultsReason(booking.search)
        }

        val state = viewModel.viewState.value

        state.isNotNull()
        state!!.rateLabel isEqualTo "159"
        state.currency isEqualTo "USD / Night"
        state.showSkeletonLoader isEqualTo false
        state.buttonText isEqualTo R.string.VIEW_RATES
        state.isPermutation isEqualTo false
        state.permutationMessageText isEqualTo null
        state.rateAda isEqualTo "From 159 USD / Night"
    }

    @Test
    fun `given footer is shown when searching without points and use property repository currency then show cash rate`() {
        setupFFMocks()
        setupContentMocks()

        val propertyId = "ABCDE"

        val booking = defaultData<BookingModel>().copy(
                search = defaultData<SearchModel>().copy(
                        area = defaultData<AreaModel>().copy(
                                property = defaultData<SelectedPropertyModel>().copy(
                                        propertyCode = propertyId,
                                        displayRate = 159
                                )
                        ),
                        startDate = DateUtils.getDayFromToday(1).timeInMillis,
                        endDate = DateUtils.getDayFromToday(2).timeInMillis,

                        )
        )

        every { bookingRepository.booking() } returns flowOf(
                booking
        )

        every {
            searchResultsUtils.getSearchResultsReason(
                    search = booking.search
            )
        } returns SearchResultsReason.HAS_RATES

        coEvery {
            propertyInfoState.observe(
                    hasExpired = any(), shouldRefresh = any()
            )
        } returns flowOf(
                LoadingState.Success(
                        defaultData<PropertyInfoModel>().copy(
                                currency = "USD"
                        )
                )
        )

        every {
            propertyRepository.getPropertyInformation(propertyId)
        } returns propertyInfoState

        setupViewModel()

        coVerify(exactly = 1) {
            searchResultsUtils.getSearchResultsReason(booking.search)
            propertyInfoState.observe(hasExpired = any(), shouldRefresh = any())
            propertyRepository.getPropertyInformation(propertyId)
        }

        val state = viewModel.viewState.value

        state.isNotNull()
        state!!.rateLabel isEqualTo "159"
        state.currency isEqualTo "USD / Night"
        state.showSkeletonLoader isEqualTo false
        state.buttonText isEqualTo R.string.VIEW_RATES
        state.isPermutation isEqualTo false
        state.permutationMessageText isEqualTo null
        state.rateAda isEqualTo "From 159 USD / Night"
    }

    @Test
    fun `given footer is shown when no points or cash then fetch from LAR`() {
        mockkStatic("com.marriott.mrt.v10.core.repositories.exchange_rate.ExchangeRateRepositoryKt")
        setupFFMocks()
        setupContentMocks()

        val areaSlot = slot<AreaModel.() -> AreaModel>()

        val booking = defaultData<BookingModel>().copy(
                search = defaultData<SearchModel>().copy(
                        area = defaultData<AreaModel>().copy(
                                property = defaultData<SelectedPropertyModel>().copy(
                                        propertyCode = "ABCDE",
                                )
                        ),
                        startDate = DateUtils.getDayFromToday(1).timeInMillis,
                        endDate = DateUtils.getDayFromToday(2).timeInMillis
                )
        )

        val ratePrice = defaultData<RatePrice>().copy(
                originCurrency = "USD",
                localCurrency = "USD",
                originValue = 159.00,
                localValue = 159.00
        )

        coEvery {
            larRepository.findLowestRateForPropertyId(booking.search)
        } returns LoadingState.Success(
                listOf(
                        defaultData<LARItem>().copy(
                                rates = defaultData<LARRateModel>().copy(
                                        lowestRate = ratePrice,
                                        lowestRateFullPrice = ratePrice
                                )
                        )
                )
        )

        coEvery {
            any<ExchangeRateRepository>().convertRatePrice(any(), any())
        } returns ratePrice

        every {
            bookingRepository.booking()
        } returns flowOf(booking)

        coEvery {
            bookingRepository.updateArea(
                    shouldSave = any(),
                    update = capture(areaSlot)
            )
        } just Runs

        setupViewModel()

        coVerify(exactly = 2) {
            bookingRepository.booking()
        }

        coVerify(exactly = 1) {
            larRepository.findLowestRateForPropertyId(booking.search)
            exchangeRateRepository.convertRatePrice(ratePrice, booking.search.currencyCode)
            bookingRepository.updateArea(
                    shouldSave = true,
                    update = capture(areaSlot)
            )
        }
    }

    @Test
    fun `given footer is shown when include taxes and fees toggle changes then cash rate updates`() {
        mockkStatic("com.marriott.mrt.v10.core.repositories.exchange_rate.ExchangeRateRepositoryKt")
        setupFFMocks()
        setupContentMocks()

        val baseRate = defaultData<RatePrice>().copy(
                originCurrency = "USD",
                localCurrency = "USD",
                originValue = 159.00,
                localValue = 159.00
        )
        val fullRate = defaultData<RatePrice>().copy(
                originCurrency = "USD",
                localCurrency = "USD",
                originValue = 189.00,
                localValue = 189.00
        )
        val larItem = defaultData<LARItem>().copy(
                rates = defaultData<LARRateModel>().copy(
                        lowestRate = baseRate,
                        lowestRateFullPrice = fullRate,
                )
        )

        val booking = defaultData<BookingModel>().copy(
                search = defaultData<SearchModel>().copy(
                        area = defaultData<AreaModel>().copy(
                                property = defaultData<SelectedPropertyModel>().copy(
                                        propertyCode = "ABCDE",
                                        displayRate = 159,
                                )
                        ),
                        startDate = DateUtils.getDayFromToday(1).timeInMillis,
                        endDate = DateUtils.getDayFromToday(2).timeInMillis,
                        currencyCode = CurrencyType.USD,
                        includeTaxesAndFees = false,
                )
        )

        every { larRepository.findCachedLarItem("ABCDE") } returns larItem
        coEvery {
            exchangeRateRepository.convertRatePrice(baseRate, CurrencyType.USD)
        } returns baseRate
        coEvery {
            exchangeRateRepository.convertRatePrice(fullRate, CurrencyType.USD)
        } returns fullRate
        every {
            searchResultsUtils.getSearchResultsReason(booking.search)
        } returns SearchResultsReason.HAS_RATES
        every { bookingRepository.booking() } returns flowOf(
                booking,
                booking.copy(search = booking.search.copy(includeTaxesAndFees = true)),
        )

        setupViewModel()

        val state = viewModel.viewState.value

        state.isNotNull()
        state!!.rateLabel isEqualTo "159"
        state.currency isEqualTo "USD / Night"
        state.rateAda isEqualTo "From 159 USD / Night"
    }

    private fun setupFFMocks() {
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MGP_SEARCH_MODALS_REDESIGN)
        } returns true

        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MGP_YOUR_SEARCH_REDESIGN)
        } returns true
    }

    private fun setupContentMocks() {
        every { larRepository.findCachedLarItem(any()) } returns null
        coEvery { larRepository.findLowestRateForPropertyId(any()) } returns LoadingState.Success(
                emptyList()
        )

        coEvery {
            contentResolver.getString(R.string.POINTS_STAY)
        } returns "Points / Stay"

        coEvery {
            contentResolver.getString(R.string.FROM)
        } returns "From"

        coEvery {
            contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS)
        } returns "#,###,##0"

        coEvery {
            contentResolver.getString(R.string.CURRENCY_PER_NIGHT, "USD")
        } returns "USD / Night"
    }
}
