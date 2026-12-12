package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.branch.BranchDeepLinkData
import com.marriott.mrt.v10.core.branch.BranchSDKManager
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Screen.MOBILE_KEY_SHARE
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.shared_key.PendingInvite
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.repositories.cachePolicyNoCache
import com.marriott.mrt.v10.core.repositories.cachePolicyNoExpire
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.shared_key.SharedKeyRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class ShareYourKeyViewModel @Inject constructor(
        private val applicationScope: CoroutineScope,
        private val configRepository: ConfigRepository,
        private val sharedKeyRepository: SharedKeyRepository,
        private val tripsRepo: TripsRepository,
        private val contentResolver: MRTContentResolver,
        private val dateResolver: MRTDateResolver,
        private val shareYourKeyAnalytics: ShareYourKeyAnalytics
) : MarriottBaseViewModel<ShareYourKeyState, ShareYourKeyEvents>(shareYourKeyAnalytics) {
    private val TAG = ShareYourKeyViewModel::class.java.simpleName
    private var tripId: String = ""
    private var tripsModel: TripsModel? = null
    private var trip: Trip? = null

    private val expirationDateFormatter by lazy {
        dateResolver.getDateFormatterWithTimeZone(
                R.string.DATE_TIME_WITH_MILLIS_AND_TIME_ZONE,
            timeZone = "UTC"
        )
    }

    override fun buildInitialState(): ShareYourKeyState = ShareYourKeyState()

    fun init(tripId: String) {
        this.tripId = tripId
        loadActiveTrips()
    }

    fun navigateBack() {
        sendEvent(ShareYourKeyEvents.NavigateBack)
    }

    fun shareButtonContinue() {
        // trip should never be null
        val currentTrip = trip ?: return

        currentState.guestName?.orNull()?.let { guestName ->
            createSharedKeyInvitation(guestName, currentTrip)
        } ?: run {
            nameTextViewWatcher(currentState.guestName.orEmpty())
        }
    }

    fun displayTermsOfUse() {
        viewModelScope.launch {
            val configModel = configRepository.config().first()
            val url = configModel.getFullMobileNativeAppLink(
                    key = ConfigModelKeys.KEY_DIGITAL_KEY_TERMS_AND_CONDITIONS_URL,
                    contentResolver = contentResolver
            )
            sendEvent(ShareYourKeyEvents.DisplayTermsOfUse(url))
        }
    }

    // Temporary solution until error story comes
    val nameTextViewWatcher = fun(input: String) {
        updateState {
            copy(
                    errorMessage = if (input.isEmpty()) {
                        R.string.MOBILE_KEY_SHARE_YOUR_KEY_ERROR
                    } else {
                        null
                    },
                    guestName = input
            )
        }
    }

    /**
     * Tries to create a shared key token and update Mpg to assign recipient name.
     *
     * @param guestName: name of the recipient we want to give the key to
     * @param trip: trip that we want to create a key for
     */
    private fun createSharedKeyInvitation(
            guestName: String,
            trip: Trip,
    ) = viewModelScope.launch {
        CrashReporter.startTransaction(
                CrashReporterConstants.TRANSACTION_SHARED_KEY_SENDER_CREATE_KEY
        )
        showProgress(true)

        when (
            val sharedKeyTokenData = sharedKeyRepository.createSharedKeyToken(
                    tripId = tripId,
                    itemId = trip.itemId,
                    propertyCode = trip.propertyCode,
                    startDate = trip.startDate,
                    endDate = trip.endDate
            )
        ) {
            is LoadingState.Success -> {
                shareYourKeyAnalytics.trackInvitationButtonClicked(sharedKeyTokenData.value.token)

                when (
                    sharedKeyRepository.confirmSharedKeyInvitationSent(
                            trip = trip,
                            acceptedSharedKeyTermsAndConditions = true,
                            recipientNickName = guestName,
                            sharedKeyToken = sharedKeyTokenData.value.token,
                            tokenExpiryTime = sharedKeyTokenData.value.expiryTime
                    )
                ) {
                    is LoadingState.Success -> {
                        tripsRepo.forceRefreshTripDetails(tripId)
                        val tripDetailsModelState = tripsRepo.getTripDetails(tripId)
                        val tripDetails = tripDetailsModelState.observe(
                                cachePolicyNoExpire,
                                cachePolicyNoCache
                        ).filterTerminalValues().first()
                        tripDetails.value()?.sharedKeyTokenExpirationPeriod?.let {
                            createKeyShareDeeplink(
                                    sharedKeyToken = sharedKeyTokenData.value.token,
                                    sharedKeyTokenExpiryDateTime = sharedKeyTokenData.value.expiryTime,
                                    sharedKeyTokenExpirationPeriod = it
                            )
                        }
                    }

                    else -> {
                        showErrorAndHideProgress()
                        CrashReporter.failTransaction(
                                CrashReporterConstants.TRANSACTION_SHARED_KEY_SENDER_CREATE_KEY
                        )
                    }
                }
            }

            else -> {
                showErrorAndHideProgress()
                CrashReporter.failTransaction(
                        CrashReporterConstants.TRANSACTION_SHARED_KEY_SENDER_CREATE_KEY
                )
            }
        }
    }

    /**
     * Loads the user's Trips and get the current trip
     */
    private fun loadActiveTrips() =
            viewModelScope.launch {
                tripsRepo.getTrips(status = TripStatus.ACTIVE).observeTrips().filterTerminalValues()
                        .first().let { ls: LoadingState<TripsModel> ->
                            if (ls.isSuccess) {
                                tripsModel = ls.value()
                                trip = tripsModel?.getTripById(tripId)
                                if (trip == null) {
                                    showErrorAndHideProgress()
                                    TLogger.e(TAG, "loadActiveTrips: trip is null")
                                }
                            } else {
                                showErrorAndHideProgress()
                                TLogger.e(TAG, "loadActiveTrips: can't get trip")
                            }
                        }
            }

    /**
     * This function is used to create Deeplink URL using branch IO
     *
     * @param sharedKeyToken - The shared key token created using EAPI
     * @param sharedKeyTokenExpiryDateTime - The UTC date/time when sharedKeyToken expires, e.g. "2023-08-14T18:47:27.912242Z"
     * @param sharedKeyTokenExpirationPeriod - The token expiration period in format "hh:mm"
     */
    private fun createKeyShareDeeplink(
            sharedKeyToken: String,
            sharedKeyTokenExpiryDateTime: String,
            sharedKeyTokenExpirationPeriod: String
    ) {
        val contentExpiration: Date? = try {
            expirationDateFormatter.parse(sharedKeyTokenExpiryDateTime)
        } catch (e: Exception) {
            TLogger.d(TAG, "Error parsing sharedKeyTokenExpiryDateTime: $e")
            null
        }

        val deepLinkData = BranchDeepLinkData(
                linkPropertyFeature = LINK_PROPERTIES_FEATURE_SHARING,
                contentExpiration = contentExpiration,
                linkPropertyParams = buildMap {
                    put(DeepLinkConstants.Param.FUNCTION_ID, MOBILE_KEY_SHARE)
                    put(DeepLinkConstants.Param.SHARED_KEY_TOKEN, sharedKeyToken)
                }
        )
        BranchSDKManager.generateBranchDeepLink(deepLinkData) { url, error ->
            if (error == null) {
                url?.orNull()?.let {
                    TLogger.d(TAG, "Creating key share deep link: $it")
                    showProgress(false)
                    val linkExpirationAsPlurals =
                            getLinkExpirationAsPlurals(sharedKeyTokenExpirationPeriod)
                    val shareKeyContent = contentResolver.getString(
                            R.string.MOBILE_KEY_SHARE_KEY_INVITATION_TITLE, linkExpirationAsPlurals,
                            it
                    )
                    applicationScope.launch {
                        // Application scope used here because we are navigating away from this VM to show share sheet
                        // Operation needs the time to complete, navigation and cancellation of thread can occur before completion
                        sharedKeyRepository.addInvitedSharedKey(
                                tripId = tripId,
                                pendingInvite = PendingInvite(
                                        sharedKeyToken,
                                        url
                                )
                        )
                    }
                    sendEvent(ShareYourKeyEvents.NavigateToShare(shareKeyContent = shareKeyContent))
                    sendEvent(ShareYourKeyEvents.NavigateBack)
                    CrashReporter.endTransaction(
                            CrashReporterConstants.TRANSACTION_SHARED_KEY_SENDER_CREATE_KEY
                    )
                } ?: run {
                    TLogger.e(TAG, "Error creating key share deep link: No url")
                    showErrorAndHideProgress()
                    CrashReporter.failTransaction(
                            CrashReporterConstants.TRANSACTION_SHARED_KEY_SENDER_CREATE_KEY
                    )
                }
            } else {
                TLogger.e(TAG, "Error creating key share deep link: $error")
                showErrorAndHideProgress()
                CrashReporter.failTransaction(
                        CrashReporterConstants.TRANSACTION_SHARED_KEY_SENDER_CREATE_KEY
                )
            }
        }
    }

    /**
     * This function will check the difference between the sharedKeyTokenExpiryTime and the current time
     * if it's more than 1 hour, it will return "The invite will expire in X hour(s)"
     * otherwise it will use the minutes and will return "The invite will expire in X minute(s)",
     * The expected format for sharedKeyTokenExpirationPeriod should always will be "hh:mm"
     */
    private fun getLinkExpirationAsPlurals(sharedKeyTokenExpirationPeriod: String): String {
        var expirationInHours = 0
        var expirationInMinutes = 0
        // The expected format for sharedKeyTokenExpirationPeriod should always should be "hh:mm"
        // try / catch just in case
        try {
            sharedKeyTokenExpirationPeriod.split(":").let { elements ->
                expirationInHours = elements[0].toInt()
                expirationInMinutes = elements[1].toInt()
            }
        } catch (e: Exception) {
            TLogger.e(
                    TAG,
                    "Error creating getLinkExpirationAsPlurals : $e for $sharedKeyTokenExpirationPeriod"
            )
        }
        // no negative, just in case.
        if (expirationInMinutes < 0) expirationInMinutes = 0

        return if (expirationInHours < 1) {
            contentResolver.getQuantityString(
                    R.plurals.MOBILE_KEY_SHARE_KEY_INVITE_EXPIRATION_MINUTES,
                    expirationInMinutes,
                    expirationInMinutes
            )
        } else {
            contentResolver.getQuantityString(
                    R.plurals.MOBILE_KEY_SHARE_KEY_INVITE_EXPIRATION_HOURS,
                    expirationInHours,
                    expirationInHours
            )
        }
    }

    private fun showProgress(inProgress: Boolean) {
        updateState {
            copy(
                    inProgress = inProgress
            )
        }
    }

    private fun showErrorAndHideProgress() {
        showProgress(false)
        sendEvent(ShareYourKeyEvents.DisplayErrorMessage)
    }

    companion object {
        private const val TAG = "ShareYourKeyViewModel"
        private const val LINK_PROPERTIES_FEATURE_SHARING = "sharing"
    }
}
