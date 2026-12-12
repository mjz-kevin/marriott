package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ConsumerFeatureTypes
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.hashString
import com.marriott.mrt.core.extensions.isGreaterThan
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.BookingReservation.BOOKING_RESERVATION_API_TIMER
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.BookingReservation.TRANSACTION_BOOKING
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_PROPERTY_INFO
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_USER_INFO
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_USER_REWARDS
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.RES_CONFIRMATION
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ReviewResScreen.TRANSACTION
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ReviewResScreenTimer.PROPERTY_TIMER_GET_CART
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ReviewResScreenTimer.PROPERTY_TIMER_PRODUCT_DETAILS
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ReviewResScreenTimer.TRANSACTION_REVIEW_RES_TIMER
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.TIMER_SCREEN_LOAD
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.TRANSACTION_COMPLETED
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationConfirmationModel
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationModel
import com.marriott.mrt.v10.core.persistence.models.booking.prefillAddOnsFromExistingReservation
import com.marriott.mrt.v10.core.persistence.models.booking.prefillAddOnsFromUserPreferences
import com.marriott.mrt.v10.core.persistence.models.booking.prefillPetFriendlyAddOn
import com.marriott.mrt.v10.core.persistence.models.carts.CartModel
import com.marriott.mrt.v10.core.persistence.models.config.getWhatToExpectUrl
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.filter.CurrencyType
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductRateDetailsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPaymentMethodModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPreferenceModel
import com.marriott.mrt.v10.core.repositories.accertify.AccertifyRepository
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.booking.ModifyTripsBuilder.Companion.GQL_ERROR_CODE_422_INVALID_CART_ID
import com.marriott.mrt.v10.core.repositories.carts.API_ERROR_GUEST_NOT_AUTHORIZED_FIELD
import com.marriott.mrt.v10.core.repositories.carts.CartsRepository
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.ExchangeRateRepository
import com.marriott.mrt.v10.core.repositories.exchange_rate.convertRatePrice
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.iata.IATARepository
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.NUARepository
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.observeNUAStatus
import com.marriott.mrt.v10.core.repositories.order.BookTripsBuilder.Companion.ERROR_FIELD_INVALID_CART_ID
import com.marriott.mrt.v10.core.repositories.order.BookTripsBuilder.Companion.ERROR_FIELD_INVALID_GUEST_ID
import com.marriott.mrt.v10.core.repositories.order.OrderRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.PaymentMethodsRepository
import com.marriott.mrt.v10.core.repositories.products.ProductsRepository
import com.marriott.mrt.v10.core.repositories.products.observeProducts
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.rooms_rates.RoomRateRepository
import com.marriott.mrt.v10.core.repositories.search.PickUpWhereYouLeftOffRepository
import com.marriott.mrt.v10.core.repositories.summary_of_charges.SummaryOfChargesRepository
import com.marriott.mrt.v10.core.repositories.upsell.RoomUpgradeRepository
import com.marriott.mrt.v10.core.repositories.user.CustomerFeatureInput
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.CrashReporterUtils.getDataForBookingReservationMoment
import com.marriott.mrt.v10.core.util.CrashReporterUtils.getDataForBookingReservationUpgradeMoment
import com.marriott.mrt.v10.core.util.CrashReporterUtils.getDataForReviewResMoment
import com.marriott.mrt.v10.core.util.CrashReporterUtils.getReservationDataForReviewResErrorLog
import com.marriott.mrt.v10.core.util.CrashReporterUtils.getReservationDataForReviewResMoment
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import com.marriott.mrt.v10.features.booking.common.MessageScenario
import com.marriott.mrt.v10.features.booking.sub_features.housekeeping.HousekeepingUtils
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.tracker.ReviewReservationMarketingTracker
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.PaymentCard
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.ReviewReservationAdditionalChargesItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.ReviewReservationCobrandMarketingItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.ReviewReservationConsentsItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.ReviewReservationContentBaseItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.ReviewReservationGuestInfoItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.ReviewReservationHotelMessagesItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.ReviewReservationPaymentInfoItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.ReviewReservationPointsRewardsItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.ReviewReservationPropertyInfoItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.ReviewReservationRateDetailsItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.ReviewReservationRoomPreferencesItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.ReviewReservationStayInfoItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.ReviewReservationSummaryOfChargesItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.ReviewReservationTermsItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.mapBookingToPaymentMethod
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.summary_of_charges.SummaryOfChargesUiItem
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationViewOrder.POSITION_ADDITIONAL_CHARGES
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationViewOrder.POSITION_COBRAND
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationViewOrder.POSITION_CONSENTS
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationViewOrder.POSITION_GUEST_INFO
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationViewOrder.POSITION_HOTEL_MESSAGES
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationViewOrder.POSITION_PAYMENT_INFO
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationViewOrder.POSITION_POINTS_REWARDS_INFO
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationViewOrder.POSITION_PROPERTY_INFO
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationViewOrder.POSITION_RATE_DETAILS
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationViewOrder.POSITION_ROOM_PREFERENCES
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationViewOrder.POSITION_STAY_INFO
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationViewOrder.POSITION_SUMMARY_OF_CHARGES
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationViewOrder.POSITION_TERMS
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

private val TAG = ReviewReservationViewModel::class.java.simpleName
private const val AGREED = "Y"
private const val REFRESH_PRODUCT_DETAILS = "refreshProductDetails"
private const val CREATE_CART = "createCart"
private const val HANDLE_BOOK_TRIP_RESPONSE = "handleBookTripResponse"
private const val ON_BOOK_NOW_CLICKED = "onBookNowClicked"
private const val ERROR_MESSAGE_DELAY: Long = 2000 // TODO: APP-35222 - remove

/**
 * ViewModel for Review Reservation
 */
