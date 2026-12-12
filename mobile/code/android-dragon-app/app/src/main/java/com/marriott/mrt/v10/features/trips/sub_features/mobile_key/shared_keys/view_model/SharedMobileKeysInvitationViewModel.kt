package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.mobile_key.DeviceRegistrationStatus
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKey
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKeyDetailsModel
import com.marriott.mrt.v10.core.persistence.models.shared_key.RecipientSharedKeysModel
import com.marriott.mrt.v10.core.persistence.models.shared_key.SharedKeyStatus
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.mobile_key.MobileKeyRepository
import com.marriott.mrt.v10.core.repositories.mobile_key.builders_legacy.MobileKeyRegistrationType
import com.marriott.mrt.v10.core.repositories.observeNoCache
import com.marriott.mrt.v10.core.repositories.shared_key.AcceptMobileKeyInvitationParams
import com.marriott.mrt.v10.core.repositories.shared_key.SharedKeyRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.trips.common.MobileKeyDeviceRegistrator
import com.marriott.mrt.v10.features.trips.common.MobileKeyRegistratorImpl
import com.marriott.mrt.v10.features.trips.common.RegistrationResult
import com.marriott.mrt.v10.features.trips.common.VerifyDeviceRegistrationParams
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.common.MobileKeyCardAnalytics
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SharedMobileKeysInvitationViewModel @Inject constructor(
        private val applicationScope: CoroutineScope,
        private val configRepository: ConfigRepository,
        private val userRepository: UserRepository,
        private val sharedKeyRepository: SharedKeyRepository,
        private val mobileKeyRepository: MobileKeyRepository,
        private val contentResolver: MRTContentResolver,
        private val sharedKeyAnalytics: SharedMobileKeyAnalytics,
        private val mobileKeyAnalytics: MobileKeyCardAnalytics,
        private val featureFlagRepository: FeatureFlagRepository,
) : MarriottBaseViewModel<SharedMobileKeysInvitationState, SharedMobileKeysInvitationEvents>(),
        MobileKeyDeviceRegistrator by MobileKeyRegistratorImpl(
                mobileKeyRepository,
                mobileKeyAnalytics,
                featureFlagRepository,
                sharedKeyAnalytics.pageName(),
                TAG
        ) {

    companion object {
        private val TAG = SharedMobileKeysInvitationViewModel::class.java.simpleName
    }

    private var sharedKeyToken: String? = ""
    private var lockVendor: MobileKeyVendor? = null
    private var registrationStatus: DeviceRegistrationStatus? = null
    private var recipientSharedKey: RecipientSharedKey? = null

    override fun buildInitialState(): SharedMobileKeysInvitationState = SharedMobileKeysInvitationState()

    init {
        viewModelScope.launch {
            val userInfo = userRepository.userInfo.observeUser().filterTerminalValues().firstOrNull()

            updateState {
                copy(
                        customerGivenName = userInfo?.value()?.getUserFirstName().orEmpty()
                )
            }
        }
    }

    fun onCloseButton() {
        sendEvent(SharedMobileKeysInvitationEvents.Close)
    }

    /**
     * Callback when user clicks to accept the shared mobile key.
     *
     * This makes the following API calls needed to complete the recipient invitation flow.
     * 1. Validate the token to make sure it is not expired
     * 2. Fetch recipient shared key details to get photo ID requirement flag, MK vendor, and shared key status
     * 3. Register device / bind reservation
     * 4. Update MPG to accept the shared mobile key
     */
    fun onAcceptKeyButton() {
        sharedKeyToken?.orNull()?.let { token ->
            CrashReporter.startTransaction(CrashReporterConstants.TRANSACTION_SHARED_KEY_RECIPIENT_ACCEPT)
            showLoading(true)
            viewModelScope.launch {
                val rewardsNumberDeferred = async {
                    userRepository.rewards.observeUser().filterTerminalValues().first().value()?.rewardsNumber
                }

                val validateTokenDeferred = async {
                    sharedKeyRepository.validateToken(
                            sharedKeyToken = token
                    )
                }
                // First, validate the shared key token
                val rewardsNumber = rewardsNumberDeferred.await()
                val validateToken = validateTokenDeferred.await()

                if (rewardsNumber != null && validateToken.isSuccess) {
                    recipientSharedKey = validateToken.value()
                    recipientSharedKey?.let { sharedKey ->
                        val recipientSharedKeyDetails = sharedKeyRepository
                                .getRecipientSharedKeyDetails(
                                        rewardsNumber = rewardsNumber,
                                        sharedKey = sharedKey
                                ).observeNoCache().filterTerminalValues().first().value()

                        if (recipientSharedKeyDetails?.sharedKeyStatus == SharedKeyStatus.INVITED) {
                            lockVendor = recipientSharedKeyDetails.lockVendor
                            registrationStatus = recipientSharedKeyDetails.sharedKeyRegistrationStatus
                            if (recipientSharedKeyDetails.isPhotoIdRequired) {
                                showLoading(false)
                                sendEvent(SharedMobileKeysInvitationEvents.DisplayPhotoIdRequiredDialog)
                                CrashReporter.endTransaction(CrashReporterConstants.TRANSACTION_SHARED_KEY_RECIPIENT_ACCEPT)
                            } else {
                                attemptMobileKeyRegistration()
                            }
                        } else {
                            showKeyUnavailableError()
                        }
                    } ?: run {
                        showKeyUnavailableError()
                    }
                } else {
                    showKeyUnavailableError()
                }
            }
        }
    }

    private fun showKeyUnavailableError() {
        showLoading(false)
        sendEvent(SharedMobileKeysInvitationEvents.DisplaySharedKeyUnavailableDialog)
        CrashReporter.failTransaction(CrashReporterConstants.TRANSACTION_SHARED_KEY_RECIPIENT_ACCEPT)
    }

    /**
     * Callback when user clicks to accept or dismiss the photo ID requirement dialog.
     *
     * @param isAccepted if the user accepts photo ID requirement.
     */
    fun onPhotoIdRequiredDialogClicked(isAccepted: Boolean) {
        if (isAccepted) {
            viewModelScope.launch {
                showLoading(true)
                attemptMobileKeyRegistration()
            }
        } else {
            showLoading(false)
        }
    }

    fun onDisplayTermsOfUse() {
        viewModelScope.launch {
            val configModel = configRepository.config().first()
            val url = configModel.getFullMobileNativeAppLink(
                    key = ConfigModelKeys.KEY_DIGITAL_KEY_TERMS_AND_CONDITIONS_URL,
                    contentResolver = contentResolver
            )
            sendEvent(SharedMobileKeysInvitationEvents.DisplayTermsOfUse(url))
        }
    }

    /**
     * Function to pass the Shared Key token to the modal.
     *
     * @param sharedKeyToken contained the shared key token
     */
    fun setToken(sharedKeyToken: String) {
        this.sharedKeyToken = sharedKeyToken
    }

    /**
     * Performs Mobile Key device registration logic then submits request to accept shared key.
     */
    private suspend fun attemptMobileKeyRegistration() {
        CrashReporter.startTransaction(CrashReporterConstants.TRANSACTION_MOBILE_KEY_SHARED_KEY_REGISTRATION)
        val registrationStatus = registrationStatus ?: return
        val vendor = lockVendor ?: return

        recipientSharedKey?.let {
            when (
                verifyDeviceRegistration(
                        VerifyDeviceRegistrationParams(
                                confirmationNumber = it.tripId,
                                propertyCode = it.propertyCode,
                                startDate = it.startDate,
                                endDate = it.endDate,
                                lockVendor = vendor,
                                sharedKeyToken = it.sharedKeyToken,
                                deviceRegistrationStatus = registrationStatus,
                                registrationType = MobileKeyRegistrationType.SHARE
                        )
                )
            ) {
                RegistrationResult.Complete -> {
                    submitAcceptInvite()
                    CrashReporter.endTransaction(CrashReporterConstants.TRANSACTION_MOBILE_KEY_SHARED_KEY_REGISTRATION)
                }

                is RegistrationResult.Error -> {
                    showLoading(false)
                    sendEvent(SharedMobileKeysInvitationEvents.DisplayErrorMessage)
                    CrashReporter.failTransaction(CrashReporterConstants.TRANSACTION_MOBILE_KEY_SHARED_KEY_REGISTRATION)
                    CrashReporter.failTransaction(CrashReporterConstants.TRANSACTION_SHARED_KEY_RECIPIENT_ACCEPT)
                }
            }
        }
    }

    /**
     * Submits request to accept the shared mobile key invitation.
     * This will update the shared key status from being 'Invited' to 'Accepted'.
     */
    private fun submitAcceptInvite() = viewModelScope.launch {
        val userInfo = userRepository.userInfo.observeUser().filterTerminalValues().firstOrNull()
        val userRewards = userRepository.rewards.observeUser().filterTerminalValues().firstOrNull()

        recipientSharedKey?.let { sharedKey ->
            when (
                sharedKeyRepository.updateAcceptMobileKeyInvitation(
                        AcceptMobileKeyInvitationParams(
                                sharedKey = sharedKey,
                                recipientGivenName = userInfo?.value()?.getUserFirstName().orEmpty(),
                                recipientSurname = userInfo?.value()?.getUserLastName().orEmpty(),
                                recipientRewardsNumber = userRewards?.value()?.rewardsNumber.orEmpty(),
                                recipientRewardsLevel = userRewards?.value()?.currentLevelType.orEmpty(),
                                recipientRewardsLevelDescription = userRewards?.value()?.currentLevelTypeDescription.orEmpty(),
                                mobileKeyVendor = lockVendor,
                                customerId = userRewards?.value()?.altCustomerId.orEmpty()
                        )
                )
            ) {
                is LoadingState.Success -> {
                    sharedKeyAnalytics.trackSharedKeyAccepted(sharedKeyToken)
                    // First refresh shared keys and recipient key details
                    refreshSharedKeyData(
                            rewardsNumber = userRewards?.value()?.rewardsNumber.orEmpty(),
                            sharedKey = sharedKey
                    )
                    // Display success toast and dismiss model
                    showLoading(false)
                    sendEvent(SharedMobileKeysInvitationEvents.DisplayAcceptedDialog)
                    sendEvent(SharedMobileKeysInvitationEvents.SuccessDismissDialog)
                    CrashReporter.endTransaction(CrashReporterConstants.TRANSACTION_SHARED_KEY_RECIPIENT_ACCEPT)
                }

                else -> {
                    showLoading(false)
                    sendEvent(SharedMobileKeysInvitationEvents.DisplayErrorMessage)
                    CrashReporter.failTransaction(CrashReporterConstants.TRANSACTION_SHARED_KEY_RECIPIENT_ACCEPT)
                }
            }
        }
    }

    /**
     * Call to refresh [RecipientSharedKeysModel] and [RecipientSharedKeyDetailsModel] after
     * accepting SMK invitation.
     *
     * @param rewardsNumber the recipient's rewards number.
     * @param sharedKey the shared key.
     */
    private fun refreshSharedKeyData(
            rewardsNumber: String,
            sharedKey: RecipientSharedKey
            ) {
        applicationScope.launch {
            val deferredKeysList = async {
                sharedKeyRepository.getRecipientSharedKeys()
                        .observeNoCache().filterTerminalValues().first()
            }
            val deferredKeyDetails = async {
                sharedKeyRepository.getRecipientSharedKeyDetails(
                        rewardsNumber = rewardsNumber,
                        sharedKey = sharedKey
                ).observeNoCache().filterTerminalValues().first()
            }
            listOf(deferredKeysList, deferredKeyDetails).awaitAll()
        }
    }

    private fun showLoading(isLoading: Boolean) {
        updateState { copy(isAcceptButtonLoading = isLoading) }
    }
}
