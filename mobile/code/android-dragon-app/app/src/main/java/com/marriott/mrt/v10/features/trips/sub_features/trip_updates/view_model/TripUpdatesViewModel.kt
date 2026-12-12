package com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.joinWithNewLines
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FLAG_RECIPE_C
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus.ELIGIBLE
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus.PENDING
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatusModel
import com.marriott.mrt.v10.core.persistence.models.trips.OrderModel
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdateType
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.persistence.models.trips.hasUnreadUpdates
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.NUARepository
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.observeNUAStatus
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.ReservationRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeOrderDetails
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.trips.common.InfoTripUpdateMessage
import com.marriott.mrt.v10.features.trips.common.LateCheckOutUpdateMessage
import com.marriott.mrt.v10.features.trips.common.MobileKeyUpdateMessage
import com.marriott.mrt.v10.features.trips.common.NUATripUpdateMessage
import com.marriott.mrt.v10.features.trips.common.extensions.toTripDetails
import com.marriott.mrt.v10.features.trips.common.extensions.toTripModel
import com.marriott.mrt.v10.features.trips.common.toTripUpdateMessage
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view_model.TripUpdatesEvents.DisplayFullScreenProgressLoader
import com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view_model.TripUpdatesEvents.DisplayToast
import com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view_model.TripUpdatesEvents.NavigateBack
import com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view_model.TripUpdatesEvents.NavigateToMobileKeyTutorial
import com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view_model.TripUpdatesEvents.NavigateToNUAModify
import com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view_model.TripUpdatesEvents.NavigateToNUARequest
import com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view_model.TripUpdatesEvents.NavigateToSharedMobileKeys
import com.marriott.mrt.v10.model.property.MESSAGE_KEY
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyMessagesModel
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TripUpdatesViewModel @Inject constructor(
        private val tripsRepository: TripsRepository,
        private val reservationRepository: ReservationRepository,
        private val propertyRepository: PropertyRepository,
        private val userRepository: UserRepository,
        private val nuaRepository: NUARepository,
        private val tripUpdatesAnalytics: TripUpdatesAnalytics,
        private val dateResolver: MRTDateResolver,
        private val contentResolver: MRTContentResolver,
        private val tripsContentProvider: TripsContentProvider,
        private val applicationScope: CoroutineScope,
        private val featureFlagRepository: FeatureFlagRepository
) : MarriottBaseViewModel<TripUpdatesState, TripUpdatesEvents>() {

    private var propertyInfo: PropertyInfoModel? = null
    private var propertyPolicies: PropertyPoliciesModel? = null
    private var propertyMessageModel: PropertyMessagesModel? = null
    private var tripDetailsModel: TripDetailsModel? = null
    private var tripDetailsModelState: MRTCustomerModelState<TripDetailsModel>? = null
    private var orderModel: OrderModel? = null
    private var orderDetailsModelState: MRTCustomerModelState<OrderModel>? = null
    private var userRewards: UserRewardsModel? = null
    private var trip: Trip? = null
    private var tripId: String? = null
    private var nuaTripStatusModel: NUATripStatusModel? = null
    private var nuaStatusModelState: MRTModelState<NUATripStatusModel>? = null
    private var isFromCancelNUA: Boolean = false
    private var isFromPush: Boolean = false
    private var shouldRefresh: Boolean = false
    private var isReservationRepositoryFeatureEnabled = false
    private var isDttRecipeCEnabled = false

    override fun buildInitialState(): TripUpdatesState = TripUpdatesState()

    fun onTripUpdateClicked(item: TripUpdateItem) {
        item.buttonTitleRes?.let { buttonTextRes ->
            when (buttonTextRes) {
                R.string.LEARN_MORE, R.string.MOBILE_KEY_STAY_LEARN_MORE_BUTTON -> {
                    sendEvent(NavigateToMobileKeyTutorial)
                    tripUpdatesAnalytics.trackMessageCTAClicks(TripUpdatesAnalytics.LEARN_MORE)
                }

                R.string.MOBILE_KEY_STATIC_SHARE_LINK_TITLE -> trip?.let {
                    sendEvent(NavigateToSharedMobileKeys(it.confirmationNumber))
                    tripUpdatesAnalytics.trackMessageCTAClicks(TripUpdatesAnalytics.START_SHARING)
                }

                R.string.SNA_STATUS_BUTTON_ELIGIBLE -> {
                    nuaButtonSelected()
                    tripUpdatesAnalytics.trackMessageCTAClicks(TripUpdatesAnalytics.REQUEST_NUA)
                }

                R.string.SNA_STATUS_BUTTON_PENDING -> {
                    nuaButtonSelected()
                    tripUpdatesAnalytics.trackMessageCTAClicks(TripUpdatesAnalytics.EDIT_REQUEST)
                }

                else -> {}
            }
            viewModelScope.launch {
                if (isReservationRepositoryFeatureEnabled()) {
                    reservationRepository.setReadForReservationUpdateType(
                        tripId.orEmpty(),
                        item.tripUpdateType
                    )
                } else {
                    tripsRepository.setReadForTripUpdateType(tripId.orEmpty(), item.tripUpdateType)
                }
            }
        }
    }

    fun init(confirmationCode: String, fromPush: Boolean) {
        isFromPush = fromPush
        if (tripId == confirmationCode) {
            if (isFromPush) {
                refreshUpdates()
            }
            return
        }
        tripId = confirmationCode
        viewModelScope.launch {
            isReservationRepositoryFeatureEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_TRIP_UPDATES_RESERVATION_REPOSITORY_FEATURE,
            )
            isDttRecipeCEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED,
                    FLAG_RECIPE_C
            )
            initTripUpdates(confirmationCode)
        }
    }

    private suspend fun initTripUpdates(confirmationCode: String) {
        if (isReservationRepositoryFeatureEnabled()) {
            observeOrderDetails(confirmationCode)
        } else {
            val tripDeferred = viewModelScope.async {
                tripsRepository.getTrips(
                        status = TripStatus.ACTIVE
                ).observeTrips().filterTerminalValues().first()
            }
            trip = tripDeferred.await()
                    .value()?.getTripById(confirmationCode)
            fetchPropertyAndUserData()
            getNUAStatus()
            buildHotelMessages()
            observeTripDetails(confirmationCode)
        }
    }

    private suspend fun fetchPropertyAndUserData() {
        val userRewardsDeferred = viewModelScope.async {
            userRepository.rewards.observeUser().filterTerminalValues().first()
        }
            trip?.let {
            val propertyInfoDeferred = viewModelScope.async {
                    propertyRepository.getPropertyInformation(
                            it.propertyCode
                ).observeProperty().filterTerminalValues().first()
                        .value(filterExpired = false)
                }
            val propertyMessageDeferred = viewModelScope.async {
                    propertyRepository.getMessages(
                            it.propertyCode
                ).observeProperty().filterTerminalValues().first()
                        .value(filterExpired = false)
                }
                propertyInfo = propertyInfoDeferred.await()
                propertyMessageModel = propertyMessageDeferred.await()
                updateState {
                    copy(
                            propertyName = propertyInfo?.propertyName,
                            brandCode = propertyInfo?.brandCode
                    )
                }
            }
            userRewards = userRewardsDeferred.await().value(filterExpired = false)
    }

    fun navigateBack() {
        sendEvent(NavigateBack)
    }

    /**
     * Function to request a refresh of NUA.
     * When DTT is enabled, we should force refresh trip details when
     * refreshing NUA to get the latest revision numbers.
     */
    fun refreshNUA() {
        nuaStatusModelState?.forceUpdate()
        tripDetailsModelState?.forceUpdate()
        orderDetailsModelState?.forceUpdate()
    }

    /**
     * Refresh the alerts by making force refreshing NUA & Trip Details
     *
     * @param setUpdatesToRead - remove the unread indicator from existing unread updates
     */
    fun refreshUpdates(setUpdatesToRead: Boolean = false) = viewModelScope.launch {
        updateState { copy(loading = true) }
        nuaStatusModelState?.forceUpdate()
        //Check if there are currently any unread updates
        if (setUpdatesToRead && tripDetailsModel?.hasUnreadUpdates() == true) {
            /*
             * There is at least one unread update, mark them as read before force refreshing.
             * Setting [shouldRefresh] to true so force refresh can be done after the collection
             * of the [isRead] flag update to prevent race condition of the DAO update and the
             * force refresh.
             */
            shouldRefresh = true
            tripId?.let {
                if (isReservationRepositoryFeatureEnabled()) {
                    reservationRepository.setReservationUpdatesRead(confirmationNumber = it)
                } else {
                    tripsRepository.setTripUpdatesRead(confirmationNumber = it)
                }
            }
        } else {
            // No unread updates or setUpdatesToRead is false, force refresh.
            orderDetailsModelState?.forceUpdate()
            tripDetailsModelState?.forceUpdate()
        }
    }

    /**
     * Function to request we cancel our existing NUA request
     */
    fun cancelNUARequest() = viewModelScope.launch {
        tripId?.let {
            val propertyCode = propertyInfo?.propertyCode ?: return@launch
            sendEvent(DisplayFullScreenProgressLoader(true))
            val nuaCancelResult = nuaRepository.cancelNUARequest(
                    tripId = it,
                    propertyId = propertyCode
            )
            if (nuaCancelResult.isSuccess) {
                isFromCancelNUA = true
                refreshNUA()
            } else {
                sendEvent(DisplayFullScreenProgressLoader(false))
                sendEvent(DisplayToast(contentResolver.getString(R.string.SNA_CANCEL_FAILURE)))
            }
        }
    }

    /**
     * Function to request we edit our existing NUA request
     */
    fun editNUARequest() = tripId?.let {
        sendEvent(NavigateToNUARequest(it, true))
    }

    fun setUpdatesToRead() = applicationScope.launch {
        val tripId = tripId ?: return@launch
        if (isReservationRepositoryFeatureEnabled()) {
            reservationRepository.setReservationUpdatesRead(confirmationNumber = tripId)
        } else {
        tripsRepository.setTripUpdatesRead(confirmationNumber = tripId)
    }
    }

    fun onHotelMessagesClicked() {
        tripUpdatesAnalytics.trackMessageCTAClicks(TripUpdatesAnalytics.HOTEL_MESSAGES)
        currentState.hotelMessages?.let {
            sendEvent(TripUpdatesEvents.DisplayHotelMessages(it))
        }
    }

    private fun observeTripDetails(confirmationCode: String) = viewModelScope.launch {
        tripDetailsModelState = tripsRepository.getTripDetails(confirmationCode)
        tripDetailsModelState?.observeTripDetails(
                forceRefresh = isFromPush
        )?.filterTerminalValues()?.collect {
            tripDetailsModel = it.value()
            processTripDetails()
        }
    }

    private fun observeOrderDetails(confirmationCode: String) = viewModelScope.launch {
        orderDetailsModelState = reservationRepository.getOrderDetails(confirmationCode)
        orderDetailsModelState?.observeOrderDetails()?.filterTerminalValues()
                ?.collect { orderDetailsLoadingState ->
                    orderModel = orderDetailsLoadingState.value()
                    trip = orderModel?.toTripModel()
                    fetchPropertyAndUserData()

                    getNUAStatus()
                    buildHotelMessages()

                    tripDetailsModel = orderModel?.toTripDetails()
                    processTripDetails()
                }
    }

    private suspend fun processTripDetails() {
            tripDetailsModel?.updates?.let { updates ->
                val updateTypes = updates.keys
                if (updateTypes.contains(TripUpdateType.LATE_CHECK_OUT) &&
                    propertyPolicies == null
                ) {
                    propertyPolicies = propertyRepository.getPolicyInformation(
                            trip?.propertyCode.orEmpty()
                    ).observeProperty().filterTerminalValues().first().value(
                            filterExpired = false
                    )
                }
            }

            buildUpdateTiles()

            if (shouldRefresh) {
                shouldRefresh = false
            orderDetailsModelState?.forceUpdate()
                tripDetailsModelState?.forceUpdate()
            }
            updateState { copy(loading = false) }
        }

    private fun getNUAStatus() = viewModelScope.launch {
        val trip = trip ?: return@launch
        nuaStatusModelState = nuaRepository.getTripNUAStatus(
                trip.confirmationNumber
        )
        nuaStatusModelState?.observeNUAStatus(
                forceRefresh = isFromPush
        )?.filterTerminalValues()?.collect {
            nuaTripStatusModel = it.value()
            if (isFromCancelNUA) {
                //We are here because we called ForceUpdate after cancelling NUA
                sendEvent(DisplayFullScreenProgressLoader(false))
                if (it.isSuccess) {
                    sendEvent(DisplayToast(contentResolver.getString(R.string.SNA_CANCEL_SUCCESS)))
                }
            }
            isFromCancelNUA = false
        }
    }

    private fun buildHotelMessages() {
        val messages = propertyMessageModel?.propertyMessages?.filter {
            it.categories.any { category ->
                MESSAGE_KEY.equals(category.code, true)
            } && it.message.isNotEmpty()
        }?.map { it.message }

        if (!messages.isNullOrEmpty()) {
            updateState {
                copy(
                        hotelMessages = messages.joinWithNewLines(2),
                        isHotelMessagesVisible = true
                )
            }
        }
    }

    private fun buildUpdateTiles() {
        val tripDetails = tripDetailsModel ?: return

        if (tripDetails.updates.isEmpty()) {
            updateState { copy(listItems = emptyList()) }
            return
        }
        val updateItems: List<TripUpdateItem> = tripDetails.updates.values.mapNotNull { update ->
            val updateMessage = update.tripUpdate.toTripUpdateMessage()
            //Display rewards level branding if message is level specific.
            val levelType =
                    userRewards?.currentLevelType.takeIf { updateMessage.isMemberLevelUpdate() }

            var title = ""
            var description = ""

            when (updateMessage) {
                is InfoTripUpdateMessage -> {
                    title = updateMessage.title(contentResolver)
                    description = updateMessage.description(contentResolver)
                }

                is MobileKeyUpdateMessage -> {
                    title = updateMessage.title(contentResolver)
                    description = updateMessage.description(contentResolver)
                }

                is LateCheckOutUpdateMessage -> {
                    val trip = trip ?: return@mapNotNull null
                    val propertyPolicies = propertyPolicies ?: return@mapNotNull null
                    title = updateMessage.title(
                            contentResolver = contentResolver,
                            dateResolver = dateResolver,
                            propertyPolicies = propertyPolicies
                    )
                    description = updateMessage.description(
                            contentResolver = contentResolver,
                            dateResolver = dateResolver,
                            trip = trip,
                            tripDetailsModel = tripDetails,
                            propertyPolicies = propertyPolicies
                    )
                }

                is NUATripUpdateMessage -> {
                    title = updateMessage.title(contentResolver)
                    description = updateMessage.description(
                            contentResolver
                    )
                }
            }

            TripUpdateItem(
                    title = title,
                    description = description,
                    iconRes = updateMessage.iconRes(),
                    tripUpdateType = update.tripUpdate.type,
                    brandCode = propertyInfo?.brandCode,
                    isRead = update.isRead,
                    buttonTitleRes = updateMessage.buttonRes(),
                    memberLevelType = levelType
            )
        }

        updateState { copy(listItems = updateItems) }
    }

    private fun nuaButtonSelected() = nuaTripStatusModel?.let {
        when (it.status) {
            ELIGIBLE -> tripId?.let { confirmationNumber ->
                sendEvent(NavigateToNUARequest(confirmationNumber))
            } ?: run { logInvalidNuaState() }
            PENDING -> {
                val nuaAlertText = trip?.startDate?.let { startDate ->
                    tripsContentProvider.getUnableToModifyReservationTextForNUA(
                            nuaStatus = PENDING,
                            propertyTimezone = propertyInfo?.timeZone,
                            startDateString = startDate
                    )
                }
                if (nuaAlertText.isNullOrEmpty()) {
                    sendEvent(NavigateToNUAModify(brandCode = propertyInfo?.brandCode))
                } else {
                    sendEvent(TripUpdatesEvents.DisplayError(nuaAlertText))
                }
            }
            else -> logInvalidNuaState()
        }
    }

    private fun logInvalidNuaState() {
        CrashReporter.logWarning(
                title = "Trip Updates - NUA",
                message = "Reached Invalid State - Trip: $tripId NUA: ${nuaTripStatusModel?.status}"
        )
    }

    private fun isReservationRepositoryFeatureEnabled() =
            isReservationRepositoryFeatureEnabled && isDttRecipeCEnabled

}
