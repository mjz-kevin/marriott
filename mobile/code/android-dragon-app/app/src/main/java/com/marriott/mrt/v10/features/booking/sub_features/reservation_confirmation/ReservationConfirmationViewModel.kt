package com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation

import android.content.SharedPreferences
import androidx.annotation.DrawableRes
import androidx.lifecycle.asFlow
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.getOrTrue
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.launchIO
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.OrderAddedToProfile
import com.marriott.mrt.v10.core.persistence.models.booking.RoomReservationMetadata
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.filter.CurrencyType
import com.marriott.mrt.v10.core.persistence.models.join.PrefillJoinUserInfo
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatusModel
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMContentRepository
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.exchange_rate.ExchangeRateRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.convertRatePrice
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.guest.TemporaryGuestInfo
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.NUARepository
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.observeNUAStatus
import com.marriott.mrt.v10.core.repositories.order.OrderRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.PaymentMethodsRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.observePaymentMethods
import com.marriott.mrt.v10.core.repositories.products.ProductsRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.search.PickUpWhereYouLeftOffRepository
import com.marriott.mrt.v10.core.repositories.trips.DTTTripsRouter
import com.marriott.mrt.v10.core.repositories.trips.OrderIds
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.upsell.RoomUpgradeRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.util.DateUtils.calculateNumberOfNights
import com.marriott.mrt.v10.core.util.DateUtils.isWithin72Hours
import com.marriott.mrt.v10.core.util.DateUtils.toDate
import com.marriott.mrt.v10.core.util.SonderUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.formatMs
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.core.util.payments.CreditCardType
import com.marriott.mrt.v10.features.booking.common.ReservationUtils
import com.marriott.mrt.v10.features.booking.sub_features.custom_brands.utils.CustomBrand
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.tracker.ReservationConfirmationMarketingTracker
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationAnalytics
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationAnalyticsModel
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationEvents
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationIntent
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationState
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationTracker
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.room_preferences.RoomPreferenceUiItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.summary_of_charges.SummaryOfChargesUiItem
import com.marriott.mrt.v10.features.booking.sub_features.upsell.room_upgrade.view_model.RoomUpgradeActions
import com.marriott.mrt.v10.features.booking.sub_features.upsell.room_upgrade.view_model.RoomUpgradeAnalytics
import com.marriott.mrt.v10.features.booking.sub_features.upsell.room_upgrade.view_model.RoomUpgradeNestedViewModel
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.features.trips.sub_features.nua.adapter.NUAStatusItem
import com.marriott.mrt.v10.features.wishlist.common.WishListActionResult
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActionImpl
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActions
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandMarketingItemMathUseCase
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandMarketingTileActions
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandMarketingTileItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.DecimalFormat
import java.util.Date
import javax.inject.Inject
import javax.inject.Named

