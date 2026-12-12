package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.view_model

import com.marriott.lockframework.v2.model.MobileKeyUnlockResult
import com.marriott.lockframework.v2.model.RoomKey
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.vm.MarriottNestedViewModel
import com.marriott.mrt.core.vm.NestedVMProvider
import com.marriott.mrt.v10.core.repositories.mobile_key.MobileKeyRepository
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.common.MobileKeyAnalyticsEvent
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.common.MobileKeyCardAnalytics
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import kotlinx.coroutines.launch

class MobileKeyUnlockNestedViewModel(
        private val mobileKeyRepo: MobileKeyRepository,
        private val mobileKeyCardAnalytics: MobileKeyCardAnalytics,
        private val actions: MobileKeyUnlockActions
) : MarriottNestedViewModel<MobileKeyUnlockState>(actions) {

    private lateinit var confirmationNumber: String
    private lateinit var startDate: String
    private lateinit var endDate: String
    private lateinit var propertyCode: String
    private lateinit var propertyPhone: String
    private lateinit var roomKey: RoomKey
    var isUnlocking: Boolean = false

    private var sharedKeyToken: String? = null
    private var shouldShowSecondErrorText = false
    private var isAutoUnlockEnabled: Boolean = false
    private var shouldDismissBottomSheet: Boolean = false

    companion object {
        const val UNLOCK_FAILED_FALLBACK_ERROR = "Undefined"
    }

    override fun getLayoutId(): Int = R.layout.nomad_layout_mobile_key_unlock
    override fun buildInitialState(): MobileKeyUnlockState = MobileKeyUnlockState()

    /**
     * Sets necessary data and starts the MK unlock process
     * This is called by [MobileKeyBottomSheetViewModel] to initiate unlocking
     *
     * @params params: input data required to unlock with MK
     */
    fun startMobileKeyUnlock(params: MobileKeyUnlockParams) {
        setRequiredDataToUnlock(params = params)
        attemptUnlockDoor(MobileKeyEvents.StartUnlockingAnimation)
    }

    fun setPropertyInfo(propertyInfoModel: PropertyInfoModel) {
        updateState {
            copy(
                    brandCode = propertyInfoModel.brandCode,
                    brandName = propertyInfoModel.brandName,
                    propertyCode = propertyInfoModel.propertyCode,
                    hasUniqueLogo = propertyInfoModel.hasUniqueLogo,
            )
        }
    }

    /**
     * Sets the data we will need in the unlock door with MK flow
     */
    private fun setRequiredDataToUnlock(params: MobileKeyUnlockParams) {
        this.roomKey = params.roomKey
        this.endDate = params.endDate
        this.startDate = params.startDate
        this.propertyCode = params.propertyCode
        this.sharedKeyToken = params.sharedKeyToken
        this.confirmationNumber = params.confirmationNumber
        this.propertyPhone = params.propertyPhone
        this.isAutoUnlockEnabled = params.isAutoUnlockEnabled
        // If the initial unlock was triggered automatically, then we should dismiss the bottom sheet on a successful unlock
        this.shouldDismissBottomSheet = params.isAutoUnlockEnabled
    }

    /**
     * Attempts to unlock the door and updates the state based off of the unlock result
     */
    private fun unlockDoorAndUpdateState() = scope.launch {
        trackUnlockEvent()
        val unlockResult = mobileKeyRepo.unlockDoor(
                confirmationNumber = confirmationNumber,
                propertyCode = propertyCode,
                startDate = startDate,
                endDate = endDate,
                vendor = roomKey.vendor,
                sharedKeyToken = sharedKeyToken
        )
        updateUnlockingState(unlockResult = unlockResult)
        trackUnlockEvent(unlockResult = unlockResult)
    }

    fun retryUnlockDoor() {
        isAutoUnlockEnabled = false
        attemptUnlockDoor(MobileKeyEvents.RetryUnlockTransition)
    }

    /**
     * This function attempts to unlock the user's door
     *
     * @param prepareLockEvent: prepares lock, scans, and refreshes view for unlocking
     */
    private fun attemptUnlockDoor(prepareLockEvent: MobileKeyEvents) {
        actions.sendEvent(prepareLockEvent)
        unlockDoorAndUpdateState()
    }

    /**
     * Updates the UI based on the current unlock result
     *
     * @param unlockResult the [MobileKeyUnlockResult] result of the previous unlocking operation
     */
    private fun updateUnlockingState(unlockResult: MobileKeyUnlockResult? = null) {
        when {
            unlockResult.shouldShowSuccessAnimation() -> {
                actions.sendEvent(
                    MobileKeyEvents.StartSuccessAnimation(shouldDismissBottomSheet = shouldDismissBottomSheet)
                )
            }

            unlockResult.shouldShowTryAgainAnimation() -> {
                actions.sendEvent(
                        MobileKeyEvents.StartTryAgainAnimation(shouldCallFrontDesk = shouldShowSecondErrorText)
                )
                shouldShowSecondErrorText = true
            }
        }

        updateState {
            copy(
                    unlockingResult = unlockResult
            )
        }
    }

    /**
     *  Logs data about the most recent mobile key unlock result
     */
    private fun trackUnlockEvent(unlockResult: MobileKeyUnlockResult? = null) {
        val analyticsEvent = when (unlockResult) {
            MobileKeyUnlockResult.Timeout -> MobileKeyAnalyticsEvent.DoorUnlockTimeout
            is MobileKeyUnlockResult.Success -> MobileKeyAnalyticsEvent.DoorUnlockSuccess
            is MobileKeyUnlockResult.KeyNotFound -> MobileKeyAnalyticsEvent.DoorUnlockFailure(
                    UNLOCK_FAILED_FALLBACK_ERROR
            )

            is MobileKeyUnlockResult.UnlockFailed -> MobileKeyAnalyticsEvent.DoorUnlockFailure(
                    unlockResult.error?.errorMessage().getOrDefault(UNLOCK_FAILED_FALLBACK_ERROR)
            )

            else -> MobileKeyAnalyticsEvent.DoorUnlockInitiated
        }

        mobileKeyCardAnalytics.trackMobileKeyAction(
                event = analyticsEvent,
                viewName = MobileKeyBottomSheetViewModel.CARD_VIEW_PAGE_NAME,
                propertyCode = propertyCode,
                vendorName = roomKey.vendor.name,
                roomNumber = roomKey.roomNumber,
                sharedKeyToken = sharedKeyToken,
                isAutoUnlockEnabled = isAutoUnlockEnabled
        )
    }

    /**
     *  Handles on click for the cancel button
     */
    fun onClickCancel() {
        shouldShowSecondErrorText = false
        stopUnlocking()

        mobileKeyCardAnalytics.trackUnlockCancelled(
                isRecipientFlow = !sharedKeyToken.isNullOrEmpty(),
                isAutoUnlock = isAutoUnlockEnabled,
                viewName = MobileKeyBottomSheetViewModel.CARD_VIEW_PAGE_NAME
        )
        navigateBackAndCleanUp()
    }

    private fun stopUnlocking() {
        roomKey.vendor.let {
            scope.launch {
                mobileKeyRepo.stopUnlocking(
                        vendor = it,
                        confirmationNumber = confirmationNumber
                )
            }
        }
    }

    fun onClickMobileKeyTutorial() = actions.sendEvent(MobileKeyEvents.NavigateToMobileKeyTutorial)

    /**
     * Sends an event that opens a dialer with the property phone number
     */
    fun onClickCallFrontDesk() {
        if (propertyPhone.isNotEmpty()) {
            actions.sendEvent(MobileKeyEvents.NavigateToPhoneCall(propertyPhone))
        }
    }

    /**
     * Resets the current view model's state and begins navigation back from the unlock flow
     */
    private fun navigateBackAndCleanUp() {
        actions.sendEvent(MobileKeyEvents.NavigateBackFromUnlockFlow)
    }
}

