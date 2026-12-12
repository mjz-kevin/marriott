package com.marriott.mrt.v10.features.booking.sub_features.upsell.room_upgrade.view_model

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.emptyToNull
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrTrue
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottNestedViewModel
import com.marriott.mrt.core.vm.NestedVMProvider
import com.marriott.mrt.core.vm.launchIO
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationConfirmationModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.filter.CurrencyType
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductRateDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.upsell.RoomUpgradeModel
import com.marriott.mrt.v10.core.persistence.models.upsell.getEmbracePropertiesMap
import com.marriott.mrt.v10.core.persistence.models.upsell.getRoomProductModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.NUARepository
import com.marriott.mrt.v10.core.repositories.observe
import com.marriott.mrt.v10.core.repositories.products.ProductsRepository
import com.marriott.mrt.v10.core.repositories.products.observeProducts
import com.marriott.mrt.v10.core.repositories.upsell.RoomUpgradeRepository
import com.marriott.mrt.v10.core.util.DTTUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.diffUtil
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationEvents
import com.marriott.mrt.v10.features.booking.sub_features.upsell.room_upgrade.view_model.adapter_model.RoomUpgradeCardActions
import com.marriott.mrt.v10.features.booking.sub_features.upsell.room_upgrade.view_model.adapter_model.RoomUpgradeCardItem
import com.marriott.mrt.v10.features.trips.common.extensions.isTripModifiable
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Encapsulates all business logic associated to the Room Upgrade feature within Reservation Confirmation.
 *
 * Initial MVP release : https://marriottcloud.atlassian.net/browse/APP-100
 * MVP+ : https://marriottcloud.atlassian.net/browse/APP-22565
 */