@HiltViewModel
class ReservationConfirmationViewModel @Inject constructor(
    private val applicationScope: CoroutineScope,
    private val authManager: AuthManager,
    private val reservationUtils: ReservationUtils,
    private val bookingRepository: BookingRepository,
    private val propertyRepository: PropertyRepository,
    private val paymentMethodsRepository: PaymentMethodsRepository,
    private val userRepository: UserRepository,
    private val contentResolver: MRTContentResolver,
    private val tripsContentProvider: TripsContentProvider,
    private val dateResolver: MRTDateResolver,
    private val featureFlagRepository: FeatureFlagRepository,
    private val analytics: ReservationConfirmationAnalytics,
    private val tracker: ReservationConfirmationTracker,
    private val marketingTracker: ReservationConfirmationMarketingTracker,
    private val exchangeRateRepository: ExchangeRateRepository,
    private val configRepository: ConfigRepository,
    private val orderRepository: OrderRepository,
    private val pickUpWhereYouLeftOffRepository: PickUpWhereYouLeftOffRepository,

    // trips dependencies
    private val tripsRepository: TripsRepository,
    private val nuaRepository: NUARepository,
    private val dttTripsRouter: DTTTripsRouter,

    // loyalty dependencies
    private val wishlistRepository: WishlistRepository,
    @Named(SharedPreferenceConstants.LoyaltyPrefs.NAME) private val loyaltySharedPrefs: SharedPreferences,

    // upsell dependencies
    private val demContentRepository: DEMContentRepository,
    private val coBrandRepository: CoBrandRepository,
    private val roomUpgradeRepository: RoomUpgradeRepository,
    private val productsRepository: ProductsRepository,
    private val roomUpgradeAnalytics: RoomUpgradeAnalytics
) :
    MarriottBaseComposeViewModel<ReservationConfirmationState, ReservationConfirmationEvents, ReservationConfirmationIntent>(
        analytics
    ),
    NUAStatusItem.NUAStatusAction,
    WishListInfoActions by WishListInfoActionImpl(
        wishlistRepository,
        userRepository,
        contentResolver,
        featureFlagRepository
    ),
    RoomUpgradeActions,
    CoBrandMarketingTileActions {

    companion object {
        private const val ANALYTICS_PREFIX_CHASE_INSTANT_CREDIT_CARD_TYPE =
            "Chase Instant Credit - "
        private const val LAST_NAME_INDEX = 1
    }

    /**
     * UPSELL TEAM
     * Nested VM for logic related to Room Upgrade feature within Reservation Confirmation
     * https://marriottcloud.atlassian.net/browse/APP-100
     */
    val roomUpgradeVM: RoomUpgradeNestedViewModel by lazy {
        RoomUpgradeNestedViewModel(
            authManager = authManager,
            bookingRepository = bookingRepository,
            featureFlagRepository = featureFlagRepository,
            contentResolver = contentResolver,
            dateResolver = dateResolver,
            roomUpgradeRepository = roomUpgradeRepository,
            productsRepository = productsRepository,
            roomUpgradeAnalytics = roomUpgradeAnalytics,
            nuaRepository = nuaRepository,
            actions = this
        ).also(::observeRoomUpgradeState)
    }

    private var memberPromptShown = false
    private val bookingFlow = bookingRepository.booking()
    private var completedReservation: BookingModel? = null

    private val isAuthenticated = authManager.customerIdOrEmpty.isNotBlank()
    private var nuaStatusModelState: MRTModelState<NUATripStatusModel>? = null
    private var tripDetailsModelState: MRTCustomerModelState<TripDetailsModel>? = null
    private val rewardsFlow = userRepository.rewards.observeUser().filterTerminalValues()
    private val promotionsFlow = userRepository.promotions.observeUser().filterTerminalValues()
    private var observePointsBalanceJob: Job? = null
    private var isMGPYourSearchEnabled: Boolean = false
    private var isPUWYLOFeatureEnabled: Boolean = FeatureFlagEntry.PICK_UP_WHERE_YOU_LEFT_OFF_BOOKING_FEATURE.defaultValueAsBoolean
    private var primaryImageUrl: String = ""
    private var usedPoints: Boolean = false
    private var isModifyBooking: Boolean = false
    private var analyticsJob: Job? = null

    private val selectedDateFormatter by lazy {
        dateResolver.getDateFormatter(R.string.API_DEFAULT_FORMAT)
    }

    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }

    init {
        viewModelScope.launchIO {
            isMGPYourSearchEnabled =
                featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MGP_YOUR_SEARCH_REDESIGN)

            isPUWYLOFeatureEnabled = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.PICK_UP_WHERE_YOU_LEFT_OFF_BOOKING_FEATURE)
            completedReservation = bookingFlow.first()

            initializeWishlistOrFavoriteStatus()
            initializeReservationConfirmation()

            if (isPUWYLOFeatureEnabled) {
                deletePUWYLORecord()
            }

            forceRefreshTripsAndUserData()
        }
    }

    /**
     * Force deduct points for multi room redemption reservations. Only occurs with Multi room redemption bookings like
     * point reservation or cash and points reservations with more than one room.
     *
     * Needs to happen before we retrieve trips data so that all the rooms get attached to the parent confirmation number. So we don't have
     * these calls happening asynchronously as a result like the other calls on [forceRefreshTripsAndUserData]
     */
    private suspend fun deductPointsIfMultiRoom() {
        // check if the reservation is a multi-room redemption
        if (completedReservation?.isMultiRoom() == true &&
            completedReservation?.reservation?.confirmation?.roomReservationMetadata?.isNotEmpty() == true &&
            completedReservation?.isBookingWithPoints() == true
        ) {
            val completedReservation = completedReservation
            completedReservation?.reservation?.confirmation?.let { confirmationModel ->
                val response = orderRepository.deductPointsFromEachRoom(
                    booking = completedReservation,
                    confirmationModel = confirmationModel
                )

                when (response) {
                    is Either.Failure -> {} //TODO: APP-32064 MRB Error Handling
                    is Either.Success -> bookingRepository.updateReservation {
                        copy(confirmation = response.value)
                    }
                }
            }
        }
    }

    override fun buildInitialState() = ReservationConfirmationState()

    override fun onCleared() {
        addAnalytics() // more as a "just in case" it wasn't getting done elsewhere
        super.onCleared()
    }

    override fun nuaButtonSelected(nuaTripStatus: NUATripStatus) {
        when (nuaTripStatus) {
            NUATripStatus.ELIGIBLE -> {
                sendEvent(
                    ReservationConfirmationEvents.NavigateToNUARequest(
                        currentState.confirmationNumber.orEmpty()
                    )
                )
            }

            NUATripStatus.PENDING -> {
                sendEvent(ReservationConfirmationEvents.NavigateToNUAModify(currentState.brandCode))
            }

            else -> {
                updateState { copy(nuaStatusItem = null) }
            }
        }
    }

    private fun onRateSplitInfoClicked() {
        sendEvent(ReservationConfirmationEvents.NavigateToPreferredCurrencyDialog)
    }

    /**
     * Submits analytics tracking for the completed reservation.
     */
    override fun addAnalytics() {
        if (analyticsJob != null) return // don't do this multiple times
        analyticsJob = applicationScope.launchIO {
            // only proceed IF we have completed existing reservation data available
            val booking: BookingModel = completedReservation ?: return@launchIO
            val cart = booking.reservation.finalCart
            if (isModifyBooking) {
                val analyticsModel = bookingRepository.getAnalyticsModel()
                analytics.trackModifyStates(
                    booking, analyticsModel, roomUpgradeVM.numberOfUpsellRooms
                )
            } else {
                val nightlyRateUSD =
                    booking.roomRate.selectedRate?.productRates?.firstOrNull()?.avgNightlyRate?.run {
                        exchangeRateRepository.convertRatePrice(this, CurrencyType.USD)
                    }?.originValue.getOrDefault()
                val taxesAndFeesUSD = booking.reservation.finalCart?.totalTaxesAndFees?.run {
                    exchangeRateRepository.convertRatePrice(this, CurrencyType.USD)
                }
                val subTotalRateUSD = booking.reservation.finalCart?.subTotalRate?.run {
                    exchangeRateRepository.convertRatePrice(this, CurrencyType.USD)
                }
                val marshaCode = booking.search.area.property?.propertyCode.orEmpty()
                val petFee = propertyRepository.getPolicyInformation(marshaCode).observeProperty()
                    .filterTerminalValues().first().value()?.petsPolicyNonRefundableFee
                analytics.trackStates(
                    bookingModel = booking,
                    cardType = getCreditCardType(),
                    analyticsModel = ReservationConfirmationAnalyticsModel(
                        nightlyRateUSD = nightlyRateUSD,
                        taxesAndFeesUSD = taxesAndFeesUSD,
                        usedPoints = usedPoints,
                        petFee = petFee,
                        subTotalRateUSD = subTotalRateUSD
                    ),
                    numberOfUpsellRooms = roomUpgradeVM.numberOfUpsellRooms,
                    cartModel = cart
                )
                trackConfirmation(booking)
            }
        }
    }

    private fun trackDoneClicked() {
        tracker.trackDoneAction()
    }

    private fun trackConfirmation(booking: BookingModel) {
        tracker.trackConfirmation(bookingModel = booking, usedPoints)
        marketingTracker.trackBookingSuccessPage(booking)
    }

    /**
     * Used to provide VM Lifecycle CoroutineScope to nested VMs (ex. [RoomUpgradeNestedViewModel])
     */
    override val nestedScope: CoroutineScope = viewModelScope

    override fun getCompletedReservation(): BookingModel? = completedReservation

    /**
     * Force refreshes TripDetails data via ModelState
     * (to ensure no duplicate calls if accessed via multiple coroutines).
     */
    override suspend fun forceRefreshTripDetails(): LoadingState<TripDetailsModel>? =
        tripDetailsModelState?.observeTripDetails(forceRefresh = true)
            ?.filterTerminalValues()
            ?.first()

    override suspend fun getPropertyInfo(bookingModel: BookingModel) =
        bookingModel.search.area.property?.propertyCode?.let {
            propertyRepository.getPropertyInformation(it).observeProperty()
                .filterTerminalValues().first().value()
        }

    override fun onMarketingItemClicked(destinationUrl: String) {
        sendEvent(
            ReservationConfirmationEvents.NavigateToCoBrandWebView(
                destinationUrl
            )
        )
    }

    /**
     * Updates the UI with the payment information used for the reservation.
     */
    fun populatePaymentSummary(
        cardType: String,
        cardLabel: String?,
        cardNumber: String,
        @DrawableRes cardImage: Int,
        summaryTiles: List<SummaryOfChargesUiItem>,
        preferenceTiles: List<RoomPreferenceUiItem>,
        preferenceHeading: Int?
    ) {
        updateState {
            copy(
                cardNumber = cardNumber,
                cardType = cardType,
                cardLabel = cardLabel,
                cardTypeIconResId = cardImage,
                summaryOfChargeListItems = summaryTiles,
                preferenceListItems = preferenceTiles,
                preferenceHeading = preferenceHeading
            )
        }
    }

    fun onShareCardClicked() = completedReservation?.let { booking ->
        viewModelScope.launchIO {
            sendEvent(ReservationConfirmationEvents.DisplayFullScreenLoader(true))
            runCatching {
                val property = booking.search.area.property?.let {
                    propertyRepository.getPolicyInformation(it.propertyCode)
                        .observeProperty().filterTerminalValues().first().value()
                }
                reservationDetailsString(booking, property, onMessageForSharingCallback, true)
            }.onFailure {
                sendEvent(ReservationConfirmationEvents.DisplayFullScreenLoader(false))
            }
        }
    }

    fun dataForAnalytics(pointsForAnalytics: Boolean, isModifyBookingForAnalytics: Boolean) {
        usedPoints = pointsForAnalytics
        isModifyBooking = isModifyBookingForAnalytics
        addAnalytics()
    }

    /**
     * Save a user's changes to this hotel's favorite state in the background
     * that way if they navigate away it will still finish saving.
     *
     * Immediately updates the heart icon to appear more responsive, but if there is a
     * failure to save their favorite, will uncheck the UI to accurately represent state.
     */
    fun onSaveCardClicked() = applicationScope.launch {
        completedReservation?.search?.area?.property?.propertyCode?.let { id ->

            //Look for wishlist FF and perform Save Property to wishlist else do favourite property
            if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_WISHLIST_FEATURE)) {
                // Save to wishlist
                saveToWishList(id)
                return@launch
            }
        }
    }

    fun onAddToCalenderCardClicked() = completedReservation?.let { booking ->
        viewModelScope.launch {
            sendEvent(ReservationConfirmationEvents.DisplayFullScreenLoader(true))
            runCatching {
                val property = booking.search.area.property?.let {
                    propertyRepository.getPolicyInformation(it.propertyCode)
                        .observeProperty().filterTerminalValues().first().value()
                }
                reservationDetailsString(booking, property, onMessageForCalendarCallback, false)
            }.onFailure {
                sendEvent(ReservationConfirmationEvents.DisplayFullScreenLoader(false))
            }
        }
    }

    fun onPrivacyRowClicked() = viewModelScope.launch {
        sendEvent(
            ReservationConfirmationEvents.NavigateToWebView(
                configRepository.config().first().getFullMobileNativeAppLink(
                    key = ConfigModelKeys.KEY_ABOUT_PRIVACY_URL,
                    contentResolver = contentResolver
                )
            )
        )
    }

    /**
     * callback on Custom Brand Complete Verification UI
     * takes the user to the Custom Brand specific url
     */
    fun onCustomBrandCompleteVerificationClicked() {
        viewModelScope.launch {
            completedReservation?.let { bookingModel ->
                val propertyInfo = getPropertyInfo(bookingModel)
                val customBrand = getCustomBrand(propertyInfo)
                val confirmationNumber =
                    bookingModel.reservation.confirmation?.getPrimaryConfirmationNumber()
                val firstAndLast: List<String>? =
                    getGuestName(bookingModel).takeIf { it.isNotEmpty() }?.split(" ")

                customBrand?.let { brand ->
                    analytics.trackOnCustomBrandCompleteVerificationAction()

                    when (brand) {
                        CustomBrand.SONDER -> {
                            SonderUtils.createPreArrivalUrl(
                                confirmationNumber = confirmationNumber.orEmpty(),
                                firstName = firstAndLast?.firstOrNull().orEmpty(),
                                lastName = firstAndLast?.getOrNull(LAST_NAME_INDEX).orEmpty(),
                                checkInDate = selectedDateFormatter.formatMs(
                                    bookingModel.search.startDate
                                )
                            )?.let { sonderUrl ->
                                sendEvent(
                                    ReservationConfirmationEvents.NavigateToWebView(sonderUrl)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * If not signed in, show member prompt and progress loader
     * If signed in, navigate to trips or check-in.
     */
    fun doneButtonClicked() = completedReservation?.let { booking ->
        viewModelScope.launch {
            if (authManager.customerId != null || memberPromptShown) {
                verifyAndNavigateToTrips(booking)
            } else {
                memberPromptShown = true
                val isOneClickJoinFeatureEnable = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_NEW_ONE_CLICK_JOIN
                )
                val navigateAction = if (isOneClickJoinFeatureEnable) {
                    ReservationConfirmationEvents.NavigateToOneClickJoinPage
                } else {
                    ReservationConfirmationEvents.NavigateToMemberPrompt(
                        booking.reservation.temporaryGuestInfo?.toPrefillJoinUserInfo(),
                    )
                }
                sendEvent(navigateAction)

                authManager.customerIdFlow.collect {
                    if (it.isNotEmpty()) {
                        showProgressLoader()
                        addBookingToProfile()
                    }
                }
            }
        }
        trackDoneClicked()
    }

    fun onModifyOrCancelClicked() = viewModelScope.launch {
        currentState.confirmationNumber?.let {
            val isNewReservationDetailsEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_NEW_RESERVATION_DETAILS
            )

            if (isNewReservationDetailsEnabled) {
                ReservationConfirmationEvents.NavigateToReservationDetails(it)
            } else {
                ReservationConfirmationEvents.NavigateToLegacyReservationDetails(it)
            }.run {
                sendEvent(this)
            }
        }
    }

    fun onBookAnotherRoomClicked() {
        viewModelScope.launch {
            val oldBooking: BookingModel = completedReservation ?: run {
                CrashReporter.logError(
                    title = "BookingModel [completedReservation] null",
                    message = "Missing BookingModel during onBookAnotherRoomClicked()"
                )
                return@launch
            }
            bookingRepository.clearBooking()
            val newBooking = bookingFlow.first()
            val newSearch = newBooking.search.copy(
                startDate = oldBooking.search.startDate,
                endDate = oldBooking.search.endDate,
                rateNameCodes = oldBooking.search.rateNameCodes,
                area = newBooking.search.area.copy(
                    property = oldBooking.search.area.property,
                    offer = oldBooking.search.area.offer
                )
            )

            val newReservation = newBooking.reservation.copy(
                paymentMethodId = oldBooking.reservation.paymentMethodId,
                confirmation = null,
                finalCart = null
            )

            bookingRepository.updateBooking {
                copy(search = newSearch, staging = newSearch, reservation = newReservation)
            }
            sendEvent(ReservationConfirmationEvents.NavigateToSearchOptions(isMGPYourSearchEnabled))
        }
    }

    fun onRateDetailsClicked() = sendEvent(ReservationConfirmationEvents.NavigateToRateDetails)

    /**
     * Function to request a refresh on NUA after a successful request.
     */
    fun refreshNUA() {
        nuaStatusModelState?.forceUpdate()
    }

    /**
     * Function to request we cancel our existing NUA request
     */
    fun cancelNUARequest() = viewModelScope.launch {
        currentState.confirmationNumber?.let {
            val propertyCode = completedReservation?.propertyCode ?: return@launch
            sendEvent(ReservationConfirmationEvents.DisplayFullScreenLoader(true))
            val nuaCancelResult = nuaRepository.cancelNUARequest(
                tripId = it,
                propertyId = propertyCode
            )
            sendEvent(ReservationConfirmationEvents.DisplayFullScreenLoader(false))
            if (nuaCancelResult.isSuccess) {
                sendEvent(ReservationConfirmationEvents.DisplayNUACancelSuccess)
                refreshNUA()
            }
        }
    }

    /**
     * Function to request we edit our existing NUA request
     */
    fun editNUARequest() {
        currentState.confirmationNumber?.let {
            sendEvent(ReservationConfirmationEvents.NavigateToNUARequest(it, true))
        }
    }

    /**
     * Function displays message box with the balance points after reservation.
     * */
    fun displayBalancePoints() {
        if (observePointsBalanceJob?.isActive != true) {
            observePointsBalanceJob = viewModelScope.launch {
                updateState { copy(balancePointsLoadingState = true) }

                // skipping the first cache result in the flow and will listen for new results to display.
                val points = rewardsFlow.drop(1).first().value()?.availablePoints

                val balancePointsMessage = contentResolver.getString(
                    R.string.POINTS_BALANCE_TITLE,
                    decimalFormatter.format(points)
                )
                updateState {
                    copy(
                        balancePointsLoadingState = false,
                        balancePointsMessage = balancePointsMessage
                    )
                }
            }
        }
    }

    /**
     * Updates Room Upgrade Cards if no NUA call is in progress.
     * We call this method after NUA response is collected in case of NUA call in progress
     */
    fun updateRoomUpgradeCards() {
        if (nuaStatusModelState?.currentValue?.isLoading?.not().getOrFalse()) {
            roomUpgradeVM.createRoomUpgradeCards()
        }
    }

    /**
     * Per pick up where you left off documentation, if the user makes any booking
     * delete the puwylo record stored:
     *
     * https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/395739889/PUWYLO+Technical+Summary
     */
    private suspend fun deletePUWYLORecord() {
        pickUpWhereYouLeftOffRepository.deletePickUpWhereYouLeftOffRecord()
    }

    private fun observeRoomUpgradeState(roomUpgradeVM: RoomUpgradeNestedViewModel) {
        viewModelScope.launch {
            roomUpgradeVM.viewState
                .asFlow()
                .collect { roomUpgradeState ->
                    updateState {
                        copy(roomUpgradeState = roomUpgradeState)
                    }
                }
        }
    }

    private fun initializeReservationConfirmation() = completedReservation?.let { booking ->
        viewModelScope.launch {
            val propertyInfo = getPropertyInfo(booking)
            primaryImageUrl = propertyInfo?.getPrimaryImage()?.imageUrl.orEmpty()

            if (isAuthenticated) {
                createMarketingTile(booking)
                checkNUAStatus(booking)
            }

            val confirmationText = confirmationText(booking)

            val isCustomBrand = customBrandsEnabled() && isCustomBrand(propertyInfo)

            updateState {
                copy(
                    brandCode = propertyInfo?.brandCode,
                    customBrand = isCustomBrand,
                    confirmationText = confirmationText,
                    confirmationNumber = booking.reservation.confirmation?.getPrimaryConfirmationNumber(),
                    hotelName = propertyInfo?.getLocalizedPropertyName(),
                    hotelImageUrl = propertyInfo?.getPrimaryImage()?.imageUrl,
                    bookingDate = getBookingDates(booking),
                    roomDetails = getRoomDetails(booking),
                    roomType = booking.roomRate.selectedRate?.roomDescription,
                    propertyAddress = propertyInfo?.fullAddress().orEmpty(),
                    propertyPhoneNo = propertyInfo?.phones?.firstOrNull().orEmpty(),
                    displayModifyBooking = isAuthenticated,
                    coBrandMarketingTileItem = coBrandMarketingTileItem,
                    isGroupBooking = booking.search.isGroupEventSearch,
                    isLoading = false,
                )
            }
        }
    }

    private suspend fun createMarketingTile(booking: BookingModel) {
        val marketingTileItemUtils = CoBrandMarketingItemMathUseCase(
            coBrandRepository = coBrandRepository,
            userRepository = userRepository,
            contentResolver = contentResolver,
            analytics = analytics,
            actions = this@ReservationConfirmationViewModel
        )
        marketingTileItemUtils.loadCoBrandMarketingTile(
            TargetMbox.ReservationConfirmation.RESERVATION_CONFIRMATION_CREDIT_CARD,
            booking.roomRate.selectedRate?.productRates?.firstOrNull()?.grandTotalRate
        ).value()?.let {
            processMarketingTileInfo(it)
        }
    }

    private fun TemporaryGuestInfo.toPrefillJoinUserInfo(): PrefillJoinUserInfo =
        PrefillJoinUserInfo(
            emailAddress = emailAddress,
            firstName = firstName,
            lastName = lastName,
            phoneNumber = phoneNumber,
            countryCode = countryCode,
            phoneNumberDialCode = phoneNumberDialCode,
            postalCode = postalCode
        )

    private suspend fun updateHeartIcon(isAdding: Boolean) = completedReservation?.let { booking ->
        withContext(Dispatchers.Main) {
            val favButtonAdaText =
                getContextMenuText(booking.search.area.property?.propertyCode.orEmpty())
            updateState {
                copy(
                    favoriteIconStatus = isAdding,
                    favoriteButtonAda = favButtonAdaText
                )
            }
        }
    }

    private fun showProgressLoader() = updateState { copy(isDoneButtonLoading = true) }

    private fun removeProgressLoader() = updateState { copy(isDoneButtonLoading = false) }

    private suspend fun confirmationText(booking: BookingModel): String {
        val email = when {
            booking.reservation.temporaryGuestInfo != null -> {
                booking.reservation.temporaryGuestInfo.alternateEmailAddress
                    ?: booking.reservation.temporaryGuestInfo.emailAddress
            }

            isAuthenticated -> {
                userRepository.userInfo.observeUser().filterTerminalValues().first()
                    .value()?.emails?.firstOrNull()?.emailAddress.orEmpty()
            }

            else -> ""
        }

        return "${contentResolver.getString(R.string.EMAIL_CONFIRMATION_TEXT)}\n$email"
    }

    private fun getBookingDates(booking: BookingModel): String {
        val startDate = Date(booking.search.startDate.getOrDefault())
        val endDate = Date(booking.search.endDate.getOrDefault())
        val nightsCount = startDate.calculateNumberOfNights(endDate)
        val numNightsLabel = contentResolver.getQuantityString(
            R.plurals.NIGHTS_PLURAL,
            nightsCount,
            nightsCount
        )
        val stayDate = dateResolver.stayDateFormatter(
            dateResolver.dateToString(startDate).orEmpty(),
            dateResolver.dateToString(endDate).orEmpty()
        )

        return "$stayDate ($numNightsLabel)"
    }

    private fun getRoomDetails(booking: BookingModel) = tripsContentProvider.getRoomsGuestsAndPetsLabel(
        booking.search.numberOfRooms,
        booking.search.numberOfGuests,
        booking.search.isSearchingWithPets
    )

    private suspend fun reservationDetailsString(
        booking: BookingModel,
        propertyPolicies: PropertyPoliciesModel?,
        callback: (String, String, String, String) -> Unit,
        isSharingMessage: Boolean
    ) {
        val propertyInfo = propertyRepository.getPropertyInformation(
            booking.search.area.property?.propertyCode.orEmpty()
        ).observeProperty().filterTerminalValues().first().value()

        reservationUtils.buildReservationDetails(
            guestName = getGuestName(booking),
            phoneNo = currentState.propertyPhoneNo,
            address = currentState.propertyAddress,
            checkInTime = propertyPolicies?.checkInTime.orEmpty(),
            checkOutTime = propertyPolicies?.checkOutTime.orEmpty(),
            bookingModel = booking,
            callback = callback,
            propertyImageUrl = propertyInfo?.getPrimaryImage()?.imageUrl.orEmpty(),
            isBypassInterruptEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_BYPASS_INTERRUPT_DEEPLINK_FEATURE
            ),
            isSharingMessage = isSharingMessage
        )
    }

    private suspend fun getGuestName(booking: BookingModel): String = when {
        booking.reservation.temporaryGuestInfo != null -> {
            "${booking.reservation.temporaryGuestInfo.firstName} ${booking.reservation.temporaryGuestInfo.lastName}"
        }

        authManager.customerIdOrEmpty.isNotEmpty() -> {
            //Get guest info to display
            userRepository.userInfo.observeUser().filterTerminalValues().first()
                .value()?.let {
                    "${it.givenName} ${it.lastName}"
                }.orEmpty()
        }

        else -> ""
    }

    /**
     * Called when it detects that the user has signed in after being prompted to.
     */
    private fun addBookingToProfile() = completedReservation?.let { booking ->
        viewModelScope.launch {
            val resConfirmation = booking.reservation.confirmation
            resConfirmation?.roomReservationMetadata?.firstOrNull()
                ?.let { metadata ->
                    val rewards =
                        userRepository.rewards.observeUser().filterTerminalValues().first()
                    val guestInfo = booking.reservation.temporaryGuestInfo
                    val requestedBy = getRequestedByForBooking(guestInfo, metadata, booking)
                    tripsRepository.addOrderToProfile(
                        orderIds = OrderIds(
                            orderId = resConfirmation.orderId.orEmpty(),
                            orderTransactionTripId = metadata.confirmationNumberForModifyCalls,
                            lineItemId = metadata.itemId
                        ),
                        rewardsNumber = rewards.value()?.rewardsNumber.orEmpty(),
                        firstAndLastName = Pair(
                            guestInfo?.firstName.orEmpty(),
                            guestInfo?.lastName.orEmpty()
                        ),
                        checkInDate = selectedDateFormatter.formatMs(
                            booking.search.startDate
                        ),
                        propertyCode = booking.propertyCode.orEmpty(),
                        reservationAndOrderRevisionNumbers = Pair(
                            metadata.reservationRevisionNumber,
                            resConfirmation.orderRevisionNumber.getOrDefault(),
                        ),
                        requestedBy = requestedBy,
                        uxlMigrationStatus = completedReservation?.roomRate?.uxlMigrationStatusHeader
                    ).run {
                        removeProgressLoader()
                        bookingRepository.clearBooking()
                        if (isError) {
                            sendEvent(
                                ReservationConfirmationEvents.NavigateToTrips(
                                    orderAdded = OrderAddedToProfile.FAILURE
                                )
                            )
                        } else {
                            sendEvent(
                                ReservationConfirmationEvents.NavigateToTrips(
                                    orderAdded = OrderAddedToProfile.SUCCESS
                                )
                            )
                        }
                    }
                } ?: run {
                bookingRepository.clearBooking()
                sendEvent(
                    ReservationConfirmationEvents.NavigateToTrips(
                        orderAdded = OrderAddedToProfile.FAILURE
                    )
                )
            }
        }
    }

    /**
     * If the user is signed in, force refresh Active Trips and Trip Details
     * for this reservation in the background.
     *
     * Also, if the user is signed in and the booking was completed was a redemption booking
     * force refresh User Rewards in the background.
     */
    private fun forceRefreshTripsAndUserData() {
        if (isAuthenticated) {
            applicationScope.launchIO {
                deductPointsIfMultiRoom()
                val tripId = completedReservation?.reservation?.confirmation
                    ?.roomReservationMetadata?.firstOrNull()?.confirmationNumber.orEmpty()
                launch {
                    tripsRepository.getTrips(status = TripStatus.ACTIVE)
                        .observeTripDetails(forceRefresh = true)
                        .filterTerminalValues().first()
                }

                launch {
                    tripDetailsModelState = tripsRepository.getTripDetails(
                        tripId,
                        completedReservation?.propertyCode.orEmpty()
                    )
                    forceRefreshTripDetails()
                }

                if (completedReservation?.isBookingWithPoints() == true) {
                    launch {
                        userRepository.forceRefreshUserRewardsData()
                    }
                }
            }
        }
    }

    private fun processMarketingTileInfo(demContentFlow: CoBrandMarketingTileItem?) =
        demContentFlow?.let { tile ->
            updateState { copy(coBrandMarketingTileItem = tile) }
        }

    private fun checkNUAStatus(booking: BookingModel) =
        viewModelScope.launch {
            // if we are part of a group booking scenario, skip NUA status check
            if (booking.search.isGroupEventSearch) {
                updateState { copy(nuaStatusItem = null) }
                return@launch
            }

            nuaStatusModelState = nuaRepository.getTripNUAStatus(
                booking.reservation.confirmation?.getPrimaryConfirmationNumber().orEmpty()
            )
            nuaStatusModelState
                ?.observeNUAStatus()
                ?.filterSuccessfulValues()
                ?.collect { nuaStatus ->
                    val isActionableNuaStatus = !nuaStatus.hideNUAStatus &&
                        (
                            nuaStatus.status == NUATripStatus.ELIGIBLE ||
                                nuaStatus.status == NUATripStatus.PENDING
                            )

                    if (isActionableNuaStatus) {
                        val statusItem = NUAStatusItem(
                            headerText = nuaStatus.getHeaderText().getOrDefault(),
                            bodyText = nuaStatus.getBodyText().getOrDefault(),
                            buttonText = nuaStatus.getButtonText().getOrDefault(),
                            nuaTripStatus = nuaStatus.status,
                            nuaAction = this@ReservationConfirmationViewModel
                        )

                        updateState { copy(nuaStatusItem = statusItem) }
                    } else {
                        updateState { copy(nuaStatusItem = null) }
                    }
                    // we need to show or hide Room Upgrade Cards based on NUA status
                    roomUpgradeVM.createRoomUpgradeCards()
                }
        }

    /**
     * Save Property to WishList
     */
    private suspend fun saveToWishList(propertyId: String) {
        addPropertyToWishlist(propertyId).let { wishListResult ->
            when (wishListResult) {
                is WishListActionResult.LaunchBottomSheet -> sendEvent(
                    ReservationConfirmationEvents.NavigateToCreateWishList(
                        propertyId = propertyId,
                        wishListMode = wishListResult.viewMode
                    )
                )

                is WishListActionResult.Complete -> sendEvent(
                    ReservationConfirmationEvents.DisplayConfirmationMessage(
                        wishListResult.message,
                        propertyId,
                        primaryImageUrl
                    )
                )
            }
        }
    }

    /**
     * Fill/UnFill heart icon at load of screen and collect to update
     */
    private fun initializeWishlistOrFavoriteStatus() = completedReservation?.let { booking ->
        viewModelScope.launch {
            if (isAuthenticated && featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_WISHLIST_FEATURE
                )
            ) {
                booking.search.area.property?.propertyCode?.let {
                    viewModelScope.collectWishListStatus(it) { isAdded ->
                        updateHeartIcon(isAdded)
                    }
                }
            }
        }
    }

    private suspend fun getCreditCardType() = withContext(Dispatchers.IO) {
        val userPaymentMethodModel =
            paymentMethodsRepository.customerPaymentMethods.observePaymentMethods()
                .filterTerminalValues().first().value()?.paymentMethods?.firstOrNull()

        return@withContext if (userPaymentMethodModel?.isCoBrand == true) {
            ANALYTICS_PREFIX_CHASE_INSTANT_CREDIT_CARD_TYPE + userPaymentMethodModel.coBrandIssuerCode.orEmpty()
        } else {
            contentResolver.getString(
                CreditCardType.getCardNameFromCode(userPaymentMethodModel?.issuerType)
            )
        }
    }

    /**
     * Validates if trip is:
     *  1) Check In Eligible go to Check In
     *  2) Signed out or not with in 72Hours
     *  go to trips homes
     */
    private suspend fun verifyAndNavigateToTrips(booking: BookingModel) {
        val isSignedOut = authManager.customerId.isNullOrBlank()
        val isWithIn72Hours = booking.search.startDate.getOrDefault().toDate().isWithin72Hours()
        val confirmationNumber = booking.reservation.confirmation?.roomReservationMetadata
            ?.firstOrNull()?.confirmationNumber
        bookingRepository.clearBooking()

        confirmationNumber?.let { tripId ->
            if (isSignedOut || !isWithIn72Hours) {
                // If the trip is not within 72hours, it is not checkInEligible by rule.
                // We can go straight to display user's list of trips.
                sendEvent(ReservationConfirmationEvents.NavigateToTrips())
            } else {
                // if within 72 hours, verify check in eligible
                tripDetailsModelState?.observeTripDetails()?.filterTerminalValues()?.first()
                    ?.let { tripDetailsModel ->
                        sendEvent(
                            if (tripDetailsModel.value()?.status == Status.CHECK_IN_ELIGIBLE) {
                                // Navigate to Trips CheckIn
                                ReservationConfirmationEvents.NavigateToCheckIn(
                                    tripId = tripId,
                                    pageName = analytics.pageName(),
                                    isRedesignEnabled = featureFlagRepository.isFlagEnabled(
                                        FeatureFlagEntry.MRT_CHECK_IN_REFRESH_FEATURE
                                    )
                                )
                            } else {
                                // Not check in eligible booking -> Navigate to trips Home
                                ReservationConfirmationEvents.NavigateToTrips()
                            }
                        )
                    }
            }
        } ?: sendEvent(ReservationConfirmationEvents.NavigateToTrips())
    }

    /**
     * Callback to be called after Sharing Message is built to send the Share Reservation event to Fragment
     */
    private val onMessageForSharingCallback: (
        String,
        String,
        String,
        String
    ) -> Unit = { message: String, _, _, emailSubject: String ->
        sendEvent(ReservationConfirmationEvents.DisplayFullScreenLoader(false))
        sendEvent(
            ReservationConfirmationEvents.NavigateToShareReservation(
                message,
                emailSubject,
                analytics.pageName()
            )
        )
    }

    /**
     * Callback to be called after Sharing Message is built to send the Add To Calendar event to Fragment
     */
    private val onMessageForCalendarCallback: (String, String, String, String) -> Unit =
        { message: String, _, _, _ ->
            sendEvent(ReservationConfirmationEvents.DisplayFullScreenLoader(false))
            completedReservation?.let { booking ->
                viewModelScope.launch {
                    sendEvent(
                        ReservationConfirmationEvents.AddToCalendar(
                            currentState.hotelName.orEmpty(),
                            message,
                            currentState.propertyAddress,
                            booking.search.startDate.getOrDefault(),
                            booking.search.endDate.getOrDefault()
                        )
                    )
                }
            }
        }

    /**
     * This method is used to retrieve requestedBy value for MARSHA properties
     * booked through signed out flow with Trips DTT flag on.
     * If a user signs in when prompted to, this requestedBy
     * will be passed into androidDttAddOrderToProfile call.
     * This will be removed once all properties are ACRS.
     *
     * @param guestInfo - guest info for the booking, used to find reservation
     * @param metadata - data specific to sleeping rooms in reservation
     * @param booking - new reservation's booking data
     */
    private suspend fun getRequestedByForBooking(
        guestInfo: TemporaryGuestInfo?,
        metadata: RoomReservationMetadata,
        booking: BookingModel
    ): String {
        val isPropertyDttEnabled = booking.propertyCode?.let {
            dttTripsRouter.isPropertyDttEnabled(it)
        }.getOrTrue()

        return if (metadata.requestedBy.isNullOrEmpty() && isPropertyDttEnabled) {
            val loadingState = tripsRepository.updateFindReservation(
                firstName = guestInfo?.firstName.orEmpty(),
                lastName = guestInfo?.lastName.orEmpty(),
                confirmationNumber = metadata.confirmationNumber,
                checkInDate = selectedDateFormatter.formatMs(
                    booking.search.startDate
                )
            ).filterTerminalValues().first()
            loadingState.value()?.second?.requestedBy.orEmpty()
        } else {
            metadata.requestedBy.orEmpty()
        }
    }

    /**
     * Returns true if the booked property belongs to a custom brand.
     */
    private suspend fun isCustomBrand(propertyInfo: PropertyInfoModel?): Boolean {
        return getCustomBrand(propertyInfo) != null
    }

    private suspend fun getCustomBrand(propertyInfo: PropertyInfoModel?): CustomBrand? {
        val config = configRepository.config().first()
        return propertyInfo?.brandCode?.let { brandCode ->
            CustomBrand.getBrandFromCode(
                brandCode = brandCode,
                config = config
            )
        }
    }

    private suspend fun customBrandsEnabled(): Boolean =
        featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_CUSTOM_BRANDS_FEATURE)

    override fun processIntent(
        intent: ReservationConfirmationIntent
    ) {
        when (intent) {
            ReservationConfirmationIntent.OnShareCardClicked -> onShareCardClicked()
            ReservationConfirmationIntent.OnSaveCardClicked -> onSaveCardClicked()
            ReservationConfirmationIntent.OnAddToCalendarCardClicked -> onAddToCalenderCardClicked()
            ReservationConfirmationIntent.OnCustomBrandCompleteVerificationClicked ->
                onCustomBrandCompleteVerificationClicked()
            ReservationConfirmationIntent.OnDoneButtonClicked -> doneButtonClicked()
            ReservationConfirmationIntent.OnModifyOrCancelClicked -> onModifyOrCancelClicked()
            ReservationConfirmationIntent.OnBookAnotherRoomClicked -> onBookAnotherRoomClicked()
            ReservationConfirmationIntent.OnRateDetailsClicked -> onRateDetailsClicked()
            ReservationConfirmationIntent.OnPrivacyRowClicked -> onPrivacyRowClicked()
            ReservationConfirmationIntent.OnShowCancelNuaDialogRequested ->
                updateState { copy(showCancelNuaDialog = true) }
            ReservationConfirmationIntent.OnCancelNuaConfirm -> {
                updateState { copy(showCancelNuaDialog = false) }
                cancelNUARequest()
            }
            ReservationConfirmationIntent.OnCancelNuaCancel ->
                updateState { copy(showCancelNuaDialog = false) }
            ReservationConfirmationIntent.OnRateSplitInfoClicked -> onRateSplitInfoClicked()
        }
    }
}
