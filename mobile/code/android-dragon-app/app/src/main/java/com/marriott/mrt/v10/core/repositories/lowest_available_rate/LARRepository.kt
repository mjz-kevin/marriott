package com.marriott.mrt.v10.core.repositories.lowest_available_rate

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.mapToLoadingState
import com.marriott.mrt.core.extensions.getEnumValue
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.isGreaterThanOrEqual
import com.marriott.mrt.core.extensions.isLessThanOrEqual
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.filter.CurrencyType
import com.marriott.mrt.v10.core.persistence.models.filter.FilterSortOrder
import com.marriott.mrt.v10.core.persistence.models.filter.PriceFilterModel
import com.marriott.mrt.v10.core.persistence.models.filter.UserFiltersModel
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.LARItem
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.LARRateModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.ExchangeRateRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.convertRatePrice
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.LengthUtils
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LARRepository @Inject constructor(
        private val larBuilder: LARBuilder,
        private val dttLarBuilder: DTTLARBuilder,
        private val dttFlexDateCalendarBuilder: DTTFlexDateCalendarBuilder,
        private val exchangeRateRepository: ExchangeRateRepository,
        private val bookingRepository: BookingRepository,
        private val featureFlagRepository: FeatureFlagRepository,
        private val dttBookingUtils: DTTBookingUtils
) {
    /**
     * Is NULL when LARItems is multi-currency (meaning user has NOT selected any preferred currency).
     *
     * IF user has selected preferred currency -> booking.search.currencyCode
     * IF user has Hotel Currency BUT LAR is all in ONE currency -> larItems.firstOrNull().currency
     */
    private var larCurrencyType: CurrencyType? = null

    private var cachedLARItems = listOf<LARItem>()
        set(value) {
            // updates larCurrencyType whenever cachedLARItems is updated
            larCurrencyType = if (value.isEmpty()) {
                null
            } else {
                val currenciesInResults = value.mapNotNull {
                    val originCurrency = it.lowestRateFullPrice?.originCurrency
                    if (it.hotelCurrency == null) {
                        it.hotelCurrency = originCurrency?.getEnumValue<CurrencyType>()
                    }
                    originCurrency
                }.toSet()

                if (currenciesInResults.size == 1) {
                    currenciesInResults.firstOrNull()?.getEnumValue<CurrencyType>()
                } else {
                    null
                }
            }

            // always sort this by asc locale price order
            field = value.sortedBy { it.lowestRate?.localValue ?: Double.MAX_VALUE }
        }

    private val _larResults = MutableStateFlow<LoadingState<List<LARItem>>>(LoadingState.Loading())
    val larResults: StateFlow<LoadingState<List<LARItem>>> = _larResults

    /**
     * Returns a [Triple] referencing the price range from ALL (unfiltered) search results
     * converted to the selected currency.
     *
     * The 1st item is the lowest price available, the 2nd item is the highest price available,
     * and the third item is the currency associated to both.
     *
     * @return [Pair] (minPrice, maxPrice, origin currency)
     */
    fun getMinAndMaxPrices(includeTaxesAndFees: Boolean): Triple<Double?, Double?, String?> {
        val originPriceMinMax: Pair<RatePrice?, RatePrice?> = getMinMaxRatePrices(
                includeTaxesAndFees
        )
        val originCurrency = originPriceMinMax.first?.originCurrency
        val minPrice = originPriceMinMax.first?.originValue
        val maxPrice = originPriceMinMax.second?.originValue

        return when (originCurrency) {
            null -> Triple(null, null, null)
            else -> Triple(minPrice, maxPrice, originCurrency)
        }
    }

    /**
     * Returns a [Pair] representing the minimum and maximum point values found in [cachedLARItems].
     * If there were no results with points, returns null.
     */
    fun getMinMaxPoints(): Pair<Int, Int>? {
        val points = cachedLARItems.mapNotNull { it.points }
        return if (points.isEmpty()) {
            null
        } else {
            Pair(points.min(), points.max())
        }
    }

    /**
     * Request to find the lowestRates
     * [findLowestRatesByGeoLocation] -> if [latLng] object or Lat/Long in booking object is present
     * [findLowestRateForPropertyIds] -> for mbop any where search using property id's
     * [findLowestRateForPropertyIds] -> for category search using property ids or bop deeplink with marsha code
     * [findLowestRatesByLocation] -> using the destination string in the booking object
     *
     * @param search the current booking information
     */
    suspend fun findLowestRates(
        search: SearchModel
    ): LoadingState<List<LARItem>> {
        //remove old data when we kick off a new call.
        _larResults.value = LoadingState.Loading()
        cachedLARItems = emptyList()
        val isLatLongSearch = search.hasLatLng
        val isAnywhereSearch = search.area.isMBOPAnywhereSearch && search.area.location == null
        val isLocationlessCategorySearch = search.isCategorySearch && search.area.location == null
        val isLocationlessNonCategoryPropertySearch = isLocationlessNonCategoryPropertySearch(search)
        val larLoadingState = when {
            isLatLongSearch -> {
                findLowestRatesByGeoLocation(search)
            }

            isAnywhereSearch -> {
                val propertyIds = search.area.offer?.participatingProperties
                findLowestRatesByPropertyIds(search, propertyIds)
            }

            isLocationlessCategorySearch || isLocationlessNonCategoryPropertySearch -> {
                val propertyIds = if (isLocationlessNonCategoryPropertySearch) {
                    listOf(search.area.property?.propertyCode.getOrDefault())
                } else {
                    search.area.category?.propertyIds
                }
                findLowestRatesByPropertyIds(search, propertyIds)
            }

            else -> {
                findLowestRatesByLocation(search)
            }
        }
        processSuccessfulLARResponse(
            larLoadingState = larLoadingState,
            search = search
        )
        return larLoadingState
    }

    private suspend fun findLowestRatesByLocation(search: SearchModel): LoadingState<List<LARItem>> =
        if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_DTT_BY_LOCATION_LAR_FEATURE)) {
            dttLarBuilder.findLowestRatesByLocation(search).mapToLoadingState()
        } else {
            larBuilder.findLowestRatesByLocation(search).mapToLoadingState()
        }

    private suspend fun findLowestRatesByPropertyIds(
        search: SearchModel,
        propertyIds: List<String>?
    ): LoadingState<List<LARItem>> =
        if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_DTT_BY_PROPERTIES_LAR_FEATURE)) {
            dttLarBuilder.findLowestRatesByPropertyIds(
                searchModel = search,
                propertyIds = propertyIds
            ).mapToLoadingState()
        } else {
            larBuilder.findLowestRateForPropertyIds(
                searchModel = search,
                propertyIds = propertyIds
            ).mapToLoadingState()
        }

    private suspend fun findLowestRatesByGeoLocation(search: SearchModel): LoadingState<List<LARItem>> =
        if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_DTT_BY_GEO_LAR_FEATURE)) {
            dttLarBuilder.findLowestRatesByGeolocation(search).mapToLoadingState()
        } else {
            larBuilder.findLowestRatesByGeoLocation(search).mapToLoadingState()
        }

    /**
     * basically , only bop deeplink search will hit this condition
     */
    private fun isLocationlessNonCategoryPropertySearch(search: SearchModel): Boolean =
        !search.area.isMBOPAnywhereSearch &&
            !search.isCategorySearch &&
            search.area.location == null &&
            search.area.property?.propertyCode != null

    /**
     * Request to find the lowest rates of a property id
     *
     * @param booking the current booking information
     * @param dateRange overrides the date range in booking model using the provided start and end dates.
     * @param propertyIds Uses the list of property ids if present otherwise use propertyCode in booking model.
     * @param isDTTEnabled if the DTT endpoint should be used
     */
    suspend fun findLowestRateForPropertyId(
            searchModel: SearchModel,
            dateRange: Pair<Calendar, Calendar?>? = null,
            propertyIds: List<String>? = null,
            isDTTEnabled: Boolean = false
    ): LoadingState<List<LARItem>> {
        return if (isDTTEnabled) {
            dttLarBuilder.findLowestRatesByPropertyIds(
                    searchModel,
                    dateRange,
                    propertyIds
            ).mapToLoadingState()
        } else {
            larBuilder.findLowestRateForPropertyIds(
                    searchModel,
                    dateRange,
                    propertyIds
            ).mapToLoadingState()
        }
    }

    /**
     * Checks the value of the DTT Flex date calendar FF to determine whether to use
     * products by property id or DTT calendar search by property query for populating the flex
     * date calendar.
     *
     * @param booking the current booking information
     *      * @param dateRange overrides the date range in booking model using the provided start and end dates.
     *      *
     *      * @return Triple of    (1) Points Rate (if applicable)
     *      *                      (2) Cash Rate (without taxes & fees)
     *      *                      (3) Full Price Cash Rate (WITH taxes & fees if applicable)
     */
    suspend fun getCalendarRatesForMonth(
            booking: BookingModel,
            dateRange: Pair<Calendar, Calendar>? = null
    ): LoadingState<Map<String, Triple<RatePointsPrice?, RatePrice?, RatePrice?>>> {
        val isDTTEnabled = dttBookingUtils.isDTTEnabledForFlexDatesWithRampUp(
                propertyId = booking.propertyCode.orEmpty(),
                featureFlag = FeatureFlagEntry.MRT_DTT_FLEX_DATE_CALENDAR_FEATURE
        )
        return if (isDTTEnabled) {
            dttCalendarSearchByProperty(booking, dateRange)
        } else {
            findProductsForPropertyId(booking, dateRange)
        }
    }

    private suspend fun processSuccessfulLARResponse(
            larLoadingState: LoadingState<List<LARItem>>,
            search: SearchModel
    ) {
        larLoadingState.takeIf { it.isSuccess }?.value()?.let { list ->
            cachedLARItems = list
            initializePriceFiltersWithLARCurrency()
            val updatedSearchModel = bookingRepository.booking().first().search
            applyAppSideFiltering(
                    updatedSearchModel.filters,
                    search.includeTaxesAndFees,
                    search.currencyCode
            )
        } ?: run {
            _larResults.value = larLoadingState
        }
    }

    /**
     * Request to find the lowest rates of a property id
     *
     * @param booking the current booking information
     * @param dateRange overrides the date range in booking model using the provided start and end dates.
     *
     * @return Triple of    (1) Points Rate (if applicable)
     *                      (2) Cash Rate (without taxes & fees)
     *                      (3) Full Price Cash Rate (WITH taxes & fees)
     */
    private suspend fun findProductsForPropertyId(
            booking: BookingModel,
            dateRange: Pair<Calendar, Calendar>? = null
    ): LoadingState<Map<String, Triple<RatePointsPrice?, RatePrice?, RatePrice?>>> {
        return larBuilder.findProductsForPropertyId(booking, dateRange).mapToLoadingState()
    }

    /**
     * Fetches map of calendar dates and the corresponding lowest rates for each day.
     *
     * @param booking the current booking information
     * @param dateRange overrides the date range in booking model using the provided start and end dates.
     *
     * Triple<RatePointsPrice?, RatePrice?, RatePrice?>
     *              1: RatePointsPrice? - points rate when searching for points rates
     *              2: RatePrice? - cash rate when searching for cash
     *              3. RatePrice? - Full Price Cash Rate (WITH taxes & fees) if applicable
     *
     */
    private suspend fun dttCalendarSearchByProperty(
            booking: BookingModel,
            dateRange: Pair<Calendar, Calendar>? = null
    ): LoadingState<Map<String, Triple<RatePointsPrice?, RatePrice?, RatePrice?>>> {
        return dttFlexDateCalendarBuilder.calendarSearchByProperty(
                booking,
                dateRange
        ).mapToLoadingState()
    }

    /**
     * Checks if the list of LAR items contains multiple currencies.
     */
    fun areResultsMultiCurrency(): Boolean = larCurrencyType == null

    /**
     * Checks if the list of LAR items contains single or no property.
     */
    fun isSingleOrNoProperty() = cachedLARItems.size <= 1

    /**
     * Returns a cached [LARItem] for [propertyCode] from the most recent search results response.
     */
    fun findCachedLarItem(propertyCode: String): LARItem? =
            cachedLARItems.firstOrNull { it.propertyCode.equals(propertyCode, ignoreCase = true) }

    /**
     * Function to apply app side filtering that is found in the BookingModel to the provided list
     * of LAR Items. That list is then set to the larResults for consumption.
     */
    suspend fun applyAppSideFiltering(
            filters: UserFiltersModel?,
            includeTaxesAndFees: Boolean,
            userPreferredCurrency: CurrencyType?
    ) {
        if (cachedLARItems.isEmpty()) {
            _larResults.value = LoadingState.Success(emptyList())
        } else {
            _larResults.value = LoadingState.Success(
                    filterLARList(filters, includeTaxesAndFees, userPreferredCurrency)
            )
        }
    }

    /**
     * Sorts and filters the list of properties to only return those:
     *      - within the price range
     *      - matching ALL the selected amenities and property types
     *      - belonging to one of the selected brands and rewards categories
     *
     * When [filters] is null, will return the list of ALL search results.
     */
    suspend fun filterLARList(
            filters: UserFiltersModel?,
            includeTaxesAndFees: Boolean,
            userPreferredCurrency: CurrencyType?
    ): List<LARItem> {
        if (larCurrencyType != userPreferredCurrency) {
            cachedLARItems = cachedLARItems.map { item ->
                // if user preferred currency is null (hotel currency) convert origin rate prices back to hotel currency
                val currencyToConvert = userPreferredCurrency ?: item.hotelCurrency
                val convertedRates: LARRateModel? = item.rates?.copy(
                        lowestRate = item.lowestRate.convertToPreferredCurrency(currencyToConvert),
                        lowestRateFullPrice = item.lowestRateFullPrice.convertToPreferredCurrency(
                                currencyToConvert
                        ),
                        mandatoryFee = item.mandatoryFee.convertToPreferredCurrency(
                                currencyToConvert
                        ),
                        allAvailableFullPriceRates = item.allAvailableFullPriceRates?.mapNotNull {
                            it.convertToPreferredCurrency(currencyToConvert)
                        }
                )
                item.copy(rates = convertedRates).apply {
                    hotelCurrency = item.hotelCurrency
                }
            }.toMutableList()

            // initialized price filter object before breadcrumb because need updated price filter currency
            initializePriceFiltersWithLARCurrency()

            if (filters?.priceFilters != null && cachedLARItems.firstOrNull()?.lowestRate?.getCurrencyType() != filters.priceFilters.filterCurrency) {
                CrashReporter.leaveBreadCrumb(
                        LARRepository::class.java,
                        "filterLARList",
                        "Origin currency is not the same: " +
                                "userPreferredCurrency: $userPreferredCurrency, origin: ${cachedLARItems.firstOrNull()?.lowestRate?.getCurrencyType()} " +
                                "price filter: ${filters.priceFilters.filterCurrency}"
                )
            }
        }

        return if (filters != null) {
            sortLARItems(
                    cachedLARItems.filter { item ->
                        val price = item.getLowestRate(includeTaxesAndFees)?.originValue
                        val isMinLessOrEqualPrice = filters.priceFilters?.priceMin.isLessThanOrEqual(
                                price
                        ) != false
                        val isMaxGreaterOrEqualPrice =
                                filters.priceFilters?.priceMax.isGreaterThanOrEqual(
                                        price
                                ) != false
                        val isMinLessOrEqualPoints =
                                filters.pointsFilters?.pointsMin.isLessThanOrEqual(
                                        item.points
                                ) != false
                        val isMaxGreaterOrEqualPoints =
                                filters.pointsFilters?.pointsMax.isGreaterThanOrEqual(
                                        item.points
                                ) != false

                        val withinPointsRange = isMaxGreaterOrEqualPoints && isMinLessOrEqualPoints
                        val withinPriceRange = isMinLessOrEqualPrice &&
                                isMaxGreaterOrEqualPrice

                        if (!isMinLessOrEqualPrice || !isMaxGreaterOrEqualPrice) {
                            CrashReporter.leaveBreadCrumb(
                                    LARRepository::class.java,
                                    "sortLARItems",
                                    "price slider range not within price: price " +
                                            "$price, min ${filters.priceFilters?.priceMin}," +
                                            " and max ${filters.priceFilters?.priceMax}"
                            )
                        }

                        // If the all-inclusive filter is selected then filter only properties that
                        // contain the manually set all-inclusive amenity bit (48th bit position)
                        val hasAllAmenities = if (filters.amenities.isNotEmpty()) {
                            item.amenitiesFlag?.let { flag ->
                                filters.amenities.all { it.isAmenitySupported(flag) }
                            }.getOrFalse()
                        } else {
                            true
                        }

                        val isOfBrand = if (filters.brands.isNotEmpty()) {
                            filters.brands.firstOrNull { it.isMatch(item.brandCode) } != null
                        } else {
                            true
                        }

                        val isAllPropertyTypes = if (filters.propertyTypes.isNotEmpty()) {
                            item.amenitiesFlag?.let { flag ->
                                filters.propertyTypes.all { it.isAmenitySupported(flag) }
                            }.getOrFalse()
                        } else {
                            true
                        }

                        val isWithinDistance = filters.distance?.let {
                            LengthUtils.metersToLocaleDistance(
                                    meters = item.distance.getOrDefault()
                            ) <= it.distance.toDouble().getOrDefault()
                        } ?: true

                        withinPriceRange && hasAllAmenities && isOfBrand && isAllPropertyTypes &&
                                isWithinDistance && withinPointsRange
                    },
                    includeTaxesAndFees,
                    filters.sortOrder
            )
        } else {
            sortLARItems(cachedLARItems, includeTaxesAndFees)
        }
    }

    /**
     * Sorts the [list] of LAR items based on [sortOrder].
     */
    private fun sortLARItems(
            list: List<LARItem>,
            includeTaxesAndFees: Boolean,
            sortOrder: FilterSortOrder = FilterSortOrder.DISTANCE
    ) = when (sortOrder) {
        FilterSortOrder.DISTANCE -> list.sortedWith(compareBy { it.distance })
        FilterSortOrder.LOWEST_PRICE -> list.sortedWith(
                compareBy {
                    // fallback to max value so it would show at bottom of search results IF null
                    it.getLowestRate(includeTaxesAndFees)?.localValue.getOrDefault(Double.MAX_VALUE)
                }
        )

        FilterSortOrder.HIGHEST_PRICE -> list.sortedWith(
                compareByDescending {
                    // fallback to min value so it would show at bottom of search results IF null
                    it.getLowestRate(includeTaxesAndFees)?.localValue.getOrDefault(Double.MIN_VALUE)
                }
        )

        FilterSortOrder.CITY -> list.sortedWith(compareBy(nullsLast()) { it.city?.orNull() })
        FilterSortOrder.GUEST_RATINGS -> list.sortedWith(compareByDescending { it.averageRating })
        FilterSortOrder.POINTS -> list.sortedWith(
                compareBy {
                    // fallback to max value so it would show at bottom of search results IF null
                    it.points.getOrDefault(Int.MAX_VALUE)
                }
        )
        // we do not do app side sorting for this sort option - it already sorted in the response, so just return the list
        FilterSortOrder.RECOMMENDED -> list
    }

    /**
     * Get a Pair of the min and max Rate price from the [cachedLARItems] excluding items
     * without rates(unavailable, sold out, etc).
     *
     * @return Pair(RatePrice, RatePrice)
     */
    private fun getMinMaxRatePrices(includeTaxesAndFees: Boolean): Pair<RatePrice?, RatePrice?> {
        if (cachedLARItems.isEmpty() || areResultsMultiCurrency()) return Pair(null, null)

        // filter out cases where Lar items might not have any rates... sold out, not open etc..
        val larItemsWithRates = cachedLARItems.filter { it.lowestRate != null }

        val min = larItemsWithRates.minByOrNull { it.lowestRate?.localValue ?: Double.MIN_VALUE }
                ?.getLowestRate(
                        includeTaxesAndFees
                )

        val max = larItemsWithRates.maxByOrNull { it.lowestRate?.localValue ?: Double.MAX_VALUE }
                ?.getLowestRate(
                        includeTaxesAndFees
                )
        // Workaround for ticket: CNAPP-5425
        return when {
            min != null && max != null && min.originValue > max.originValue -> Pair(null, null)
            else -> Pair(min, max)
        }
    }

    private suspend fun RatePrice?.convertToPreferredCurrency(
            currencyCode: CurrencyType?
    ): RatePrice? =
            this?.let {
                exchangeRateRepository.convertRatePrice(it, currencyCode)
            }

    /**
     * Initialize price filters with the current [larCurrencyType] whenever the [cachedLARItems] are assigned new data.
     * This happens in two places:
     *
     * 1. on API success
     * 2. on [filterLARList]
     *
     * Must be called after [cachedLARItems] are set.
     */
    private suspend fun initializePriceFiltersWithLARCurrency() {
        val search = bookingRepository.booking().first().search
        val filters = search.filters
        val hotelCurrencySelected: Boolean = search.currencyCode == null
        val priceFiltersNotInit: Boolean = filters?.priceFilters == null
        if (hotelCurrencySelected && !areResultsMultiCurrency() && priceFiltersNotInit) {
            larCurrencyType?.let {
                bookingRepository.updateSearch {
                    copy(
                            filters = filters?.copy(
                                    priceFilters = PriceFilterModel(filterCurrency = it)
                            )
                    )
                }
            }
        }
    }
}
