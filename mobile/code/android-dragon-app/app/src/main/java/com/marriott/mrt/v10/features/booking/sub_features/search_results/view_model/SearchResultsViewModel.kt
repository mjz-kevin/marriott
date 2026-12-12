package com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model

import android.location.Address
import android.location.Geocoder
import android.os.Build
import androidx.lifecycle.viewModelScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.contains
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.CALENDAR
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.DIALER
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.FLEX_CALENDAR
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.FNA_INFO
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.HOTEL_DETAILS
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_PHOTOS_INFO
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_USER_REWARDS
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.RLM
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ROOMS_AND_GUEST
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.SEARCH_OPTIONS
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.SEARCH_RESULTS_FILTERS
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.SEARCH_RESULTS_SORT
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.SNACK_BAR_LABEL
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.SearchResultsScreen.TRANSACTION
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.SearchResultsScreenTimer.PROPERTY_TIMER_LAR_TIMER
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.SearchResultsScreenTimer.TRANSACTION_FULL_SEARCH_TIMER
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.TIMER_SCREEN_LOAD
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.dependency_injection.CoreModule
import com.marriott.mrt.v10.core.location.LocationFailure
import com.marriott.mrt.v10.core.location.LocationManager
import com.marriott.mrt.v10.core.location.LocationNoGPS
import com.marriott.mrt.v10.core.location.LocationNoPermissions
import com.marriott.mrt.v10.core.location.LocationSuccess
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.core.persistence.models.filter.AmenityType
import com.marriott.mrt.v10.core.persistence.models.filter.CurrencyType
import com.marriott.mrt.v10.core.persistence.models.filter.FilterChipType
import com.marriott.mrt.v10.core.persistence.models.filter.FilterSortOrder
import com.marriott.mrt.v10.core.persistence.models.filter.UserFiltersModel
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.LARItem
import com.marriott.mrt.v10.core.persistence.models.offer.OfferModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.search.AreaModel
import com.marriott.mrt.v10.core.persistence.models.search.LocationModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.filter.FilterRepository
import com.marriott.mrt.v10.core.repositories.lowest_available_rate.LARRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.search.RecentBookingSearchRepository
import com.marriott.mrt.v10.core.repositories.search.RecentViewedRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.util.CrashReporterUtils.getFiltersDataForSearchResultsMoment
import com.marriott.mrt.v10.core.util.CrashReporterUtils.getParametersForSearchResultsMoment
import com.marriott.mrt.v10.core.util.CrashReporterUtils.getParametersForSearchResultsTimerMoment
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import com.marriott.mrt.v10.core.util.LengthUtils
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.NetworkExtensions.reason
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.formatCal
import com.marriott.mrt.v10.core.util.date.formatNullableMs
import com.marriott.mrt.v10.core.util.diffUtil
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.adapter_model.ToggleAndTextTileActions
import com.marriott.mrt.v10.features.booking.common.MGPSearchUtils.maximumSelectableRateCodes
import com.marriott.mrt.v10.features.booking.common.RateTypeCode
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_MRW
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_POINTS
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_POINTS_SAVERS
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_STANDARD
import com.marriott.mrt.v10.features.booking.common.RewardsMessageActions
import com.marriott.mrt.v10.features.booking.common.RewardsMessageUtils
import com.marriott.mrt.v10.features.booking.common.SearchResultsUtils
import com.marriott.mrt.v10.features.booking.common.getFormattedNumber
import com.marriott.mrt.v10.features.booking.sub_features.category_search.CategorySearchUtils
import com.marriott.mrt.v10.features.booking.sub_features.mandatory_fees.MandatoryFeesUtils
import com.marriott.mrt.v10.features.booking.sub_features.search_options.view_model.SearchOptionsAnalytics
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model.SearchResultsErrorEmptyActions
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model.SearchResultsErrorEmptyItem
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model.SearchResultsHotelCardTileActions
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model.SearchResultsHotelCardTileItem
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model.SearchResultsHotelTileActions
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model.SearchResultsHotelTileItem
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.base.SearchFiltersActions
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.base.SearchFiltersUtils
import com.marriott.mrt.v10.features.wishlist.common.WishListActionResult
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActionImpl
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActions
import com.marriott.mrt.v10.model.property.ImageModel
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileComposeItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.dropWhile
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.text.DecimalFormat
import java.util.Locale
import javax.inject.Inject
import javax.inject.Named

