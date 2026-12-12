package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model

import androidx.annotation.StringRes
import androidx.lifecycle.viewModelScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.push.NotificationTypes
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.shared_key.SharedKeyInvitesModel
import com.marriott.mrt.v10.core.persistence.models.shared_key.SharedKeyStatus
import com.marriott.mrt.v10.core.persistence.models.trips.SharedKeyInfoModel
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.cachePolicyNoCache
import com.marriott.mrt.v10.core.repositories.cachePolicyNoExpire
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.observeNoCache
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.shared_key.SharedKeyRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.adapter.MobileKeySharedKeysEmptyViewItem
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.adapter.MobileKeySharedKeysEmptyViewItemActions
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.adapter.SharedKeyUserItem
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.adapter.SharedKeyUserItemAction
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.adapter.SharedKeysIssuedItem
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MobileKeySharedKeysViewModel @Inject constructor(
        private val tripsRepo: TripsRepository,
        private val sharedKeyRepo: SharedKeyRepository,
        private val propertyRepo: PropertyRepository,
        private val featureFlagRepo: FeatureFlagRepository,
        private val contentResolver: MRTContentResolver,
        private val mobileKeySharedKeysAnalytics: MobileKeySharedKeysAnalytics
) : MarriottBaseViewModel<MobileKeySharedKeysState, MobileKeySharedKeysEvents>(mobileKeySharedKeysAnalytics),
        MobileKeySharedKeysEmptyViewItemActions,
        SharedKeyUserItemAction {

    private val tag: String? by lazy { MobileKeySharedKeysViewModel::class.simpleName }
    private var tripDetailsModelState: MRTCustomerModelState<TripDetailsModel>? = null
    private var tripId: String = ""
    private var trip: Trip? = null
    private var tripDetailsModel: TripDetailsModel? = null
    private var propertyInfoModel: PropertyInfoModel? = null
    private var navigatedFromDeeplink = false
    private var deepLinkToken: String? = null
    private var deepLinkActionId: String? = null
    private var shouldTrackState = true
    private var sharedKeyInvites: SharedKeyInvitesModel? = null

    override fun buildInitialState(): MobileKeySharedKeysState = MobileKeySharedKeysState()

    override fun onEducationTextClicked() {
        sendEvent(MobileKeySharedKeysEvents.NavigateToEducationScreen)
    }

    override fun onShareYourKeyButtonClicked() {
        tripDetailsModel?.let {
            mobileKeySharedKeysAnalytics.trackShareYourKeyButtonClicked()
            //We cannot share more than the max key share limit.
            if (it.isKeyShareEligible) {
                sendEvent(MobileKeySharedKeysEvents.ShowShareYourKey(tripId))
            } else {
                sendEvent(
                        MobileKeySharedKeysEvents.DisplayErrorMessage(
                                contentResolver.getString(R.string.MOBILE_KEY_SHARING_LIMIT_REACHED_MESSAGE)
                        )
                )
            }
        }
    }

    override fun onMoreOptionsClicked(item: SharedKeyUserItem) {
        sendEvent(MobileKeySharedKeysEvents.NavigateToSharedMobileKeyMenu(item.status, item.sharedKeyToken))
    }

    override fun onReviewRequestClicked(name: String, sharedKeyToken: String) {
        showRequestSharedKeyAccessDialog(name, sharedKeyToken)
    }

    fun init(tripId: String, sharedToken: String?, actionId: String?) {
        this.tripId = tripId
        if (!sharedToken.isNullOrEmpty() && !actionId.isNullOrEmpty()) {
            this.deepLinkToken = sharedToken
            this.deepLinkActionId = actionId
            navigatedFromDeeplink = true
        } else {
            navigatedFromDeeplink = false
        }

        viewModelScope.launch {
            val isSenderFlowEnabled = featureFlagRepo.isFlagEnabled(FeatureFlagEntry.MOBILE_KEY_SHARE_SENDER_FLOW)
            updateState {
                copy(showShareKeyButton = isSenderFlowEnabled)
            }
        }
        loadTripDetails()
        loadActiveTrips()
        loadPendingShareKeyList()
    }

    private fun loadPendingShareKeyList() {
        viewModelScope.launch {
            sharedKeyRepo.getPendingSharedKeys(tripId).collect {
                sharedKeyInvites = it
            }
        }
    }

    /**
     * Generic navigate back
     */
    fun navigateBack() {
        if (navigatedFromDeeplink) {
            sendEvent(MobileKeySharedKeysEvents.NavigateUp)
        } else {
            sendEvent(MobileKeySharedKeysEvents.NavigateBack)
        }
    }

    fun onRoomNumberToggle(isHidden: Boolean) {
        updateState { copy(isRoomNumberHidden = isHidden) }
        // Store the status of the toggle
        viewModelScope.launch {
            tripsRepo.updateRoomNumberHidden(tripId, isHidden)
        }
    }

    fun handleMenuSelection(@StringRes titleRes: Int, sharedKeyToken: String) {
        when (titleRes) {
            R.string.MOBILE_KEY_SHARING_RESEND_INVITATION -> {
                val invitationUrl: String? = sharedKeyInvites?.pendingInvites?.firstOrNull {
                    it.shareKeyToken == sharedKeyToken
                }?.deepLinkUrl

                if (invitationUrl.isNullOrEmpty()) {
                    sendEvent(
                            MobileKeySharedKeysEvents.DisplayErrorMessage(
                                    contentResolver.getString(R.string.MOBILE_KEY_SHARING_RESEND_ERROR_TRY_AGAIN)
                            )
                    )
                } else {
                    sendEvent(
                            MobileKeySharedKeysEvents.NavigateToShare(
                                    contentResolver.getString(R.string.MOBILE_KEY_SHARING_RESEND_MESSAGE, invitationUrl)
                            )
                    )
                }
            }

            R.string.MOBILE_KEY_SHARING_DELETE_INVITATION -> {
                sendEvent(MobileKeySharedKeysEvents.ShowDeleteInvitationConfirmationDialog(sharedKeyToken))
            }

            R.string.MOBILE_KEY_SHARING_REVIEW_REQUEST_STATUS -> {
                showRequestSharedKeyAccessDialog(getRecipientFullName(sharedKeyToken), sharedKeyToken)
            }
        }
    }

    /**
     * Callback when user taps approve or deny on shared key access modal.
     *
     * @param dialogId the identifier which is the shared key's token.
     * @param isPositivePress true if user approved request.
     */
    fun handleAction(dialogId: String?, isPositivePress: Boolean?) {
        val positivePress = isPositivePress ?: return
        if (positivePress) {
            dialogId?.let {
                approveInvitation(sharedKeyToken = it)
            }
        } else {
            sendEvent(MobileKeySharedKeysEvents.ShowDenyConfirmationDialog(dialogId.orEmpty()))
        }
    }

    /**
     * Denies access to a pending shared key.
     *
     * @param sharedKeyToken the shared key's token.
     */
    fun denyInvitation(sharedKeyToken: String) {
        CrashReporter.startTransaction(CrashReporterConstants.TRANSACTION_SHARED_KEY_SENDER_DENY)
        sendEvent(
                MobileKeySharedKeysEvents.DisplayFullScreenProgressLoader(
                        true,
                        contentResolver.getString(R.string.MOBILE_KEY_SHARING_DENY_ACCESS_LOADING_TITLE)
                )
        )
        updateSharedKeyStatus(
                sharedKeyToken = sharedKeyToken,
                sharedKeyStatus = SharedKeyStatus.DENIED,
                successHandler = {
                    sendEvent(MobileKeySharedKeysEvents.DisplayFullScreenProgressLoader(false))
                    sendEvent(
                            MobileKeySharedKeysEvents.DisplayToast(
                                    contentResolver.getString(
                                            R.string.MOBILE_KEY_SHARING_DENIED_ACCESS_TITLE,
                                            getRecipientFullName(sharedKeyToken)
                                    )
                            )
                    )
                    CrashReporter.endTransaction(CrashReporterConstants.TRANSACTION_SHARED_KEY_SENDER_DENY)
                },
                errorHandler = {
                    sendEvent(MobileKeySharedKeysEvents.DisplayFullScreenProgressLoader(false))
                    sendEvent(
                            MobileKeySharedKeysEvents.DisplayErrorMessage(
                                    contentResolver.getString(R.string.MOBILE_KEY_SHARING_DENY_INVITATION_ERROR_MESSAGE)
                            )
                    )
                    CrashReporter.failTransaction(CrashReporterConstants.TRANSACTION_SHARED_KEY_SENDER_DENY)
                }
        )
    }

    /**
     * Deletes access to an approved shared key.
     *
     * @param sharedKeyToken the shared key's token.
     */
    fun deleteInvitation(sharedKeyToken: String) {
        CrashReporter.startTransaction(CrashReporterConstants.TRANSACTION_SHARED_KEY_SENDER_REMOVE)
        sendEvent(
                MobileKeySharedKeysEvents.DisplayFullScreenProgressLoader(
                        true,
                        contentResolver.getString(R.string.MOBILE_KEY_SHARING_DELETE_ACCESS_LOADING_TITLE)
                )
        )
        updateSharedKeyStatus(
                sharedKeyToken = sharedKeyToken,
                sharedKeyStatus = SharedKeyStatus.REMOVED,
                successHandler = {
                    sendEvent(MobileKeySharedKeysEvents.DisplayFullScreenProgressLoader(false))
                    sendEvent(
                            MobileKeySharedKeysEvents.DisplayToast(
                                    contentResolver.getString(R.string.MOBILE_KEY_SHARING_DELETE_SUCCESS_TITLE)
                            )
                    )
                    CrashReporter.endTransaction(CrashReporterConstants.TRANSACTION_SHARED_KEY_SENDER_REMOVE)
                },
                errorHandler = {
                    sendEvent(MobileKeySharedKeysEvents.DisplayFullScreenProgressLoader(false))
                    sendEvent(
                            MobileKeySharedKeysEvents.DisplayErrorMessage(
                                    contentResolver.getString(
                                            R.string.MOBILE_KEY_SHARING_KEY_DELETE_INVITATION_ERROR_MESSAGE
                                    )
                            )
                    )
                    CrashReporter.failTransaction(CrashReporterConstants.TRANSACTION_SHARED_KEY_SENDER_REMOVE)
                }
        )
    }

    fun onRefresh() {
        tripDetailsModelState?.forceUpdate()
    }

    /**
     * Approves access to a pending shared key.
     *
     * @param sharedKeyToken the shared key's token.
     */
    private fun approveInvitation(sharedKeyToken: String) {
        CrashReporter.startTransaction(CrashReporterConstants.TRANSACTION_SHARED_KEY_SENDER_APPROVE)
        sendEvent(
                MobileKeySharedKeysEvents.DisplayFullScreenProgressLoader(
                        true,
                        contentResolver.getString(R.string.MOBILE_KEY_SHARING_APPROVE_ACCESS_LOADING_TITLE)
                )
        )
        updateSharedKeyStatus(
                sharedKeyToken = sharedKeyToken,
                sharedKeyStatus = SharedKeyStatus.APPROVED,
                successHandler = {
                    mobileKeySharedKeysAnalytics.trackApprovedMessage(sharedKeyToken)
                    sendEvent(MobileKeySharedKeysEvents.DisplayFullScreenProgressLoader(false))
                    sendEvent(
                            MobileKeySharedKeysEvents.DisplayToast(
                                    contentResolver.getString(
                                            R.string.MOBILE_KEY_SHARING_APPROVED_ACCESS_SUCCESS_TITLE,
                                            getRecipientFullName(sharedKeyToken)
                                    )
                            )
                    )
                    CrashReporter.endTransaction(CrashReporterConstants.TRANSACTION_SHARED_KEY_SENDER_APPROVE)
                },
                errorHandler = {
                    sendEvent(MobileKeySharedKeysEvents.DisplayFullScreenProgressLoader(false))
                    sendEvent(
                            MobileKeySharedKeysEvents.DisplayErrorMessage(
                                    contentResolver.getString(
                                            R.string.MOBILE_KEY_SHARING_KEY_APPROVE_GUEST_ERROR_MESSAGE
                                    )
                            )
                    )
                    CrashReporter.failTransaction(CrashReporterConstants.TRANSACTION_SHARED_KEY_SENDER_APPROVE)
                }
        )
    }

    /**
     * Updates the status of a shared key.
     *
     * @param sharedKeyToken the shared key's token.
     * @param sharedKeyStatus the updated status.
     * @param successHandler a function to call on success.
     * @param errorHandler a function to call on error.
     */
    private fun updateSharedKeyStatus(
            sharedKeyToken: String,
            sharedKeyStatus: SharedKeyStatus,
            successHandler: (() -> Unit),
            errorHandler: (() -> Unit) = { showErrorMessage() }
    ) {
        val selectedTrip = trip ?: return

        viewModelScope.launch {
            when (
                sharedKeyRepo.updateSharedMobileKeyStatus(
                        trip = selectedTrip,
                        sharedKeyStatus = sharedKeyStatus,
                        sharedKeyToken = sharedKeyToken,
                        mobileKeyVendor = tripDetailsModel?.roomDetails?.lockVendor
                )
            ) {
                is LoadingState.Success -> {
                    tripDetailsModelState?.forceUpdate()
                    tripDetailsModelState?.observe(
                            cachePolicyNoExpire,
                            cachePolicyNoCache
                    )?.filterTerminalValues()?.first()
                    successHandler.invoke()
                }

                else -> errorHandler.invoke()
            }
        }
    }

    /**
     * Sends event to show error toast.
     *
     * @param errorMessage the error message.
     */
    private fun showErrorMessage(
            errorMessage: String = contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE, false)
    ) {
        sendEvent(MobileKeySharedKeysEvents.DisplayErrorMessage(errorMessage))
    }

    /**
     * Updates the UI with the provided model data.
     */
    private fun updateViewState() {
        // Update UI if all data was fetched, otherwise return.
        val tripDetails = tripDetailsModel ?: return
        val items = createItemList(tripDetails)

        handleDeeplinkAction()

        if (shouldTrackState) {
            mobileKeySharedKeysAnalytics.trackState(
                    marshaCode = propertyInfoModel?.propertyCode.orEmpty()
            )
            shouldTrackState = false
        }

        updateState {
            copy(
                    roomNumber = tripDetailsModel?.roomDetails?.roomNumber.orEmpty(),
                    isRoomNumberHidden = tripDetailsModel?.roomDetails?.isRoomNumberHidden.getOrDefault(),
                    mobileKeySharedKeysItemList = items,
                    isSharedKeysAvailable = tripDetails.sharedKeys.filterActiveKeys.isNotEmpty()
            )
        }

    }

    private fun createItemList(tripDetails: TripDetailsModel): List<GenericItem> {
        val items = mutableListOf<GenericItem>()
        val sharedKeys = tripDetails.sharedKeys.filterActiveKeys.map {
            SharedKeyUserItem(
                    sharedKeyToken = it.sharedKeyToken,
                    name = it.recipientName,
                    alias = it.recipientNickName,
                    status = it.sharedKeyStatus,
                    actions = this@MobileKeySharedKeysViewModel
            )
        }.toMutableList()

        val maxKeysAllowed = tripDetails.maxKeyShareLimit

        if (sharedKeys.isEmpty()) {
            items += MobileKeySharedKeysEmptyViewItem(
                    brandCode = propertyInfoModel?.brandCode.orEmpty(),
                    sharedKeysAllowed = maxKeysAllowed,
                    showShareKeyButton = currentState.showShareKeyButton,
                    actions = this@MobileKeySharedKeysViewModel
            )
        } else {
            items += sharedKeys
            items += SharedKeysIssuedItem(
                    keysIssued = sharedKeys.size,
                    totalKeys = maxKeysAllowed
            )
        }

        return items
    }

    /**
     * Returns the shared key info associated with the given SMK token.
     */
    private fun getSharedKeyInfo(token: String): SharedKeyInfoModel? {
        return tripDetailsModel?.sharedKeys?.firstOrNull {
            token.equals(it.sharedKeyToken, true)
        }
    }

    /**
     * Returns the full name of the recipient associated with the provided SMK token fallback is
     * in case full name is not available nickname will be returned
     */
    private fun getRecipientFullName(token: String): String {
        return getSharedKeyInfo(token)?.recipientName.orEmpty()
    }

    /**
     * Loads the user's Trips, we need to make this call to get propertycode and then propertyinfo
     * We may get only TripId through deeplink launch to this screen.
     *
     */
    private fun loadActiveTrips() =
            viewModelScope.launch {
                tripsRepo.getTrips(status = TripStatus.ACTIVE).observeTrips().filterTerminalValues()
                        .first().let { ls: LoadingState<TripsModel> ->
                            if (ls.isSuccess) {
                                ls.value()?.getTripById(tripId)?.let {
                                    trip = it
                                    // Load the property info for this trip.
                                    loadPropertyInfo(propertyCode = it.propertyCode)
                                } ?: run {
                                    // Confirmation number is not found
                                    showErrorMessage()
                                }
                            } else {
                                // No keys are returned
                                showErrorMessage()
                            }
                        }
            }

    /**
     * Retrieves the [TripDetailsModel] for the reservation we are trying to check in to.
     *
     */
    private fun loadTripDetails() = viewModelScope.launch {
        tripDetailsModelState = tripsRepo.getTripDetails(tripId)
        tripDetailsModelState?.observeTripDetails()?.filterTerminalValues()?.collect { ls: LoadingState<TripDetailsModel> ->
            if (ls.isSuccess) {
                tripDetailsModel = ls.value()
                updateViewState()
            } else {
                showErrorMessage()
            }
            sendEvent(MobileKeySharedKeysEvents.OnUpdate)
        }
    }

    /**
     * Retrieves the [PropertyInfoModel] for the property of this reservation.
     *
     * @param propertyCode the property code of the hotel.
     */
    private fun loadPropertyInfo(
            propertyCode: String
    ) = viewModelScope.launch {
        propertyInfoModel = propertyRepo.getPropertyInformation(propertyCode = propertyCode)
                .observeProperty().filterTerminalValues().first().value()
        if (propertyInfoModel == null) showErrorMessage()
        updateViewState()
    }

    private fun handleDeeplinkAction() {
        if (!deepLinkToken.isNullOrEmpty() && !deepLinkActionId.isNullOrEmpty()) {
            viewModelScope.launch {
                val tripDetails = tripDetailsModelState?.observeNoCache()?.filterTerminalValues()?.first()
                val recipientName = tripDetails?.value()?.sharedKeys?.firstOrNull {
                    deepLinkToken.equals(it.sharedKeyToken, true)
                }?.recipientName
                CrashReporter.startTransaction(CrashReporterConstants.TRANSACTION_SHARED_KEY_SENDER_ACCESS_DEEPLINK)
                getSharedKeyInfo(deepLinkToken.orEmpty())?.let {
                    when (NotificationTypes.getNotificationType(deepLinkActionId.orEmpty())) {
                        NotificationTypes.SharedMobileKeyAccessRequestNotification -> {
                            TLogger.d(tag, "Got Action: $deepLinkActionId for Shared Token $deepLinkToken")
                            showRequestSharedKeyAccessDialog(recipientName.orEmpty(), deepLinkToken.orEmpty())
                        }

                        else -> {}
                    }
                    CrashReporter.endTransaction(CrashReporterConstants.TRANSACTION_SHARED_KEY_SENDER_ACCESS_DEEPLINK)
                } ?: run {
                    TLogger.d(tag, "Could not find Shared Key for token $deepLinkToken")
                    CrashReporter.failTransaction(CrashReporterConstants.TRANSACTION_SHARED_KEY_SENDER_ACCESS_DEEPLINK)
                }
                deepLinkToken = null
                deepLinkActionId = null
            }
        }
    }

    private fun showRequestSharedKeyAccessDialog(name: String, id: String) =
            sendEvent(
                    MobileKeySharedKeysEvents.ShowActionDialog(
                            icon = R.drawable.ic_mobile_key_10,
                            titleString = contentResolver.getString(
                                    R.string.MOBILE_KEY_SHARING_REQUEST_ACCESS_DIALOG_TITLE,
                                    name
                            ),
                            titleStyle = R.style.Text_SubTitle_XLarge,
                            subtitle = R.string.MOBILE_KEY_SHARING_REQUEST_ACCESS_DIALOG_SUBTITLE,
                            button = R.string.LABEL_APPROVE,
                            negativeButton = R.string.LABEL_DONT_ALLOW_OPT_IN,
                            dialogId = id,
                            brandCode = propertyInfoModel?.brandCode.orEmpty()
                    )
            )
}

/**
 * Extension function to filter active shared mobile keys.
 */
val List<SharedKeyInfoModel>.filterActiveKeys: List<SharedKeyInfoModel>
    get() = this.filter { it.sharedKeyStatus.isActive }
