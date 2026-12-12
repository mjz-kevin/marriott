package com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.core.extensions.getEnumValue
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrTrue
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.core.persistence.models.filter.CurrencyType
import com.marriott.mrt.v10.core.persistence.models.filter.DistanceFilterModel
import com.marriott.mrt.v10.core.persistence.models.filter.FilterBrand
import com.marriott.mrt.v10.core.persistence.models.filter.PointsFilterModel
import com.marriott.mrt.v10.core.persistence.models.filter.PriceFilterModel
import com.marriott.mrt.v10.core.persistence.models.filter.UserFiltersModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.filter.FilterRepository
import com.marriott.mrt.v10.core.repositories.lowest_available_rate.LARRepository
import com.marriott.mrt.v10.core.repositories.search.SearchLocationBuilder
import com.marriott.mrt.v10.core.util.CrashReporterUtils.getFiltersDataForSearchResultsMoment
import com.marriott.mrt.v10.core.util.LengthUtils.formattedDistanceString
import com.marriott.mrt.v10.core.util.LengthUtils.isLocaleMetric
import com.marriott.mrt.v10.core.util.LengthUtils.metersToLocaleDistance
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.base.SearchFiltersActions
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.base.SearchFiltersUtils
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.SearchResultsFiltersTab
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.FilterAmenityTileItem
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.FilterBrandRowTileListItem
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.FilterBrandTierHeaderTileListItem
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.FilterBrandTierTileItem
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.FilterBrandTileItem
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.FilterRangeSliderTileListItem
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.FilterSectionAnchorTileListItem
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.FilterSectionTileListItem
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.FilterSliderTileListItem
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.FilterSpinnerTileListItem
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.FilterToggleTileListItem
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.SearchResultsFiltersContentBaseItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.DecimalFormat
import javax.inject.Inject

private const val DEFAULT_FILTER_PRICE_MIN: Int = 0
private const val DEFAULT_FILTER_PRICE_MAX: Int = 999999999
private const val FILTER_DELAY_MILLIS: Long = 500
private const val BRAND_GRID_COLUMNS = 3

