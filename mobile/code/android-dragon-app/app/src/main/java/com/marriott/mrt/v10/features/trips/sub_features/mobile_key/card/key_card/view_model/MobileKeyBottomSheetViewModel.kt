package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.view_model

import android.view.View
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.lockframework.v2.model.MobileKeySyncResult
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.lockframework.v2.model.RoomKey
import com.marriott.lockframework.v2.model.isRegistered
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.getOrTrue
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.mobile_key.DeviceRegistrationStatus
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKey
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.persistence.models.trips.isKeyShareSupported
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.mobile_key.MobileKeyRepository
import com.marriott.mrt.v10.core.repositories.mobile_key.builders_legacy.MobileKeyRegistrationType
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.shared_key.SharedKeyRepository
import com.marriott.mrt.v10.core.repositories.shared_key.filterMobileKeyReadyValues
import com.marriott.mrt.v10.core.repositories.shared_key.observeSharedKeyDetails
import com.marriott.mrt.v10.core.repositories.shared_key.observeSharedKeys
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.DateUtils.isWithinOneMinute
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.diffUtil
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.trips.common.adapter_model.TripsListLinkItem
import com.marriott.mrt.v10.features.trips.common.adapter_model.TripsListLinkItemActions
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.adapter.MobileKeyCardActions
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.adapter.MobileKeyCardItem
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.adapter.MobileKeyCardSkeletonItem
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.adapter.MobileKeyListLinkItem
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.adapter.MobileKeyListLinkItemActions
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.adapter.MobileKeyRoomDirectionsSkeletonItem
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.adapter.MobileKeyRoomNumberItem
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.adapter.MobileKeyRoomNumberItemActions
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.adapter.MobileKeyRoomNumberSkeletonItem
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.common.MobileKeyCardAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.common.MobileKeyModalEvent
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model.filterActiveKeys
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

