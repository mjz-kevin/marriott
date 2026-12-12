package com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model

import android.content.SharedPreferences
import androidx.annotation.StringRes
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.proceedOnSuccess
import com.marriott.mrt.core.extensions.emptyToNull
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.StringConstants.EMPTY_STRING
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ACCESSIBILITY
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.AMENITIES
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ATTRACTIONS
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.DIALER
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.DINING
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.FITNESS
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.GALLERY
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.HOTEL_DIRECTION
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.HOUSEKEEPING
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.HotelDetailsScreen.PROPERTY_TIMER_AMENITIES_CONTENT
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.HotelDetailsScreen.PROPERTY_TIMER_HOUSE_KEEPING
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.HotelDetailsScreen.PROPERTY_TIMER_MESSAGE_CONTENT
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.HotelDetailsScreen.PROPERTY_TIMER_OFFER_DETAILS_CONTENT
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.HotelDetailsScreen.TRANSACTION
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.HotelDetailsScreen.TRANSACTION_LOADING
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.OFFER_DETAILS
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_OFFER_INFO
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_PHOTOS_INFO
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_PRIMARY_CONTENT_LOAD
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_PROPERTY_INFO
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_USER_INFO
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.SHARE
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.SPA
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.TIMER_SCREEN_LOAD
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.TRANSACTION_CANCELLED
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.TRANSACTION_FAILED
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.TRANSIT
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.WEB_VIEW
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.WHAT_TO_EXPECT
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.networking.HttpResponseStatus.isHttpStatusCode4XX
import com.marriott.mrt.v10.core.networking.HttpResponseStatus.isHttpStatusCode5XX
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.booking.TEMP_PROP_NAME
import com.marriott.mrt.v10.core.persistence.models.config.getWhatToExpectUrl
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.core.persistence.models.user.daysSinceJoining
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMContentRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.exchange_rate.ExchangeRateRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.lowest_available_rate.LARRepository
import com.marriott.mrt.v10.core.repositories.offers.OfferRepository
import com.marriott.mrt.v10.core.repositories.offers.observeOffer
import com.marriott.mrt.v10.core.repositories.offers.observePropertyOffers
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperties
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.search.RecentViewedRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.util.ActionableSharingUtils
import com.marriott.mrt.v10.core.util.CrashReporterUtils.getSearchDataForHotelDetailsMoment
import com.marriott.mrt.v10.core.util.EmbraceActions
import com.marriott.mrt.v10.core.util.EmbraceUtils
import com.marriott.mrt.v10.core.util.MbopOfferNavigationResolver
import com.marriott.mrt.v10.core.util.MbopOfferSearchCriteriaHelper
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.adapter_model.CardTileItem
import com.marriott.mrt.v10.features.booking.common.SearchResultsUtils
import com.marriott.mrt.v10.features.booking.common.getFormattedNumber
import com.marriott.mrt.v10.features.booking.sub_features.home.view_model.BookingAnalytics
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.adapter_model.HotelDetailsDescriptionTileItem
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.adapter_model.HotelDetailsFeatureCardTileActions
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.adapter_model.HotelDetailsFeatureTileActions
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.adapter_model.HotelDetailsLocationTileItem
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.adapter_model.HotelDetailsOfferTileActions
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.adapter_model.HotelDetailsOfferTileItem
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.adapter_model.HotelDetailsRating
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.adapter_model.toHotelDetailsMaxMboxTileItem
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.analytics.GuestExperienceAnalytics
import com.marriott.mrt.v10.features.wishlist.common.WishListActionResult
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActionImpl
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActions
import com.marriott.mrt.v10.model.property.ACCESSIBILITY_ATTRIBUTE_CATEGORY
import com.marriott.mrt.v10.model.property.EV_CHARGING_CODE
import com.marriott.mrt.v10.model.property.FACILITY_ATTRIBUTE_CODE
import com.marriott.mrt.v10.model.property.ImageModel
import com.marriott.mrt.v10.model.property.PropertyAmenitiesModel
import com.marriott.mrt.v10.model.property.PropertyAttractionsModel
import com.marriott.mrt.v10.model.property.PropertyDiningModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyMediaModel
import com.marriott.mrt.v10.model.property.PropertyOfferModel
import com.marriott.mrt.v10.model.property.PropertyTransportationModel
import com.marriott.mrt.v10.model.property.RCPropertyInfoModel.Companion.RC_KEY_ACTIVITIES
import com.marriott.mrt.v10.model.property.RCPropertyInfoModel.Companion.RC_KEY_ATTRACTION
import com.marriott.mrt.v10.model.property.RCPropertyInfoModel.Companion.RC_KEY_BEACH
import com.marriott.mrt.v10.model.property.RCPropertyInfoModel.Companion.RC_KEY_CASINO
import com.marriott.mrt.v10.model.property.RCPropertyInfoModel.Companion.RC_KEY_DINING
import com.marriott.mrt.v10.model.property.RCPropertyInfoModel.Companion.RC_KEY_EVENTS
import com.marriott.mrt.v10.model.property.RCPropertyInfoModel.Companion.RC_KEY_FITNESS
import com.marriott.mrt.v10.model.property.RCPropertyInfoModel.Companion.RC_KEY_GOLF
import com.marriott.mrt.v10.model.property.RCPropertyInfoModel.Companion.RC_KEY_KIDS
import com.marriott.mrt.v10.model.property.RCPropertyInfoModel.Companion.RC_KEY_MAP
import com.marriott.mrt.v10.model.property.RCPropertyInfoModel.Companion.RC_KEY_OVERVIEW
import com.marriott.mrt.v10.model.property.RCPropertyInfoModel.Companion.RC_KEY_PROPPATH
import com.marriott.mrt.v10.model.property.RCPropertyInfoModel.Companion.RC_KEY_SPA
import com.marriott.mrt.v10.model.property.RCPropertyInfoModel.Companion.RC_KEY_TENNIS
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileComposeItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Named
import kotlin.math.min