@HiltViewModel
class ReviewReservationViewModel @Inject constructor(
    override val cartsRepository: CartsRepository,
    override val bookingRepository: BookingRepository,
    override val coBrandRepository: CoBrandRepository,
    override val configRepository: ConfigRepository,
    override val exchangeRateRepository: ExchangeRateRepository,
    override val propertyRepository: PropertyRepository,
    override val paymentMethodsRepository: PaymentMethodsRepository,
    override val roomRateRepository: RoomRateRepository,
    override val productsRepository: ProductsRepository,
    override val featureFlagRepository: FeatureFlagRepository,
    override val userRepository: UserRepository,
    override val summaryOfChargesRepository: SummaryOfChargesRepository,
    override val authManager: AuthManager,
    override val analytics: ReviewReservationAnalytics,
    override val tracker: ReviewReservationTracker,
    override val contentResolver: MRTContentResolver,
    override val tripsContentProvider: TripsContentProvider,
    override val dateResolver: MRTDateResolver,
    override val dttBookingUtils: DTTBookingUtils,
    private val orderRepository: OrderRepository,
    private val applicationScope: CoroutineScope,
    private val accertifyRepository: AccertifyRepository,
    private val iataRepository: IATARepository,
    private val nuaRepository: NUARepository,
    private val roomUpgradeRepository: RoomUpgradeRepository,
    private val pickUpWhereYouLeftOffRepository: PickUpWhereYouLeftOffRepository,
    private val marketingTracker: ReviewReservationMarketingTracker,
) : MarriottBaseComposeViewModel<ReviewReservationState, ReviewReservationEvents, ReviewReservationIntent>(analytics),
    ReviewReservationDependencyProvider {

    private val housekeepingUtils = HousekeepingUtils(
        propertyRepository = propertyRepository,
        contentResolver = contentResolver,
    )

    private val productRateDetailsStateFlow: MutableStateFlow<ProductRateDetailsModel?> = MutableStateFlow(null)
    private val contentInitializedStateFlow: MutableStateFlow<Boolean> = MutableStateFlow(false)
    private val isAuthenticated = authManager.customerIdOrEmpty.isNotEmpty()
    private var bookingFailureCount: Int = 0

    // used to ignore changes to cart while booking in progress
    private var bookingInProgress: Boolean = false
    private var hasCheckedPendingNUA: Boolean = false

    // used for Embrace moment (transaction) tracking
    private var apiFailureMessage: String? = null
    private var criticalFailureMessage: Pair<ApiError?, String>? =
        null // any failure that sends the user back

    private val bookingFlow = bookingRepository.booking()

    private val customerPaymentsModelState = paymentMethodsRepository.customerPaymentMethods

    private val tempPaymentMethodFlow = paymentMethodsRepository.temporaryPaymentMethod
    private val rewardsInfoModel = userRepository.rewards.observeUser()
        .addTransactionTimerProperty(TRANSACTION_REVIEW_RES_TIMER, PROPERTY_TIMER_USER_REWARDS)
        .filterTerminalValues()

    private var deleteCartJob: Job? = null

    private var isPUWYLOFeatureEnabled: Boolean =
        FeatureFlagEntry.PICK_UP_WHERE_YOU_LEFT_OFF_BOOKING_FEATURE.defaultValueAsBoolean

    // map of generic items and its position for dynamic view update
    private val displayMap: MutableMap<Int, ReviewReservationContentBaseItem<*>> =
        LinkedHashMap<Int, ReviewReservationContentBaseItem<*>>().apply {
            val viewModel = this@ReviewReservationViewModel
            put(
                POSITION_PROPERTY_INFO,
                ReviewReservationPropertyInfoItem(viewModel),
            )
            put(
                POSITION_STAY_INFO,
                ReviewReservationStayInfoItem(viewModel),
            )
            put(
                POSITION_PAYMENT_INFO,
                ReviewReservationPaymentInfoItem(viewModel)
            )
            put(
                POSITION_GUEST_INFO,
                ReviewReservationGuestInfoItem(viewModel)
            )
            put(
                POSITION_POINTS_REWARDS_INFO,
                ReviewReservationPointsRewardsItem(viewModel),
            )
            put(
                POSITION_TERMS,
                ReviewReservationTermsItem(viewModel),
            )
            put(
                POSITION_RATE_DETAILS,
                ReviewReservationRateDetailsItem(viewModel),
            )
            put(
                POSITION_HOTEL_MESSAGES,
                ReviewReservationHotelMessagesItem(viewModel),
            )
            put(
                POSITION_ADDITIONAL_CHARGES,
                ReviewReservationAdditionalChargesItem(viewModel),
            )
            put(
                POSITION_ROOM_PREFERENCES,
                ReviewReservationRoomPreferencesItem(housekeepingUtils, viewModel),
            )
            put(
                POSITION_CONSENTS,
                ReviewReservationConsentsItem(viewModel),
            )
            put(
                POSITION_COBRAND,
                ReviewReservationCobrandMarketingItem(viewModel),
            )
        }

    val navigateBack = fun() {
        deleteCart()
        sendEvent(ReviewReservationEvents.NavigateBack)
    }

    private val navToEligibleAwards = fun() {
        viewModelScope.launch {
            val cartModel = cartsRepository.getExistingCart()
            if (cartModel?.id?.isNotBlank() == true && cartModel.eligibleFNAs.isNotEmpty()) {
                sendEvent(
                    ReviewReservationEvents.NavigateToEligibleAwards(
                        eligibleFNAs = cartModel.eligibleFNAs,
                        cartId = cartModel.id,
                    )
                )
            } else {
                TLogger.e(
                    TAG,
                    "Could NOT navigate to EligibleAwards screen - Cart ID [${cartModel?.id}], eligibleFNAs [${cartModel?.eligibleFNAs}]"
                )
            }
        }
    }

    init {
        startEmbraceMomentAndTimers()
        verifyRequiredFieldsInBookingModel()

        initializeUI()

        viewModelScope.launch {
            launch { updateToolbarTitle() }

            isPUWYLOFeatureEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.PICK_UP_WHERE_YOU_LEFT_OFF_BOOKING_FEATURE
            )
            getUserPreferences() // must be complete before cart call

            createCart() // must be complete before any of the collects are started

            // cart --> product details
            launch { refreshProductDetails() }

            // all content items are displayed now -- listen for changes to content's init status
            launch { listenToContentInitStatus() }

            // book now button text
            launch { updateBookNowButton() }

            if (isPUWYLOFeatureEnabled) {
                storePUWYLORecord()
            }
        }

        analytics.trackInitiatePurchaseBranchEvent()
    }

    override fun buildInitialState(): ReviewReservationState = ReviewReservationState(
        contentList = displayMap.toSortedMap().values.toList()
    )

    override fun onCleared() {
        TLogger.e(TAG, "starting onCleared...")
        terminateTimerMoment() // this should always hit regardless of cart value

        CrashReporter.failTransaction(
            tag = CrashReporter.CrashReporterConstants.RoomUpgrade.TRANSACTION_MODIFY,
            reason = "Upgrade Abandoned",
        )

        deleteCart()

        super.onCleared()
    }

    override val productRateDetailsFlow: StateFlow<ProductRateDetailsModel?> =
        productRateDetailsStateFlow

    override fun isBookingInProgress(): Boolean = bookingInProgress

    override fun processContentIntent(intent: ReviewReservationIntent) = processIntent(intent)

    override fun logInfo(
        methodName: String,
        message: String,
        booking: BookingModel
    ) {
        CrashReporter.logInfo(
            tag = TRANSACTION,
            message = message,
            properties = booking.getReservationDataForReviewResMoment(
                isAuthenticated
            ).apply {
                this["className"] = ReviewReservationViewModel::class.java.simpleName
                this["methodName"] = methodName
                this["errorDescription"] = message
            }
        )
    }

    /**
     * Submits Booking error breadcrumb as part of an existing transaction to CrashReporter for remote tracking.
     */
    override suspend fun logContentInfoApiError(
        methodName: String,
        message: String,
        apiError: ApiError?
    ) {
        apiFailureMessage = apiError?.details

        val properties = getProperties(methodName, message, apiError, false)

        CrashReporter.logInfo(
            tag = TRANSACTION,
            message = message,
            properties = properties
        )
    }

    /**
     * Submits Booking error as a log error. Only use for critical cannot book reservation errors.
     */
    override suspend fun logContentErrorApiError(
        methodName: String,
        message: String,
        apiError: ApiError?
    ) {
        apiFailureMessage = apiError?.details

        criticalFailureMessage = when {
            apiError?.code == GQL_ERROR_CODE_422_INVALID_CART_ID || apiError?.code == ERROR_FIELD_INVALID_CART_ID -> Pair(
                apiError, "Invalid Cart ID"
            )

            methodName == REFRESH_PRODUCT_DETAILS -> Pair(apiError, message)
            else -> null
        }

        val properties = getProperties(methodName, message, apiError, true)

        // if its an error that prevents the user from booking log an warning instead
        CrashReporter.logWarning(
            title = ON_BOOK_NOW_CLICKED,
            message = message,
            properties = properties
        )
    }

    suspend fun isAdvancePayment(booking: BookingModel?): Boolean {
        val model = booking ?: bookingFlow.first()
        val productId = model.roomRate.getRateProductId().orEmpty()
        val propertyId = model.propertyCode.orEmpty()

        /**
         * For DTT Payment Information will come from Cart response as advance payment isnt known till
         * cart is created. Check the cart first if the payment information is there use it otherwise
         * get the payment information from product.
         */
        return cartsRepository.cartFlow.firstOrNull()?.paymentInfo?.isAdvancePayment()
            ?: productsRepository.getProductExtras(
                productId = productId,
                propertyId = propertyId
            ).observeProducts().filterTerminalValues().first().value()?.paymentInfo?.isAdvancePayment()
                .getOrFalse()
    }

    suspend fun getPaymentMethodFromBooking(
        booking: BookingModel
    ): UserPaymentMethodModel? = mapBookingToPaymentMethod(booking)

    /**
     * Utility for Grand Total. In Function as it will include points and other logic later.
     */
    private fun buildGrandTotalString(cartModel: CartModel, booking: BookingModel): String =
        cartModel.grandTotalRate?.let {
            summaryOfChargesRepository.getGrandTotalText(
                booking = booking,
                totalAmount = it,
                pointsPrice = cartModel.grandTotalPointsRate,
                isForBookNowButton = true,
            )
        }.orEmpty()

    @SuppressWarnings("CyclomaticComplexMethod", "LongMethod")
    fun onBookNowClicked() = viewModelScope.launch {
        val rewardsMessageScenario = getContentPointsRewardsItem()?.rewardsMessageScenario
        when {
            rewardsMessageScenario == MessageScenario.NO_POINTS_ELIGIBLE_FNAS_PURCHASE_POINTS -> {
                sendEvent(
                    ReviewReservationEvents.DisplayInsufficientPointsMessage(
                        bodyMessageResId = R.string.RESERVATION_REVIEW_MUST_USE_FNA_OR_PURCHASE_POINTS,
                        positiveButtonResId = R.string.RESERVATION_REVIEW_BUY_POINTS,
                        positiveAction = {
                            sendEvent(
                                ReviewReservationEvents.NavigateToPurchasePoints
                            )
                        }
                    )
                )
            }

            rewardsMessageScenario == MessageScenario.NO_POINTS_NO_FNAS_PURCHASE_POINTS ||
                rewardsMessageScenario == MessageScenario.NO_POINTS_NO_ELIGIBLE_FNAS_PURCHASE_POINTS -> {
                sendEvent(
                    ReviewReservationEvents.DisplayInsufficientPointsMessage(
                        bodyMessageResId = R.string.RESERVATION_REVIEW_MUST_PURCHASE_POINTS,
                        positiveButtonResId = R.string.RESERVATION_REVIEW_BUY_POINTS,
                        positiveAction = {
                            sendEvent(
                                ReviewReservationEvents.NavigateToPurchasePoints
                            )
                        }
                    )
                )
            }

            rewardsMessageScenario?.canBook == false -> {
                sendEvent(
                    ReviewReservationEvents.DisplayInsufficientPointsMessage(
                        bodyMessageResId = R.string.NOT_ENOUGH_POINTS_SELECT_ANOTHER_RATE_MESSAGE,
                        positiveButtonResId = R.string.GENERAL_GO_BACK_TITLE,
                        positiveAction = navigateBack
                    )
                )
            }

            getContentPaymentItem()?.isPaymentInvalid() == true -> {
                CrashReporter.leaveBreadCrumb(
                    ReviewReservationViewModel::class.java,
                    ON_BOOK_NOW_CLICKED,
                    "Scrolling to invalid payment info error"
                )
                getContentPaymentItem()?.scrollToPaymentInfoError()
            }

            getContentGuestInfoItem()?.isGuestInfoInvalid() == true -> {
                CrashReporter.leaveBreadCrumb(
                    ReviewReservationViewModel::class.java,
                    ON_BOOK_NOW_CLICKED,
                    "Scrolling to invalid guest info error"
                )
                getContentGuestInfoItem()?.scrollToGuestInfoError()
            }

            getContentConsentsItem()?.areConsentsValid() == false -> {
                CrashReporter.leaveBreadCrumb(
                    ReviewReservationViewModel::class.java,
                    ON_BOOK_NOW_CLICKED,
                    "Scrolling to invalid consents error"
                )
                getContentConsentsItem()?.scrollToConsentsError()
            }

            else -> {
                CrashReporter.startTransaction(
                    tag = TRANSACTION_BOOKING,
                    properties = bookingFlow.first().getDataForBookingReservationMoment(
                        isAuthenticated,
                        criticalFailureMessage?.first
                    )
                )

                CrashReporter.startTransactionTimerProperty(
                    transactionTag = TRANSACTION_BOOKING,
                    timePropertyKey = BOOKING_RESERVATION_API_TIMER
                )

                bookingInProgress = true
                sendEvent(ReviewReservationEvents.DisplayFullScreenProgressLoader(true))
                generateAccertifyAndAuthIds()

                val booking = bookingFlow.first() // need fresh booking before proceeding
                val cart = cartsRepository.getExistingCart()

                if (cart == null) {
                    bookingInProgress = false
                    val msg = "Cart missing"
                    logContentErrorApiError(ON_BOOK_NOW_CLICKED, msg, ApiError(msg))
                    displayErrorMessage()
                    trackReservationModificationIfNeeded(
                        isModifyBooking = booking.reservation.isExistingReservation(),
                        booking = booking,
                        isSuccess = false,
                        cart = null,
                    )
                    tracker.trackBookingFailed()
                } else {
                    getEncodedPaymentData(booking)?.let {
                        val response = if (booking.reservation.isExistingReservation()) {
                            modifyTrip(booking, it)
                        } else {
                            // Filter out if actual rooms in cart is less than requested
                            if (cart.numOfItems != null && cart.numOfItems < booking.search.numberOfRooms) {
                                sendEvent(
                                    ReviewReservationEvents.DisplayErrorMessage(
                                        contentResolver.getString(R.string.REVIEW_RES_INSUFFICIENT_ROOM_COUNT_ERROR)
                                    )
                                )
                                return@launch
                            } else {
                                bookTrip(booking, it, cart)
                            }
                        }
                        handleBookTripResponse(response)
                    } ?: run {
                        bookingInProgress = false
                        val msg = "Encoded payment data missing"
                        logContentErrorApiError(ON_BOOK_NOW_CLICKED, msg, ApiError(msg))
                        displayErrorMessage()
                        trackReservationModificationIfNeeded(
                            isModifyBooking = booking.reservation.isExistingReservation(),
                            booking = booking,
                            isSuccess = false,
                            cart = cart,
                        )
                        tracker.trackBookingFailed()
                    }
                }
            }
        }
    }

    fun onCancelClicked() = sendEvent(ReviewReservationEvents.NavigateToCancelChangesDialog)

    fun handleCancelConfirmation() {
        viewModelScope.launch {
            val resConfirmationModel = bookingFlow.first().reservation.confirmation
            //just navigate back if coming from TripsRoomUpgrade else to ResDetails
            resConfirmationModel?.roomUpgradeAnalyticsModel?.let {
                navigateBack()
            } ?: run {
                deleteCart()
                navigateToReservationDetails()
            }
        }
    }

    fun addAnalytics() {
        viewModelScope.launch {
            val booking = bookingFlow.first()
            if (booking.reservation.isExistingReservation()) {
                val analyticsModel = bookingRepository.getAnalyticsModel()
                analytics.trackModifyStates(booking, analyticsModel)
            } else {
                analytics.trackStates(booking)
            }
            tracker.trackReservation(booking)
            marketingTracker.trackReviewReservationPage(booking)
        }
    }

    /**
     * Callback method to review reservation screen when CoBrand credit card is added to profile
     * from mbox/chase WebView
     */
    fun handleCoBrandCardAddedToProfile() {
        getContentPaymentItem()?.handleCoBrandCardAddedToProfile()
    }

    /**
     * Used to track if an API error occurred on a sub-screen (ex. payments, guest info)
     * and the Embrace moment (transaction) as a failure if the user abandons the booking.
     */
    fun trackApiError(message: String) = viewModelScope.launch {
        logContentInfoApiError("trackApiError", message)
    }

    /**
     * Log an error to the Embrace dashboard when the view at a given index that is
     * attempted to be scrolled to is null.
     *
     * @param index the index of the view to scroll to
     */
    fun logScrollToViewPositionError(index: Int) {
        CrashReporter.logWarning(
            "Error scrolling to view position",
            "The view at index $index was null"
        )
    }

    /**
     * Deletes the cart to ensure the product is NOT being held or reserved unnecessarily.
     * Using global scope so that we can let this run even while our ViewModel is dying.
     */
    fun deleteCart(id: String? = null) {
        if (deleteCartJob != null) return // only do this ONCE
        deleteCartJob = applicationScope.launch {
            // only proceed if we have a cart ID AND we're not in the process of booking trip
            val cartId =
                (id ?: cartsRepository.getExistingCart()?.id).takeIf { !isBookingInProgress() }
                    ?: return@launch
            bookingFlow.first().reservation.let { reservation ->
                // only do the following IF the user didn't successfully book
                if (reservation.confirmation == null) {
                    // moved this above the reset because need to make sure that the certificates if they exist are removed
                    cartsRepository.deleteCart(
                        cartId = cartId,
                        booking = bookingFlow.first()
                    )

                    // reset cart in booking model first so it doesn't wait for API response
                    bookingRepository.updateBooking { copy(reservation = reservation.resetCart()) }
                }

                // get updated booking for accurate logs and reports
                val updatedBooking = bookingFlow.first()

                endEmbraceMoments(updatedBooking)
            }

            // disposing these flows to prevent having multiple flows in memory
            // normally this is done for us via the viewModel scope but this is used in
            // applicationScope which lives for the life of the application.
            productRateDetailsStateFlow.value = null
            cartsRepository.abandonCart()
        }
    }

    /**
     * Store the latest booking model as a puwylo record in case user abandons the cart before booking.
     *
     * Documentation of puwylo behaviors:
     * https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/395739889/PUWYLO+Technical+Summary
     */
    private suspend fun storePUWYLORecord() {
        val bookingModel = bookingFlow.first()
        pickUpWhereYouLeftOffRepository.storePUWYLORecord(bookingModel)
        TLogger.d(
            TAG,
            "Storing puwylo record for: ${bookingModel.search.area.property?.propertyCode}"
        )
    }

    private suspend fun navigateToReservationDetails() {
        val isNewReservationDetailsEnabled = featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.MRT_NEW_RESERVATION_DETAILS
        )
        val roomReservationMetadata =
            bookingFlow.first().reservation.confirmation?.roomReservationMetadata?.firstOrNull()
                ?: return
        sendEvent(
            ReviewReservationEvents.NavigateToReservationDetails(
                roomReservationMetadata.confirmationNumber,
                isNewReservationDetailsEnabled
            )
        )
    }

    /**
     * Navigates back with an error message if there is critical data missing from the
     * Booking Model (ex. property ID, product ID)
     */
    private fun verifyRequiredFieldsInBookingModel() = viewModelScope.launch {
        bookingFlow.distinctUntilChangedBy { it.propertyCode + it.roomRate.getRateProductId() }
            .map {
                val propertyId = it.propertyCode?.orNull()
                val productId = it.roomRate.getRateProductId()?.orNull()
                Pair(propertyId, productId)
            }.collect {
                // only proceed if we are able to fetch ProductExtras
                when {
                    // TERMINAL ERROR: Something Critical cannot Load, pop the user back.
                    it.second == null -> {
                        TLogger.e(
                            TAG,
                            "Missing productId from the BookingModel. Navigating back..."
                        )
                        onTerminalFailureCallback(
                            methodName = "selectAddOnsFromUserPreferences",
                            message = "Missing productId from the BookingModel",
                            apiError = null
                        )
                    }

                    it.first == null -> {
                        TLogger.e(
                            TAG,
                            "Missing propertyId from the BookingModel. Navigating back..."
                        )
                        onTerminalFailureCallback(
                            methodName = "selectAddOnsFromUserPreferences",
                            message = "Missing propertyId from the BookingModel",
                            apiError = null
                        )
                    }
                }
            }
    }

    private fun startEmbraceMomentAndTimers() {
        CrashReporter.startTransaction(TRANSACTION_REVIEW_RES_TIMER)
        CrashReporter.startTransactionTimerProperty(
            TRANSACTION_REVIEW_RES_TIMER,
            TIMER_SCREEN_LOAD
        )

        viewModelScope.launch {
            CrashReporter.startTransaction(
                TRANSACTION,
                properties = bookingFlow.first().getDataForReviewResMoment(isAuthenticated)
            )

            CrashReporter.startTransactionTimerProperty(TRANSACTION, TIMER_SCREEN_LOAD)
        }
    }

    /**
     * Based on the init statuses of each of the content sections,
     * updates the Book Now button (and hides the loader) AND stops the Embrace loading timers.
     */
    private suspend fun listenToContentInitStatus() {
        val contentInitStatusList: List<Flow<Boolean>> =
            currentState.contentList.map(ReviewReservationContentBaseItem<*>::getInitStatusFlow)
        combine(*contentInitStatusList.toTypedArray()) {
            it.all { isInit -> isInit }
        }.collect { allInitialized ->
            // show loader on book now button whenever content is re-initializing
            if (!allInitialized) {
                updateState { copy(bookNowButtonText = null) }
            } else {
                CrashReporter.endTransactionTimerProperty(
                    TRANSACTION_REVIEW_RES_TIMER,
                    TIMER_SCREEN_LOAD
                )
                CrashReporter.endTransactionTimerProperty(TRANSACTION, TIMER_SCREEN_LOAD)
                CrashReporter.endTransaction(
                    TRANSACTION_REVIEW_RES_TIMER,
                    TRANSACTION_COMPLETED
                )
            }

            contentInitializedStateFlow.value = allInitialized
        }
    }

    private suspend fun updateBookNowButton() {
        combine(
            flow = cartsRepository.cartFlow.distinctUntilChangedBy {
                it?.grandTotalRate.hashString() + it?.grandTotalPointsRate.hashString()
            },
            flow2 = productRateDetailsFlow,
            flow3 = contentInitializedStateFlow,
        ) { cartModel, productDetails, isInit ->
            // only proceeds if all the content is already initialized
            if (isInit) {
                Pair(
                    first = cartModel,
                    second = productDetails,
                )
            } else {
                null
            }
        }
            .filterNotNull()
            .collectLatest { pair ->
                pair.run {
                    updateBookNowButton(
                        cart = first,
                        productRateDetails = second,
                        booking = bookingFlow.first(),
                    )
                }
            }
    }

    private suspend fun updateToolbarTitle() {
        bookingRepository.booking().distinctUntilChangedBy {
            it.reservation.confirmation?.roomReservationMetadata?.firstOrNull()?.confirmationNumber
        }.collect {
            if (!isBookingInProgress()) { // only update if the booking is not in progress
                val isExistingReservation = it.reservation.isExistingReservation()
                if (isExistingReservation && !hasCheckedPendingNUA) {
                    it.reservation.confirmation?.roomReservationMetadata?.firstOrNull()?.confirmationNumber?.let { confirmationNumber ->
                        displayMessageForPendingNUA(confirmationNumber)
                    }
                }
                updateState {
                    copy(
                        isModifyingReservation = isExistingReservation,
                        toolbarTitleRes = if (it.reservation.isExistingReservation()) {
                            R.string.CONFIRM_CHANGES_CONTROLLER_HEADER_TEXT
                        } else {
                            R.string.RESERVATION_CONTROLLER_HEADER_TEXT
                        }
                    )
                }
            }
        }
    }

    private fun initializeUI() = viewModelScope.launch {
        // summary of charges
        stageComposeItemForDisplay(
            POSITION_SUMMARY_OF_CHARGES,
            ReviewReservationSummaryOfChargesItem(
                dependencies = this@ReviewReservationViewModel,
            )
        )
    }

    /**
     * Terminates the embrace moment for [CrashReporter.CrashReporterConstants.ReviewResScreenTimer]
     * as a cancelled or Failed moment depending on the [apiFailureMessage]
     */
    private fun terminateTimerMoment() {
        if (!apiFailureMessage.isNullOrBlank()) {
            // mark the moment as a failure because an API error occurred preventing user from booking
            CrashReporter.failTransaction(tag = TRANSACTION_REVIEW_RES_TIMER)
        } else {
            // mark moment as cancelled because user abandoned cart
            CrashReporter.cancelledTransaction(tag = TRANSACTION_REVIEW_RES_TIMER)
        }
    }

    /**
     * End embrace moments as either cancel or failed moments dependant on
     * [apiFailureMessage]
     *
     * @param updatedBooking - latest booking model
     */
    private fun endEmbraceMoments(updatedBooking: BookingModel) {
        if (!apiFailureMessage.isNullOrBlank()) {
            // mark the moment as a failure because an API error occurred preventing user from booking
            CrashReporter.failTransaction(
                tag = TRANSACTION,
                properties = updatedBooking.getDataForReviewResMoment(
                    isAuthenticated,
                    criticalFailureMessage?.second
                )
            )

            CrashReporter.endTransactionTimerProperty(
                transactionTag = TRANSACTION_BOOKING,
                timePropertyKey = BOOKING_RESERVATION_API_TIMER
            )

            CrashReporter.failTransaction(
                tag = TRANSACTION_BOOKING,
                properties = updatedBooking.getDataForBookingReservationMoment(
                    isAuthenticated,
                    criticalFailureMessage?.first
                )
            )

            CrashReporter.failTransaction(
                tag = CrashReporter.CrashReporterConstants.RoomUpgrade.TRANSACTION_MODIFY,
                reason = "Upgrade Abandoned",
            )
        } else {
            // mark moment as cancelled because user abandoned cart
            CrashReporter.cancelledTransaction(
                tag = TRANSACTION,
                properties = updatedBooking.getDataForReviewResMoment(isAuthenticated)
            )

            CrashReporter.endTransactionTimerProperty(
                transactionTag = TRANSACTION_BOOKING,
                timePropertyKey = BOOKING_RESERVATION_API_TIMER
            )

            CrashReporter.cancelledTransaction(
                tag = TRANSACTION_BOOKING,
                properties = updatedBooking.getDataForBookingReservationMoment(
                    isAuthenticated,
                    criticalFailureMessage?.first
                )
            )

            CrashReporter.cancelledTransaction(
                tag = CrashReporter.CrashReporterConstants.RoomUpgrade.TRANSACTION_MODIFY,
                properties = updatedBooking.getDataForBookingReservationUpgradeMoment(
                    isAuthenticated = isAuthenticated,
                    apiError = criticalFailureMessage?.first
                )
            )
        }
    }

    /**
     * @return the [ReviewReservationPointsRewardsItem] in the content list
     */
    private fun getContentPointsRewardsItem(): ReviewReservationPointsRewardsItem? =
        currentState.contentList
            .filterIsInstance<ReviewReservationPointsRewardsItem>()
            .firstOrNull()

    /**
     * @return the [ReviewReservationSummaryOfChargesItem] in the content list
     */
    private fun getContentSummaryOfChargesItem(): ReviewReservationSummaryOfChargesItem? =
        currentState.contentList
            .filterIsInstance<ReviewReservationSummaryOfChargesItem>()
            .firstOrNull()

    /**
     * @return the [ReviewReservationRoomPreferencesItem] in the content list
     */
    private fun getContentPreferencesItem(): ReviewReservationRoomPreferencesItem? =
        currentState.contentList
            .filterIsInstance<ReviewReservationRoomPreferencesItem>()
            .firstOrNull()

    /**
     * @return the [ReviewReservationPaymentInfoItem] in the content list
     */
    private fun getContentPaymentItem(): ReviewReservationPaymentInfoItem? =
        currentState.contentList
            .filterIsInstance<ReviewReservationPaymentInfoItem>()
            .firstOrNull()

    /**
     * @return the [ReviewReservationGuestInfoItem] in the content list
     */
    private fun getContentGuestInfoItem(): ReviewReservationGuestInfoItem? =
        currentState.contentList
            .filterIsInstance<ReviewReservationGuestInfoItem>()
            .firstOrNull()

    /**
     * @return the [ReviewReservationConsentsItem] in the content list
     */
    private fun getContentConsentsItem(): ReviewReservationConsentsItem? =
        currentState.contentList
            .filterIsInstance<ReviewReservationConsentsItem>()
            .firstOrNull()

    /**
     * Utility to add / remove a content item to the display map and then optionally update ViewState.
     */
    private fun stageComposeItemForDisplay(
        key: Int,
        item: ReviewReservationContentBaseItem<*>?,
        updateTiles: Boolean = true
    ) {
        if (item != null) {
            displayMap[key] = item
            if (updateTiles) {
                updateTiles()
            }
        } else {
            displayMap.remove(key)
        }
    }

    /**
     * Utility for taking the map of items staged for display and converting it to a list to give
     * to the ViewState.
     */
    private fun updateTiles() {
        updateState {
            copy(
                contentList = displayMap.toSortedMap().values.toList()
            )
        }
    }

    /**
     * Makes new call to Carts API and updates [cartModelStateFlow] with the result.
     * Used to display fees in Summary of Charges and other things.
     */
    private suspend fun createCart() {
        val booking = bookingRepository.booking().first()
        val currentCart = cartsRepository.getExistingCart()

        CrashReporter.startTransactionTimerProperty(
            TRANSACTION_REVIEW_RES_TIMER,
            PROPERTY_TIMER_GET_CART
        )

        val cartResponse = cartsRepository.createCart(booking)

        CrashReporter.endTransactionTimerProperty(
            TRANSACTION_REVIEW_RES_TIMER,
            PROPERTY_TIMER_GET_CART
        )

        if (cartResponse is LoadingState.Success) {
            logInfo(CREATE_CART, "Cart Created", booking)
            // add China App Identifier SRC code addOn if available
            if (!configRepository.config().first().chinaAppIdentifier.isNullOrEmpty()) {
                addChinaAppIdentifier()
            }
        } else {
            // just in case, DELETE the cart to free up the product
            // need to pass in from the "currentCart" that we held reference to before clearing the flow
            currentCart?.id?.let { deleteCart(it) }

            val apiError = cartResponse.getApiError()

            // TERMINAL ERROR: Cart Failed to Load, pop the user back.
            logContentErrorApiError(
                CREATE_CART,
                "Create cart failed",
                apiError = apiError,
            )

            sendEvent(
                event = if (apiError?.field == API_ERROR_GUEST_NOT_AUTHORIZED_FIELD) {
                    ReviewReservationEvents.DisplayQRVErrorMessage(
                        errorMsg = contentResolver.getString(R.string.QRV_API_ERROR_MESSAGE),
                        navigateBack = true,
                        showUserDismiss = false,
                    )
                } else {
                    ReviewReservationEvents.DisplayErrorMessage(
                        contentResolver.getString(R.string.RESERVATION_REVIEW_CART_ERROR),
                        true
                    )
                }
            )
        }
    }

    /**
     * Update Cart to append the China app identifier SRC code
     */
    private suspend fun addChinaAppIdentifier() {
        val booking = bookingRepository.booking().first()
        cartsRepository.updateCartAddOns(booking)
    }

    /**
     * Whenever the cart changes, makes an API call to refresh Product Details,
     * used to display the nightly rates (amongst other things).
     *
     * This call for v2/products should NOT be made in parallel with the carts call as it
     * can result in failures on the POST v3/trips to book the reservation.
     *
     * Updates the [productRateDetailsStateFlow] with the resulting Product Details.
     *
     * If the Cart is NULL for any reason OR there is a failure loading the Product Details,
     * this will be treated as a TERMINAL error and navigate the user back from ReviewRes.
     */
    private suspend fun refreshProductDetails() {
        val booking = bookingFlow.first()

        // Set up a temporary hardcoded ProductRateDetailsModel for dtt calls
        // TODO APP-41395 assess removal with full DTT launch
        if (dttBookingUtils.isDTTEnabled(booking)) {
            productRateDetailsStateFlow.value = ProductRateDetailsModel(
                productId = "dttProductId",
                rateSegments = emptyList()
            )
        } else {
            cartsRepository.cartFlow.distinctUntilChanged().collectLatest { cart ->
                cart?.let {
                    val productId = booking.roomRate.getRateProductId().orEmpty()

                    CrashReporter.startTransactionTimerProperty(
                        TRANSACTION_REVIEW_RES_TIMER,
                        PROPERTY_TIMER_PRODUCT_DETAILS
                    )

                    val rateDetailsLoadingState = productsRepository.getFreshProductRateDetails(
                        productId
                    )

                    CrashReporter.endTransactionTimerProperty(
                        TRANSACTION_REVIEW_RES_TIMER,
                        PROPERTY_TIMER_PRODUCT_DETAILS
                    )

                    return@let rateDetailsLoadingState.successValue()?.let {
                        productRateDetailsStateFlow.value = it
                        logInfo(REFRESH_PRODUCT_DETAILS, "Product Details Refreshed", booking)
                    } ?: run {
                        null
                    }
                } ?: run { // this will run if Cart OR Product Details is null
                    deleteCart()

                    /**
                     * TODO: APP-35222 - fix with delay removal
                     * This hardcoded delay is to prevent the crash that occurs when the cart is null
                     * and ReviewRes is in the background. When this occurs, multiple navigateBack()
                     * fragment transactions are executing at the same time which causes a crash.
                     * A better solution will be explored in the APP-35222 error handling ticket
                     * that removes this hardcoded delay, which is a hacky workaround.
                     */
                    delay(ERROR_MESSAGE_DELAY)

                    // TERMINAL ERROR: Product Details Failed to Load, pop the user back.
                    onTerminalFailureCallback(
                        methodName = REFRESH_PRODUCT_DETAILS,
                        message = "Product Details failed to load",
                        apiError = ApiError("Cart stateFlow is NULL")
                    )
                }
            }
        }
    }

    /**
     * Updates book now button
     */
    private fun updateBookNowButton(
        cart: CartModel?,
        productRateDetails: ProductRateDetailsModel?,
        booking: BookingModel
    ) {
        if (cart == null || productRateDetails == null) {
            // wait for both of those to be initialized before proceeding with displaying on button
            // product details isn't being used here but it's needed for summary of charges
            // so we won't want to expose ability to proceed with booking until that is init
            return
        }

        val grandTotalRateString = buildGrandTotalString(cart, booking)

        // if grand total is empty only show center text on the booking now button
        updateState {
            copy(
                bookNowButtonText = if (grandTotalRateString.isEmpty()) {
                    contentResolver.getString(
                        R.string.PROPERTY_RESULTS_BOOK_NOW_WITH_CURRENCY
                    )
                } else {
                    listOf(
                        contentResolver.getString(
                            R.string.PROPERTY_RESULTS_BOOK_NOW_WITH_CURRENCY
                        ),
                        grandTotalRateString
                    ).joinToString(" ")
                },
                bookNowContentDescription = listOf(
                    contentResolver.getString(
                        R.string.PROPERTY_RESULTS_BOOK_NOW_WITH_CURRENCY
                    ),
                    grandTotalRateString
                ).joinToString()
            )
        }

        logInfo(
            methodName = "updateBookNowButton",
            message = "Book Now Button Updated",
            booking = booking
        )
    }

    /**
     * Generates and stores the Accertify ID and Auth ID in the BookingModel, if not already present.
     * These are used for Fraud / Risk checks of payment card information.
     * Logs error if there is no property or start date selected.
     */
    private suspend fun generateAccertifyAndAuthIds() {
        val booking = bookingFlow.first()
        when {
            booking.search.startDate == null -> {
                TLogger.e(TAG, "generateAccertifyAndAuthIds: null start date")
            }

            booking.search.area.property?.propertyCode == null -> {
                TLogger.e(TAG, "generateAccertifyAndAuthIds: null property code")
            }

            else -> {
                accertifyRepository.requestTransactionIDsForBookingFlow(
                    inAuthTransactionId = booking.reservation.inAuthTransactionId,
                    accertifyTransactionId = booking.reservation.accertifyTransactionId,
                    propertyMarshaCode = booking.search.area.property.propertyCode,
                    startDate = booking.search.startDate.getOrDefault(),
                    orderRevisionNumber = booking.reservation.confirmation?.orderRevisionNumber
                ).let {
                    bookingRepository.updateReservation {
                        copy(inAuthTransactionId = it.first, accertifyTransactionId = it.second)
                    }
                    TLogger.d(
                        TAG,
                        "Accertify ID [${
                            bookingRepository.booking()
                                .first().reservation.accertifyTransactionId
                        }] stored in BookingModel"
                    )
                }
            }
        }
    }

    /**
     * Used to get the actual payment method ID, if the user is using a temporary payment method.
     * If the user is using a saved payment method, will return the encodedPaymentData as that
     * is what should be passed into the final Booking request.
     *
     * @return actual payment method ID that needs to be submitted in Booking request
     */
    private suspend fun getEncodedPaymentData(
        booking: BookingModel
    ): String? = suspendCoroutine {
        viewModelScope.launch {
            val actualPaymentMethodId = if (booking.reservation.isUsingTemporaryPaymentMethod()) {
                tempPaymentMethodFlow.first()?.paymentMethods?.firstOrNull()?.id
            } else {
                customerPaymentsModelState.currentValue.value()?.let { model ->
                    model.paymentMethods.firstOrNull { paymentModel ->
                        paymentModel.id == booking.reservation.paymentMethodId
                    }?.encodedPaymentData
                } ?: run {
                    TLogger.e(
                        TAG,
                        "Failed to get encoded payment data from payment ID [${booking.reservation.paymentMethodId}]"
                    )
                    null
                }
            }

            TLogger.d(TAG, "actual payment method ID [$actualPaymentMethodId]")
            it.resume(actualPaymentMethodId)
        }
    }

    /**
     * If the user is logged in, check the user's room preferences against available hotel addons.
     * Populate RoomAddon in the Booking Model with matching addons.
     *
     * If this property (1) has the pet add-on available (2) the user is searching with pets
     * and (3) the user doesn't already have a pet add-on, then also adds the pet add-on for all rooms.
     *
     * Also initializes the user's housekeeping preferences to the default offered by property,
     * if available.
     */
    private suspend fun getUserPreferences() {
        val booking = bookingFlow.first()
        val isModifyReservation = booking.reservation.isExistingReservation()
        val isModifyReservationAddOnsEmpty =
            booking.reservation.confirmation?.oldRoomAddOns.isNullOrEmpty()
        val addOnsNotInitialized: Boolean = booking.reservation.roomAddOns.isEmpty()

        // hold this ReservationModel for modification with ONE write to BookingRepo at end
        var updatedReservationModel: ReservationModel = booking.reservation

        updatedReservationModel = this.selectAddOnsFromUserPreferences(
            addOnsNotInitialized = addOnsNotInitialized,
            isModifyReservation = isModifyReservation,
            isModifyReservationAddOnsEmpty = isModifyReservationAddOnsEmpty,
            booking = booking,
            reservation = updatedReservationModel
        )

        val availableAddOns: List<RoomAddOn> = productsRepository.getProductExtras(
            productId = booking.roomRate.getRateProductId().orEmpty(),
            propertyId = booking.propertyCode.orEmpty()
        ).observeProducts().filterTerminalValues().first().value()?.addOns.orEmpty()

        updatedReservationModel = updatedReservationModel.prefillPetFriendlyAddOn(
            availableAddOns = availableAddOns,
            isSearchingWithPets = booking.search.isSearchingWithPets,
            numberOfRooms = booking.search.numberOfRooms,
        )

        booking.search.area.property?.propertyCode?.let {
            val houseKeepingSelection = housekeepingUtils.initHousekeepingSelections(
                propertyCode = it,
                numberOfRooms = booking.search.numberOfRooms,
                reservation = updatedReservationModel
            )
            updatedReservationModel = updatedReservationModel.copy(
                housekeeping = houseKeepingSelection
            )
        }

        bookingRepository.updateReservation { updatedReservationModel }

        // get updated booking for accurate logs and reports
        val updatedBooking = bookingFlow.first()
        logInfo(
            "getUserPreferences",
            "User Preferences for Add-Ons Initialized",
            updatedBooking
        )
    }

    /**
     * Pre-selects the add-ons based on the user's preferences.
     * Updates the [reservation] to return an instance that contains those add-ons.
     */
    private suspend fun selectAddOnsFromUserPreferences(
        addOnsNotInitialized: Boolean,
        isModifyReservation: Boolean,
        isModifyReservationAddOnsEmpty: Boolean,
        booking: BookingModel,
        reservation: ReservationModel
    ): ReservationModel = withContext(Dispatchers.Main.immediate) {
        val productId = booking.roomRate.getRateProductId().orEmpty()
        val propertyId = booking.propertyCode.orEmpty()

        var result = reservation
        if (!authManager.customerId.isNullOrBlank()) {
            val productExtrasDeferred = async {
                // TODO: later story - should this have embrace timer tracking?
                productsRepository.getProductExtras(
                    productId = productId,
                    propertyId = propertyId
                ).observeProducts().filterTerminalValues().first()
            }
            //If user has room preferences, load them into room add on.
            val userPrefsDeferred = async {
                userRepository.userInfo.observeUser()
                    .addTransactionTimerProperty(
                        TRANSACTION_REVIEW_RES_TIMER,
                        PROPERTY_TIMER_USER_INFO
                    )
                    .filterTerminalValues().first()
            }

            val productExtrasState = productExtrasDeferred.await()
            val userPrefsState = userPrefsDeferred.await()

            val productAddOns: List<RoomAddOn> = productExtrasState.value()?.addOns.orEmpty()
            val userRoomPrefs: List<UserPreferenceModel> =
                userPrefsState.value()?.roomPreferences.orEmpty()

            val shouldRestoreFromUserPrefs: Boolean =
                addOnsNotInitialized && userRoomPrefs.isNotEmpty() &&
                    (!isModifyReservation || isModifyReservationAddOnsEmpty)
            val shouldRestoreExistingForModifyFlow: Boolean = addOnsNotInitialized &&
                booking.reservation.isExistingReservation()

            when {
                shouldRestoreFromUserPrefs -> {
                    // only pulls add-ons from user preferences if user has NOT already selected add-ons
                    // and if it is not a modify reservation or modify reservation with empty addons
                    result = result.prefillAddOnsFromUserPreferences(
                        availableAddOns = productAddOns,
                        numberOfRooms = booking.search.numberOfRooms,
                        userPref = userRoomPrefs,
                        uxlMigrationStatusHeader = booking.roomRate.uxlMigrationStatusHeader
                    )
                }

                shouldRestoreExistingForModifyFlow -> {
                    // adding old addons for reservation from ReservationConfirmationModel
                    // if it is a modify reservation with old addons selected
                    result = result.prefillAddOnsFromExistingReservation(
                        availableAddOns = productAddOns,
                        numberOfRooms = booking.search.numberOfRooms
                    )
                }

                //TODO restore preferences from PUWYLO record in https://marriottcloud.atlassian.net/browse/APP-43215,
                // if user selected previously selected add-ons we need to restore them if they are still valid

                else -> {
                    // do nothing
                }
            }
        }
        return@withContext result
    }

    private suspend fun onTerminalFailureCallback(
        methodName: String,
        message: String,
        apiError: ApiError?
    ) {
        // TERMINAL ERROR: Something Critical Failed to Load, pop the user back.
        logContentErrorApiError(
            methodName = methodName,
            message = message,
            apiError = apiError
        )
        sendEvent(
            ReviewReservationEvents.DisplayErrorMessage(
                contentResolver.getString(
                    R.string.RESERVATION_REVIEW_MISSING_PRODUCT_ID_ERROR_MESSAGE
                ),
                true
            )
        )
    }

    /**
     * Booking call that is enabled to take either paymentMethod
     * PaymentMethodBodyParams (eapi) OR CommerceOrderPaymentMethodInput (dtt)
     */
    private suspend fun bookTrip(
        booking: BookingModel,
        paymentMethodId: String,
        cart: CartModel
    ): LoadingState<ReservationConfirmationModel> =
        orderRepository.bookTrip(
            booking = booking,
            userPaymentMethodModel = mapBookingToPaymentMethod(booking),
            isAdvancePayment = isAdvancePayment(booking),
            paymentMethodId = paymentMethodId,
            iataNumber = iataRepository.iataFlow().first(),
            cart = cart,
            gmtOffset = getPropertyGmtOffset(booking)
        )

    /**
     * Modify call call that is enabled to take either paymentMethod
     * PaymentMethodBodyParams (eapi) OR CommerceOrderPaymentMethodInput (dtt)
     */
    private suspend fun modifyTrip(
        booking: BookingModel,
        paymentMethodId: String
    ): LoadingState<ReservationConfirmationModel> =
        orderRepository.modifyTrip(
            cartId = cartsRepository.getExistingCart()?.id.orEmpty(),
            booking = booking,
            isAdvancePayment = isAdvancePayment(booking),
            paymentMethodId = paymentMethodId,
            gmtOffset = getPropertyGmtOffset(booking)
        )

    /**
     * Gets property gmt offset value from the property info data that will be used
     * for the create order calls. This value is needed along with the accertify token and
     * timestamp for accertify fraud detection.
     */
    private suspend fun getPropertyGmtOffset(
        booking: BookingModel
    ): String? = booking.search.area.property?.propertyCode?.let {
        propertyRepository.getPropertyInformation(it)
            .observeProperty()
            .addTransactionTimerProperty(
                TRANSACTION_REVIEW_RES_TIMER,
                PROPERTY_TIMER_PROPERTY_INFO
            )
            .filterTerminalValues().first().value()
            ?.gmtOffset
    }

    /**
     * Checks if there is a Pending NUA for the given tripId.
     * If the NUA is pending, show a toast message that their NUA will be canceled.
     *
     * @param tripId - the confirmation number associated to the NUA
     */
    private fun displayMessageForPendingNUA(tripId: String) = viewModelScope.launch {
        val nuaStatus = nuaRepository.getTripNUAStatus(tripId)
            .observeNUAStatus().filterTerminalValues().first().value()
        if (nuaStatus?.status == NUATripStatus.PENDING) {
            sendEvent(
                ReviewReservationEvents.DisplayNotificationMessage(
                    R.string.SNA_CANCEL_SUCCESS
                )
            )
        }
        hasCheckedPendingNUA = true
    }

    @Suppress("LongMethod")
    private suspend fun handleBookTripResponse(
        response: LoadingState<ReservationConfirmationModel>
    ) {
        if (response.isSuccess) {
            // save consent to UGI when the user agreed
            updateCoreRequiredConsent()

            // check if the booking existed / if this is a modify BEFORE we update our BookingModel
            // with the new confirmation below
            val oldBooking = bookingFlow.first()
            val isModifyBooking = oldBooking.reservation.isExistingReservation()
            val finalCart = cartsRepository.getExistingCart()

            //This is needed for upgrade to know the difference in price
            val oldTotalPrice = oldBooking.reservation.confirmation?.oldTotalPrice

            // update booking with new confirmation and final cart and get updated value
            bookingRepository.updateReservation {
                copy(
                    confirmation = response.value(),
                    finalCart = finalCart
                )
            }
            val booking = bookingFlow.first()
            //Track purchase Event
            trackPurchaseCompletedBranchEvent(finalCart?.grandTotalRate, booking)
            trackReservationModificationIfNeeded(
                isModifyBooking = isModifyBooking,
                booking = booking,
                isSuccess = true,
                cart = finalCart,
            )
            paymentMethodsRepository.clearTemporaryPaymentMethod()
            val isTripsRoomUpgradeEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_TRIPS_ROOM_UPGRADE_FEATURE
            )
            if (isModifyBooking && isTripsRoomUpgradeEnabled) {
                //delete cached RoomUpgrade data if modifying a reservation
                oldBooking.reservation.confirmation?.roomReservationMetadata?.firstOrNull()?.confirmationNumber?.let {
                    roomUpgradeRepository.deleteRoomUpgradeOptions(it)
                }
            }
            val preferences = getContentPreferencesItem()?.getPreferencesListItems().orEmpty()
            val preferenceHeading = getContentPreferencesItem()?.getPreferenceHeading()

            val summaryOfCharges = getActualSummaryOfCharges()

            // shouldn't matter but resetting just in case
            apiFailureMessage = null
            criticalFailureMessage = null

            val paymentCard = getContentPaymentItem()?.getPaymentCardData()
                ?: PaymentCard(
                    cardType = "", cardNumber = "•••• XXXX"
                ) // shouldn't be possible but just in case
            sendEvent(
                ReviewReservationEvents.NavigateToReservationConfirmation(
                    usedPoints = cartsRepository.getExistingCart()?.grandTotalPointsRate?.points.isGreaterThan(
                        0
                    ) == true,
                    paymentCard = paymentCard,
                    isModifyBooking = isModifyBooking,
                    summaryTiles = summaryOfCharges,
                    preferenceTiles = preferences,
                    preferenceHeading = preferenceHeading.takeIf { preferences.isNotEmpty() }
                )
            )
            sendEvent(ReviewReservationEvents.DisplayFullScreenProgressLoader(false))
            finishEmbraceTrackingForSuccessfulBooking(booking, finalCart, oldTotalPrice)
            tracker.trackBookingSuccess()
        } else {
            val oldBooking = bookingFlow.first()
            val isModifyBooking = oldBooking.reservation.isExistingReservation()
            trackReservationModificationIfNeeded(
                isModifyBooking = isModifyBooking,
                booking = oldBooking,
                isSuccess = false,
                cart = cartsRepository.getExistingCart(),
            )
            handleBookTripFailure(response.getApiError())
            tracker.trackBookingFailed()
        }
        bookingInProgress = false
    }

    private fun trackReservationModificationIfNeeded(
        isModifyBooking: Boolean,
        booking: BookingModel,
        isSuccess: Boolean,
        cart: CartModel?,
    ) {
        if (!isModifyBooking) return
        tracker.trackReservationModification(
            bookingModel = booking,
            cart = cart,
            isSuccess = isSuccess,
        )
    }

    /**
     * Tracks the purchase completed branch event
     */
    private suspend fun trackPurchaseCompletedBranchEvent(
        grandTotal: RatePrice?,
        bookingModel: BookingModel
    ) {
        val countryCode = bookingModel.propertyCode?.let {
            propertyRepository.getPropertyInformation(it).observeProperty().first()
                .value()?.countryCode
        }.orEmpty()
        val nightlyRateUSD =
            bookingModel.roomRate.selectedRate?.productRates?.firstOrNull()?.avgNightlyRate?.run {
                exchangeRateRepository.convertRatePrice(this, CurrencyType.USD)
            }?.originValue.getOrDefault()
        val memberLevelName = RewardLevelTypes.getNameForCurrentRewardsLevel(
            contentResolver,
            rewardsInfoModel.first().value()?.currentLevelType
        )

        analytics.trackPurchaseCompletedBranchEvent(
            grandTotal = grandTotal,
            countryCode = countryCode,
            bookingModel = bookingModel,
            nightlyRateUSD = nightlyRateUSD,
            memberLevel = memberLevelName,

            )
    }

    /**
     * Completes Embrace tracking moments and timers for a successful reservation.
     */
    private fun finishEmbraceTrackingForSuccessfulBooking(
        booking: BookingModel,
        finalCart: CartModel?,
        oldTotalPrice: RatePrice?
    ) {
        CrashReporter.endTransaction(
            tag = TRANSACTION,
            properties = booking.getDataForReviewResMoment(isAuthenticated)
        )

        CrashReporter.endTransactionTimerProperty(
            transactionTag = TRANSACTION_BOOKING,
            timePropertyKey = BOOKING_RESERVATION_API_TIMER
        )

        CrashReporter.endTransaction(
            tag = TRANSACTION_BOOKING,
            properties = booking.getDataForBookingReservationMoment(
                isAuthenticated,
                criticalFailureMessage?.first
            )
        )

        CrashReporter.endTransaction(
            tag = CrashReporter.CrashReporterConstants.RoomUpgrade.TRANSACTION_MODIFY,
            endReason = RES_CONFIRMATION,
            properties = booking.getDataForBookingReservationUpgradeMoment(
                isAuthenticated = isAuthenticated,
                finalCart = finalCart,
                oldTotalPrice = oldTotalPrice
            )
        )
    }

    /**
     * Displays message to user about the failure. Navigates back if needed.
     * Does some error logging around the POST v3/trips failure to Embrace.
     */
    private suspend fun handleBookTripFailure(apiError: ApiError?) {
        logContentErrorApiError(
            methodName = HANDLE_BOOK_TRIP_RESPONSE,
            message = "API failure",
            apiError = apiError
        )

        // navigate back and display cart error message, if is an INVALID_CART_ID error
        val navigateBack: Boolean =
            apiError?.code == GQL_ERROR_CODE_422_INVALID_CART_ID || apiError?.code == ERROR_FIELD_INVALID_CART_ID
        if (apiError?.code == ERROR_FIELD_INVALID_GUEST_ID) {
            // resetting guestId so that a new one can be generated or user can book without guestId
            bookingRepository.updateReservation { copy(guestsId = null) }
        }

        sendEvent(ReviewReservationEvents.DisplayFullScreenProgressLoader(false))
        if (
            apiError?.field == API_ERROR_GUEST_NOT_AUTHORIZED_FIELD ||
            apiError?.code == API_ERROR_GUEST_NOT_AUTHORIZED_FIELD
        ) {
            sendEvent(
                ReviewReservationEvents.DisplayQRVErrorMessage(
                    errorMsg = contentResolver.getString(R.string.QRV_API_ERROR_MESSAGE),
                )
            )
        } else {
            displayErrorMessage(navigateBack, apiError?.message)
        }

        CrashReporter.endTransactionTimerProperty(
            transactionTag = TRANSACTION_BOOKING,
            timePropertyKey = BOOKING_RESERVATION_API_TIMER
        )

        CrashReporter.failTransaction(
            tag = TRANSACTION_BOOKING,
            properties = bookingFlow.first().getDataForBookingReservationMoment(
                isAuthenticated = isAuthenticated,
                apiError = apiError,
            )
        )
    }

    /**
     * Returns the current summary of charges tiles to pass to Reservation Confirmation.
     */
    private fun getActualSummaryOfCharges(): List<SummaryOfChargesUiItem> =
        getContentSummaryOfChargesItem()?.getSummaryOfChargesListItems().orEmpty()

    /**
     * Displays specific error messages for first and second failure for bookNow event
     */
    private fun displayErrorMessage(
        navigateBack: Boolean = false,
        apiErrorMessage: String? = null
    ) {
        bookingFailureCount += 1
        val bookingErrorMsg = if (bookingFailureCount <= 1) {
            contentResolver.getString(
                R.string.RESERVATION_REVIEW_BOOKING_FIRST_FAILURE_ERROR_MESSAGE
            )
        } else {
            contentResolver.getString(
                R.string.RESERVATION_REVIEW_BOOKING_SECOND_FAILURE_ERROR_MESSAGE
            )
        }
        val errorMessage = apiErrorMessage?.let { "$apiErrorMessage\n\n$bookingErrorMsg" }
            ?: bookingErrorMsg
        sendEvent(
            ReviewReservationEvents.DisplayErrorMessage(
                errorMessage,
                navigateBack = navigateBack
            )
        )
    }

    /**
     * Return true if KR, CN, or VN user doesn't save the consent. Otherwise, return false.
     */
    private fun needSaveConsent(
        countryCode: String
    ): Boolean = getContentConsentsItem()?.getCoreRequiredConsentVisibility() == true &&
        (countryCode == LocaleUtils.VIETNAM_COUNTRY_CODE || countryCode == Locale.CHINA.country || countryCode == Locale.KOREA.country)

    /**
     * Save the core required consent to UGI. Ignore the response
     */
    private suspend fun updateCoreRequiredConsent() {
        val userInfoModel = if (isAuthenticated) {
            userRepository.userInfo.observeUser().filterTerminalValues().first().value()
        } else {
            null
        }

        val countryCode = bookingFlow.first().reservation.temporaryGuestInfo?.countryCode
            ?: userInfoModel?.addresses?.firstOrNull()
                ?.takeIf { it.isAddressComplete() }?.countryCode

        if (countryCode != null && needSaveConsent(countryCode)) {
            val featuresByGroupList = listOf(
                CustomerFeatureInput(
                    AGREED,
                    ConsumerFeatureTypes.CORE_REQUIRED_CONSENT.rawValue
                ),
                CustomerFeatureInput(
                    countryCode,
                    ConsumerFeatureTypes.CORE_REQUIRED_CONSENT_COUNTRY.rawValue
                ),
            )
            userRepository.updateCustomerFeatures(
                featuresByGroupList
            ).filterTerminalValues().first().value()
        }
    }

    /**
     * Get a map of properties to be used on the [logContentErrorApiError] and [logContentInfoApiError] functions
     * for embrace reporting.
     */
    private suspend fun getProperties(
        methodName: String,
        message: String,
        apiError: ApiError?,
        isLoggingError: Boolean
    ): MutableMap<String, Any> {
        val bookingInfo = if (isLoggingError) {
            bookingFlow.first().getReservationDataForReviewResErrorLog(isAuthenticated)
        } else {
            bookingFlow.first().getReservationDataForReviewResMoment(isAuthenticated)
        }

        return bookingInfo.apply {
            this["className"] = ReviewReservationViewModel::class.java.simpleName
            this["methodName"] = methodName
            putAll(CrashReporter.getErrorInfo(message, apiError))
        }
    }

    override fun processIntent(intent: ReviewReservationIntent) {
        when (intent) {
            ReviewReservationIntent.OnBookNowClicked -> onBookNowClicked()
            ReviewReservationIntent.OnCancelClicked -> onCancelClicked()
            ReviewReservationIntent.OnNavigateBack -> sendEvent(ReviewReservationEvents.NavigateBack)
            ReviewReservationIntent.ScrollToIndexComplete -> updateState { copy(scrollToIndex = null) }
            ReviewReservationIntent.OnPetPolicyClicked -> onPetPolicyClicked()
            ReviewReservationIntent.OnAppliedAwardsClicked -> navToEligibleAwards()
            ReviewReservationIntent.OnRateSplitInfoClicked ->
                sendEvent(ReviewReservationEvents.NavigateToPreferredCurrencyDialog)

            ReviewReservationIntent.OnWhatToExpectClicked -> onWhatToExpectClicked()
            ReviewReservationIntent.OnRoomPreferencesClicked -> onRoomPreferencesClicked()
            is ReviewReservationIntent.OnCoBrandMarketingItemClicked ->
                onCoBrandMarketingItemClicked(intent.destinationUrl)

            is ReviewReservationIntent.OnDispatchEvent -> sendEvent(intent.event)
        }
    }

    fun scrollToViewPosition(index: Int) {
        updateState {
            copy(scrollToIndex = index)
        }
    }

    private fun onCoBrandMarketingItemClicked(destinationUrl: String) {
        cartsRepository.getExistingCart()?.id?.let { cartId ->
            sendEvent(
                ReviewReservationEvents.NavigateToInstantCreditCardOffer(
                    cartId = cartId,
                    url = destinationUrl,
                )
            )
        }
    }

    private fun onWhatToExpectClicked() {
        analytics.trackWhatToExpectClick()
        viewModelScope.launch {
            val property = bookingRepository.booking().first().search.area.property
            configRepository.config().first().let { configModel ->
                sendEvent(
                    ReviewReservationEvents.NavigateToWebView(
                        url = configModel.getWhatToExpectUrl(
                            propertyCode = property?.propertyCode.orEmpty(),
                            brandId = property?.brandCode.getOrDefault().uppercase(),
                            contentResolver = contentResolver
                        )
                    )
                )
            }
        }
    }

    private fun onRoomPreferencesClicked() {
        analytics.trackPreferencesClick()
        sendEvent(ReviewReservationEvents.NavigateToRoomPreferences)
    }

    /**
     * Expands the details for this property's pet policy.
     */
    private fun onPetPolicyClicked() = viewModelScope.launch {
        bookingRepository.booking().first().search.area.property?.propertyCode?.let {
            sendEvent(ReviewReservationEvents.NavigateToPetPolicyInfo(it))
        }
    }
}
