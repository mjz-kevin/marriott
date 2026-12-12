package com.marriott.mrt.v10.features.home.view_model

import android.content.SharedPreferences
import android.text.Html
import androidx.core.content.edit
import androidx.core.text.HtmlCompat
import androidx.lifecycle.viewModelScope
import com.marriott.lockframework.v2.model.RoomKey
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.HomeScreen
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_COBRAND_CONTENT
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_USER_INFO
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_USER_REWARDS
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils
import com.marriott.mrt.v10.core.location.LocationSuccess
import com.marriott.mrt.v10.core.networking.dem.response.TargetResponse
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationModel
import com.marriott.mrt.v10.core.persistence.models.booking.RoomRateModel
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.persistence.models.dem.getContentListOrNull
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.filter.FilterSortOrder
import com.marriott.mrt.v10.core.persistence.models.flexible_lineup.FlexibleLineupItem
import com.marriott.mrt.v10.core.persistence.models.flexible_lineup.FlexibleLineupModel
import com.marriott.mrt.v10.core.persistence.models.search.AreaModel
import com.marriott.mrt.v10.core.persistence.models.search.CategoryModel
import com.marriott.mrt.v10.core.persistence.models.search.LocationModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.user.daysSinceJoining
import com.marriott.mrt.v10.core.persistence.models.user.isNewPromotion
import com.marriott.mrt.v10.core.persistence.models.user.isRegisteredPromotion
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_ONE_WEEK
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_TEN_MINUTES
import com.marriott.mrt.v10.core.repositories.ExpiryPolicy
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMContentRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter.Companion.Cobrand.KEY_SPOTLIGHT_SMALL_BANNER_EXPANDABLE
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter.Companion.Consumer
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.expiryCheckCachePolicy
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.filter.FilterRepository
import com.marriott.mrt.v10.core.repositories.flexible_lineup.FlexibleLineupRepository
import com.marriott.mrt.v10.core.repositories.flexible_lineup.observeFlexibleLineup
import com.marriott.mrt.v10.core.repositories.home_search_hub_coach.HomeSearchHubCoachRepository
import com.marriott.mrt.v10.core.repositories.mobile_key.MobileKeyRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.ratetype.RateTypeRepository
import com.marriott.mrt.v10.core.repositories.search.RecentBookingSearchRepository
import com.marriott.mrt.v10.core.repositories.search.RecentViewedRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetailsList
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.repositories.wishlist.observeUserWishlist
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.MbopUtils
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getCoBrandLoyaltyOfferColor
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterSignedIn
import com.marriott.mrt.v10.core.util.filterTerminalListValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.MGPSearchUtils.maximumSelectableRateCodes
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_POINTS
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_STANDARD
import com.marriott.mrt.v10.features.common.location.LocationService
import com.marriott.mrt.v10.features.common.splash_screen.LoyaltyArcMboxAction
import com.marriott.mrt.v10.features.common.splash_screen.LoyaltyArcMboxSignalPublisher
import com.marriott.mrt.v10.features.home.inapp_notice.HomeNoticeItem
import com.marriott.mrt.v10.features.home.inapp_notice.HomeNoticeService
import com.marriott.mrt.v10.features.home.inapp_notice.HomeNoticeStatusRepository
import com.marriott.mrt.v10.features.home.inapp_notice.HomeNoticeUIState
import com.marriott.mrt.v10.features.home.tracker.HomeTracker
import com.marriott.mrt.v10.features.home.view_model.adapter_model.HomeHeroTileItem
import com.marriott.mrt.v10.features.home.view_model.adapter_model.toHomeHeroTileItem
import com.marriott.mrt.v10.features.trips.common.extensions.orderTransactionTripId
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.LateCheckoutTimes
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActionImpl
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActions
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BaseDEMTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.PromotionTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RecentlyViewedTileItemActions
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.base.CarouselBaseTileListItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandLoyaltyOfferItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.toCoBrandBenefitsSpotlightItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.toCoBrandLoyaltyOfferItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.toStandardCardItems
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Named

