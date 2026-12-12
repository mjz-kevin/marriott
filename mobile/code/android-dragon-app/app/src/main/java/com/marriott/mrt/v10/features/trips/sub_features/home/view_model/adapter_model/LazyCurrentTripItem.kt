package com.marriott.mrt.v10.features.trips.sub_features.home.view_model.adapter_model

import android.view.View
import androidx.annotation.StringRes
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.withStarted
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.lockframework.v2.model.RoomKey
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.separateEachCharacter
import com.marriott.mrt.v10.core.android_components.MarriottStateGenericItem
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FLAG_RECIPE_C
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatusModel
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.observeNUAStatus
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.DateUtils.isWithin
import com.marriott.mrt.v10.core.util.SonderUtils
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.providers.TripDependencyProvider
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

/**
 * Current Trip Item that lazily loads content in.
 */
data class LazyCurrentTripItem(
        private val confirmationNumber: String,
        private val propertyCode: String,
        private val tripStartDate: String,
        private val tripEndDate: String,
        private val initialForceRefresh: Boolean = false,
        private val dependencies: TripDependencyProvider,
        private val actions: CurrentTripItemActions
) : MarriottStateGenericItem<CurrentTripState>(), TripDependencyProvider by dependencies {

    private val isActive by lazy {
        DateUtils.isActiveTrip(
                dateResolver.genericDateParse(tripStartDate),
                dateResolver.genericDateParse(tripEndDate)
        )
    }

    private val tripDetailsModelState by lazy { tripsRepository.getTripDetails(confirmationNumber) }
    private var nuaStatusModelState: MRTModelState<NUATripStatusModel>? = null
    private var propertyInfo: PropertyInfoModel? = null
    private var lastForceRefresh: Calendar? = null
    private var forceRefreshThreshold: Long = 0
    private var shouldForceRefresh = false

    override fun onItemCreated() {
        super.onItemCreated()
        lifecycleScope.launch {
            withStarted {
                launch {
                    loadPropertyInfo()
                    // Placing the NUA call here so that we're sure propertyInfo is loaded first
                    if (isActive) {
                        nuaStatusModelState = nuaRepository.getTripNUAStatus(
                                confirmationNumber
                        )
                        nuaStatusModelState?.observeNUAStatus()?.collect()
                    }
                }
                launch { loadTripDetails() }
                launch { observeTripUpdates() }
                launch {
                    forceRefreshThreshold = configRepository.config()
                            .first().activeTripDetailsCardForceRefreshThreshold
                }
                launch {
                    showTripsCountDownLabel()
                }
            }
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                if (shouldForceRefresh) {
                    shouldForceRefresh = false
                    forceUpdate()
                }
            }
        }
    }

    override fun buildInitialState() = CurrentTripState(
            tripDates = dateResolver.stayDateFormatter(tripStartDate, tripEndDate),
            propertyCode = propertyCode,
            confirmationNumber = confirmationNumber,
            confirmationNumberContentDescription = contentResolver.getString(
                    R.string.RESERVATION_NUMBER_SHORT_FORMAT,
                    confirmationNumber.separateEachCharacter()
            )
    )

    override fun getItemId(): Int = hashCode()
    override fun hashCode(): Int {
        var result = confirmationNumber.hashCode()
        result = 31 * result + tripStartDate.hashCode()
        result = 31 * result + tripEndDate.hashCode()
        return result
    }

    override fun equals(other: Any?): Boolean {
        return other is LazyCurrentTripItem &&
                other.confirmationNumber == this.confirmationNumber &&
                other.tripStartDate == this.tripStartDate &&
                other.tripEndDate == this.tripEndDate
    }

    override fun getLayoutId(): Int = R.layout.trips_item_lazy_current_trip_10
    override fun getItemActionCallback(): CurrentTripItemActions = actions

    /**
     * Trigger a force update to be hit for this item.
     */
    fun forceUpdate() {
        if (isActive) {
            when (lifecycle.currentState) {
                Lifecycle.State.RESUMED -> {
                    val now = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                    if (lastForceRefresh == null ||
                        lastForceRefresh?.isWithin(now, forceRefreshThreshold) == false
                    ) {
                        lastForceRefresh = now
                        tripDetailsModelState.forceUpdate()
                        nuaStatusModelState?.forceUpdate()
                    }
                }

                else -> shouldForceRefresh = true
            }
        }
    }

    private suspend fun loadPropertyInfo() = propertyRepository.getPropertyInformation(propertyCode)
            .observeProperty().filterTerminalValues().first()
            .value(filterExpired = false)?.let { propertyInfoModel ->
                propertyInfo = propertyInfoModel
                if (dependencies.featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_TRIPS_SONDER_FEATURE)) {
                    updateSonderState(propertyInfoModel)
                }

                updateState {
                    copy(
                            propertyImageURL = propertyInfoModel.getPrimaryImage()?.imageUrl,
                            propertyName = propertyInfoModel.propertyName,
                            propertyCode = propertyInfoModel.propertyCode,
                            propertyHasUniqueLogo = propertyInfoModel.hasUniqueLogo.getOrFalse(),
                            brandCode = propertyInfoModel.brandCode.orEmpty(),
                    )
                }
            }

    private fun updateSonderState(propertyInfo: PropertyInfoModel) {
        val propertyTimeZone = propertyInfo.timeZone ?: TimeZone.getDefault()
        val isSonderStay = TripUtils.isBrandSonder(propertyInfo)
        val isSonderUpcomingStay = isSonderStay && TripUtils.isSonderUpcomingStay(
                tripStartDate = tripStartDate,
                dateResolver = dateResolver,
                propertyTimeZone = propertyTimeZone,
        )
        val isSonderCurrentStay = isSonderStay && TripUtils.isSonderCurrentStay(
                tripStartDate = tripStartDate,
                tripEndDate = tripEndDate,
                dateResolver = dateResolver,
                propertyTimeZone = propertyTimeZone
        )

        updateState {
            copy(
                    isSonderUpcomingStay = isSonderUpcomingStay,
                    isSonderCurrentStay = isSonderCurrentStay,
            )
        }
    }

    private suspend fun loadTripDetails() {
        if (!isActive) return

        val forceRefresh = initialForceRefresh || shouldForceRefresh
        shouldForceRefresh = false

        combine(
                tripDetailsModelState.observeTripDetails(
                        forceRefresh
                ).filterTerminalValues().distinctUntilChanged(),
                mobileKeyRepository.keyForConfirmationNumberFlow(confirmationNumber)
        ) { tripDetails, mobileKey ->
            Pair(tripDetails, mobileKey)
        }.collect {
            if (it.first.isError) {
                lastForceRefresh = null
            }

            val tripDetails = it.first.value(filterExpired = false) ?: return@collect
            val roomKey = it.second
            val checkInVisibility = getCheckInVisibility(tripDetails.stayStatus, tripDetails.status)
            val checkInResId = if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_CHECK_IN_REFRESH_FEATURE)) {
                R.string.STAY_CHECK_IN_REFRESH_BUTTON_TITLE
            } else {
                R.string.CHECK_IN_ACTION
            }
            val doorKeyVisibility = getDoorKeyVisibility(roomKey)
            val checkOutVisibility = getCheckOutVisibility(
                    tripDetails.stayStatus,
                    tripDetails.status
            )

            //TODO: APP-38919 - Take a look at this logic and determine if it is the optimal approach
            val sonderUrl = if (dependencies.featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_TRIPS_SONDER_FEATURE
                )
            ) {
                SonderUtils.createPreArrivalUrl(
                        confirmationNumber = confirmationNumber,
                        firstName = tripDetails.primaryGuestInfo.firstName,
                        lastName = tripDetails.primaryGuestInfo.lastName,
                        checkInDate = tripStartDate,
                ).orEmpty()
            } else {
                ""
            }

            updateState {
                copy(
                        isCheckInVisible = checkInVisibility,
                        checkInRowResId = checkInResId,
                        isUnlockDoorVisible = doorKeyVisibility,
                        isCheckOutVisible = checkOutVisibility,
                        sonderUrl = sonderUrl
                )
            }
        }
    }

    private suspend fun observeTripUpdates() {
        val isReservationRepositoryFeatureEnabled =
            dependencies.featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_TRIP_UPDATES_RESERVATION_REPOSITORY_FEATURE
            )
        val isDttRecipeCEnabled = dependencies.featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED,
            FLAG_RECIPE_C
        )

        val unreadTripUpdateFlow =
            if (isReservationRepositoryFeatureEnabled && isDttRecipeCEnabled) {
                reservationRepository.hasUnreadReservationUpdate(
                    confirmationNumber = confirmationNumber
                )
            } else {
                tripsRepository.hasUnreadTripUpdate(confirmationNumber)
            }

        unreadTripUpdateFlow.distinctUntilChanged().collect { hasUpdate ->
            updateState {
                copy(hasTripUpdate = hasUpdate)
            }
        }
    }

    /**
     * Returns whether check in cta should be displayed
     */
    private fun getCheckInVisibility(stayStatus: StayStatus?, status: Status?) =
            status == Status.CHECK_IN_ELIGIBLE && stayStatus != StayStatus.PHYSICAL_CHECKED_IN

    /**
     * Returns whether unlock door cta should be displayed
     */
    private fun getDoorKeyVisibility(keyModel: RoomKey? = null) = keyModel != null

    /**
     * Returns whether check out cta should be displayed
     */
    private fun getCheckOutVisibility(stayStatus: StayStatus?, status: Status?) =
            status == Status.CHECK_OUT_ELIGIBLE && stayStatus != StayStatus.PHYSICAL_CHECKED_OUT

    private suspend fun showTripsCountDownLabel() {
        if (featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_ACTIVE_TRIPS_CARD_COUNT_DOWN
            )
        ) {
            updateState {
                copy(
                        tripsCountDownLabel = tripsContentProvider.getTripsCountDownLabel(
                                tripStartDate
                        )
                )
            }
        }
    }
}