@HiltViewModel
class HotelDetailsViewModel @Inject constructor(
        private val applicationScope: CoroutineScope,
        private val bookingRepository: BookingRepository,
        private val propertyRepository: PropertyRepository,
        private val larRepository: LARRepository,
        private val recentViewedRepository: RecentViewedRepository,
        private val userRepository: UserRepository,
        private val configRepository: ConfigRepository,
        private val featureFlagRepository: FeatureFlagRepository,
        private val offerRepository: OfferRepository,
        private val wishlistRepository: WishlistRepository,
        private val exchangeRateRepository: ExchangeRateRepository,
        private val contentResolver: MRTContentResolver,
        private val dateResolver: MRTDateResolver,
        private val brandInfo: BrandInfo,
        private val authManager: AuthManager,
        private val demContentRepository: DEMContentRepository,
        private val analytics: HotelDetailsAnalytics,
        private val tracker: HotelDetailsTracker,
        private val searchResultsUtils: SearchResultsUtils,
        @Named(SharedPreferenceConstants.LoyaltyPrefs.NAME) private val loyaltySharedPrefs: SharedPreferences
) : MarriottBaseViewModel<HotelDetailsState, HotelDetailsEvents>(analytics),
    HotelDetailsFeatureTileActions,
    HotelDetailsFeatureCardTileActions,
    HotelDetailsOfferTileActions,
    HotelDetailsFooterActions,
    EmbraceActions by EmbraceUtils(),
    WishListInfoActions by WishListInfoActionImpl(
            wishlistRepository,
            userRepository,
            contentResolver,
            featureFlagRepository
    ) {
    override val nestedScope: CoroutineScope = viewModelScope

    var selectedPropertyId: String? = null
        private set

    private var isBookingEnabled: Boolean = true

    private var propertyInfoModel: PropertyInfoModel? = null
    private var propertyUpdateTime: Long? = null
    private var selectedPropertyPhoneNumber: String? = null
    private var rcHotelInfoUrlMap = hashMapOf<String, String?>()
    private var isFlexibleDate = false
    private var originName: String? = null
    private var isMGPSearchModalsEnabled: Boolean = false
    private var isSonderCardEnabled: Boolean = false

    // used to track the relevant API error that occurred, if any
    private var apiErrorCode: Int? = null

    companion object {
        private val TAG: String by lazy { HotelDetailsViewModel::class.java.simpleName }
        private const val KEY_AMENITY_MAX = 5
        private const val EXPLORE_CARD_MAX = 4
    }

    private val bookingFlow = bookingRepository.booking()

    val hotelDetailsFooter: HotelDetailsFooterNestedViewModel by lazy {
        HotelDetailsFooterNestedViewModel(
                bookingRepository = bookingRepository,
                contentResolver = contentResolver,
                featureFlagRepository = featureFlagRepository,
                dateResolver = dateResolver,
                exchangeRateRepository = exchangeRateRepository,
                larRepository = larRepository,
                searchResultsUtils = searchResultsUtils,
                propertyRepository = propertyRepository,
                actions = this@HotelDetailsViewModel,
                tracker = tracker
        )
    }

    override fun buildInitialState() = HotelDetailsState()

    init {
        viewModelScope.launch {
            isMGPSearchModalsEnabled =
                    featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MGP_SEARCH_MODALS_REDESIGN)
        }
    }

    fun onCardTileClicked(id: String) {
        navigateAndLogBreadcrumb(HotelDetailsEvents.NavigateToPhotoGallery(id), GALLERY)
    }

    fun onNavigateToHotelClicked(lat: Double, long: Double, countryCode: String) {
        analytics.trackMapFieldClick()
        navigateAndLogBreadcrumb(
                HotelDetailsEvents.StartMapNavigation(
                        lat,
                        long,
                        currentState.hotelName ?: "",
                        propertyInfoModel?.fullAddress().orEmpty(),
                        countryCode
                ),
                HOTEL_DIRECTION
        )
    }

    fun onViewAllClicked(@StringRes title: Int) {
        when (title) {
            R.string.PROPERTY_DETAILS_KEY_AMENITIES_TITLE -> navigateAndLogBreadcrumb(
                    HotelDetailsEvents.NavigateToAmenities,
                    AMENITIES
            )

            R.string.HOTELS_DETAILS_GALLERY -> navigateAndLogBreadcrumb(
                    HotelDetailsEvents.NavigateToPhotoGallery(),
                    GALLERY
            )
        }
    }

    fun onGalleryImageClicked() {
        navigateAndLogBreadcrumb(HotelDetailsEvents.NavigateToPhotoGallery(), GALLERY)
    }

    override fun onFeatureTileClicked(@StringRes title: Int, brandCode: String?) {
        //Navigation for general tiles
        when (title) {
            R.string.PLAN_YOUR_STAY_TITLE -> viewModelScope.launch {
                configRepository.config().first().let { configModel ->
                    navigateAndLogBreadcrumb(
                            HotelDetailsEvents.NavigateToWebView(
                                    url = configModel.getWhatToExpectUrl(
                                            propertyCode = selectedPropertyId.getOrDefault(),
                                            brandId = propertyInfoModel?.brandCode.getOrDefault()
                                                    .uppercase(),
                                            contentResolver = contentResolver
                                    )
                            ),
                            WHAT_TO_EXPECT
                    )
                }
            }

            R.string.PROPERTY_DETAILS_PARKING_AND_TRANSIT_TITLE -> navigateAndLogBreadcrumb(
                    HotelDetailsEvents.NavigateToTransit,
                    TRANSIT
            )

            R.string.PROPERTY_DETAILS_ACCESSIBILITY_TITLE -> navigateAndLogBreadcrumb(
                    HotelDetailsEvents.NavigateToAccessibility,
                    ACCESSIBILITY
            )

        }

        if (brandInfo.shouldShowRitzContent(brandCode)) {
            handleRCFeatureTileClick(title)
        } else {
            when (title) {
                R.string.NEARBY_SEGMENT_TITLE_ATTRACTIONS -> navigateAndLogBreadcrumb(
                        HotelDetailsEvents.NavigateToAttractions,
                        ATTRACTIONS
                )

                R.string.STAY_DINING_PLACES_TO_DINE -> navigateAndLogBreadcrumb(
                        HotelDetailsEvents.NavigateToDining(getOriginPageName()),
                        DINING
                )

                R.string.STAY_SPA_HOTEL -> navigateAndLogBreadcrumb(
                        HotelDetailsEvents.NavigateToSpa,
                        SPA
                )

                R.string.STAY_FITNESS_RECREATION -> navigateAndLogBreadcrumb(
                        HotelDetailsEvents.NavigateToFitness,
                        FITNESS
                )

                R.string.HOUSEKEEPING_TITLE -> navigateAndLogBreadcrumb(
                        HotelDetailsEvents.NavigateToHousekeeping,
                        HOUSEKEEPING
                )
            }
        }
    }

    fun onPhoneNumberClicked(number: String) {
        analytics.trackPhoneNumberFieldClick()
        logBreadcrumb(this::class.java, "onPhoneNumberClicked", "$DIALER number = $number")
        sendEvent(HotelDetailsEvents.NavigateToDialer(number))
    }

    override fun onOfferTileClicked(offerId: String, fallbackImageRes: Int?) {
        logBreadcrumb(this::class.java, "onOfferTileClicked", "$OFFER_DETAILS offerId = $offerId")

        viewModelScope.launch {
            if (!featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE)) {
                navigateToOfferDetails(offerId, fallbackImageRes)
                return@launch
            }

            val isMGPYourSearchEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MGP_YOUR_SEARCH_REDESIGN
            )
            val isMGPSearchModalsEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MGP_SEARCH_MODALS_REDESIGN
            )
            val offerResult = offerRepository.getOfferById(offerId)
                .observeOffer()
                .filterTerminalValues()
                .firstOrNull()

            val offer = offerResult?.value()
            if (offerResult?.isSuccess != true || offer == null) {
                navigateToOfferDetails(offerId, fallbackImageRes)
                return@launch
            }

            val booking = bookingFlow.first()
            if (!booking.search.hasDatesSelected()) {
                navigateToOfferDetails(offerId, fallbackImageRes)
                return@launch
            }

            MbopOfferSearchCriteriaHelper.applyForHotelDetailsOffer(
                bookingRepository = bookingRepository,
                offer = offer,
                contentResolver = contentResolver,
                shouldSave = !isMGPYourSearchEnabled
            )

            val updatedSearch = bookingFlow.first().staging
            navigateToOfferDestination(
                destination = MbopOfferNavigationResolver.resolve(updatedSearch),
                offerId = offerId,
                fallbackImageRes = fallbackImageRes,
                isMGPYourSearchEnabled = isMGPYourSearchEnabled,
                isMGPSearchModalsEnabled = isMGPSearchModalsEnabled
            )
        }
    }

    private fun navigateToOfferDetails(offerId: String, fallbackImageRes: Int?) {
        sendEvent(
                HotelDetailsEvents.NavigateToOfferDetails(
                        offerId = offerId,
                        pageName = analytics.pageName(),
                        isFromHotelDetails = true,
                        fallbackRes = fallbackImageRes.getOrDefault()
                )
        )
    }

    private fun navigateToOfferDestination(
        destination: MbopOfferNavigationResolver.Destination,
        offerId: String,
        fallbackImageRes: Int?,
        isMGPYourSearchEnabled: Boolean,
        isMGPSearchModalsEnabled: Boolean
    ) {
        val navEvent = when (destination) {
            MbopOfferNavigationResolver.Destination.RoomList -> HotelDetailsEvents.NavigateToRoomList
            MbopOfferNavigationResolver.Destination.FlexCalendar -> {
                HotelDetailsEvents.NavigateToFlexCalendar(
                    isMGPSearchModalsEnabled = isMGPSearchModalsEnabled,
                    isFromHotelDetailsOffer = true,
                )
            }

            is MbopOfferNavigationResolver.Destination.OfferCalendar -> {
                HotelDetailsEvents.NavigateToOfferCalendar(
                    showOfferNudge = destination.showOfferNudge,
                    isMGPYourSearchEnabled = isMGPYourSearchEnabled
                )
            }

            MbopOfferNavigationResolver.Destination.OfferDetails -> {
                navigateToOfferDetails(offerId, fallbackImageRes)
                return
            }
        }
        sendEvent(navEvent)
    }

    override fun onCleared() {
        applicationScope.launch {
            if (apiErrorCode != null) {
                // mark the moment as a failure because an API error occurred preventing user from proceeding
                endEmbraceMoment(endReason = TRANSACTION_FAILED)
            } else {
                // mark moment as cancelled because user abandoned search
                endEmbraceMoment(endReason = TRANSACTION_CANCELLED)
            }
        }
        super.onCleared()
    }

    /**
     * The onClick handling for the half size "Select Room" or "Browse Dates" button
     * displayed when rate information is available. Progresses the user in the Booking flow.
     */
    fun onSelectRoomClicked() {
        viewModelScope.launch {
            //Prevent the user from continuing until hotel details has loaded.
            if (!currentState.isLoading) {
                val navEvent = if (isFlexibleDate) {
                    Pair(
                        HotelDetailsEvents.NavigateToFlexCalendar(isMGPSearchModalsEnabled),
                        CrashReporter.CrashReporterConstants.FlexCalendarScreen.TRANSACTION
                    )
                } else {
                    val bookingModel = bookingFlow.first()
                    val isGroupBooking = bookingModel.search.isGroupEventSearch
                    Pair(
                        if (isGroupBooking) {
                            HotelDetailsEvents.NavigateToRoomRateList
                        } else {
                            HotelDetailsEvents.NavigateToRoomList
                        },
                        CrashReporter.CrashReporterConstants.RLM
                    )
                }
                // user advanced to next screen, consider this a successful use of Hotel Details
                apiErrorCode = null
                endEmbraceMoment(navigationResult = navEvent.second)
                sendEvent(navEvent.first)
                tracker.trackSelectRoomClick()
            }
        }
    }

    /**
     * End embrace moment - ends the embrace transaction
     *
     * @param endReason - reason for which the transaction was terminated
     */
    override fun endEmbraceMoment(
            endReason: String?,
            navigationResult: String?
    ) {
        CrashReporter.endTransaction(TRANSACTION_LOADING, endReason)
        CrashReporter.endTransaction(
                tag = TRANSACTION,
                endReason = endReason,
                properties = mutableMapOf<String, Any>().apply {
                    navigationResult?.let { this["Navigation Result"] = it }
                    this["Api Error"] = when {
                        apiErrorCode == null -> "2XX OK"
                        apiErrorCode.isHttpStatusCode5XX() -> "5XX Server Error"
                        apiErrorCode.isHttpStatusCode4XX() -> "4XX Bad Request"
                        else -> "Unknown Error"
                    }
                    this["Booking Enabled"] =
                            if (isBookingEnabled) "BookingEnabled" else "BookingDisabled"
                    this["Origin Screen"] = originName?.replace("Fragment", " Screen")
                            ?: "Deep Link"
                }
        )
    }

    fun onSonderCardButtonClicked() {
        analytics.trackSonderCardClick()
        sendEvent(
                HotelDetailsEvents.NavigateToCustomBrandInfo(
                        propertyInfoModel?.brandCode.orEmpty(),
                        analytics.pageName()
                )
        )
    }

    fun onBackClicked() = viewModelScope.launch {
        endEmbraceMoment(endReason = TRANSACTION_CANCELLED)
        sendEvent(HotelDetailsEvents.NavigateBack)
    }

    /**
     * if user is not sign-in detected, display prompt dialog
     * Clicking on the Heart icon, createWishlist should be displayed.
     */
    fun onFavoriteClicked() = applicationScope.launch {
        selectedPropertyId?.let { id ->
            if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_WISHLIST_FEATURE)) {
                logBreadcrumb(this::class.java, "onFavoriteClicked", "WishList Clicked")
                if (authManager.customerIdFlow.first().isEmpty()) {
                    sendEvent(HotelDetailsEvents.NavigateToWishListPrompt)
                } else {
                    addPropertyToWishlist(id).let {
                        when (it) {
                            is WishListActionResult.LaunchBottomSheet -> sendEvent(
                                    HotelDetailsEvents.NavigateToCreateWishList(id, it.viewMode)
                            )

                            is WishListActionResult.Complete -> sendEvent(
                                    HotelDetailsEvents.DisplayConfirmationMessage(
                                            it.message,
                                            id,
                                            propertyInfoModel?.getPrimaryImage()?.imageUrl.orEmpty()
                                    )
                            )
                        }
                    }
                }
                return@launch
            }
        }
    }

    fun onShareClicked() {
        viewModelScope.launch {
            val propertyCode = selectedPropertyId.orEmpty()
            val propertyInfoModel = propertyRepository.getPropertyInformation(propertyCode)
                    .observeProperty()
                    .addTransactionTimerProperty(TRANSACTION_LOADING, PROPERTY_TIMER_PROPERTY_INFO)
                    .filterTerminalValues()
                    .first()
                    .value()
            propertyInfoModel?.let {
                ActionableSharingUtils.sharePropertyDetails(
                        propertyCode = propertyCode,
                        propertyInfoModel = it,
                        contentResolver = contentResolver,
                        isBypassInterruptEnabled = featureFlagRepository.isFlagEnabled(
                                FeatureFlagEntry.MRT_BYPASS_INTERRUPT_DEEPLINK_FEATURE
                        ),
                        onSharingCallback = onSharingMessageCallback,
                        analyticsPageName = analytics.pageName()
                )
            }
        }
    }

    /**
     * Setting Model from DeepLink data to Hotel Details.
     */
    fun setDeepLinkHotel(propertyCode: String) = viewModelScope.launch {
        //Generated from deeplink, always clear the booking model
        bookingRepository.clearBooking()
        val property = SelectedPropertyModel(propertyCode, TEMP_PROP_NAME)
        bookingRepository.updateArea { copy(property = property) }
        getSelectedProperty() // once booking model is updated get property info
    }

    /**
     * Used to set the global variables from nav args.
     * @param bookingEnabled to expose hiding/showing the booking button based on the entry point.
     */
    fun setNavArgs(originName: String?, bookingEnabled: Boolean) {
        this.originName = originName
        isBookingEnabled = bookingEnabled
    }

    /**
     * Gets property basic information data to populate the screen contents
     */
    fun getSelectedProperty(retry: Boolean = false) {
        if (selectedPropertyId == null) {
            viewModelScope.launch {
                isSonderCardEnabled =
                        featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_HOTEL_DETAILS_SONDER_FEATURE)
                startEmbrace()
                bookingFlow.filter {
                    // don't update screen if property ID is the same unless it is a retry
                    retry || it.search.area.property?.propertyCode != selectedPropertyId
                }.distinctUntilChangedBy {
                    it.search.area.property.hashCode().toString() +
                            it.search.flexibleDate.hashCode().toString() +
                            it.search.currencyCode.hashCode().toString()
                }.collect { model ->
                    model.search.area.property?.let { selectedProperty ->
                        selectedPropertyId = selectedProperty.propertyCode

                        isFlexibleDate = model.search.flexibleDate
                        collectHeartStatus(selectedProperty.propertyCode)

                        val propertyInfoJob = propertyRepository.getPropertyInformation(
                                selectedProperty.propertyCode
                        )
                                .observeProperty()
                                .addTransactionTimerProperty(
                                        TRANSACTION_LOADING,
                                        PROPERTY_TIMER_PROPERTY_INFO
                                )
                                .filterTerminalValues().first()

                        val photosJob = propertyRepository.getMedia(selectedProperty.propertyCode)
                                .observeProperty()
                                .addTransactionTimerProperty(
                                        TRANSACTION_LOADING,
                                        PROPERTY_TIMER_PHOTOS_INFO
                                )
                                .filterTerminalValues().first()

                        listOf(propertyInfoJob, photosJob).proceedOnSuccess(
                                onSuccessCallback = { list ->
                                    val propertyInfo = list[0] as PropertyInfoModel
                                    propertyUpdateTime = propertyInfo.modelUpdateTime.time
                                    selectedPropertyPhoneNumber = propertyInfo.phones.firstOrNull()
                                    propertyInfoModel = propertyInfo
                                    updateLastViewedTime(propertyInfo, model)
                                    val photos = list[1] as PropertyMediaModel
                                    getPropertyInfo(
                                            selectedProperty.propertyCode,
                                            propertyInfo,
                                            photos
                                    )
                                },
                                onFailureCallback = { list ->
                                    list.firstOrNull()?.let { error ->
                                        apiErrorCode = error.httpStatus
                                        endEmbraceMoment(endReason = TRANSACTION_FAILED)
                                        CrashReporter.logWarning(
                                                "PropertyInfo Failure",
                                                "Failed to fetch information of ${selectedProperty.propertyCode}",
                                                CrashReporter.getErrorInfo(error = error)
                                        )
                                    }
                                    sendEvent(HotelDetailsEvents.DisplayLoadingFailureMessage)
                                }
                        )
                    }
                }
            }
        }

        CrashReporter.startTransactionTimerProperty(
                CrashReporter.CrashReporterConstants.HotelDetailsScreen.TRANSACTION_LOADING,
                CrashReporter.CrashReporterConstants.HotelDetailsScreen.PROPERTY_TIMER_RATE_CONTENT
        )
        CrashReporter.endTransactionTimerProperty(
                CrashReporter.CrashReporterConstants.HotelDetailsScreen.TRANSACTION_LOADING,
                CrashReporter.CrashReporterConstants.HotelDetailsScreen.PROPERTY_TIMER_RATE_CONTENT
        )
    }

    fun displaySaveConfirmationMessage(wishlistName: String) {
        selectedPropertyId?.let {
            sendEvent(
                    HotelDetailsEvents.DisplayConfirmationMessage(
                            wishlistName,
                            it,
                            propertyInfoModel?.getPrimaryImage()?.imageUrl.orEmpty()
                    )
            )
        }
    }

    private var favoriteJob: Job? = null
    private fun collectHeartStatus(propertyCode: String) {
        if (favoriteJob?.isActive == true) {
            return
        }

        favoriteJob = viewModelScope.launch {
            authManager.customerIdFlow.collect { customerId ->
                if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_WISHLIST_FEATURE)) {
                    if (customerId.isEmpty()) {
                        updateHeartIcon(false)
                    }
                    viewModelScope.collectWishListStatus(propertyCode) {
                        updateHeartIcon(it)
                    }
                } else {
                    val favStatus = getFavoriteImageStatus(customerId)
                    updateHeartIcon(favStatus)
                }

            }
        }
    }

    /**
     * Method for starting embrace moments.
     * Use TRANSACTION tag for property map values,
     * TRANSACTION_LOADING for screen/api loading timers.
     */
    private fun startEmbrace() {
        CrashReporter.startTransaction(TRANSACTION)
        CrashReporter.startTransaction(TRANSACTION_LOADING)
        CrashReporter.startTransactionTimerProperty(TRANSACTION_LOADING, TIMER_SCREEN_LOAD)
        CrashReporter.startTransactionTimerProperty(
                TRANSACTION_LOADING,
                PROPERTY_TIMER_PRIMARY_CONTENT_LOAD
        )
    }

    /**
     * We have to show animation for heart icon only when
     * user has changes the sate not for initial set up.
     */
    private suspend fun updateHeartIcon(isAdding: Boolean?) = withContext(Dispatchers.Main) {
        val isWishlistFeatureFlagOn = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_WISHLIST_FEATURE
        )
        logBreadcrumb(this::class.java, "updateHeartIcon", "FavButton status $isAdding")
        val heartButtonAdaText = getHeartButtonAda(isAdding == true)
        updateState {
            copy(
                    favoriteIconStatus = if (isWishlistFeatureFlagOn.not()) null else isAdding,
                    favoriteButtonAda = heartButtonAdaText
            )
        }
    }

    private suspend fun getFavoriteImageStatus(customerId: String?): Boolean? =
            if (!customerId.isNullOrEmpty()) {
                val userInfo = userRepository.userInfo.observeUser()
                        .addTransactionTimerProperty(TRANSACTION_LOADING, PROPERTY_TIMER_USER_INFO)
                        .filterTerminalValues().first().value()
                userInfo?.savedPropertyIds?.contains(selectedPropertyId)
            } else {
                null
            }

    private suspend fun updateLastViewedTime(
            propertyInfo: PropertyInfoModel,
            bookingModel: BookingModel
    ) {
        // update most recently viewed time
        recentViewedRepository.updatePropertyLatestViewTime(propertyInfo.propertyCode)

        if (bookingModel.search.area.property?.propertyName == TEMP_PROP_NAME) {
            val property = bookingModel.search.area.property.copy(
                    propertyName = propertyInfo.getLocalizedPropertyName(),
                    brandCode = propertyInfo.brandCode
            )
            bookingRepository.updateArea { copy(property = property) }
        }
    }

    private fun getPropertyInfo(
            marshaCode: String,
            propertyInfo: PropertyInfoModel,
            photos: PropertyMediaModel
    ) = viewModelScope.launch {
        awaitAll(
                async { loadPrimaryContent(propertyInfo, photos) },
                async { loadOffers(marshaCode) },
                async { loadAmenitiesAndExplore(marshaCode, propertyInfo) },
                async { loadMessage(marshaCode) },
                async { loadMaxMbox(propertyInfo) }
        )
        CrashReporter.endTransactionTimerProperty(TRANSACTION_LOADING, TIMER_SCREEN_LOAD)
        CrashReporter.logInfo(
                tag = TRANSACTION,
                message = "Hotel Details Screen Fully Loaded",
                properties = bookingFlow.first().search.getSearchDataForHotelDetailsMoment(
                        dateResolver
                )
        )
    }

    @Suppress("LongMethod")
    /**
     * primary hotel data required for page to be navigable.
     */
    private fun loadPrimaryContent(
            propertyInfo: PropertyInfoModel,
            photos: PropertyMediaModel
    ) {
        val isLuxury = brandInfo.isLuxuryBrand(propertyInfo.brandCode)
        val brandLogo = brandInfo.getBrandLogo(
                propertyInfo.brandCode,
                propertyInfo.propertyCode,
                propertyInfo.hasUniqueLogo
        )
        val rating = propertyInfo.averageOverallRating?.zeroOrNegativeToNull()
            ?.takeIf { !propertyInfo.isMaxHotel }?.let {
                HotelDetailsRating(it)
            }
        val brandCode = propertyInfo.brandCode.orEmpty()
        val isSonderBrand = propertyInfoModel?.let {
            TripUtils.isBrandSonder(it)
        }.getOrFalse()
        val isSonderCardVisible = isSonderCardEnabled && isSonderBrand

        updateState {
            copy(
                    hotelName = propertyInfo.getLocalizedPropertyName(),
                    isLuxury = isLuxury,
                    rating = rating,
                    brandLogo = brandLogo,
                    heroGalleryItems = buildHeroGalleryItems(
                            propertyInfo.getLocalizedPropertyName(),
                            photos.images
                    )
            )
        }

        val locationTile = buildLocationTile(propertyInfo, brandLogo, isLuxury)
        val mainGalleryItems = buildGalleryItems(photos)
        val openingDate = if (!propertyInfo.openingDate.isNullOrBlank()) {
            dateResolver.genericDateParse(propertyInfo.openingDate)?.let { date ->
                dateResolver.dateToString(date, R.string.HOTEL_OPENING_DATE_YEAR_MONTH)
            }.orEmpty()
        } else {
            null
        }
        //primary content loaded
        updateState {
            copy(
                isLuxury = isLuxury,
                brandCode = brandCode,
                brandTierResId = MainApplication.getInstance().brandInfo.getBrandTierResId(brandCode),
                hotelName = propertyInfo.getLocalizedPropertyName(),
                openingDate = openingDate,
                roomRenovation = propertyInfo.roomRenovation,
                hotelDescription = HotelDetailsDescriptionTileItem(
                    propertyInfo.descriptionHeaderMessage,
                    propertyInfo.description,
                    brandCode
                ),
                showSonderCard = isSonderCardVisible,
                locationTile = locationTile,
                mainGalleryItems = mainGalleryItems
            )
        }

        if (isBookingEnabled) {
            // initialize the rate footer since we're in a Booking flow
            hotelDetailsFooter.viewState
        }

        CrashReporter.endTransactionTimerProperty(
                TRANSACTION_LOADING,
                PROPERTY_TIMER_PRIMARY_CONTENT_LOAD
        )
        logBreadcrumb(
                this::class.java,
                "loadPrimaryContent",
                "Displaying Hotel Details Primary Content"
        )
    }

    private fun loadAmenitiesAndExplore(
            marshaCode: String,
            propertyInfo: PropertyInfoModel
    ) = viewModelScope.launch {
        CrashReporter.startTransactionTimerProperty(
                TRANSACTION_LOADING,
                PROPERTY_TIMER_AMENITIES_CONTENT
        )
        val transportJob: Deferred<LoadingState<PropertyTransportationModel>> = async {
            propertyRepository.getTransportation(marshaCode).observeProperty()
                    .filterTerminalValues().first()
        }
        val diningJob: Deferred<LoadingState<PropertyDiningModel>> = async {
            propertyRepository.getDining(marshaCode)
                    .observeProperty().filterTerminalValues().first()
        }
        val attractionJob: Deferred<LoadingState<PropertyAttractionsModel>> = async {
            propertyRepository.getAttractions(marshaCode)
                    .observeProperty().filterTerminalValues().first()
        }
        val amenityJob: Deferred<LoadingState<List<PropertyAmenitiesModel>>> = async {
            propertyRepository.getAmenitiesInformation(marshaCode)
                    .observeProperties().filterTerminalValues().first()
        }
        val transportData = transportJob.await().value()
        val diningData = diningJob.await().value()
        val attractionData = attractionJob.await().value()
        val amenityData = amenityJob.await().value()?.filter {
            it.attributeCategory != ACCESSIBILITY_ATTRIBUTE_CATEGORY &&
                    it.attributeCode != FACILITY_ATTRIBUTE_CODE
        }

        val brandCode = propertyInfo.brandCode.orEmpty()

        val showHousekeeping = propertyRepository.getHousekeeping(marshaCode).observeProperty()
                .addTransactionTimerProperty(TRANSACTION_LOADING, PROPERTY_TIMER_HOUSE_KEEPING)
                .filterTerminalValues().first().value()?.getHousekeepingType() != null

        buildKeyAmenitiesTile(
                propertyInfo,
                transportData,
                !amenityData.isNullOrEmpty()
        )

        buildExploreTiles(
                propertyInfo,
                transportData,
                diningData,
                attractionData,
                brandCode,
                marshaCode,
                showHousekeeping
        )
    }

    /**
     * Loads the Mbox Tile for Max Properties.
     * */
    private suspend fun loadMaxMbox(propertyInfo: PropertyInfoModel) {
        if (!propertyInfo.isMaxHotel) return
        val isLuxury = brandInfo.isLuxuryBrand(propertyInfo.brandCode)

        val userRewards =
                userRepository.rewards.observeUser().filterTerminalValues().distinctUntilChanged()
                        .first().value()
        val userPromotions =
                userRepository.promotions.observeUser().filterTerminalValues().first().value()
        val daysSinceJoining = userRewards?.daysSinceJoining(dateResolver).getOrDefault()
        val promotionId = loyaltySharedPrefs.getString(
                SharedPreferenceConstants.LoyaltyPrefs.Keys.REGISTERED_PROMOTION,
                null
        )

        val maxDemParams = DEMParameter.Builder()
                .setMbox(TargetMbox.HotelDetails.HOTEL_DETAILS_MAX)
                .addTargetProperty(
                        DEMParameter.Companion.Reservation.KEY_MRT_BRAND_CODE,
                        propertyInfo.brandCode.orEmpty()
                )
                .addTargetProperty(
                        DEMParameter.Companion.Reservation.KEY_MRT_PROPERTY_CODE,
                        propertyInfo.propertyCode.lowercase()
                )
                .addTargetParams(
                        daysSinceJoining = daysSinceJoining,
                        userRewards = userRewards,
                        promotionId = promotionId
                )
                .addPromotionsParams(userPromotions)
                .build()

        demContentRepository.fetchDynamicContent(maxDemParams).first().value()?.firstOrNull()
                ?.demContentList?.firstOrNull()?.let { demContent ->
                    demContent.toHotelDetailsMaxMboxTileItem(
                            analytics = analytics,
                            isLuxury = isLuxury
                    ) { demTile ->
                        demTile.destinationUrl?.let { url ->
                            sendEvent(
                                    HotelDetailsEvents.NavigateToWebView(
                                            url = url,
                                            title = demTile.headlineText.orEmpty()
                                    )
                            )
                        }
                    }
                }?.let { maxTile ->
                    updateState { copy(
                            maxTile = maxTile
                    ) }
                }
    }

    private suspend fun loadMessage(marshaCode: String) {
        CrashReporter.startTransactionTimerProperty(
                TRANSACTION_LOADING,
                PROPERTY_TIMER_MESSAGE_CONTENT
        )
        val messageFlow = propertyRepository.getMessages(
                marshaCode
        ).observeProperty().filterTerminalValues()
        messageFlow.first().value()?.getAlertMessages()?.run {
                logBreadcrumb(
                        this@HotelDetailsViewModel::class.java,
                        "buildPropertyMessageTile",
                        "Property Message is loaded"
                )
                CrashReporter.endTransactionTimerProperty(
                        TRANSACTION_LOADING,
                        PROPERTY_TIMER_MESSAGE_CONTENT
                )
            updateState { copy(hotelMessage = this@run) }
        } ?: run {
            CrashReporter.logWarning(
                    "PropertyMessage Failure",
                    "Failed to fetch messages for property $marshaCode",
                    CrashReporter.getErrorInfo(error = messageFlow.first().getApiError())
            )
        }
    }

    private suspend fun loadOffers(marshaCode: String) {
        if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE)) {
            CrashReporter.startTransactionTimerProperty(
                    TRANSACTION_LOADING,
                    PROPERTY_TIMER_OFFER_DETAILS_CONTENT
            )
            val offerFlow = offerRepository.getOffersByProperty(marshaCode)
                    .observePropertyOffers()
                    .addTransactionTimerProperty(TRANSACTION_LOADING, PROPERTY_TIMER_OFFER_INFO)
                    .filterTerminalValues()
            offerFlow.first().value()?.let { offer ->
                buildOffersTile(offer)
                // Preload valid OfferModels into cache so offer tile clicks reuse getOfferById
                // without a network fetch
                preloadOfferDetails(offer)
            } ?: CrashReporter.logWarning(
                    "OffersByProperty Failure",
                    "Failed to fetch offers for property $marshaCode",
                    CrashReporter.getErrorInfo(error = offerFlow.first().getApiError())
            )
        }
    }

    private suspend fun preloadOfferDetails(propertyOfferModel: PropertyOfferModel) {
        propertyOfferModel.offers
            .filter { it.isBookable }
            .forEach { offerInfo ->
                offerRepository.getOfferById(offerInfo.id)
                    .observeOffer()
                    .filterTerminalValues()
                    .firstOrNull()
            }
    }

    /** Tile Builders **/
    private fun buildHeroGalleryItems(
            propertyName: String,
            images: List<ImageModel>,
    ): List<RoomGalleryTileComposeItem> {
        val defaultGalleryTile = RoomGalleryTileComposeItem(imageURL = EMPTY_STRING)

        return images.mapIndexed { position, model ->
            defaultGalleryTile.copy(
                    imageURL = model.imageUrl,
                    altText = model.alternateText.orEmpty(),
                    title = model.title.orEmpty(),
                    imageCaption = propertyName,
                    recyclerPosition = position,
                    areAllItemsFocusable = false,
                    listSize = images.size,
            )
        }.ifEmpty { listOf(defaultGalleryTile) }
    }

    /**
     * Display the location information on the hotel details tile.
     * If the hotel address does not contain a state/province, append the postal code by itself.
     * */
    private fun buildLocationTile(
            propertyInfo: PropertyInfoModel,
            brandLogo: Int?,
            isLuxury: Boolean
    ): HotelDetailsLocationTileItem? {
        return if (propertyInfo.latitude != null && propertyInfo.longitude != null) {
            val stateOrCountry = propertyInfo.addressStateProvince?.orNull()
                    ?: propertyInfo.addressCountryDescription
            val countryStateAddress = "$stateOrCountry ${propertyInfo.addressPostalCode.orEmpty()}"

            val phoneNumber = getFormattedNumber(
                    propertyInfo.phones.firstOrNull(),
                    propertyInfo.countryCode
            )
                    ?: propertyInfo.phones.firstOrNull().orEmpty()

            HotelDetailsLocationTileItem(
                    address = "${propertyInfo.addressLine1}\n${propertyInfo.addressCity}, $countryStateAddress",
                    phoneNumber = phoneNumber,
                    brandCode = propertyInfo.brandCode.orEmpty(),
                    latitude = propertyInfo.latitude,
                    longitude = propertyInfo.longitude,
                    countryCode = propertyInfo.countryCode.orEmpty(),
                    hotelLogoResId = brandLogo,
                    isLocationTitleVisible = isLuxury
            )
        } else null
    }

    private fun buildOffersTile(propertyOfferModel: PropertyOfferModel) {
        val fallBackImages = listOf(
                R.drawable.mbop_default_01,
                R.drawable.mbop_default_02,
                R.drawable.mbop_default_03,
                R.drawable.mbop_default_04
        )

        propertyOfferModel.offers.filter { it.isBookable }.mapIndexed { index, offerModel ->
            val imgIndex = index % fallBackImages.size
            HotelDetailsOfferTileItem(
                    offerId = offerModel.id,
                    label = offerModel.title,
                    imageUrl = offerModel.imageUrl,
                    offerCategory = offerModel.offerCategory,
                    action = null,
                    fallbackImageRes = fallBackImages[imgIndex].getOrDefault()
            )
        }.emptyToNull()?.let {
            updateState { copy(offers = it) }
            CrashReporter.endTransactionTimerProperty(
                    TRANSACTION_LOADING,
                    PROPERTY_TIMER_OFFER_DETAILS_CONTENT
            )
            logBreadcrumb(this::class.java, "buildOffersTile", "Offer Details is loaded")
        }
    }

    private fun buildGalleryItems(propertyMedia: PropertyMediaModel): List<CardTileItem> {
        return propertyMedia.mediaMap.mapNotNull { mediaType ->
            val featureImages = mediaType.value
            CardTileItem(
                    imageURL = featureImages.imageModel.firstOrNull()?.imageUrl.orEmpty(),
                    title = featureImages.category,
                    id = mediaType.key.name,
                    action = null
            )
        }
    }

    /**
     * Returns back whether at least one amenity shown.
     */
    private fun buildKeyAmenitiesTile(
            propertyInfo: PropertyInfoModel,
            propertyTransportation: PropertyTransportationModel?,
            hasAmenityData: Boolean
    ) {
        val hasEVCharging = propertyTransportation?.transportationList
                ?.firstOrNull { EV_CHARGING_CODE.equals(it.attribute, true) } != null
        val hasMobileKey = Amenity.MOBILE_KEY.isAmenitySupported(propertyInfo.amenitiesFlags)

        // Added this check here because two EV Charging amenities are getting added under Key Amenities Section
        // as keyAmenities and propertyTransportation both is having ev charging
        val keyAmenities = Amenity.getPrimaryAmenities().filter { amenity ->
            amenity.isAmenitySupported(propertyInfo.amenitiesFlags) &&
                    !(amenity == Amenity.EV_CHARGING_STATION && hasEVCharging) &&
                    !(amenity == Amenity.MOBILE_KEY && hasMobileKey)
        }

        val amenities = listOfNotNull(
                HotelDetailsState.HotelFeature(
                        Amenity.MOBILE_KEY.textResId,
                        Amenity.MOBILE_KEY.iconResId
                ).takeIf { hasMobileKey },
                HotelDetailsState.HotelFeature(
                        Amenity.EV_CHARGING_STATION.textResId,
                        Amenity.EV_CHARGING_STATION.iconResId
                ).takeIf { hasEVCharging },
                *keyAmenities.map {
                    HotelDetailsState.HotelFeature(
                            it.textResId,
                            it.iconResId
                    )
                }.toTypedArray()
        ).take(KEY_AMENITY_MAX)

        val showAmenitiesHeader = keyAmenities.isNotEmpty() || hasAmenityData || hasEVCharging || hasMobileKey
        updateState { copy(
                showAmenitiesHeader = showAmenitiesHeader,
                amenities = amenities
        ) }
    }

    private suspend fun buildExploreTiles(
            propertyInfo: PropertyInfoModel,
            propertyTransportation: PropertyTransportationModel?,
            propertyDining: PropertyDiningModel?,
            propertyAttractions: PropertyAttractionsModel?,
            brandCode: String,
            marshaCode: String,
            showHousekeeping: Boolean
    ) {
        //Explore Entries - Triple(title : @StringRes Int, logo : @DrawableRes Int, shouldShow : Boolean)
        val exploreEntries = if (brandInfo.shouldShowRitzContent(brandCode)) {
            buildRCExploreTiles(
                    propertyInfo,
                    propertyTransportation,
                    propertyDining,
                    propertyAttractions,
                    marshaCode,
                    showHousekeeping
            )
        } else {
            listOf(
                    Triple(
                            R.string.STAY_DINING_PLACES_TO_DINE,
                            R.drawable.ic_dining_10,
                            propertyDining?.diningList?.isNotEmpty() == true
                    ),
                    Triple(
                            R.string.STAY_FITNESS_RECREATION,
                            R.drawable.ic_fitness_10,
                            propertyInfo.hasFitness
                    ),
                    Triple(R.string.STAY_SPA_HOTEL, R.drawable.ic_spa_10, propertyInfo.hasSpa),
                    Triple(
                            R.string.HOUSEKEEPING_TITLE,
                            R.drawable.ic_house_keeping_10,
                            showHousekeeping
                    ),
                    Triple(
                            R.string.NEARBY_SEGMENT_TITLE_ATTRACTIONS,
                            R.drawable.ic_iconic_landmark_10,
                            propertyAttractions?.attractionsList?.isNotEmpty() == true
                    ),
                    Triple(
                            R.string.PROPERTY_DETAILS_PARKING_AND_TRANSIT_TITLE,
                            R.drawable.ic_transportation_10,
                            propertyTransportation?.transportationList?.isNotEmpty() == true
                    ),
                    Triple(
                            R.string.PROPERTY_DETAILS_ACCESSIBILITY_TITLE,
                            R.drawable.ic_accessibility_10,
                            true
                    )
            )
        }

        val featuresToAdd = exploreEntries.filter { it.third }.map {
            HotelDetailsState.HotelFeature(it.first, it.second)
        }
        val exploreTilesCount = min(EXPLORE_CARD_MAX, if (featuresToAdd.size % 2 == 1) {
            featuresToAdd.size - 1
        } else {
            featuresToAdd.size
        })
        val exploreItems = featuresToAdd.take(exploreTilesCount)
        val featureItems = featuresToAdd.drop(exploreTilesCount)

        updateState { copy(
                exploreItems = exploreItems,
                featureItems = featureItems
        ) }

        CrashReporter.endTransactionTimerProperty(
                TRANSACTION_LOADING,
                PROPERTY_TIMER_AMENITIES_CONTENT
        )
    }

    @Suppress("LongMethod")
    private suspend fun buildRCExploreTiles(
            propertyInfo: PropertyInfoModel,
            propertyTransportation: PropertyTransportationModel?,
            propertyDining: PropertyDiningModel?,
            propertyAttractions: PropertyAttractionsModel?,
            marshaCode: String,
            showHousekeeping: Boolean
    ): List<Triple<Int, Int, Boolean>> {
        loadRCHotelInfoUrl(marshaCode)

        // show if content available from API
        val showDining =
                !rcHotelInfoUrlMap[RC_KEY_DINING].isNullOrEmpty() || !propertyDining?.diningList.isNullOrEmpty()
        val showAttractions =
                !rcHotelInfoUrlMap[RC_KEY_ATTRACTION].isNullOrEmpty() || !propertyAttractions?.attractionsList.isNullOrEmpty()

        // show if URL available or API flag indicates data will be available
        val showFitness =
                !rcHotelInfoUrlMap[RC_KEY_FITNESS].isNullOrEmpty() || propertyInfo.hasFitness
        val showSpa = !rcHotelInfoUrlMap[RC_KEY_SPA].isNullOrEmpty() || propertyInfo.hasSpa

        // ignoring transit flag value because we needed to fetch it anyway for list of amenities
        val showTransportation = !propertyTransportation?.transportationList.isNullOrEmpty()

        // show if URL available in JSON
        val showOverview = !rcHotelInfoUrlMap[RC_KEY_OVERVIEW].isNullOrEmpty()
        val showKids = !rcHotelInfoUrlMap[RC_KEY_KIDS].isNullOrEmpty()
        val showGolf = !rcHotelInfoUrlMap[RC_KEY_GOLF].isNullOrEmpty()
        val showTennis = !rcHotelInfoUrlMap[RC_KEY_TENNIS].isNullOrEmpty()
        val showBeach = !rcHotelInfoUrlMap[RC_KEY_BEACH].isNullOrEmpty()
        val showCasino = !rcHotelInfoUrlMap[RC_KEY_CASINO].isNullOrEmpty()
        val showEvents = !rcHotelInfoUrlMap[RC_KEY_EVENTS].isNullOrEmpty()
        val showMap = !rcHotelInfoUrlMap[RC_KEY_MAP].isNullOrEmpty()

        // only show activities if NO golf / tennis / beach / casino / fitness items
        val showActivities = !rcHotelInfoUrlMap[RC_KEY_ACTIVITIES].isNullOrEmpty() &&
                !(showGolf || showTennis || showBeach || showCasino || showFitness)

        //Accessibility and transit are basic
        //Other RITZ amenities shows if it has a corresponding url in rcHotelInfoUrlMap
        return listOf(
                Triple(
                        R.string.PROPERTY_DETAILS_OVERVIEW_TITLE,
                        R.drawable.ic_overview_10,
                        showOverview
                ),
                Triple(R.string.STAY_DINING_PLACES_TO_DINE, R.drawable.ic_dining_10, showDining),
                Triple(
                        R.string.HOUSEKEEPING_TITLE,
                        R.drawable.ic_house_keeping_10,
                        showHousekeeping
                ),
                Triple(
                        R.string.NEARBY_SEGMENT_TITLE_ATTRACTIONS,
                        R.drawable.ic_iconic_landmark_10,
                        showAttractions
                ),
                Triple(R.string.STAY_SPA_HOTEL, R.drawable.ic_spa_10, showSpa),
                Triple(R.string.RITZ_KIDS_PROMO_TITLE, R.drawable.ic_ritz_kids_10, showKids),
                Triple(R.string.RITZ_GOLF_PROMO_TITLE, R.drawable.ic_golf_10, showGolf),
                Triple(R.string.RITZ_TENNIS_PROMO_TITLE, R.drawable.ic_tennis_10, showTennis),
                Triple(R.string.RITZ_BEACH_PROMO_TITLE, R.drawable.ic_beach_10, showBeach),
                Triple(R.string.RITZ_CASINO_PROMO_TITLE, R.drawable.ic_casino_10, showCasino),
                Triple(R.string.STAY_FITNESS_RECREATION, R.drawable.ic_fitness_10, showFitness),
                Triple(
                        R.string.RITZ_ACTIVITIES_PROMO_TITLE,
                        R.drawable.ic_activity_10,
                        showActivities
                ),
                Triple(R.string.RITZ_EVENTS_PROMO_TITLE, R.drawable.ic_events_10, showEvents),
                Triple(R.string.RITZ_MAP_PROMO_TITLE, R.drawable.ic_resort_map_10, showMap),
                Triple(
                        R.string.PROPERTY_DETAILS_PARKING_AND_TRANSIT_TITLE,
                        R.drawable.ic_transportation_10,
                        showTransportation
                ),
                Triple(
                        R.string.PROPERTY_DETAILS_ACCESSIBILITY_TITLE,
                        R.drawable.ic_accessibility_10,
                        true
                )
        )
    }

    private suspend fun loadRCHotelInfoUrl(marshaCode: String) {
        val hotelInfoRCBaseUrl = contentResolver.getString(R.string.HOTEL_INFO_RC_BASE_URL)
        val rCLocale = contentResolver.getString(R.string.HOTEL_INFO_RC_LOCALE)

        propertyRepository.getRCPropertyInfo().let { rcHotelInfoModel ->
            val hotelInfoMap = rcHotelInfoModel.rcPropertyInfoData[
                    marshaCode.uppercase(
                            Locale.getDefault()
                    )
            ]
            if (hotelInfoMap != null) {
                hotelInfoMap[RC_KEY_PROPPATH]?.let { proppath ->
                    rcHotelInfoUrlMap[RC_KEY_OVERVIEW] = rcHotelInfoModel.getUrl(
                            hotelInfoMap, hotelInfoRCBaseUrl,
                            rCLocale, RC_KEY_OVERVIEW, proppath
                    )
                    rcHotelInfoUrlMap[RC_KEY_DINING] = rcHotelInfoModel.getUrl(
                            hotelInfoMap, hotelInfoRCBaseUrl,
                            rCLocale, RC_KEY_DINING, proppath
                    )
                    rcHotelInfoUrlMap[RC_KEY_ATTRACTION] = rcHotelInfoModel.getUrl(
                            hotelInfoMap, hotelInfoRCBaseUrl,
                            rCLocale, RC_KEY_ATTRACTION, proppath
                    )
                    rcHotelInfoUrlMap[RC_KEY_SPA] = rcHotelInfoModel.getUrl(
                            hotelInfoMap, hotelInfoRCBaseUrl,
                            rCLocale, RC_KEY_SPA, proppath
                    )
                    rcHotelInfoUrlMap[RC_KEY_KIDS] = rcHotelInfoModel.getUrl(
                            hotelInfoMap, hotelInfoRCBaseUrl,
                            rCLocale, RC_KEY_KIDS, proppath
                    )
                    rcHotelInfoUrlMap[RC_KEY_GOLF] = rcHotelInfoModel.getUrl(
                            hotelInfoMap, hotelInfoRCBaseUrl,
                            rCLocale, RC_KEY_GOLF, proppath
                    )
                    rcHotelInfoUrlMap[RC_KEY_TENNIS] = rcHotelInfoModel.getUrl(
                            hotelInfoMap, hotelInfoRCBaseUrl,
                            rCLocale, RC_KEY_TENNIS, proppath
                    )
                    rcHotelInfoUrlMap[RC_KEY_BEACH] = rcHotelInfoModel.getUrl(
                            hotelInfoMap, hotelInfoRCBaseUrl,
                            rCLocale, RC_KEY_BEACH, proppath
                    )
                    rcHotelInfoUrlMap[RC_KEY_CASINO] = rcHotelInfoModel.getUrl(
                            hotelInfoMap, hotelInfoRCBaseUrl,
                            rCLocale, RC_KEY_CASINO, proppath
                    )
                    rcHotelInfoUrlMap[RC_KEY_FITNESS] = rcHotelInfoModel.getUrl(
                            hotelInfoMap, hotelInfoRCBaseUrl,
                            rCLocale, RC_KEY_FITNESS, proppath
                    )
                    rcHotelInfoUrlMap[RC_KEY_ACTIVITIES] = rcHotelInfoModel.getUrl(
                            hotelInfoMap, hotelInfoRCBaseUrl,
                            rCLocale, RC_KEY_ACTIVITIES, proppath
                    )
                    rcHotelInfoUrlMap[RC_KEY_EVENTS] = rcHotelInfoModel.getUrl(
                            hotelInfoMap, hotelInfoRCBaseUrl,
                            rCLocale, RC_KEY_EVENTS, proppath
                    )
                    rcHotelInfoUrlMap[RC_KEY_MAP] = rcHotelInfoModel.getUrl(
                            hotelInfoMap, hotelInfoRCBaseUrl,
                            rCLocale, RC_KEY_MAP, proppath
                    )
                }
            }
        }
    }

    private fun handleRCFeatureTileClick(@StringRes title: Int) {
        //Navigate to web view
        val url: String? = when (title) {
            R.string.NEARBY_SEGMENT_TITLE_ATTRACTIONS -> rcHotelInfoUrlMap[RC_KEY_ATTRACTION]
            R.string.STAY_DINING_PLACES_TO_DINE -> rcHotelInfoUrlMap[RC_KEY_DINING]
            R.string.STAY_SPA_HOTEL -> rcHotelInfoUrlMap[RC_KEY_SPA]
            R.string.STAY_FITNESS_RECREATION -> rcHotelInfoUrlMap[RC_KEY_FITNESS]

            // the following only display if there is a URL available in JSON
            R.string.PROPERTY_DETAILS_OVERVIEW_TITLE -> rcHotelInfoUrlMap[RC_KEY_OVERVIEW]
            R.string.RITZ_KIDS_PROMO_TITLE -> rcHotelInfoUrlMap[RC_KEY_KIDS]
            R.string.RITZ_GOLF_PROMO_TITLE -> rcHotelInfoUrlMap[RC_KEY_GOLF]
            R.string.RITZ_TENNIS_PROMO_TITLE -> rcHotelInfoUrlMap[RC_KEY_TENNIS]
            R.string.RITZ_BEACH_PROMO_TITLE -> rcHotelInfoUrlMap[RC_KEY_BEACH]
            R.string.RITZ_CASINO_PROMO_TITLE -> rcHotelInfoUrlMap[RC_KEY_CASINO]
            R.string.RITZ_ACTIVITIES_PROMO_TITLE -> rcHotelInfoUrlMap[RC_KEY_ACTIVITIES]
            R.string.RITZ_EVENTS_PROMO_TITLE -> rcHotelInfoUrlMap[RC_KEY_EVENTS]
            R.string.RITZ_MAP_PROMO_TITLE -> rcHotelInfoUrlMap[RC_KEY_MAP]
            else -> null
        }
        url?.let {
            navigateAndLogBreadcrumb(
                    HotelDetailsEvents.NavigateToWebView(url = it),
                    "$WEB_VIEW $it"
            )
        } ?: run {
            // if there isn't a URL in the JSON then fetch from API on screen load
            when (title) {
                R.string.NEARBY_SEGMENT_TITLE_ATTRACTIONS -> navigateAndLogBreadcrumb(
                        HotelDetailsEvents.NavigateToAttractions, ATTRACTIONS
                )

                R.string.STAY_DINING_PLACES_TO_DINE -> navigateAndLogBreadcrumb(
                        HotelDetailsEvents.NavigateToDining(getOriginPageName()), DINING
                )

                R.string.STAY_SPA_HOTEL -> navigateAndLogBreadcrumb(
                        HotelDetailsEvents.NavigateToSpa, SPA
                )

                R.string.STAY_FITNESS_RECREATION -> navigateAndLogBreadcrumb(
                        HotelDetailsEvents.NavigateToFitness, FITNESS
                )

                R.string.HOUSEKEEPING_TITLE -> navigateAndLogBreadcrumb(
                        HotelDetailsEvents.NavigateToHousekeeping, HOUSEKEEPING
                )

                else -> null
            }
        }
    }

    /**
     * gets originPageName Booking or ActiveStay
     */
    private fun getOriginPageName(): String {
        return if (isBookingEnabled) {
            BookingAnalytics.PAGE_NAME
        } else {
            GuestExperienceAnalytics.PAGE_NAME
        }
    }

    /**
     * To get content description for ADA of favorite button
     */
    private suspend fun getHeartButtonAda(favoriteIconStatus: Boolean): Int {
        val isWishlistFeatureFlagOn = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_WISHLIST_FEATURE
        )
        return when {
            !favoriteIconStatus && isWishlistFeatureFlagOn -> R.string.SAVE_TO_WISHLIST_TITLE
            else -> R.string.REMOVE_FROM_WISHLIST_TITLE
        }
    }

    private fun navigateAndLogBreadcrumb(event: HotelDetailsEvents, logMessage: String) {
        logBreadcrumb(this::class.java, "Sub Screen Selected", logMessage)
        sendEvent(event)
    }

    fun trackMarshaCode() {
        viewModelScope.launch {
            val marshaCode = selectedPropertyId ?: bookingFlow.first().search.area.property?.propertyCode.orEmpty()
            tracker.trackMarsha(marshaCode)
        }
    }

    /**
     * Callback to be called after Sharing Message is built to send the event to Fragment
     */
    private val onSharingMessageCallback: (
            String,
            String,
            String,
            String
    ) -> Unit =
            { message: String, analyticsPageName: String, propertyCode: String, emailSubject: String ->
                logBreadcrumb(this::class.java, "onSharingMessageCallback", "$SHARE $message")
                sendEvent(
                        HotelDetailsEvents.NavigateToShare(
                                message,
                                analyticsPageName,
                                propertyCode,
                                emailSubject
                        )
                )
            }
}
