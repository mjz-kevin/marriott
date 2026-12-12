package com.marriott.mrt.v10.features.home.sub_features.home_signed_out_state.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.core.vm.launchIO
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils
import com.marriott.mrt.v10.core.location.LocationSuccess
import com.marriott.mrt.v10.core.networking.dem.response.TargetResponse
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationModel
import com.marriott.mrt.v10.core.persistence.models.booking.RoomRateModel
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.persistence.models.dem.getContentListOrNull
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.filter.FilterSortOrder
import com.marriott.mrt.v10.core.persistence.models.search.AreaModel
import com.marriott.mrt.v10.core.persistence.models.search.CategoryModel
import com.marriott.mrt.v10.core.persistence.models.search.LocationModel
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_ONE_WEEK
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_TEN_MINUTES
import com.marriott.mrt.v10.core.repositories.ExpiryPolicy
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMContentRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.expiryCheckCachePolicy
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.filter.FilterRepository
import com.marriott.mrt.v10.core.repositories.home_search_hub_coach.HomeSearchHubCoachRepository
import com.marriott.mrt.v10.core.repositories.ratetype.RateTypeRepository
import com.marriott.mrt.v10.core.repositories.search.RecentBookingSearchRepository
import com.marriott.mrt.v10.core.util.MbopUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalListValues
import com.marriott.mrt.v10.features.booking.common.MGPSearchUtils.maximumSelectableRateCodes
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_POINTS
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_STANDARD
import com.marriott.mrt.v10.features.common.location.LocationService
import com.marriott.mrt.v10.features.home.inapp_notice.HomeNoticeItem
import com.marriott.mrt.v10.features.home.inapp_notice.HomeNoticeService
import com.marriott.mrt.v10.features.home.inapp_notice.HomeNoticeStatusRepository
import com.marriott.mrt.v10.features.home.inapp_notice.HomeNoticeUIState
import com.marriott.mrt.v10.features.home.view_model.HomeUISection
import com.marriott.mrt.v10.features.home.view_model.adapter_model.HomeHeroActions
import com.marriott.mrt.v10.features.home.view_model.adapter_model.toHomeHeroTileItem
import com.marriott.mrt.v10.features.home.view_model.prefillForSearchHub
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.base.CarouselBaseTileListItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.toCoBrandLoyaltyOfferItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.toStandardCardItems
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeSignedOutViewModel @Inject constructor(
    private val authManager: AuthManager,
    private val bookingRepository: BookingRepository,
    private val analytics: HomeSignedOutAnalytics,
    private val featureFlagRepository: FeatureFlagRepository,
    private val filterRepository: FilterRepository,
    private val recentBookingSearchRepository: RecentBookingSearchRepository,
    private val contentResolver: MRTContentResolver,
    private val dateResolver: MRTDateResolver,
    private val tripsContentProvider: TripsContentProvider,
    private val locationService: LocationService,
    private val configRepository: ConfigRepository,
    private val demRepository: DEMContentRepository,
    private val mbopUtils: MbopUtils,
    private val searchHubCoachRepository: HomeSearchHubCoachRepository,
    private val rateTypeRepository: RateTypeRepository,
    private val noticeService: HomeNoticeService,
    private val noticeStatusRepository: HomeNoticeStatusRepository
) : MarriottBaseViewModel<HomeSignedOutUIState, HomeSignedOutEvents>(analytics),
    HomeHeroActions {

    private var signedOutViewState = HomeSignedOutViewState()
    private var searchAfterFetchedLocation = false

    private var currentHomeNoticeItem: HomeNoticeItem? = null

    val searchHubCoachPersisted: Boolean
        get() = searchHubCoachRepository.isHomeSearchHubCoachDisplayed()

    init {
        viewModelScope.launch {
            initializeBookingSelections()
            //call AJO Page view on VM creation as requirement is to call only once per app session
            analytics.trackAJOPageOpen()
        }
        loadSearchInfo()
        loadNoticeBanner()
    }

    fun isSignIn(): Boolean = authManager.isUserSignedIn()

    private fun initializeBookingSelections() = viewModelScope.launch {
        bookingRepository.booking().distinctUntilChangedBy {
            it.staging.hashCode() + it.reservation.isExistingReservation().hashCode()
        }.collectLatest { booking ->
            if (bookingRepository.hasBookingCleared()) {
                val bookingModel = bookingRepository.booking().first().copy(
                    staging = signedOutViewState.searchModel.prefillForSearchHub(
                        contentResolver = contentResolver,
                        chinaCityList = locationService.getChinaCityList(),
                        locationPermissionGranted = !locationService.needsLocationPermissions(),
                        defaultRates = rateTypeRepository.getDefaultRates()
                    )
                )
                bookingRepository.updateBooking { bookingModel }
            } else {
                val prefilledStaging = booking.staging.prefillForSearchHub(
                    contentResolver = contentResolver,
                    chinaCityList = locationService.getChinaCityList(),
                    locationPermissionGranted = !locationService.needsLocationPermissions(),
                    defaultRates = rateTypeRepository.getDefaultRates()
                )
                val searchModel = signedOutViewState.searchModel.copy(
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
                signedOutViewState = signedOutViewState.copy(
                    searchModel = searchModel,
                    isMaximumSpecialRatesSelected = isMaximumSpecialRatesSelected
                )
                updateArea(prefilledStaging.area)
                addSearchHubTile()
            }
        }
    }

    override fun buildInitialState() = HomeSignedOutUIState(
        isFirstSignIn = authManager.isFirstSignIn
    )

    private fun loadSearchInfo() = viewModelScope.launch {
        val recentBookingSearchFlow = recentBookingSearchRepository.getRecentBookingSearchesFlow()
        recentBookingSearchFlow.collect { recentSearchList ->
            // CNAPP-5254 Recent searches do not persist MBOP offers. Keep the in-progress offer on staging
            // so a home restore cannot drop it before the user reaches RLM.
            val existingOffer = bookingRepository.booking().first().staging.area.offer
            // Fetch all the dynamic Content
            val freshBooking = bookingRepository.getFreshBooking()
            val searchModel = recentSearchList.firstOrNull()
                ?.toBookingSearchModel(
                    existing = freshBooking.staging,
                    existingOffer = existingOffer
                ) ?: freshBooking.staging
            val bookingModel = bookingRepository.booking().first().copy(
                staging = searchModel.prefillForSearchHub(
                    contentResolver = contentResolver,
                    chinaCityList = locationService.getChinaCityList(),
                    locationPermissionGranted = !locationService.needsLocationPermissions(),
                    defaultRates = rateTypeRepository.getDefaultRates()
                )
            )
            bookingRepository.updateBooking { bookingModel }

            signedOutViewState = signedOutViewState.copyFrom(
                searchModel = bookingModel.staging,
                maxSelectableRates = maximumSelectableRateCodes(configRepository)
            )
            addSearchHubTile()
        }
    }

    private fun loadNoticeBanner() = viewModelScope.launch {
        val targetResponse = noticeService.fetchNoticeContent(isMemberContentRequired = false).first()
        when (targetResponse) {
            is LoadingState.Success -> {
                val homeNoticeItem = targetResponse.value.firstOrNull()?.contentList?.firstOrNull()
                if (homeNoticeItem != null && !noticeStatusRepository.isNoticeCanceled(homeNoticeItem, false)) {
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

    fun onNoticeHyperlinkClick(url: String) {
        sendEvent(HomeSignedOutEvents.NavigateToWeb(url))
    }

    fun onNoticeCtaClick(url: String) {
        sendEvent(HomeSignedOutEvents.NavigateToWeb(url))
    }

    fun onNoticeClose() {
        removeSection(TargetMbox.POSITION_HOME_NOTICE_BANNER)
        currentHomeNoticeItem?.let {
            noticeStatusRepository.setNoticeCanceled(it, false)
        }
    }

    fun defaultHeroContentLoaded(response: TargetResponse) {
        val item = response.toHomeHeroTileItem(analytics)
        addSection(TargetMbox.POSITION_HOME_HERO, HomeUISection.HomeHeroWrapper(item))
    }

    private suspend fun buildDEMItemSections(
        model: DEMModel
    ): Pair<Int, HomeUISection>? {
        var key = -1
        val item: HomeUISection? = when (model.adobeTargetKey) {
            TargetMbox.Home.TARGET_KEY_HOME_HERO.mbox -> {
                key = TargetMbox.POSITION_HOME_HERO
                model.getContentListOrNull()?.firstOrNull()?.let { contentItem ->
                    signedOutViewState = signedOutViewState.copy(heroDEMItem = contentItem)
                    buildHomeHeroItem()
                }?.takeIf { it.contentType != null }?.let {
                    HomeUISection.HomeHeroWrapper(it)
                }
            }

            TargetMbox.Home.TARGET_KEY_GUEST_HOME_SMALL_CREDITCARD.mbox -> {
                key = model.position
                val demContent = model.demContentList.firstOrNull()
                addLoyaltyOffer(demContent)?.let {
                    HomeUISection.Legacy(it)
                }
            }

            TargetMbox.Home.TARGET_KEY_HOME_RECOMMEND_FOR_YOU.mbox -> {
                key = TargetMbox.POSITION_HOME_PRIMARY_OFFERS
                val validPrimaryOffer = model.demContentList.filter { content -> content.isOfferContentValid() }
                if (validPrimaryOffer.isNotEmpty()) {
                    HomeUISection.PrimaryOffersCarousel(
                        buildStandardCardCarousel(
                            model = validPrimaryOffer,
                            carouselType = CarouselBaseTileListItem.TileItemType.HOME_PRIMARY_OFFERS,
                        )
                    )
                } else {
                    null
                }
            }

            else -> null
        }

        if (item == null) {
            val map = mutableMapOf<String, Any>("path" to "HomeSignedOutViewModel")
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

        return if (key != -1 && item != null) Pair(key, item) else null
    }

    private fun addLoyaltyOffer(demContent: DEMContent?) =
        demContent?.toCoBrandLoyaltyOfferItem(
            formattedUrl = demContent.destinationUrl,
            analytics = analytics,
            ribbonColorResourceId = R.color.member_middle
        ) {
            it.destinationUrl?.let { url ->
                if (url.isNotEmpty()) {
                    sendEvent(HomeSignedOutEvents.NavigateToCoBrandWeb(url))
                }
            }
        }

    private suspend fun buildHomeHeroItem() = signedOutViewState.heroDEMItem?.let { demContent ->
        val categorySearchList = if (demContent.layoutHint == "hero_AltSearchBottom") {
            loadCategorySearch()
        } else {
            emptyList()
        }

        demContent.toHomeHeroTileItem(
            layoutHint = demContent.layoutHint,
            categorySearchList = categorySearchList,
            analytics = analytics,
            flexibleLineupAnalyticsCategory = null
        ) {}
    }

    /**
     * Load the category search data from Target. Returns the demContentList or empty if
     * no data was returned.
     */
    private suspend fun loadCategorySearch() = demRepository.fetchDynamicContent(
        demList = listOf(
            DEMParameter.Builder()
                .setMbox(TargetMbox.Home.TARGET_KEY_HOME_CATEGORY_SEARCH)
                .build()
        ),
        cachePolicy = homeDEMRefreshPolicy(),
        targetExpPolicy = homeDEMExpirePolicy(),
    ).filterTerminalListValues().first().value()?.firstOrNull()?.demContentList.orEmpty()

    fun loadContentFromMBOX() {
        var hasForceUpdated = false
        getSignedOutTargetNames().forEach { parameter ->
            viewModelScope.launch {
                demRepository.fetchDynamicContent(parameter, homeDEMRefreshPolicy(), homeDEMExpirePolicy())
                    .collect { demResponse ->
                        val isHomeHeroMbox = parameter.targetName == TargetMbox.Home.TARGET_KEY_HOME_HERO.mbox
                        if (isHomeHeroMbox) {
                            val heroData = demResponse.value()?.firstOrNull()
                            if (heroData == null && !hasForceUpdated) {
                                demRepository.getDynamicContent(listOf(parameter)).forceUpdate()
                                hasForceUpdated = true
                                return@collect
                            }
                        }
                        demResponse.takeIf { it.isSuccess }?.value()?.let {
                            it.forEach { demModel ->
                                buildDEMItemSections(demModel)?.let { result ->
                                    addSection(result.first, result.second)
                                }
                            }
                        }
                    }
            }
        }
    }

    private fun getSignedOutTargetNames() = listOf(
        DEMParameter.Builder()
            .setMbox(TargetMbox.Home.TARGET_KEY_HOME_HERO)
            .build(),

        DEMParameter.Builder()
            .setMbox(TargetMbox.Home.TARGET_KEY_GUEST_HOME_SMALL_CREDITCARD)
            .build(),

        DEMParameter.Builder()
            .setMbox(TargetMbox.Home.TARGET_KEY_HOME_RECOMMEND_FOR_YOU)
            .build()
    )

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
                    val model = mbopUtils.handleMBOPOffer(
                        url = url,
                        displayFullProgressLoaderEvent = ::sendDisplayFullProgressLoaderEvent,
                        navigateToOfferDetailsEvent = ::sendNavigateToOfferDetailsEvent
                    )
                    if (model == null && url.isNotEmpty()) {
                        processUrl(url, it.headlineText.orEmpty())
                    }
                }
            }
        },
        contentResolver = contentResolver
    )

    private fun sendDisplayFullProgressLoaderEvent(isVisible: Boolean) {
        sendEvent(HomeSignedOutEvents.DisplayFullScreenProgressLoader(isVisible))
    }

    private fun sendNavigateToOfferDetailsEvent(url: String, offerId: String) {
        viewModelScope.launch {
            val isMbopLocationFlagEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MBOP_LOCATION_DEEPLINK_FEATURE
            )
            when {
                isMbopLocationFlagEnabled && DeepLinkUtils.isDeepLink(url) -> {
                    sendEvent(HomeSignedOutEvents.NavigateToWeb(url))
                }

                isMbopLocationFlagEnabled && DeepLinkUtils.hasParams(url) -> {
                    sendEvent(HomeSignedOutEvents.NavigateToWeb(mbopUtils.convertWebUrlToDeepLink(url)))
                }

                else -> sendEvent(HomeSignedOutEvents.NavigateToOfferDetails(offerId, analytics.pageName()))
            }
        }
    }

    private fun homeDEMExpirePolicy(): ExpiryPolicy<List<BaseModel>> =
        { models -> expiryCheckCachePolicy(models, CACHE_EXP_ONE_WEEK) }

    private fun homeDEMRefreshPolicy(): ExpiryPolicy<List<BaseModel>> =
        { models -> expiryCheckCachePolicy(models, CACHE_EXP_TEN_MINUTES) }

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
    }

    private fun removeSection(key: Int) {
        updateState {
            copy(sections = (sections - key).toSortedMap())
        }
    }

    fun persistSearchHubCoach() {
        searchHubCoachRepository.updateHomeSearchHubCoachDisplayed()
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
                staging = convertedSearchModel.prefillForSearchHub(
                    contentResolver = contentResolver,
                    chinaCityList = locationService.getChinaCityList(),
                    locationPermissionGranted = !locationService.needsLocationPermissions(),
                    defaultRates = rateTypeRepository.getDefaultRates()
                ),
                roomRate = RoomRateModel(),
                reservation = ReservationModel()
            )
            // use updateBooking instead of updateStage, because we do not want to sync currency changes..
            // using recent search should not change user preferred currency
            bookingRepository.updateBooking { booking }
        }
    }

    fun restoreStagingFromSearch() {
        viewModelScope.launch {
            bookingRepository.discardStagedChanges()
        }
    }

    /**
     * Called by UI when the primary large button is clicked. Will either go to join or sign in
     */
    fun onPrimaryButtonClicked() {
        if (authManager.isFirstSignIn) {
            sendEvent(HomeSignedOutEvents.NavigateToJoinNow)

            analytics.trackHomeSignedOutStateJoinClick()
        } else {
            sendEvent(HomeSignedOutEvents.NavigateToSignIn)

            analytics.trackHomeSignedOutStateSignInClick()
        }
    }

    /**
     * Called by UI when the small text button is clicked. Will either go to join or sign in
     */
    fun onSecondaryButtonClicked() {
        if (authManager.isFirstSignIn) {
            sendEvent(HomeSignedOutEvents.NavigateToSignIn)

            analytics.trackHomeSignedOutStateSignInClick()
        } else {
            sendEvent(HomeSignedOutEvents.NavigateToJoinNow)

            analytics.trackHomeSignedOutStateJoinClick()
        }
    }

    /**
     * Called by UI when the search bar is clicked. Entry point to search location
     */
    override fun onSearchBarClicked() {
        viewModelScope.launchIO {
            bookingRepository.clearBooking()
            val isMGPLocationSearchRedesignEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MGP_SEARCH_LOCATION_REDESIGN
            )
            val isSearchBarAnimationEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.SEARCH_BAR_ANIMATION_FEATURE
            )
            sendEvent(
                HomeSignedOutEvents.NavigateToLocationInputScreen(
                    isMGPLocationSearchRedesignEnabled = isMGPLocationSearchRedesignEnabled,
                    isSearchBarAnimationEnabled = isSearchBarAnimationEnabled
                )
            )
        }
    }

    fun onLocationClick() {
        viewModelScope.launch {
            analytics.searchHubTracking(
                "LocationClick", "Location", "Location Modal"
            )
            sendEvent(
                HomeSignedOutEvents.NavigateToLocationInputScreen(
                    isMGPLocationSearchRedesignEnabled = featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MGP_SEARCH_LOCATION_REDESIGN
                    ),
                    isSearchBarAnimationEnabled = true,
                )
            )
        }
    }

    fun onNearbyClick() {
        val locationPermissionGranted =
            if (locationService.needsLocationPermissions()) MarriottAnalyticsConstants.Common.Value.FALSE_STRING else MarriottAnalyticsConstants.Common.Value.TRUE_STRING
        analytics.searchHubTracking(
            "NearbyButtonClick", "NearbyButton", "Location Modal",
            hashMapOf(
                MarriottAnalyticsConstants.Common.Key.LOCATION_ACCESS to locationPermissionGranted
            )
        )

        searchAfterFetchedLocation = false
        when {
            locationService.needsLocationPermissions() -> sendEvent(
                HomeSignedOutEvents.ShowLocationRationaleDialog(
                    titleRes = R.string.SEARCH_LOCATION_SERVICES_DISABLED_CN,
                    contentRes = R.string.LOCATION_DIALOG_SUBTITLE_CN,
                    buttonRes = R.string.LOCATION_DIALOG_POSITIVE
                )
            )

            signedOutViewState.searchModel.area.location?.isNearby() != true ->
                sendEvent(HomeSignedOutEvents.RequestLocationPermission)
        }
    }

    fun onDateSelectClick() {
        analytics.searchHubTracking(
            "DatesClick", "Calendar", "Calendar Modal"
        )
        sendEvent(HomeSignedOutEvents.NavigateToDialogCalendar)
    }

    fun onGuestInfoClick() {
        analytics.searchHubTracking(
            "RoomAndGuestClick", "Room and Guest Selection", "Room and Guest Selection Modal"
        )
        sendEvent(HomeSignedOutEvents.NavigateToRoomsAndGuestsInput)
    }

    fun onSpecialRateClick() {
        analytics.searchHubTracking(
            "RateSelectionClick", "Rate Selection", "Rate Selection Modal"
        )
        sendEvent(HomeSignedOutEvents.NavigateToSpecialRatesInputScreen)
    }

    fun onPointsSelectionClick() {
        analytics.enablePointsTracking()
        viewModelScope.launch {
            val selected = signedOutViewState.searchModel.isSearchingWithPoints().getOrFalse().not()
            val pointsPair = Pair(
                contentResolver.getString(R.string.SEARCH_RATE_POINTS),
                CODE_POINTS
            )
            val rateNameCodes = signedOutViewState.searchModel.rateNameCodes.toMutableList()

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
            signedOutViewState = signedOutViewState.copy(
                searchModel = signedOutViewState.searchModel.copy(
                    rateNameCodes = rateNameCodes
                )
            )
            addSearchHubTile()
        }
    }

    fun onSearchHotelClick() {
        val pointsEnabled =
            if (signedOutViewState.searchModel.isSearchingWithPoints()) MarriottAnalyticsConstants.Common.Value.ENABLE else MarriottAnalyticsConstants.Common.Value.DISABLE
        analytics.searchHubTracking(
            "FindHotelsButtonClick", "Find Hotel", "",
            hashMapOf(
                MarriottAnalyticsConstants.Common.Key.TOGGLE_FINAL_STATE to MarriottAnalyticsConstants.Common.Value.VAL_1,
                MarriottAnalyticsConstants.Common.Key.BOOK_WITH_POINTS to pointsEnabled,
            )
        )

        searchAfterFetchedLocation = true
        val nearbySearch = signedOutViewState.searchModel.area.location?.isNearby()
        when {
            nearbySearch == true && locationService.needsLocationPermissions() -> sendEvent(
                HomeSignedOutEvents.ShowLocationRationaleDialog(
                    titleRes = R.string.SEARCH_LOCATION_SERVICES_DISABLED_CN,
                    contentRes = R.string.LOCATION_DIALOG_SUBTITLE_CN,
                    buttonRes = R.string.LOCATION_DIALOG_POSITIVE
                )
            )

            nearbySearch == true -> sendEvent(HomeSignedOutEvents.RequestLocationPermission)
            else -> viewModelScope.launch { processSearchHotel() }
        }
    }

    fun onSearchHubExpandOrCollapse(isCollapsed: Boolean) {
        signedOutViewState = signedOutViewState.copy(
            isSearchHubCollapsed = !isCollapsed
        )
        addSearchHubTile()
        analytics.searchHubTracking(
            if (isCollapsed) "ExpandClick" else "CollapseClick",
            if (isCollapsed) "Expand" else "Collapse"
        )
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
            sendEvent(HomeSignedOutEvents.LocationResult(location))
        }
    }

    private suspend fun processLocationSuccess(location: LocationSuccess) {
        val locationModel = LocationModel.buildNearby(location, contentResolver)
        val area = signedOutViewState.searchModel.area
        val isSearchEdited = area.location?.locationName != locationModel.locationName
        val updatedLocation = locationModel.copy(isAutoSuggestion = false)
        signedOutViewState = signedOutViewState.copy(
            searchModel = signedOutViewState.searchModel.copy(
                isSearchEdited = isSearchEdited,
                area = area.copy(location = updatedLocation, property = null)
            )
        )
        bookingRepository.updateStaging(false) { copy(area = signedOutViewState.searchModel.area) }
        addSearchHubTile()
    }

    private fun updateArea(area: AreaModel) {
        if (!area.isLocationOrPropertySelected) return

        val isSearchEdited = signedOutViewState.searchModel.area.isSameLocationAndProperty(area).not()
        signedOutViewState = signedOutViewState.copy(
            searchModel = signedOutViewState.searchModel.copy(
                isSearchEdited = isSearchEdited,
                area = area
            )
        )
    }

    fun updateDefaultCityLocation() {
        viewModelScope.launch {
            LocationModel.getDefaultCityLocation(locationService.getChinaCityList(), contentResolver)?.let {
                signedOutViewState = signedOutViewState.copy(
                    searchModel = signedOutViewState.searchModel.copy(
                        area = signedOutViewState.searchModel.area.copy(location = it)
                    )
                )
                addSearchHubTile()
            }
        }
    }

    private suspend fun processSearchHotel() {
        signedOutViewState.searchModel.let { searchModel ->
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
                sendEvent(HomeSignedOutEvents.NavigateToSearchResults)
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
        }

        bookingRepository.updateSearch { copy(filters = newFilters) }
        // need to manually restore the value of the pets toggle here since this is the ONLY
        // scenario where we DO NOT want that filter to be reset even though it's a "new search"
        bookingRepository.updateTravelerDetails { copy(isSearchingWithPets = wasSearchingWithPets) }
    }

    /**
     * Builds and adds the Header Tile based on currently loaded info
     */
    private fun addSearchHubTile() {
        addSection(
            key = TargetMbox.POSITION_HOME_HEADER,
            section = HomeUISection.SearchHub(
                isCollapsed = signedOutViewState.isSearchHubCollapsed,
                loyaltyInfo = null,
                searchInfo = HomeUISection.SearchHub.map(
                    contentResolver,
                    dateResolver,
                    tripsContentProvider,
                    signedOutViewState.searchModel
                )
            )
        )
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

    private fun processUrl(url: String, title: String = "") {
        if (url.isNotEmpty()) {
            sendEvent(HomeSignedOutEvents.NavigateToWeb(url, title))
        }
    }

    fun onSignInCtaClick() {
        sendEvent(HomeSignedOutEvents.NavigateToSignIn)
    }

    fun onJoinCtaClick() {
        analytics.trackHomeSignedOutStateJoinClick()
        sendEvent(HomeSignedOutEvents.NavigateToJoinNow)
    }
}