/**
 * Actions for Current Trips
 */
interface CurrentTripItemActions : GenericItemActionCallback {
    fun onCurrentTripItemClicked(confirmationNumber: String)
    fun onTripAlertClicked(confirmationNumber: String)
    fun onCheckInClicked(confirmationNumber: String)
    fun onUnlockDoorClicked(confirmationNumber: String)
    fun onCheckOutClicked(confirmationNumber: String)
    fun onSonderCurrentStayClicked(sonderUrl: String)
    fun onSonderUpcomingStayClicked(confirmationNumber: String)
}

/**
 * State for the Current Trip Item
 */
data class CurrentTripState(
        val tripDates: String,
        val propertyCode: String,
        val confirmationNumber: String,
        val confirmationNumberContentDescription: String,
        val propertyImageURL: String? = null,
        val tripDatesContentDescription: String = "",
        val brandCode: String? = null,
        val propertyName: String? = null,
        val propertyHasUniqueLogo: Boolean? = null,
        val hasTripUpdate: Boolean = false,
        val isCheckInVisible: Boolean? = null,
        @StringRes val checkInRowResId: Int = R.string.CHECK_IN_ACTION,
        val isUnlockDoorVisible: Boolean? = null,
        val isCheckOutVisible: Boolean? = null,
        val isSonderUpcomingStay: Boolean? = null,
        val isSonderCurrentStay: Boolean? = null,
        val sonderUrl: String = "",
        val alertCount: Int = 0,
        val tripsCountDownLabel: String? = null
) {
    fun isCheckInRowVisible(): Int = if (isCheckInVisible != true) View.GONE else View.VISIBLE
    fun isUnlockDoorRowVisible(): Int = if (isUnlockDoorVisible != true) View.GONE else View.VISIBLE
    fun isCheckOutRowVisible(): Int = if (isCheckOutVisible != true) View.GONE else View.VISIBLE
    fun isSonderUpcomingStayVisible(): Int = if (isSonderUpcomingStay != true) View.GONE else View.VISIBLE
    fun isSonderCurrentStayVisible(): Int = if (isSonderCurrentStay != true || sonderUrl.isEmpty()) View.GONE else View.VISIBLE
}
