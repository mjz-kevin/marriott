package com.marriott.mrt.v10.features.trips.sub_features.home.view_model.adapter_model

import android.view.View
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.mobile_key.MobileKeyStatus
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKey
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKeyDetailsModel
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKeysModel
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.shared_key.observeSharedKeyDetailsList
import com.marriott.mrt.v10.core.repositories.shared_key.observeSharedKeys
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.DateUtils.isWithin
import com.marriott.mrt.v10.core.util.DeviceUtils.px
import com.marriott.mrt.v10.core.util.diffUtil
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.trips.common.adapter_model.BorderedMessageTileItem
import com.marriott.mrt.v10.features.trips.common.adapter_model.InfoMessageTileAction
import com.marriott.mrt.v10.features.trips.common.adapter_model.InfoMessageTileItem
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.CurrentTripsTabEvents
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.TripLookUpActions
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.TripsTabEvents
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.TripsViewModel
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.providers.CurrentTripsTabDependencyProvider
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.providers.SharedKeyDependencyProvider
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.providers.TripDependencyProvider
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

/**
 * Current Trips Tab will list all Active, upcoming and future Trips for a signed in user in
 * chronological order.
 */
data class CurrentTripsTabItem(
        override val tripsContentProvider: TripsContentProvider,
        val dependencies: CurrentTripsTabDependencyProvider,
) : TripsTabItem(),
    TripDependencyProvider,
    InfoMessageTileAction,
    CurrentTripItemActions,
    TripLookUpActions,
    SharedKeyDependencyProvider,
    SharedKeyActiveCardItemActions,
    CurrentTripsTabDependencyProvider by dependencies {

    private val tag: String by lazy { this.javaClass.simpleName }

    private var activeTripsModelState: MRTCustomerModelState<TripsModel>? = null
    private var recipientSharedKeysModelState: MRTModelState<RecipientSharedKeysModel>? = null

    private var recipientSharedKeys: MutableList<RecipientSharedKey> = mutableListOf()

    private var sharedKeyItems = emptyList<GenericItem>()
    private var currentTripsItems = emptyList<GenericItem>()

    private var shouldForceRefreshSharedKeyDetails: Boolean = false
    private var shouldForceRefreshTripDetails: Boolean = false

    private var initialRefreshTime: Calendar? = null
    private var forceRefreshThreshold: Long = 0
    private var refreshCount: Int = 0

    companion object {
        private const val REFRESH_LIMIT = 3
        private const val INFO_MSG_EMPTY_TRIP_MARGIN = 4
    }

    override fun onItemCreated() {
        super.onItemCreated()
        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.CREATED) {
                loadActiveTrips()
                loadSharedKeys()
                forceRefreshThreshold =
                        configRepository.config().first().currentTripsTabForceRefreshThreshold
            }
        }
    }

    override fun buildInitialState(): TripsTabState = TripsTabState(
            tripsList = List(tripsTabSkeletonCount) {
                SkeletonLoaderItem(
                        screenLayoutId = R.layout.trips_item_trips_landing_skeleton_view_10
                )
            }
    )

    /**
     * Refresh will throttle the number of force refreshes that can be performed.
     * This function is called when user pulls down to refresh.
     * We allow force refresh to Active Trips up to [REFRESH_LIMIT] times
     * within the [forceRefreshThreshold] limit.
     * If the trips call is failing, throttling will not occur.
     */
    override fun refresh() {
        val now = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        if (initialRefreshTime == null || initialRefreshTime?.isWithin(
                    now, forceRefreshThreshold
            ) == false
        ) {
            refreshCount = 0
            initialRefreshTime = now
        }

        if (refreshCount < REFRESH_LIMIT) {
            forceRefreshActiveTrips()
            refreshCount++
        } else {
            forceRefreshTripItems()
        }
        shouldForceRefreshSharedKeyDetails = true
        recipientSharedKeysModelState?.forceUpdate()
    }

    override fun onClickInfo() {
        sendEvent(CurrentTripsTabEvents.OnClickMissingUpcomingTripInfo)
    }

    override fun onCurrentTripItemClicked(confirmationNumber: String) {
        sendEvent(CurrentTripsTabEvents.CurrentTripItemClicked(confirmationNumber))
    }

    override fun onCheckInClicked(confirmationNumber: String) {
        sendEvent(CurrentTripsTabEvents.CheckInClicked(confirmationNumber))
    }

    override fun onUnlockDoorClicked(confirmationNumber: String) {
        sendEvent(CurrentTripsTabEvents.UnlockDoorClicked(confirmationNumber))
    }

    override fun onCheckOutClicked(confirmationNumber: String) {
        sendEvent(CurrentTripsTabEvents.CheckOutClicked(confirmationNumber))
    }

    override fun onSonderCurrentStayClicked(sonderUrl: String) {
        sendEvent(CurrentTripsTabEvents.OnSonderCurrentStayClicked(url = sonderUrl))
    }

    override fun onSonderUpcomingStayClicked(confirmationNumber: String) {
        sendEvent(CurrentTripsTabEvents.OnSonderUpcomingStayClicked(confirmationNumber = confirmationNumber))
    }

    override fun onTripAlertClicked(confirmationNumber: String) {
        sendEvent(CurrentTripsTabEvents.OnClickTripAlerts(confirmationNumber))
    }

    override fun onMissingTripLinkClicked(tripsTabPosition: Int) {
        sendEvent(CurrentTripsTabEvents.OnActiveTripMissingClicked)
    }

    override fun onSharedKeyShowIdInfoClicked(brandCode: String) {
        sendEvent(CurrentTripsTabEvents.OnSharedKeyShowIdInfoClicked(brandCode = brandCode))
    }

    override fun onSharedKeyClicked(confirmationNumber: String, sharedKeyToken: String) {
        sendEvent(
                CurrentTripsTabEvents.OnSharedKeyClicked(
                        confirmationNumber = confirmationNumber,
                        sharedKeyToken = sharedKeyToken
                )
        )
    }

    override fun onSharedKeyHotelDetailsClicked(propertyCode: String) {
        sendEvent(CurrentTripsTabEvents.OnSharedKeyHotelDetailsClicked(propertyCode = propertyCode))
    }

    /**
     * Force refreshes shared key details when coming from SMK push notification.
     */
    fun setFromPushNotification() {
        shouldForceRefreshSharedKeyDetails = true
    }

    fun forceRefreshActiveTrips() {
        shouldForceRefreshTripDetails = true
        activeTripsModelState?.forceUpdate()
    }

    private fun forceRefreshTripItems() {
        currentState.tripsList.filterIsInstance<LazyCurrentTripItem>().forEach {
            it.forceUpdate()
        }
        sendEvent(TripsTabEvents.OnUpdateComplete)
    }

    private fun emptyTripsTile(hasSharedKeys: Boolean): EmptyTripsItem {
        val mainContentVisibility = if (hasSharedKeys) {
            View.GONE
        } else {
            View.VISIBLE
        }

        return EmptyTripsItem(
                tripsTabPosition = TripsViewModel.CURRENT_TAB_POSITION,
                mainTextResourceId = R.string.TRIPS_PAGE_WHEN_YOU_DO_LABEL,
                guidelineMargin = INFO_MSG_EMPTY_TRIP_MARGIN.px(),
                mainContentVisibility = mainContentVisibility,
                actions = this@CurrentTripsTabItem
        )
    }

    /**
     * Loads data needed to build active trip cards then updates the UI. When the user has active
     * trips, we also load trip details and property info data before emitting a UI update.
     */
    private fun loadActiveTrips() = lifecycleScope.launch {
        activeTripsModelState = tripsRepository.getTrips(TripStatus.ACTIVE)
        activeTripsModelState?.observeTrips()?.filterTerminalValues()?.collect { currentTrips ->
            val trips = currentTrips.value(filterExpired = false)?.trips
            when (currentTrips) {
                is LoadingState.Success -> {
                    TLogger.d(tag, "Successfully loaded active trips...")
                    if (trips?.size == 0 && sharedKeyRepository.getPendingSharedKeyCount() > 0) {
                        deletePendingSharedKey()
                    }
                }

                else -> {
                    TLogger.d(
                            tag,
                            "Error loading current trips: ${currentTrips.getApiError()?.message}"
                    )
                    initialRefreshTime = null
                    sendEvent(
                            TripsTabEvents.OnErrorEncountered(
                                    currentTrips.getApiError()?.message
                                            .getOrDefault(
                                                    contentResolver.getString(
                                                            R.string.API_ERROR_API_IS_DOWN_MESSAGE
                                                    )
                                            )
                            )
                    )
                }
            }
            buildCurrentTripsTab(trips.orEmpty())
        }
    }

    /**
     * This function is responsible for deleting the shared keys
     */
    private suspend fun deletePendingSharedKey() {
        sharedKeyRepository.deletePendingShareKeyInviteModels()
    }

    /**
     * Builds current trips tab items and updates UI.
     *
     * @param trips the active trips model.
     */
    private fun buildCurrentTripsTab(trips: List<Trip>) {
        // Build out current trips tab items
        val currentTripCardItems: MutableList<GenericItem> =
                trips.sortedBy { it.startDate }.map {
                    LazyCurrentTripItem(
                            confirmationNumber = it.confirmationNumber,
                            propertyCode = it.propertyCode,
                            tripStartDate = it.startDate,
                            tripEndDate = it.endDate,
                            initialForceRefresh = shouldForceRefreshTripDetails,
                            dependencies = this@CurrentTripsTabItem,
                            actions = this@CurrentTripsTabItem
                    )
                }.toMutableList()

        if (currentTripCardItems.isNotEmpty()) {
            currentTripCardItems.add(
                    0,
                    InfoMessageTileItem(
                            titleRes = R.string.TRIPS_MISSING_A_TRIP_LABEL,
                            actions = this@CurrentTripsTabItem
                    )
            )
        }
        currentTripsItems = currentTripCardItems
        updateCurrentTripsList()
        if (shouldForceRefreshTripDetails) {
            shouldForceRefreshTripDetails = false
            forceRefreshTripItems()
        } else {
            sendEvent(TripsTabEvents.OnUpdateComplete)
        }
    }

    private fun loadSharedKeys() = lifecycleScope.launch {
        if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MOBILE_KEY_SHARE_RECIPIENT_FLOW)) {
            val rewardsNumber = userRepository.rewards
                    .observeUser()
                    .filterTerminalValues()
                    .first()
                    .value()?.rewardsNumber

            recipientSharedKeysModelState = sharedKeyRepository.getRecipientSharedKeys()
            recipientSharedKeysModelState?.observeSharedKeys()?.filterTerminalValues()
                    ?.collectLatest { loadingState ->
                        when (loadingState) {
                            is LoadingState.Success -> {
                                TLogger.d(tag, "Successfully loaded shared keys...")
                                recipientSharedKeys =
                                        loadingState.value.sharedKeys as MutableList<RecipientSharedKey>
                                getSharedKeyDetails(rewardsNumber.orEmpty(), loadingState.value)
                            }

                            else -> {
                                TLogger.d(
                                        tag,
                                        "Error loading shared keys: ${loadingState.getApiError()?.message}"
                                )
                                loadingState.value()?.let {
                                    // the existing model will be returned with the error if it's not expired
                                    // AND this wasn't triggered by force refresh, e.g. initial page load
                                    // failed due to poor connectivity but the db has non-expired trips.
                                    if (sharedKeyItems.isEmpty()) {
                                        // avoids updating UI when sharedKeyItems have already been set
                                        recipientSharedKeys =
                                                it.sharedKeys as MutableList<RecipientSharedKey>
                                        getSharedKeyDetails(rewardsNumber.orEmpty(), it)
                                    }
                                }
                            }
                        }
                    }
        }
    }

    /**
     * Loads details for recipient shared keys then updates UI.
     */
    private suspend fun getSharedKeyDetails(
            rewardsNumber: String,
            recipientSharedKeysModel: RecipientSharedKeysModel
    ) {
        sharedKeyRepository.getRecipientSharedKeyDetails(
                rewardsNumber = rewardsNumber,
                recipientSharedKeys = recipientSharedKeysModel
        ).observeSharedKeyDetailsList(forceRefresh = shouldForceRefreshSharedKeyDetails)
                .filterTerminalValues()
                .collect { sharedKeyDetailsLoadingState ->
                    when (sharedKeyDetailsLoadingState) {
                        is LoadingState.Success -> {
                            TLogger.d(tag, "Successfully loaded shared key details...")
                            buildSharedKeyTiles(sharedKeyDetailsLoadingState.value().orEmpty())
                            shouldForceRefreshSharedKeyDetails = false
                        }

                        else -> {
                            TLogger.d(
                                    tag,
                                    "Error loading shared key details: ${sharedKeyDetailsLoadingState.getApiError()?.message}"
                            )
                        }
                    }
                }
    }

    private fun buildSharedKeyTiles(sharedKeyDetails: List<RecipientSharedKeyDetailsModel>) {
        //Filter out the sharedKeys not sent by API in sharedKeyDetails.
        //API may fail if the roomNumber is changed.
        val sharedKeys = recipientSharedKeys.filter { sharedKey ->
            sharedKey.sharedKeyToken in sharedKeyDetails.map { it.sharedKeyToken }
        }
        val invalidTokens = recipientSharedKeys.minus(sharedKeys.toSet())
        recipientSharedKeys.removeAll(invalidTokens)
        val orderBySharedToken = sharedKeys.withIndex()
                .associate { (index, it) -> it.sharedKeyToken to index }
        val activeKeysTiles = mutableListOf<GenericItem>()
        val messageTiles = mutableListOf<GenericItem>()

        sharedKeyDetails.sortedBy { orderBySharedToken[it.sharedKeyToken] }
                .mapIndexedNotNull { index, detail ->
                    when {
                        detail.isSharedKeyActiveCard -> {
                            val sharedKey = sharedKeys[index]
                            val idValidationRequired = detail.isPhotoIdRequired &&
                                    (detail.digitalKeyStatus == MobileKeyStatus.NO_SKIP || detail.digitalKeyStatus == MobileKeyStatus.KEY_REQUESTED)
                            activeKeysTiles += LazySharedKeyActiveCardItem(
                                    sharedKeyToken = sharedKey.sharedKeyToken,
                                    confirmationNumber = sharedKey.tripId,
                                    startDate = sharedKey.startDate,
                                    endDate = sharedKey.endDate,
                                    roomNumber = detail.roomNumber,
                                    isRoomNumberHidden = detail.isRoomNumberHidden,
                                    propertyCode = sharedKey.propertyCode,
                                    displayShowYourId = idValidationRequired,
                                    provider = this@CurrentTripsTabItem,
                                    actions = this@CurrentTripsTabItem
                            )
                        }

                        detail.isSharedKeyOnTheWay -> {
                            val sharedKey = sharedKeys[index]
                            sharedKeyAnalytics.trackSharedKeyInlineMessage(
                                    sharedKeyToken = detail.sharedKeyToken,
                                    roomNumber = detail.roomNumber.orEmpty(),
                                    propertyCode = sharedKey.propertyCode
                            )
                            messageTiles += BorderedMessageTileItem(
                                    iconRes = R.drawable.ic_mobile_key_10,
                                    titleRes = R.string.MOBILE_KEY_ON_ITS_WAY_TITLE,
                                    bodyRes = R.string.MOBILE_KEY_KEY_HOLDER_ACCESS_ALL_SET_SUBTITLE
                            )
                        }

                        else -> null
                    }
                }

        sharedKeyItems = messageTiles.plus(activeKeysTiles)
        updateCurrentTripsList()
        if (messageTiles.size > 0 || activeKeysTiles.size > 0) {
            // Only if there are new tiles scroll to show.
            lifecycleScope.launch {
                delay(1000) // Give Time for tile to update to view
                sendEvent(CurrentTripsTabEvents.ScrollToShowMessageTile)
            }
        }
    }

    private fun updateCurrentTripsList() {
        val displayTrips = currentTripsItems.ifEmpty {
            listOf(
                    InfoMessageTileItem(
                            titleRes = R.string.TRIPS_MISSING_A_TRIP_LABEL,
                            actions = this@CurrentTripsTabItem
                    ),
                    emptyTripsTile(sharedKeyItems.isNotEmpty())
            )
        }
        updateState {
            copy(
                    tripsList = currentState.tripsList diffUtil sharedKeyItems.plus(displayTrips)
            )
        }
    }

}