class RoomUpgradeNestedViewModel(
        authManager: AuthManager,
        private val bookingRepository: BookingRepository,
        private val featureFlagRepository: FeatureFlagRepository,
        private val contentResolver: MRTContentResolver,
        private val dateResolver: MRTDateResolver,
        private val roomUpgradeRepository: RoomUpgradeRepository,
        private val productsRepository: ProductsRepository,
        private val nuaRepository: NUARepository,
        private val roomUpgradeAnalytics: RoomUpgradeAnalytics,
        private val actions: RoomUpgradeActions
) : MarriottNestedViewModel<RoomUpgradeState>(actions), RoomUpgradeCardActions {

    companion object {
        private const val UPGRADE_DELAY_MINUTES = 12L //Making less than API timeout
    }

    private val isAuthenticated = authManager.customerIdOrEmpty.isNotBlank()

    private var isRoomUpgradeEnabled: Boolean =
            FeatureFlagEntry.MRT_ROOM_UPGRADE_FEATURE.defaultValueAsBoolean
    var numberOfUpsellRooms: Int? = null
        private set
    private var upgradeRoomsJob: Job? = null

    /**
     * Used to block Room Upgrade flow until Trips data is completely refreshed.
     */
    private var tripDetailsJob: Deferred<TripDetailsModel?>? = null

    init {
        scope.launchIO {
            isRoomUpgradeEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_ROOM_UPGRADE_FEATURE
            )
        }
    }

    override fun getLayoutId(): Int =
            R.layout.upsell_layout_reservation_confirmation_room_upgrade_section_10

    override fun buildInitialState() = RoomUpgradeState()

    /**
     * Start Room Upgrade flow which is a modify booking flow that pre-selects an upgraded room type.
     */
    override fun onRoomUpgradeButtonClicked(model: RoomUpgradeModel, cardPosition: Int) {
        scope.launch {
            CrashReporter.startTransaction(
                    tag = CrashReporter.CrashReporterConstants.RoomUpgrade.TRANSACTION_MODIFY
            )
            // TODO: part 2 PR - lock scroll on RV carousel
            val oldConfirmation = actions.getCompletedReservation()?.reservation?.confirmation
            val oldConfirmationNumber =
                    oldConfirmation?.roomReservationMetadata?.firstOrNull()?.confirmationNumber
            if (oldConfirmationNumber?.orNull() == null) {
                // log warning to embrace when reservation confirmation data unavailable
                CrashReporter.logWarning(
                        title = "Missing reservation confirmation data",
                        message = "onRoomUpgradeButtonClicked: Unable to start Room Upgrade flow"
                )
                CrashReporter.failTransaction(
                        tag = CrashReporter.CrashReporterConstants.RoomUpgrade.TRANSACTION_MODIFY,
                        reason = "Missing confirmation number of existing reservation",
                        properties = model.getEmbracePropertiesMap("MISSING")
                )
                return@launch
            }

            productsRepository.getProductRateDetails(model.productId)
                    .observeProducts().filterTerminalValues().first().successValue()?.let {
                // only proceed with Room Upgrade flow IF we successfully got product details
                initiateRoomUpgradeModifyFlow(oldConfirmation, model, it, cardPosition)
            } ?: run {
                actions.sendEvent(
                        ReservationConfirmationEvents.DisplayErrorMessage(
                                contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
                        )
                )
                CrashReporter.failTransaction(
                        tag = CrashReporter.CrashReporterConstants.RoomUpgrade.TRANSACTION_MODIFY,
                        reason = "Failed to fetch Product Details",
                        properties = model.getEmbracePropertiesMap(
                                oldConfirmationNumber
                        )
                )
            }
        }
    }

    /**
     * Opens the full screen photo viewer for the room upgrade room photo.
     */
    override fun onRoomUpgradeImageClicked(
            roomType: String,
            imageURL: String,
            propertyCode: String,
            propertyName: String
    ) {
        actions.sendEvent(
                ReservationConfirmationEvents.NavigateToPhotoFragment(
                        roomType = roomType,
                        imageURL = imageURL,
                        propertyCode = propertyCode,
                        propertyName = propertyName
                )
        )
    }

    /**
     * Opens the room details screen for the specific Room Upgrade option.
     */
    override fun onRoomUpgradeDetailsClicked(propertyCode: String, roomType: String) {
        actions.sendEvent(
                ReservationConfirmationEvents.NavigateToRoomDetails(propertyCode, roomType)
        )
    }

    /**
     * Create Room Upgrade Cards. Requires that the TripDetails data is already refreshed.
     */
    fun createRoomUpgradeCards() = actions.getCompletedReservation()?.let { booking ->
        scope.launch {
            updateState {
                copy(
                        isLoading = true,
                        upgradeCardListItems = emptyList()
                )
            }

            if (!isRoomUpgradeEnabled) {
                actions.addAnalytics()
                return@launch // no need to continue unless FF is ON
            }

            if (tripDetailsJob == null) {
                tripDetailsJob = async {
                    actions.forceRefreshTripDetails()?.value()
                }
            }
            val tripDetails = tripDetailsJob?.await() ?: run {
                return@launch // require successful TripDetails before proceeding
            }
            startGetRoomUpgradeEmbraceMoment()

            val confirmationNumber =
                    booking.reservation.confirmation?.roomReservationMetadata?.firstOrNull()?.confirmationNumber

            val nuaStatus = nuaRepository.getTripNUAStatus(confirmationNumber.orEmpty())
                    .observe().first().value()

            if (confirmationNumber != null && isEligibleForRoomUpgrade(booking, tripDetails, nuaStatus?.status)) {
                roomUpgradeResults(confirmationNumber, booking.propertyCode)
            } else {
                updateState {
                    copy(
                            isLoading = false
                    )
                }
                endGetRoomUpgradeEmbraceMoment(
                        numberAvailableUpgrades = null,
                        properties = getRoomUpgradeInEligibleProperties(
                                booking = booking,
                                tripDetails = tripDetails,
                                confirmationNumber = confirmationNumber,
                                nuaStatus = nuaStatus?.status
                        )
                )
                actions.addAnalytics()
            }
        }
    }

    /**
     * This job is used to wait a specified amount of time and refresh room upgrades.
     * The backend times out and to make sure we have valid ids for upgrade we refresh on an
     * interval less than the timeout.
     *
     * This Job is only active while the FF is on and there are results that come from the API.
     * Once the timeout has occurred we refresh and start the process all over again if there are
     * still upgrades available from the API.
     *
     * @param shouldJobBeRunning boolean value to indicate if the job should be running.
     * if false the job is cancelled if it is still running.  If true it will either start the job
     * or do nothing as the job is already started.
     */
    fun updateUpgradeRoomsJobStatus(shouldJobBeRunning: Boolean) {
        if (isRoomUpgradeEnabled) {
            val alreadyRunning = upgradeRoomsJob?.isActive == true
            if (shouldJobBeRunning && !alreadyRunning) {
                // start job if not already running
                upgradeRoomsJob = scope.launchIO {
                    delay(TimeUnit.MINUTES.toMillis(UPGRADE_DELAY_MINUTES))
                    upgradeRoomsJob?.cancel()
                    createRoomUpgradeCards()
                }

            } else if (!shouldJobBeRunning && alreadyRunning) {
                // cancel job
                upgradeRoomsJob?.cancel()
            }
        }
    }

    private suspend fun roomUpgradeResults(
            confirmationNumber: String,
            propertyCode: String?
    ) = withContext(Dispatchers.Main) {
        numberOfUpsellRooms = 0

        CrashReporter.startTransactionTimerProperty(
                CrashReporter.CrashReporterConstants.RoomUpgrade.TRANSACTION_FETCH,
                CrashReporter.CrashReporterConstants.RoomUpgrade.TIMER_GET_ROOM_UPGRADES_API
        )

        // fetch available room upgrades - null: error, 0: none available
        val roomUpgradeModels: List<RoomUpgradeModel>? = roomUpgradeRepository.getRoomUpgrade(
                confirmationNumber,
                isAuthenticated
        ).takeIf { it.isSuccess }?.value()?.emptyToNull()
        numberOfUpsellRooms = roomUpgradeModels?.size

        // stop timer for just the Room Upgrade network call
        CrashReporter.endTransactionTimerProperty(
                CrashReporter.CrashReporterConstants.RoomUpgrade.TRANSACTION_FETCH,
                CrashReporter.CrashReporterConstants.RoomUpgrade.TIMER_GET_ROOM_UPGRADES_API
        )

        val upgradeCardListItems: List<RoomUpgradeCardItem> = roomUpgradeModels.orEmpty()
                .mapIndexed { index, model ->
                    model.toCardView(index)
                }

        updateState {
            copy(
                    isLoading = false,
                    upgradeCardListItems = currentState.upgradeCardListItems diffUtil upgradeCardListItems
            )
        }

        upgradeCardListItems.apply {
            // after updating the UI, then submit some analytics
            this.firstOrNull()?.let {
                roomUpgradeAnalytics.trackInitialRoomUpgradeImpression(
                        propertyCode = propertyCode.getOrDefault(),
                        upsellCardAnalyticsInfo = "Card 1|${it.description}"
                )
            }
        }

        val properties = mutableMapOf<String, Any>().apply {
            this["numberAvailableUpgrades"] =
                    numberOfUpsellRooms.toString() // print "null" instead of 0 in error case
        }
        endGetRoomUpgradeEmbraceMoment(numberOfUpsellRooms, properties)

        actions.addAnalytics()
        if (upgradeCardListItems.isNotEmpty()) {
            updateUpgradeRoomsJobStatus(shouldJobBeRunning = true)
        }
    }

    @Suppress("LongMethod")
    private suspend fun initiateRoomUpgradeModifyFlow(
            oldConfirmation: ReservationConfirmationModel,
            roomUpgrade: RoomUpgradeModel,
            productRateDetails: ProductRateDetailsModel,
            cardPosition: Int
    ) = scope.launch {
        var oldConfirmationNumber =
                oldConfirmation.roomReservationMetadata.first().confirmationNumber
        bookingRepository.createDeepLinkBookingModelForRoomUpgrade(
                confirmationNumber = oldConfirmationNumber
        ).collect {
            when (it) {
                is LoadingState.Success -> {
                    val startDate = dateResolver.dateToString(Date(it.value.search.startDate.getOrDefault())).orEmpty()
                    val endDate = dateResolver.dateToString(Date(it.value.search.endDate.getOrDefault())).orEmpty()
                    val roomModel = roomUpgrade.getRoomProductModel(
                        segments = productRateDetails.rateSegments,
                        startDate = startDate,
                        endDate = endDate
                    )
                    bookingRepository.updateBooking {
                        copy(
                                reservation = this.reservation.copy(
                                        confirmation = this.reservation.confirmation?.copy(
                                                roomUpgradeAnalyticsModel = RoomUpgradeAnalyticsModel(
                                                        cardPosition,
                                                        "Card $cardPosition|${roomUpgrade.description}"
                                                )
                                        )
                                ),
                                roomRate = this.roomRate.copy(
                                        selectedRate = roomModel,
                                        productId = roomUpgrade.productId
                                )
                        )
                    }
                    bookingRepository.saveToDisk(bookingRepository.booking().first())
                    // TODO: part 2 PR - move to genericItem
                    currentState.upgradeCardListItems.forEach { roomUpgradeCardItem ->
                        roomUpgradeCardItem.updateProcessingState(isProcessing = false)
                    }
                    actions.sendEvent(ReservationConfirmationEvents.NavigateToReviewReservation)

                    // TODO: part 2 PR - cancel any existing coroutines collecting on the outcome of this
                    // ^ otherwise we'll spin up a new coroutine on each click, memory suck
                }

                is LoadingState.Error -> {
                    CrashReporter.failTransaction(
                            tag = CrashReporter.CrashReporterConstants.RoomUpgrade.TRANSACTION_MODIFY,
                            reason = "Failed to create BookingModel from existing reservation",
                            properties = roomUpgrade.getEmbracePropertiesMap(
                                    oldConfirmationNumber
                            )
                    )
                    currentState.upgradeCardListItems.forEach { roomUpgradeCardItem ->
                        roomUpgradeCardItem.updateProcessingState(isProcessing = false)
                    }
                    actions.sendEvent(
                            ReservationConfirmationEvents.DisplayErrorMessage(
                                    contentResolver.getString(
                                            R.string.API_ERROR_API_IS_DOWN_MESSAGE
                                    )
                            )
                    )
                }

                is LoadingState.Loading -> {
                    // keep waiting
                }
            }
        }
    }

    /**
     * Starts tracking the Room Upgrade embrace moment.
     */
    private fun startGetRoomUpgradeEmbraceMoment() {
        CrashReporter.startTransaction(
                tag = CrashReporter.CrashReporterConstants.RoomUpgrade.TRANSACTION_FETCH
        )
        CrashReporter.startTransactionTimerProperty(
                CrashReporter.CrashReporterConstants.RoomUpgrade.TRANSACTION_FETCH,
                CrashReporter.CrashReporterConstants.TIMER_SCREEN_LOAD
        )
    }

    /**
     * Finishes tracking of the Room Upgrade embrace moment.
     * @param numberAvailableUpgrades if >= 1, represents the count of available room upgrades
     *                                if 0, that means none are available (success response)
     *                                if null, that means failure response from backend
     */
    private fun endGetRoomUpgradeEmbraceMoment(
            numberAvailableUpgrades: Int?,
            properties: Map<String, Any>
    ) {
        CrashReporter.endTransactionTimerProperty(
                CrashReporter.CrashReporterConstants.RoomUpgrade.TRANSACTION_FETCH,
                CrashReporter.CrashReporterConstants.TIMER_SCREEN_LOAD
        )

        // end reason depends on whether or not there's room upgrades available
        when (numberAvailableUpgrades) {
            null, 0 -> CrashReporter.failTransaction(
                    tag = CrashReporter.CrashReporterConstants.RoomUpgrade.TRANSACTION_FETCH,
                    properties = properties
            )

            else -> CrashReporter.endTransaction(
                    tag = CrashReporter.CrashReporterConstants.RoomUpgrade.TRANSACTION_FETCH,
                    properties = properties
            )
        }
    }

    private fun RoomUpgradeModel.toCardView(index: Int) = RoomUpgradeCardItem(
            model = this,
            contentResolver = contentResolver,
            actions = this@RoomUpgradeNestedViewModel,
            cardPosition = index,
            analytics = roomUpgradeAnalytics
    )

    /**
     * Check if the reservation is eligible for Room Upgrade
     */
    private suspend fun isEligibleForRoomUpgrade(
            booking: BookingModel,
            tripDetails: TripDetailsModel,
            nuaStatus: NUATripStatus?
    ): Boolean {
        val startDate = dateResolver.dateToString(Date(booking.search.startDate.getOrDefault())).orEmpty()
        val endDate = dateResolver.dateToString(Date(booking.search.endDate.getOrDefault())).orEmpty()

        return TripUtils.isEligibleForRoomUpgrade(
                dateResolver = dateResolver,
                startAndEndDates = Pair(startDate, endDate),
                nuaStatus = nuaStatus,
                propertyInfo = actions.getPropertyInfo(bookingModel = booking),
                tripDetail = tripDetails,
                isAuthenticated = isAuthenticated,
                isDTT = DTTUtils.getDTTMigrationStatus(booking.roomRate.uxlMigrationStatusHeader.getOrDefault()),
        )
    }

    /**
     * Creates key value pair(s) for reason why reservation is not eligible for room upgrades.
     * TODO: remove reasons as eligibility rules changes
     */
    private suspend fun getRoomUpgradeInEligibleProperties(
            booking: BookingModel,
            tripDetails: TripDetailsModel,
            confirmationNumber: String?,
            nuaStatus: NUATripStatus?
    ): HashMap<String, Any> {
        val propertyModel = actions.getPropertyInfo(bookingModel = booking)
        val isHotelCurrencyUSD = CurrencyType.USD.name == propertyModel?.currency
        val isUSHotel = Locale.US.country == propertyModel?.countryCode
        val isStandardRate = booking.roomRate.selectedRate?.isStandardRatesRoom().getOrTrue()
        val isCashOnly = !booking.isBookingWithPoints()
        val isSingleRoom = !booking.search.isMultiRoom()
        val isModifiable: Boolean = tripDetails.isModifiable &&
                tripDetails.isTripModifiable(
                        dateResolver.dateToString(
                                Date(booking.search.startDate.getOrDefault())
                        ).orEmpty(),
                        dateResolver.dateToString(
                                Date(booking.search.endDate.getOrDefault())
                        ).orEmpty(),
                        dateResolver
                )

        return hashMapOf<String, Any>().apply {
            this["confirmationNumber"] = confirmationNumber ?: "MISSING"
            this["nuaStatus"] = nuaStatus ?: "MISSING"

            if (!isHotelCurrencyUSD) {
                this["nonUSDCurrency"] = true
            }

            if (!isUSHotel) {
                this["nonUSDHotel"] = true
            }

            if (!isStandardRate) {
                this["notStandardRate"] = true
            }

            if (!isCashOnly) {
                this["notCashOnlyRate"] = true
            }

            if (!isSingleRoom) {
                this["notSingleRoomReservation"] = true
            }

            if (!isModifiable) {
                this["notModifiable"] = true
            }
        }
    }
}

interface RoomUpgradeActions : NestedVMProvider<ReservationConfirmationEvents> {
    fun getCompletedReservation(): BookingModel?
    suspend fun forceRefreshTripDetails(): LoadingState<TripDetailsModel>?
    suspend fun getPropertyInfo(bookingModel: BookingModel): PropertyInfoModel?
    fun addAnalytics()
}