@HiltViewModel
class HomeViewModel @Inject constructor(
    override val authManager: AuthManager,
    override val userRepository: UserRepository,
    private val demRepository: DEMContentRepository,
    private val tripsRepository: TripsRepository,
    private val propertyRepository: PropertyRepository,
    override val recentViewedRepository: RecentViewedRepository,
    private val recentBookingSearchRepository: RecentBookingSearchRepository,
    private val bookingRepository: BookingRepository,
    private val contentResolver: MRTContentResolver,
    override val dateResolver: MRTDateResolver,
    private val analytics: HomeAnalytics,
    private val tracker: HomeTracker,
    private val coBrandRepository: CoBrandRepository,
    private val featureFlagRepository: FeatureFlagRepository,
    private val filterRepository: FilterRepository,
    override val wishlistRepository: WishlistRepository,
    private val mobileKeyRepository: MobileKeyRepository,
    private val locationService: LocationService,
    private val flexibleLineupRepository: FlexibleLineupRepository,
    private val configRepository: ConfigRepository,
    private val tripsContentProvider: TripsContentProvider,
    private val mbopUtils: MbopUtils,
    @Named(SharedPreferenceConstants.LoyaltyPrefs.NAME) private val loyaltySharedPrefs: SharedPreferences,
    private val searchHubCoachRepository: HomeSearchHubCoachRepository,
    private val rateTypeRepository: RateTypeRepository,
    private val noticeService: HomeNoticeService,
    private val noticeStatusRepository: HomeNoticeStatusRepository
) : MarriottBaseViewModel<HomeUIState, HomeEvents>(analytics),
    RecentlyViewedTileItemActions,
    WishListInfoActions by WishListInfoActionImpl(
            wishlistRepository,
            userRepository,
            contentResolver,
            featureFlagRepository
    ),
    LoyaltyArcMboxAction by LoyaltyArcMboxSignalPublisher(
            authManager,
            wishlistRepository,
            userRepository,
            recentViewedRepository,
            dateResolver
    ) {

    companion object {
        // Home index offset to account for: 0. [HomeHeroTileItem], 1. Header [HomeHeaderTileItem],
        // 2. Trip [HomeTripTileItem],3. Cobrand [HomeCreditCardOfferItem]
        const val FLEX_LINEUP_POSITION_OFFSET = 4
    }

    private val tag: String? by lazy { HomeViewModel::class.simpleName }
    private var isBypassInterruptEnabled: Boolean =
            FeatureFlagEntry.MRT_BYPASS_INTERRUPT_DEEPLINK_FEATURE.defaultValueAsBoolean
    private var flexibleLineupFeatureFlag: Boolean =
            FeatureFlagEntry.FLEXIBLE_LINEUP_FEATURE.defaultValueAsBoolean
    private var isBenefitsSpotlightEnabled: Boolean =
            FeatureFlagEntry.MRT_COBRAND_BENEFITS_SPOTLIGHT.defaultValueAsBoolean
    private var isCheckInRefreshEnabled: Boolean =
            FeatureFlagEntry.MRT_CHECK_IN_REFRESH_FEATURE.defaultValueAsBoolean
    private var homeViewState = HomeViewState()
    private var demJob: Job? = null
    private var coBrandJob: Job? = null
    private var demPrimaryOffersJob: Job? = null
    private var activeMobileKeyJob: Job? = null
    private var cachedMobileKeys: List<RoomKey>? = null
    private var hasLoyaltyArcSignalPublished: Boolean = false
    private var searchAfterFetchedLocation = false
    private var hasHomeHeroSectionAdded = false
    private var currentHomeNoticeItem: HomeNoticeItem? = null


    private val promotionsFlow by lazy {
        userRepository.getPromotionFlow()
    }

    override fun buildInitialState(): HomeUIState = HomeUIState()

    private var wishListFeatureFlag: Boolean =
            FeatureFlagEntry.MRT_WISHLIST_FEATURE.defaultValueAsBoolean

    private var deepLinkFunction: ((url: String?, title: String?) -> Unit)? = fun(url, title) {
        if (!url.isNullOrEmpty()) {
            val decodedUrl = DeepLinkUtils.decodeUrl(url).trim()
            sendEvent(
                    HomeEvents.NavigateToWeb(
                            url = decodedUrl,
                            title = title.orEmpty()
                    )
            )
        }
    }

    val searchHubCoachPersisted: Boolean
        get() = searchHubCoachRepository.isHomeSearchHubCoachDisplayed()

    fun persistSearchHubCoach() {
        searchHubCoachRepository.updateHomeSearchHubCoachDisplayed()
    }

    fun onHomeHookCardClick(homeHookItem: HomeHookItem) {
        sendEvent(HomeEvents.NavigateToWeb(homeHookItem.ctaDestinationUrl))
    }

    init {
        viewModelScope.launch {
            initializeBookingSelections()
            // Start tracking Home Screen load time once user is signed in
            authManager.customerIdFlow.filter { it.isNotEmpty() }.collect {
                CrashReporter.startTransaction(HomeScreen.TRANSACTION)
                //call AJO Page view on VM creation as requirement is to call only once per app session after the user is signed in
                analytics.trackAJOPageOpen()
            }
        }
        viewModelScope.launch {
            // The following depend on these feature flags being set
            isCheckInRefreshEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_CHECK_IN_REFRESH_FEATURE
            )
            authManager.signInStatusFlow.filter { it is AuthStatus.UserSignedIn }.collect {
                loadActiveTrips()
                loadUserInfo()
                // If the flexible lineup feature flag is enabled, we don't want to load the promotions
                // or recently viewed until we have the lineup data.
                if (!flexibleLineupFeatureFlag) {
                    loadPromotions()
                    loadRecentlyViewed()
                }
            }
        }
        preLoadWishList()
        loadNoticeBanner()

        // Used during click events
        viewModelScope.launch {
            isBypassInterruptEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_BYPASS_INTERRUPT_DEEPLINK_FEATURE
            )
            isBenefitsSpotlightEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_COBRAND_BENEFITS_SPOTLIGHT
            )
        }
        sendEvent(HomeEvents.LoadDefaultHeroContent)
        addSection(
                TargetMbox.POSITION_HOME_HOOK_TO_DISCOVER,
                HomeUISection.Hook(listOf(HomeHookItem.TO_DESTINATION, HomeHookItem.TO_POSTER, HomeHookItem.TO_BRANDS))
        )
    }

    /**
     * added hasHomeHeroSectionAdded for fixing https://marriottcloud.atlassian.net/browse/CNAPP-1747
     */
    fun defaultHeroContentLoaded(response: TargetResponse) {
        if (hasHomeHeroSectionAdded) {
            return
        }
        val item = response.toHomeHeroTileItem(analytics)
        addSection(TargetMbox.POSITION_HOME_HERO, HomeUISection.HomeHeroWrapper(item))
    }

    private fun initializeBookingSelections() = viewModelScope.launch {
        bookingRepository.booking().distinctUntilChangedBy {
            it.staging.hashCode() + it.reservation.isExistingReservation().hashCode()
        }.collectLatest { booking ->
            if (bookingRepository.hasBookingCleared()) {
                val bookingModel = bookingRepository.booking().first().copy(
                        staging = homeViewState.searchModel.prefillForSearchHub()
                )
                bookingRepository.updateBooking { bookingModel }
            } else {
                val prefilledStaging = booking.staging.prefillForSearchHub()
                val searchModel = homeViewState.searchModel.copy(
                        travelerDetails = prefilledStaging.travelerDetails,
                        rateNameCodes = prefilledStaging.rateNameCodes,
                        startDate = prefilledStaging.startDate,
                        endDate = prefilledStaging.endDate,
                        flexibleDate = prefilledStaging.flexibleDate,
                        searchUIMode = prefilledStaging.searchUIMode,
                        recentSearchId = prefilledStaging.recentSearchId,
                        filters = prefilledStaging.filters
                )
                val isMaximumSpecialRatesSelected =
                        searchModel.areMaxRateCodesSelected(maximumSelectableRateCodes(configRepository))
                homeViewState = homeViewState.copy(
                        searchModel = searchModel,
                        isMaximumSpecialRatesSelected = isMaximumSpecialRatesSelected
                )
                updateArea(prefilledStaging.area)
                addSearchHubTile()
            }
        }
    }

    private suspend fun SearchModel.prefillForSearchHub(): SearchModel =
            prefillForSearchHub(
                    contentResolver = contentResolver,
                    chinaCityList = locationService.getChinaCityList(),
                    locationPermissionGranted = !locationService.needsLocationPermissions(),
                    defaultRates = rateTypeRepository.getDefaultRates()
            )

    fun handleDeeplink(url: String?, title: String?) = viewModelScope.launch {
        deepLinkFunction?.invoke(url, title)
        deepLinkFunction = null
    }

    fun onSearchHotelClick() {
        val pointsEnabled =
                if (homeViewState.searchModel.isSearchingWithPoints()) MarriottAnalyticsConstants.Common.Value.ENABLE else MarriottAnalyticsConstants.Common.Value.DISABLE
        trackSearchHotelClick(pointsEnabled)

        searchAfterFetchedLocation = true
        val nearbySearch = homeViewState.searchModel.area.location?.isNearby()
        when {
            nearbySearch == true && locationService.needsLocationPermissions() -> sendEvent(
                    HomeEvents.ShowLocationRationaleDialog(
                            titleRes = R.string.SEARCH_LOCATION_SERVICES_DISABLED_CN,
                            contentRes = R.string.LOCATION_DIALOG_SUBTITLE_CN,
                            buttonRes = R.string.LOCATION_DIALOG_POSITIVE
                    )
            )

            nearbySearch == true -> sendEvent(HomeEvents.RequestLocationPermission)
            else -> viewModelScope.launch { processSearchHotel() }
        }
    }

    private fun trackSearchHotelClick(pointsEnabled: String) {
        tracker.trackSearchHotelClickAction()
        analytics.searchHubTracking(
            "FindHotelsButtonClick", "Find Hotel", "",
            hashMapOf(
                MarriottAnalyticsConstants.Common.Key.TOGGLE_FINAL_STATE to MarriottAnalyticsConstants.Common.Value.VAL_1,
                MarriottAnalyticsConstants.Common.Key.BOOK_WITH_POINTS to pointsEnabled,
            )
        )
    }

    fun onNoticeHyperlinkClick(url: String) {
        sendEvent(HomeEvents.NavigateToWeb(url))
    }

    fun onNoticeCtaClick(url: String) {
        sendEvent(HomeEvents.NavigateToWeb(url))
    }

    fun onNoticeClose() {
        removeSection(TargetMbox.POSITION_HOME_NOTICE_BANNER)
        currentHomeNoticeItem?.let {
            noticeStatusRepository.setNoticeCanceled(it, true)
        }
    }

    fun requestLocationPromission() {
        viewModelScope.launch {
            val location = locationService.requestCurrentLocation()
            if (location is LocationSuccess) {
                processLocationSuccess(location)
                // there are 2 cases to handle result after get location.
                // one is for search, so need call processSearchHotel(),
                // another is for nearby CTA, no need call processSearchHotel().
                if (searchAfterFetchedLocation) {
                    processSearchHotel()
                }
            }
            sendEvent(HomeEvents.LocationResult(location))
        }
    }

    private suspend fun processLocationSuccess(location: LocationSuccess) {
        val locationModel = LocationModel.buildNearby(location, contentResolver)
        val area = homeViewState.searchModel.area
        val isSearchEdited = area.location?.locationName != locationModel.locationName
        val updatedLocation = locationModel.copy(isAutoSuggestion = false)
        homeViewState = homeViewState.copy(
                searchModel = homeViewState.searchModel.copy(
                        isSearchEdited = isSearchEdited,
                        area = area.copy(location = updatedLocation, property = null)
                )
        )
        bookingRepository.updateStaging(false) { copy(area = homeViewState.searchModel.area) }
        addSearchHubTile()
    }

    private fun updateArea(area: AreaModel) {
        if (!area.isLocationOrPropertySelected) return

        val isSearchEdited = homeViewState.searchModel.area.isSameLocationAndProperty(area).not()
        homeViewState = homeViewState.copy(
                searchModel = homeViewState.searchModel.copy(
                        isSearchEdited = isSearchEdited,
                        area = area
                )
        )
    }

    fun updateDefaultCityLocation() {
        viewModelScope.launch {
            LocationModel.getDefaultCityLocation(locationService.getChinaCityList(), contentResolver)?.let {
                homeViewState = homeViewState.copy(
                        searchModel = homeViewState.searchModel.copy(
                                area = homeViewState.searchModel.area.copy(location = it)
                        )
                )
                addSearchHubTile()
            }
        }
    }

    private suspend fun processSearchHotel() {
        homeViewState.searchModel.let { searchModel ->
            val bookingModel = bookingRepository.booking().first().copy(
                    search = searchModel,
                    staging = searchModel
            )
            bookingRepository.updateBooking { bookingModel }
            bookingRepository.saveToDisk(bookingModel)
            if (bookingModel.search.area.hasAreaDefined) {
                resetBookingFilters()
            }
            if (searchModel.hasDatesSelected()) {
                sendEvent(HomeEvents.NavigateToSearchResults)
            } else {
                CrashReporter.logWarning(title = "search hub selected date invalid")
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

    /**
     * As a workaround to the ticket CNAPP-1616, we need to auto-fill search hub on every upon landing,
     * based on the recent search data.
     * If there is a recent booking search existing, convert it to a SearchModel, then pass it as a
     * staging, which the search hub will utilize as a data source for its criteria. If not, a fresh
     * search model should be used for the staging, and the search hub will fill its contents with defaults.
     *
     * Note: only the staging can be modified, so that it would refresh search hub contents & not affect
     * any on-going search journey. Ex, from Home tab, click deeplink to RLM, on RLM page, click Home tab
     * again, change any criteria on search hub --> this only changes the staging of current booking model,
     * so that it's not affecting the on-going search journey which is based on the search of BookingModel.
     */
    fun refreshSearchHubFromRecentSearch() {
        viewModelScope.launch {
            val recentSearch =
                    recentBookingSearchRepository.getRecentBookingSearchesFlow().firstOrNull()?.firstOrNull()
            val convertedSearchModel =
                    recentSearch?.toBookingSearchModel(bookingRepository.getFreshBooking().staging, null)
                            ?: bookingRepository.getFreshBooking().staging
            // only update the staging, so that it would not affect any search journey in process
            val booking = bookingRepository.booking().first().copy(
                    staging = convertedSearchModel.prefillForSearchHub(),
                    roomRate = RoomRateModel(),
                    reservation = ReservationModel()
            )
            // use updateBooking instead of updateStage, because we do not want to sync currency changes..
            // using recent search should not change user preferred currency
            bookingRepository.updateBooking { booking }
        }
    }

    fun enablePointsAndRates() {
        viewModelScope.launch {
            val bookingModel = bookingRepository.booking().first()
            val staging = bookingModel.staging.copy(
                    rateNameCodes = bookingModel.search.rateNameCodes
            )
            bookingRepository.updateStaging(false) { staging }
            updateSearchHubCollapsed(false)
        }
    }

    fun restoreStagingFromSearch() {
        viewModelScope.launch {
            bookingRepository.discardStagedChanges()
        }
    }

    fun onLocationClick() {
        viewModelScope.launch {
            analytics.searchHubTracking(
                    "LocationClick", "Location", "Location Modal"
            )
            sendEvent(
                    HomeEvents.NavigateToLocationInputScreen(
                            isMGPLocationSearchRedesignEnabled = featureFlagRepository.isFlagEnabled(
                                    FeatureFlagEntry.MGP_SEARCH_LOCATION_REDESIGN
                            )
                    )
            )
        }
    }

    fun onNearbyClick() {
        val locationPermissionGranted =
                if (locationService.needsLocationPermissions()) MarriottAnalyticsConstants.Common.Value.FALSE_STRING else MarriottAnalyticsConstants.Common.Value.TRUE_STRING
        analytics.searchHubTracking(
                "NearbyButtonClick", "NearbyButton", "Location Modal", hashMapOf(
                MarriottAnalyticsConstants.Common.Key.LOCATION_ACCESS to locationPermissionGranted
        )
        )

        searchAfterFetchedLocation = false
        when {
            locationService.needsLocationPermissions() -> sendEvent(
                    HomeEvents.ShowLocationRationaleDialog(
                            titleRes = R.string.SEARCH_LOCATION_SERVICES_DISABLED_CN,
                            contentRes = R.string.LOCATION_DIALOG_SUBTITLE_CN,
                            buttonRes = R.string.LOCATION_DIALOG_POSITIVE
                    )
            )

            homeViewState.searchModel.area.location?.isNearby() != true ->
                sendEvent(HomeEvents.RequestLocationPermission)
        }
    }

    fun onDateSelectClick() {
        analytics.searchHubTracking(
                "DatesClick", "Calendar", "Calendar Modal"
        )
        sendEvent(HomeEvents.NavigateToDialogCalendar)
    }

    fun onCategorySearchItemClick(
            callToActionText: String,
            destinationUrl: String,
            analyticsLocation: String
    ) {
        analytics.trackCategorySearchClick(
                buttonCtaText = callToActionText,
                analyticsLocation = analyticsLocation,
                parentHeroDEMTileItem = homeHeroTileItem()
        )
        viewModelScope.launch {
            bookingRepository.clearBooking()
            // Update the booking model with the category text so it can be recovered from the BookingDeepLinkBuilder
            bookingRepository.updateArea {
                copy(category = CategoryModel(categoryText = callToActionText))
            }
            mbopUtils.handleMBOPOffer(
                    url = destinationUrl,
                    displayFullProgressLoaderEvent = ::sendDisplayFullProgressLoaderEvent,
                    navigateToOfferDetailsEvent = ::sendNavigateToOfferDetailsEvent
            ) ?: run {
                processUrl(destinationUrl)
            }
        }
    }

    fun onHeaderLoyaltyClick() {
        analytics.searchHubTracking("LoyaltyStripeClick", "LoyaltyStripe")
        sendEvent(HomeEvents.NavigateToAccountHub)
    }

    fun onGuestInfoClick() {
        analytics.searchHubTracking(
                "RoomAndGuestClick", "Room and Guest Selection", "Room and Guest Selection Modal"
        )
        sendEvent(HomeEvents.NavigateToRoomsAndGuestsInput)
    }

    fun onSpecialRateClick() {
        analytics.searchHubTracking(
                "RateSelectionClick", "Rate Selection", "Rate Selection Modal"
        )
        sendEvent(HomeEvents.NavigateToSpecialRatesInputScreen)
    }

    fun onStayActionButtonClick() {
        homeViewState.activeTrip?.tripType?.let {
            val confirmationNumber =
                    homeViewState.activeTrip!!.activeInStayTrip?.confirmationNumber.orEmpty()
            val tripProperty = homeViewState.activeTrip!!.tripProperty
            val homeEvent = when (it) {
                HomeTripType.MOBILE_KEY -> {
                    HomeEvents.NavigateToMobileKey(confirmationNumber)
                }

                HomeTripType.CHECK_IN_ELIGIBLE -> HomeEvents.NavigateToCheckIn(
                        confirmationId = confirmationNumber,
                        pageName = analytics.pageName(),
                        isRedesignEnabled = isCheckInRefreshEnabled,
                )

                HomeTripType.CHECK_OUT_ELIGIBLE -> HomeEvents.NavigateToCheckOut(confirmationNumber)
                HomeTripType.NONE_OR_CHECKED_IN -> HomeEvents.StartMapNavigation(
                        tripProperty?.latitude.getOrDefault(),
                        tripProperty?.longitude.getOrDefault(),
                        tripProperty?.propertyName.orEmpty(),
                        tripProperty?.fullAddress().orEmpty(),
                        tripProperty?.countryCode.orEmpty()
                )
            }
            sendEvent(homeEvent)
        }
    }

    fun onPointsSelectionClick() {
        analytics.enablePointsTracking()
        viewModelScope.launch {
            val selected = homeViewState.searchModel.isSearchingWithPoints().getOrFalse().not()
            val pointsPair = Pair(
                    contentResolver.getString(R.string.SEARCH_RATE_POINTS),
                    CODE_POINTS
            )
            val rateNameCodes = homeViewState.searchModel.rateNameCodes.toMutableList()

            rateNameCodes.apply {
                when {
                    selected && !contains(pointsPair) -> {
                        add(pointsPair)
                    }
                    // turning OFF points when no other rates selected -> auto-restore Lowest Regular Rate
                    !selected && this.singleOrNull() == pointsPair -> {
                        remove(pointsPair)
                        add(
                            Pair(
                                contentResolver.getString(R.string.SEARCH_RATE_LOWEST_REGULAR),
                                CODE_STANDARD
                            )
                        )
                    }

                    !selected -> remove(pointsPair)
                    else -> Unit
                }
            }
            bookingRepository.updateStaging(false) { copy(rateNameCodes = rateNameCodes) }
            homeViewState = homeViewState.copy(
                    searchModel = homeViewState.searchModel.copy(
                            rateNameCodes = rateNameCodes
                    )
            )
            addSearchHubTile()
        }
    }

    fun onPromotionDetailsButtonClick(promotionId: String) {
        sendEvent(HomeEvents.NavigateToPromotionDetail(promotionId))
    }

    fun onRegisterButtonClick(promotionId: String, promotionTitle: String) {
        analytics.trackRegisterClick(promotionTitle, promotionId)
        viewModelScope.launch {
            val promotionState =
                    userRepository.registerPromotion(promotionId).filterTerminalValues().first()
            if (promotionState.isSuccess) {
                loyaltySharedPrefs.edit {
                    putString(
                            SharedPreferenceConstants.LoyaltyPrefs.Keys.REGISTERED_PROMOTION,
                            promotionId
                    )
                }
                sendEvent(HomeEvents.DisplayMessage(R.string.PROMOTIONS_REGISTRATION_SUCCESSFUL))
            } else {
                sendEvent(
                        HomeEvents.DisplayErrorMessage(
                                promotionState.getApiError()?.message.orEmpty()
                        )
                )
            }
        }
    }

    /**
     * Handles selection of a recently viewed item.  If the item is a property, we navigate to hotel details.
     * If the item is a group event, we navigate to the group reservation landing page.
     */
    override fun onRecentlyViewedItemClicked(
            type: RecentViewedRepository.RecentlyViewedType,
            itemCode: String,
            itemTypeCode: String?
    ) {
        viewModelScope.launch {
            bookingRepository.saveToDisk(bookingRepository.booking().first())
            when (type) {
                RecentViewedRepository.RecentlyViewedType.PROPERTY -> {
                    sendEvent(HomeEvents.NavigateToHotelDetails(itemCode))
                }

                RecentViewedRepository.RecentlyViewedType.EVENT -> {
                    analytics.trackGroupBookingEventCardClick()
                    sendEvent(HomeEvents.NavigateToEventDetails(itemCode, itemTypeCode.orEmpty()))
                }
            }
        }
    }


    fun onDebugGesture() {
        sendEvent(HomeEvents.NavigateToMobileKeyDebug)
    }

    private fun BaseDEMTileItem.navigateToWeb() =
            destinationUrl?.let {
                if (it.isNotEmpty()) {
                    processUrl(it, headlineText.orEmpty())
                }
            }

    private fun BaseDEMTileItem.navigateToCoBrandWeb() =
            destinationUrl?.let {
                if (it.isNotEmpty()) {
                    sendEvent(HomeEvents.NavigateToCoBrandWeb(it))
                }
            }

    fun navigateToHeroDestination(destinationUrl: String, ctaText: String?) {
        homeHeroTileItem()?.trackAnalyticsClick()
        viewModelScope.launch {
            if (destinationUrl.isNotEmpty()) {
                bookingRepository.clearBooking()
                bookingRepository.updateArea {
                    copy(category = CategoryModel(categoryText = ctaText))
                }
                mbopUtils.handleMBOPOffer(
                        url = destinationUrl,
                        displayFullProgressLoaderEvent = ::sendDisplayFullProgressLoaderEvent,
                        navigateToOfferDetailsEvent = ::sendNavigateToOfferDetailsEvent
                ) ?: run {
                    processUrl(destinationUrl)
                }
            }
        }
    }

    /**
     * This method checks if the URL needs browser authentication or not and sends corresponding event
     */
    private fun processUrl(url: String, title: String = "") {
        if (url.isNotEmpty()) {
            sendEvent(HomeEvents.NavigateToWeb(url, title))
        }
    }

    /**
     * Builds the DEM items based on model type
     *
     * @param model to construct
     * @param laneTitle optional title for Flexible Lineup content
     * @param flexibleLineupAnalyticsCategory - an analytics category used to track lineups
     * @return generic item built from DEM content
     */
    private suspend fun buildDEMItemSections(
            model: DEMModel,
            laneTitle: String? = null,
            flexibleLineupAnalyticsCategory: String? = ""
    ): HomeUISection? {
        val item: HomeUISection? = when (model.adobeTargetKey) {
            TargetMbox.Home.TARGET_KEY_HOME_HERO.mbox ->
                model.getContentListOrNull()?.firstOrNull()?.let { contentItem ->
                    homeViewState = homeViewState.copy(heroDEMItem = contentItem)
                    buildHomeHeroItem(flexibleLineupAnalyticsCategory)
                }?.takeIf { it.contentType != null }?.let {
                    HomeUISection.HomeHeroWrapper(it)
                }

            TargetMbox.Home.TARGET_KEY_HOME_SMALL_CREDITCARD.mbox -> {
                val demContent = model.demContentList.firstOrNull()

                val isSmallBannerExpandable =
                        demContent
                                ?.layoutHint
                                ?.equals(KEY_SPOTLIGHT_SMALL_BANNER_EXPANDABLE, true)
                                .getOrFalse()

                if (isBenefitsSpotlightEnabled && isSmallBannerExpandable) {
                    addBenefitsSpotlightOffer(demContent)?.let {
                        HomeUISection.Legacy(it)
                    }
                } else {
                    addLoyaltyOffer(demContent)?.let {
                        HomeUISection.Legacy(it)
                    }
                }
            }

            TargetMbox.Home.TARGET_KEY_HOME_FNB.mbox -> // Food & Beverage
                model.getContentListOrNull()?.let { demContents ->
                    HomeUISection.Legacy(
                            buildStandardCardCarousel(
                                    demContents,
                                    CarouselBaseTileListItem.TileItemType.HOME_DINE_AND_EARN,
                                    title = laneTitle
                            )
                    )
                }

            TargetMbox.Home.TARGET_KEY_HOME_DESTINATION.mbox -> // Destination To Explore
                model.getContentListOrNull()?.let { demContents ->
                    HomeUISection.Legacy(
                            buildStandardCardCarousel(
                                    demContents,
                                    CarouselBaseTileListItem.TileItemType.HOME_DESTINATION,
                                    compact = true,
                                    title = laneTitle
                            )
                    )
                }

            TargetMbox.Home.TARGET_KEY_HOME_PROMOTION_EXPLORE.mbox -> // Promotion Explore
                model.getContentListOrNull()?.let { demContents ->
                    HomeUISection.Legacy(
                            buildStandardCardCarousel(
                                    demContents,
                                    CarouselBaseTileListItem.TileItemType.HOME_PROMOTION_EXPLORE,
                                    title = laneTitle
                            )
                    )
                }

            else -> null
        }

        if (item == null) {
            TLogger.d(tag, model.adobeTargetKey)
            val map = mutableMapOf<String, Any>("path" to "HomeViewModel")
            if (model.demContentList.isEmpty()) {
                map["isContentListEmpty"] = true
            } else {
                map["isContentListEmpty"] = false
                map["layoutHint"] = model.demContentList.first().layoutHint
            }
            CrashReporter.logWarning(
                    "Unknown MBox",
                    message = model.adobeTargetKey,
                    properties = map
            )
        }

        return item
    }

    /**
     * Build cobrand loyalty offer item
     */
    private fun addLoyaltyOffer(demContent: DEMContent?) =
            demContent?.toCoBrandLoyaltyOfferItem(
                    formattedUrl = demContent.destinationUrl,
                    analytics = analytics,
                    ribbonColorResourceId = homeViewState.levelType.getCoBrandLoyaltyOfferColor()
            ) {
                it.navigateToCoBrandWeb()
            }

    /**
     * Build cobrand benefits spotlight
     * Will have additional params https://marriottcloud.atlassian.net/browse/APP-36401
     */
    private fun addBenefitsSpotlightOffer(demContent: DEMContent?) =
            demContent?.toCoBrandBenefitsSpotlightItem(
                    formattedUrl = demContent.destinationUrl,
                    analytics = analytics,
                    ribbonColorResourceId = homeViewState.levelType.getCoBrandLoyaltyOfferColor()
            ) {
                it.navigateToCoBrandWeb()
            }

    /**
     * Builds and adds the Header Tile based on currently loaded info
     */
    private fun addSearchHubTile() {
        addSection(
                TargetMbox.POSITION_HOME_HEADER, HomeUISection.SearchHub(
                isCollapsed = homeViewState.isSearchHubCollapsed,
                loyaltyInfo = HomeUISection.SearchHub.LoyaltyInfo(
                        homeViewState.levelType,
                        homeViewState.getMemberLevelText(contentResolver),
                        homeViewState.name.orEmpty(),
                        homeViewState.getFormattedPointsString(),
                        homeViewState.fnaNumber?.zeroOrNegativeToNull(),
                        homeViewState.totalNightsThisYear,
                        homeViewState.maximumLevelNights,
                        homeViewState.getNextLevelText(contentResolver)
                ),
                searchInfo = HomeUISection.SearchHub.map(
                        contentResolver,
                        dateResolver,
                        tripsContentProvider,
                        homeViewState.searchModel
                )
        )
        )
    }

    /**
     * Adds and Builds the promotion tile based on currently loaded info
     *
     * @param laneTitle used for flexible lineup, the title of the content lane to display
     * @param indexWithinHomeLineup the index to display the promotions tile
     */
    private fun addPromotionsTile(
            laneTitle: String?,
            indexWithinHomeLineup: Int
    ) {
        if (homeViewState.newPromotions.isNotEmpty()) {
            val promotionTile = CarouselBaseTileListItem(
                    tileItemType = CarouselBaseTileListItem.TileItemType.HOME_NEW_PROMOTIONS,
                    carouselTileList = homeViewState.newPromotions.mapIndexed { index, promotion ->
                        PromotionTileItem(
                                promotionId = promotion.promotionId,
                                title = promotion.titleText,
                                body = Html.fromHtml(
                                        promotion.shortDescription.orEmpty(),
                                        HtmlCompat.FROM_HTML_MODE_COMPACT
                                ).toString(),
                                itemIndex = index + 1,
                                totalCards = homeViewState.newPromotions.size,
                                tileDescription = listOf(
                                        promotion.titleText.orEmpty(),
                                        promotion.shortDescription.orEmpty()
                                ).joinToString(),
                                imageUrl = promotion.imageUrl,
                                imageUrlADA = promotion.imageAlternateText
                        )
                    },
                    contentResolver = contentResolver,
                    laneTitle = laneTitle
            )

            addSection(
                    indexWithinHomeLineup,
                    HomeUISection.Carousel(
                            promotionTile
                    )
            )
        } else {
            updateState { copy(sections = sections - indexWithinHomeLineup) }
        }
    }

    /**
     * Function to build Generic Standard Carousel
     */
    private fun buildStandardCardCarousel(
            model: List<DEMContent>,
            carouselType: CarouselBaseTileListItem.TileItemType,
            compact: Boolean = false,
            title: String? = null,
    ) = CarouselBaseTileListItem(
            tileItemType = carouselType,
            laneTitle = title,
            carouselTileList = model.toStandardCardItems(
                    isCompact = compact,
                    analytics = analytics,
            ) {
                viewModelScope.launch {
                    it.destinationUrl?.let { url ->
                        mbopUtils.handleMBOPOffer(
                                url = url,
                                displayFullProgressLoaderEvent = ::sendDisplayFullProgressLoaderEvent,
                                navigateToOfferDetailsEvent = ::sendNavigateToOfferDetailsEvent
                        )
                    } ?: run {
                        it.navigateToWeb()
                    }
                }
            },
            contentResolver = contentResolver
    )

    /**
     * Load the category search data from Target. Returns the demContentList or null if
     * no data was returned.
     */
    private suspend fun loadCategorySearch() = demRepository.fetchDynamicContent(
        demList = homeViewState.getCategorySearchChipTargetNames(),
        cachePolicy = homeDEMRefreshPolicy(),
        targetExpPolicy = homeDEMExpirePolicy(),
    ).filterTerminalListValues().first().value()?.firstOrNull()
        ?.demContentList.orEmpty()

    /**
     * Function to build the Home Hero Item. Returns the appropriate layout
     * based on the DEMContent's layout hint. The layout hint can be a single value
     * or a comma separated list of values. The first value that matches a supported
     * layout is used.
     * @param flexibleLineupAnalyticsCategory - used to track the lineup loaded
     */
    private suspend fun buildHomeHeroItem(
            flexibleLineupAnalyticsCategory: String? = ""
    ) = homeViewState.heroDEMItem?.let { demContent ->
        val categorySearchList = if (demContent.layoutHint == "hero_AltSearchBottom") {
            loadCategorySearch()
        } else {
            emptyList()
        }

        demContent.toHomeHeroTileItem(
                layoutHint = demContent.layoutHint,
                categorySearchList = categorySearchList,
                analytics = analytics,
                flexibleLineupAnalyticsCategory = flexibleLineupAnalyticsCategory
        ) {}
    }

    /**
     * Returns the appropriate active trip sub-headline text based on the trip type.
     */
    private fun getActiveTripSubtitleText(activeTrip: HomeViewState.HomeActiveTrip): String? =
            when (activeTrip.tripType) {
                HomeTripType.MOBILE_KEY,
                HomeTripType.NONE_OR_CHECKED_IN,
                HomeTripType.CHECK_IN_ELIGIBLE -> {
                    homeViewState.activeTrip?.tripProperty?.propertyName.orEmpty()
                }

                HomeTripType.CHECK_OUT_ELIGIBLE -> {
                    val checkoutTime = LateCheckoutTimes.fromApiValue(
                            activeTrip.tripDetails?.estimatedTimeOfDeparture
                    ).getLabel(contentResolver, dateResolver)
                    contentResolver.getString(
                            R.string.HOME_STANDARD_CHECK_OUT_TIME_FORMAT,
                            checkoutTime
                    )
                }
            }

    private fun sendDisplayFullProgressLoaderEvent(isVisible: Boolean) {
        sendEvent(HomeEvents.DisplayFullScreenProgressLoader(isVisible))
    }

    /**
     * Function to navigate to the offer details screen.
     * If the url is a deep link, navigate via web controller.
     * If the url is a web url with params, convert it to a deep link and navigate via web controller.
     * Otherwise, navigate to the offer details screen with the offer id.
     */
    private fun sendNavigateToOfferDetailsEvent(url: String, offerId: String) {
        viewModelScope.launch {
            val isMbopLocationFlagEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MBOP_LOCATION_DEEPLINK_FEATURE
            )
            when {
                isMbopLocationFlagEnabled && DeepLinkUtils.isDeepLink(url) -> {
                    sendEvent(HomeEvents.NavigateToWeb(url))
                }

                isMbopLocationFlagEnabled && DeepLinkUtils.hasParams(url) -> {
                    sendEvent(HomeEvents.NavigateToWeb(mbopUtils.convertWebUrlToDeepLink(url)))
                }

                else -> sendEvent(HomeEvents.NavigateToOfferDetails(offerId, analytics.pageName()))
            }
        }
    }

    /**
     * Util function for loading various property info from different spots in HomeViewModel
     */
    private suspend fun loadPropertyInfo(propertyCode: String) =
            propertyRepository.getPropertyInformation(propertyCode)
                    .observeProperty()
                    .filterTerminalValues()
                    .first()
                    .value()

    /**
     * Collect and load user info and rewards and then call DEM as a result of those items.
     */
    private fun loadUserInfo() = viewModelScope.launch {
        // Lets fetch the content from remote/cache
        // Fetch User info
        val userInfo = userRepository.userInfo.observeUser()
            .filter { it.isSuccess }
            .addTransactionTimerProperty(HomeScreen.TRANSACTION, PROPERTY_TIMER_USER_INFO)
            .filterTerminalValues()
            .distinctUntilChanged()
        // Fetch User's rewards info
        val userRewards = userRepository.rewards.observeUser()
            .filter { it.isSuccess }
            .addTransactionTimerProperty(HomeScreen.TRANSACTION, PROPERTY_TIMER_USER_REWARDS)
            .filterTerminalValues()
            .distinctUntilChanged()

        val promotionId = loyaltySharedPrefs.getString(
                SharedPreferenceConstants.LoyaltyPrefs.Keys.REGISTERED_PROMOTION,
                null
        )
        val freeNightEnable = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.FREE_NIGHT_AWARDS)
        combine(
                userInfo,
                userRewards,
                promotionsFlow,
        ) { user, rewards, promotions ->
            val daysSinceJoining = rewards.value()?.daysSinceJoining(dateResolver).getOrDefault()
            val bookingModel = bookingRepository.booking().first()
            homeViewState = homeViewState.copyFrom(
                    user = user.value(),
                    rewards = rewards.value(),
                    promotions = promotions.value(),
                    searchModel = bookingModel.staging,
                    daysSinceJoining = daysSinceJoining,
                    promotionId = promotionId,
                    freeNightEnable = freeNightEnable,
                    maxSelectableRates = maximumSelectableRateCodes(configRepository)
            )
        }.collect {
            //we have enough info to build header
            addSearchHubTile()
            if (flexibleLineupFeatureFlag) {
                loadFlexibleLineup()
            } else {
                // Make calls for DEM using default lineup
                loadDEMTiles()
            }
            // Always load cobrand
            loadCoBrandTile()
        }
    }

    /**
     * Loads the flexible lineup from Target and renders each content lane in the order specified.
     * If no lineup is returned, the existing default lineup is used
     */
    private suspend fun loadFlexibleLineup() {
        val flexibleLineupData = flexibleLineupRepository
                .getFlexibleLineup(homeViewState.getFlexibleLineupTargetNamesWithParams())
                .observeFlexibleLineup()
                .filterTerminalValues()
                .first().value()

        flexibleLineupData.let {
            // Load all content lanes using a lineUpOffset of FLEX_LINEUP_POSITION_OFFSET
            var flexibleLineupPosition = FLEX_LINEUP_POSITION_OFFSET
            // The following lineup items are not included in the DEM Content lanes
            it?.lineup?.forEach { lineupData ->
                if (lineupData.layoutHint.contains(
                            FlexibleLineupItem.RECENTLY_VIEWED.value,
                            ignoreCase = true
                    )
                ) {
                    loadRecentlyViewed(lineupData.laneTitle, flexibleLineupPosition)
                }
                if (lineupData.layoutHint.contains(
                            FlexibleLineupItem.PROMO_CENTRAL.value,
                            ignoreCase = true
                    )
                ) {
                    loadPromotions(lineupData.laneTitle, flexibleLineupPosition)
                }
                if (lineupData.layoutHint.contains(
                            FlexibleLineupItem.PRIMARY_OFFERS.value,
                            ignoreCase = true
                    )
                ) {
                    loadPrimaryOffers(lineupData.laneTitle, flexibleLineupPosition)
                }
                flexibleLineupPosition++
            }
        }

        // Load all DEM Content lanes included in the lineup
        loadDEMTiles(flexibleLineupData?.lineup, flexibleLineupData?.analyticsCategory)
    }

    /**
     * Call Adobe with the appropriate DEM content. This is all DEM for home minus CoBrand
     * which is called separately since it requires additional api calls and is not required.
     *
     * @param flexibleLineup - the flexible lineup used to determine the position of each content
     * lane. This is optional, and will default to null if not provided.
     * @param flexibleLineupAnalyticsCategory - an analytics category used in buildHomeHeroItem to
     * track the lineup loaded
     */
    private fun loadDEMTiles(
            flexibleLineup: List<FlexibleLineupModel.LineupData>? = null,
            flexibleLineupAnalyticsCategory: String? = ""
    ) {
        if (flexibleLineup.isNullOrEmpty()) {
            loadRecentlyViewed()
            loadPromotions()
            loadPrimaryOffers()
        }

        if (demJob != null) {
            return //prevent DEM from re-running when its already ran.
        }

        demJob = viewModelScope.launch {
            CrashReporter.startTransactionTimerProperty(
                    HomeScreen.TRANSACTION, HomeScreen.PROPERTY_TIMER_DEM_CONTENT
            )
            // Filter out the unused Hero
            val demList = if (flexibleLineup.isNullOrEmpty()) {
                homeViewState.getDEMTargetNamesWithParams()
            } else {
                homeViewState.getFlexibleLineupDEMTargetNamesWithParams(flexibleLineup)
            }
            var hasForceUpdated = false
            demRepository.fetchDynamicContent(
                    demList = demList,
                    cachePolicy = homeDEMRefreshPolicy(),
                    targetExpPolicy = homeDEMExpirePolicy(),
            ).collect { demResponse ->
                // In the case where the user has the legacy hero cached, force update
                val heroData = demResponse.value()
                        ?.firstOrNull { it.adobeTargetKey == TargetMbox.Home.TARGET_KEY_HOME_HERO.mbox }
                if (heroData == null && !hasForceUpdated) {
                    demRepository.getDynamicContent(demList).forceUpdate()
                    hasForceUpdated = true
                } else {
                    demResponse.takeIf { it.isSuccess }?.value()?.let {
                        it.filterNotNull().forEach { demModel ->
                            // Based on the adobe target key, find the corresponding FlexibleLineupItem value and its title
                            val itemName = FlexibleLineupItem.entries.find { item ->
                                item.targetMbox?.mbox == demModel.adobeTargetKey
                            }?.value
                            buildDEMItemSections(
                                    demModel,
                                    flexibleLineup.getFlexibleLineupItemTitle(
                                            itemName = itemName
                                    ),
                                    flexibleLineupAnalyticsCategory = flexibleLineupAnalyticsCategory
                            )?.let { section ->
                                addSection(
                                        flexibleLineup.getFlexibleLineupItemPosition(
                                                itemName = itemName,
                                                defaultPosition = demModel.position
                                        ),
                                        section
                                )
                            }
                        }
                    }
                }
                CrashReporter.endTransactionTimerProperty(
                        HomeScreen.TRANSACTION, HomeScreen.PROPERTY_TIMER_DEM_CONTENT
                )
            }
        }
    }

    /**
     * Call Adobe with the appropriate CoBrand content. This is just cobrand is and is called
     * isolated as it requires additional hits that home doesn't need as a whole.
     */
    private fun loadCoBrandTile() {
        if (coBrandJob != null) {
            return //prevent DEM from re-running when its already ran.
        }

        coBrandJob = viewModelScope.launch {
            CrashReporter.startTransactionTimerProperty(
                    HomeScreen.TRANSACTION, PROPERTY_TIMER_COBRAND_CONTENT
            )
            val coBrandResponse = coBrandRepository.loadCoBrandContent(
                target = TargetMbox.Home.TARGET_KEY_HOME_SMALL_CREDITCARD,
                filterEmptyResult = true
            )

            CrashReporter.endTransactionTimerProperty(
                    HomeScreen.TRANSACTION, PROPERTY_TIMER_COBRAND_CONTENT
            )
            coBrandResponse.takeIf { it.isSuccess }?.value()?.let { coBrandModel ->
                buildDEMItemSections(coBrandModel)?.let {
                    addSection(coBrandModel.position, it)
                }
            }
        }
    }

    /**
     * Loads Primary Offers from Adobe and displays a lane with results containing a headlineText,
     * an imageURL, and a destinationURL. Uses demModel's position to sort the results within the
     * content lane and sets the home position as POSITION_HOME_PRIMARY_OFFERS.
     *
     * @param laneTitle used for flexible lineup, the title of the content lane to display
     * @param indexWithinHomeLineup for flexible lineups, the index of which to display this content lane
     */
    private fun loadPrimaryOffers(laneTitle: String? = null, indexWithinHomeLineup: Int? = null) {
        if (demPrimaryOffersJob != null) {
            return //prevent primary offers from re-running when its already ran.
        }
        val primaryOffersDemList = homeViewState.getPrimaryOffersTargetNamesWithParams()

        demPrimaryOffersJob = viewModelScope.launch {
            demRepository.fetchDynamicContent(
                    demList = primaryOffersDemList,
                    cachePolicy = homeDEMRefreshPolicy(),
                    targetExpPolicy = homeDEMExpirePolicy(),
            ).collect { demResponse ->
                val validPrimaryOffersList: ArrayList<DEMContent> = ArrayList()
                demResponse.takeIf { it.isSuccess }?.value()?.let {
                    it.sortedBy { primaryOffersList -> primaryOffersList.position }.filterNotNull()
                            .forEach { demModel ->
                                val validPrimaryOffer =
                                        demModel.demContentList.filter { primaryOfferDemContent ->
                                            primaryOfferDemContent.destinationUrl.isNotEmpty() &&
                                                    primaryOfferDemContent.headLineText.isNotEmpty() &&
                                                    primaryOfferDemContent.imageUrl.isNotEmpty()
                                        }
                                if (validPrimaryOffer.isNotEmpty()) {
                                    validPrimaryOffersList.addAll(validPrimaryOffer)
                                }
                            }
                }

                if (validPrimaryOffersList.isNotEmpty()) {
                    addSection(
                            indexWithinHomeLineup ?: TargetMbox.POSITION_HOME_PRIMARY_OFFERS,
                            HomeUISection.PrimaryOffersCarousel(
                                    buildStandardCardCarousel(
                                            validPrimaryOffersList,
                                            CarouselBaseTileListItem.TileItemType.HOME_PRIMARY_OFFERS,
                                            title = laneTitle
                                    )
                            )
                    )
                }
            }
        }
    }

    /**
     * Generic Policies for Home caching and expiration
     */
    private fun homeDEMExpirePolicy(): ExpiryPolicy<List<BaseModel>> =
            { models -> expiryCheckCachePolicy(models, CACHE_EXP_ONE_WEEK) }

    private fun homeDEMRefreshPolicy(): ExpiryPolicy<List<BaseModel>> =
            { models -> expiryCheckCachePolicy(models, CACHE_EXP_TEN_MINUTES) }

    /**
     * Build and collect promotions data.
     *
     * @param laneTitle used for flexible lineup, the title of the content lane to display
     * @param indexWithinHomeLineup for flexible lineups, the index of which to display this content lane
     */
    private fun loadPromotions(
            laneTitle: String? = null,
            indexWithinHomeLineup: Int? = TargetMbox.POSITION_HOME_PROMO_CENTRAL
    ) = viewModelScope.launch {
        promotionsFlow.firstOrNull()?.let { state ->
            val promotions = state.value()

            promotions?.let {
                val filterPromotions = promotions.promotions
                        .filter { it.promotionState.isNewPromotion() }

                val registeredPromotions = promotions.promotions
                        .filter { it.promotionState.isRegisteredPromotion() }

                homeViewState = homeViewState.copy(newPromotions = filterPromotions)

                addPromotionsTile(
                        laneTitle,
                        indexWithinHomeLineup
                                ?: TargetMbox.POSITION_HOME_PROMO_CENTRAL
                )

                // Store the registered promotion in shared pref, which is used by all mboxes
                registeredPromotions.let {
                    loyaltySharedPrefs.edit {
                        putString(
                                SharedPreferenceConstants.LoyaltyPrefs.Keys.REGISTERED_PROMOTION,
                                it.firstOrNull()?.promotionId
                        )
                    }
                }
            }
        }
    }

    /**
     * Load Active trips to see if any are eligible to display to the user on Home
     */
    private fun loadActiveTrips() = viewModelScope.launch {
        tripsRepository.getTrips(
                TripStatus.ACTIVE
        ).observeTrips().filterTerminalValues().collectLatest { loadingState ->
            val tripsModel = loadingState.value() ?: return@collectLatest

            //only active trips where current device date is between start and end date.
            val activeTrips = tripsModel.trips.filter { trip ->
                DateUtils.isActiveTrip(
                        dateResolver.genericDateParse(trip.startDate),
                        dateResolver.genericDateParse(trip.endDate)
                )
            }.sortedBy { trip -> trip.startDate }

            val activeConfirmationNumbers = activeTrips.map { trip -> trip.confirmationNumber }

            if (activeConfirmationNumbers.isNotEmpty()) {
                tripsRepository.getTripDetails(activeConfirmationNumbers)
                        .observeTripDetailsList()
                        .filterTerminalValues()
                        .collectLatest { tripDetails ->
                            tripDetails.value()?.let { tripDetails ->
                                observeActiveMobileKeys(tripDetails)
                                tripDetails.loadTripToDisplay(activeTrips)
                            }
                        }
            } else {
                // We remove this tile if there are no active confirmation numbers and we reset the active trip to avoid any unintended consequences
                homeViewState = homeViewState.copy(
                        activeTrip = null
                )
                removeSection(TargetMbox.POSITION_HOME_IN_STAY_TRIP)
            }
        }
    }

    /**
     * Observe for downloaded mobile keys for active trips. If a new Mobile Key is downloaded,
     * set the trip updates to the key ready message.
     */
    private fun observeActiveMobileKeys(activeTripDetails: List<TripDetailsModel>) {
        activeMobileKeyJob?.cancel()
        cachedMobileKeys = null
        // Maps migrated CN to the old marsha CN
        val confirmationNumberMap: Map<String, String> = activeTripDetails.associateBy(
            keySelector = { it.orderTransactionTripId() },
            valueTransform = { it.confirmationNumber }
        )
        val migratedConfirmationNumbers = confirmationNumberMap.keys.toList()
        activeMobileKeyJob = viewModelScope.launch {
            mobileKeyRepository.getMobileKeysDownloaded(migratedConfirmationNumbers).collect { keys ->
                cachedMobileKeys?.let { previousMKs ->
                    keys.filter { !previousMKs.contains(it) }.forEach { roomKey ->
                        // Room Key will always use migrated CN if available
                        val migratedConfirmationNumber = roomKey.confirmationNumber
                        val oldCN = confirmationNumberMap.getOrDefault(
                            migratedConfirmationNumber,
                            defaultValue = migratedConfirmationNumber
                        )
                        // Trip updates still relies on non-migrated CN
                        tripsRepository.setMobileKeyReadyForTripUpdates(oldCN)
                    }
                }
                cachedMobileKeys = keys
            }
        }
    }

    /**
     * Called after Active Trips are loaded. This function checks the active trips to see which one
     * if any should be displayed to the user based on Trip Priority.
     */
    private suspend fun List<TripDetailsModel>.loadTripToDisplay(activeTrips: List<Trip>) {
        val homeTripTypes = HomeTripType.entries.sortedBy { it.priority }
        val keyDownloadedMap: Map<String, Boolean> = this.associateBy(
                keySelector = { detail -> detail.confirmationNumber },
                valueTransform = { detail ->
                    mobileKeyRepository.keyForConfirmationNumber(
                            detail.confirmationNumber
                    ) != null
                }
        )

        this.mapNotNull { details ->
            homeTripTypes.firstOrNull { tripType ->
                tripType.detailMatcher(
                        details, keyDownloadedMap.getOrDefault(
                        details.confirmationNumber, false
                )
                )
            }?.let {
                it to details
            }
        }.minByOrNull { it.first.priority }?.let { (tripType, tripDetails) ->
            val activeTrip =
                activeTrips.firstOrNull { it.confirmationNumber.equals(tripDetails.confirmationNumber, true) }
                    ?: return
            if ((activeTrip != homeViewState.activeTrip?.activeInStayTrip) || tripType != homeViewState.activeTrip?.tripType) {
                setActiveTripToDisplay(
                        activeTrip,
                        tripType,
                        tripDetails,
                )
            }
        }
    }

    /**
     * Sets the active trip to the display.
     * @param activeTrip The active trip
     * @param activeTripType The HomeTripType associated with the active trip
     * @param activeTripDetails The trip details for the active trip
     */
    private suspend fun setActiveTripToDisplay(
            activeTrip: Trip,
            activeTripType: HomeTripType,
            activeTripDetails: TripDetailsModel,
    ) {
        // we have a newly loaded trip that we want to display. If its the same as before,
        // we don't care to proceed as its already displaying
        homeViewState = homeViewState.copy(
                activeTrip = HomeViewState.HomeActiveTrip(
                        tripType = activeTripType,
                        tripDetails = activeTripDetails,
                        activeInStayTrip = activeTrip
                )
        )

        val propertyInfoModel = loadPropertyInfo(activeTrip.propertyCode)

        homeViewState = homeViewState.copy(
                activeTrip = homeViewState.activeTrip?.copy(tripProperty = propertyInfoModel)
        )
        homeViewState.activeTrip?.let { homeActiveTrip ->
            val subtitle = getActiveTripSubtitleText(homeActiveTrip).orEmpty()
            val title = when {
                isCheckInRefreshEnabled && homeActiveTrip.tripType == HomeTripType.CHECK_IN_ELIGIBLE ->
                    contentResolver.getString(R.string.HOME_CHECK_IN_REFRESH_TITLE)

                else -> homeActiveTrip.tripType.titleTextResId.let { titleTextResId ->
                    contentResolver.getString(titleTextResId)
                }
            }

            val tripInfo = HomeUISection.Trip(
                    brandCode = homeActiveTrip.tripProperty?.brandCode,
                    type = homeActiveTrip.tripType,
                    title = title,
                    subtitle = subtitle,
            )
            addSection(TargetMbox.POSITION_HOME_IN_STAY_TRIP, tripInfo)
        }
    }

    /**
     * Collects recently viewed items and displays them to the user
     *
     * @param laneTitle used for flexible lineup, the title of the content lane to display
     * @param indexWithinHomeLineup for flexible lineups, the index of which to display this content lane
     */
    private fun loadRecentlyViewed(
            laneTitle: String? = null,
            indexWithinHomeLineup: Int? = null
    ) = viewModelScope.launch {
        recentViewedRepository.buildRecentlyViewedCarousel(
                laneTitle = laneTitle,
                actions = this@HomeViewModel
        ).collectLatest {
            addSection(indexWithinHomeLineup ?: TargetMbox.POSITION_HOME_RECENTLY_VIEWED, HomeUISection.Carousel(it))
        }
    }

    private fun loadNoticeBanner() = viewModelScope.launch {
        val targetResponse = noticeService.fetchNoticeContent(isMemberContentRequired = true).first()
        when (targetResponse) {
            is LoadingState.Success -> {
                val homeNoticeItem = targetResponse.value.firstOrNull()?.contentList?.firstOrNull()
                if (homeNoticeItem != null && !noticeStatusRepository.isNoticeCanceled(homeNoticeItem, true)) {
                    currentHomeNoticeItem = homeNoticeItem
                    addSection(
                        key = TargetMbox.POSITION_HOME_NOTICE_BANNER,
                        section = HomeUISection.NoticeBanner(HomeNoticeUIState.from(homeNoticeItem))
                    )
                }
            }

            is LoadingState.Error -> Unit

            is LoadingState.Loading -> Unit
        }
    }

    private fun homeHeroTileItem() =
            (currentState.sections[TargetMbox.POSITION_HOME_HERO] as? HomeUISection.HomeHeroWrapper)?.item

    private fun addSection(
            key: Int,
            section: HomeUISection
    ) {
        updateState {
            val newSections = (sections + (key to section)).toSortedMap()
            val loadingCompleted = newSections.containsKey(TargetMbox.POSITION_HOME_HEADER) &&
                newSections.containsKey(TargetMbox.POSITION_HOME_HERO)
            copy(sections = newSections, loading = !loadingCompleted)
        }
        if (key == TargetMbox.POSITION_HOME_HERO) {
            hasHomeHeroSectionAdded = true
        }
    }

    private fun removeSection(
            key: Int
    ) {
        updateState {
            copy(sections = (sections - key).toSortedMap())
        }
    }

    /**
     * Function to kick of the loading of WishList so that that it is hopefully ready by the time
     * the user clicks on WishList tab. This result is not used here on home VM and only
     * exists here to help it load smoother on WishList tab.
     *
     * Note, since this is a .First it will actually only fire a network call one time ever.
     * The WishList call has an expiration of none, so when this call runs a .first we will receive
     * our result back and then the scope is cancelled before the refresh logic triggers a network
     * call.
     */
    private fun preLoadWishList() = viewModelScope.launch {
        wishListFeatureFlag =
                featureFlagRepository.isFlagEnabled((FeatureFlagEntry.MRT_WISHLIST_FEATURE))
        if (wishListFeatureFlag) {
            wishlistRepository.userWishlist.observeUserWishlist().filterTerminalValues()
                    .filterSignedIn(authManager).first()
        }
    }

    /**
     *  old ticket : https://marriottcloud.atlassian.net/browse/APP-19613
     *
     *  for https://marriottcloud.atlassian.net/browse/CNAPP-1731
     *  we removed Android_AccountLoyaltyArc_Dev this mbox.
     *  mbox name is required for DEMParameter, so this method also could be removed as we removed setMbox()
     *  mark this method as Deprecated firstly
     */
    @Deprecated("MBOX Android_AccountLoyaltyArc_Dev was removed")
    private fun sendLoyaltyArcAdobeSignal() {
        // We terminate the function early as we only need to send the signal once
        // This function is only called once all earlier APIs are completed so
        // this needs to be called in the combine...collect...
        if (hasLoyaltyArcSignalPublished) return

        viewModelScope.launch {
            hasLoyaltyArcSignalPublished = true
            val wishlistResultJob = async { isWishlistCreated() }
            val marketConsentResultJob = async { isMarketingConsentGiven() }
            val recentlyViewedPropResultJob = async { getRecentlyViewedProperty() }
            val gPCPreferenceSelectedResultJob = async { isGPCPreferenceSelected() }
            val lastPointsActivityResultJob = async { getLastPointActivity() }
            val promotionResultJob = async { getActivePromotions() }

            val wishlistResult = wishlistResultJob.await()
            val marketConsentResult = marketConsentResultJob.await()
            val recentlyViewedPropResult = recentlyViewedPropResultJob.await()
            val gPCPreferenceSelectedResult = gPCPreferenceSelectedResultJob.await()
            val lastPointsActivityResult = lastPointsActivityResultJob.await()
            val promotionResult = promotionResultJob.await()

            val builderUtil = fun(result: String?): String? =
                    result.takeIf { !it.isNullOrEmpty() }

            val builder = DEMParameter.Builder()

            builderUtil(wishlistResult)?.let {
                builder.addWishlistCreatedProperty(it)
            }
            builderUtil(marketConsentResult)?.let {
                builder.addUserMarketConsentProperty(it)
            }
            builderUtil(recentlyViewedPropResult)?.let {
                builder.addRecentlyViewedProperty(it)
            }
            builderUtil(gPCPreferenceSelectedResult)?.let {
                builder.addGPCPreferenceProperty(it)
            }
            builderUtil(lastPointsActivityResult)?.let {
                builder.addLastPointActivityProperty(it)
            }
            builderUtil(promotionResult)?.let {
                builder.addActivePromotionsProperty(it)
            }
            homeViewState.userRewards?.let {
                builder.addTargetProperty(
                        Consumer.KEY_MRT_MEMBER_LEVEL,
                        RewardLevelTypes.getRewardsLevel(it.currentLevelType).name
                )
            }
            homeViewState.userPromotions?.let {
                builder.addPromotionsParams(it)
            }
            demRepository.fetchDynamicContent(builder.build()).first()
        }
    }

    /**
     * For UI click event + AA tracking
     */
    fun onSearchHubExpandOrCollapse(isCollapsed: Boolean) {
        updateSearchHubCollapsed(!isCollapsed)
        analytics.searchHubTracking(
            if (isCollapsed) "ExpandClick" else "CollapseClick",
            if (isCollapsed) "Expand" else "Collapse"
        )
    }

    fun updateSearchHubCollapsed(collapsed: Boolean) {
        homeViewState = homeViewState.copy(
            isSearchHubCollapsed = collapsed
        )
        addSearchHubTile()
    }
}

