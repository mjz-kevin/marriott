package com.marriott.mrt.v10.features.trips.sub_features.reservation_details.view_model

import androidx.annotation.StringRes
import androidx.lifecycle.viewModelScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.mapValue
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.isGreaterThan
import com.marriott.mrt.core.extensions.joinWithNewLines
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.ReservationDetailsScreen
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.persistence.models.booking.cancel.CancelOrderCost
import com.marriott.mrt.v10.core.persistence.models.booking.cancel.DTTCancelTripParams
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppPhoneNumbers
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.join.PrefillJoinUserInfo
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatusModel
import com.marriott.mrt.v10.core.persistence.models.payment.PaymentMethodsModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsPrimaryGuestInfo
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.persistence.models.upsell.RoomUpgradeModel
import com.marriott.mrt.v10.core.persistence.models.upsell.RoomUpgradeOptionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.daysSinceJoining
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.booking.cancel.CancelRepository
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMContentRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.NUARepository
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.observeNUAStatus
import com.marriott.mrt.v10.core.repositories.paymentmethods.PaymentMethodsRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.observePaymentMethods
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.OrderIds
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.repositories.upsell.RoomUpgradeRepository
import com.marriott.mrt.v10.core.repositories.upsell.observeRoomUpgradeOptions
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.repositories.user.observeUserPromotion
import com.marriott.mrt.v10.core.util.DTTUtils
import com.marriott.mrt.v10.core.util.DeviceUtils.px
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.adapter_model.BookingTotalPriceTileItem
import com.marriott.mrt.v10.features.booking.common.ReservationUtils
import com.marriott.mrt.v10.features.booking.common.getFormattedNumber
import com.marriott.mrt.v10.features.booking.sub_features.housekeeping.HousekeepingUtils
import com.marriott.mrt.v10.features.trips.common.BrandContentTileItem
import com.marriott.mrt.v10.features.trips.common.extensions.addTripParams
import com.marriott.mrt.v10.features.trips.common.extensions.isCancelPolicyEligible
import com.marriott.mrt.v10.features.trips.common.extensions.isGroupReservation
import com.marriott.mrt.v10.features.trips.common.extensions.isRateSuppressed
import com.marriott.mrt.v10.features.trips.common.extensions.isSMBReservation
import com.marriott.mrt.v10.features.trips.common.extensions.isStayCustomizable
import com.marriott.mrt.v10.features.trips.common.extensions.isTripCancellable
import com.marriott.mrt.v10.features.trips.common.extensions.isTripModifiable
import com.marriott.mrt.v10.features.trips.common.extensions.isWmpReservation
import com.marriott.mrt.v10.features.trips.common.extensions.orderTransactionTripId
import com.marriott.mrt.v10.features.trips.common.toBrandContentTileItem
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.features.trips.common.util.TripUtils.findInUserCreditCards
import com.marriott.mrt.v10.features.trips.common.util.TripUtils.findReservationUrl
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.adapter_model.ReservationDetailsBasicInfoItem
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.adapter_model.ReservationDetailsChannelRestrictionItem
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.adapter_model.ReservationDetailsLinksItemTypes
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.adapter_model.ReservationDetailsModifyCancelActions
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.adapter_model.ReservationDetailsModifyCancelSectionItem
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.adapter_model.ReservationDetailsPaymentInformationListActions
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.adapter_model.ReservationDetailsPaymentInformationListItem
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.adapter_model.ReservationDetailsRoomDetailsActions
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.adapter_model.ReservationDetailsRoomDetailsItem
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.adapter_model.RoomDetailsListLinkItem
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.adapter_model.RoomUpgradeLinksAction
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.view_model.ResDetailsEvents.ResDetailsNavEvents
import com.marriott.mrt.v10.model.property.MESSAGE_KEY
import com.marriott.mrt.v10.model.property.PropertyHousekeepingModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyMediaModel
import com.marriott.mrt.v10.model.property.PropertyMessagesModel
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel
import com.marriott.mrt.v10.model.property.PropertyTransportationModel
import com.marriott.mrt.v10.model.property.getAdditionalCharges
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileComposeItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandMarketingTileActions
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandMarketingTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.toRoomPhotoGalleryComposeItem
import com.marriott.mrt.v10.ui.common.views.MListExpandableView
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import javax.inject.Inject

/**
 * Reservation Details ViewModel
 */
