package com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.mapValue
import com.marriott.mrt.core.extensions.areAnyEmpty
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.isGreaterThan
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.StringConstants
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.booking.cancel.CancelOrderCost
import com.marriott.mrt.v10.core.persistence.models.booking.cancel.DTTCancelTripParams
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppPhoneNumbers
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.persistence.models.join.PrefillJoinUserInfo
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatusModel
import com.marriott.mrt.v10.core.persistence.models.payment.PaymentMethodsModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RateSegment
import com.marriott.mrt.v10.core.persistence.models.reservation.getFormattedPointsDisplay
import com.marriott.mrt.v10.core.persistence.models.reservation.getMultiRoomFormattedDisplay
import com.marriott.mrt.v10.core.persistence.models.reservation.getNightlyBreakdownText
import com.marriott.mrt.v10.core.persistence.models.reservation.getOriginalPointsPriceAmount
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsPrimaryGuestInfo
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.persistence.models.user.daysSinceJoining
import com.marriott.mrt.v10.core.persistence.models.user.getHomeAddress
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.booking.cancel.CancelRepository
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMContentRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.NUARepository
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.observeNUAStatus
import com.marriott.mrt.v10.core.repositories.paymentmethods.PaymentMethodsRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.observePaymentMethods
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.OrderIds
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.builders_legacy.LegacyTripDetailsBuilder.Companion.HOME_ADDRESS_TYPE_CODE
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.DeviceUtils.px
import com.marriott.mrt.v10.core.util.GuestInfo
import com.marriott.mrt.v10.core.util.GuestInfoUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.adapter_model.BookingTotalPriceTileItem
import com.marriott.mrt.v10.features.booking.adapter_model.RateSplitTileItem
import com.marriott.mrt.v10.features.booking.common.ReservationUtils
import com.marriott.mrt.v10.features.booking.common.getFormattedNumber
import com.marriott.mrt.v10.features.booking.sub_features.housekeeping.HousekeepingUtils
import com.marriott.mrt.v10.features.trips.common.BrandContentTileItem
import com.marriott.mrt.v10.features.trips.common.extensions.addTripParams
import com.marriott.mrt.v10.features.trips.common.extensions.isCancelPolicyEligible
import com.marriott.mrt.v10.features.trips.common.extensions.isFliggyOrWmpReservation
import com.marriott.mrt.v10.features.trips.common.extensions.isGroupReservation
import com.marriott.mrt.v10.features.trips.common.extensions.isRateSuppressed
import com.marriott.mrt.v10.features.trips.common.extensions.isSMBReservation
import com.marriott.mrt.v10.features.trips.common.extensions.isTripCancellable
import com.marriott.mrt.v10.features.trips.common.extensions.isTripModifiable
import com.marriott.mrt.v10.features.trips.common.extensions.isWmpReservation
import com.marriott.mrt.v10.features.trips.common.extensions.orderTransactionTripId
import com.marriott.mrt.v10.features.trips.common.toBrandContentTileItem
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.features.trips.common.util.TripUtils.findInUserCreditCards
import com.marriott.mrt.v10.features.trips.common.util.TripUtils.findReservationUrl
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.view_model.ReservationDetailsTracker
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter.ReservationDetailsActionCallback
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter.ReservationDetailsAdapterItem
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter.ReservationDetailsAdapterItem.TileItemType.ITEM_TYPE_ADDITIONAL_CHARGES
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter.ReservationDetailsAdapterItem.TileItemType.ITEM_TYPE_CANCELLATION_POLICY
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter.ReservationDetailsAdapterItem.TileItemType.ITEM_TYPE_GUEST_INFORMATION
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter.ReservationDetailsAdapterItem.TileItemType.ITEM_TYPE_HOTEL_MESSAGES
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter.ReservationDetailsAdapterItem.TileItemType.ITEM_TYPE_MODIFYING_YOUR_RESERVATION
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter.ReservationDetailsAdapterItem.TileItemType.ITEM_TYPE_PREFERENCES_AND_ACCESSIBILITY
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter.ReservationDetailsAdapterItem.TileItemType.ITEM_TYPE_RATE_DETAILS
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter.ReservationDetailsAdapterItem.TileItemType.ITEM_TYPE_SUMMARY_OF_CHARGES
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter.ReservationDetailsHeaderItem
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter.ReservationDetailsOptionsActions
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter.ReservationDetailsOptionsItem
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter.ReservationDetailsPaymentInfoActions
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter.ReservationDetailsPaymentInfoItem
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter.ReservationDetailsPreferencesAndAccessibilityItem
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter.ReservationDetailsRoomPreferenceSubHeaderTileItem
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter.ReservationDetailsRoomPreferenceTileItem
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter.ReservationDetailsStayInformationActions
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter.ReservationDetailsStayInformationItem
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter.ReservationDetailsSummaryOfChargesItem
import com.marriott.mrt.v10.model.property.MESSAGE_KEY
import com.marriott.mrt.v10.model.property.PropertyHousekeepingModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyMessagesModel
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel
import com.marriott.mrt.v10.model.property.PropertyTransportationModel
import com.marriott.mrt.v10.model.property.getAdditionalCharges
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandMarketingTileActions
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import javax.inject.Inject
import kotlin.collections.firstOrNull

/**
 * Reservation Details ViewModel
 */