@HiltViewModel
class MobileKeyBottomSheetViewModel @Inject constructor(
        private val tripsRepo: TripsRepository,
        private val userRepo: UserRepository,
        private val propertyRepo: PropertyRepository,
        private val mobileKeyRepo: MobileKeyRepository,
        private val sharedKeyRepository: SharedKeyRepository,
        private val mobileKeyAnalytics: MobileKeyCardAnalytics,
        private val featureFlagRepo: FeatureFlagRepository,
        private val contentResolver: MRTContentResolver,
        private val mobileKeyCardAnalytics: MobileKeyCardAnalytics
) : MarriottBaseViewModel<MobileKeyState, MobileKeyEvents>(),
        MobileKeyRoomNumberItemActions,
        MobileKeyCardActions,
        MobileKeyListLinkItemActions,
        TripsListLinkItemActions,
        MobileKeyUnlockActions {

    companion object {
        private const val DELAY_AUTO_UNLOCK = 750L
        private const val DOWNLOAD_SUCCESS_STATE_DURATION = 2000L
        const val CARD_VIEW_PAGE_NAME = "Mobile Key Card View"
    }

    private var tripId: String = ""
    private var sharedKeyToken: String? = null
    private var mobileKeyVendor: MobileKeyVendor? = null
    private var roomNumber: String? = null
    private var startDate: String? = null
    private var endDate: String? = null
    private var keyIssuedTime: Calendar? = null
    private var keyModel: RoomKey? = null
    private var tripDetailsModel: TripDetailsModel? = null
    private var propertyInfoModel: PropertyInfoModel? = null
    private var tripsModel: TripsModel? = null
    private var selectedTrip: Trip? = null
    private var isKeyDownloading = false
    private var isRoomNumberHidden = true
    private var hasSyncedKey = false
    private var isSharedKeyManagementEnabled = FeatureFlagEntry.MOBILE_KEY_SHARE_MANAGEMENT.defaultValueAsBoolean
    private var isKeyShareSupported = false

    // Used to determine if we entered from an unlock CTA and should go through the auto unlock flow                                                                                                             .
    private var isFromAutoUnlockCTA = false

    private var hasTriggeredAutoUnlock = false

    override val nestedScope: CoroutineScope
        get() = viewModelScope

    override fun buildInitialState(): MobileKeyState =
            MobileKeyState(
                    mobileKeyItemList = listOf(
                            MobileKeyRoomNumberSkeletonItem(),
                            MobileKeyCardSkeletonItem(),
                            MobileKeyRoomDirectionsSkeletonItem(),
                            buildWhereMobileKeyWorksItem(),
                            buildHowMobileKeyWorksItem()
                    ),
                    mobileKeyUnlockNestedViewModel = MobileKeyUnlockNestedViewModel(
                            mobileKeyRepo = mobileKeyRepo,
                            mobileKeyCardAnalytics = mobileKeyCardAnalytics,
                            actions = this@MobileKeyBottomSheetViewModel
                    )
            )

    private val _displayKeyShareButton = MutableLiveData<Int>()
    val displayKeyShareButton: LiveData<Int> = _displayKeyShareButton

    override fun onRoomNumberToggle(isHidden: Boolean) {
        isRoomNumberHidden = isHidden
        viewModelScope.launch {
            if (sharedKeyToken.isNullOrEmpty()) {
                tripsRepo.updateRoomNumberHidden(tripId, isHidden)
            } else {
                sharedKeyRepository.setSharedKeyRoomVisibility(sharedKeyToken.orEmpty(), isHidden)
            }
        }
    }

    /**
     * Handler for the main unlocking trigger that will load the unlocking process
     */
    override fun onMobileKeyCardClick() {
        isFromAutoUnlockCTA = false
        when {
            keyModel == null && !isKeyDownloading -> {
                isKeyDownloading = true
                updateViewState()
                downloadKey()
            }

            keyModel != null -> {
                requestPermissionsToUnlock()
            }
        }
    }

    /**
     * This function handles list link click
     */
    override fun onListLinkItemClicked(titleResId: Int) {
        performEvent(titleResId)
    }

    /**
     * This function performs the event associated to the list item click, which is identified by its
     * string resource.
     */
    private fun performEvent(title: Int) {
        // listLink and QuickAction Share the same titleRes
        when (title) {
            R.string.MOBILE_KEY_SHARING_MANAGEMENT_TITLE,
            R.string.MOBILE_KEY_SHARING_SHARE_YOUR_KEY_BUTTON_TITLE -> sendEvent(
                    MobileKeyEvents.NavigateToSharedMobileKeys(tripId)
            )

            R.string.STAY_ROOM_DIRECTIONS_BUTTON_TITLE -> sendEvent(MobileKeyEvents.NavigateToRoomDirections(tripId))
            else -> {}
        }
    }

    override fun onMobileKeyListLinkClicked(type: MobileKeyOptionType) {
        when (type) {
            MobileKeyOptionType.HOW_IT_WORKS -> sendEvent(MobileKeyEvents.NavigateToMobileKeyTutorial)
            MobileKeyOptionType.WHERE_IT_WORKS -> sendEvent(MobileKeyEvents.NavigateToWhereMobileKeyWorks)
        }
    }

    /**
     * If [sharedKeyToken] is provided, it is considered a recipient shared mobile key where key information
     * will be derived from the [SharedKeyRepository]. If only the [confirmationNumber] is provided, the
     * key information will be derived from the [TripsRepository] as a primary reservation.
     *
     * @param confirmationNumber - the trip id
     * @param sharedKeyToken - the shared key token associated to the confirmation number, this param
     * @param shouldTriggerUnlock - true if we should automatically trigger unlocking the door
     * would be provided when the user is a recipient of a shared key.
     */
    fun initMobileKey(confirmationNumber: String, sharedKeyToken: String?, shouldTriggerUnlock: Boolean) {
        this.tripId = confirmationNumber
        this.sharedKeyToken = sharedKeyToken
        this.isFromAutoUnlockCTA = shouldTriggerUnlock

        loadMobileKey(confirmationNumber = confirmationNumber)
        if (sharedKeyToken.isNullOrEmpty()) {
            viewModelScope.launch {
                isSharedKeyManagementEnabled = featureFlagRepo.isFlagEnabled(FeatureFlagEntry.MOBILE_KEY_SHARE_MANAGEMENT)
                loadActiveTrips()
                loadTripDetails()
            }
        } else {
            sharedKeyForToken(sharedKeyToken)
            loadRoomVisibility(sharedKeyToken)
        }
    }

    fun handleAction(titleRes: Int?, isPositivePressed: Boolean?) {
        if (isPositivePressed != true) {
            return
        }
        when (titleRes) {
            R.string.MOBILE_KEY_BLUETOOTH_ON_TITLE -> {
                sendEvent(MobileKeyEvents.NavigateToBluetoothSettings)
                mobileKeyAnalytics.trackMobileKeyModal(MobileKeyModalEvent.BluetoothSettings, CARD_VIEW_PAGE_NAME, true)
            }
        }
    }

    /**
     * Generic navigate back
     */
    fun navigateBack() {
        sendEvent(MobileKeyEvents.NavigateBack)
    }

    /**
     * Callback when user grants permissions needed to request Mobile Key
     * This contains the only location where we kick off unlock with mobile key
     */
    fun onMobileKeyPermissionsGranted() {
        if (DeviceUtils.isBluetoothEnabled()) {
            startUnlockWithMobileKey()
        } else {
            sendEvent(
                    MobileKeyEvents.ShowActionDialog(
                            icon = R.drawable.ic_bluetooth_10,
                            title = R.string.MOBILE_KEY_BLUETOOTH_ON_TITLE,
                            subtitle = R.string.MOBILE_KEY_BLUETOOTH_ON_RATIONALE,
                            button = R.string.GO_TO_SETTINGS,
                            brandCode = propertyInfoModel?.brandCode.orEmpty()
                    )
            )
            mobileKeyAnalytics.trackMobileKeyModal(
                    event = MobileKeyModalEvent.BluetoothSettings,
                    viewName = CARD_VIEW_PAGE_NAME
            )
        }
    }

    /**
     * Creates an object that holds all necessary data for the unlock flow
     * and calls [MobileKeyUnlockNestedViewModel] unlock function
     */
    private fun startUnlockWithMobileKey() {
        // By this point, we should have a non-null keyModel but I am returning in case
        val roomKey = keyModel ?: return

        val params = MobileKeyUnlockParams(
                confirmationNumber = tripId,
                startDate = startDate.orEmpty(),
                endDate = endDate.orEmpty(),
                propertyCode = propertyInfoModel?.propertyCode.orEmpty(),
                brandCode = propertyInfoModel?.brandCode.orEmpty(),
                brandName = propertyInfoModel?.brandName.orEmpty(),
                hasUniqueLogo = propertyInfoModel?.hasUniqueLogo.getOrFalse(),
                sharedKeyToken = sharedKeyToken,
                isOTAReservation = tripDetailsModel?.isOTA.getOrFalse(),
                travelAgentId = tripDetailsModel?.agentId.orEmpty(),
                creatorId = tripDetailsModel?.creatorId.orEmpty(),
                propertyPhone = propertyInfoModel?.phones?.firstOrNull().orEmpty(),
                roomKey = roomKey,
                isAutoUnlockEnabled = isFromAutoUnlockCTA
        )

        currentState.mobileKeyUnlockNestedViewModel?.startMobileKeyUnlock(params)
    }

    fun onKeyShareClicked() {
        sendEvent(
                MobileKeyEvents.NavigateToSharedMobileKeys(tripId)
        )
    }

    private fun downloadKey() = viewModelScope.launch {
        mobileKeyVendor?.let { vendor ->
            val result = mobileKeyRepo.downloadKeys(
                    vendor = vendor,
                    confirmationNumber = tripId,
                    sharedKeyToken = sharedKeyToken,
                    startDate = startDate.orEmpty(),
                    endDate = endDate.orEmpty(),
                    propertyCode = propertyInfoModel?.propertyCode.orEmpty(),
                    roomNumber = roomNumber.orEmpty()
            )

            if (result is MobileKeySyncResult.KeySynced) {
                hasSyncedKey = true
                delay(DOWNLOAD_SUCCESS_STATE_DURATION)
                // set isKeyDownloading to false and call updateViewState to transition from Success State to Tap to Unlock State
                isKeyDownloading = false
                updateViewState()
            } else {
                sendEvent(
                        MobileKeyEvents.DisplayErrorMessage(
                                contentResolver.getString(R.string.MOBILE_KEY_DOWNLOAD_ERROR)
                        )
                )
                isKeyDownloading = false
                updateViewState()
            }
        }
    }

    /**
     * Kicks off the unlock mobile key flow and makes sure we have all the required permissions
     * Resets the automatic unlock door flag
     */
    private fun requestPermissionsToUnlock() = sendEvent(
            MobileKeyEvents.ShowMobileKeyAccessPrompts(
                    brandCode = propertyInfoModel?.brandCode.orEmpty(),
                    analyticsPageName = CARD_VIEW_PAGE_NAME
            )
    )

    private fun createItemList(): List<GenericItem> {
        val items = mutableListOf<GenericItem>()

        items += if (roomNumber.isNullOrEmpty()) {
            MobileKeyRoomNumberSkeletonItem()
        } else {
            MobileKeyRoomNumberItem(
                    roomNumber = roomNumber.orEmpty(),
                    isHidden = isRoomNumberHidden,
                    isKeyCardUnlocking = currentState.mobileKeyUnlockNestedViewModel?.isUnlocking.getOrFalse(),
                    actions = this
            )
        }

        items += buildMobileKeyCardItem()

        if (propertyInfoModel == null) {
            items += MobileKeyRoomDirectionsSkeletonItem()
        } else if (sharedKeyToken.isNullOrEmpty()) {
            // Primary Key Holder Flow
            if (tripDetailsModel == null) {
                // if null continue to show skeleton
                items += MobileKeyRoomDirectionsSkeletonItem()
            } else {
                items += TripsListLinkItem(
                        titleResId = R.string.STAY_ROOM_DIRECTIONS_BUTTON_TITLE,
                        startIconResId = R.drawable.ic_room_ready_10,
                        brandCodeForIcon = propertyInfoModel?.brandCode,
                        lastItem = true,
                        actions = this
                )
            }
        } else {
            // Recipient Key Holder Flow
            items += TripsListLinkItem(
                    titleResId = R.string.STAY_ROOM_DIRECTIONS_BUTTON_TITLE,
                    startIconResId = R.drawable.ic_room_ready_10,
                    brandCodeForIcon = propertyInfoModel?.brandCode,
                    lastItem = true,
                    actions = this
            )
        }

        items += buildWhereMobileKeyWorksItem()

        items += buildHowMobileKeyWorksItem()

        return items
    }

    /**
     * Creates card item that allows guest to either download their key
     * or unlock door if key is downloaded. This will return skeleton item
     * when vendor, property info, and key issue time are still loading.
     *
     */
    private fun buildMobileKeyCardItem(): GenericItem =
            if (mobileKeyVendor != null && propertyInfoModel != null && keyIssuedTime != null) {
                val subtitleProperties = getMobileKeyCardSubtitleFields()
                MobileKeyCardItem(
                        brandCode = propertyInfoModel?.brandCode.orEmpty(),
                        brandName = propertyInfoModel?.brandName.orEmpty(),
                        propertyCode = propertyInfoModel?.propertyCode.orEmpty(),
                        propertyHasUniqueLogo = propertyInfoModel?.hasUniqueLogo.getOrFalse(),
                        subtitleIconRes = subtitleProperties.second,
                        subtitleRes = subtitleProperties.first,
                        isKeyCardUnlocking = currentState.mobileKeyUnlockNestedViewModel?.isUnlocking.getOrFalse(),
                        action = this,
                        shouldSubtitleIconPopAnimate = subtitleProperties.second == R.drawable.ic_check_mark_10
                )
            } else {
                MobileKeyCardSkeletonItem()
            }

    /**
     *  Logic that determines what the card's subtitle and subtitle icon should be
     *  @return a pair which contains the subtitle string res as the first and subtitle icon res as the second
     */
    private fun getMobileKeyCardSubtitleFields(): Pair<Int, Int?> {
        return when {
            // Downloading Case
            keyModel == null && isKeyDownloading -> {
                R.string.MOBILE_KEY_STAY_DOWNLOADING_BUTTON to null
            }

            // Tap to Download Case
            keyModel == null -> {
                R.string.MOBILE_KEY_TAP_TO_DOWNLOAD to R.drawable.ic_download_10
            }
            // Successful Download Case
            keyModel != null && isKeyDownloading -> {
                R.string.MOBILE_KEY_CARD_SUCCESS_SUBTITLE to R.drawable.ic_check_mark_10
            }
            // Tap to Unlock Case
            else -> R.string.MOBILE_KEY_UNLOCK_ACTION to R.drawable.ic_mobile_key_10
        }
    }

    /**
     * Creates list link for 'Where to Use Mobile Key' modal.
     */
    private fun buildWhereMobileKeyWorksItem(): GenericItem = MobileKeyListLinkItem(
            labelResId = R.string.MOBILE_KEY_WHERE_TO_USE_LABEL,
            type = MobileKeyOptionType.WHERE_IT_WORKS,
            firstItem = true,
            action = this
    )

    /**
     * Creates list link for 'How Mobile Key Works' modal.
     */
    private fun buildHowMobileKeyWorksItem(): GenericItem = MobileKeyListLinkItem(
            labelResId = R.string.MOBILE_KEY_HELP_HOW_IT_WORKS_TITLE,
            type = MobileKeyOptionType.HOW_IT_WORKS,
            sectionMatcher = R.string.MOBILE_KEY_HOW_IT_WORKS,
            action = this
    )

    private fun sharedKeyForToken(sharedToken: String) = viewModelScope.launch {
        val rewardsNumberDeferred = async {
            userRepo.rewards.observeUser().filterTerminalValues().first().value(filterExpired = false)?.rewardsNumber
        }

        val keyDeferred = async {
            sharedKeyRepository.getRecipientSharedKeys()
                    .observeSharedKeys()
                    .filterTerminalValues().first().value(filterExpired = false)?.sharedKeys
                    ?.firstOrNull { sharedToken.equals(it.sharedKeyToken, true) }
        }

        val rewardsNumber = rewardsNumberDeferred.await()
        val key = keyDeferred.await()

        if (key != null && rewardsNumber != null) {
            startDate = key.startDate
            endDate = key.endDate
            loadPropertyInfo(key.propertyCode)
            getSharedKeyInfo(
                    rewardsNumber = rewardsNumber,
                    sharedKey = key
            )
        } else {
            sendEvent(
                    MobileKeyEvents.DisplayErrorMessage(
                            contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
                    )
            )
        }
    }

    private fun getSharedKeyInfo(
            rewardsNumber: String,
            sharedKey: RecipientSharedKey
    ) = viewModelScope.launch {
        sharedKeyRepository.getRecipientSharedKeyDetails(
                rewardsNumber = rewardsNumber,
                sharedKey = sharedKey
        )
                .observeSharedKeyDetails()
                .filterTerminalValues()
                .filterMobileKeyReadyValues() //Custom filter logic since cached model state may not be up to date
                .first().let { keyDetails ->
                    roomNumber = keyDetails.roomNumber
                    setKeyIssuedTime(keyDetails.keyIssuedTimestamp)
                    updateViewState()
                    verifyRegistration(
                            vendor = keyDetails.lockVendor,
                            registrationStatus = keyDetails.sharedKeyRegistrationStatus,
                            tripId = sharedKey.tripId,
                            startDate = sharedKey.startDate,
                            endDate = sharedKey.endDate,
                            propertyCode = sharedKey.propertyCode
                    )
                }
    }

    private fun loadRoomVisibility(sharedKeyToken: String) = viewModelScope.launch {
        sharedKeyRepository.recipientSharedKeyRoomVisibilityFlow(sharedKeyToken).filterNotNull().collect {
            isRoomNumberHidden = it
            updateViewState()
        }
    }

    private suspend fun verifyRegistration(
            vendor: MobileKeyVendor,
            registrationStatus: DeviceRegistrationStatus,
            tripId: String,
            startDate: String,
            endDate: String,
            propertyCode: String
    ) {
        if (mobileKeyRepo.registerDevice(
                        vendor = vendor,
                        registrationStatus = registrationStatus,
                        registrationType = MobileKeyRegistrationType.CARD,
                        confirmationNumber = tripId,
                        startDate = startDate,
                        endDate = endDate,
                        propertyCode = propertyCode,
                        sharedKeyToken = sharedKeyToken
                ).isRegistered()
        ) {
            mobileKeyVendor = vendor
            updateViewState()
        } else {
            //Error - Failed Registration Verification
        }
    }

    /**
     * Loads the user's Trips
     */
    private fun loadActiveTrips() = viewModelScope.launch {
        tripsRepo.getTrips(status = TripStatus.ACTIVE).observeTrips().filterTerminalValues()
                .first().value(filterExpired = false).let { trips ->
                    tripsModel = trips
                    selectedTrip = tripsModel?.getTripById(tripId)
                    startDate = selectedTrip?.startDate
                    endDate = selectedTrip?.endDate
                    loadPropertyInfo(propertyCode = selectedTrip?.propertyCode.orEmpty())
                }
    }

    /**
     * Retrieves the [RoomKey] for the current reservation
     *
     * @param confirmationNumber - confirmation number for the reservation
     */
    private fun loadMobileKey(confirmationNumber: String) = viewModelScope.launch {
        mobileKeyRepo.keyForConfirmationNumberFlow(confirmationNumber).distinctUntilChanged().collect { key ->
            keyModel = key
            updateViewState()
        }
    }

    /**
     * Retrieves the [TripDetailsModel] for the reservation we are trying to check in to.
     *
     */
    private fun loadTripDetails() = viewModelScope.launch {
        tripsRepo.getTripDetails(tripId).observeTripDetails().filterTerminalValues()
                .collect { ls: LoadingState<TripDetailsModel> ->
                    if (ls.isError) {
                        sendEvent(
                                MobileKeyEvents.DisplayErrorMessage(
                                        ls.getApiError()?.message
                                                .getOrDefault(
                                                        contentResolver.getString(
                                                                R.string.API_ERROR_API_IS_DOWN_MESSAGE
                                                        )
                                                )
                                )
                        )
                    }

                    ls.value(filterExpired = false)?.let { tripDetails ->
                        tripDetailsModel = tripDetails
                        isRoomNumberHidden = tripDetails.roomDetails.isRoomNumberHidden.getOrTrue()
                        roomNumber = tripDetails.roomDetails.roomNumber
                        mobileKeyVendor = tripDetails.roomDetails.lockVendor
                        setKeyIssuedTime(tripDetails.roomDetails.keyTimeIssued)
                        isKeyShareSupported = tripDetails.isKeyShareSupported().getOrFalse()
                        updateViewState()
                    }
                }
    }

    private fun setKeyIssuedTime(issueTime: String?) = issueTime?.toLongOrNull()?.let {
        keyIssuedTime = Calendar.getInstance().apply {
            this.timeInMillis = it
        }
    }

    private fun isKeySyncRequired(): Boolean = !hasSyncedKey &&
            keyModel != null &&
            keyIssuedTime?.isWithinOneMinute(keyModel!!.dateIssued.toCalendar()) == false

    /**
     * Retrieves the [PropertyInfoModel] for the property of this reservation.
     *
     * @param propertyCode the property code of the hotel.
     */
    private fun loadPropertyInfo(
            propertyCode: String
    ) = viewModelScope.launch {
        propertyInfoModel = propertyRepo.getPropertyInformation(propertyCode = propertyCode)
                .observeProperty().filterTerminalValues().first().value(filterExpired = false)
        propertyInfoModel?.let {
            currentState.mobileKeyUnlockNestedViewModel?.setPropertyInfo(it)
        }
        updateViewState()
    }

    /**
     * Updates the UI with the provided model data.
     */
    private fun updateViewState() = viewModelScope.launch {
        if (isKeySyncRequired()) {
            keyModel = null
        }
        val mobileKeyItemList = createItemList()

        val hasActiveSharedKeys = !tripDetailsModel?.sharedKeys?.filterActiveKeys.isNullOrEmpty()
        val showKeyShareButton = isSharedKeyManagementEnabled && sharedKeyToken.isNullOrEmpty() && isKeyShareSupported
        val keyShareButtonText = when {
            !showKeyShareButton -> R.string.EMPTY_STRING
            hasActiveSharedKeys -> R.string.MOBILE_KEY_SHARING_MANAGEMENT_TITLE
            else -> R.string.MOBILE_KEY_SHARING_SHARE_YOUR_KEY_BUTTON_TITLE
        }
        _displayKeyShareButton.apply {
            if (showKeyShareButton) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        updateState {
            copy(
                    mobileKeyItemList = currentState.mobileKeyItemList diffUtil mobileKeyItemList,
                    keyShareButtonText = contentResolver.getString(keyShareButtonText),
                    brandCode = propertyInfoModel?.brandCode,
                    isRoomNumberHidden = this@MobileKeyBottomSheetViewModel.isRoomNumberHidden,
                    roomNumber = tripDetailsModel?.roomDetails?.roomNumber ?: ""
            )
        }
        handleAutoUnlock()
    }

    /**
     * Initiates the unlock door flow assuming that we should automatically trigger unlock and that the required
     * data to unlock the door is available
     */
    private suspend fun handleAutoUnlock() {
        if (isFromAutoUnlockCTA && !hasTriggeredAutoUnlock && keyModel != null && propertyInfoModel != null && keyIssuedTime != null) {
            hasTriggeredAutoUnlock = true
            delay(DELAY_AUTO_UNLOCK)
            requestPermissionsToUnlock()
        }
    }

    /**
     * Updates the state with whether the unlock overlay is currently visible or not
     */
    fun setUnlockOverlayOnState(isUnlockOverlayVisible: Boolean) {
        updateState {
            copy(
                    isUnlockOverlayVisible = isUnlockOverlayVisible
            )
        }
    }

    fun setIsUnlocking(isUnlocking: Boolean) {
        currentState.mobileKeyUnlockNestedViewModel?.isUnlocking = isUnlocking
    }
}