@HiltViewModel
class ReservationDetailsViewModel @Inject constructor(
        private val applicationScope: CoroutineScope,
        private val nuaRepository: NUARepository,
        private val userRepository: UserRepository,
        private val tripsRepository: TripsRepository,
        private val configRepository: ConfigRepository,
        private val demRepository: DEMContentRepository,
        private val bookingRepository: BookingRepository,
        private val coBrandRepository: CoBrandRepository,
        private val propertyRepository: PropertyRepository,
        private val roomUpgradeRepository: RoomUpgradeRepository,
        private val featureFlagRepository: FeatureFlagRepository,
        private val paymentMethodsRepository: PaymentMethodsRepository,
        private val reservationUtils: ReservationUtils,
        private val authManager: AuthManager,
        private val dateResolver: MRTDateResolver,
        private val contentResolver: MRTContentResolver,
        private val tripsContentProvider: TripsContentProvider,
        private val reservationDetailsAnalytics: ReservationDetailsAnalytics,
        private val reservationDetailsTracker: ReservationDetailsTracker,
        private val cancelRepository: CancelRepository
) : MarriottBaseViewModel<ReservationDetailsState, ResDetailsEvents>(
        reservationDetailsAnalytics
),
    RoomUpgradeLinksAction,
    ReservationDetailsRoomDetailsActions,
    ReservationDetailsModifyCancelActions,
    ReservationDetailsPaymentInformationListActions,
    CoBrandMarketingTileActions {

    companion object {
        private const val SMB_MBOX_SECTION_MATCHER = 101
        private const val ROOM_ORDER_ONE = "1"

        //TODO Remove this once we remove legacy RD VM and set this in XML directly.
        const val SMB_MBOX_TOP_BOTTOM_MARGIN = 32
    }

    private var isTripInProfile: Boolean = false
    private var isLoadDataError: Boolean = false
    private var isFromFindReservationFeature: Boolean = false
    private var isRoomUpgradeVisible: Boolean = false
    private var isRoomUpgradeLoaded: Boolean = true
    private var isRoomUpgradeEnabled =
            FeatureFlagEntry.MRT_TRIPS_ROOM_UPGRADE_FEATURE.defaultValueAsBoolean
    private var isCustomizeYourStayEnabled =
            FeatureFlagEntry.MRT_TRIPS_CUSTOMIZE_YOUR_STAY.defaultValueAsBoolean

    private var observeSignInJob: Job? = null

    private var tripDetailsModelState: MRTCustomerModelState<TripDetailsModel>? = null
    private var roomUpgradeModelState: MRTModelState<RoomUpgradeOptionsModel>? = null

    private var tripId: String = ""

    private var resDetailsTiles = ReservationDetailsTilesState()

    private var tripModel: Trip? = null
    private var tripDetailsModel: TripDetailsModel? = null
    private var nuaTripStatusModel: NUATripStatusModel? = null
    private var nuaStatus: NUATripStatus = NUATripStatus.NO_NUA
    private var paymentMethodsModel: PaymentMethodsModel? = null
    private var propertyInfoModel: PropertyInfoModel? = null
    private var propertyMediaModel: PropertyMediaModel? = null
    private var propertyMessageModel: PropertyMessagesModel? = null
    private var propertyPolicyInfoModel: PropertyPoliciesModel? = null
    private var propertyHousekeepingModel: PropertyHousekeepingModel? = null
    private var propertyTransportationModel: PropertyTransportationModel? = null

    private val userInfoDeferred: Deferred<UserInfoModel?> =
            viewModelScope.async(start = CoroutineStart.LAZY) {
                userRepository.userInfo.observeUser()
                        .addTransactionTimerProperty(
                                ReservationDetailsScreen.TRANSACTION,
                                ReservationDetailsScreen.PROPERTY_TIMER_USER_INFO_DATA
                        )
                        .filterTerminalValues().firstOrNull()?.value()
            }
    private val configDeferred: Deferred<ConfigModel> =
            viewModelScope.async(start = CoroutineStart.LAZY) {
                configRepository.config().first()
            }

    private val housekeepingUtils by lazy {
        HousekeepingUtils(propertyRepository, contentResolver)
    }
    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }

    override fun buildInitialState(): ReservationDetailsState = ReservationDetailsState(
            detailsList = listOf(
                    SkeletonLoaderItem(
                            screenLayoutId = R.layout.trips_item_reservation_detail_skeleton_view_10
                    )
            )
    )

    fun onGalleryImageClicked(item: RoomGalleryTileComposeItem) {
        reservationDetailsAnalytics.trackResDetailsSectionClick(
                ReservationDetailsAnalytics.RES_DETAILS_GALLERY_IMAGE
        )
        sendEvent(
                ResDetailsNavEvents.NavigateToPhotoFragment(
                        roomType = item.roomType.orEmpty(),
                        imageUrl = item.imageURL,
                        propertyCode = propertyInfoModel?.propertyCode.orEmpty(),
                        propertyName = propertyInfoModel?.propertyName
                )
        )
    }

    override fun onRoomDetailsClicked(confirmationNumber: String) {
        reservationDetailsAnalytics.trackResDetailsSectionClick(
                ReservationDetailsAnalytics.RES_DETAILS_ROOM_DETAILS
        )
        sendEvent(
                ResDetailsNavEvents.NavigateToRoomDetails(
                        tripId = confirmationNumber
                )
        )
    }

    override fun onSummaryOfChargesClicked() {
        reservationDetailsAnalytics.trackPaymentInfoLinkClick(
                ReservationDetailsAnalytics.PAYMENT_INFO_SUMMARY_OF_CHARGES
        )
        sendEvent(
                ResDetailsEvents.DisplaySummaryOfChargesMessageDialog(
                        tripId = tripId
                )
        )
    }

    override fun onPaymentInfoClicked() {
        reservationDetailsAnalytics.trackPaymentInfoLinkClick(
                ReservationDetailsAnalytics.PAYMENT_INFO_PAYMENT_METHOD
        )
        sendEvent(ResDetailsNavEvents.NavigateToModifyPayment(tripId))
    }

    override fun onModifyCancelSectionItemClicked(itemType: ReservationDetailsLinksItemTypes) {
        when (itemType) {
            ReservationDetailsLinksItemTypes.BOOK_ANOTHER_ROOM -> {
                reservationDetailsAnalytics.trackCancelModifyLinkClick(
                        ReservationDetailsAnalytics.BOOK_ANOTHER_ROOM
                )
                handleBookAnotherClicked()
            }
            ReservationDetailsLinksItemTypes.MODIFY_RESERVATION -> {
                reservationDetailsAnalytics.trackCancelModifyLinkClick(
                        ReservationDetailsAnalytics.MODIFY_RESERVATION
                )
                onModifyTripClicked()
            }
            ReservationDetailsLinksItemTypes.CANCEL_RESERVATION -> {
                reservationDetailsAnalytics.trackCancelModifyLinkClick(
                        ReservationDetailsAnalytics.CANCEL_RESERVATION
                )
                handleCancelTripClicked()
            }
        }
    }

    override fun onRequestNUALinkClicked() {
        reservationDetailsAnalytics.trackRequestNUALinkClick()
        sendEvent(
                ResDetailsNavEvents.NavigateToNUARequest(tripId)
        )
    }

    override fun onRoomUpgradeLinkClicked() {
        reservationDetailsAnalytics.trackRoomUpgradeLinkClick()
        sendEvent(
                ResDetailsNavEvents.NavigateToRoomUpgrade(
                        tripId = tripId,
                        propertyCode = propertyInfoModel?.propertyCode.orEmpty()
                )
        )
    }

    override fun onCustomizeYourStayClicked() {
        reservationDetailsAnalytics.trackCustomizeYourStayLinkClick()
        sendEvent(
                ResDetailsNavEvents.NavigateToCustomizeYourStay(
                        tripId = tripId,
                        brandCode = propertyInfoModel?.brandCode.orEmpty(),
                        propertyCode = propertyInfoModel?.propertyCode.orEmpty()
                )
        )
    }

    /**
     * Callback when guest clicks on CoBrand marketing item
     */
    override fun onMarketingItemClicked(destinationUrl: String) {
        sendEvent(
                ResDetailsNavEvents.NavigateToCoBrandWebView(
                        destinationUrl
                )
        )
    }

    /**
     * Starts the initial loading of this page.
     *
     * @param confirmationNumber the confirmation number of the trip.
     * @param orderId the order id of the trip (DTT)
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
        if (tripId == confirmationNumber) return
        CrashReporter.startTransaction(ReservationDetailsScreen.TRANSACTION)
        tripId = confirmationNumber
        resDetailsTiles = ReservationDetailsTilesState()
        //If the start date is not null, then its coming from FindReservationFeature
        isFromFindReservationFeature = !startDate.isNullOrEmpty()
        reservationDetailsAnalytics.setIsFromFindReservation(isFromFindReservationFeature)
        if (isFromFindReservationFeature) {
            tripModel = Trip(
                    orderId = orderId.orEmpty(),
                    confirmationNumber = confirmationNumber,
                    startDate = startDate.orEmpty(),
                    endDate = endDate.orEmpty(),
                    itemId = itemId.orEmpty(),
                    propertyCode = propertyCode.orEmpty()
            )
        }

        viewModelScope.launch {
            if (isUserSignedIn()) {
                loadFeatureFlags()
                loadActiveTrips(confirmationNumber)
                loadCustomerPaymentMethods()
            } else {
                loadTripDetailsFromDBCache()
            }
        }
    }

    /**
     * Callback when guest confirms they wish to cancel their reservation.
     *
     * This is the first dialog we display when user initiates cancellation.
     */
    fun onCancelReservationConfirmed() = viewModelScope.launch {
        CrashReporter.startTransaction(ReservationDetailsScreen.TRANSACTION_CANCEL_FLOW)
        showProgressLoader(isVisible = true)
        val getCancelTripInfo = cancelTrip()
        val cancellationCost = getCancelTripInfo.first
        val hasError = getCancelTripInfo.second
        showProgressLoader(isVisible = false)
        when {
            cancellationCost != null && cancellationCost.hasFee() -> sendCancelFeeEvent(
                    cancellationCost
            )
            hasError -> displayCancellationError()
            else -> cancellationSuccessFlow()
        }
    }

    /**
     * Callback when guest confirms they wish to cancel their reservation with fee charge.
     *
     * This dialog is only displayed when a fee is included with the cancellation.
     */
    fun onCancellationFeeConfirmed() = viewModelScope.launch {
        showProgressLoader(isVisible = true)
        val result = confirmCancelTripLoadingState()
        showProgressLoader(isVisible = false)

        if (result.isSuccess) {
            // Force refresh trips before navigating to cancelled trips.
            cancellationSuccessFlow()
        } else {
            displayCancellationError()
        }
    }

    fun onBackClicked() = sendEvent(ResDetailsEvents.NavigateBackEvent)

    fun addOrViewTripsClicked() {
        if (isTripInProfile) {
            sendEvent(ResDetailsNavEvents.NavigateToCurrentTripsTab())
        } else {
            reservationDetailsAnalytics.trackAddToTripsClick()
            if (isUserSignedIn()) {
                showProgressLoader(isVisible = true)
                addTripToProfile()
            } else {
                sendEvent(
                        ResDetailsNavEvents.NavigateToMemberPrompt(
                                tripDetailsModel?.primaryGuestInfo?.toPrefillJoinUserInfo()
                        )
                )
                observeSignInOrJoin()
            }
        }
    }

    fun onConfirmModifyTrip() {
        val tripDetails = tripDetailsModel ?: return
        val event = if (tripDetails.isGroupReservation()) {
            ResDetailsNavEvents.NavigateToDialer(propertyInfoModel?.phones?.first().orEmpty())
        } else {
            ResDetailsNavEvents.NavigateToModifyBooking(tripId)
        }
        sendEvent(event)
    }

    private suspend fun loadFeatureFlags() {
        isRoomUpgradeEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_TRIPS_ROOM_UPGRADE_FEATURE
        )
        isCustomizeYourStayEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_TRIPS_CUSTOMIZE_YOUR_STAY
        )
    }

    /**
     * Method used to call cancelTripRequest to start cancellation flow
     * params.confirmationNumber
     *
     * added [migratedTripIdByTripId] so that we can get the migrated conformation number for cancel
     * if MRB this will be used to also get the migrated confirmation number for additional rooms
     */
    private suspend fun cancelTrip() = cancelRepository.cancelTripRequest(
        params = DTTCancelTripParams(
            confirmationNumber = tripId,
            migratedTripIdByTripId = tripDetailsModel?.migratedTripIdByTripId.orEmpty(),
            checkInDate = tripModel?.startDate.orEmpty(),
            itemId = tripModel?.itemId.orEmpty(),
            firstName = tripDetailsModel?.primaryGuestInfo?.firstName.orEmpty(),
            lastName = tripDetailsModel?.primaryGuestInfo?.lastName.orEmpty(),
            emailAddress = userInfoDeferred.await()?.emails?.firstOrNull()?.emailAddress.orEmpty(),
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
     *
     * added [migratedTripIdByTripId] so that we can get the migrated conformation number for cancel
     * if MRB this will be used to also get the migrated confirmation number for additional rooms
     */
    private suspend fun confirmCancelTripLoadingState() = cancelRepository.confirmCancelTripRequest(
        params = DTTCancelTripParams(
            confirmationNumber = tripId,
            migratedTripIdByTripId = tripDetailsModel?.migratedTripIdByTripId.orEmpty(),
            checkInDate = tripModel?.startDate.orEmpty(),
            itemId = tripModel?.itemId.orEmpty(),
            firstName = tripDetailsModel?.primaryGuestInfo?.firstName.orEmpty(),
            lastName = tripDetailsModel?.primaryGuestInfo?.lastName.orEmpty(),
            emailAddress = userInfoDeferred.await()?.emails?.firstOrNull()?.emailAddress.orEmpty(),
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
     * Notify guest of the included fee before finalizing the cancellation.
     */
    private fun sendCancelFeeEvent(cost: CancelOrderCost) = sendEvent(
        ResDetailsNavEvents.NavigateToCancellationFeeDialog(
            fee = cost.amount.getOrDefault(),
            currency = cost.currency.orEmpty()
        )
    )

    /**
     * Cancellation success flow
     *
     * When there is no fee included with the cancellation, the api will automatically cancel the reservation.
     * Force refresh trips before navigating to cancelled trips.
     */
    private fun cancellationSuccessFlow() {
        CrashReporter.endTransaction(ReservationDetailsScreen.TRANSACTION_CANCEL_FLOW)
        trackReservationCancellation(isSuccess = true)
        cancellationDataRefresh()
        sendEvent(
                ResDetailsEvents.DisplayToast(
                        contentResolver.getString(
                                R.string.CANCEL_TRIP_SUCCESS_MESSAGE
                        )
                )
        )
        sendEvent(ResDetailsNavEvents.NavigateToCancelledTripsTab)
    }

    private fun loadActiveTrips(confirmationNumber: String) = viewModelScope.launch {
        tripsRepository.getTrips(status = TripStatus.ACTIVE).observeTrips()
                .addTransactionTimerProperty(
                        ReservationDetailsScreen.TRANSACTION,
                        ReservationDetailsScreen.PROPERTY_TIMER_LOAD_TRIPS_DATA
                ).filterTerminalValues()
                .firstOrNull()?.let { tripModel ->
                    if (tripModel is LoadingState.Success) {
                        val trip = tripModel.value.getTripById(confirmationNumber)
                        isTripInProfile = (trip != null)
                        updatePrimaryButton()
                        showTripExistsInProfileMessageIfRequired()
                        //We couldn't find the trip on the profile. It will only enter here when its
                        // coming from the Find Reservation feature.
                        if (trip == null) {
                            loadTripDetailsFromDBCache()
                        } else {
                            this@ReservationDetailsViewModel.tripModel = trip
                            loadTripDetails(
                                    confirmationNumber = trip.confirmationNumber,
                                    forceRefresh = isFromFindReservationFeature && isTripInProfile
                            )
                            loadPropertyInfo(propertyCode = trip.propertyCode)
                        }
                    } else {
                        displayGenericAPIErrorToast()
                    }
                }
    }

    /**
     * We have cached the Trip details already on the Find Reservation screen. So now we just need
     * to take that info from the database and populate the UI.
     */
    private fun loadTripDetailsFromDBCache() = tripModel?.let {
        viewModelScope.launch {
            tripDetailsModel = tripsRepository.getTripDetailsFromDB(it.confirmationNumber)
            updatePrimaryButton()
            loadPropertyInfo(propertyCode = it.propertyCode)
            addTripDataToAnalytics()
        }
    }

    /**
     * Retrieves the [PropertyInfoModel] for the property of this reservation and also
     * fetches the [PropertyMessagesModel]
     *
     * @param propertyCode the property code of the hotel.
     */
    private fun loadPropertyInfo(propertyCode: String) = viewModelScope.launch {
        CrashReporter.startTransactionTimerProperty(
                ReservationDetailsScreen.TRANSACTION,
                ReservationDetailsScreen.PROPERTY_TIMER_LOAD_PROPERTY_DATA
        )
        val propertyInfoJob = async {
            propertyRepository.getPropertyInformation(
                    propertyCode
            ).observeProperty().filterTerminalValues().first()
        }
        val propertyMediaJob = async {
            propertyRepository.getMedia(
                    propertyCode
            ).observeProperty().filterTerminalValues().first()
        }
        val propertyHousekeepingJob = async {
            propertyRepository.getHousekeeping(
                    propertyCode
            ).observeProperty().filterTerminalValues().first()
        }
        val propertyMessagesJob = async {
            propertyRepository.getMessages(
                    propertyCode
            ).observeProperty().filterTerminalValues().first()
        }
        val propertyTransportJob = async {
            propertyRepository.getTransportation(
                    propertyCode
            ).observeProperty().filterTerminalValues().first()
        }
        val propertyPolicyInfoJob = async {
            propertyRepository.getPolicyInformation(
                    propertyCode
            ).observeProperty().filterTerminalValues().first()
        }

        propertyInfoModel = propertyInfoJob.await().value(false)
        loadSMBContent()

        propertyMediaModel = propertyMediaJob.await().value(false)
        propertyMessageModel = propertyMessagesJob.await().value(false)
        propertyHousekeepingModel = propertyHousekeepingJob.await().value(false)
        propertyTransportationModel = propertyTransportJob.await().value(false)
        propertyPolicyInfoModel = propertyPolicyInfoJob.await().value(false)

        updateViewState()

        reservationDetailsAnalytics.addPropertyData(
                propertyCode = propertyInfoModel?.propertyCode.orEmpty(),
                brandCode = propertyInfoModel?.brandCode.orEmpty(),
                propertyCity = propertyInfoModel?.addressCity.orEmpty(),
                propertyCountry = propertyInfoModel?.countryCode.orEmpty()
        )
        CrashReporter.endTransactionTimerProperty(
                ReservationDetailsScreen.TRANSACTION,
                ReservationDetailsScreen.PROPERTY_TIMER_LOAD_PROPERTY_DATA
        )
    }

    /**
     * Retrieves the [TripDetailsModel] for the reservation we are trying to check in to.
     *
     * @param confirmationNumber the trip's confirmation number.
     * @param forceRefresh whether to ignore cache and fetch fresh data.
     */
    private fun loadTripDetails(
            confirmationNumber: String,
            forceRefresh: Boolean
    ) = viewModelScope.launch {
        tripDetailsModelState = tripsRepository.getTripDetails(confirmationNumber)
        tripDetailsModelState?.observeTripDetails(
                forceRefresh = forceRefresh
        )?.addTransactionTimerProperty(
                ReservationDetailsScreen.TRANSACTION,
                ReservationDetailsScreen.PROPERTY_TIMER_LOAD_TRIP_DETAILS_DATA
        )?.filterTerminalValues()?.collect { tripDetailModel ->
            if (tripDetailModel.isSuccess) {
                tripDetailModel.mapValue { tripDetails ->
                    tripDetailsModel = tripDetails
                    //load NUA status for the trip to check allow modifying reservation.
                    //Also to show Request NUA option
                    if (shouldMakeNUAStatusCall()) {
                        getTripNUAStatus()
                    }
                    loadSMBContent()

                    updateViewState(true)
                    addTripDataToAnalytics()
                }
            } else {
                displayGenericAPIErrorToast()
            }
        }
    }

    private fun shouldMakeNUAStatusCall() = tripDetailsModel?.let { tripDetails ->
        isTripModifiable(tripDetails) ||
                (isUserSignedIn() && tripDetails.isTripCancellable(isUserSignedIn()))
    } ?: false

    /**
     * Retrieves [PaymentMethodsModel] then updates UI if other check-in data has been loaded.
     */
    private fun loadCustomerPaymentMethods() = viewModelScope.launch {
        paymentMethodsRepository.customerPaymentMethods.observePaymentMethods()
                .addTransactionTimerProperty(
                        ReservationDetailsScreen.TRANSACTION,
                        ReservationDetailsScreen.PROPERTY_TIMER_LOAD_CUSTOMER_PAYMENT_DATA
                )
                .filterTerminalValues()
                .collect {
                    if (it.isSuccess) {
                        paymentMethodsModel = it.value()
                        updateViewState()
                    } else {
                        displayGenericAPIErrorToast()
                    }
                }
    }

    /**
     * Updates the UI with the provided model data.
     */
    private fun updateViewState(forceUpdate: Boolean = false) = viewModelScope.launch {
        tripDetailsModel ?: return@launch
        propertyInfoModel ?: return@launch

        with(resDetailsTiles) {
            basicInfo.runIfNotBuiltOrRefresh(forceUpdate) { buildBasicInfoHeader() }
            roomDetails.runIfNotBuiltOrRefresh(forceUpdate) { buildRoomDetails() }
            roomDetailsListLink?.apply { setCustomizeYourStayVisibility(isStayCustomizable()) }
                    ?: buildRoomDetailsListLinkItem()
            paymentInformation.runIfNotBuiltOrRefresh(forceUpdate) { buildPaymentInformation() }
            channelRestriction.runIfNotBuiltOrRefresh(forceUpdate) { buildChannelRestriction() }
            modifyCancel.runIfNotBuiltOrRefresh(forceUpdate) { buildCancelModifySection() }
            rateDetails.runIfNotBuiltOrRefresh(forceUpdate) { buildRateDetails() }
            preferencesAccessibility.runIfNotBuiltOrRefresh(
                    forceUpdate
            ) { buildPreferencesAndAccessibility() }
            additionalCharges ?: buildAdditionalCharges()
            hotelMessages ?: buildHotelMessages()
        }

        updateListState()

        if (isLoadDataError) {
            CrashReporter.failTransaction(ReservationDetailsScreen.TRANSACTION)
        } else if (didFinishLoadingAllData()) {
            CrashReporter.endTransaction(ReservationDetailsScreen.TRANSACTION)
        }
    }

    private fun buildCancelModifySection() {
        val tripDetails = tripDetailsModel ?: return
        val propertyInfo = propertyInfoModel ?: return
        val marshaCode = propertyInfoModel?.propertyCode ?: tripModel?.propertyCode.orEmpty()
        reservationDetailsTracker.trackMarshaCode(marshaCode)
        val showCancelModifyPolicy = tripDetails.isCancelPolicyEligible()

        resDetailsTiles = resDetailsTiles.copy(
                modifyCancel = ReservationDetailsModifyCancelSectionItem(
                        brandCode = propertyInfo.brandCode,
                        isModifiable = isTripModifiable(tripDetails),
                        isCancellable = tripDetails.isTripCancellable(isUserSignedIn()),
                        canBookAnotherRoom = !tripDetails.isGroupReservation(),
                        actions = this@ReservationDetailsViewModel,
                        title = contentResolver.getString(
                                R.string.RESERVATION_DETAILS_CANCEL_MODIFY_POLICY_TITLE
                        ),
                        modifyPolicyText = if (showCancelModifyPolicy) {
                            getCancelModifyPolicyText()
                        } else {
                            ""
                        },
                        showCancelModifyPolicy = showCancelModifyPolicy,
                )
        )
    }

    private fun buildChannelRestriction() {
        val tripDetails = tripDetailsModel ?: return
        val restrictionItem = when {
            tripDetails.isWmpReservation() -> ReservationDetailsChannelRestrictionItem(
                headerText = contentResolver.getString(R.string.OTA_RESERVATION_MANAGEMENT_WMP_TITLE),
                bodyText = contentResolver.getString(R.string.OTA_RESERVATION_MANAGEMENT_WMP_MESSAGE),
            )

            tripDetails.isFliggyReservation -> ReservationDetailsChannelRestrictionItem(
                headerText = contentResolver.getString(R.string.OTA_RESERVATION_MANAGEMENT_FLIGGY_TITLE),
                bodyText = contentResolver.getString(R.string.OTA_RESERVATION_MANAGEMENT_FLIGGY_MESSAGE),
            )

            else -> null
        }
        resDetailsTiles = resDetailsTiles.copy(channelRestriction = restrictionItem)
    }

    private fun getCancelModifyPolicyText(): String {
        val dateFormatter = dateResolver.getDateFormatter(R.string.DATE_MONTH_DAY_YEAR_SHORT)
        val modifyText = getModifyReservationText()
        val cancellationPolicy = tripDetailsModel?.productDetails?.firstOrNull()
                ?.productTerms?.buildCancellationPolicy(dateFormatter)
        return "$modifyText\n$cancellationPolicy"
    }

    /**
     * Returns the text displayed for Modify Reservation Section
     */
    private fun getModifyReservationText(): String = if (tripDetailsModel?.isOTA == true) {
        contentResolver.getString(R.string.MODIFY_OTA_RESERVATION_TEXT)
    } else {
        contentResolver.getString(R.string.MODIFY_RESERVATION_TEXT)
    }

    private fun buildBasicInfoHeader() {
        if (tripModel == null || tripDetailsModel == null || propertyInfoModel == null) return

        val roomGuestString = tripsContentProvider.getReservationDetails(
                numberOfRooms = tripDetailsModel?.numberOfRooms.getOrDefault(1),
                numberInParty = tripDetailsModel?.primaryGuestInfo?.numberInParty.getOrDefault(1)
        )

        val dateString = tripsContentProvider.getStayDateAndNights(
                startDate = tripModel?.startDate.orEmpty(),
                endDate = tripModel?.endDate.orEmpty(),
                lengthOfStay = tripDetailsModel?.lengthOfStay.getOrDefault(1)
        )

        resDetailsTiles = resDetailsTiles.copy(
                basicInfo = ReservationDetailsBasicInfoItem(
                        confirmationNumber = tripId,
                        hotelName = propertyInfoModel?.propertyName,
                        dates = dateString,
                        roomAndGuests = roomGuestString
                )
        )
    }

    private fun buildRoomDetails() {
        if (tripDetailsModel == null || propertyInfoModel == null || propertyMediaModel == null) return

        val roomDetails = tripDetailsModel?.roomDetails ?: return
        val imageModels = propertyMediaModel?.findImagesByRoomType(roomDetails.roomType)
                .takeIf { !it.isNullOrEmpty() }
                ?: propertyInfoModel?.getPrimaryImage()?.let { listOf(it) }.orEmpty()

        val galleryItems = imageModels.mapIndexed { position, model ->
            model.toRoomPhotoGalleryComposeItem(
                    position = position,
                    totalImageCount = imageModels.size,
                    roomTypeId = roomDetails.roomType,
                    propertyCode = propertyInfoModel?.propertyCode.orEmpty(),
            )
        }

        resDetailsTiles = resDetailsTiles.copy(
                roomDetails = ReservationDetailsRoomDetailsItem(
                        confirmationNumber = tripId,
                        roomDescription = roomDetails.getRoomNameAndDescription(),
                        propertyCode = propertyInfoModel?.propertyCode,
                        galleryItems = galleryItems,
                        action = this,
                        galleryActions = this
                )
        )
    }

    private fun buildRoomDetailsListLinkItem() {
        val propertyInfo = propertyInfoModel ?: return

        val roomDetailsListLink = RoomDetailsListLinkItem(
                brandCode = propertyInfo.brandCode,
                isInitialRequestNUAVisible = isEligibleToRequestNUA(),
                isInitialRoomUpgradeVisible = isRoomUpgradeVisible,
                isInitialCustomizeYourStayVisible = isStayCustomizable(),
                nonRoomProducts = tripsContentProvider.mapNrpToBulletedString(
                        tripDetailsModel?.nonRoomProductsSelected
                ),
                action = this@ReservationDetailsViewModel,
        )

        resDetailsTiles = resDetailsTiles.copy(roomDetailsListLink = roomDetailsListLink)
    }

    private fun buildRateDetails() {
        val tripDetails = tripDetailsModel ?: return
        val productDetail = tripDetails.productDetails.firstOrNull()

        val rateDetails =
                if (!tripDetails.isRateSuppressed() && productDetail?.rateName?.isNotEmpty() == true) {
                    MListExpandableView(
                            title = contentResolver.getString(R.string.RATE_TYPE),
                            subtitle = productDetail.rateName,
                            description = productDetail.rateDescription,
                            paddingTop = R.dimen.space_xlarge,
                            paddingLeft = R.dimen.space_xlarge,
                            paddingRight = R.dimen.space_xlarge,
                            paddingBottom = R.dimen.space_medium
                    )
                } else {
                    null
                }

        resDetailsTiles = resDetailsTiles.copy(rateDetails = rateDetails)
    }

    private fun buildPaymentInformation() {
        val tripDetails = tripDetailsModel ?: return
        val propertyInfo = propertyInfoModel ?: return
        var paymentInfoItem: GenericItem? = null

        val paymentMethods = tripDetails.paymentMethods.firstOrNull()
        val tripCreditCard = paymentMethods?.creditCards?.firstOrNull()
        val userCreditCard = tripCreditCard.findInUserCreditCards(paymentMethodsModel)

        val cardName = if (userCreditCard?.cardNickName?.isNotEmpty() == true) {
            userCreditCard.cardNickName
        } else {
            tripCreditCard?.creditCardTypeDescription.orEmpty()
        }

        val grandTotalTile =
                if (tripDetails.grandTotal != null && !tripDetails.isRateSuppressed()) {
                    BookingTotalPriceTileItem(
                            description = contentResolver.getString(
                                    R.string.PAYMENT_INFORMATION_TOTAL_COST_LABEL
                            ),
                            amount = reservationUtils.getGrandTotalText(
                                    tripDetails.grandTotal,
                                    tripDetails.pointsGrandTotal,
                                    tripDetails.isRedemption
                            )
                    )
                } else {
                    null
                }

        if (paymentMethods != null &&
            !tripDetails.isRateSuppressed() && tripCreditCard != null || tripDetails.isOTA
        ) {
            var description: String? = null
            var paymentInfoAvailable = true
            if (tripDetails.isOTA) {
                //APP-44859 - show some copy why user is not able to see payment info for OTA res.
                description = contentResolver.getString(
                        R.string.RESERVATION_DETAILS_OTA_PAYMENT_INFO_NOT_AVAILABLE
                )
                paymentInfoAvailable = false
            }
            paymentInfoItem = ReservationDetailsPaymentInformationListItem(
                    brandCode = propertyInfo.brandCode,
                    cardNumber = "**** ".plus(tripCreditCard?.lastFourDigits),
                    cardNickname = cardName,
                    isPaymentModifiable = TripUtils.isBrandSonder(propertyInfo) || isTripModifiable(tripDetails),
                    isSummaryDisplayed = !tripDetails.isRateSuppressed(),
                    totalPriceItem = grandTotalTile,
                    description = description,
                    paymentInfoAvailable = paymentInfoAvailable,
                    actions = this
            )
        }

        resDetailsTiles = resDetailsTiles.copy(paymentInformation = paymentInfoItem)
    }

    private fun buildPreferencesAndAccessibility() {
        if (tripModel == null || tripDetailsModel == null || propertyInfoModel == null) return

        if (!tripDetailsModel?.isOTA.getOrFalse()) {
            val tripAddons = tripDetailsModel?.roomDetails?.roomAddOns.orEmpty()
            val tripHousekeeping = propertyHousekeepingModel?.getHousekeepingType()
            val roomAddons = housekeepingUtils.adjustHousekeepingAddOnsForDisplay(
                    addOns = tripAddons,
                    housekeepingType = tripHousekeeping,
                    numberOfRooms = tripDetailsModel?.numberOfRooms.getOrDefault(1),
                    startDate = tripModel?.startDate.orEmpty(),
                    endDate = tripModel?.endDate.orEmpty()
            )

            val preferences = if (tripDetailsModel?.numberOfRooms == 1) {
                buildPreferencesAccessibilityBody(roomAddons)
            } else {
                buildPreferencesAccessibilityMultiRoom(roomAddons)
            }

            val preferencesAndAccessibilityItem = if (preferences.isNotEmpty()) {
                val headerRes = if (propertyInfoModel?.isMaxHotel == true) {
                    R.string.PROFILE_HEADER_PREFERENCE
                } else {
                    R.string.RESERVATION_PREFERENCES_AND_ACCESSIBILITY_TITLE_TEXT
                }
                MListExpandableView(
                        title = contentResolver.getString(headerRes),
                        subtitle = contentResolver.getString(
                                R.string.RESERVATION_PREFERENCES_ACCESSIBILITY_SUB_HEADER
                        ),
                        description = "\n${preferences.joinWithNewLines()}",
                        expandedText = R.string.MENU_OPTION_LESS,
                        collapsedText = R.string.MENU_OPTION_MORE,
                        paddingTop = R.dimen.space_xlarge,
                        paddingLeft = R.dimen.space_xlarge,
                        paddingRight = R.dimen.space_xlarge,
                        paddingBottom = R.dimen.space_medium
                )
            } else {
                null
            }
            resDetailsTiles = resDetailsTiles.copy(
                    preferencesAccessibility = preferencesAndAccessibilityItem
            )
        }
    }

    /**
     * This function sets up a single room to be displayed for preferencesAccessibility
     *
     * @param roomAddons - list of room addons
     */
    private fun buildPreferencesAccessibilityBody(roomAddons: List<RoomAddOn>): List<String> {
        val content = mutableListOf<String>()
        val bulletSymbol = contentResolver.getString(R.string.GENERAL_SYMBOL_BULLET)

        val (guaranteedAddons, nonGuaranteedAddons) = roomAddons.partition { it.isGuaranteed }

        if (guaranteedAddons.isNotEmpty()) {
            content += contentResolver.getString(R.string.RESERVATION_REVIEW_GUARANTEED_TEXT)
            content.addAll(
                    guaranteedAddons.map { "$bulletSymbol ${it.description}" }
            )
        }
        if (nonGuaranteedAddons.isNotEmpty()) {
            val nonGuaranteedTitle = contentResolver.getString(
                    R.string.RESERVATION_REVIEW_NOT_GUARANTEED_PREFERENCES
            )
            content += if (guaranteedAddons.isNotEmpty()) {
                //Add a new line between if both types of addons are shown.
                "\n$nonGuaranteedTitle"
            } else {
                nonGuaranteedTitle
            }
            content.addAll(
                    nonGuaranteedAddons.map { "$bulletSymbol ${it.description}" }
            )
        }

        return content
    }

    /**
     * This function sets up a multi room to be displayed for preferencesAccessibility
     *
     * @param roomAddons - list of room addons
     */
    private fun buildPreferencesAccessibilityMultiRoom(roomAddons: List<RoomAddOn>): List<String> {
        val content = mutableListOf<String>()

        // check if all rooms have the same preferences
        if (roomAddons.distinctBy { it.id }.size == roomAddons.filter { it.applyToAllRooms }.size) {
            content += contentResolver.getString(R.string.PREFERENCES_ALL_ROOMS_TITLE)
            roomAddons.filter { it.applyToAllRooms }.let {
                content += buildPreferencesAccessibilityBody(it)
            }
        } else {
            content.addAll(buildPreferencesAccessibilityByRoom(roomAddons))
        }
        return content
    }

    /**
     * This function builds preferences and accessibility by each room
     *
     * @param roomAddons - list of room addons
     */
    private fun buildPreferencesAccessibilityByRoom(roomAddons: List<RoomAddOn>): List<String> {
        val content = mutableListOf<String>()
        var room = ""
        roomAddons.sortedBy { it.ordinal }
                .forEach { addOn ->
                    if (!addOn.ordinal.isNullOrEmpty() && room != addOn.ordinal) {
                        room = addOn.ordinal
                        // if this is the first room we want to avoid an extra newline
                        content += if (room != ROOM_ORDER_ONE) {
                            "\n${contentResolver.getString(R.string.MOBILE_KEY_ROOM)} $room"
                        } else {
                            "${contentResolver.getString(R.string.MOBILE_KEY_ROOM)} $room"
                        }
                        content += buildPreferencesAccessibilityBody(
                                roomAddons.filter { it.ordinal == room }
                        )
                    }
                }
        return content
    }

    /**
     * This function returns the hotel messages in MListExpandableView with new lines if multi able messages
     */
    private fun buildHotelMessages() {
        val propertyMessage = propertyMessageModel ?: return
        val messages = propertyMessage.propertyMessages.filter {
            it.categories.any { category ->
                MESSAGE_KEY.equals(category.code, true)
            } && it.message.isNotEmpty()
        }.map { it.message }

        val hotelMessageTile = if (messages.isNotEmpty()) {
            MListExpandableView(
                    title = contentResolver.getString(R.string.HOTEL_MESSAGES),
                    description = messages.joinWithNewLines(2),
                    expandedText = R.string.MENU_OPTION_LESS,
                    collapsedText = R.string.MENU_OPTION_MORE,
                    paddingTop = R.dimen.space_xlarge,
                    paddingLeft = R.dimen.space_xlarge,
                    paddingRight = R.dimen.space_xlarge,
                    paddingBottom = R.dimen.space_medium
            )
        } else {
            null
        }

        resDetailsTiles = resDetailsTiles.copy(
                hotelMessages = hotelMessageTile
        )
    }

    private fun buildAdditionalCharges() {
        if (!tripDetailsModel?.isOTA.getOrFalse()) {
            val propertyTransportation = propertyTransportationModel ?: return
            val descriptionList = mutableListOf(
                    contentResolver.getString(
                            R.string.RESERVATION_REVIEW_ADDITIONAL_FEES_NOTICE
                    )
            )
            propertyTransportation.transportationList.getAdditionalCharges()
                    ?.let { additionalCharges ->
                        descriptionList.add(0, additionalCharges)
                    }
            descriptionList.add(getPetPolicy())

            resDetailsTiles = resDetailsTiles.copy(
                    additionalCharges = MListExpandableView(
                            title = contentResolver.getString(R.string.ADDITIONAL_CHARGES_LABEL),
                            description = descriptionList.joinWithNewLines(),
                            paddingTop = R.dimen.space_xlarge,
                            paddingLeft = R.dimen.space_xlarge,
                            paddingRight = R.dimen.space_xlarge,
                            paddingBottom = R.dimen.space_xlarge
                    )
            )
        }
    }

    /**
     * Return pet policy data.
     */
    private fun getPetPolicy(): String = propertyPolicyInfoModel?.let { model ->
        val petPolicy = StringBuilder()
        if (model.petsAllowed.getOrFalse()) {
            model.petsPolicyDescription?.let {
                petPolicy.append("$it\n")
            }

            appendPolicyItem(
                    petPolicy,
                    R.string.PET_POLICY_REFUNDABLE_FEE,
                    model.petsPolicyRefundableFee
            )
            appendPolicyItem(
                    petPolicy,
                    R.string.PET_POLICY_NON_REFUNDABLE_FEE,
                    model.petsPolicyNonRefundableFee
            )
            appendPolicyItem(
                    petPolicy,
                    R.string.PET_POLICY_NUMBER_ALLOWED,
                    model.petsPolicyNumberAllowed?.toDouble()
            )
            appendPolicyItem(
                    petPolicy,
                    R.string.PET_POLICY_ADDITIONAL_PET_FEE,
                    model.petsPolicyAdditionalFee
            )
            appendPolicyItem(
                    petPolicy,
                    R.string.PET_POLICY_MAX_WEIGHT,
                    model.petsPolicyMaxWeight?.toDouble()
            )
        }
        petPolicy.toString()
    }.orEmpty()

    private fun appendPolicyItem(
            petPolicy: StringBuilder,
            @StringRes stringResId: Int,
            value: Double?
    ) = value?.let {
        val string = contentResolver.getString(stringResId, decimalFormatter.format(it))
        petPolicy.append("$string\n")
    }

    /**
     * Toggles the visibility of the fullscreen progress loader.
     *
     * @param isVisible whether the progress loader should be visible.
     */
    private fun showProgressLoader(isVisible: Boolean) = sendEvent(
            ResDetailsEvents.DisplayFullScreenProgressLoader(isVisible = isVisible)
    )

    private fun isUserSignedIn() = authManager.customerIdOrEmpty.isNotEmpty()

    /**
     * Trip should not be modifiable if it is signed out state
     * We show Modify option for Vistana Reservations by default and open the dialer on click.
     */
    private fun isTripModifiable(tripDetails: TripDetailsModel) = isUserSignedIn() &&
            tripDetails.isTripModifiable(
                    tripModel?.startDate.orEmpty(), tripModel?.endDate.orEmpty(), dateResolver
            )

    private fun displayGenericAPIErrorToast() {
        isLoadDataError = true
        sendEvent(
                ResDetailsEvents.DisplayToast(
                        contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE),
                        true
                )
        )
    }

    private fun onModifyTripClicked() = viewModelScope.launch {
        val trip = tripModel ?: return@launch
        val tripDetails = tripDetailsModel ?: return@launch

        //do not allow modify reservation if NUA is approved or pending and within cut off time.
        val nuaAlertText = tripsContentProvider.getUnableToModifyReservationTextForNUA(
                nuaStatus = nuaStatus,
                propertyTimezone = propertyInfoModel?.timeZone,
                startDateString = trip.startDate
        )
        val event = when {
            !nuaAlertText.isNullOrEmpty() -> ResDetailsEvents.DisplayToast(nuaAlertText, true)
            tripDetails.isRedemption -> ResDetailsNavEvents.NavigateToWeb(
                    configDeferred.await()
                            .findReservationUrl(contentResolver)
            )
            tripDetails.isVistana -> ResDetailsNavEvents.NavigateToDialer(
                    configDeferred.await().getGenericMobileNativeAppPhoneNumbers(
                            key = ConfigModelKeys.KEY_VISTANA_DIRECT_NUMBER,
                            contentResolver = contentResolver
                    )
            )
            else -> {
                val hasNonRoomProducts = !tripDetails.nonRoomProductsSelected.isNullOrEmpty()
                val isGroupReservation = tripDetails.isGroupReservation()
                ResDetailsEvents.DisplayModifyBookingConfirmationDialog(
                        tripsContentProvider.modifyReservationDialogBody(
                                isGroupReservation = isGroupReservation,
                                hasNonRoomProducts = hasNonRoomProducts
                        )
                )
            }
        }
        sendEvent(event)
    }

    private fun handleBookAnotherClicked() = viewModelScope.launch {
        bookingRepository.clearBooking()
        sendEvent(ResDetailsNavEvents.NavigateToHotelDetail(tripModel?.propertyCode.orEmpty()))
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
     * Callback when guest clicks to cancel their reservation.
     */
    private fun handleCancelTripClicked() {
        if (tripDetailsModel?.isVistana.getOrFalse()) {
            navigateToDialerForVistana()
        } else {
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
                    ResDetailsNavEvents.NavigateToCancellationConfirmationDialog(
                            title = title,
                            message = body
                    )
            )
        }
    }

    /**
     * Retrieves the NUA status for the trip.
     */
    private fun getTripNUAStatus() = viewModelScope.launch {
        nuaRepository.getTripNUAStatus(tripId)
                .observeNUAStatus()
                .addTransactionTimerProperty(
                        ReservationDetailsScreen.TRANSACTION,
                        ReservationDetailsScreen.PROPERTY_TIMER_LOAD_NUA_STATUS_DATA
                )
                .filterSuccessfulValues()
                .distinctUntilChangedBy { it.status }
                .collect { nuaTripStatus ->
                    nuaTripStatusModel = nuaTripStatus
                    nuaStatus = nuaTripStatus.status
                    resDetailsTiles.roomDetailsListLink
                            ?.setRequestNUAVisibility(isEligibleToRequestNUA())
                    getUpgradeOptions()
                }
    }

    /**
     * Updates trips data after cancelling this trip.
     */
    private fun cancellationDataRefresh() = applicationScope.launch {
        /**
         * Refreshing the rewards here since its required to refresh the total points
         * in MyAccount screen, as soon as user cancelled out the current trip from trip section.
         *
         * Note : This is will execute only when the property being booked by redemption points rather than cash.
         */
        if (tripDetailsModel?.isRedemption.getOrDefault()) {
            launch { userRepository.rewards.forceUpdate() }
        }
        launch { tripsRepository.forceRefreshTripsData(TripStatus.ACTIVE) }
        launch { tripsRepository.forceRefreshTripsData(TripStatus.CANCELLED) }
        tripsRepository.deleteTripDetails(tripId)
    }

    /**
     * Displays cancellation error message with action to call property.
     */
    private fun displayCancellationError() {
        CrashReporter.failTransaction(ReservationDetailsScreen.TRANSACTION_CANCEL_FLOW)
        trackReservationCancellation(isSuccess = false)
        val phoneNumber = propertyInfoModel?.let { propertyInfo ->
            getFormattedNumber(
                    propertyInfo.phones.firstOrNull(),
                    propertyInfo.countryCode
            ).orEmpty()
        }
        sendEvent(
                ResDetailsEvents.DisplayErrorMessage(
                        isCancellationMessage = true,
                        phoneNumber = phoneNumber.orEmpty()
                )
        )
    }

    /**
     * This is applicable only if it's coming from Find Reservation feature.If trips exist, then we
     * show a toast message to the user that trip is already saved to profile.
     */
    private fun showTripExistsInProfileMessageIfRequired() {
        if (isFromFindReservationFeature && isTripInProfile) {
            sendEvent(
                    ResDetailsEvents.DisplayToast(
                            contentResolver.getString(R.string.RESERVATION_ATTACH_ALREADY_SAVED)
                    )
            )
        }
    }

    /**
     * Called when it detects that the user has signed in after being prompted to.
     */
    private fun addTripToProfile() = viewModelScope.launch {
        CrashReporter.startTransaction(ReservationDetailsScreen.TRANSACTION_ADD_ORDER_TO_PROFILE)
        val rewards = userRepository.rewards.observeUser()
                .filterTerminalValues()
                .first()

        val userInfo = userInfoDeferred.await()
        tripsRepository.addOrderToProfile(
            orderIds = OrderIds(
                orderId = tripModel?.orderId.orEmpty(),
                orderTransactionTripId = tripDetailsModel?.orderTransactionTripId()
                    .orEmpty(),
                lineItemId = tripModel?.itemId.orEmpty()
            ),
                rewardsNumber = rewards.value()?.rewardsNumber.orEmpty(),
                firstAndLastName = Pair(
                        userInfo?.givenName.orEmpty(),
                        userInfo?.lastName.orEmpty()
                ),
                checkInDate = tripModel?.startDate.orEmpty(),
                propertyCode = propertyInfoModel?.propertyCode.orEmpty(),
                reservationAndOrderRevisionNumbers = Pair(
                        tripDetailsModel?.reservationRevisionNumber.getOrDefault(1),
                        tripDetailsModel?.orderRevisionNumber.getOrDefault()
                ),
                requestedBy = tripDetailsModel?.requestedBy.orEmpty(),
                uxlMigrationStatus = tripDetailsModel?.uxlMigrationStatus
        ).run {
            showProgressLoader(isVisible = false)
            if (isError) {
                CrashReporter.failTransaction(
                        ReservationDetailsScreen.TRANSACTION_ADD_ORDER_TO_PROFILE
                )
                val supportNumber = TripUtils.getGlobalReservationSupportNumber(
                        configRepository = configRepository,
                        userRepository = userRepository,
                        authManager = authManager,
                        contentResolver = contentResolver
                )
                sendEvent(
                        ResDetailsEvents.DisplayErrorMessage(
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
                CrashReporter.endTransaction(
                        ReservationDetailsScreen.TRANSACTION_ADD_ORDER_TO_PROFILE
                )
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
                ResDetailsNavEvents.NavigateToCurrentTripsTab(
                        contentResolver.getString(R.string.RESERVATION_WAS_ADDED_TO_TRIPS)
                )
        )
    }

    private fun navigateToDialerForVistana() = viewModelScope.launch {
        sendEvent(
                ResDetailsNavEvents.NavigateToDialer(
                        configDeferred.await().getGenericMobileNativeAppPhoneNumbers(
                                key = ConfigModelKeys.KEY_VISTANA_DIRECT_NUMBER,
                                contentResolver = contentResolver
                        )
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
                        showProgressLoader(isVisible = false)

                        if (trips?.getTripById(tripId) != null) {
                            sendEvent(
                                    ResDetailsNavEvents.NavigateToCurrentTripsTab(
                                            contentResolver.getString(
                                                    R.string.RESERVATION_ATTACH_ALREADY_SAVED
                                            )
                                    )
                            )
                        }
                    }
                }
            }
        }
    }

    private fun TripsPrimaryGuestInfo.toPrefillJoinUserInfo() = PrefillJoinUserInfo(
            emailAddress = emailAddress,
            firstName = firstName,
            lastName = lastName,
            phoneNumber = phoneNumber,
            countryCode = countryCode,
            postalCode = postalCode
    )

    private fun loadSMBContent() = viewModelScope.launch {
        val tripDetails = tripDetailsModel ?: return@launch
        val propertyInfo = propertyInfoModel ?: return@launch
        if (tripDetails.isSMBReservation()) {
            val userRewardsDeferred = async {
                userRepository.rewards.observeUser()
                        .addTransactionTimerProperty(
                                ReservationDetailsScreen.TRANSACTION,
                                ReservationDetailsScreen.PROPERTY_TIMER_USER_REWARDS_INFO_DATA
                        )
                        .filterTerminalValues().firstOrNull()?.value()
            }

            val userPromotionDeferred = async {
                userRepository.promotions.observeUserPromotion()
                        .addTransactionTimerProperty(
                                ReservationDetailsScreen.TRANSACTION,
                                ReservationDetailsScreen.PROPERTY_TIMER_PROMOTIONS_DATA
                        )
                        .filterTerminalValues().firstOrNull()?.value()
            }

            val userRewardsModel = userRewardsDeferred.await()
            val userPromotionsModel = userPromotionDeferred.await()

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
                            propertyInfoModel = propertyInfo,
                            tripDetailsModel = tripDetailsModel,
                            trip = tripModel,
                            dateResolver = dateResolver
                    )
                    .addPromotionsParams(
                            userPromotionsModel = userPromotionsModel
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
    private fun buildSMBContentTile(demModels: List<DEMModel>) = demModels.firstOrNull { demModel ->
        demModel.adobeTargetKey == TargetMbox.Trips.RESERVATION_DETAILS_SMB_RESERVATION.mbox
    }?.demContentList?.firstOrNull()?.let { demContent ->
        val smbReservationTileItem = demContent.toBrandContentTileItem(
                analytics = reservationDetailsAnalytics,
                isSMB = true,
                sectionMatcher = SMB_MBOX_SECTION_MATCHER,
                marginTop = SMB_MBOX_TOP_BOTTOM_MARGIN.px(),
                marginBottom = SMB_MBOX_TOP_BOTTOM_MARGIN.px()
        ) { demTile ->
            viewModelScope.launch {
                demTile.destinationUrl?.let { url ->
                    sendEvent(ResDetailsNavEvents.NavigateToWeb(url))
                }
            }
        }
        resDetailsTiles = resDetailsTiles.copy(
                smbReservation = smbReservationTileItem
        )
        updateViewState()
    }

    private fun addTripDataToAnalytics() = reservationDetailsAnalytics.addTripData(
            endDate = tripModel?.endDate.orEmpty(),
            daysToCheckin = TripUtils.getDaysToCheckIn(dateResolver, tripModel).toString(),
            isSMB = tripDetailsModel?.isSMBReservation().toString(),
            tripStatus = tripDetailsModel?.status?.value.orEmpty()
    )

    private fun isEligibleToRequestNUA(): Boolean =
            nuaStatus == NUATripStatus.ELIGIBLE && nuaTripStatusModel?.hideNUAStatus == false

    suspend fun loadUpgradeOptions() {
        roomUpgradeModelState = roomUpgradeRepository.getRoomUpgradeOptionsForTrip(
                tripId,
                true
        )

        roomUpgradeModelState?.observeRoomUpgradeOptions()
                ?.addTransactionTimerProperty(
                        ReservationDetailsScreen.TRANSACTION,
                        ReservationDetailsScreen.PROPERTY_TIMER_LOAD_ROOM_UPGRADE_DATA
                )
                ?.filterTerminalValues()?.collect { ls ->
                    isRoomUpgradeLoaded = true
                    if (ls.isSuccess) {
                        val roomUpgradeModels: List<RoomUpgradeModel>? =
                                ls.value()?.roomUpgradeOptions
                        isRoomUpgradeVisible = roomUpgradeModels?.isNotEmpty().getOrFalse()
                        resDetailsTiles.roomDetailsListLink?.setRoomUpgradeVisibility(
                                isRoomUpgradeVisible
                        )
                    }
                    updateViewState()
                }
    }

    private fun updatePrimaryButton() = updateState {
        val primaryButtonRes = if (isTripInProfile) {
            R.string.RESERVATION_ATTACH_VIEW_TRIPS_BUTTON
        } else {
            R.string.ATTACH_RESERVATION_CONTINUE_BUTTON_TITLE
        }
        copy(
                primaryButtonText = primaryButtonRes,
                primaryButtonVisibility = isFromFindReservationFeature
        )
    }

    private fun getUpgradeOptions() = if (isEligibleForRoomUpgrade()) {
        roomUpgradeModelState?.forceUpdate() ?: run {
            isRoomUpgradeLoaded = false
            sendEvent(
                    ResDetailsEvents.LoadUpgradeOptionsWithViewScope
            )
        }
    } else {
        isRoomUpgradeVisible = false
        resDetailsTiles.roomDetailsListLink?.setRoomUpgradeVisibility(false)
    }

    private fun isEligibleForRoomUpgrade(): Boolean = isRoomUpgradeEnabled &&
            TripUtils.isEligibleForRoomUpgrade(
                    dateResolver = dateResolver,
                    startAndEndDates = Pair(
                            tripModel?.startDate.orEmpty(),
                            tripModel?.endDate.orEmpty()
                    ),
                    nuaStatus = nuaStatus,
                    propertyInfo = propertyInfoModel,
                    tripDetail = tripDetailsModel,
                    isAuthenticated = authManager.customerIdOrEmpty.isNotBlank(),
                    isDTT = DTTUtils.getDTTMigrationStatus(
                            tripDetailsModel?.uxlMigrationStatus.getOrDefault()
                    )
            )

    private fun isStayCustomizable() = isCustomizeYourStayEnabled &&
            tripDetailsModel?.isStayCustomizable().getOrFalse()

    private fun didFinishLoadingAllData(): Boolean = if (isUserSignedIn()) {
        tripDetailsModel != null && propertyInfoModel != null && paymentMethodsModel != null &&
                isNUAStatusLoaded()
    } else {
        tripDetailsModel != null && propertyInfoModel != null && !isLoadDataError
    }

    private fun isNUAStatusLoaded() = !shouldMakeNUAStatusCall() || nuaTripStatusModel != null

    private fun updateListState() = updateState { copy(detailsList = resDetailsTiles.displayList) }
}

private inline fun <T> T?.runIfNotBuiltOrRefresh(refresh: Boolean, build: () -> Unit) {
    if (this == null || this is SkeletonLoaderItem || refresh) build()
}

private data class ReservationDetailsTilesState(
        val basicInfo: ReservationDetailsBasicInfoItem? = null,
        val roomDetails: ReservationDetailsRoomDetailsItem? = null,
        val roomDetailsListLink: RoomDetailsListLinkItem? = null,
        val smbReservation: BrandContentTileItem? = null,
        val paymentInformation: GenericItem? = SkeletonLoaderItem(
                screenLayoutId = R.layout.trips_item_reservation_details_payment_info_skeleton_10
        ),
        val coBrandMarketing: CoBrandMarketingTileItem? = null,
        val channelRestriction: ReservationDetailsChannelRestrictionItem? = null,
        val modifyCancel: ReservationDetailsModifyCancelSectionItem? = null,
        val rateDetails: GenericItem? = null,
        val hotelMessages: GenericItem? = null,
        val preferencesAccessibility: GenericItem? = null,
        val additionalCharges: GenericItem? = null,
) {
    val displayList = listOfNotNull(
            basicInfo,
            roomDetails,
            roomDetailsListLink,
            smbReservation,
            paymentInformation,
            coBrandMarketing,
            channelRestriction,
            modifyCancel,
            rateDetails,
            hotelMessages,
            preferencesAccessibility,
            additionalCharges
    )
}