data class MobileKeyUnlockState(
        val roomNumberHidden: Boolean = false,
        val brandName: String? = null,
        val brandCode: String? = null,
        val propertyCode: String? = null,
        val hasUniqueLogo: Boolean = false,
        val unlockingResult: MobileKeyUnlockResult? = null,
)

/**
 * Call backs can be defined here so that we can initiate code from MobileKeyViewModel
 */
interface MobileKeyUnlockActions : NestedVMProvider<MobileKeyEvents>

/**
 *
 * Required data to begin the mobile key unlock process
 *
 * @param confirmationNumber - the trip id which is used to get the MK
 * @param startDate - the start date of the trip associated to the MK
 * @param endDate - the end date of the trip associated to the MK
 * @param propertyCode - the property of the MK
 * @param brandCode - the brand code of the property
 * @param brandName - the brand name of the property
 * @param hasUniqueLogo - if the property has a unique logo
 * @param sharedKeyToken - the shared token if applicable
 * @param isOTAReservation - true if the reservation is through an online travel agency (OTA)
 * @param travelAgentId - the OTA reservation agent ID. This is only applicable when [isOTAReservation] is true
 * @param creatorId - the OTA reservation creator ID. This is only applicable when [isOTAReservation] is true
 * @param propertyPhone - first phone number from the list of numbers on the [PropertyInfoModel]
 * @param roomKey - mobile key tied to the reservation
 * @param isAutoUnlockEnabled - true if the unlock was initiated from an auto unlock CTA
 */
data class MobileKeyUnlockParams(
        val confirmationNumber: String,
        val startDate: String,
        val endDate: String,
        val propertyCode: String,
        val brandCode: String,
        val brandName: String,
        val hasUniqueLogo: Boolean,
        val sharedKeyToken: String?,
        val isOTAReservation: Boolean,
        val travelAgentId: String?,
        val creatorId: String?,
        val propertyPhone: String,
        val roomKey: RoomKey,
        val isAutoUnlockEnabled: Boolean
)

fun MobileKeyUnlockResult?.shouldShowSuccessAnimation(): Boolean {
    return this is MobileKeyUnlockResult.Success
}

/**
 *  Returns true for the error cases where we should show the try again animation
 */
fun MobileKeyUnlockResult?.shouldShowTryAgainAnimation(): Boolean {
    return this is MobileKeyUnlockResult.Timeout ||
            this is MobileKeyUnlockResult.UnlockFailed ||
            this is MobileKeyUnlockResult.KeyNotFound
}