@HiltViewModel
@Deprecated("Use the ReservationDetailsViewModel under the reservation_details package.")
class ReservationDetailsViewModel @Inject constructor(
        private val applicationScope: CoroutineScope,
        private val propertyRepository: PropertyRepository,
        private val paymentMethodsRepository: PaymentMethodsRepository,
        private val tripsRepository: TripsRepository,
        private val nuaRepository: NUARepository,
        private val userRepository: UserRepository,
        private val configRepository: ConfigRepository,
        private val coBrandRepository: CoBrandRepository,
        private val bookingRepository: BookingRepository,
        private val demRepository: DEMContentRepository,
        private val reservationUtils: ReservationUtils,
        private val contentResolver: MRTContentResolver,
        private val tripsContentProvider: TripsContentProvider,
        private val dateResolver: MRTDateResolver,
        private val authManager: AuthManager,
        private val reservationDetailsAnalytics: ReservationDetailsAnalytics,
        private val reservationDetailsTracker: ReservationDetailsTracker,
        private val cancelRepository: CancelRepository
) : MarriottBaseViewModel<ReservationDetailsState, ReservationDetailsEvents>(
        reservationDetailsAnalytics
),
    ReservationDetailsOptionsActions,
    ReservationDetailsStayInformationActions,
    ReservationDetailsActionCallback,
    ReservationDetailsPaymentInfoActions,
    CoBrandMarketingTileActions {

    companion object {
        private val TAG = ReservationDetailsViewModel::class.java.simpleName
        private const val NEW_LINE_SINGLE = "\n"
        const val SMB_MBOX_TOP_BOTTOM_MARGIN = 24
    }

    private val housekeepingUtils: HousekeepingUtils =
            HousekeepingUtils(propertyRepository, contentResolver)
    private var tripDetailsModelState: MRTCustomerModelState<TripDetailsModel>? = null
    private var paymentMethodsModel: PaymentMethodsModel? = null
    private var propertyInfoModel: PropertyInfoModel? = null
    private var propertyMessageModel: PropertyMessagesModel? = null
    private var propertyTransportationModel: PropertyTransportationModel? = null
    private var propertyPoliciesModel: PropertyPoliciesModel? = null
    private var propertyHousekeepingModel: PropertyHousekeepingModel? = null
    private var tripDetailsModel: TripDetailsModel? = null
    private var tripModel: Trip? = null
    private var userInfoModel: UserInfoModel? = null
    private var userRewardsModel: UserRewardsModel? = null
    private var configModel: ConfigModel? = null
    private var isTripInProfile: Boolean = false
    private var isFromFindReservationFeature: Boolean = false
    private var observeSignInJob: Job? = null
    private var trackPageLoad: Boolean = true
    private var nuaStatus: NUATripStatus = NUATripStatus.NO_NUA
    private var nuaTripStatusModel: NUATripStatusModel? = null
    private var smbReservationMBoxTileItem: BrandContentTileItem? = null
    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_TWO_DECIMALS))
    }

    private val decimalFormatterBigNumber by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }

    private val segmentDateFormatter by lazy {
        dateResolver.getDateFormatter(R.string.DATE_DAY_WEEK_MONTH_DAY_SHORT)
    }

    /**
     * The confirmation number of the trip.
     *
     * This is needed to retrieve the associated [TripDetailsModel]. This is a required property
     * that should only be set during [init] and is provided from the originating page.
     */
    private var tripId: String = ""

    override fun buildInitialState(): ReservationDetailsState = ReservationDetailsState(
            reservationDetailsItemList = listOf(
                    SkeletonLoaderItem(
                            screenLayoutId = R.layout.trips_item_reservation_detail_skeleton_view_10
                    )
            )
    )

    /**
     * Callback when a reservation details list item is clicked.
     */
    override fun onReservationDetailsItemClicked(item: ReservationDetailsAdapterItem) {
        when (item.tileItemType) {
            ITEM_TYPE_HOTEL_MESSAGES -> {
            } // TODO: Callback logic handled in separate story
            ITEM_TYPE_RATE_DETAILS -> {
                sendEvent(
                        ReservationDetailsEvents.NavigateToRateDetailsDialog(
                                confirmationNumber = tripId
                        )
                )
            }

            ITEM_TYPE_SUMMARY_OF_CHARGES -> {
                sendEvent(
                        ReservationDetailsEvents.NavigateToWeb(
                                configModel?.summaryOfChargesUrl.orEmpty()
                        )
                )
            }

            ITEM_TYPE_ADDITIONAL_CHARGES -> {
            } // TODO: Callback logic handled in separate story
            ITEM_TYPE_GUEST_INFORMATION -> {
            } // TODO: Callback logic handled in separate story
            ITEM_TYPE_PREFERENCES_AND_ACCESSIBILITY -> {
            } // TODO: Callback logic handled in separate story
            ITEM_TYPE_MODIFYING_YOUR_RESERVATION -> {
            } // TODO: Callback logic handled in separate story
            ITEM_TYPE_CANCELLATION_POLICY -> {
            } // TODO: Callback logic handled in separate story
        }
    }

    override fun onPetPolicyClicked() {
        propertyInfoModel?.propertyCode?.let {
            sendEvent(ReservationDetailsEvents.NavigateToPetPolicyInfo(it))
        }
    }

    /**
     * TODO: later story
     *      check that user is signed in + trip is found on user account
     *      + TripDetailsModel.isModifiable (unless UI is disabled)
     */
    override fun onPaymentInfoClicked() {
        sendEvent(ReservationDetailsEvents.NavigateToModifyPayment(tripId))
    }

    /**
     * TODO: later story
     *      check that user is signed in + trip is found on user account
     *      + TripDetailsModel.isModifiable (unless UI is disabled)
     */
    override fun onModifyClicked() {
        tripModel?.let {
            //do not allow modify reservation if NUA is approved or pending and within cut off time.
            val nuaAlertText = tripsContentProvider.getUnableToModifyReservationTextForNUA(
                    nuaStatus,
                    propertyInfoModel?.timeZone,
                    it.startDate
            )
            if (nuaAlertText.isNullOrEmpty()) {
                //No NUA error to be shown proceed with modify
                handleModifyReservation()
            } else {
                //Show NUA Error.
                sendEvent(ReservationDetailsEvents.DisplayError(nuaAlertText))
            }
        }
    }

    override fun onRequestNUALinkClicked() {
        reservationDetailsAnalytics.trackRequestNUALinkClick()
        sendEvent(ReservationDetailsEvents.NavigateToNUARequest(tripId))
    }

    override fun onBookAnotherClicked() {
        val trip = tripModel ?: return

        viewModelScope.launch {
            bookAnotherRoom(trip)
            sendEvent(ReservationDetailsEvents.NavigateToRoomList)
        }
    }

    private suspend fun bookAnotherRoom(trip: Trip) {
        bookingRepository.clearBooking()
        val freshBooking = bookingRepository.getFreshBooking()
        val newSearch = freshBooking.search.copy(
                startDate = dateResolver.genericDateParse(trip.startDate)?.time,
                endDate = dateResolver.genericDateParse(trip.endDate)?.time,
                area = freshBooking.search.area.copy(
                        property = SelectedPropertyModel(trip.propertyCode, ""),
                ),
        )

        val newReservation = freshBooking.reservation
        val newBooking = freshBooking.copy(search = newSearch, staging = newSearch, reservation = newReservation)
        bookingRepository.resetBooking(newBooking)

        bookingRepository.updateBooking {
            copy(search = newSearch, staging = newSearch, reservation = newReservation)
        }
    }

    /**
     * Callback when guest clicks to cancel their reservation.
     */
    override fun onCancelClicked() {
        when {
            tripDetailsModel?.isVistana.getOrFalse() ->
                sendEvent(
                        ReservationDetailsEvents.NavigateToPhoneCall(
                                configModel
                                        ?.getGenericMobileNativeAppPhoneNumbers(
                                                key = ConfigModelKeys.KEY_VISTANA_DIRECT_NUMBER,
                                                contentResolver = contentResolver
                                        ).orEmpty()
                        )
                )

            tripDetailsModel?.isGroupReservation() == true -> sendEvent(
                ReservationDetailsEvents.NavigateToModifyOrCancelGroupBookingDialog(
                    title = R.string.CANCEL_RESERVATION_ALERT_TITLE,
                    body = R.string.CONTACT_PROPERTY_TO_CANCEL_RESERVATION,
                    propertyInfoModel?.phones?.first().orEmpty()
                )
            )

            else -> {
                // Get the appropriate cancel body and title depending on NUA status
                val title = tripsContentProvider.getCancelReservationAlertTitle(
                        nuaTripStatus = nuaStatus
                )
                val body = tripsContentProvider.getCancelReservationAlertBody(
                    nuaTripStatus = nuaStatus,
                    startDateString = tripModel?.startDate,
                    timeZone = propertyInfoModel?.timeZone,
                    multiRoom = tripDetailsModel?.numberOfRooms?.isGreaterThan(1) == true
                )
                sendEvent(
                        ReservationDetailsEvents.NavigateToCancellationConfirmationDialog(
                                body,
                                title
                        )
                )
            }
        }
    }

    /**
     * Callback when guest clicks to cancel some rooms on a multi-room reservation.
     */
    override fun onCancelSomeRoomClicked() {
        configModel?.findReservationUrl(contentResolver)?.let { url ->
            sendEvent(ReservationDetailsEvents.NavigateToCancelSomeRoomsConfirmationDialog(url))
        }
    }

    /**
     * Callback when guest clicks on CoBrand marketing item
     */
    override fun onMarketingItemClicked(destinationUrl: String) {
        sendEvent(
                ReservationDetailsEvents.NavigateToCoBrandWebView(
                        destinationUrl
                )
        )
    }

    /**
     * Callback when guest confirms they wish to cancel their reservation.
     *
     * This is the first dialog we display when user initiates cancellation.
     */
    fun onCancelReservationConfirmed() {
        showProgressLoader(isVisible = true)
        viewModelScope.launch {
            showProgressLoader(isVisible = false)
            val getCancelTripInfo = cancelTrip()
            val cancellationCost = getCancelTripInfo.first
            val hasError = getCancelTripInfo.second

            when {
                cancellationCost != null && cancellationCost.hasFee() -> {
                    sendCancelFeeEvent(cancellationCost)
                }

                hasError -> {
                    sendCancellationErrorEvent()
                }

                else -> {
                    cancellationSuccessFlow()
                }
            }
        }
    }

    /**
     * Callback when guest confirms they wish to cancel their reservation with fee charge.
     *
     * This dialog is only displayed when a fee is included with the cancellation.
     */
    fun onCancellationFeeConfirmed() {
        showProgressLoader(isVisible = true)
        viewModelScope.launch {
            // proceed with regular confirm fee cancellation flow
            when (confirmCancelTripLoadingState()) {
                is LoadingState.Success -> {
                    // Force refresh trips before navigating to cancelled trips.
                    showProgressLoader(isVisible = false)
                    cancellationSuccessFlow()
                }

                else -> {
                    sendCancellationErrorEvent()
                }
            }
        }
    }

    /**
     * Starts the initial loading of this page.
     *
     * @param confirmationNumber the confirmation number of the trip.
     * @param startDate startDate of the trip.Used only when coming from Find Reservation feature.
     * @param endDate end date of the trip.Used only when coming from Find Reservation feature.
     * @param itemId item id used for adding an order to profile.Used only when coming from Find Reservation feature.
     * @param propertyCode the property code.Used only when coming from Find Reservation feature.
     */
    fun init(
            confirmationNumber: String,
            orderId: String?,
            startDate: String?,
            endDate: String?,
            itemId: String?,
            propertyCode: String?
    ) {
        tripId = confirmationNumber
        //If the start date is not null, then its coming from FindReservationFeature
        if (startDate != null) {
            isFromFindReservationFeature = true
            tripModel = Trip(
                    confirmationNumber = confirmationNumber,
                    orderId = orderId.orEmpty(),
                    startDate = startDate,
                    endDate = endDate.orEmpty(),
                    itemId = itemId.orEmpty(),
                    propertyCode = propertyCode.orEmpty()
            )
        }
        viewModelScope.launch {
            if (isUserSignedIn()) {
                loadActiveTrips(confirmationNumber)
                loadCustomerPaymentMethods()
                loadUserInfo()
                loadUserRewardsInfo()
            } else {
                loadTripDetailsFromDBCache()
            }
        }
        loadConfig()
    }

    fun onBackClicked(): Unit = sendEvent(ReservationDetailsEvents.NavigateBackEvent)

    fun addOrViewTripsClicked() {
        if (isTripInProfile) {
            //Navigating to Trips
            sendEvent(ReservationDetailsEvents.NavigateToTrips())
        } else {
            reservationDetailsAnalytics.trackAddToTripsClick()
            if (isUserSignedIn()) {
                showProgressLoader(isVisible = true)
                addTripToProfile()
            } else {
                sendEvent(
                        ReservationDetailsEvents.NavigateToMemberPrompt(
                                tripDetailsModel?.primaryGuestInfo?.toPrefillJoinUserInfo()
                        )
                )
                observeSignInOrJoin()
            }
        }
    }

    private fun TripsPrimaryGuestInfo.toPrefillJoinUserInfo(): PrefillJoinUserInfo =
            PrefillJoinUserInfo(
                    emailAddress = emailAddress,
                    firstName = firstName,
                    lastName = lastName,
                    phoneNumber = phoneNumber,
                    countryCode = countryCode,
                    postalCode = postalCode
            )

    /**
     * Method used to call cancelTripRequest to start cancellation flow
     */
    private suspend fun cancelTrip() = cancelRepository.cancelTripRequest(
        params = DTTCancelTripParams(
            confirmationNumber = tripId,
            migratedTripIdByTripId = tripDetailsModel?.migratedTripIdByTripId.orEmpty(),
            checkInDate = tripModel?.startDate.orEmpty(),
            itemId = tripModel?.itemId.orEmpty(),
            firstName = tripDetailsModel?.primaryGuestInfo?.firstName.orEmpty(),
            lastName = tripDetailsModel?.primaryGuestInfo?.lastName.orEmpty(),
            emailAddress = userInfoModel?.emails?.firstOrNull()?.emailAddress.orEmpty(),
            isMultiRoomBooking = tripDetailsModel?.numberOfRooms.getOrDefault() > 1,
            tripIds = tripDetailsModel?.migratedTripIdByTripId?.keys.orEmpty(),
            propertyId = tripModel?.propertyCode.orEmpty(),
            orderId = tripModel?.orderId.orEmpty(),
            uxlMigrationStatusHeader = tripDetailsModel?.uxlMigrationStatus,
            isRedemption = tripDetailsModel?.isRedemption.getOrDefault(),
            requestedBy = tripDetailsModel?.requestedBy
        )
    )

    /**
     * method used to call confirmCancelTripRequest to cancel trip
     * after user accepted cancellation fee
     */
    private suspend fun confirmCancelTripLoadingState() = cancelRepository.confirmCancelTripRequest(
        params = DTTCancelTripParams(
            confirmationNumber = tripId,
            migratedTripIdByTripId = tripDetailsModel?.migratedTripIdByTripId.orEmpty(),
            checkInDate = tripModel?.startDate.orEmpty(),
            itemId = tripModel?.itemId.orEmpty(),
            firstName = tripDetailsModel?.primaryGuestInfo?.firstName.orEmpty(),
            lastName = tripDetailsModel?.primaryGuestInfo?.lastName.orEmpty(),
            emailAddress = userInfoModel?.emails?.firstOrNull()?.emailAddress.orEmpty(),
            isMultiRoomBooking = tripDetailsModel?.numberOfRooms.getOrDefault() > 1,
            tripIds = tripDetailsModel?.migratedTripIdByTripId?.keys.orEmpty(),
            propertyId = tripModel?.propertyCode.orEmpty(),
            orderId = tripModel?.orderId.orEmpty(),
            uxlMigrationStatusHeader = tripDetailsModel?.uxlMigrationStatus,
            isRedemption = tripDetailsModel?.isRedemption.getOrDefault(),
            requestedBy = tripDetailsModel?.requestedBy
        )
    )

    /**
     *  An error occurred during cancellation for either regular cancellation
     *  or confirm cancellation request (fee), show cancellation error message.
     */
    private fun sendCancellationErrorEvent() {
        TLogger.d(TAG, "Error initiating cancellation...")
        // An error occurred, show cancellation error message.
        showProgressLoader(isVisible = false)
        displayCancellationError()
    }

    /**
     * Cancellation success flow
     *
     * When there is no fee included with the cancellation, the api will automatically cancel the reservation.
     * Force refresh trips before navigating to cancelled trips.
     */
    private fun cancellationSuccessFlow() {
        TLogger.d(TAG, "Success initiating and submitting cancellation...")
        // When there is no fee included with the cancellation, the api will automatically cancel the reservation.
        // Force refresh trips before navigating to cancelled trips.
        trackReservationCancellation(isSuccess = true)
        cancellationDataRefresh()
        sendEvent(
                ReservationDetailsEvents.DisplayToast(
                        contentResolver.getString(
                                R.string.CANCEL_TRIP_SUCCESS_MESSAGE
                        )
                )
        )
        sendEvent(ReservationDetailsEvents.NavigateToCancelledTripsTab)
    }

    /**
     * Notify guest of the included fee before finalizing the cancellation.
     */
    private fun sendCancelFeeEvent(
            cost: CancelOrderCost
    ) {
        TLogger.d(TAG, "Success initiating cancellation with fee...")
        // Notify guest of the included fee before finalizing the cancellation.
        sendEvent(
                ReservationDetailsEvents.NavigateToCancellationFeeDialog(
                        fee = cost.amount.getOrDefault(),
                        currency = cost.currency.orEmpty()
                )
        )
    }

    /**
     * For handling, once the user signed in or joined after showing the Member prompt. Here we will
     * get the active trips and see if the reservation already exists. If exists show the message
     * and navigate the user to Trips. If it doesn't exist then fetch the user info and add try to
     * add the trip to the profile.
     */
    private fun observeSignInOrJoin() {
        if (observeSignInJob?.isActive != true) {
            observeSignInJob = viewModelScope.launch {
                authManager.customerIdFlow.collect {
                    if (it.isNotEmpty()) {
                        showProgressLoader(isVisible = true)
                        //Checking if trip already exists in the profile
                        val trips = tripsRepository.getTrips(
                                status = TripStatus.ACTIVE
                        ).observeTrips()
                                .filterTerminalValues().firstOrNull()?.value()
                        if (trips?.getTripById(tripId) != null) {
                            showProgressLoader(isVisible = false)
                            //Navigating to Trips
                            sendEvent(
                                    ReservationDetailsEvents.NavigateToTrips(
                                            contentResolver.getString(
                                                    R.string.RESERVATION_ATTACH_ALREADY_SAVED
                                            )
                                    )
                            )
                        } else {
                            //Trip doesn't exist, so fetch the user and payment info
                            userRepository.userInfo.observeUser()
                                    .filterTerminalValues().firstOrNull()
                                    ?.let { userInfo ->
                                        userInfoModel = userInfo.value()
                                    }
                            showProgressLoader(isVisible = false)
                        }
                    }
                }
            }
        }
    }

    /**
     * Called when it detects that the user has signed in after being prompted to.
     */
    private fun addTripToProfile() = viewModelScope.launch {
        val rewards = userRepository.rewards.observeUser()
                .filterTerminalValues()
                .first()

        tripsRepository.addOrderToProfile(
            orderIds = OrderIds(
                orderId = tripModel?.orderId.orEmpty(),
                orderTransactionTripId = tripDetailsModel?.orderTransactionTripId()
                    .orEmpty(),
                lineItemId = tripModel?.itemId.orEmpty()
            ),
            rewardsNumber = rewards.value()?.rewardsNumber.orEmpty(),
            firstAndLastName = Pair(
                        userInfoModel?.givenName.orEmpty(),
                        userInfoModel?.lastName.orEmpty()
                ),
            checkInDate = tripModel?.startDate.orEmpty(),
            propertyCode = propertyInfoModel?.propertyCode.orEmpty(),
            reservationAndOrderRevisionNumbers = Pair(
                        tripDetailsModel?.reservationRevisionNumber.getOrDefault(1),
                        tripDetailsModel?.orderRevisionNumber.getOrDefault()
                ),
            uxlMigrationStatus = tripDetailsModel?.uxlMigrationStatus,
            requestedBy = tripDetailsModel?.requestedBy.orEmpty()

        ).run {
            showProgressLoader(isVisible = false)
            if (isError) {
                val supportNumber = TripUtils.getGlobalReservationSupportNumber(
                        configRepository = configRepository,
                        userRepository = userRepository,
                        authManager = authManager,
                        contentResolver = contentResolver
                )
                sendEvent(
                        ReservationDetailsEvents.DisplayErrorMessage(
                                isCancellationMessage = false,
                                phoneNumber = supportNumber
                        )
                )
                //After Sign-In or Join, if  Add Trip to Profile fails,  then we will show the
                // Payment Info with updated details from the profile. So, we need to fetch it from
                // API and update the Payment Info in the UI.
                if (paymentMethodsModel == null) {
                    loadCustomerPaymentMethods()
                }
            } else {
                handleAttachTripToProfileSuccessful()
            }
        }
    }

    /**
     * Attaching the trips to profile is successful. Now force refresh the trips list and show the
     * toast message and navigate to Trips screen.
     */
    private fun handleAttachTripToProfileSuccessful() {
        applicationScope.launch {
            //Force refresh the trips list
            tripsRepository.forceRefreshTripsData(TripStatus.ACTIVE)
            //Force refresh trip details
            tripsRepository.forceRefreshTripDetails(tripId)
        }
        reservationDetailsAnalytics.trackAddToTripsSuccess(
                tripDetailsModel?.isOTA.getOrFalse(),
                tripDetailsModel?.agentId.orEmpty(),
                tripDetailsModel?.creatorId.orEmpty()
        )
        sendEvent(
                ReservationDetailsEvents.NavigateToTrips(
                        contentResolver.getString(R.string.RESERVATION_WAS_ADDED_TO_TRIPS)
                )
        )
    }

    /**
     * Updates trips data after cancelling this trip.
     */
    private fun cancellationDataRefresh() {
        applicationScope.launch {
            /**
             * Refreshing the rewards here since its required to refresh the total points
             * in MyAccount screen, as soon as user cancelled out the current trip from trip section.
             *
             * FYI : This is only will execute when the property being booked by redemption points rather than cash.
             */
            if (tripDetailsModel?.isRedemption.getOrDefault()) {
                userRepository.rewards.forceUpdate()
            }
            // removes this trip from active trips
            tripsRepository.forceRefreshTripsData(TripStatus.ACTIVE)
            // adds this trip to cancelled trips
            tripsRepository.forceRefreshTripsData(TripStatus.CANCELLED)
            // delete trip details
            tripsRepository.deleteTripDetails(tripId)
        }
    }

    private fun loadActiveTrips(confirmationNumber: String) = viewModelScope.launch {
        tripsRepository.getTrips(status = TripStatus.ACTIVE).observeTrips().filterTerminalValues()
                .firstOrNull()?.let { tripModel ->
                    if (tripModel is LoadingState.Success) {
                        val trip = tripModel.value.getTripById(confirmationNumber)
                        isTripInProfile = (trip != null)
                        showTripExistsInProfileMessageIfRequired()
                        //We couldn't find the trip on the profile. It will only enter here when its
                        // coming from the Find Reservation feature.
                        if (trip == null) {
                            loadTripDetailsFromDBCache()
                        } else {
                            this@ReservationDetailsViewModel.tripModel = trip
                            loadTripDetails(confirmationNumber = trip.confirmationNumber)
                            loadPropertyInfo(propertyCode = trip.propertyCode)
                        }
                    } else {
                        sendEvent(
                                ReservationDetailsEvents.DisplayError(
                                        contentResolver.getString(
                                                R.string.API_ERROR_API_IS_DOWN_MESSAGE
                                        )
                                )
                        )
                    }

                }
    }

    /**
     * This is applicable only if it's coming from Find Reservation feature.If trips exist, then we
     * show a toast message to the user that trip is already saved to profile.
     *
     */
    private fun showTripExistsInProfileMessageIfRequired() {
        if (isFromFindReservationFeature && isTripInProfile) {
            sendEvent(
                    ReservationDetailsEvents.DisplayToast(
                            message = contentResolver.getString(
                                    R.string.RESERVATION_ATTACH_ALREADY_SAVED
                            )
                    )
            )
        }
    }

    /**
     * We have cached the Trip details already on the Find Reservation screen. So now we just need
     * to take that info from the database and populate the UI.
     */
    private fun loadTripDetailsFromDBCache() {
        tripModel?.let {
            viewModelScope.launch {
                tripDetailsModel = tripsRepository.getTripDetailsFromDB(it.confirmationNumber)
                loadPropertyInfo(propertyCode = it.propertyCode)
                if (trackPageLoad) {
                    reservationDetailsAnalytics.trackState(
                            isFromFindReservationFeature,
                            tripDetailsModel?.isOTA.getOrFalse(),
                            tripDetailsModel?.agentId.orEmpty(),
                            tripDetailsModel?.creatorId.orEmpty()
                    )
                    trackPageLoad = false
                }
            }
        }
    }

    /**
     * Retrieves the [PropertyInfoModel] for the property of this reservation and also
     * fetches the [PropertyMessagesModel]
     *
     * @param propertyCode the property code of the hotel.
     */
    private fun loadPropertyInfo(
            propertyCode: String
    ) = viewModelScope.launch {
        val propertyTransportJob = async {
            propertyRepository.getTransportation(
                    propertyCode
            ).observeProperty().filterTerminalValues().first()
        }

        val propertyInfoJob = async {
            propertyRepository.getPropertyInformation(
                    propertyCode
            ).observeProperty().filterTerminalValues().first()
        }

        val propertyMessagesJob = async {
            propertyRepository.getMessages(
                    propertyCode
            ).observeProperty().filterTerminalValues().first()
        }

        val propertyPoliciesJob = async {
            propertyRepository.getPolicyInformation(
                    propertyCode
            ).observeProperty().filterTerminalValues().first()
        }

        val propertyHousekeepingJob = async {
            propertyRepository.getHousekeeping(
                    propertyCode
            ).observeProperty().filterTerminalValues().first()
        }

        propertyTransportationModel = propertyTransportJob.await().value()
        propertyInfoModel = propertyInfoJob.await().value()
        propertyMessageModel = propertyMessagesJob.await().value()
        propertyPoliciesModel = propertyPoliciesJob.await().value()
        propertyHousekeepingModel = propertyHousekeepingJob.await().value()

        //Display the error if propertyInfo is null
        if (propertyInfoModel == null) {
            sendEvent(
                    ReservationDetailsEvents.DisplayError(
                            contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
                    )
            )
        }
        getDEMModels()
        updateViewState()
    }

    /**
     * Retrieves the [TripDetailsModel] for the reservation we are trying to check in to.
     *
     * @param confirmationNumber the trip's confirmation number.
     */
    private fun loadTripDetails(confirmationNumber: String) = viewModelScope.launch {
        tripDetailsModelState = tripsRepository.getTripDetails(confirmationNumber)
        tripDetailsModelState?.observeTripDetails(
                forceRefresh = isTripInProfile && isFromFindReservationFeature
        )?.filterTerminalValues()?.collect { tripDetailModel ->
            if (tripDetailModel.isSuccess) {
                tripDetailModel.mapValue { tripDetails ->
                    tripDetailsModel = tripDetails
                    if (trackPageLoad) {
                        reservationDetailsAnalytics.trackState(
                                isFromFindReservationFeature,
                                tripDetails.isOTA,
                                tripDetails.agentId,
                                tripDetails.creatorId
                        )
                        trackPageLoad = false
                    }
                    getDEMModels()
                    updateViewState()

                    //load NUA status for the trip to check allow modifying reservation.
                    if (isTripModifiable(tripDetails) || tripDetails.isTripCancellable(isUserSignedIn())) {
                        getTripNUAStatus()
                    }
                }
            } else {
                sendEvent(
                        ReservationDetailsEvents.DisplayError(
                                contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
                        )
                )
            }
        }
    }

    /**
     * Retrieves the NUA status for the trip.
     */
    private fun getTripNUAStatus() = viewModelScope.launch {
        nuaRepository.getTripNUAStatus(tripId)
                .observeNUAStatus()
                .filterSuccessfulValues()
                .distinctUntilChangedBy { it.status }
                .collect { nuaTripStatus ->
                    nuaTripStatusModel = nuaTripStatus
                    nuaStatus = nuaTripStatus.status
                    updateViewState()
                }
    }

    /**
     * Retrieves [PaymentMethodsModel] then updates UI if other check-in data has been loaded.
     */
    private fun loadCustomerPaymentMethods() = viewModelScope.launch {
        paymentMethodsRepository.customerPaymentMethods.observePaymentMethods()
                .filterTerminalValues()
                .collect {
                    if (it.isSuccess) {
                        paymentMethodsModel = it.value()
                        updateViewState()
                    } else {
                        sendEvent(
                                ReservationDetailsEvents.DisplayError(
                                        contentResolver.getString(
                                                R.string.API_ERROR_API_IS_DOWN_MESSAGE
                                        )
                                )
                        )
                    }
                }
    }

    /**
     * Retrieves [UserInfoModel] then updates UI if other data has been loaded.
     */
    private fun loadUserInfo() {
        viewModelScope.launch {
            userRepository.userInfo.observeUser().filterTerminalValues().firstOrNull()?.let {
                if (it is LoadingState.Success) {
                    userInfoModel = it.value
                    updateViewState()
                } else {
                    sendEvent(
                            ReservationDetailsEvents.DisplayError(
                                    contentResolver.getString(
                                            R.string.API_ERROR_API_IS_DOWN_MESSAGE
                                    )
                            )
                    )
                }
            }
        }
    }

    /**
     * Retrieves [UserRewardsModel] then updates UI if other data has been loaded.
     */
    private fun loadUserRewardsInfo() {
        viewModelScope.launch {
            userRepository.rewards.observeUser().filterTerminalValues().firstOrNull()?.let {
                if (it is LoadingState.Success) {
                    userRewardsModel = it.value
                    getDEMModels()
                } else {
                    sendEvent(
                            ReservationDetailsEvents.DisplayError(
                                    contentResolver.getString(
                                            R.string.API_ERROR_API_IS_DOWN_MESSAGE
                                    )
                            )
                    )
                }
            }
        }
    }

    /**
     * Updates the UI with the provided model data.
     */
    private fun updateViewState() {
        viewModelScope.launch {
            val items = createReservationDetailsList(
                tripDetails = tripDetailsModel,
                propertyInfo = propertyInfoModel,
                trip = tripModel,
                paymentMethods = paymentMethodsModel,
                userInfoModel = userInfoModel
            )
            updateState {
                copy(
                        reservationDetailsItemList = items,
                        primaryButtonText = if (isTripInProfile) R.string.RESERVATION_ATTACH_VIEW_TRIPS_BUTTON else R.string.ATTACH_RESERVATION_CONTINUE_BUTTON_TITLE,
                        primaryButtonVisibility = isFromFindReservationFeature
                )
            }
        }
    }

    /**
     * Retrieves [ConfigModel] then updates UI if other data has been loaded.
     */
    private fun loadConfig() = viewModelScope.launch {
        configRepository.config().collect { config ->
            configModel = config
            updateViewState()
        }
    }

    private fun createReservationDetailsList(
            tripDetails: TripDetailsModel?,
            propertyInfo: PropertyInfoModel?,
            trip: Trip?,
            paymentMethods: PaymentMethodsModel?,
            userInfoModel: UserInfoModel?
    ): List<GenericItem> {
        val items = mutableListOf<GenericItem>()
        items += createHeaderItem(propertyInfo)
        items += createStayInformationItem(tripDetails, trip)
        // SMB MBox tile will be placed after ReservationDetailsStayInformation
        smbReservationMBoxTileItem?.let {
            items += it
        }
        createHotelMessageItem(items)
        tripDetails?.let {
            if (!tripDetails.isRateSuppressed()) {
                createRateDetailsItem(items, tripDetails)
                items += createSummaryOfChargesItem(tripDetails)
            }
        }
        createAdditionalChargesItem(items)
        createPaymentMethodsItem(
                items = items,
                tripDetails = tripDetails,
                paymentMethods = paymentMethods,
                propertyInfo = propertyInfo
        )
        createGuestInfoItem(items, userInfoModel)
        createRestOfReservationDetailsItems(items, tripDetails, propertyInfo, trip)
        return items
    }

    private fun createHeaderItem(propertyInfo: PropertyInfoModel?): GenericItem {
        return if (propertyInfo != null) {
            ReservationDetailsHeaderItem(
                    propertyImageUrl = propertyInfo.getPrimaryImage()?.imageUrl,
                    propertyName = propertyInfo.propertyName,
                    confirmationNumber = tripId
            )
        } else {
            SkeletonLoaderItem(
                    screenLayoutId = R.layout.trips_item_reservation_details_header_skeleton_10
            )
        }
    }

    private fun createStayInformationItem(
            tripDetails: TripDetailsModel?,
            trip: Trip?
    ): GenericItem {
        return if (tripDetails != null && trip != null) {
            ReservationDetailsStayInformationItem(
                    numberOfNights = tripsContentProvider.getStayDateAndNights(
                            startDate = trip.startDate,
                            endDate = trip.endDate,
                            lengthOfStay = tripDetails.lengthOfStay,
                    ),
                    roomDescription = tripDetails.roomDetails.getRoomNameAndDescription(),
                    reservationDetailsNumberOfRoomsText = tripsContentProvider.getReservationDetails(
                            numberOfRooms = tripDetails.numberOfRooms,
                            numberInParty = tripDetails.primaryGuestInfo.numberInParty,
                    ),
                    isModifiable = isTripModifiable(tripDetails),
                    message = getChannelRestrictionMessage(tripDetails),
                    actions = this@ReservationDetailsViewModel
            )
        } else {
            SkeletonLoaderItem(
                    screenLayoutId = R.layout.trips_item_reservation_details_stay_information_skeleton_10
            )
        }
    }

    private fun getChannelRestrictionMessage(
        tripDetails: TripDetailsModel
    ): ReservationDetailsStayInformationItem.Message? = when {
        tripDetails.isWmpReservation() -> ReservationDetailsStayInformationItem.Message(
            headerText = contentResolver.getString(R.string.OTA_RESERVATION_MANAGEMENT_WMP_TITLE),
            bodyText = contentResolver.getString(R.string.OTA_RESERVATION_MANAGEMENT_WMP_MESSAGE),
        )

        tripDetails.isFliggyReservation -> ReservationDetailsStayInformationItem.Message(
            headerText = contentResolver.getString(R.string.OTA_RESERVATION_MANAGEMENT_FLIGGY_TITLE),
            bodyText = contentResolver.getString(R.string.OTA_RESERVATION_MANAGEMENT_FLIGGY_MESSAGE),
        )

        else -> null
    }

    private fun isEligibleToRequestNUA(): Boolean =
            nuaStatus == NUATripStatus.ELIGIBLE &&
                    nuaTripStatusModel?.hideNUAStatus == false &&
                    tripDetailsModel?.isGroupReservation() != true

    private fun createHotelMessageItem(items: MutableList<GenericItem>) {
        propertyMessageModel?.propertyMessages?.let { messages ->
            messages.find {
                it.categories.find { (code) ->
                    MESSAGE_KEY.equals(code, true)
                } != null
            }?.let { (message) ->
                items += ReservationDetailsAdapterItem(
                        tileItemType = ITEM_TYPE_HOTEL_MESSAGES,
                        headerText = contentResolver.getString(R.string.HOTEL_MESSAGES),
                        bodyText = message,
                        showEndIcon = false,
                        actionCallback = this
                )
            }
        }
    }

    private fun createRateDetailsItem(
            items: MutableList<GenericItem>,
            tripDetails: TripDetailsModel?
    ) {
        if (tripDetails != null) {
            if (!tripDetails.isFliggyReservation) {
                items += ReservationDetailsAdapterItem(
                        tileItemType = ITEM_TYPE_RATE_DETAILS,
                        overlineHeaderText = contentResolver.getString(R.string.RATE_TYPE),
                        headerText = tripDetails.productDetails.firstOrNull()?.rateName.orEmpty(),
                        bodyText = tripDetails.productDetails.firstOrNull()?.rateDescription.orEmpty(),
                        showEndIcon = isUserSignedIn(),
                        isClickable = isUserSignedIn(),
                        actionCallback = this
                )
            }
        } else {
            items += SkeletonLoaderItem(
                    screenLayoutId = R.layout.trips_item_reservation_details_rate_details_skeleton_10
            )
        }
    }

    private fun createSummaryOfChargesItem(tripDetails: TripDetailsModel?): GenericItem {
        return if (tripDetails != null) {
            ReservationDetailsSummaryOfChargesItem(
                    summaryOfChargesListItems = buildSummaryOfCharges(tripDetails)
            )
        } else {
            SkeletonLoaderItem(
                    screenLayoutId = R.layout.trips_item_reservation_details_summary_of_charges_skeleton_10
            )
        }
    }

    private fun createAdditionalChargesItem(items: MutableList<GenericItem>) {
        // TODO: Should we display Additional Charges even if transportation additional charges not available
        propertyTransportationModel?.transportationList?.getAdditionalCharges()
                ?.let { additionalCharges ->
                    items += ReservationDetailsAdapterItem(
                            tileItemType = ITEM_TYPE_ADDITIONAL_CHARGES,
                            headerText = contentResolver.getString(
                                    R.string.ADDITIONAL_CHARGES_LABEL
                            ),
                            bodyText = (
                                    additionalCharges +
                                            StringConstants.NEW_LINE_SINGLE +
                                            contentResolver.getString(
                                                    R.string.RESERVATION_REVIEW_ADDITIONAL_FEES_NOTICE
                                            )
                                    ),
                            showEndIcon = false,
                            showPetPolicy = propertyPoliciesModel?.petsAllowed.getOrFalse(),
                            actionCallback = this
                    )
                }
    }

    private fun createPaymentMethodsItem(
            items: MutableList<GenericItem>,
            tripDetails: TripDetailsModel?,
            paymentMethods: PaymentMethodsModel?,
            propertyInfo: PropertyInfoModel?
    ) {
        if (tripDetails != null && propertyInfo != null) {
            val paymentMethod = tripDetails.paymentMethods.firstOrNull()
            val tripCreditCard = paymentMethod?.creditCards?.firstOrNull()
            val userCreditCard = tripCreditCard.findInUserCreditCards(paymentMethods)

            val cardName = if (userCreditCard?.cardNickName?.isNotEmpty() == true) {
                userCreditCard.cardNickName
            } else {
                tripCreditCard?.creditCardTypeDescription.orEmpty()
            }

            if (!tripDetails.isFliggyReservation && !tripDetails.isOTA && tripCreditCard != null) {
                val isPaymentModifiable = TripUtils.isBrandSonder(propertyInfo) ||
                        isTripModifiable(tripDetails)
                items += ReservationDetailsPaymentInfoItem(
                        cardNumber = "•••• ".plus(tripCreditCard.lastFourDigits),
                        cardNickname = cardName,
                        cardType = tripCreditCard.creditCardTypeDescription,
                        creditCardCode = tripCreditCard.creditCardTypeCode,
                        isCoBrand = userCreditCard?.isCoBrand ?: false,
                        isPaymentModifiable = isPaymentModifiable,
                        actions = this
                )
            }
        } else if (isUserSignedIn()) {
            items += SkeletonLoaderItem(
                    screenLayoutId = R.layout.trips_item_reservation_details_payment_info_skeleton_10
            )
        }
    }

    private fun createGuestInfoItem(
            items: MutableList<GenericItem>,
            userInfoModel: UserInfoModel?
    ) {
        if (tripDetailsModel?.isOTA == false) {
            if (userInfoModel != null) {
                //Guest info tile
                items += getGuestInfoTileItem(userInfoModel)
            } else if (isUserSignedIn()) {
                items += SkeletonLoaderItem(
                        screenLayoutId = R.layout.trips_item_reservation_details_guest_info_skeleton_10
                )
            }
        }
    }

    private fun createRestOfReservationDetailsItems(
            items: MutableList<GenericItem>,
            tripDetails: TripDetailsModel?,
            propertyInfo: PropertyInfoModel?,
            trip: Trip?
    ) = if (tripDetails != null && propertyInfo != null && trip != null) {
        if (!tripDetails.isOTA) {
            preferencesAccessibility(tripDetails, trip).let { preferencesAccessibility ->
                if (preferencesAccessibility.isNotEmpty()) {
                    val headerRes = if (propertyInfo.isMaxHotel) {
                        R.string.PROFILE_HEADER_PREFERENCE
                    } else {
                        R.string.RESERVATION_PREFERENCES_AND_ACCESSIBILITY_TITLE_TEXT
                    }

                    items += ReservationDetailsPreferencesAndAccessibilityItem(
                            subHeaderText = contentResolver.getString(
                                    R.string.RESERVATION_PREFERENCES_ACCESSIBILITY_SUB_HEADER
                            ),
                            headerText = contentResolver.getString(headerRes),
                            bodyContents = preferencesAccessibility,
                            actionCallback = this@ReservationDetailsViewModel
                    )
                }
            }
        }
        //Modifying Reservation Info
        if (!tripDetails.isFliggyOrWmpReservation()) {
            items += addModifyReservationItem()
        }
        val dateFormatter = dateResolver.getDateFormatter(R.string.DATE_MONTH_DAY_YEAR_SHORT)
        if (tripDetails.isCancelPolicyEligible()) {
            items += addCancellationPolicyItem(tripDetails, dateFormatter)
        }
        val isCancellable = tripDetails.isTripCancellable(isUserSignedIn())
        if (isCancellable) {
            val marshaCode = propertyInfo.propertyCode
            reservationDetailsTracker.trackMarshaCode(marshaCode)
        }
        items += ReservationDetailsOptionsItem(
                multiRoom = tripDetails.numberOfRooms > 1 && tripDetails.isCancellable,
                actions = this@ReservationDetailsViewModel,
                isModifiable = tripDetails.isTripModifiable(
                        trip.startDate, trip.endDate, dateResolver
                ),
                isCancellable = isCancellable,
                showBookAnotherRoom = !tripDetails.isGroupReservation(),
                showRequestNUA = isEligibleToRequestNUA(),
        )
    } else {
        items += SkeletonLoaderItem(
                screenLayoutId = R.layout.trips_item_reservation_details_cancellation_policy_skeleton_10
        )
        items += SkeletonLoaderItem(
                screenLayoutId = R.layout.trips_item_reservation_details_options_skeleton_10
        )
    }

    /**
     * Adds a modify reservation line item
     */
    private fun addModifyReservationItem(): GenericItem =
            ReservationDetailsAdapterItem(
                    tileItemType = ITEM_TYPE_MODIFYING_YOUR_RESERVATION,
                    headerText = contentResolver.getString(R.string.MODIFY_RESERVATION_LABEL),
                    bodyText = getModifyReservationText(),
                    showEndIcon = false,
                    actionCallback = this
            )

    /**
     * Adds a cancellation policy item
     */
    private fun addCancellationPolicyItem(
            tripDetails: TripDetailsModel,
            dateFormatter: SimpleDateFormat
    ): GenericItem =
            ReservationDetailsAdapterItem(
                    tileItemType = ITEM_TYPE_CANCELLATION_POLICY,
                    headerText = contentResolver.getString(R.string.CANCEL_RESERVATION_LABEL),
                    bodyText = tripDetails.productDetails.firstOrNull()?.productTerms.let {
                        it?.buildCancellationPolicy(dateFormatter).orEmpty()
                    },
                    showEndIcon = false,
                    actionCallback = this
            )

    /**
     * returns the Guest Info tile item.
     */
    private fun getGuestInfoTileItem(userInfoModel: UserInfoModel?): ReservationDetailsAdapterItem {
        val primaryGuestInfo = tripDetailsModel?.primaryGuestInfo
        val bodyText = if (!primaryGuestInfo?.countryCode.isNullOrBlank() &&
            primaryGuestInfo?.addressTypeCode.equals(HOME_ADDRESS_TYPE_CODE)
        ) {
            val anyEmptyFieldsOnPrimaryGuestInfo = anyAreEmpty(
                    primaryGuestInfo?.firstName,
                    primaryGuestInfo?.lastName,
                    primaryGuestInfo?.emailAddress
            )

            if (anyEmptyFieldsOnPrimaryGuestInfo) {
                null
            } else {
                val guestInfoModel = GuestInfo(
                        primaryGuestInfo?.firstName,
                        primaryGuestInfo?.lastName,
                        primaryGuestInfo?.addressLine1,
                        primaryGuestInfo?.addressLine2,
                        primaryGuestInfo?.city,
                        primaryGuestInfo?.stateProvince,
                        primaryGuestInfo?.postalCode,
                        primaryGuestInfo?.countryCode,
                        primaryGuestInfo?.emailAddress
                )

                GuestInfoUtils.formatGuestInfo(guestInfoModel)
            }
        } else {
            val anyEmptyFieldsOnUserInfoModel = anyAreEmpty(
                    userInfoModel?.givenName,
                    userInfoModel?.lastName,
                    userInfoModel?.emails?.firstOrNull()?.emailAddress
            )

            if (anyEmptyFieldsOnUserInfoModel) {
                null
            } else {
                val address = this.userInfoModel?.getHomeAddress()
                val guestInfoModel = GuestInfo(
                        userInfoModel?.givenName,
                        userInfoModel?.lastName,
                        address?.addressLine1,
                        address?.addressLine2,
                        address?.city,
                        address?.state,
                        address?.postalCode,
                        address?.countryCode,
                        userInfoModel?.emails?.firstOrNull()?.emailAddress
                )

                GuestInfoUtils.formatGuestInfo(guestInfoModel)
            }
        }.orEmpty()

        return ReservationDetailsAdapterItem(
                tileItemType = ITEM_TYPE_GUEST_INFORMATION,
                headerText = contentResolver.getString(R.string.GUEST_INFORMATION_LABEL),
                bodyText = bodyText,
                showEndIcon = false,
                actionCallback = this
        )
    }

    /**
     * Trip should not be modifiable when user is navigated from Find Reservation
     * We show Modify option for Vistana Reservations by default and open the dialer on click.
     */
    private fun isTripModifiable(tripDetails: TripDetailsModel) = !isFromFindReservationFeature &&
            tripDetails.isTripModifiable(
                tripModel?.startDate.orEmpty(), tripModel?.endDate.orEmpty(), dateResolver
            )

    private fun buildSummaryOfCharges(tripDetails: TripDetailsModel): List<GenericItem> {
        val chargesList = mutableListOf<GenericItem>()
        tripDetails.productDetails.forEach { productDetails ->
            chargesList += productDetails.rateSegment.getNightlyBreakdownText(
                    decimalFormatter,
                    decimalFormatterBigNumber,
                    dateResolver,
                    segmentDateFormatter,
                    contentResolver,
                    productDetails.rateSegment.rateProductAmount
            )
        }
        tripDetails.fees?.let { ratePriceList ->
            ratePriceList.forEach { fees ->
                chargesList += RateSplitTileItem(
                        fees.description.orEmpty(),
                        fees.getMultiRoomFormattedDisplay(
                                decimalFormatter, numberOfRooms = tripDetails.numberOfRooms
                        )
                )
            }
        }
        val totalTaxes = tripDetails.totalTaxes
        chargesList += if (totalTaxes != null && totalTaxes.originValue > 0) {
            RateSplitTileItem(
                    contentResolver.getString(R.string.RESERVATION_REVIEW_TAXES_AND_FEES),
                    totalTaxes.getMultiRoomFormattedDisplay(
                            decimalFormatter, numberOfRooms = tripDetails.numberOfRooms
                    )
            )
        } else {
            RateSplitTileItem(
                    contentResolver.getString(R.string.RESERVATION_REVIEW_TAXES_AND_FEES),
                    contentResolver.getString(R.string.SUMMARY_OF_CHARGES_TAX_INCLUDED)
            )
        }
        var totalStayDivider = false
        if (tripDetails.numberOfRooms > 1 && tripDetails.grandTotal != null) {
            val formattedPricePerRoom =
                    getPricePerRoomText(
                            tripDetails.numberOfRooms,
                            tripDetails.grandTotal,
                            tripDetails.pointsGrandTotal
                    )
            chargesList += RateSplitTileItem(
                    label = contentResolver.getString(
                            R.string.SUMMARY_CHARGES_PRICE_PER_ROOM, tripDetails.numberOfRooms
                    ),
                    rate = formattedPricePerRoom,
                    isDividerVisible = true,
                    textStyleRes = R.style.Text_Label_XSmall_Alternate
            )
            totalStayDivider = true
        }
        tripDetails.grandTotal?.let { total ->
            // grand total row
            chargesList += getGrandTotalRow(tripDetails, totalStayDivider, total)
        }
        return chargesList
    }

    private fun getGrandTotalRow(
            tripDetails: TripDetailsModel,
            totalStayDivider: Boolean,
            grandTotal: RatePrice
    ): GenericItem {
        val rateSegments = mutableListOf<RateSegment>()
        tripDetails.productDetails.forEach { productDetails ->
            rateSegments += productDetails.rateSegment
        }
        val displayText = reservationUtils.getGrandTotalText(
                grandTotal,
                tripDetails.pointsGrandTotal,
                tripDetails.isRedemption
        )
        val originalPrice = rateSegments.getOriginalPointsPriceAmount(
            pointsFormatter = decimalFormatterBigNumber,
            contentResolver = contentResolver,
            grandTotalPointsRate = tripDetails.pointsGrandTotal,
            numberOfRooms = tripDetails.numberOfRooms,
            fnaAppliedToNights = rateSegments.filter { it.isFreeNight }
                .map { it.startDate }
        )
        return BookingTotalPriceTileItem(
                description = contentResolver.getString(
                        R.string.TOTAL_BEFORE_STATEMENT_CREDIT_LABEL
                ),
                pointsBeforeDiscount = originalPrice,
                pointsBeforeDiscountContentDescription = originalPrice?.let {
                    contentResolver.getString(R.string.SUMMARY_CHARGES_ORIGINAL_PRICE_ALT_TEXT, it)
                },
                amount = displayText,
                isDividerVisible = !totalStayDivider
        )
    }

    /**
     * Utility function to take the grand total and average it out per room.
     */
    private fun Int.getAveragePerRoom(numberOfRooms: Int): Int = this / numberOfRooms

    /**
     * Get total per room text for the summary of charges section in the hotel currency.
     * Trip insurance is NOT included in this.
     *
     * @param numberOfRooms number of rooms of the reservation
     * @param totalAmount cash grand-total of the reservation
     * @param pointsPrice points-per-quantity (points grand total) of the reservation
     * @return total string value
     */
    private fun getPricePerRoomText(
            numberOfRooms: Int,
            totalAmount: RatePrice,
            pointsPrice: RatePointsPrice?
    ): String {
        val pointsPerRoom = pointsPrice?.points?.getAveragePerRoom(numberOfRooms)
        val pointsSuffix = contentResolver.getString(R.string.RATE_TYPE_POINTS_DESCRIPTION_TITLE)
        val pointsString = pointsPerRoom?.getFormattedPointsDisplay(
                decimalFormatterBigNumber,
                pointsSuffix
        )

        val amountString = totalAmount.getMultiRoomFormattedDisplay(
                currencyFormatter = decimalFormatter,
                numberOfRooms = numberOfRooms
        )

        val onlyPoints = pointsPerRoom != null && totalAmount.originValue <= 0
        val onlyCash = pointsPerRoom == null && totalAmount.originValue > 0
        return when {
            onlyPoints -> pointsString.orEmpty()
            onlyCash -> amountString
            else -> "$pointsString\n+$amountString"
        }
    }

    /**
     * This function returns Accessibility and Room preferences that user has selected for a particular
     * Reservation
     *
     * @param tripDetails - TripDetailsModel to determine each room preferences
     *
     */
    private fun preferencesAccessibility(
            tripDetails: TripDetailsModel,
            trip: Trip
    ): List<GenericItem> {
        val content = mutableListOf<GenericItem>()
        val tripAddons = tripDetails.roomDetails.roomAddOns
        val tripHousekeeping = propertyHousekeepingModel?.getHousekeepingType()
        val roomAddons = housekeepingUtils.adjustHousekeepingAddOnsForDisplay(
                tripAddons,
                tripHousekeeping,
                tripDetails.numberOfRooms,
                trip.startDate,
                trip.endDate
        )
        if (tripDetails.numberOfRooms == 1) {
            //Single Room
            roomAddons.sortedBy { !it.isGuaranteed }.forEach {
                content += ReservationDetailsRoomPreferenceTileItem(
                        text = it.description,
                        subheading = if (it.isGuaranteed) {
                            contentResolver.getString(R.string.RESERVATION_REVIEW_GUARANTEED_TEXT)
                        } else {
                            contentResolver.getString(
                                    R.string.RESERVATION_REVIEW_NOT_GUARANTEED_PREFERENCES
                            )
                        }
                )
            }
        } else {
            //All rooms as the same preferences
            if (roomAddons.distinctBy { it.id }.size ==
                roomAddons.filter {
                    it.applyToAllRooms
                }.size
            ) {
                content += ReservationDetailsRoomPreferenceSubHeaderTileItem(
                        text = contentResolver.getString(R.string.PREFERENCES_ALL_ROOMS_TITLE)
                )
                roomAddons.filter { it.applyToAllRooms }.sortedBy { !it.isGuaranteed }.forEach {
                    content += ReservationDetailsRoomPreferenceTileItem(
                            text = it.description,
                            subheading = if (it.isGuaranteed) {
                                contentResolver.getString(
                                        R.string.RESERVATION_REVIEW_GUARANTEED_TEXT
                                )
                            } else {
                                contentResolver.getString(
                                        R.string.RESERVATION_REVIEW_NOT_GUARANTEED_PREFERENCES
                                )
                            }
                    )
                }
            } else {
                var room = ""
                roomAddons.sortedWith(compareBy({ it.ordinal }, { !it.isGuaranteed })).forEach {
                    if (!it.ordinal.isNullOrEmpty() && room != it.ordinal) {
                        room = it.ordinal
                        content += ReservationDetailsRoomPreferenceSubHeaderTileItem(
                                text = "${
                                    contentResolver.getString(
                                            R.string.MOBILE_KEY_ROOM
                                    )
                                } $room"
                        )
                    }
                    content += ReservationDetailsRoomPreferenceTileItem(
                            text = it.description,
                            subheading = if (it.isGuaranteed) {
                                contentResolver.getString(
                                        R.string.RESERVATION_REVIEW_GUARANTEED_TEXT
                                )
                            } else {
                                contentResolver.getString(
                                        R.string.RESERVATION_REVIEW_NOT_GUARANTEED_PREFERENCES
                                )
                            }
                    )
                }
            }
        }
        return content
    }

    /**
     * Displays cancellation error message with action to call property.
     */
    private fun displayCancellationError() {
        trackReservationCancellation(isSuccess = false)
        val phoneNumber = propertyInfoModel?.let { propertyInfo ->
            getFormattedNumber(
                    propertyInfo.phones.firstOrNull(),
                    propertyInfo.countryCode
            ).orEmpty()
        }
        sendEvent(
                ReservationDetailsEvents.DisplayErrorMessage(
                        isCancellationMessage = true,
                        phoneNumber = phoneNumber.orEmpty()
                )
        )
    }

    /**
     * Returns the text displayed for Modify Reservation Section
     */
    private fun getModifyReservationText(): String {
        return if (tripDetailsModel?.isOTA == true) {
            contentResolver.getString(R.string.MODIFY_OTA_RESERVATION_TEXT)
        } else {
            contentResolver.getString(R.string.MODIFY_RESERVATION_TEXT)
        }
    }

    private fun trackReservationCancellation(isSuccess: Boolean) {
        val trip = tripModel ?: return
        val tripDetails = tripDetailsModel ?: return
        reservationDetailsTracker.trackReservationCancellation(
                trip = trip,
                tripDetails = tripDetails,
                propertyInfo = propertyInfoModel,
                isSuccess = isSuccess,
        )
    }

    /**
     * Handles Modify Reservation based on different types of reservation
     */
    private fun handleModifyReservation() {
        when {
            tripDetailsModel?.isRedemption.getOrFalse() -> {
                configModel?.findReservationUrl(contentResolver)?.let { url ->
                    sendEvent(ReservationDetailsEvents.NavigateToWeb(url))
                }
            }

            tripDetailsModel?.isVistana.getOrFalse() ->
                sendEvent(
                        ReservationDetailsEvents.NavigateToPhoneCall(
                                configModel
                                        ?.getGenericMobileNativeAppPhoneNumbers(
                                                key = ConfigModelKeys.KEY_VISTANA_DIRECT_NUMBER,
                                                contentResolver = contentResolver
                                        ).orEmpty()
                        )
                )

            tripDetailsModel?.isGroupReservation() == true -> sendEvent(
                ReservationDetailsEvents.NavigateToModifyOrCancelGroupBookingDialog(
                    title = R.string.MODIFY_RESERVATION_ALERT_TITLE,
                    body = R.string.CONTACT_PROPERTY_TO_MODIFY_RESERVATION,
                    propertyInfoModel?.phones?.first().orEmpty()
                )
            )
            else ->
                sendEvent(
                        ReservationDetailsEvents.NavigateToModifyBookingDialog(tripId)
                )
        }
    }

    /**
     * Toggles the visibility of the fullscreen progress loader.
     *
     * @param isVisible whether the progress loader should be visible.
     */
    private fun showProgressLoader(isVisible: Boolean) {
        sendEvent(ReservationDetailsEvents.DisplayFullScreenProgressLoader(isVisible = isVisible))
    }

    private fun isUserSignedIn() = authManager.customerIdOrEmpty.isNotEmpty()

    private fun anyAreEmpty(
            firstName: String?,
            lastName: String?,
            emailAddress: String?
    ) = areAnyEmpty(
            firstName,
            lastName,
            emailAddress
    )

    private fun getDEMModels() = viewModelScope.launch {
        tripModel ?: return@launch
        tripDetailsModel ?: return@launch
        propertyInfoModel ?: return@launch
        userRewardsModel ?: return@launch
        if (tripDetailsModel?.isSMBReservation() == true) {
            val daysSinceJoining = userRewardsModel?.daysSinceJoining(dateResolver).getOrDefault()
            val demParam = DEMParameter.Builder()
                    .setMbox(TargetMbox.Trips.RESERVATION_DETAILS_SMB_RESERVATION)
                    .addTargetParams(
                            daysSinceJoining = daysSinceJoining,
                            userRewards = userRewardsModel,
                            promotionId = null
                    )
                    .addTripParams(
                        userRewardsModel = userRewardsModel,
                        propertyInfoModel = propertyInfoModel,
                        tripDetailsModel = tripDetailsModel,
                        trip = tripModel,
                        dateResolver = dateResolver
                    )
                    .build()
            //Do not cache and always refresh due to parameters being passed for each trip
            demRepository.fetchDynamicContent(targetKey = demParam, { true }, { true })
                    .filterTerminalValues().first().value()?.let {
                        buildSMBContentTile(it)
                    }
        }

    }

    /**
     * Build brand content for SMB Booking
     */
    private fun buildSMBContentTile(demModels: List<DEMModel>) {
        demModels.firstOrNull { demModel ->
            demModel.adobeTargetKey == TargetMbox.Trips.RESERVATION_DETAILS_SMB_RESERVATION.mbox
        }?.demContentList?.firstOrNull()?.let { demContent ->
            smbReservationMBoxTileItem = demContent.toBrandContentTileItem(
                    analytics = reservationDetailsAnalytics,
                    isSMB = true,
                    marginTop = SMB_MBOX_TOP_BOTTOM_MARGIN.px(),
                    marginBottom = SMB_MBOX_TOP_BOTTOM_MARGIN.px()
            ) { demTile ->
                viewModelScope.launch {
                    demTile.destinationUrl?.let { url ->
                        sendEvent(ReservationDetailsEvents.NavigateToWeb(url))
                    }
                }
            }
            updateViewState()
        }
    }
}
