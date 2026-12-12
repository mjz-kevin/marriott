package com.marriott.mrt.v10.features.booking.sub_features.offer_details.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.isGreaterThan
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.offer.OfferModel
import com.marriott.mrt.v10.core.persistence.models.user.daysSinceJoiningFromZero
import com.marriott.mrt.v10.core.persistence.models.user.getMemberLevelDescription
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.offers.OfferRepository
import com.marriott.mrt.v10.core.repositories.offers.observeOffer
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.CrashReporterUtils.getSearchDataForHotelDetailsMoment
import com.marriott.mrt.v10.core.util.DateUtils.toDate
import com.marriott.mrt.v10.core.util.MbopOfferSearchCriteriaHelper
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.formatDate
import com.marriott.mrt.v10.core.util.filterTerminalValues
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class OfferDetailsViewModel @Inject constructor(
        private val authManager: AuthManager,
        private val bookingRepository: BookingRepository,
        private val contentResolver: MRTContentResolver,
        private val offerRepository: OfferRepository,
        private val userRepository: UserRepository,
        private val dateResolver: MRTDateResolver,
        private val featureFlagRepository: FeatureFlagRepository,
        private val propertyRepository: PropertyRepository,
        private val analytics: OfferDetailsAnalytics,
        private val stringResolver: MRTContentResolver
) : MarriottBaseViewModel<OfferDetailsState, OfferDetailsEvents>(analytics) {

    private val bookingFlow: Flow<BookingModel> = bookingRepository.booking()
    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }
    private val dateFormatter by lazy {
        dateResolver.getDateFormatter(R.string.DATE_MONTH_SINGLE_DAY_LONG)
    }

    /**
     * Parameters for [fetchOfferDetails] that may be provided from navigation arguments if we're coming from a deep link.
     * We hold on to these so that we can provide them back to [fetchOfferDetails] if we need to reload the offer details from that deep link.
     */
    private var offerIdForLoad: String? = null
    private var originPageName: String? = null
    private var isFromHotelDetails: Boolean = false
    private var defaultImageRes: Int = R.drawable.mbop_default_01

    private var offerModel: OfferModel? = null
    private var isMultiPropertySearch: Boolean = false

    private var isMGPYourSearchEnabled: Boolean = false

    override fun buildInitialState() = OfferDetailsState()

    init {
        viewModelScope.launch {
            isMGPYourSearchEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MGP_YOUR_SEARCH_REDESIGN
            )

            // reset the selected offer
            if (bookingFlow.first().staging.area.offer != null) {
                bookingRepository.updateArea(shouldSave = !isMGPYourSearchEnabled) {
                    copy(
                            offer = null
                    )
                }
            }
        }
    }

    fun onBackClicked() = sendEvent(OfferDetailsEvents.NavigateBack)

    fun onShareClicked() = sendEvent(
            OfferDetailsEvents.OnShareClicked(offerModel?.offerUrl, analytics.pageName())
    )

    fun onTermsClicked() = currentState.termsAndConditions?.let {
        sendEvent(OfferDetailsEvents.NavigateToTerms(it))
    }

    /**
     * If this is a multi-property offer and FF is enabled,
     * removes the special rate codes for this one Booking search.
     *
     * If user hasn't already selected a location or property           -> Search Location
     * If user has enabled flexible dates search                        -> Flex Dates Calendar
     * If user has already selected eligible dates for offer            -> RLM
     * If user has selected dates but they are NOT valid for offer      -> Calendar + Toast
     * If user has NOT yet selected dates                               -> Calendar
     */
    fun onSearchButtonClicked() = viewModelScope.launch {
        updateState { copy(isButtonLoading = true) }
        val areaModel = bookingFlow.first().staging.area
        bookingRepository.updateArea(shouldSave = !isMGPYourSearchEnabled) {
            copy(
                    offer = offerModel
            )
        }

        if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_FEATURE)) {
            if (isFromHotelDetails) {
                applyHotelDetailsOffer()
            } else {
                // remove all special rate codes and only search for the native offer
                bookingRepository.updateStaging(shouldSave = !isMGPYourSearchEnabled) {
                    copy(rateNameCodes = emptyList())
                }
            }
        }

        if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MBOP_ANYWHERE)) {
            bookingRepository.updateArea(shouldSave = !isMGPYourSearchEnabled) {
                copy(isAnywhereSearchFlow = isMultiPropertySearch)
            }
        }

        if (offerModel?.isMultiPropertyOffer == false && areaModel.property == null) {
            offerModel?.participatingProperties?.firstOrNull()?.let { propertyId ->
                fetchPropertyInfo(propertyId)
            }
        }

        analytics.trackSearchAction()
        updateState { copy(isButtonLoading = false) }

        val updatedSearch = bookingFlow.first().staging
        val navEvent = when {
            updatedSearch.area.isMBOPAnywhereSearch -> navigateToCalendar(showOfferNudge = true)

            !updatedSearch.area.isLocationOrPropertySelected -> OfferDetailsEvents.NavigateToSearchLocation(
                    featureFlagRepository.isFlagEnabled(
                            FeatureFlagEntry.MGP_SEARCH_LOCATION_REDESIGN
                    )
            )

            updatedSearch.flexibleDate -> OfferDetailsEvents.NavigateToFlexCalendar

            updatedSearch.areDatesValidForOffer() == true -> OfferDetailsEvents.NavigateToRoomList

            updatedSearch.startDate != null && updatedSearch.areDatesValidForOffer() == false -> {
                navigateToCalendar(showOfferNudge = true)
            }

            else -> navigateToCalendar(showOfferNudge = false)
        }
        CrashReporter.endTransaction(
                tag = CrashReporter.CrashReporterConstants.TRANSACTION_HOTEL_DETAILS,
                endReason = navEvent::class.java.simpleName,
                properties = updatedSearch.getSearchDataForHotelDetailsMoment(dateResolver)
        )
        sendEvent(navEvent)
    }

    /**
     *
     * Fetches property info and adds it to the booking model.
     *
     * @param propertyId - the id of the property for which we want to fetch info
     */
    private suspend fun fetchPropertyInfo(propertyId: String) {
        propertyRepository.getPropertyInformation(
                propertyId
        ).observeProperty().filterTerminalValues().first().value()?.let {
            val property = SelectedPropertyModel(
                    it.propertyCode,
                    it.propertyName,
                    it.brandCode
            )
            bookingRepository.updateArea(
                    shouldSave = !isMGPYourSearchEnabled
            ) { copy(property = property, location = null) }
        }
    }

    /**
     * Kicks off the process of fetching offer details, proceeding to process and display the results if possible.
     *
     * @param offerId - the id of the offer for which we want to fetch details
     * @param offerOriginPageName - the origin page name used for analytics
     * @param offerIsFromHotelDetails - flag indicating if the offer came from hotel details
     * @param offerFallbackImageRes - fallback image resource to show with the offer
     */
    fun fetchOfferDetails(
            offerId: String?,
            offerOriginPageName: String?,
            offerIsFromHotelDetails: Boolean,
            offerFallbackImageRes: Int?
    ) {
        offerIdForLoad = offerId
        originPageName = offerOriginPageName
        isFromHotelDetails = offerIsFromHotelDetails
        defaultImageRes = offerFallbackImageRes?.zeroOrNegativeToNull()
                ?: R.drawable.mbop_default_01

        analytics.setOriginPage(originPageName)

        viewModelScope.launch {
            // check if offers FF is on
            val isOfferAvailable = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MBOP_FEATURE
            )

            if (isOfferAvailable && offerId != null) {
                val booking = bookingFlow.first()
                offerRepository.getOfferById(offerId).observeOffer().filterTerminalValues().firstOrNull()?.let {
                    if (it.isSuccess) {
                        it.value()?.let { offer ->
                            processOfferDetailsResponse(booking, offer)
                        }
                    } else {
                        it.getApiError()?.let { error ->
                            processOfferDetailsError(error)
                        }
                    }
                } ?: sendEvent(OfferDetailsEvents.DisplayErrorMessage())
            } else {
                sendEvent(OfferDetailsEvents.DisplayErrorMessage())
            }
        }
    }

    /**
     * Processes an offer details response, proceeding to show the offer.
     *
     * @param booking - the active booking model
     * @param offer - the [OfferModel] resulting from our call to get offer details
     */
    private fun processOfferDetailsResponse(booking: BookingModel, offer: OfferModel) {
        offerModel = offer

        // check eligibility
        if (!offer.isBookable) { // if offer is not available send event message
            val bookableDateRange = dateResolver.stayDateFormatter(
                    offer.bookingStartDate,
                    offer.bookingEndDate,
                    alwaysShowYear = true
            )
            logExpiredOffer(offer.id, bookableDateRange, offer.title)
            sendEvent(
                    OfferDetailsEvents.DisplayErrorMessage(
                            R.string.OFFER_DETAILS_SCREEN_OFFER_NOT_AVAILABLE
                    )
            )
        }

        fetchRewardsAndTrackAnalytics(
                marshaCode = booking.staging.area.property?.propertyCode,
                offerId = offer.id,
                offerName = offer.title,
                isMultiProperty = offer.isMultiPropertyOffer
        )

        showOfferDetails(offer)
    }

    private fun fetchRewardsAndTrackAnalytics(
            marshaCode: String?,
            offerId: String,
            offerName: String,
            isMultiProperty: Boolean
    ) = viewModelScope.launch {
        val userRewardsModel = userRepository.rewards.observeUser().filterTerminalValues().first().value()

        analytics.trackState(
                OfferDetailsAnalyticsParams(
                        marshaCode = marshaCode,
                        offerId = offerId,
                        offerName = offerName,
                        isMultiProperty = isMultiProperty,
                        accountAge = userRewardsModel?.daysSinceJoiningFromZero()?.toString(),
                        accountCreateDate = userRewardsModel?.enrollmentDate,
                        accountNumber = userRewardsModel?.rewardsNumber,
                        pointsBalance = userRewardsModel?.availablePoints.toString(),
                        customerId = userRewardsModel?.altCustomerId,
                        memberLevel = userRewardsModel?.getMemberLevelDescription()
                )
        )
    }

    /**
     * Processes errors resulting from the call to get offer details - important for gated offers functionality.
     *
     * @param apiError - the [ApiError] returned by the operation
     */
    private fun processOfferDetailsError(apiError: ApiError) {
        // handle gated offers error types
        if (apiError.httpStatus == OfferModel.GATED_OFFER_ERROR_STATUS) {
            when (apiError.code) {
                OfferModel.OFFER_CODE_SIGN_IN_REQUIRED -> {
                    authManager.postSignInStatus(AuthStatus.SignInRequired)
                    refreshOfferDetailsOnSignIn()
                }
                OfferModel.OFFER_CODE_CUSTOMER_NOT_ELIGIBLE -> {
                    sendEvent(
                            OfferDetailsEvents.NavigateBackThenDisplayErrorMessage(
                                    stringResolver.getString(R.string.OFFER_DETAILS_SCREEN_OFFER_NOT_ELIGIBLE)
                            )
                    )
                }
            }
        } else {
            sendEvent(OfferDetailsEvents.DisplayErrorMessage())
        }
    }

    /**
     * Observe [AuthManager.signInStatusFlow], calling [fetchOfferDetails] when the user's [AuthStatus]
     * changes to [AuthStatus.UserSignedIn] or showing an error if the user elects not to sign in.
     */
    private fun refreshOfferDetailsOnSignIn() {
        viewModelScope.launch {
            val status = authManager.signInStatusFlow.filter {
                it == AuthStatus.UserSignedIn || it == AuthStatus.UserSignedOut
            }.first()
            if (status == AuthStatus.UserSignedIn) {
                fetchOfferDetails(
                        offerId = offerIdForLoad,
                        offerOriginPageName = originPageName,
                        offerIsFromHotelDetails = isFromHotelDetails,
                        offerFallbackImageRes = defaultImageRes
                )
            } else if (status == AuthStatus.UserSignedOut) {
                sendEvent(
                        OfferDetailsEvents.DisplayErrorMessage(
                                R.string.OFFER_DETAILS_SCREEN_OFFER_NOT_ELIGIBLE
                        )
                )
            }
        }
    }

    /**
     * Updates view state with details from an [OfferModel].
     *
     * @param offer - the [OfferModel] resulting from our call to get offer details
     */
    private fun showOfferDetails(offer: OfferModel) {
        val termsText = "${offer.termsAndConditions.orEmpty()}\n${offer.additionalTerms.orEmpty()}".trim().orNull()
        isMultiPropertySearch = !isFromHotelDetails && offer.applicablePropertiesCount.isGreaterThan(
                1
        ) == true
        val searchButtonText = if (isMultiPropertySearch) {
            contentResolver.getString(
                    R.string.SEARCH_NUMBER_HOTELS_LABEL,
                    decimalFormatter.format(
                            offer.applicablePropertiesCount
                    )
            )
        } else {
            contentResolver.getString(R.string.SEARCH_LABEL)
        }

        // Only use default color for single property offers from Home screen and
        // property pre-selected scenarios.
        val offerTagTint = R.color.icon_default

        val minimumStayText = contentResolver.getQuantityString(
                R.plurals.CAPITAL_NIGHTS_PLURAL,
                offer.minimumStay.getOrDefault(1),
                offer.minimumStay.getOrDefault(1)
        )
        val startDateText = dateFormatter.formatDate(offer.stayStartDate.toDate())
        val endDateText = dateFormatter.formatDate(offer.stayEndDate.toDate())

        updateState {
            copy(
                    title = offer.title,
                    offerTagTint = offerTagTint,
                    imageUrl = offer.imageUrl,
                    imageCaption = offer.imageCaptionText.orEmpty(),
                    fallbackImageRes = defaultImageRes,
                    description = offer.description,
                    descriptionTeaser = offer.descriptionTeaser,
                    minimumStay = minimumStayText,
                    termsAndConditions = termsText,
                    isLoading = false,
                    searchButtonText = searchButtonText,
                    startDate = startDateText,
                    endDate = endDateText,
            )
        }
    }

    /**
     * Updates the Toolbar visibility and focusability of attributes for TalkBack ADA.
     * Called based on the scroll / expanded status of the bottom sheet.
     */
    fun setToolbarVisibility(isVisible: Boolean) = updateState {
        copy(
                isToolbarVisible = isVisible
        )
    }

    /**
     * send log to embrace to track any offers that are expired
     */
    private fun logExpiredOffer(offerId: String, bookableDateRange: String, offerName: String) =
            CrashReporter.logWarning(
                    title = "Expired Offer Error",
                    message = "androidOffer query: Offer is not bookable anymore",
                    properties = mutableMapOf<String, Any>().apply {
                        this["operationName"] = "androidOffer"
                        this["offerId"] = offerId
                        this["offerName"] = offerName
                        this["bookableDateRange"] = bookableDateRange
                        this["currentDate"] = dateResolver.dateToString(
                                Calendar.getInstance().time
                        ).orEmpty()
                    }
            )

    private suspend fun applyHotelDetailsOffer() {
        val offer = offerModel ?: return
        MbopOfferSearchCriteriaHelper.applyForHotelDetailsOffer(
            bookingRepository = bookingRepository,
            offer = offer,
            contentResolver = contentResolver,
            shouldSave = !isMGPYourSearchEnabled,
        )
    }

    private fun navigateToCalendar(showOfferNudge: Boolean) = OfferDetailsEvents.NavigateToCalendar(
            showOfferNudge = showOfferNudge,
            isMGPYourSearchEnabled = isMGPYourSearchEnabled
    )
}