@HiltViewModel
class SearchResultsViewModel @Inject constructor(
    private val applicationScope: CoroutineScope,
    private val bookingRepository: BookingRepository,
    private val larRepository: LARRepository,
    private val propertyRepository: PropertyRepository,
    recentViewedRepository: RecentViewedRepository,
    private val recentBookingSearchRepository: RecentBookingSearchRepository,
    private val userRepository: UserRepository,
    private val authManager: AuthManager,
    private val contentResolver: MRTContentResolver,
    private val dateResolver: MRTDateResolver,
    private val analytics: SearchResultsAnalytics,
    private val tracker: SearchResultsTracker,
    private val featureFlagRepository: FeatureFlagRepository,
    private val brandInfo: BrandInfo,
    private val mandatoryFeesUtils: MandatoryFeesUtils,
    private val locationManager: LocationManager,
    private val searchResultsUtils: SearchResultsUtils,
    private val configRepository: ConfigRepository,
    private val wishlistRepository: WishlistRepository,
    private val filterRepository: FilterRepository,
    private val categorySearchUtils: CategorySearchUtils,
    private val searchOptionAnalytics: SearchOptionsAnalytics,
    @Named(CoreModule.DISPATCHER_IO)
    private val dispatcherIO: CoroutineDispatcher
) : MarriottBaseViewModel<SearchResultsState, SearchResultsEvents>(analytics),
    SearchResultsHotelTileActions,
    ToggleAndTextTileActions,
    SearchResultsErrorEmptyActions,
    SearchResultsHotelCardTileActions,
    RewardsMessageActions by RewardsMessageUtils(
        authManager,
        userRepository,
        bookingRepository,
        featureFlagRepository,
        configRepository
    ),
    WishListInfoActions by WishListInfoActionImpl(
        wishlistRepository,
        userRepository,
        contentResolver,
        featureFlagRepository
    ),
    SearchFiltersActions by SearchFiltersUtils(
        bookingRepository,
        larRepository,
        filterRepository,
        featureFlagRepository,
        authManager,
        contentResolver
    ) {

    companion object {
        private val TAG: String by lazy { SearchResultsViewModel::class.java.simpleName }
        private const val MAX_OCCUPANCY_GUESTS_LIMIT = 5
        private const val MAX_OCCUPANCY_MIN_PERCENT = 25
        private const val HORIZONTAL_DELAY = 1000L
    }

    /**
     * APP-22334
     * To prevent analytics track state submission in background when screen is navigated to RLM or
     * navigated forward in the flow and the screen is not active on foreground.
     * Prevents redundant LAR analytics call that happens from the user changing search criteria on RLM
     * Resetting the value to false in onResume of fragment
     * */
    var skipRLMAnalytics: Boolean = false

    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }

    private val pointsRate by lazy {
        Pair(contentResolver.getString(R.string.SEARCH_RATE_POINTS), CODE_POINTS)
    }

    private val bookingFlow = bookingRepository.booking()
    private val recentlyViewedFlow = recentViewedRepository.getPropertyIdsViewedWithin30DaysFlow()
    private var listOfAllInclusiveProperties = emptyList<String>()

    private var address: Triple<String, String, String>? = null
    private var searchCount: Int = 1

    /**
     * Search started is set to false until the user clicks on search or deeplink that take the users
     * to the search results page making the necessary api calls.
     */
    private var searchStarted: Boolean = false

    private var didShowLarFailureRetrySnackBar = false

    private var initialFilters: UserFiltersModel? = null

    /**
     * quickAccessFilters used for Quick Access Filters,
     * initialFilters used for Sort Order
     */
    private var quickAccessFilters: UserFiltersModel? = null
    private var quickAccessFilterUpdateJob: Job? = null

    /**
     * This city quick access filter map got from remote config, given a city alias (e.g "上海")
     * will get its quick filters (e.g ["new","ev-charging","airport-shuttle","family"]).
     */
    private var cityQuickAccessFilterMap: Map<String, List<String>>? = null
    private var isAllInclusiveFilterEnabled = false
    private var isRecommendedSortOptionEnabled = false
    private var isDTTGeolocationLAREnabled = false
    private var isDTTByPropertyIdsLAREnabled = false
    private var isDTTByLocationLAREnabled = false
    private var isQuickAccessFilterEnabled: Boolean =
        FeatureFlagEntry.MRT_CN_SEARCH_QUICK_ACCESS_FILTER_FEATURE.defaultValueAsBoolean

    private var apiErrorCode: String? =
        null // used to track the relevant API error that occurred, if any

    private val wishlistInfoActions: WishListInfoActions by lazy {
        this@SearchResultsViewModel
    }

    init {
        viewModelScope.launch(dispatcherIO) {
            isRecommendedSortOptionEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.RECOMMENDED_SORT_ORDER_FEATURE
            )

            isAllInclusiveFilterEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.SEARCH_RESULTS_ALL_INCLUSIVE_FEATURE
            )
            isDTTGeolocationLAREnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_DTT_BY_GEO_LAR_FEATURE
            )
            isDTTByPropertyIdsLAREnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_DTT_BY_PROPERTIES_LAR_FEATURE
            )
            isDTTByLocationLAREnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_DTT_BY_LOCATION_LAR_FEATURE
            )
            isQuickAccessFilterEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_CN_SEARCH_QUICK_ACCESS_FILTER_FEATURE
            )
            withContext(Dispatchers.Main) {
                updateState {
                    copy(
                        isQuickAccessFilterHeaderView = isQuickAccessFilterEnabled
                    )
                }
            }
            if (isAllInclusiveFilterEnabled) {
                listOfAllInclusiveProperties =
                    configRepository.config().first().allInclusiveProperties
            }
        }
        viewModelScope.launch {
            observeIsSearchUsePoints()
        }

        viewModelScope.launch {
            initQuickAccessFilters()
        }

        analytics.trackSearchBranchEvent()
    }

    private suspend fun initQuickAccessFilters() {
        if (quickAccessFilters != null) return
        val bookingSearchModel = bookingFlow.first().search
        quickAccessFilters = bookingSearchModel.filters ?: filterRepository.getUserFiltersFlow().first()
    }

    override fun buildInitialState() = SearchResultsState(isQuickAccessFilterHeaderView = isQuickAccessFilterEnabled)

    private suspend fun observeIsSearchUsePoints() {
        bookingFlow.distinctUntilChangedBy {
            it.search.isSearchingWithPoints()
        }.collect { booking ->
            updateState {
                copy(
                    isSearchUsePoints = booking.search.isSearchingWithPoints(),
                )
            }
        }
    }

    override fun onCleared() {
        applicationScope.launch {
            val properties = bookingFlow.first().search.getParametersForSearchResultsMoment(
                dateResolver
            )
            if (apiErrorCode != null) {
                // mark the moment as a failure because an API error occurred preventing user from proceeding
                CrashReporter.failTransaction(
                    tag = TRANSACTION,
                    reason = apiErrorCode,
                    properties = properties
                )
                CrashReporter.failTransaction(
                    TRANSACTION_FULL_SEARCH_TIMER,
                    properties = bookingFlow.first().search.getParametersForSearchResultsTimerMoment(
                        larResultSize = larRepository.larResults.value.value()?.size,
                        eAPIFeatureFlag = featureFlagRepository.isFlagEnabled(
                            FeatureFlagEntry.LAR_USE_EAPI
                        ),
                        apiError = larRepository.larResults.value.getApiError()
                    )
                )
            } else {
                // mark moment as cancelled because user abandoned search
                CrashReporter.cancelledTransaction(TRANSACTION, properties)
                CrashReporter.cancelledTransaction(
                    TRANSACTION_FULL_SEARCH_TIMER,
                    properties = bookingFlow.first().search.getParametersForSearchResultsTimerMoment(
                        larResultSize = larRepository.larResults.value.value()?.size,
                        eAPIFeatureFlag = featureFlagRepository.isFlagEnabled(
                            FeatureFlagEntry.LAR_USE_EAPI
                        ),
                        apiError = larRepository.larResults.value.getApiError()
                    )
                )
            }
        }
        super.onCleared()
    }

    /**
     * Navigates to the Room Rates, flex calendar, or dialer.
     */
    override fun onViewRateButtonClick(item: SearchResultsHotelTileItem) {
        onViewRateEvent(
            propertyCode = item.propertyCode,
            hotelName = item.hotelName,
            brandCode = item.brandCode,
            rate = item.ratePair,
            larModel = item.propertyLARModel,
            goToFlexCalendar = item.goToFlexCalendar,
            goToEditGuests = item.goToEditGuests,
            notActionable = item.notActionable,
            phoneNumber = item.phoneNumber,
            goToDialer = item.goToDialer,
            badgeTitle = item.badgeTitle.value
        )
    }

    /**
     * Navigates to the Room Rates, flex calendar, or dialer.
     */
    override fun onViewRateClicked(item: SearchResultsHotelCardTileItem) {
        onViewRateEvent(
            propertyCode = item.propertyCode,
            hotelName = item.hotelName,
            brandCode = item.brandCode,
            rate = item.ratePair,
            larModel = item.propertyLARModel,
            goToFlexCalendar = item.goToFlexCalendar,
            goToEditGuests = item.goToEditGuests,
            phoneNumber = item.phoneNumber,
            goToDialer = item.goToDialer,
            notActionable = item.notActionable,
            badgeTitle = item.badgeTitle.value
        )
    }

    override fun onFavoriteClick(item: SearchResultsHotelCardTileItem) {
        handleOnFavoriteClick(item.propertyCode, SearchResultsAnalytics.LAR_MAP_VIEW_PAGE_NAME)
    }

    private fun handleOnFavoriteClick(propertyCode: String, pageName: String) {
        viewModelScope.launch {
            if (authManager.customerIdFlow.first().isEmpty()) {
                sendEvent(SearchResultsEvents.NavigateToWishListPrompt)
            } else {
                addPropertyToWishlist(propertyCode).let {
                    when (it) {
                        is WishListActionResult.LaunchBottomSheet -> sendEvent(
                            SearchResultsEvents.NavigateToCreateWishList(
                                propertyCode,
                                it.viewMode
                            )
                        )

                        is WishListActionResult.Complete -> displayWishlistConfirmationMessage(
                            it.message,
                            propertyCode
                        )
                    }
                }
            }
        }
        analytics.trackWishlistPropertyHeartClick(pageName)
    }

    fun onSortButtonClick() {
        val sortLabel = contentResolver.getString(R.string.PROPERTY_SEARCH_SORT_RESULTS_TITLE)
        analytics.trackAction(
                showMapView = currentState.showMapView,
                action = "CTAButtonClick",
                loc = Value.LOC_BODY,
                linkDescription = sortLabel,
                modalName = null
        )
        if (!currentState.isLoading) {
            logSearchBreadcrumb("onSortButtonClick", SEARCH_RESULTS_SORT)
            sendEvent(
                SearchResultsEvents.NavigateToSingleChoiceFilter(
                    FilterChipType.SORT_ORDER
                )
            )
        }
    }

    fun onFilterButtonClick() {
        val filterLabel = contentResolver.getString(R.string.SEARCH_FILTER_TITLE)
        analytics.trackAction(
                showMapView = currentState.showMapView,
                action = "CTAButtonClick",
                loc = Value.LOC_BODY,
                linkDescription = filterLabel,
                modalName = null
        )
        if (!currentState.isLoading) {
            logSearchBreadcrumb("onFilterButtonClick", SEARCH_RESULTS_FILTERS)
            sendEvent(SearchResultsEvents.NavigateToSearchResultsFilters)
        }
    }

    fun onUsePointsClick() {
        viewModelScope.launch {
            val rateNameCodes = handleUsePointsToggle(
                searchModel = bookingFlow.first().staging,
                currentlyUsePoints = currentState.isTopModalUsePoints,
            )

            bookingRepository.updateStaging(shouldSave = false) {
                copy(rateNameCodes = rateNameCodes)
            }

            if (currentState.isTopModalUsePoints) {
                searchOptionAnalytics.trackBookWithPointsToggle()
            }
        }
    }

    fun onIncludeTaxesAndFeesToggle() {
        viewModelScope.launch {
            bookingRepository.updateSearch {
                copy(
                    includeTaxesAndFees = !currentState.includeTaxesAndFees
                )
            }
        }
    }

    private fun onUsePointsToggle() {
        viewModelScope.launch {
            val rateNameCodes = handleUsePointsToggle(
                searchModel = bookingFlow.first().search,
                currentlyUsePoints = currentState.isSearchUsePoints,
            )

            bookingRepository.updateSearch {
                copy(rateNameCodes = rateNameCodes)
            }

            if (currentState.isTopModalUsePoints) {
                analytics.trackUsePointsChipClick(currentState.showMapView)
            }
        }
    }

    @SuppressWarnings("CyclomaticComplexMethod")
    private fun onQuickAccessFilterClick(amenity: Amenity) {
        // Ignore clicks, when loading or multi-click too fast
        if (currentState.isLoading || quickAccessFilterUpdateJob?.isActive == true) return

        quickAccessFilterUpdateJob = viewModelScope.launch {
            val quickAccessFilterState = currentState.quickAccessFilterStates.firstOrNull {
                it.amenity == amenity
            }
            if (quickAccessFilterState == null) return@launch

            val updatedFilterState = quickAccessFilterState.copy(isChecked = !quickAccessFilterState.isChecked)
            var updatedFilters: UserFiltersModel? = null

            quickAccessFilters?.let {
                // The clicked amenity is not a PROPERTY_TYPE, so it's a primary/secondary amenity, which is saved in
                // UserFiltersModel's amenities
                if (amenity.amenityType != AmenityType.PROPERTY_TYPE) {
                    val updatedAmenities = when {
                        updatedFilterState.isChecked && !it.amenities.contains(amenity) -> {
                            it.amenities + listOf(amenity)
                        }
                        !updatedFilterState.isChecked && it.amenities.contains(amenity) -> {
                            it.amenities - listOf(amenity)
                        }
                        else -> {
                            // should not happen
                            it.amenities
                        }
                    }
                    updatedFilters = it.copy(amenities = updatedAmenities)
                } else {
                    val updatedPropertyTypes = when {
                        updatedFilterState.isChecked && !it.propertyTypes.contains(amenity) -> {
                            it.propertyTypes + listOf(amenity)
                        }

                        !updatedFilterState.isChecked && it.propertyTypes.contains(amenity) -> {
                            it.propertyTypes - listOf(amenity)
                        }

                        else -> {
                            // should not happen
                            it.propertyTypes
                        }
                    }
                    updatedFilters = it.copy(propertyTypes = updatedPropertyTypes)
                }
                saveNewFilters(
                    newFilters = updatedFilters,
                    saveToProfile = false,
                    currencyCode = bookingFlow.first().search.currencyCode
                )
                applySearchFilters()
                if (updatedFilterState.isChecked) {
                    val city = currentState.uiHeaderLocation
                    cityQuickAccessFilterMap?.get(city)?.indexOf(amenity.code)?.let { index ->
                        analytics.trackQuickAccessFilterClick(currentState.showMapView, index)
                    }
                }
            }
        }
    }

    private fun handleUsePointsToggle(
        searchModel: SearchModel,
        currentlyUsePoints: Boolean,
    ) = searchModel.rateNameCodes.let { rateCodes ->
        if (currentlyUsePoints) {
            rateCodes.filterNot { RateTypeCode.isInAllRedemptionRates(it.second) }.ifEmpty {
                listOf(contentResolver.getString(R.string.SEARCH_RATE_LOWEST_REGULAR) to CODE_STANDARD)
            }
        } else {
            rateCodes + pointsRate
        }
    }


    override fun onGalleryImageClick(
        item: RoomGalleryTileComposeItem,
        ratePair: Pair<Int, String>?,
        propertyLARModel: SelectedPropertyModel.PropertyLARModel
    ) {
        if (item.propertyCode != null && item.imageCaption != null) {
            trackingHotelClick(item.propertyCode, "Picture")
            handleHotelDetailsNavigation(
                propertyLARModel,
                item.propertyCode,
                item.imageCaption,
                item.brandCode,
                ratePair,
                item.goToFlexCalendar,
                item.goToDialer
            )
        }
    }

    override fun onHotelInfoTileClick(
        item: SearchResultsHotelTileItem
    ) {
        trackPropertyClick(item.propertyLARModel)
        trackingHotelClick(item.propertyCode, "HotelInfo")
        handleHotelDetailsNavigation(
            item.propertyLARModel,
            item.propertyCode,
            item.hotelName,
            item.brandCode,
            item.ratePair,
            item.goToFlexCalendar,
            item.goToDialer,
            item.badgeTitle.value
        )
    }

    override fun onHotelInfoCardClick(item: SearchResultsHotelCardTileItem) {
        trackPropertyClick(item.propertyLARModel)
        trackingHotelClick(item.propertyCode, "HotelInfo")
        handleHotelDetailsNavigation(
            item.propertyLARModel,
            item.propertyCode,
            item.hotelName,
            item.brandCode,
            item.ratePair,
            item.goToFlexCalendar,
            item.goToDialer,
            item.badgeTitle.value
        )
    }

    override suspend fun onLoadGalleryItemsForCardTile(propertyCode: String): List<ImageModel> {
        return onLoadGalleryItems(propertyCode)
    }

    override suspend fun onLoadGalleryItems(propertyCode: String): List<ImageModel> {
        val photos = propertyRepository.getMedia(propertyCode)
            .observeProperty()
            .addTransactionTimerProperty(TRANSACTION, PROPERTY_TIMER_PHOTOS_INFO)
            .filterTerminalValues()
            .first()

        return photos.value()?.images.orEmpty()
    }

    override fun onFavoriteClick(item: SearchResultsHotelTileItem) {
        handleOnFavoriteClick(item.propertyCode, SearchResultsAnalytics.LAR_LIST_VIEW_PAGE_NAME)
    }

    override fun onMandatoryFeesDetailsSelect(propertyCode: String) {
        sendEvent(SearchResultsEvents.NavigateToFeeDescription(propertyCode))
    }

    override fun onActionSelect(isError: Boolean) {
        if (isError) {
            // retry tap
            viewModelScope.launch {
                larRepository.findLowestRates(bookingFlow.first().search)
            }
        } else {
            // new dates tap
            logSearchBreadcrumb("onActionSelected", CALENDAR)
            sendEvent(SearchResultsEvents.NavigateToCalendar())
        }
    }

    private fun onRewardItemClick() {
        logSearchBreadcrumb("onRewardItemClick", FNA_INFO)
        sendEvent(SearchResultsEvents.NavigateToFreeNightAwardsInfo)
    }

    override fun onToggleChanged(isChecked: Boolean) {
        if (!currentState.isLoading) {
            viewModelScope.launch {
                bookingRepository.updateSearch { copy(includeTaxesAndFees = isChecked) }
            }
        }
    }

    /**
     * Allows the timing of the start of search to be controlled by Fragment.
     * Used to wait to search until user responds to Location permissions prompt.
     */
    fun startSearching() {
        if (searchStarted) return // only launch the coroutines if they haven't already been started
        startEmbraceTracking()

        viewModelScope.launch { startEmptyLocationHandling() }
        viewModelScope.launch { startHeaderCollection() }
        viewModelScope.launch { startSearchDisplayCollection() }
        viewModelScope.launch { updateRecentlyViewProperties() }
        viewModelScope.launch { startFilterCollection() }
        viewModelScope.launch { updateTaxFeeComponents() }
        viewModelScope.launch { startSearchCollection() }
        viewModelScope.launch { startRecentBookingSearchCollection() }
        viewModelScope.launch { monitorSearchResultsTopModalInfoChange() }

        searchStarted = true
    }

    fun onBackClick() {
        if (currentState.isTopModalVisible) {
            viewModelScope.launch { bookingRepository.discardStagedChanges() }
            updateTopModalVisibility(false)
        } else {
            navigateBack()
        }
        analytics.trackAction(
                showMapView = currentState.showMapView,
                action = "BackButtonClick",
                loc = Value.LOC_BODY,
                linkDescription = "Back Button",
                modalName = null
        )
    }

    fun onSearchResultsHeaderClick() {
        logSearchBreadcrumb("onSearchResultsHeaderClick", SEARCH_OPTIONS)
        updateState {
            copy(
                isTopModalVisible = true
            )
        }
        analytics.trackAction(
                showMapView = currentState.showMapView,
                action = "SearchSelectionClick",
                loc = Value.LOC_BODY,
                linkDescription = "Modify Search Selection",
                modalName = "Modify Search Selection Modal"
        )
    }

    fun addMapAnalytics() {
        viewModelScope.launch {
            analytics.trackMapViewStates(bookingFlow.first())
        }
    }

    private fun propertyCodeFromHashCode(propertyHashCode: Int): String? =
        currentState.resultsCarouselItems.find { tile ->
            tile.propertyCode.hashCode() == propertyHashCode
        }?.propertyCode

    fun propertyHashCodeForPosition(position: Int): Int =
                currentState.resultsCarouselItems.getOrNull(position)?.propertyCode.hashCode()

    fun getAddressFromLatLong(
        geocoder: Geocoder,
        lat: Double,
        long: Double
    ) = viewModelScope.launch(Dispatchers.IO) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                geocoder.getFromLocation(lat, long, 1) {
                    handleAddressList(it)
                }
            } else {
                handleAddressList(geocoder.getFromLocation(lat, long, 1))
            }
        } catch (ex: IOException) {
            TLogger.e(TAG, ex.message)
        }
    }

    /**
     * Returns [true] if need.
     */
    fun isNeedsLocationPermissions(): Boolean = locationManager.needsLocationPermissions()

    /**
     * To Check if it is location permission request dialog
     * Returns [true] if it is.
     */
    fun isLocationPermissionRequestResult(titleRes: Int): Boolean =
        searchResultsUtils.isLocationPermissionRequestResult(titleRes)

    /**
     *Send the event by different locale
     */
    fun handlePermissionChecking() {
        val locationRationaleDialogEvent = if (LocaleUtils.isMainlandChinaLocale()) {
            SearchResultsEvents.ShowLocationRationaleDialog(
                titleRes = R.string.SEARCH_LOCATION_SERVICES_DISABLED_CN,
                contentRes = R.string.LOCATION_DIALOG_SUBTITLE_CN,
                buttonRes = R.string.LOCATION_DIALOG_POSITIVE
            )
        } else {
            SearchResultsEvents.ShowLocationRationaleDialog(
                titleRes = R.string.SEARCH_LOCATION_SERVICES_DISABLED,
                contentRes = R.string.LOCATION_DIALOG_SUBTITLE,
                buttonRes = R.string.LOCATION_DIALOG_POSITIVE
            )
        }
        sendEvent(locationRationaleDialogEvent)
    }

    /**
     * Setting global static variables at once. helps to avoid redundant calls.
     *
     * @param updatedCount
     */
    fun updateGlobalVariables(updatedCount: Int) = viewModelScope.launch {
        // Update search count from args for analytics
        searchCount = updatedCount
    }

    fun locationPermissionReceived(shouldShowRationale: Boolean) {
        viewModelScope.launch {
            when (val location = locationManager.requestCurrentLocation()) {
                is LocationSuccess -> {
                    onLocationModelChanged(LocationModel.buildNearby(location, contentResolver))
                }

                is LocationNoGPS -> {
                    // User has their location services turned off, request them to turn them on
                    sendEvent(SearchResultsEvents.LocationDisabledError)
                }

                is LocationNoPermissions -> {
                    if (shouldShowRationale) {
                        // User Declined the permission request, show permission dialog
                        sendEvent(SearchResultsEvents.LocationPermissionError)
                    }
                }
                // Not currently handling, not likely to happen.
                is LocationFailure -> {}
            }
            startSearching()
        }
    }

    /**
     * Search new area with the given pair.
     *
     * @param latLng
     * First - Latitude
     * Second - Longitude
     */
    fun searchAreaWithLatLong(latLng: Pair<Double, Double>) {
        viewModelScope.launch {
            onLocationModelChanged(
                    LocationModel.buildNearby(latLng, contentResolver).copy(
                            locationName = contentResolver.getString(R.string.SEARCH_RESULTS_MAP_AREA)
                    )
            )
        }
    }

    /**
     * Adds edge case handling for empty location.
     * Achievable from deep links (ex. marriottcn://mobile?fid=SR)
     * https://marriottcloud.atlassian.net/browse/APP-18800
     */
    private suspend fun startEmptyLocationHandling() {
        bookingFlow.distinctUntilChangedBy { it.search.area }.collectLatest {
            if (!it.search.area.hasAreaDefined) {
                sendEvent(
                    SearchResultsEvents.NavigateToLocation(shouldPopUpTo = true)
                )
            }
        }
    }

    @Suppress("LongParameterList")
    /**
     * On view rate event function performs the event logic depending on
     * whether the [SearchResultsHotelCardTileItem] or [SearchResultsHotelTileItem] are either permutations such as
     * "sold out" or "call to book", flex dates, or regular rate.
     *
     * @param propertyCode selected property code
     * @param hotelName selected hotel name
     * @param brandCode selected brand code
     * @param rate selected regular rate
     * @param goToFlexCalendar boolean to navigate to flex calendar
     * @param phoneNumber number for dialer
     * @param goToDialer boolean to go to dialer
     */
    private fun onViewRateEvent(
        propertyCode: String,
        hotelName: String,
        brandCode: String,
        rate: Pair<Int, String>?,
        larModel: SelectedPropertyModel.PropertyLARModel,
        goToEditGuests: Boolean = false,
        notActionable: Boolean = false,
        goToFlexCalendar: Boolean,
        phoneNumber: String,
        goToDialer: Boolean,
        badgeTitle: String?
    ) = viewModelScope.launch {
        val property = SelectedPropertyModel(
            propertyCode = propertyCode,
            propertyName = hotelName,
            brandCode = brandCode,
            displayRate = rate?.first,
            displayCurrency = rate?.second,
            ribbonType = badgeTitle,
            larModel = larModel
        )
        bookingRepository.updateArea { copy(property = property) }
        analytics.trackViewRatesClick()

        val model = bookingFlow.first()
        val properties = model.search.getParametersForSearchResultsMoment(dateResolver)
        val navEvent = when {
            goToEditGuests -> {
                Pair(
                    SearchResultsEvents.NavigateToRoomsAndGuests(),
                    ROOMS_AND_GUEST
                )
            }

            model.search.flexibleDate || goToFlexCalendar -> {
                Pair(
                    SearchResultsEvents.NavigateToFlexCalendar,
                    FLEX_CALENDAR
                )
            }

            goToDialer -> {
                Pair(SearchResultsEvents.NavigateToDialer(phoneNumber), "$DIALER $phoneNumber")
            }

            notActionable -> null

            else -> Pair(SearchResultsEvents.NavigateToRoomList, RLM)
        }
        navEvent?.let { event ->
            // user advanced to next screen, consider this a successful use of Search Results
            apiErrorCode = null

            skipRLMAnalytics = event.second == RLM

            CrashReporter.endTransaction(
                tag = TRANSACTION,
                endReason = event.second,
                properties = properties
            )
            sendEvent(event.first)
        }
    }

    private fun navigateBack() = viewModelScope.launch {
        CrashReporter.cancelledTransaction(
            TRANSACTION,
            bookingFlow.first().search.getParametersForSearchResultsMoment(dateResolver)
        )
        CrashReporter.cancelledTransaction(
            TRANSACTION_FULL_SEARCH_TIMER,
            properties = bookingFlow.first().search.getParametersForSearchResultsTimerMoment(
                larResultSize = larRepository.larResults.value.value()?.size,
                eAPIFeatureFlag = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.LAR_USE_EAPI
                ),
                apiError = larRepository.larResults.value.getApiError()
            )
        )
        sendEvent(SearchResultsEvents.NavigateBack)
    }

    fun updateFilterForMapViewSearch() {
        viewModelScope.launch {
            val model = bookingFlow.first().staging
            val filters = model.filters
                    ?: filterRepository.getUserFiltersFlow().first()
            if (filters.showAvailableOnly) {
                val newFilters = filters.copy(showAvailableOnly = false)
                bookingRepository.updateStaging(shouldSave = false) { copy(filters = newFilters) }
            }
            bookingRepository.applyStagedChanges()
            updateTopModalVisibility(false)
        }
    }

    /**
     * Monitors the LAR Results and ensures we are displaying the appropriate UI to the user.
     * Flow is hit any time a change happens in LAR Results and currency
     * Also ensures the filters object in Booking model has been initialized.
     */
    private suspend fun startSearchDisplayCollection() {
        val model = bookingFlow.first().search

        val filters = when {
            // default sort order to city for country searches
            model.area.location?.isCountrySearch == true || model.area.location?.isStateSearch == true -> {
                model.filters?.copy(sortOrder = FilterSortOrder.CITY)
            }
            // if NOT searching with points but restored sort order was points, default points sort order back to distance
            !model.isSearchingWithPoints() && model.filters?.sortOrder == FilterSortOrder.POINTS -> {
                model.filters.copy(sortOrder = FilterSortOrder.DISTANCE)
            }

            model.isCategorySearch -> {
                val sortOrder =
                    if (model.area.location != null) FilterSortOrder.DISTANCE else FilterSortOrder.GUEST_RATINGS
                model.filters?.copy(sortOrder = sortOrder)
            }

            model.area.isMBOPAnywhereSearch -> {
                model.filters?.copy(sortOrder = FilterSortOrder.LOWEST_PRICE)
            }

            model.searchUIMode == SearchModel.SearchUIMode.MapView -> {
                model.filters?.copy(showAvailableOnly = false)
            }

            else -> {
                if (isRecommendedSortOptionEnabled) {
                    model.filters?.copy(sortOrder = FilterSortOrder.RECOMMENDED)
                } else {
                    model.filters?.copy(sortOrder = FilterSortOrder.DISTANCE)
                }
            }
        }

        filters?.let {
            bookingRepository.updateSearch { copy(filters = it) }
        }

        val bookingFiltersChange = bookingFlow.distinctUntilChangedBy {
            it.search.filters.hashCode().toString() + it.search.currencyCode
        }

        // listen for possible sign in after guest search
        val userRepoChange = userRepository.rewards.observeUser()
            .addTransactionTimerProperty(TRANSACTION, PROPERTY_TIMER_USER_REWARDS)
            .addTransactionTimerProperty(
                TRANSACTION_FULL_SEARCH_TIMER,
                PROPERTY_TIMER_USER_REWARDS
            )
            .distinctUntilChangedBy { it.value() }
        combine(
            larRepository.larResults,
            bookingFiltersChange,
            userRepoChange
        ) { larItems, currency, userRewards ->
            Triple(larItems, currency, userRewards)
        }.collectLatest {
            when (it.first) {
                is LoadingState.Success -> processLARResults(it.first.value())
                is LoadingState.Loading -> {
                    //We have 2 times as one is ends when the LAR Results come back and the other after screen load.
                    CrashReporter.startTransaction(TRANSACTION_FULL_SEARCH_TIMER)
                    CrashReporter.startTransactionTimerProperty(
                        TRANSACTION_FULL_SEARCH_TIMER,
                        TIMER_SCREEN_LOAD
                    )
                    CrashReporter.startTransactionTimerProperty(
                        TRANSACTION_FULL_SEARCH_TIMER,
                        PROPERTY_TIMER_LAR_TIMER
                    )

                    withContext(Dispatchers.Main) {
                        updateState {
                            copy(
                                resultsCount = null,
                                isLoading = true
                            )
                        }
                    }
                }

                is LoadingState.Error -> {
                    CrashReporter.endTransactionTimerProperty(
                        TRANSACTION_FULL_SEARCH_TIMER,
                        PROPERTY_TIMER_LAR_TIMER
                    )

                    val apiError = (it.first as? LoadingState.Error<List<LARItem>>)?.error
                    apiErrorCode = apiError?.reason("Unknown Error - LAR")
                    logInfoSearch(
                        message = "Error fetching LAR results",
                        apiError = apiError
                    )
                    withContext(Dispatchers.Main) {
                        updateState {
                            copy(
                                errorEmptyItem = SearchResultsErrorEmptyItem(
                                    true, this@SearchResultsViewModel
                                ),
                                resultsCount = null,
                                isLoading = false
                            )
                        }
                    }
                    CrashReporter.failTransaction(
                        tag = TRANSACTION_FULL_SEARCH_TIMER,
                        properties = bookingFlow.first().search.getParametersForSearchResultsTimerMoment(
                            larResultSize = larRepository.larResults.value.value()?.size,
                            eAPIFeatureFlag = featureFlagRepository.isFlagEnabled(
                                FeatureFlagEntry.LAR_USE_EAPI
                            ),
                            apiError = larRepository.larResults.value.getApiError()
                        )
                    )
                }
            }
        }
    }

    /**
     * Monitors the recently viewed properties and updated the UI with badgeTitle
     * Flow is hit any time a change happens in recently viewed.
     */
    private suspend fun updateRecentlyViewProperties() {
        recentlyViewedFlow.collectLatest { recentlyViewed ->
            currentState.resultsListItems.forEach { item ->
                val badgeTitle =
                    if (recentlyViewed.contains(item.propertyCode, ignoreCase = true)) {
                        contentResolver.getString(R.string.RECENTLY_VIEWED_HEADER)
                    } else {
                        null
                    }
                item.setBadgeTitle(badgeTitle)
            }

            currentState.resultsCarouselItems.forEach { item ->
                val badgeTitle =
                    if (recentlyViewed.contains(item.propertyCode, ignoreCase = true)) {
                        contentResolver.getString(R.string.RECENTLY_VIEWED_HEADER)
                    } else {
                        null
                    }
                item.setBadgeTitle(badgeTitle)
            }
        }
    }

    /**
     * Monitors LAR results AND Filters changes and ensures we are updating our Filters logic
     * appropriately. We always set skipMapCentering to be false to ensure that any potential sorts
     * or filters made after toggling cash/points resets both skipMapCentering and the map camera.
     */
    private suspend fun startFilterCollection() {
        restoreSortOrderIfNeed()
        bookingFlow.distinctUntilChangedBy {
            it.search.filters.hashCode() + it.search.isSearchingWithPoints().hashCode()
        }.collectLatest { booking ->
            restoreSortOrderIfNeed()
            val filters = booking.search.filters
            val isCountrySearch = !booking.search.hasLatLng
            val includeTaxesAndFees = booking.search.includeTaxesAndFees
            val isCategorySearch = booking.search.isCategorySearch
            val isMBOPAnywhereSearch = booking.search.area.isMBOPAnywhereSearch

            filters?.let {
                if (it.isSortChanged()) {
                    analytics.trackResultRefinement(it)
                }
                initialFilters = it
                quickAccessFilters = it
            }

            withContext(Dispatchers.Main) {
                updateState {
                    copy(
                        filterChipItem = buildFilterChipItem(
                            filters = filters
                        ),
                        sortChipItem = buildSortChipItem(
                            filters = filters,
                            isCountrySearch = isCountrySearch,
                            isCategorySearch = isCategorySearch,
                            isMBOPAnywhereSearch = isMBOPAnywhereSearch
                        ),
                        includeTaxesAndFees = includeTaxesAndFees,
                        activeFilterCount = filters?.getNumberOfAppliedFilters(isSearchUsePoints).getOrDefault(),
                        activeSortType = contentResolver.getString(
                            filters?.sortOrder?.textResId
                                ?: R.string.PROPERTY_SEARCH_SORT_RESULTS_TITLE
                        ),
                        activeSortTypeContentDescription = "${
                            filters?.sortOrder?.textResId?.let {
                                contentResolver.getString(it) + ", "
                            }.getOrDefault()
                        }${
                            contentResolver.getString(
                                R.string.PROPERTY_SEARCH_SORT_RESULTS_TITLE
                            )
                        }",
                        skipMapCentering = false
                    )
                }
            }

            updateQuickAccessFilterStatesOnFilterModelChange()
        }
    }

    private suspend fun updateQuickAccessFilterStatesOnFilterModelChange() {
        val quickAccessFilterStates = currentState.quickAccessFilterStates
        if (quickAccessFilterStates.isEmpty()) return

        quickAccessFilters?.let { filterModel ->
            val newStates = quickAccessFilterStates.map { filterState ->
                filterState.copy(
                    isChecked = filterModel.amenities.contains(filterState.amenity) ||
                        filterModel.propertyTypes.contains(filterState.amenity)
                )
            }
            withContext(Dispatchers.Main.immediate) {
                updateState {
                    copy(
                        quickAccessFilterStates = newStates
                    )
                }
            }
        }
    }

    private suspend fun restoreSortOrderIfNeed() {
        // if NOT searching with points but restored sort order was points, default points sort order back to distance
        val search = bookingFlow.first().search
        if (!search.isSearchingWithPoints() && search.filters?.sortOrder == FilterSortOrder.POINTS) {
            search.filters.copy(sortOrder = FilterSortOrder.DISTANCE).let {
                bookingRepository.updateSearch { copy(filters = it) }
            }
        }
    }

    /**
     * function to listen to booking changes and filters changes and update the header
     * and selected filters row accordingly.
     */
    private suspend fun startHeaderCollection() {
        bookingFlow.distinctUntilChangedBy {
            it.search.hashCode()
        }.collect { booking ->
            val locationText = booking.search.area.formatHeaderText()
            val uiStartDate = dateResolver.getDateFormatter(R.string.DATE_MONTH_DAY)
                .formatNullableMs(booking.search.startDate.getOrDefault())
            val uiEndDate = dateResolver.getDateFormatter(R.string.DATE_MONTH_DAY)
                .formatNullableMs(booking.search.endDate.getOrDefault())
            val numberOfRooms = booking.search.numberOfRooms
            val numberOfGuests = booking.search.numberOfGuests
            val isSearchingWithPets = booking.search.isSearchingWithPets
            val isLocationChanged = currentState.uiHeaderLocation != locationText
            val isInitialLoad = currentState.uiHeaderLocation == null

            withContext(Dispatchers.Main) {
                updateState {
                    copy(
                        uiHeaderLocation = locationText,
                        uiHeaderStartDate = uiStartDate,
                        uiHeaderEndDate = uiEndDate,
                        uiHeaderNumberOfRooms = numberOfRooms,
                        uiHeaderNumberOfGuests = numberOfGuests,
                        uiHeaderIsPetsIncluded = isSearchingWithPets
                    )
                }
            }

            if (!isLocationChanged) return@collect

            val isWithPets = booking.search.isSearchingWithPets
            val filters = if (isInitialLoad) {
                booking.search.filters ?: filterRepository.getUserFiltersFlow().first()
            } else {
                filterRepository.getUserFiltersFlow().first()
            }
            saveNewFilters(
                newFilters = filters.copy(
                    amenities = if (isWithPets) listOf(Amenity.PETS) else emptyList()
                ),
                saveToProfile = false,
                currencyCode = booking.search.currencyCode
            )

            if (quickAccessFilters == null) {
                // Normally it should not happen
                initQuickAccessFilters()
            }
            val quickAccessFilterState = getQuickAccessFilterStates(locationText, quickAccessFilters)
            withContext(Dispatchers.Main.immediate) {
                updateState {
                    copy(
                        quickAccessFilterStates = quickAccessFilterState
                    )
                }
            }
        }
    }

    private suspend fun getQuickAccessFilterStates(
        searchLocation: String?,
        filters: UserFiltersModel?
    ): List<QuickAccessFilterState> {
        if (searchLocation == null || filters == null) return emptyList()
        val categorySearchAmenities = bookingFlow.first().search.area.category?.categoryAmenities.orEmpty()

        val amenities =
            Amenity.getPrimaryAmenities() + Amenity.getSecondaryAmenities() + Amenity.getPropertyTypeAmenities()

        if (cityQuickAccessFilterMap == null) {
            cityQuickAccessFilterMap = configRepository.config().first().cityQuickAccessFilterMap.orEmpty()
        }
        val filterMap = cityQuickAccessFilterMap.orEmpty()
        val amenityCodes = filterMap[searchLocation].orEmpty()
        val states = amenityCodes
            .mapNotNull { code ->
                amenities.firstOrNull {
                    it.code.equals(other = code, ignoreCase = true)
                }
            }.filter {
                // Merge 2 filters if needed
                it != Amenity.ALL_INCLUSIVE
            }.filter {
                // Keep the same logic as in SR Filter Page
                !categorySearchAmenities.contains(it)
            }.map { amenity ->
                QuickAccessFilterState(
                    amenity = amenity,
                    isChecked = filters.amenities.contains(amenity) || filters.propertyTypes.contains(amenity)
                )
            }
        return states
    }

    /**
     * Updates the taxes & fee state and ensure the UI is in sync.
     */
    private suspend fun updateTaxFeeComponents() {
        bookingFlow.dropWhile { currentState.isLoading }
            .distinctUntilChangedBy {
                it.search.includeTaxesAndFees
            }.collect {
                if (it.search.includeTaxesAndFees != currentState.isFullPrice) {
                    setFullPrice(it.search.includeTaxesAndFees)
                }
                val sortOrder = it.search.filters?.sortOrder

                //if user is sorting by price and taxes and fees toggle is changed, re-sort cards
                if (sortOrder == FilterSortOrder.LOWEST_PRICE || sortOrder == FilterSortOrder.HIGHEST_PRICE) {
                    larRepository.applyAppSideFiltering(
                        it.search.filters,
                        it.search.includeTaxesAndFees,
                        it.search.currencyCode
                    )
                }

            }
    }

    /**
     * Kicks off the collection of booking models that will drive calls to LAR
     */
    private suspend fun startSearchCollection() = withContext(Dispatchers.Default) {
        bookingFlow.distinctUntilChangedBy {
            it.search.endDate.hashCode() +
                    it.search.startDate.hashCode() +
                    it.search.endDate.hashCode() +
                    it.search.area.location.hashCode() +
                    it.search.numberOfGuests.hashCode() +
                    it.search.numberOfRooms.hashCode() +
                    it.search.isSearchingWithPets.hashCode() +
                    it.search.rateNameCodes.hashCode() +
                    it.search.flexibleDate.hashCode()
        }.collectLatest { booking ->
            //run the hotel search again and re-display. If booking model changed, so will our results
            //this kicks off a call that will populate our stateFlow we are observing. ONLY run this  if there
            //is an area defined to avoid an extra call when we clear the booking model on back navigation.
            if (booking.search.area.hasAreaDefined) {
                /*ensures we show the skeleton loader when user makes changes on quick search that will trigger a new search call
                 */
                withContext(Dispatchers.Main) {
                    updateState {
                        copy(
                            resultsCount = null,
                            isLoading = true,
                            quickAccessFilterPositionResetIndicator = quickAccessFilterPositionResetIndicator + 1
                        )
                    }
                }
                /* We need to reset the didLarFail value so that if a user navigates back from fallbacks and re-runs their search,
                they do not hit the fallback flow if the subsequent lar query succeeds. */
                bookingRepository.updateSearch { copy(didLarFail = false) }
                larRepository.findLowestRates(booking.search)
            }
        }
    }

    /**
     * Starts the Embrace transaction with some information about the user's current search.
     * Location, dates, rooms, guests, rate codes, offer, etc.
     */
    private fun startEmbraceTracking() = viewModelScope.launch {
        CrashReporter.startTransaction(
            tag = TRANSACTION,
            properties = bookingFlow.first().search.getParametersForSearchResultsMoment(
                dateResolver
            ),
            shouldRestart = false
        )
        CrashReporter.startTransactionTimerProperty(TRANSACTION, TRANSACTION)
    }

    private fun buildFilterChipItem(
        filters: UserFiltersModel?
    ): SearchResultsChipItem {
        return SearchResultsChipItem(
            filterCount = filters?.getNumberOfAppliedFilters(currentState.isSearchUsePoints)
        )
    }

    private fun buildSortChipItem(
        filters: UserFiltersModel?,
        isCountrySearch: Boolean,
        isCategorySearch: Boolean,
        isMBOPAnywhereSearch: Boolean
    ): SearchResultsChipItem {
        return SearchResultsChipItem(
            filterActivatedText = filters?.let {
                when (it.sortOrder) { // if default value return null (chip not activated)
                    FilterSortOrder.DISTANCE -> null
                    // lowest price is default sort order for MBOP search
                    FilterSortOrder.LOWEST_PRICE -> contentResolver.getString(
                        R.string.PROPERTY_SEARCH_SORT_OPTIONS_LOWEST_PRICE_TITLE
                    ).takeIf { !isMBOPAnywhereSearch }

                    FilterSortOrder.HIGHEST_PRICE -> contentResolver.getString(
                        R.string.PROPERTY_SEARCH_SORT_OPTIONS_HIGHEST_PRICE_TITLE
                    )
                    // city is default sort order for country search
                    FilterSortOrder.CITY -> contentResolver.getString(
                        R.string.PROPERTY_SEARCH_SORT_OPTIONS_CITY_TITLE
                    ).takeIf { !isCountrySearch }

                    FilterSortOrder.POINTS -> contentResolver.getString(
                        R.string.PROPERTY_SEARCH_SORT_OPTIONS_POINTS
                    )

                    FilterSortOrder.GUEST_RATINGS -> if (isCategorySearch) {
                        null
                    } else {
                        contentResolver.getString(
                            R.string.PROPERTY_SEARCH_SORT_OPTIONS_GUEST_RATING
                        )
                    }

                    FilterSortOrder.RECOMMENDED -> null // TODO future implementation under MRTRecommendedSortOrderFeature
                }
            }
        )
    }

    private suspend fun processLARResults(
        larItems: List<LARItem>?
    ) {
        CrashReporter.endTransactionTimerProperty(
            TRANSACTION_FULL_SEARCH_TIMER,
            PROPERTY_TIMER_LAR_TIMER
        )

        val bookingModel = bookingFlow.first()
        val isSearchUsePoints = bookingModel.search.isSearchingWithPoints()
        val (pointMessage, rewardMessage) = getPointsAndFNAMessaging()
        val isWishlistFeatureFlagEnabled = featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.MRT_WISHLIST_FEATURE
        )
        val includeTaxesAndFees = bookingModel.search.includeTaxesAndFees
        val recentlyViewed = recentlyViewedFlow.first()
        val isMandatoryFeeTooltipFFEnabled = featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.MANDATORY_FEES_TOOLTIP
        )
        val isMandatoryFeesEnabled = mandatoryFeesUtils.isMandatoryFeesEnabled()
        val isPointSaversEnabled = featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.SEARCH_RESULTS_POINT_SAVERS_FEATURE
        )

        val resultsList: List<SearchResultsHotelTileItem> = larItems?.map {
            val lowestPrice = it.lowestRate
            val fullPrice = it.lowestRateFullPrice
            val initialPrice = if (includeTaxesAndFees) fullPrice else lowestPrice
            val badgeTitle = if (recentlyViewed.contains(it.propertyCode)) {
                contentResolver.getString(R.string.RECENTLY_VIEWED_HEADER)
            } else {
                null
            }

            val isPermutation = searchResultsUtils.getSearchResultsReason(
                it.toPropertyLARModel(), bookingModel.search
            ).isPermutation

            // assign rate values based on permutation logic
            val rateLabel: String? = if (!isPermutation) {
                buildRateLabel(
                    initialPrice,
                    bookingModel,
                    it.allAvailableFullPriceRates.orEmpty(),
                )
            } else {
                null
            }

            val (currencyLabel, currencyPrefix) =
                if (!initialPrice?.originCurrency.isNullOrEmpty() && !isPermutation) {
                    val label = contentResolver.getString(
                        R.string.CURRENCY_PER_NIGHT, lowestPrice?.originCurrency.toString()
                    )
                    val prefix = if (initialPrice?.getCurrencyType() == CurrencyType.CNY) {
                        CurrencyType.CNY.symbol
                    } else null
                    Pair(label, prefix)
                } else {
                    Pair("", null)
                }

            // check to add either the taxes and fees String or the Mandatory fee String
            val mandatoryFee = if (!isPermutation) {
                getMandatoryFeeString(it, bookingModel, isMandatoryFeesEnabled)
            } else {
                null
            }

            val hasOfferAvailable: Boolean = bookingModel.search.area.offer?.isBookable == true &&
                    it.allAvailableFullPriceRates.orEmpty()
                        .any { rp -> rp.code == bookingModel.search.area.offer.clusterCode }

            val rateLabelColor: Int =
                if (bookingModel.search.rateNameCodes.isEmpty() && bookingModel.search.area.offer?.isBookable == true) {
                    R.color.default_text
                } else {
                    R.color.alternate_text
                }

            val subheading = when (bookingModel.search.filters?.sortOrder) {
                FilterSortOrder.CITY -> it.city
                else -> null
            }

            val locationDescription = getHotelTileItemLocationDescription(
                distance = it.distance,
                isCategorySearch = bookingModel.search.isCategorySearch,
                location = bookingModel.search.area.location,
                city = it.city,
                stateAbbreviation = it.region,
                countryCode = it.countryCode
            )

            val isPointSaversRate = when {
                // Don't show point savers rate if the feature flag is disabled
                !isPointSaversEnabled -> false
                // Don't show point savers rate if this is a permutation
                isPermutation -> false
                // Show point savers rate if the full price rate is a point savers rate type
                fullPrice?.code == CODE_POINTS_SAVERS -> true
                // Show point savers rate if the lowest points rate is a point savers rate type
                it.lowestPointsRateCode == CODE_POINTS_SAVERS -> true
                else -> false
            }

            val p0Amenities = P0_AMENITIES.filter { amenity -> it.hasAmenity(amenity) }
            val p1Amenities = P1_AMENITIES.filter { amenity -> it.hasAmenity(amenity) }
            val p2Amenities = P2_AMENITIES.filter { amenity -> it.hasAmenity(amenity) }

            val amenities = (p0Amenities + p1Amenities.take(1) + p2Amenities).take(3)

            SearchResultsHotelTileItem(
                propertyCode = it.propertyCode,
                hotelName = it.propertyName,
                brandCode = it.brandCode,
                brandTierResId =
                    MainApplication.getInstance().brandInfo.getBrandTierResId(it.brandCode),
                subheading = subheading,
                rateLabel = rateLabel,
                rateLabelColor = rateLabelColor,
                offerName = bookingModel.search.area.offer?.title,
                rating = it.averageRating,
                reviewCount = it.reviewCount,
                locationDescription = locationDescription,
                isPermutation = isPermutation,
                currencyLabel = currencyLabel,
                currencyPrefix = currencyPrefix,
                initialPrice = initialPrice,
                basePrice = lowestPrice?.originValue,
                fullPrice = fullPrice?.originValue,
                initialBadgeTitle = badgeTitle,
                hotelLogoImageRes = brandInfo.getBrandLogo(
                    it.brandCode, it.propertyCode, it.hasUniqueLogo
                ),
                defaultImageURL = it.imageUrl,
                latitude = it.latitude,
                longitude = it.longitude,
                countryCode = it.countryCode.orEmpty(),
                imageContentDescription = contentResolver.getString(
                    R.string.SEARCH_RESULTS_LOADING_IMAGE_ADA
                ),
                action = this@SearchResultsViewModel,
                contentResolver = contentResolver,
                dateResolver = dateResolver,
                isFullPrice = includeTaxesAndFees,
                mandatoryFee = mandatoryFee,
                isOfferAvailable = hasOfferAvailable,
                bookable = it.bookable,
                searchResultsUtils = searchResultsUtils,
                searchModel = bookingModel.search,
                propertyLARModel = it.toPropertyLARModel(),
                phoneNumber = getFormattedNumber(
                    it.phones?.firstOrNull(), it.countryCode
                ).orEmpty(),
                isReviewVisible = false,
                isWishListFFEnabled = isWishlistFeatureFlagEnabled,
                wishlistInfoActions = wishlistInfoActions,
                isMaxHotel = it.isMaxHotel,
                isPointSaversRate = isPointSaversRate,
                isMandatoryFeeTooltipFFEnabled = isMandatoryFeeTooltipFFEnabled,
                amenityTags = amenities
            )
        } ?: emptyList()

        val resultsListItems = if (resultsList.isNotEmpty()) {
            currentState.resultsListItems diffUtil resultsList
        } else {
            currentState.resultsListItems
        }

        val groupedResultsListItems = if (resultsList.isNotEmpty()) {
            resultsListItems.groupBy { it.subheading }
        } else {
            currentState.groupedResultsListItems
        }

        val shouldListViewScrollToTop = shouldScrollToTop(resultsListItems)

        if (isAllInclusiveFilterEnabled) {
            bookingModel.search.filters?.allInclusivePropertiesInResults =
                resultsIncludeAllInclusiveProperties(resultsList)
        }

        postState {
            copy(
                shouldListViewScrollToTop = shouldListViewScrollToTop,
                resultsListItems = resultsListItems,
                groupedResultsListItems = groupedResultsListItems,
                pointMessage = pointMessage,
                rewardMessage = rewardMessage,
                errorEmptyItem = if (resultsList.isEmpty()) SearchResultsErrorEmptyItem(
                    false, this@SearchResultsViewModel
                ) else null,
                resultsCount = resultsList.size,
                isLoading = false,
                isCategorySearch = bookingModel.search.isCategorySearch,
                hasLocation = bookingModel.search.area.location?.locationName?.isNotEmpty()
                    .getOrFalse(),
                isSearchUsePoints = isSearchUsePoints,
                searchUIMode = bookingModel.search.searchUIMode,
                searchLocationLat = bookingModel.search.area.location?.latitude.getOrDefault(),
                searchLocationLong = bookingModel.search.area.location?.longitude.getOrDefault(),
            )
        }

        CrashReporter.endTransactionTimerProperty(TRANSACTION, TRANSACTION)
        CrashReporter.endTransactionTimerProperty(TRANSACTION_FULL_SEARCH_TIMER, TIMER_SCREEN_LOAD)
        logInfoSearch(message = "Displaying LAR results", apiError = null)

        val didLarFail = bookingModel.search.didLarFail
        val unavailableRateCodes = getUnavailableRateCodes(
            bookingModel = bookingModel,
            larItems = larItems
        )
        val unavailableRateCodeResults =
            resultsList.isNotEmpty() && unavailableRateCodes.isNotEmpty()
        val unavailableBrandResults =
            bookingModel.search.filters?.brands?.isNotEmpty() == true && resultsList.isEmpty()

        // when more than 25% of results have maximum occupancy limit while searching for 5+ guests.
        val maxOccupancyCount = resultsList.count { it.goToEditGuests }
        val maxOccupancyPercent = (maxOccupancyCount / resultsList.size.toFloat()) * 100
        val maxOccupancyAlert = (bookingModel.search.numberOfGuests > MAX_OCCUPANCY_GUESTS_LIMIT) &&
                maxOccupancyPercent > MAX_OCCUPANCY_MIN_PERCENT
        if (maxOccupancyAlert) {
            logSearchBreadcrumb(
                "processLARResults",
                "${maxOccupancyPercent.toInt()}% hotels are max occupied"
            )
        }

        // error/alert messaging scenario
        when {
            didLarFail -> {
                val larFailedErrorMessage = contentResolver.getString(
                    R.string.LAR_FAILURE_RETRY_MESSAGE
                )
                if (!didShowLarFailureRetrySnackBar) {
                    navigateAndLogInfo(
                        SearchResultsEvents.DisplayLARFailureRetryMessage(
                            larFailedErrorMessage
                        ) {
                            viewModelScope.launch {
                                /* We need to reset the value to false to prevent hitting this flow unnecessarily if the retry succeeds.
                                If the subsequent LAR call fails, didLarFail will get set to true again in the builder class and
                                the user will remain in the fallback flow.*/
                                bookingRepository.updateSearch { copy(didLarFail = false) }
                                larRepository.findLowestRates(bookingModel.search)
                            }
                        },
                        SNACK_BAR_LABEL + larFailedErrorMessage
                    )
                    didShowLarFailureRetrySnackBar = true
                }
            }

            unavailableBrandResults -> {
                val brandsErrorMessage = contentResolver.getString(
                    R.string.ROOM_SELECTION_NO_ROOMS_BRAND
                )
                navigateAndLogInfo(
                    SearchResultsEvents.DisplayMessage(brandsErrorMessage),
                    SNACK_BAR_LABEL + brandsErrorMessage
                )
            }

            unavailableRateCodeResults -> {
                val rateCodeErrorMessage = contentResolver.getString(
                    R.string.SEARCH_RESULTS_SOME_RATES_TOTALLY_UNAVAILABLE,
                    unavailableRateCodes.joinToString()
                )
                navigateAndLogInfo(
                    SearchResultsEvents.DisplayMessage(rateCodeErrorMessage),
                    SNACK_BAR_LABEL + rateCodeErrorMessage
                )
            }

            maxOccupancyAlert -> {
                val maxOccupancyMessage = contentResolver.getString(
                    R.string.MAXIMUM_OCCUPANCY_IMPROVE_SEARCH
                )
                navigateAndLogInfo(
                    SearchResultsEvents.DisplayMaxOccupancyMessage(
                        maxOccupancyMessage
                    ),
                    SNACK_BAR_LABEL + maxOccupancyMessage
                )
            }

            else -> Unit
        }

        val mandatoryFeePresent =
            !includeTaxesAndFees && mandatoryFeesUtils.isMandatoryFeesEnabled()
        if (!skipRLMAnalytics) {
            trackingState(bookingModel, mandatoryFeePresent, maxOccupancyCount)
        }

        // one final update of list UI in case user was making changes to T&F
        setFullPrice(bookingFlow.first().search.includeTaxesAndFees)

        CrashReporter.endTransaction(
            tag = TRANSACTION_FULL_SEARCH_TIMER,
            properties = bookingFlow.first().search.getParametersForSearchResultsTimerMoment(
                larResultSize = larRepository.larResults.value.value()?.size,
                eAPIFeatureFlag = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.LAR_USE_EAPI
                ),
                apiError = larRepository.larResults.value.getApiError()
            )
        )

        /**
         * Post Horizontal Carousel items last
         */
        delay(HORIZONTAL_DELAY)//give UI a moment to build vertical list and map before giving more work.
        val resultsCarouselItems = resultsList.map {
            SearchResultsHotelCardTileItem(
                propertyCode = it.propertyCode,
                hotelName = it.hotelName,
                brandTierResId = it.brandTierResId,
                imageURL = it.defaultImageURL,
                rating = it.rating,
                reviewCount = it.reviewCount,
                rate = it.initialRate,
                pointValue = it.pointValue,
                points = it.getFormattedUIRateOrPointString(it.formattedPoints),
                baseRate = it.getFormattedUIRateOrPointString(it.baseRate),
                fullRate = it.getFormattedUIRateOrPointString(it.fullRate),
                initialPrice = it.initialPrice,
                primaryRateContentDescription = it.selectedRateLD.value?.priceText,
                markerPermutation = it.markerPermutation,
                isPermutation = it.isPermutation,
                currency = it.currencyLabel,
                brandCode = it.brandCode,
                initialBadgeTitle = it.badgeTitle.value,
                action = this@SearchResultsViewModel,
                goToDialer = it.goToDialer,
                goToFlexCalendar = it.goToFlexCalendar,
                phoneNumber = it.phoneNumber,
                hotelLogoImageRes = it.hotelLogoImageRes,
                searchResultsUtils = searchResultsUtils,
                searchModel = it.searchModel,
                propertyLARModel = it.propertyLARModel,
                notActionable = it.notActionable,
                isMaxHotel = it.isMaxHotel,
                isReviewVisible = false,
                contentResolver = contentResolver,
                isWishListFFEnabled = isWishlistFeatureFlagEnabled,
                wishlistInfoActions = wishlistInfoActions
            )
        }

        postState {
            copy(
                resultsCarouselItems = resultsCarouselItems,
            )
        }
    }

    private fun trackingState(
        bookingModel: BookingModel,
        mandatoryFeePresent: Boolean,
        maxOccupancyCount: Int
    ) {
        tracker.trackingBookingInformation(
           bookingModel = bookingModel,
           resultListCount = currentState.resultsListItems.size,
           showMapView = currentState.showMapView
        )
        analytics.trackStates(
            bookingModel = bookingModel,
            resultListCount = currentState.resultsListItems.size,
            address = address,
            searchCount = searchCount,
            mandatoryFeePresent = mandatoryFeePresent,
            maxOccupancyPresent = maxOccupancyCount > 0
        )
    }

    /**
     * Get unavailable rate codes. Firstly we determine which type of search it is, so we know which
     * of the 3 DTT search feature flags to compare against (geoLocation, byPropertyIds, byLocation)
     *
     * Eventually when these three feature flags are combined back into one this can be simplified
     *
     * @param bookingModel used to set the unavailable rate codes.
     * @param larItems
     * @return unavailable rate codes
     */
    private fun getUnavailableRateCodes(
        bookingModel: BookingModel,
        larItems: List<LARItem>?
    ): MutableList<String> {
        val shouldLoadDTTUnavailableRateCodes = when {
            bookingModel.search.hasLatLng -> isDTTGeolocationLAREnabled
            bookingModel.search.area.isMBOPAnywhereSearch &&
                    bookingModel.search.area.location == null || bookingModel.search.isCategorySearch &&
                    bookingModel.search.area.location == null -> isDTTByPropertyIdsLAREnabled

            else -> isDTTByLocationLAREnabled
        }

        return if (shouldLoadDTTUnavailableRateCodes) {
            dTTUnavailableRateCodes(bookingModel, larItems)
        } else {
            unavailableRateCodes(bookingModel, larItems)
        }
    }

    /**
     * Determines whether there are any all-inclusive properties in the LAR Results
     *
     * @param propertyList
     * @return false if there are no all-inclusive properties
     */
    private fun resultsIncludeAllInclusiveProperties(
        propertyList: List<SearchResultsHotelTileItem>
    ): Boolean {
        return propertyList.any {
            listOfAllInclusiveProperties.contains(it.propertyCode.uppercase())
        }
    }

    /**
     * Get mandatory fee string to display if available
     *
     * LEGAL REQUIREMENT:
     * (1) English locale
     * (2) include Taxes & Fees toggle is OFF (otherwise it's already included in the grand total)
     * (3) Mandatory Fees FF is ON
     * * https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/329550573/Mandatory+Fees+Overview
     */
    private fun getMandatoryFeeString(
        larItem: LARItem,
        bookingModel: BookingModel,
        isMandatoryFeesEnabled: Boolean
    ): String? {
        if (!isMandatoryFeesEnabled) return null // don't need to generate label
        val isResortFilterSet =
            bookingModel.search.filters?.amenities?.find { amenity -> amenity == Amenity.RESORT_FEE } != null
        val mandatoryRate = larItem.mandatoryFee

        return mandatoryFeesUtils.getMandatoryFeeType(
            mandatoryFeeAmount = mandatoryRate?.originValue,
            hasDestinationFee = larItem.hasDestinationFee,
            hasResortFee = larItem.hasResortFee,
            isResortFilterSet = isResortFilterSet,
        )?.let {
            val formattedRate = decimalFormatter.format(
                mandatoryRate?.originValue.getOrDefault().toInt()
            )
            val currency = mandatoryRate?.originCurrency.toString()
            val feeType = contentResolver.getString(it.resId)

            contentResolver.getString(
                R.string.MANDATORY_FEE_INCLUDE,
                formattedRate,
                currency,
                feeType
            )
        }
    }

    /**
     * Returns the list of rate codes that aren't applicable on any of the properties.
     */
    private fun unavailableRateCodes(
        bookingModel: BookingModel,
        larItems: List<LARItem>?
    ): MutableList<String> {
        val rateCodes = bookingModel.search.rateNameCodes.map {
            it.first
        }.toMutableList()

        bookingModel.search.rateNameCodes.forEach { rateCode ->
            if (larItems?.any { lar ->
                    lar.allAvailableFullPriceRates?.any { rate ->
                        rate.code == rateCode.second || rate.description == rateCode.second
                    } == true
                } == true
            ) {
                rateCodes.remove(rateCode.first)
            }
        }
        return rateCodes
    }

    /**
     * Checks the set of unique rate codes returned by any property against the rates the user
     * searched for. The difference of the two sets will determine if there is any rate code
     * not available for all properties in search results.
     *
     * @param bookingModel- the booking model with stored rate selections
     * @param larItems - the list of search results
     */
    private fun dTTUnavailableRateCodes(
        bookingModel: BookingModel,
        larItems: List<LARItem>?
    ): MutableList<String> {
        val rateCodes = bookingModel.search.rateNameCodes
            .map {
                // Replace MW1 with MRW for DTT searches
                if (it.second == CODE_POINTS) {
                    CODE_MRW
                } else {
                    it.second
                }
            }
            .toSet()

        val allRateCodes = larItems?.flatMap { lar ->
            val cashRateCodes =
                lar.allAvailableFullPriceRates?.mapNotNull { it.code } ?: emptyList()
            val pointsRateCode = lar.lowestPointsRateCode?.let { listOf(it) } ?: emptyList()
            cashRateCodes + pointsRateCode
        }?.toSet() ?: emptySet()

        //check the difference between the set of codes searched for and set of codes in the results
        val unavailableRateCodes = rateCodes - allRateCodes

        //return either rate code or empty set
        return unavailableRateCodes.toMutableList()
    }

    /**
     * Returns a Pair for points total and
     * available FNA awards to be added to the top of the search results
     * list if available otherwise returns an empty list.
     *
     */
    private suspend fun getPointsAndFNAMessaging(): Pair<String?, String?> {
        val rewardsBalance = getPointsFNAMessages() ?: return Pair(null, null)

        val pointsMessage: String = contentResolver.getString(
            R.string.POINTS_BALANCE_TITLE,
            decimalFormatter.format(rewardsBalance.first)
        )
        val fnaMessage: String? = rewardsBalance.second?.let { numberOfFNAs ->
            contentResolver.getQuantityString(
                R.plurals.FREE_NIGHT_AWARD_TEXT,
                numberOfFNAs,
                numberOfFNAs
            )
        }

        return Pair(pointsMessage, fnaMessage)
    }

    /**
     * Determines if the list size changed OR if the first or last item in list changed.
     * If so, then scrolls back to the top of search results.
     */
    private fun shouldScrollToTop(resultsList: List<GenericItem>): Boolean =
        currentState.resultsListItems.let { currentList ->
            val firstItemChanged =
                currentList.firstOrNull()?.getItemId() != resultsList.firstOrNull()
                    ?.getItemId()
            val lastItemChanged =
                currentList.lastOrNull()?.getItemId() != resultsList.lastOrNull()
                    ?.getItemId()
            currentList.size != resultsList.size || firstItemChanged || lastItemChanged
        }

    /**
     * Build the rate label from the rate price.
     * If rate price is null but an offer exists build rate price from valid offer.
     * Move to Generic Item as part of https://marriottcloud.atlassian.net/browse/APP-25481
     */
    private fun buildRateLabel(
        rate: RatePrice?,
        bookingModel: BookingModel,
        allAvailableFullPriceRates: List<RatePrice>
    ): String? = rate?.let {
        val rateTypeCode = bookingModel.search.rateNameCodes.firstOrNull { it.second == rate.code }

        val rateCode = rateTypeCode?.second ?: rate.code
        if (rateCode == CODE_STANDARD && allAvailableFullPriceRates.size == 1)
            return null

        val specialRates = allAvailableFullPriceRates
            .mapNotNull { it.code }
            .filter { RateTypeCode.isSpecialCategory(it) }
            .distinct()
            .mapNotNull { code ->
                bookingModel.search.rateNameCodes
                    .firstOrNull { it.second.equals(code, ignoreCase = true) }
            }

        when {
            specialRates.size > 1 -> contentResolver.getString(
                R.string.ROOM_TILE_BOTTOM_BANNER_MULTI_SPECIAL_RATES_LABEL,
                specialRates.size.toString()
            )
            specialRates.size == 1 -> buildSingleSpecialRateLabel(
                rateNameCode = specialRates.first(),
                offer = bookingModel.search.area.offer
            )
            else -> null
        }

    } ?: bookingModel.search.area.offer?.let { offer ->
        if (offer.isBookable) {
            offer.title
        } else {
            null
        }
    }

    /**
     * Builds the label shown when exactly one special rate applies.
     *
     * Two cases:
     *  - The special rate IS the offer the user is searching with: show the offer's marketing copy
     *    by replacing the cluster code with the offer title,
     *    e.g. "…(PKG)" -> "…(用美食为旅途增趣)".
     *  - Otherwise: show "<rate name> 可用", with the trailing " (clusterCode)" removed, per
     *    CNAPP-6441 (the cluster code must not be displayed).
     *
     * @param rateNameCode the special rate as a `displayName to clusterCode` pair.
     * @param offer the offer currently selected on the search, if any.
     */
    private fun buildSingleSpecialRateLabel(
            rateNameCode: Pair<String, String>,
            offer: OfferModel?
    ): String {
        val (rateName, clusterCode) = rateNameCode

        // The offer's marketing copy wins when this special rate is the offer itself. The match
        // ignores case (the two sources may differ), but the replacement deliberately uses
        // [clusterCode] — it comes from the same record as [rateName], so its casing always matches
        // the text actually present inside [rateName].
        offer
                ?.takeIf { it.isBookable }
                ?.takeIf { clusterCode.equals(it.clusterCode, ignoreCase = true) }
                ?.let { return rateName.replace(clusterCode, it.title) }

        val displayName = RateTypeCode.stripTrailingClusterCode(rateName, clusterCode)

        // Only keep the space before "可用" when the rate name does not end with a Chinese
        // character: "AAA Rate 可用" vs "万豪员工探索房价可用".
        return contentResolver.getString(
                RateTypeCode.singleSpecialRateLabelRes(displayName),
                displayName
        )
    }

    private fun handleHotelDetailsNavigation(
        propertyLARModel: SelectedPropertyModel.PropertyLARModel,
        propertyCode: String,
        propertyName: String,
        brandCode: String?,
        rate: Pair<Int, String>?,
        goToFlexCalendar: Boolean,
        goToDialer: Boolean,
        badgeTitle: String? = null,
    ) = viewModelScope.launch {
        val property = SelectedPropertyModel(
            propertyCode = propertyCode,
            propertyName = propertyName,
            brandCode = brandCode,
            displayCurrency = rate?.second,
            displayRate = rate?.first,
            ribbonType = badgeTitle,
            goToFlexCalendar = goToFlexCalendar,
            goToDialer = goToDialer,
            larModel = propertyLARModel
        )
        bookingRepository.updateArea { copy(property = property) }
        badgeTitle?.let { analytics.trackHotelClick(it) }

        val properties = bookingFlow.first().search.getParametersForSearchResultsMoment(
            dateResolver
        ).apply {
            this["propertyCode"] = propertyCode
            this["hotelName"] = propertyName
            brandCode?.let { this["brandCode"] = it }
            rate?.let { this["rate"] = it }
            propertyLARModel.points?.let { this["pointValue"] = it }
        }
        // user advanced to next screen, consider this a successful use of Search Results
        apiErrorCode = null
        CrashReporter.endTransaction(
            tag = TRANSACTION,
            endReason = HOTEL_DETAILS,
            properties = properties
        )
        sendEvent(SearchResultsEvents.NavigateToHotelDetails)
    }

    private fun trackingHotelClick(
        propertyCode: String?,
        clickEventSource: String
    ) {
        tracker.trackingHotelItemClick(propertyCode, clickEventSource)
    }

    private suspend fun onLocationModelChanged(location: LocationModel) {
        val model = bookingFlow.first()
        postState { copy(isLoading = true) }
        bookingRepository.updateSearch {
            copy(
                isSearchEdited = model.search.area.isLocationOrPropertySelected &&
                        (model.search.area.location?.locationPrimaryKey != location.locationPrimaryKey),
                area = area.copy(location = location)

            )
        }
    }

    /**
     * Listens for any changes to the general search criteria & If any,
     * Then creates / updates the Recent Booking Search entry.
     */
    private suspend fun startRecentBookingSearchCollection() {
        bookingFlow.distinctUntilChangedBy {
            it.search.area.location.hashCode() +
                    it.search.startDate.hashCode() +
                    it.search.endDate.hashCode() +
                    it.search.flexibleDate.hashCode() +
                    it.search.travelerDetails.hashCode() +
                    it.search.rateNameCodes.hashCode() +
                    it.search.currencyCode.hashCode()
        }.collect { booking ->
            // update the recent booking search entry if it's not a Category Search
            if (!booking.search.isCategorySearch) {
                val recentSearch = recentBookingSearchRepository.updateRecentBookingSearchEntry(booking, false)
                if (booking.search.recentSearchId == null && recentSearch != null) {
                    // will sync up if out-of-sync AND if the booking model didn't have a recent search ID yet
                    bookingRepository.updateSearch { copy(recentSearchId = recentSearch.id) }
                }
            }
        }
    }

    /**
     * Used for ignoring the initial data fetching and for capturing sortBy filter changes.
     */
    private fun UserFiltersModel.isSortChanged(): Boolean = initialFilters?.let {
        it.sortOrder != sortOrder
    } ?: false

    /**
     * Logs info to Embrace about the rate display options, filter choices, load time,
     * and any API error(s) that may have occurred.
     * Only logs while the Embrace moment is active.
     * Only call this sparingly as the network call is immediate.
     */
    private fun logInfoSearch(
        message: String,
        apiError: ApiError?
    ) = viewModelScope.launch {
        val search = bookingFlow.first().search
        val properties = search.getParametersForSearchResultsMoment(dateResolver).apply {
            putAll(CrashReporter.getErrorInfo(error = apiError))

            currentState.resultsCount?.let { this["resultsCount"] = it }
            this["includeTaxesAndFees"] = search.includeTaxesAndFees
            this["isAnyMaxHotel"] =
                currentState.resultsListItems.filterIsInstance<SearchResultsHotelTileItem>()
                    .firstOrNull { it.propertyLARModel.isMaxHotel } != null

            search.filters?.getFiltersDataForSearchResultsMoment()?.let { this += it }
        }
        CrashReporter.logInfo(
            message = message,
            properties = properties,
            tag = TRANSACTION
        )
    }

    /**
     * Logs breadcrumbs to Embrace.
     */
    private fun logSearchBreadcrumb(methodName: String, message: String) {
        CrashReporter.leaveBreadCrumb(SearchResultsViewModel::class.java, methodName, message)
    }

    private fun trackPropertyClick(propertyLARModel: SelectedPropertyModel.PropertyLARModel) {
        analytics.trackPropertyClick(propertyLARModel.isMaxOccupancyExceeded())
    }

    private fun navigateAndLogInfo(event: SearchResultsEvents, logMessage: String) {
        logSearchBreadcrumb("navigateAndLogInfo", logMessage)
        sendEvent(event)
    }

    /**
     * Updates the tax & fee chip tile item with the selected/not selected state
     */
    private fun updateFullPriceChipSelection(includeTaxesAndFees: Boolean) = updateState {
        copy(
            includeTaxesAndFees = includeTaxesAndFees
        )
    }

    /**
     * Method for applying taxes & fees to the Search results bottom sheet cards & map cards,
     * and updates the isFullPrice, includeTaxesAndFees variables.
     */
    private suspend fun setFullPrice(fullPrice: Boolean) {
        updateFullPriceChipSelection(fullPrice)
        delay(500)

        currentState.resultsListItems.forEach {
            it.setFullPrice(fullPrice)
        }
        currentState.resultsCarouselItems.forEach {
            it.setFullPrice(fullPrice)
        }
        withContext(Dispatchers.Main) {
            updateState { copy(isFullPrice = fullPrice) }
        }
    }

    /**
     * Format header text based on the current search flow.
     * @return formatted header text
     */
    private fun AreaModel.formatHeaderText(): String? = when {
        category?.categoryText != null -> category.categoryText
        location?.locationName?.orNull() != null -> location.locationName
        isMBOPAnywhereSearch || isCategorySearch -> contentResolver.getString(
            R.string.ANYWHERE_LABEL
        )

        property?.propertyName != null -> property.propertyName
        else -> null
    }

    /**
     * Get the string to populate the SearchResultsHotelTileItem's location field.
     * @param distance from search location
     * @param isCategorySearch
     * @param location
     * @param city
     * @param stateAbbreviation
     * @param countryCode
     * @return the value to populate a SearchResultsHotelTileItem
     */
    private suspend fun getHotelTileItemLocationDescription(
        distance: Double?,
        isCategorySearch: Boolean,
        location: LocationModel?,
        city: String?,
        stateAbbreviation: String?,
        countryCode: String?
    ): String? = when {
        distance != null -> LengthUtils.formattedDistanceString(distance, contentResolver)
        // return "city name, state name" if in the USA, otherwise return "city name, country name"
        isCategorySearch && location == null -> {
            if (countryCode.equals(Locale.US.country, false) && stateAbbreviation != null) {
                "$city, ${
                    categorySearchUtils.getStateFullName(
                        stateAbbreviation
                    ) ?: Locale.US.displayCountry
                }"
            } else {
                "$city, ${
                    Locale(
                        LocaleUtils.getDeviceLanguage(), countryCode.orEmpty()
                    ).displayCountry ?: countryCode
                }"
            }
        }

        else -> null
    }

    private fun handleAddressList(addressList: List<Address>?) {
        if (addressList?.isNotEmpty() == true) {
            val cityName = when {
                !addressList[0].locality.isNullOrEmpty() -> addressList[0].locality
                !addressList[0].subAdminArea.isNullOrEmpty() -> addressList[0].subAdminArea
                else -> ""
            }
            address = Triple(cityName, addressList[0].adminArea, addressList[0].countryName)
        }
    }

    private suspend fun displayWishlistConfirmationMessage(message: String, propertyId: String) {
        val primaryImageUrl = propertyRepository.getPropertyInformation(propertyId)
            .observeProperty()
            .filterTerminalValues()
            .first()
            .value()?.getPrimaryImage()?.imageUrl.orEmpty()
        sendEvent(
            SearchResultsEvents.DisplayWishlistSavedMessage(
                message,
                propertyId,
                primaryImageUrl
            )
        )
    }

    fun updateSearchAreaButtonVisibility(show: Boolean) {
        updateState {
            copy(
                shouldShowSearchAreaButton = show
            )
        }
    }

    fun updateHotelCarouselVisibility(show: Boolean) {
        updateState {
            copy(
                isHotelCarouselVisible = show,
                selectedHotelCardTilePropertyCode = if (show) selectedHotelCardTilePropertyCode else null,
            )
        }
    }

    fun updateMapViewState(showMapView: Boolean) {
        if (showMapView != currentState.showMapView) {
            updateState {
                copy(
                        showMapView = showMapView
                )
            }
        }
    }

    private fun updateSelectedPropertyCodeById(propertyId: Int) {
        val propertyCode = propertyCodeFromHashCode(propertyId)
        showHotelCarouselForProperty(propertyCode)
    }

    private fun showHotelCarouselForProperty(propertyCode: String?) {
        updateState {
            copy(
                isHotelCarouselVisible = true,
                selectedHotelCardTilePropertyCode = propertyCode,
            )
        }
    }

    fun onMarkerClick(selectedMarkerId: Int) {
        val propertyCode = propertyCodeFromHashCode(selectedMarkerId)
        showHotelCarouselForProperty(propertyCode)
        tracker.trackingHeroImageClickInMap(propertyCode)
    }

    fun updateScrollTopState(shouldScrollTop: Boolean) {
        updateState {
            copy(
                shouldListViewScrollToTop = shouldScrollTop
            )
        }
    }

    /******************************Top Modal********************************/
    private val nonFlexibleDateFormat by lazy {
        dateResolver.getDateFormatter(R.string.DATE_DAY_MONTH_DAY_WEEK_SHORT)
    }

    private val flexibleDateFormat by lazy {
        dateResolver.getDateFormatter(R.string.DATE_MONTH_DAY)
    }

    private suspend fun monitorSearchResultsTopModalInfoChange() {
        bookingFlow.distinctUntilChangedBy {
            it.staging
        }.collect {
            val staging = it.staging
            val locationText = staging.area.formatLocationText(contentResolver)
            val startDate = staging.startDate?.toCalendar()
            val endDate = staging.endDate?.toCalendar()

            val uiTopModalStartDate = if (staging.flexibleDate) {
                flexibleDateFormat.formatCal(startDate)
            } else {
                nonFlexibleDateFormat.formatCal(startDate)
            }

            val uiTopModalEndDate = if (staging.flexibleDate) {
                flexibleDateFormat.formatCal(endDate)
            } else {
                nonFlexibleDateFormat.formatCal(endDate)
            }

            val maxSelectableRates = maximumSelectableRateCodes(configRepository)
            updateState {
                copy(
                    uiTopModalLocation = locationText,
                    uiTopModalStartDate = uiTopModalStartDate,
                    uiTopModalEndDate = uiTopModalEndDate,
                    showTopModalFlexibleDateText = staging.flexibleDate,
                    uiTopModalSpecialRatesText = staging.specialRatesText(),
                    isTopModalUsePoints = staging.isSearchingWithPoints(),
                    isMaximumSpecialRatesSelected = staging.areMaxRateCodesSelected(
                        maxSelectableRates
                    ),
                    uiTopModalNumberOfRooms = staging.numberOfRooms,
                    uiTopModalNumberOfGuests = staging.numberOfGuests,
                    uiTopModalIsPetsIncluded = staging.isSearchingWithPets
                )
            }
        }
    }

    fun updateTopModalVisibility(isTopModalVisible: Boolean) {
        updateState {
            copy(isTopModalVisible = isTopModalVisible)
        }
    }

    suspend fun resetSearchUIMode() {
        updateState {
            copy(searchUIMode = null)
        }
        bookingRepository.updateStaging(true) {
            copy(searchUIMode = null)
        }
    }

    fun onTopModalApplyClick() = viewModelScope.launch {
        bookingRepository.applyStagedChangesWithFiltersMerging()

        updateTopModalVisibility(false)
        searchOptionAnalytics.trackApplyClick(currentState.isTopModalUsePoints)
    }

    fun onTopModalCloseClick() {
        searchOptionAnalytics.trackBackButtonClick()
        updateTopModalVisibility(false)
        viewModelScope.launch { bookingRepository.discardStagedChanges() }
    }

    /**
     * Closes the "Find Hotels" top modal after a recent search entry was selected from the
     * Destination Search modal.
     *
     * Re-selecting a Recent Search must:
     *  1. dismiss the modal, and
     *  2. refresh the SRP with the selected entry's search parameters, and
     *  3. reset every previously applied filter (price, brand, amenities, sort) back to defaults —
     *     i.e. the same end state as the SRP "Clear all" + "Show results" flow.
     *
     * Unlike [onTopModalCloseClick] this must NOT discard the staged changes: the recent search
     * criteria were restored into `staging` by the dialog and are promoted to `search` here.
     */
    fun closeTopModalAfterRecentSearch(
        id: String,
        enablePointsAndRate: Boolean = false,
    ) {
        updateTopModalVisibility(false)
        viewModelScope.launch {
            recentBookingSearchRepository.getRecentBookingSearchesFlow().first()
                .find { it.id == id }?.let { recentSearchModel ->
                    var restoredSearchModel = recentSearchModel.toBookingSearchModel(
                        existing = bookingRepository.getFreshBooking().staging,
                        existingOffer = null
                    )
                    if (restoredSearchModel.startDate == null) {
                        restoredSearchModel = restoredSearchModel.copy(
                            startDate = DateUtils.getTodayCalendar().timeInMillis,
                            endDate = DateUtils.getTomorrowCalendar().timeInMillis,
                        )
                    }
                    var finalSearch = restoredSearchModel
                    if (enablePointsAndRate) {
                        finalSearch = finalSearch.copy(
                            rateNameCodes = bookingRepository.booking().first().search.rateNameCodes
                        )
                    }
                    bookingRepository.updateBooking {
                        copy(search = finalSearch, staging = finalSearch)
                    }
                    resetBookingFilters()
                    if (!searchStarted) startSearching()
                }
        }
    }

    private suspend fun resetBookingFilters() {
        val booking = bookingRepository.booking().first()
        val wasSearchingWithPets: Boolean = booking.search.isSearchingWithPets

        // reset back to the user's default filters
        var newFilters = filterRepository.getUserFiltersFlow().first()

        // default sort order to city for country searches
        when {
            booking.search.area.location?.isCountrySearch == true
                || booking.search.area.location?.isStateSearch == true -> {
                newFilters = newFilters.copy(sortOrder = FilterSortOrder.CITY)
            }

            !booking.search.isSearchingWithPoints() && booking.search.filters?.sortOrder == FilterSortOrder.POINTS -> {
                // if NOT searching with points but restored sort order was points, default points sort order back to distance
                newFilters = newFilters.copy(sortOrder = FilterSortOrder.DISTANCE)
            }

            booking.search.isCategorySearch -> {
                // if this is a category search, set the default sort order to guest ratings
                newFilters = newFilters.copy(sortOrder = FilterSortOrder.GUEST_RATINGS)
            }

            booking.search.area.isMBOPAnywhereSearch -> {
                // if this is a mbop anywhere search, set the default sort order to lowest price
                newFilters = newFilters.copy(sortOrder = FilterSortOrder.LOWEST_PRICE)
            }

            booking.search.searchUIMode == SearchModel.SearchUIMode.MapView -> {
                newFilters = newFilters.copy(showAvailableOnly = false)
            }
        }

        bookingRepository.updateSearch { copy(filters = newFilters) }
        // need to manually restore the value of the pets toggle here since this is the ONLY
        // scenario where we DO NOT want that filter to be reset even though it's a "new search"
        bookingRepository.updateTravelerDetails { copy(isSearchingWithPets = wasSearchingWithPets) }
    }

    fun onTopModalDateClick() {
        searchOptionAnalytics.trackDateFieldClick()
        sendEvent(SearchResultsEvents.NavigateToCalendar(false))
    }

    fun onTopModalLocationClick() {
        searchOptionAnalytics.trackLocationFieldClick()
        sendEvent(SearchResultsEvents.NavigateToLocation())
    }

    fun onTopModalRoomGuestsClick() {
        searchOptionAnalytics.trackRoomGuestsClick()
        sendEvent(SearchResultsEvents.NavigateToRoomsAndGuests(false))
    }

    fun onTopModalSpecialRatesClick() {
        searchOptionAnalytics.trackSpecialRatesClick()
        sendEvent(SearchResultsEvents.NavigateToSpecialRates)
    }

    /******************************Modify Modal********************************/

    fun onAction(action: SearchResultsAction) {
        when (action) {
            is SearchResultsAction.OnBackClick -> onBackClick()
            is SearchResultsAction.OnCardFavoriteClick -> onFavoriteClick(action.item)
            is SearchResultsAction.OnCardViewRateClick -> {
                onViewRateClicked(action.item)
            }

            is SearchResultsAction.OnFavoriteClick -> onFavoriteClick(action.item)
            is SearchResultsAction.OnGalleryImageClick -> onGalleryImageClick(
                action.item,
                action.ratePair,
                action.propertyLARModel
            )

            is SearchResultsAction.OnHotelInfoCardClick -> onHotelInfoCardClick(action.item)
            is SearchResultsAction.OnHotelInfoTileClick -> onHotelInfoTileClick(action.item)
            is SearchResultsAction.OnMandatoryFeesDetailsSelect -> onMandatoryFeesDetailsSelect(
                action.propertyCode
            )

            is SearchResultsAction.OnMarkerClick -> onMarkerClick(action.selectedMarkerId)
            is SearchResultsAction.RestoreSelectedProperty -> updateSelectedPropertyCodeById(action.selectedPropertyId)
            is SearchResultsAction.OnSearchResultsHeaderClick -> onSearchResultsHeaderClick()
            is SearchResultsAction.OnViewRateButtonClick -> onViewRateButtonClick(action.item)
            is SearchResultsAction.SearchAreaWithLatLong -> searchAreaWithLatLong(action.latLng)
            is SearchResultsAction.OnErrorActionSelect -> onActionSelect(action.isError)
            is SearchResultsAction.OnRewardItemClick -> onRewardItemClick()
            is SearchResultsAction.OnFilterButtonClick -> onFilterButtonClick()
            is SearchResultsAction.OnSortButtonClick -> onSortButtonClick()
            is SearchResultsAction.OnUsePointsClick -> onUsePointsClick()
            is SearchResultsAction.OnIncludeTaxesAndFeesToggle -> onIncludeTaxesAndFeesToggle()
            is SearchResultsAction.OnTopModalApplyClick -> onTopModalApplyClick()
            is SearchResultsAction.OnTopModalCloseClick -> onTopModalCloseClick()
            is SearchResultsAction.OnTopModalDateClick -> onTopModalDateClick()
            is SearchResultsAction.OnTopModalLocationClick -> onTopModalLocationClick()
            is SearchResultsAction.OnTopModalRoomGuestsClick -> onTopModalRoomGuestsClick()
            is SearchResultsAction.OnTopModalSpecialRatesClick -> onTopModalSpecialRatesClick()
            is SearchResultsAction.OnUsePointsToggle -> onUsePointsToggle()
            is SearchResultsAction.OnQuickAccessFilterClick -> onQuickAccessFilterClick(action.amenity)
        }
    }
}

private val P0_AMENITIES = listOf(
    Amenity.NEW_HOTEL,
    Amenity.RESORT,
    Amenity.FREE_BREAKFAST
)

private val P1_AMENITIES = listOf(
    Amenity.PETS,
    Amenity.FAMILY_FRIENDLY,
    Amenity.KITCHEN,
    Amenity.GOLF,
    Amenity.TENNIS,
    Amenity.CASINO,
    Amenity.SKI,
    Amenity.WEDDING_PLANNER
)

private val P2_AMENITIES = listOf(
    Amenity.AIRPORT_SHUTTLE,
    Amenity.EV_CHARGING_STATION,
    Amenity.BEACH,
    Amenity.BUSINESS_CENTER,
    Amenity.ROOM_SERVICE,
    Amenity.MOBILE_KEY,
    Amenity.SPA,
    Amenity.POOL
)