/**
 * Get the position of the item to be staged, considering the flexible lineup. If there is no
 * flexible lineup, then the dem model's default position is returned. The lineup offset is set
 * to 4 to account for the following items that have fixed positions:
 * 0. Hero [HomeHeroTileItem]
 * 1. Header [HomeHeaderTileItem]
 * 2. Trip [HomeTripTileItem]
 * 3. Cobrand [CoBrandLoyaltyOfferItem]
 *
 * @param itemName The name of the flexible lineup item
 * @param defaultPosition The fallback position if there is no flexible lineup or is not found
 */
private fun List<FlexibleLineupModel.LineupData>?.getFlexibleLineupItemPosition(
        itemName: String?,
        defaultPosition: Int
): Int {
    return if (isNullOrEmpty()) {
        defaultPosition
    } else {
        itemName?.let {
            val index = this.indexOfFirst {
                it.layoutHint.contains(itemName, ignoreCase = true)
            }
            if (index == -1) {
                defaultPosition
            } else {
                index.plus(HomeViewModel.FLEX_LINEUP_POSITION_OFFSET)
            }
        } ?: defaultPosition
    }
}

/**
 * Returns potential title from the flexible lineup
 *
 * @param itemName to return title for
 * @return optional title of the lineup tile
 */
private fun List<FlexibleLineupModel.LineupData>?.getFlexibleLineupItemTitle(
        itemName: String?
): String? {
    if (!isNullOrEmpty() && !itemName.isNullOrEmpty()) {
        this.forEach {
            if (it.layoutHint.contains(itemName, ignoreCase = true)) {
                return it.laneTitle
            }
        }
    }

    return null
}