@HiltViewModel
class SearchResultsFiltersViewModel @Inject constructor(
    private val applicationScope: CoroutineScope,
    override val bookingRepository: BookingRepository,
    override val filterRepository: FilterRepository,
    override val larRepository: LARRepository,
    override val contentResolver: MRTContentResolver,
    override val authManager: AuthManager,
    override val configRepository: ConfigRepository,
    override val featureFlagRepository: FeatureFlagRepository,
    analytics: SearchResultsFiltersAnalytics,
) : MarriottBaseComposeViewModel<SearchResultsFiltersState, SearchResultsFiltersEvents, SearchResultsFiltersIntent>(
    baseAnalytics = analytics,
),
    SearchResultsFiltersDependencyProvider,
    SearchFiltersActions by SearchFiltersUtils(
        bookingRepository,
        larRepository,
        filterRepository,
        featureFlagRepository,
        authManager,
        contentResolver,
    ) {

    private val bookingFlow = bookingRepository.booking()
    private val filtersFlow = filterRepository.getUserFiltersFlow()
    private var ignoreFilterChanges: Boolean = false

    private lateinit var filters: UserFiltersModel
    private lateinit var bookingSearchModel: SearchModel

    private var currencySelection: CurrencyType? = null

    private var includeTaxesAndFees: Boolean = false
    private var isAllInclusiveFilterEnabled = false

    private val decimalFormatterBigNumber by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }

    private var filterJob: Job? = null
    private var initialBrandsSelected: List<FilterBrand>? = null
    private var isCountryOrStateSearch: Boolean? = null

    private var brandTierTileItems: List<FilterBrandTierTileItem> = emptyList()

    private val filterSections
        get() = currentState.filterSections

    init {
        logFiltersInfo("Initializing Search Results Filters screen...")

        viewModelScope.launch {
            isAllInclusiveFilterEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.SEARCH_RESULTS_ALL_INCLUSIVE_FEATURE,
            )

            bookingSearchModel = bookingFlow.first().search
            val initialFilters = filtersFlow.first()
            filters = bookingSearchModel.filters ?: initialFilters
            initialBrandsSelected = filters.brands
            isCountryOrStateSearch = isCountryOrStateSearch(bookingSearchModel)
            currencySelection = bookingSearchModel.currencyCode
            includeTaxesAndFees = bookingSearchModel.includeTaxesAndFees

            buildFilterSections()
            filterSearchResults()
        }
    }

    override fun buildInitialState(): SearchResultsFiltersState = SearchResultsFiltersState()

    override fun processContentIntent(intent: SearchResultsFiltersIntent) {
        processIntent(intent)
    }

    /**
     * Invoked whenever a filter is changed. Stores the user's current filter selections in [filters].
     */
    private fun onFilterChanged() {
        if (::filters.isInitialized && !ignoreFilterChanges) {
            if (filterJob?.isActive == true) {
                filterJob?.cancel()
            }

            filterJob = applicationScope.launch {
                delay(FILTER_DELAY_MILLIS)
                filterSections.forEachFilterItem { item ->
                    when (item) {
                        is FilterToggleTileListItem -> {
                            when (item.tileItemType) {
                                FilterToggleTileListItem.TileItemType.INCLUDE_TAXES_FEES -> {
                                    updateTaxesAndFeesToggle(item.isToggleEnabled())
                                }

                                FilterToggleTileListItem.TileItemType.AVAILABLE_HOTELS_ONLY -> {
                                    updateAvailableHotelsToggle(item.isToggleEnabled())
                                }
                            }
                        }

                        is FilterRangeSliderTileListItem -> handleFilterRangeSliderTileListItem(item)

                        is FilterSectionTileListItem -> {
                            filters = when (item.tileItemType) {
                                FilterSectionTileListItem.TileItemType.AMENITIES -> {
                                    filters.copy(amenities = item.getSelectedFilters().filterIsInstance<Amenity>())
                                }

                                FilterSectionTileListItem.TileItemType.PROPERTY_TYPE -> {
                                    filters.copy(propertyTypes = item.getSelectedFilters().filterIsInstance<Amenity>())
                                }
                            }
                        }

                        is FilterSliderTileListItem -> {
                            val sliderValue = item.getSliderValue()
                            filters = filters.copy(
                                distance = if (sliderValue != item.initialMax) {
                                    DistanceFilterModel(
                                        distance = sliderValue,
                                        formattedDistance = formattedDistanceString(
                                            distance = sliderValue.toDouble(),
                                            contentResolver = contentResolver,
                                        ).getOrDefault(),
                                    )
                                } else {
                                    null
                                },
                            )
                        }

                        else -> {}
                    }
                }

                if (brandTierTileItems.isNotEmpty()) {
                    syncBrandFilters()
                }

                filterSearchResults()
            }
        }
    }

    private suspend fun handleFilterRangeSliderTileListItem(item: FilterRangeSliderTileListItem) {
        when (item.tileItemType) {
            FilterRangeSliderTileListItem.TileItemType.PRICE -> {
                val currentPriceFilterCurrency = bookingRepository.booking()
                    .first().search.filters?.priceFilters?.filterCurrency

                filters = filters.copy(
                    priceFilters = (
                        currencySelection
                            ?: filters.priceFilters?.filterCurrency
                            ?: currentPriceFilterCurrency
                        )?.let {
                            val priceFilters = getRawPriceFilters(
                                item.getSelectedMinValueFilter(),
                                item.getSelectedMaxValueFilter(),
                            )
                            PriceFilterModel(
                                priceMin = priceFilters.first?.toDouble(),
                                priceMax = priceFilters.second?.toDouble(),
                                filterCurrency = it,
                            )
                        },
                )
            }

            FilterRangeSliderTileListItem.TileItemType.POINTS -> {
                filters = filters.copy(
                    pointsFilters = PointsFilterModel(
                        pointsMax = item.getSelectedMaxValueFilter(),
                        pointsMin = item.getSelectedMinValueFilter(),
                    ),
                )
            }
        }
    }

    private fun onCurrencyChanged(text: String) {
        if (::filters.isInitialized && !ignoreFilterChanges) {
            viewModelScope.launch {
                currencySelection = text.getEnumValue<CurrencyType>()
                val resetPriceFilter = currencySelection != filters.priceFilters?.filterCurrency

                if (resetPriceFilter) {
                    val priceFilters = currencySelection?.let { PriceFilterModel(filterCurrency = it) }
                    filters = filters.copy(priceFilters = priceFilters)
                    bookingRepository.updateSearch {
                        copy(
                            currencyCode = currencySelection,
                            filters = this.filters?.copy(priceFilters = priceFilters),
                        )
                    }
                }

                logFiltersBreadcrumb("onCurrencyChanged", "new currency code $text")

                larRepository.applyAppSideFiltering(filters, includeTaxesAndFees, currencySelection)

                filterSections.filterItemsOfType<FilterRangeSliderTileListItem>()
                    .firstOrNull { it.tileItemType == FilterRangeSliderTileListItem.TileItemType.PRICE }
                    ?.apply {
                        setVisibility(!(currencySelection == null && larRepository.areResultsMultiCurrency()))
                        updateLabelPlaceholder(text)
                    }

                updatePriceRangeSlider()
                onFilterChanged()
            }
        }
    }

    fun onCloseClicked() {
        sendEvent(SearchResultsFiltersEvents.NavigateBack)
    }

    fun onClearAllClicked() {
        ignoreFilterChanges = true
        viewModelScope.launch {
            filterSections.forEachFilterItem {
                when (it) {
                    is FilterSpinnerTileListItem -> it.clearFilter()
                    is FilterToggleTileListItem -> it.clearFilter()
                    is FilterRangeSliderTileListItem -> it.clearFilter()
                    is FilterSectionTileListItem -> it.clearFilter(getCategorySearchItemsToRetain())
                    is FilterSliderTileListItem -> it.clearFilter()
                }
            }
            brandTierTileItems.forEach { it.clearFilters(getCategorySearchItemsToRetain()) }
            ignoreFilterChanges = false
            onCurrencyChanged(getCurrencyTextOptions()[0])
        }
    }

    fun onShowResultsClicked() {
        val isRequery = isCountryOrStateSearch == true &&
            !isBrandsSelectionIdentical(initialBrandsSelected, filters.brands)
        val scope = if (isRequery) applicationScope else viewModelScope

        scope.launch {
            updateLoadingState(true)

            saveNewFilters(newFilters = filters, saveToProfile = false, currencyCode = currencySelection)
            applySearchFilters()
            logFiltersInfo("Filters - onShowResultsClicked")

            sendEvent(SearchResultsFiltersEvents.NavigateBack)
            if (isRequery) getSearchResults()
        }
    }

    private suspend fun buildFilterSections() {
        val currencyIndex = currencySelection?.index.getOrDefault(0)
        val prices = larRepository.getMinAndMaxPrices(includeTaxesAndFees)
        val minimum = prices.first?.toInt().getOrDefault(DEFAULT_FILTER_PRICE_MIN)
        val maximum = prices.second?.toInt().getOrDefault(DEFAULT_FILTER_PRICE_MAX) + 1

        ensureBrandTierTileItems(filters.brands)

        val list = mutableListOf<SearchResultsFiltersContentBaseItem<*>>().apply {
            add(FilterSectionAnchorTileListItem(SearchResultsFiltersTab.DISPLAY_PREFERENCE))
            add(
                FilterToggleTileListItem(
                    tileItemType = FilterToggleTileListItem.TileItemType.INCLUDE_TAXES_FEES,
                    labelResId = R.string.FULL_PRICE_DISPLAY_TOGGLE_LABEL_FULL_TEXT,
                    initialState = bookingSearchModel.includeTaxesAndFees,
                    dependencies = this@SearchResultsFiltersViewModel,
                ),
            )
            add(
                FilterToggleTileListItem(
                    tileItemType = FilterToggleTileListItem.TileItemType.AVAILABLE_HOTELS_ONLY,
                    labelResId = R.string.SEARCH_FILTER_AVAILABLE_HOTELS_ONLY_TITLE,
                    initialState = filters.showAvailableOnly.getOrTrue(),
                    dependencies = this@SearchResultsFiltersViewModel,
                ),
            )
            add(
                FilterSpinnerTileListItem(
                    tileItemType = FilterSpinnerTileListItem.TileItemType.CURRENCY,
                    headingLabelResId = R.string.CHECK_IN_CURRENCY,
                    spinnerOptions = getCurrencyTextOptions(),
                    initialIndex = currencyIndex,
                    dependencies = this@SearchResultsFiltersViewModel,
                ),
            )
            buildPointsFilterSection()?.let { add(it) }
            if (prices.first != null && prices.second != null) {
                add(
                    FilterRangeSliderTileListItem(
                        labelResId = R.string.SEARCH_FILTER_RANGE_SLIDER_TITLE,
                        tileItemType = FilterRangeSliderTileListItem.TileItemType.PRICE,
                        initialLabelPlaceholder = getCurrencyTextOptions()[currencyIndex],
                        initialMin = minimum,
                        initialSelectedMin = filters.priceFilters?.priceMin?.toInt().getOrDefault(minimum),
                        initialMax = maximum,
                        initialSelectedMax = filters.priceFilters?.priceMax?.toInt().getOrDefault(maximum),
                        initialIsVisible = !(currencyIndex == 0 && larRepository.areResultsMultiCurrency()),
                        decimalFormat = decimalFormatterBigNumber,
                        dependencies = this@SearchResultsFiltersViewModel,
                    ),
                )
            }
            buildDistanceFilterSection()?.let { add(it) }
            add(FilterSectionAnchorTileListItem(SearchResultsFiltersTab.AMENITIES))
            add(buildPropertyTypeSection(filters.propertyTypes))
            add(buildAmenitySection(filters.amenities))
            appendBrandSectionItems(this)
        }

        updateState { copy(filterSections = list) }
    }

    private suspend fun ensureBrandTierTileItems(selectedBrands: List<FilterBrand>) {
        if (brandTierTileItems.isEmpty()) {
            brandTierTileItems = FilterBrand
                .getBrandsToDisplay(configRepository)
                .mapToFilterBrandTierTileItems(selectedBrands)
        }
    }

    private fun appendBrandSectionItems(
        list: MutableList<SearchResultsFiltersContentBaseItem<*>>
    ) {
        list.add(FilterSectionAnchorTileListItem(SearchResultsFiltersTab.BRAND))
        brandTierTileItems.forEachIndexed { index, tier ->
            list.add(
                FilterBrandTierHeaderTileListItem(
                    tier = tier,
                    isFirstTier = index == 0,
                )
            )
            val brandRows = tier.brandItems.chunked(BRAND_GRID_COLUMNS)
            brandRows.forEachIndexed { rowIndex, rowBrands ->
                list.add(
                    FilterBrandRowTileListItem(
                        tierResId = tier.tierResId,
                        rowIndex = rowIndex,
                        brandItems = rowBrands,
                        isLastRow = index == brandTierTileItems.lastIndex &&
                            rowIndex == brandRows.lastIndex,
                    ),
                )
            }
        }
    }

    private fun syncBrandFilters() {
        val selectedBrands = brandTierTileItems.flatMap { it.getSelectedFilters() }
        filters = filters.copy(brands = selectedBrands)
    }

    private fun onTabSelected(tab: SearchResultsFiltersTab) {
        if (currentState.selectedTab != tab) {
            updateState { copy(selectedTab = tab) }
        }
    }

    private fun Amenity.getFilterAmenityTileItem(isChecked: Boolean, isEnabled: Boolean): FilterAmenityTileItem =
        FilterAmenityTileItem(
            amenity = this,
            amenityLabel = this.textResId?.let { contentResolver.getString(this.textResId) },
            initialIsChecked = isChecked,
            initialIsEnabled = isEnabled,
            dependencies = this@SearchResultsFiltersViewModel,
        )

    private fun List<FilterBrand>.mapToFilterBrandTileItems(selectedBrands: List<FilterBrand>) =
        map { brand ->
            FilterBrandTileItem(
                brand = brand,
                initialIsChecked = selectedBrands.contains(brand),
                initialIsEnabled = !bookingSearchModel.area.category?.brands.orEmpty().contains(brand),
                dependencies = this@SearchResultsFiltersViewModel,
            )
        }

    private fun List<FilterBrand>.mapToFilterBrandTierTileItems(
        selectedBrands: List<FilterBrand>,
    ): List<FilterBrandTierTileItem> {
        val orderList = listOf(
            R.string.BRANDS_LUXURY_LABEL,
            R.string.BRANDS_PREMIUM_LABEL,
            R.string.BRANDS_SELECT_LABEL,
            R.string.BRANDS_MIDSCALE_LABEL,
            R.string.BRANDS_LONGER_STAYS_LABEL,
        )
        return groupBy { it.brandTierResId }.mapNotNull { (tierResId, brandsList) ->
            tierResId?.let {
                FilterBrandTierTileItem(
                    tierResId = it,
                    brandItems = brandsList.mapToFilterBrandTileItems(selectedBrands),
                    filtersToRetain = getCategorySearchItemsToRetain(),
                    dependencies = this@SearchResultsFiltersViewModel,
                )
            }
        }.sortedWith(compareBy { orderList.indexOf(it.tierResId) })
    }

    private fun getCurrencyTextOptions(): Array<String> {
        val list = CurrencyType.getCurrencyTextOptions() as ArrayList
        list.add(0, contentResolver.getString(R.string.CURRENCY_SELECTOR_CELL_DEFAULT))
        return list.toTypedArray()
    }

    private suspend fun updateTaxesAndFeesToggle(includeFullPrice: Boolean) {
        if (includeTaxesAndFees != includeFullPrice) {
            bookingRepository.updateSearch { copy(includeTaxesAndFees = includeFullPrice) }
            includeTaxesAndFees = includeFullPrice
            logFiltersBreadcrumb("updateTaxesAndFeesToggle", "includeTaxesAndFees = $includeFullPrice")
            updatePriceRangeSlider()
        }
    }

    private suspend fun updateAvailableHotelsToggle(showAvailableOnly: Boolean) {
        if (filters.showAvailableOnly != showAvailableOnly) {
            val newFilters = bookingSearchModel.filters?.copy(showAvailableOnly = showAvailableOnly)
            bookingRepository.updateSearch { copy(filters = newFilters) }
            filters = filters.copy(showAvailableOnly = showAvailableOnly)
            logFiltersBreadcrumb(
                "updateAvailableHotelsToggle",
                "showAvailableOnly = $showAvailableOnly, fetching new search results...",
            )
            fetchSearchResults()
        }
    }

    private suspend fun updatePriceRangeSlider() = withContext(Dispatchers.Main) {
        filterSections.filterItemsOfType<FilterRangeSliderTileListItem>()
            .firstOrNull { it.tileItemType == FilterRangeSliderTileListItem.TileItemType.PRICE }
            ?.let { rangeSlider ->
                val prices = larRepository.getMinAndMaxPrices(includeTaxesAndFees)

                val min = prices.first?.toInt().getOrDefault(DEFAULT_FILTER_PRICE_MIN)
                val max = prices.second?.toInt().getOrDefault(DEFAULT_FILTER_PRICE_MAX) + 1
                val selectedMin = filters.priceFilters?.priceMin
                val selectedMax = filters.priceFilters?.priceMax

                logFiltersBreadcrumb(
                    "updatePriceRangeSlider",
                    "price filters set to [$selectedMin, $selectedMax] from range [$min, $max] in $currencySelection",
                )

                rangeSlider.updateRangeAndSelection(
                    min = min,
                    max = max,
                    selectedMin = selectedMin?.toInt(),
                    selectedMax = selectedMax?.toInt(),
                )
            }
    }

    private fun getRawPriceFilters(minPriceFilter: Int?, maxPriceFilter: Int?): Pair<Int?, Int?> {
        val pricesAndCurrency = larRepository.getMinAndMaxPrices(includeTaxesAndFees)
        val rawCurrency: String? = pricesAndCurrency.third
        val transformedCurrency: String? = currencySelection?.name

        return when {
            rawCurrency == transformedCurrency || transformedCurrency == null -> Pair(minPriceFilter, maxPriceFilter)
            rawCurrency == null -> Pair(null, null)
            else -> {
                val minPriceRaw: Int? = pricesAndCurrency.first?.toInt()
                val maxPriceRaw: Int? = pricesAndCurrency.second?.toInt()
                Pair(minPriceRaw, maxPriceRaw)
            }
        }
    }

    private suspend fun fetchSearchResults() {
        updateLoadingState(true)
        getSearchResults()
        updatePriceRangeSlider()
        updateLoadingState(false)
    }

    private suspend fun updateLoadingState(isLoading: Boolean) = withContext(Dispatchers.Main) {
        updateState { copy(isButtonLoading = isLoading) }
    }

    private suspend fun filterSearchResults() = withContext(Dispatchers.Main) {
        val results = larRepository.filterLARList(filters, includeTaxesAndFees, currencySelection)
        updateState {
            copy(
                showResultsButtonText = when {
                    isCountryOrStateSearch == true &&
                        !isBrandsSelectionIdentical(initialBrandsSelected, filters.brands) ->
                        contentResolver.getString(R.string.SEARCH_RESULTS_SHOW_ALL_RESULTS)

                    results.isEmpty() -> contentResolver.getString(R.string.SEARCH_RESULTS_NO_RESULTS)

                    else -> contentResolver.getQuantityString(
                        R.plurals.SEARCH_FILTER_SHOW_XXX_RESULTS,
                        results.size,
                        results.size,
                    )
                },
            )
        }
    }

    private fun buildPropertyTypeSection(selectedPropertyTypes: List<Amenity>) = FilterSectionTileListItem(
        tileItemType = FilterSectionTileListItem.TileItemType.PROPERTY_TYPE,
        tileItems = Amenity.getPropertyTypeAmenities().map {
            val text = it.textResId?.let { resId -> contentResolver.getString(resId) }.orEmpty()
            FilterAmenityTileItem(
                amenity = it,
                amenityLabel = text,
                initialIsChecked = selectedPropertyTypes.contains(it),
                initialIsEnabled = !bookingSearchModel.area.category?.categoryAmenities.orEmpty().contains(it),
                dependencies = this@SearchResultsFiltersViewModel,
            )
        },
        dependencies = this@SearchResultsFiltersViewModel,
    )

    private fun getCategorySearchItemsToRetain(): List<String> =
        bookingSearchModel.area.category?.let { categoryModel ->
            categoryModel.categoryAmenities.mapNotNull { amenity ->
                amenity.textResId?.let { contentResolver.getString(it) }
            } + categoryModel.brands.map { it.brandName.orEmpty() }
        }.orEmpty()

    private fun logFiltersInfo(message: String) = viewModelScope.launch {
        bookingSearchModel = bookingFlow.first().search
        CrashReporter.logInfo(
            message = message,
            properties = bookingSearchModel.filters?.getFiltersDataForSearchResultsMoment()?.apply {
                this["showResultsButtonText"] = currentState.showResultsButtonText
                this["isButtonLoading"] = currentState.isButtonLoading
                this["includeTaxesAndFees"] = bookingSearchModel.includeTaxesAndFees
                this["currencyCode"] = currencySelection.toString()
            },
        )
    }

    private fun logFiltersBreadcrumb(methodName: String, message: String) {
        CrashReporter.leaveBreadCrumb(SearchResultsFiltersViewModel::class.java, methodName, message)
    }

    private suspend fun buildPointsFilterSection(): FilterRangeSliderTileListItem? {
        val isPointsFilterEnabled = featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.SEARCH_RESULTS_POINTS_FILTER_FEATURE,
        )
        if (!isPointsFilterEnabled) return null
        return larRepository.getMinMaxPoints()
            ?.takeIf { it.first != it.second }
            ?.let { (minimum, maximum) ->
                FilterRangeSliderTileListItem(
                    labelResId = R.string.POINTS_PER_STAY,
                    tileItemType = FilterRangeSliderTileListItem.TileItemType.POINTS,
                    initialMin = minimum,
                    initialSelectedMin = filters.pointsFilters?.pointsMin.getOrDefault(minimum),
                    initialMax = maximum,
                    initialSelectedMax = filters.pointsFilters?.pointsMax.getOrDefault(maximum),
                    initialIsVisible = bookingSearchModel.isSearchingWithPoints(),
                    decimalFormat = decimalFormatterBigNumber,
                    dependencies = this@SearchResultsFiltersViewModel,
                )
            }
    }

    private suspend fun buildDistanceFilterSection(): FilterSliderTileListItem? {
        val isDistanceFilterEnabled = bookingSearchModel.hasLatLng && featureFlagRepository
            .isFlagEnabled(FeatureFlagEntry.SEARCH_RESULTS_DISTANCE_FILTER_FEATURE)
        if (!isDistanceFilterEnabled || larRepository.isSingleOrNoProperty()) return null
        val isLocaleMetric = isLocaleMetric()
        val distanceUnit = contentResolver.getString(
            if (isLocaleMetric) {
                R.string.PROPERTY_RESULTS_KILOMETERS
            } else {
                R.string.PROPERTY_RESULTS_MILES
            },
        )
        val distanceString = contentResolver.getString(R.string.PROPERTY_SEARCH_SORT_OPTIONS_DISTANCE_TITLE)
        val title = "$distanceString ($distanceUnit)"
        val minDistance = 0
        val maxDistance = metersToLocaleDistance(
            bookingSearchModel.area.location?.distance.getOrDefault(
                SearchLocationBuilder.SMART_DESTINATION_ACTUAL_RADIUS,
            ),
        ).toInt()

        return FilterSliderTileListItem(
            title = title,
            initialValue = filters.distance?.distance.getOrDefault(maxDistance).coerceIn(minDistance, maxDistance),
            initialMin = minDistance,
            initialMax = maxDistance,
            dependencies = this@SearchResultsFiltersViewModel,
        )
    }

    private fun buildAmenitySection(selectedAmenities: List<Amenity>): FilterSectionTileListItem {
        val categorySearchAmenities = bookingSearchModel.area.category?.categoryAmenities.orEmpty()
        var filteredAmenities = Amenity.getPrimaryAmenities()
        if (!isAllInclusiveFilterEnabled) {
            filteredAmenities = filteredAmenities.filterNot { it == Amenity.ALL_INCLUSIVE }
        }
        val primaryAmenityItems = filteredAmenities.map {
            it.getFilterAmenityTileItem(
                isChecked = selectedAmenities.contains(it),
                isEnabled = getIsEnabledForAmenityFilter(
                    isCategorySearchAmenity = !categorySearchAmenities.contains(it),
                    amenity = it,
                ),
            )
        }
        val secondaryAmenityItems = Amenity.getSecondaryAmenities().map {
            it.getFilterAmenityTileItem(
                isChecked = selectedAmenities.contains(it),
                isEnabled = !categorySearchAmenities.contains(it),
            )
        }
        return FilterSectionTileListItem(
            tileItemType = FilterSectionTileListItem.TileItemType.AMENITIES,
            tileItems = primaryAmenityItems + secondaryAmenityItems,
            dependencies = this@SearchResultsFiltersViewModel,
        )
    }

    private fun getIsEnabledForAmenityFilter(
        isCategorySearchAmenity: Boolean,
        amenity: Amenity,
    ): Boolean {
        if (isAllInclusiveFilterEnabled && amenity == Amenity.ALL_INCLUSIVE &&
            bookingSearchModel.filters?.allInclusivePropertiesInResults == false
        ) {
            return false
        }

        return isCategorySearchAmenity
    }

    private fun isCountryOrStateSearch(search: SearchModel): Boolean {
        val isLatLongSearch = search.hasLatLng
        val isAnywhereSearch = search.area.isMBOPAnywhereSearch && search.area.location == null
        val isLocationlessCategorySearch = search.isCategorySearch && search.area.location == null
        return !(isLatLongSearch || isAnywhereSearch || isLocationlessCategorySearch)
    }

    @SuppressWarnings("ReturnCount")
    private fun isBrandsSelectionIdentical(
        initialBrands: List<FilterBrand>?,
        currentBrands: List<FilterBrand>?,
    ): Boolean {
        if (initialBrands === currentBrands) return true
        if (initialBrands == null || currentBrands == null) return false
        return initialBrands.containsAll(currentBrands) && currentBrands.containsAll(initialBrands)
    }

    override fun processIntent(intent: SearchResultsFiltersIntent) {
        when (intent) {
            SearchResultsFiltersIntent.OnCloseClick -> onCloseClicked()
            SearchResultsFiltersIntent.OnClearAllClick -> onClearAllClicked()
            SearchResultsFiltersIntent.OnShowResultsClick -> onShowResultsClicked()
            SearchResultsFiltersIntent.OnFilterChanged -> onFilterChanged()
            is SearchResultsFiltersIntent.OnTabSelected -> onTabSelected(intent.tab)
            is SearchResultsFiltersIntent.OnCurrencyChanged -> onCurrencyChanged(intent.text)
            is SearchResultsFiltersIntent.OnDispatchEvent -> sendEvent(intent.event)
        }
    }
}

private inline fun <reified T> List<SearchResultsFiltersContentBaseItem<*>>.filterItemsOfType(): List<T> =
    filterIsInstance<T>()

private suspend fun List<SearchResultsFiltersContentBaseItem<*>>.forEachFilterItem(
    action: suspend (Any) -> Unit,
) {
    for (item in this) {
        action(item)
    }
}
