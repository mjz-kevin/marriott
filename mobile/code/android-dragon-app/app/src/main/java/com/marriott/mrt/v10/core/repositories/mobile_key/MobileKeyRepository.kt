package com.marriott.mrt.v10.core.repositories.mobile_key

import com.marriott.lockframework.v2.KeyManager
import com.marriott.lockframework.v2.model.LockInfo
import com.marriott.lockframework.v2.model.MobileKeyRegistrationResult
import com.marriott.lockframework.v2.model.MobileKeySyncResult
import com.marriott.lockframework.v2.model.MobileKeyUnlockResult
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.lockframework.v2.model.RoomKey
import com.marriott.lockframework.v2.model.description
import com.marriott.lockframework.v2.model.errorMsg
import com.marriott.lockframework.v2.model.isRegistered
import com.marriott.lockframework.v2.model.toMobileKeyError
import com.marriott.lockframework.v2.model.vendorRegistrationToken
import com.marriott.lockframework.v2.util.MobileKeyError
import com.marriott.lockframework.v2.util.MobileKeyException
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.mapToLoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.features.in_stay.in_stay.InStayUtils
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants
import com.marriott.mrt.v10.core.persistence.daos.trips.TripsDao
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.mobile_key.DeviceRegistrationStatus
import com.marriott.mrt.v10.core.persistence.models.mobile_key.MobileKeyStatus
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.mobile_key.builders_legacy.LegacyMPGKeyUsedBuilder
import com.marriott.mrt.v10.core.repositories.mobile_key.builders_legacy.LegacyMobileKeyRegistrationBuilder
import com.marriott.mrt.v10.core.repositories.mobile_key.builders_legacy.MPGReportBuilder
import com.marriott.mrt.v10.core.repositories.mobile_key.builders_legacy.MobileKeyRegistrationType
import com.marriott.mrt.v10.core.repositories.shared_key.builders_legacy.LegacyUpdateRecipientSharedMobileKeyBuilder
import com.marriott.mrt.v10.core.util.DateUtils.isWithinOneMinute
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.formatCal
import com.marriott.mrt.v10.core.util.date.formatDate
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.common.MobileKeyAnalyticsEvent
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.common.MobileKeyAnalyticsEvent.KeyDownloadFailure
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.common.MobileKeyAnalyticsEvent.KeyDownloadInitiated
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.common.MobileKeyAnalyticsEvent.KeyDownloadSuccess
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.common.MobileKeyCardAnalytics
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.TimeZone
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository that provides accessors for Mobile Key basic functions and Mobile Key data.
 */
@Singleton
class MobileKeyRepository @Inject constructor(
        private val authManager: AuthManager,
        private val keyManager: KeyManager,
        private val applicationScope: CoroutineScope,
        private val mobileKeyTripBindBuilder: MobileKeyTripBindBuilder,
        private val legacyMobileKeyRegistrationBuilder: LegacyMobileKeyRegistrationBuilder,
        private val registrationTokenBuilder: MobileKeyRegistrationTokenBuilder,
        private val legacyUpdateRecipientSharedMobileKeyBuilder: LegacyUpdateRecipientSharedMobileKeyBuilder,
        private val confirmDeviceRegistrationBuilder: ConfirmDeviceRegistrationBuilder,
        private val mpgReportBuilder: MPGReportBuilder,
        private val legacyMpgKeyUsedBuilder: LegacyMPGKeyUsedBuilder,
        private val dateResolver: MRTDateResolver,
        private val tripsDao: TripsDao,
        private val mobileKeyCardAnalytics: MobileKeyCardAnalytics,
        private val featureFlagRepository: FeatureFlagRepository,
        private val reportMobileKeyDownloadBuilder: ReportMobileKeyDownloadBuilder,
        private val reportMobileKeyUsedBuilder: ReportMobileKeyUsedBuilder
) {
    private val tag = "MK_REPO"
    private val mkReportDateTimeFormat by lazy {
        dateResolver.getDateFormatter(R.string.DATE_TIME_WITH_TIME_ZONE).apply {
            timeZone = TimeZone.getTimeZone("GMT")
        }
    }

    private val tripsProvisioning: MutableStateFlow<MutableSet<String>> = MutableStateFlow(mutableSetOf())
    private val vendorsRegistering: MutableStateFlow<MutableSet<MobileKeyVendor>> = MutableStateFlow(mutableSetOf())

    /**
     * Stop the unlocking process for a vendor
     *
     * @param vendor - the vendor to stop unlocking process
     * @param confirmationNumber - the trip id associated with the lock
     */
    suspend fun stopUnlocking(vendor: MobileKeyVendor, confirmationNumber: String) {
        keyManager.stopUnlock(vendor, confirmationNumber)
        CrashReporter.cancelledTransaction(CrashReporterConstants.TRANSACTION_MOBILE_KEY_UNLOCK_DOOR)
    }

    /**
     * This function will send the message to unlock the door and return the outcome
     *
     * @param confirmationNumber - the trip model for the unlock
     * ---Analytics Parameters---
     * @param propertyCode - property code where the lock is located
     * @param startDate - start date of the reservation tied to the key
     * @param endDate - end date of the reservation tied to the key
     * @param vendor - the vendor of the key
     * @param sharedKeyToken - the shared key token
     */
    suspend fun unlockDoor(
            confirmationNumber: String,
            propertyCode: String,
            startDate: String,
            endDate: String,
            vendor: MobileKeyVendor,
            sharedKeyToken: String?
    ): MobileKeyUnlockResult {
        // Start Embrace moment - MK unlock
        CrashReporter.startTransaction(CrashReporterConstants.TRANSACTION_MOBILE_KEY_UNLOCK_DOOR)
        val durationStart = System.currentTimeMillis()
        // Invoke lock framework to perform door unlock
        val result = keyManager.unlock(confirmationNumber)
        val durationEnd = System.currentTimeMillis()
        // Report result to Embrace and MPG/OSD
        reportUnlockOperation(
                result = result,
                confirmationNumber = confirmationNumber,
                startDate = startDate,
                endDate = endDate,
                propertyCode = propertyCode,
                vendor = vendor,
                sharedKeyToken = sharedKeyToken,
                duration = durationEnd - durationStart
        )
        return result
    }

    /**
     * If the mobile key is downloaded for a given reservation
     *
     * @param confirmationNumber The reservation's ID
     */
    suspend fun isKeyDownloaded(
            confirmationNumber: String
    ): Boolean = keyForConfirmationNumber(confirmationNumber) != null

    /**
     * Obtains the mobile key downloaded for a given reservation
     *
     * @param confirmationNumber The reservation's ID
     */
    suspend fun keyForConfirmationNumber(
            confirmationNumber: String
    ): RoomKey? = keyManager.keyForConfirmationNumber(confirmationNumber)

    /**
     * A flow for mobile key downloaded for a given reservation
     *
     * @param confirmationNumber The reservation's ID
     */
    fun keyForConfirmationNumberFlow(
            confirmationNumber: String
    ): Flow<RoomKey?> = keyManager.keyForConfirmationNumberFlow(confirmationNumber)

    /**
     * Get all keys downloaded for a specific vendor.
     * Used for MK Diagnostics to determine the latest keys being issued for each vendor.
     *
     * @param vendor - The [MobileKeyVendor] value
     */
    suspend fun keysForVendor(vendor: MobileKeyVendor): List<RoomKey> = keyManager.keysForVendor(vendor)

    /**
     * Obtains the mobile key downloaded for a given reservation
     *
     * @param confirmationNumbers list of confirmation numbers
     */
    fun getMobileKeysDownloaded(
            confirmationNumbers: List<String>
    ): Flow<List<RoomKey>> = keyManager.keysForConfirmationNumbers(confirmationNumbers)

    /**
     * Returns if Vendor SDK is registered.
     * If vendor is not activated, wait for SDK to startup before checking registration.
     *
     * @param lockVendor The [MobileKeyVendor] value
     * @return Boolean if SDK is registered.
     */
    suspend fun isVendorSDKRegistered(lockVendor: MobileKeyVendor): Boolean = keyManager.isRegistered(lockVendor)

    /**
     * This function will attempt to register the device with the proper MK vendor, link the device to
     * reservation, and download a key if one is ready for download. This process is meant to run automatically.
     * Separate functions to perform these manually are provided.
     *
     * @param tripDetails - this [TripDetailsModel] object contains needed information to determine the current Trip status
     * @param registrationType - where the registration request is originating from. See [MobileKeyRegistrationType]
     * @param skipRegistration - whether registration step should be skipped.
     * @return an updated [DeviceRegistrationStatus] if registration was performed, otherwise [tripDetails]'s existing mobileKeyRegistrationStatus.
     */
    suspend fun provisionMobileKeyIfNeeded(
            tripDetails: TripDetailsModel,
            registrationType: MobileKeyRegistrationType,
            skipRegistration: Boolean = false
    ): DeviceRegistrationStatus? {
        var mobileKeyRegistrationStatus = tripDetails.mobileKeyRegistrationStatus
        val vendor = tripDetails.roomDetails.lockVendor ?: return mobileKeyRegistrationStatus
        tripsDao.getTrips(TripStatus.ACTIVE)?.getTripById(tripDetails.confirmationNumber)
                ?.let provision@{ trip ->
                    try {
                        /*
                         * If provisioning for a trip is already in flight, do not allow duplicates.
                         */
                        if (tripsProvisioning.value.contains(tripDetails.confirmationNumber)) {
                            TLogger.d(
                                    tag,
                                    "Mobile Key provisioning for ${tripDetails.confirmationNumber} already in progress."
                            )
                            return@provision
                        } else {
                            TLogger.d(tag, "Mobile Key provisioning for ${tripDetails.confirmationNumber}")
                            tripsProvisioning.value.add(tripDetails.confirmationNumber)
                        }

                        TLogger.d(
                                tag,
                                "Provisioning Mobile Key for ${tripDetails.confirmationNumber}, skipRegistration: $skipRegistration"
                        )
                        CrashReporter.startTransaction(CrashReporterConstants.TRANSACTION_MOBILE_KEY_PROVISION)

                        //Registration
                        val registrationResult = if (!skipRegistration && tripDetails.status == Status.CHECK_IN_ELIGIBLE) {
                            TLogger.d(tag, "Provisioning: Checking if ${vendor.vendorName} needs registration.")
                            registerDevice(
                                    vendor = vendor,
                                    registrationStatus = tripDetails.mobileKeyRegistrationStatus,
                                    registrationType = registrationType,
                                    confirmationNumber = trip.confirmationNumber,
                                    startDate = trip.startDate,
                                    endDate = trip.endDate,
                                    propertyCode = trip.propertyCode
                            )
                        } else if (isRegistered(vendor, tripDetails.mobileKeyRegistrationStatus)) {
                            MobileKeyRegistrationResult.AlreadyRegistered
                        } else {
                            null
                        }

                        if (registrationResult != null) {
                            mobileKeyRegistrationStatus = handleRegistrationResult(
                                    registrationResult = registrationResult,
                                    trip = trip,
                                    tripDetails = tripDetails,
                                    registrationType = registrationType,
                                    mobileKeyRegistrationStatus = mobileKeyRegistrationStatus,
                            )
                        }

                        tripsProvisioning.value.remove(tripDetails.confirmationNumber)
                        CrashReporter.endTransaction(CrashReporterConstants.TRANSACTION_MOBILE_KEY_PROVISION)
                        TLogger.d(tag, "Provisioning Finished")
                    } catch (e: Exception) {
                        /*
                         * Handle any exceptions, especially CancellationException to ensure the
                         * confirmation number is removed the provisioning list to allow for future
                         * provisioning attempts.
                         */
                        TLogger.d(tag, "Provisioning Failed: ${e.message}")
                        withContext(NonCancellable) {
                            CrashReporter.cancelledTransaction(CrashReporterConstants.TRANSACTION_MOBILE_KEY_PROVISION)
                            tripsProvisioning.value.remove(tripDetails.confirmationNumber)
                        }
                    }
                }

        return mobileKeyRegistrationStatus
    }

    private suspend fun handleRegistrationResult(
            registrationResult: MobileKeyRegistrationResult?,
            trip: Trip,
            tripDetails: TripDetailsModel,
            registrationType: MobileKeyRegistrationType,
            mobileKeyRegistrationStatus: DeviceRegistrationStatus?,
    ): DeviceRegistrationStatus? = if (featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED
        )
    ) {
        if (registrationResult != MobileKeyRegistrationResult.AlreadyRegistered) {
            // Handle Registration Result for DTT
            confirmDeviceRegistration(
                    reservationInfo = trip.toReservationInfo(),
                    vendor = tripDetails.roomDetails.lockVendor!!,
                    mkError = registrationResult?.toMobileKeyError(),
                    registrationType = registrationType,
                    isDeviceRegistered = registrationResult?.isRegistered() ?: false
            ).value() ?: mobileKeyRegistrationStatus
        } else {
            mobileKeyRegistrationStatus
        }.also {
            if (registrationResult?.isRegistered() == true) {
                val key = keyManager.keyForConfirmationNumber(tripDetails.confirmationNumber)
                provisionKeyDownloadIfNeeded(
                        trip = trip,
                        tripDetails = tripDetails,
                        key = key,
                        vendor = tripDetails.roomDetails.lockVendor!!
                )
            }
        }
    } else {
        if (registrationResult?.isRegistered() == true) {
            val key = keyManager.keyForConfirmationNumber(tripDetails.confirmationNumber)
            val registrationStatus = bindMobileKeyForMPGIfNeeded(
                    key = key,
                    trip = trip,
                    tripDetails = tripDetails,
                    registrationResult = registrationResult,
                    mobileKeyRegistrationStatus = mobileKeyRegistrationStatus,
            )

            provisionKeyDownloadIfNeeded(
                    trip = trip,
                    tripDetails = tripDetails,
                    key = key,
                    vendor = tripDetails.roomDetails.lockVendor!!,
            )

            registrationStatus
        } else {
            mobileKeyRegistrationStatus
        }
    }

    private suspend fun bindMobileKeyForMPGIfNeeded(
            key: RoomKey?,
            trip: Trip,
            tripDetails: TripDetailsModel,
            registrationResult: MobileKeyRegistrationResult?,
            mobileKeyRegistrationStatus: DeviceRegistrationStatus?,
    ): DeviceRegistrationStatus? {
        var registrationStatus = mobileKeyRegistrationStatus

        if (shouldBindDeviceToTrip(tripDetails) && key == null) {
            TLogger.d(tag, "Provisioning: Binding - ${tripDetails.confirmationNumber}")
            val result = bindReservationToMPG(
                    confirmationNumber = tripDetails.confirmationNumber,
                    lockVendor = tripDetails.roomDetails.lockVendor,
                    propertyCode = trip.propertyCode,
                    startDate = trip.startDate
            )

            if (registrationResult == MobileKeyRegistrationResult.Success) {
                registrationStatus = result.value()
            }
        }

        return registrationStatus
    }

    /**
     * This performs the downloadKeys operation of the provisionMobileKeyIfNeeded flow. Used by
     * both MGP and DTT after a successful registration (SUCCESS, ALREADY_REGISTERED).
     */
    private suspend fun provisionKeyDownloadIfNeeded(
            trip: Trip,
            tripDetails: TripDetailsModel,
            key: RoomKey?,
            vendor: MobileKeyVendor
    ) {
        //Download
        val issueTime = tripDetails.roomDetails.keyTimeIssued?.toLongOrNull()?.let {
            Calendar.getInstance().apply {
                timeInMillis = it
            }
        }
        val isNotWithinOneMinuteOfIssue = key?.dateIssued?.let { issueTime?.isWithinOneMinute(it.toCalendar()) } == false
        if (tripDetails.roomDetails.mobileKeyStatus == MobileKeyStatus.KEY_READY &&
                key == null || isNotWithinOneMinuteOfIssue
        ) {
            TLogger.d(tag, "Provisioning: Key Download - ${tripDetails.confirmationNumber}")
            downloadKeys(
                    vendor = vendor,
                    confirmationNumber = tripDetails.confirmationNumber,
                    startDate = trip.startDate,
                    endDate = trip.endDate,
                    propertyCode = trip.propertyCode,
                    roomNumber = tripDetails.roomDetails.roomNumber,
                    autoDownload = true
            )
        }
    }

    /**
     * This function will check if the device is registered with both the vendor and MPG
     *
     * @param vendor - the mobile key vendor
     * @param mpgDeviceRegistrationStatus - MPG device registration status
     */
    private suspend fun isRegistered(
            vendor: MobileKeyVendor,
            mpgDeviceRegistrationStatus: DeviceRegistrationStatus?
    ): Boolean {
        return keyManager.isRegistered(vendor) && mpgDeviceRegistrationStatus != DeviceRegistrationStatus.NOT_REGISTERED
    }

    /**
     * This function will sync and download key with vendor
     *
     * @param vendor - the mobile key vendor
     * @param confirmationNumber - the trip id
     * @param sharedKeyToken - the sharedKeyToken if it's available
     * @param startDate - start date of stay
     * @param endDate - end date of stay
     * @param propertyCode - property code where the key is issued
     */
    suspend fun downloadKeys(
            vendor: MobileKeyVendor,
            confirmationNumber: String,
            startDate: String,
            endDate: String,
            propertyCode: String,
            sharedKeyToken: String? = null,
            roomNumber: String? = null,
            autoDownload: Boolean = false
    ): MobileKeySyncResult {
        // Start Embrace moment - MK download
        CrashReporter.startTransaction(CrashReporterConstants.TRANSACTION_MOBILE_KEY_DOWNLOAD)
        // Track Adobe analytics - MK download initiated
        mobileKeyCardAnalytics.trackMobileKeyAction(
                event = KeyDownloadInitiated,
                viewName = KeyDownloadInitiated.getViewName(sharedKeyToken),
                propertyCode = propertyCode,
                vendorName = vendor.name,
                roomNumber = roomNumber.orEmpty(),
                sharedKeyToken = sharedKeyToken
        )
        val durationStart = System.currentTimeMillis()
        // Invoke lock framework to perform MK download
        val result = keyManager.syncKey(vendor, confirmationNumber)
        val durationEnd = System.currentTimeMillis()
        // Report result to Adobe, Embrace and MPG/OSD
        reportDownloadOperation(
                ReportDownloadKeyParams(
                        result = result,
                        confirmationNumber = confirmationNumber,
                        vendor = vendor,
                        startDate = startDate,
                        endDate = endDate,
                        propertyCode = propertyCode,
                        roomNumber = roomNumber,
                        sharedKeyToken = sharedKeyToken,
                        autoDownload = autoDownload,
                        transactionDuration = durationEnd - durationStart,
                )
        )
        return result
    }

    /**
     * Returns the analytics view name for each download event (ie. initiated, success, failure).
     * This function should not be used for other MK events.
     *
     * The following MK events use a static page name regardless of where these events occur.
     * - [KeyDownloadInitiated]
     * - [KeyDownloadSuccess]
     * - [KeyDownloadFailure]
     *
     * @param sharedKeyToken the shared key token, if this is SMK recipient flow.
     */
    private fun MobileKeyAnalyticsEvent.getViewName(sharedKeyToken: String?): String {
        return when (this) {
            KeyDownloadInitiated -> if (sharedKeyToken.isNullOrEmpty()) "Download Initiated" else "Recipient Download Initiated"
            KeyDownloadSuccess -> if (sharedKeyToken.isNullOrEmpty()) "Download Success" else "Recipient Download Success"
            is KeyDownloadFailure -> if (sharedKeyToken.isNullOrEmpty()) "Download Failure" else "Recipient Download Failure"
            else -> ""
        }
    }

    /**
     * This function will queue an operation to bind the reservation with MPG
     *
     * @param confirmationNumber - the trip id
     * @param lockVendor - the lock vendor
     * @param propertyCode The property ID will be used for confirmation and reporting purposes once the downloadKey operation is complete
     * @param startDate The check in date
     * @param shareKeyToken - the token if it is a shared key reservation
     */
    suspend fun bindReservationToMPG(
            confirmationNumber: String,
            lockVendor: MobileKeyVendor?,
            propertyCode: String?,
            startDate: String,
            shareKeyToken: String? = null
    ): LoadingState<DeviceRegistrationStatus?> {
        CrashReporter.startTransaction(CrashReporterConstants.TRANSACTION_MOBILE_KEY_BIND)

        val bindResult = mobileKeyTripBindBuilder.bindWithMPG(
                tripId = confirmationNumber,
                deviceId = DeviceUtils.Application.getGuestServiceDeviceId(),
                propertyCode = propertyCode,
                lockVendor = lockVendor,
                startDate = startDate,
                sharedKeyToken = shareKeyToken
        ).mapToLoadingState()

        when (bindResult) {
            is LoadingState.Success -> {
                CrashReporter.endTransaction(CrashReporterConstants.TRANSACTION_MOBILE_KEY_BIND)
            }

            is LoadingState.Error -> {
                CrashReporter.failTransaction(
                        CrashReporterConstants.TRANSACTION_MOBILE_KEY_BIND,
                        CrashReporterConstants.TRANSACTION_MOBILE_KEY_BIND_FAILED,
                        mapOf(
                                "ConfirmationNumber" to confirmationNumber,
                                "PropertyCode" to propertyCode.orEmpty(),
                                "LockVendor" to lockVendor?.vendorName.orEmpty(),
                                "SharedKeyToken" to shareKeyToken.orEmpty()
                        )
                )
            }

            else -> {}
        }

        return bindResult
    }

    /**
     * This function confirms the device registration with DTT
     *
     * @param reservationInfo: The active stay information.
     * @param vendor: The lock vendor
     * @param mkError: Any error that comes out of the registerDevice call
     * @param registrationType: Represents the type of the flow in which the registration is happening.
     */
    suspend fun confirmDeviceRegistration(
            reservationInfo: ReservationInfo,
            vendor: MobileKeyVendor,
            mkError: MobileKeyError?,
            registrationType: MobileKeyRegistrationType,
            sharedKeyToken: String? = null,
            isDeviceRegistered: Boolean,
    ): LoadingState<DeviceRegistrationStatus?> {
        CrashReporter.startTransaction(CrashReporterConstants.TRANSACTION_MOBILE_KEY_BIND)

        val result = confirmDeviceRegistrationBuilder.confirmDeviceRegistration(
                params = DTTConfirmDeviceRegistrationParams(
                        customerId = authManager.customerIdOrEmpty,
                        deviceId = DeviceUtils.Application.getGuestServiceDeviceId(),
                        reservationInfo = reservationInfo,
                        mobileKeyVendor = vendor,
                        vendorSdk = keyManager.vendorSDKVersion(vendor),
                        isDeviceRegistered = isDeviceRegistered,
                        registeredAt = mkReportDateTimeFormat.formatCal(Calendar.getInstance()),
                        registrationType = registrationType,
                        mobileKeyError = mkError,
                        sharedKeyToken = sharedKeyToken,
                )
        ).mapToLoadingState()

        if (result is LoadingState.Success) {
            CrashReporter.endTransaction(CrashReporterConstants.TRANSACTION_MOBILE_KEY_BIND)
        } else if (result is LoadingState.Error) {
            CrashReporter.failTransaction(
                    CrashReporterConstants.TRANSACTION_MOBILE_KEY_BIND,
                    CrashReporterConstants.TRANSACTION_MOBILE_KEY_BIND_FAILED,
                    mapOf(
                            "ConfirmationNumber" to reservationInfo.confirmationNumber,
                            "PropertyCode" to reservationInfo.propertyCode,
                            "LockVendor" to vendor.vendorName,
                    )
            )
        }

        return result
    }

    /**
     * This function will attempt a registration operation on demand for the specified vendor
     *
     * @param vendor the mobile key vendor
     * @param registrationStatus the MPG device registration status
     * @param registrationType the registrationType which will be reported to MPG Diagnostics, null is default
     * @param confirmationNumber the confirmation number of trip which will be reported to MPG Diagnostics
     * @param startDate the start date of trip which will be reported to MPG Diagnostics
     * @param endDate the end date of trip which will be reported to MPG Diagnostics
     * @param propertyCode the property code of trip which will be reported to MPG Diagnostics
     */
    suspend fun registerDevice(
            vendor: MobileKeyVendor,
            registrationStatus: DeviceRegistrationStatus? = null,
            registrationType: MobileKeyRegistrationType,
            confirmationNumber: String,
            startDate: String,
            endDate: String,
            propertyCode: String,
            sharedKeyToken: String? = null
    ): MobileKeyRegistrationResult = withContext(Dispatchers.IO) {
        // Start Embrace moment - MK registration
        CrashReporter.startTransaction(CrashReporterConstants.TRANSACTION_MOBILE_KEY_REGISTRATION)
        // Attempts to register device if it's not already registered
        val result = registerDevice(vendor, registrationStatus, propertyCode)
        // Report result to Embrace and MPG
        reportRegistrationOperation(
                result,
                vendor,
                registrationType,
                confirmationNumber,
                startDate,
                endDate,
                propertyCode,
                sharedKeyToken
        )
        result
    }

    /**
     * Internal function to perform registration if the device is not already registered with [vendor].
     */
    private suspend fun registerDevice(
            vendor: MobileKeyVendor,
            registrationStatus: DeviceRegistrationStatus? = null,
            propertyCode: String
    ): MobileKeyRegistrationResult = withContext(
            Dispatchers.IO
    ) {
        val deviceId = DeviceUtils.Application.getGuestServiceDeviceId()
        when {
            deviceId.isEmpty() -> {
                TLogger.d(tag, "Registration: No Device ID")
                MobileKeyRegistrationResult.NoDeviceId
            }

            isRegistered(vendor, registrationStatus) -> {
                TLogger.d(tag, "Registration: Device $deviceId already registered with ${vendor.vendorName}")
                MobileKeyRegistrationResult.AlreadyRegistered
            }

            else -> {
                handleDeviceRegistration(
                        vendor = vendor,
                        deviceId = deviceId,
                        propertyCode = propertyCode
                )
            }
        }
    }

    private suspend fun handleDeviceRegistration(
            vendor: MobileKeyVendor,
            deviceId: String,
            propertyCode: String
    ): MobileKeyRegistrationResult {
        return try {
            if (vendorsRegistering.value.contains(vendor)) {
                TLogger.d(tag, "Registration: $vendor registration already in progress.")
                return MobileKeyRegistrationResult.RegistrationInProgress
            } else {
                TLogger.d(tag, "Registration: $vendor")
                vendorsRegistering.value.add(vendor)
            }

            TLogger.d(tag, "Registration: Fetching MK Token from MPG")
            val result = when (
                val either = getDeviceRegistrationToken(
                        vendor = vendor,
                        deviceId = deviceId,
                        propertyCode = propertyCode
                )
            ) {
                is Either.Success -> {
                    keyManager.registerDevice(
                            vendor,
                            deviceId,
                            either.value
                    )
                }

                is Either.Failure -> {
                    TLogger.d(tag, "Registration: MK Token Request Failed")
                    MobileKeyRegistrationResult.MPGTokenRequestFailed(either.reason.message.orEmpty())
                }
            }

            TLogger.d(tag, "Registration: $vendor lock removed.")
            vendorsRegistering.value.remove(vendor)

            result
        } catch (e: Exception) {
            TLogger.d(tag, "Registration Failed: ${e.message}")
            withContext(NonCancellable) {
                vendorsRegistering.value.remove(vendor)
            }
            MobileKeyRegistrationResult.RegistrationCancelled(e.message.orEmpty())
        }
    }

    /**
     * A function that given a vendor and device id returns an either of the token or an api error.
     * Given that the DTT feature flag is enabled it will use the new DTT builder to get the token.
     * @param vendor - The vendor for the mobile key.
     * @param deviceId - The device id
     */
    private suspend fun getDeviceRegistrationToken(
            vendor: MobileKeyVendor,
            deviceId: String,
            propertyCode: String,
    ): Either<String, ApiError> =
            if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_DTT_MOBILE_KEY_ENABLED)) {
                registrationTokenBuilder.registerWithDTT(
                        lockVendor = vendor,
                        deviceId = deviceId,
                        propertyCode = propertyCode
                )
            } else {
                legacyMobileKeyRegistrationBuilder.registerWithMPG(
                        lockVendor = vendor.vendorName,
                        deviceId = deviceId
                )
            }

    /**
     * This function will determine if the device needs to be bound to the trip
     *
     * @param tripDetails This [TripDetailsModel] object contains needed information to determine the current Trip status
     */
    private fun shouldBindDeviceToTrip(tripDetails: TripDetailsModel): Boolean =
            (tripDetails.status == Status.CHECK_IN_ELIGIBLE || tripDetails.status == Status.CHECK_IN_MODIFIABLE) &&
                    tripDetails.stayStatus != StayStatus.PHYSICAL_CHECKED_IN &&
                    tripDetails.mobileKeySupported && tripDetails.roomDetails.lockVendor != null

    /**
     * This function handles reporting logic to Embrace and MPG after device registration operation.
     *
     * Device registration is not reported to MPG when DTT is turned ON.
     * The back-end will handle the reporting to OSD when DTT is turned ON.
     */
    private fun reportRegistrationOperation(
            result: MobileKeyRegistrationResult,
            vendor: MobileKeyVendor,
            registrationType: MobileKeyRegistrationType,
            confirmationNumber: String,
            startDate: String,
            endDate: String,
            propertyCode: String,
            sharedKeyToken: String? = null
    ) = applicationScope.launch {
        // Finish Embrace moment - MK registration
        finishEmbraceTrackingForRegistration(result, vendor, registrationType)
        // Report registration to MPG when DTT is turned off
        // Only actual registration attempts should be reported to MPG
        if (result != MobileKeyRegistrationResult.AlreadyRegistered && !featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED)) {
            reportOperationToMPG(
                    mkReportType = MobileKeyReportType.Registration(
                            confirmationNumber = confirmationNumber,
                            startDate = startDate,
                            endDate = endDate,
                            propertyCode = propertyCode,
                            mobileKeyVendor = vendor,
                            sharedKeyToken = sharedKeyToken,
                            registrationType = registrationType,
                            error = result.toMobileKeyError(),
                            transactionDateTime = mkReportDateTimeFormat.formatCal(Calendar.getInstance())
                    )
            )
        }
    }

    /**
     * This function handles Embrace reporting after MK registration operation.
     * @param result the registration result returned by lock framework
     * @param vendor the lock vendor, e.g. Onity, Ving, Saflok
     * @param registrationType the registration type which identifies the registration scenario, e.g. check-in
     */
    private fun finishEmbraceTrackingForRegistration(
            result: MobileKeyRegistrationResult,
            vendor: MobileKeyVendor,
            registrationType: MobileKeyRegistrationType
    ) {
        when (result) {
            MobileKeyRegistrationResult.Success,
            MobileKeyRegistrationResult.AlreadyRegistered,
            MobileKeyRegistrationResult.RegistrationInProgress -> CrashReporter.endTransaction(
                    CrashReporterConstants.TRANSACTION_MOBILE_KEY_REGISTRATION
            )

            is MobileKeyRegistrationResult.RegistrationCancelled -> CrashReporter.cancelledTransaction(
                    CrashReporterConstants.TRANSACTION_MOBILE_KEY_REGISTRATION
            )

            is MobileKeyRegistrationResult.MPGTokenRequestFailed,
            is MobileKeyRegistrationResult.RegistrationFailed -> {
                val properties = mapOf(
                        "Vendor" to vendor.vendorName,
                        "RegistrationType" to registrationType.key,
                        "RegistrationToken" to result.vendorRegistrationToken(),
                        "Error" to result.errorMsg(),
                )
                CrashReporter.logWarning(
                        title = "MK Registration Failure",
                        message = "${vendor.vendorName} Error: ${result.errorMsg()}",
                        properties = properties
                )
                CrashReporter.failTransaction(
                        tag = CrashReporterConstants.TRANSACTION_MOBILE_KEY_REGISTRATION,
                        reason = result.description(),
                        properties = properties
                )
            }

            else -> CrashReporter.failTransaction(
                    CrashReporterConstants.TRANSACTION_MOBILE_KEY_REGISTRATION,
                    result.description()
            )
        }
    }

    /**
     * This function handles reporting logic to Embrace and MPG/OSD after MK unlock operation.
     */
    private fun reportUnlockOperation(
            result: MobileKeyUnlockResult,
            confirmationNumber: String,
            vendor: MobileKeyVendor,
            startDate: String,
            endDate: String,
            propertyCode: String,
            sharedKeyToken: String? = null,
            duration: Long,
    ) = applicationScope.launch {
        // Finish Embrace moment - MK used
        finishEmbraceTrackingForUnlockDoor(result, vendor, propertyCode, sharedKeyToken)

        // Report MK unlock to OSD or MPG based on DTT feature flag
        val transactionDateTime = mkReportDateTimeFormat.formatCal(Calendar.getInstance())
        val lockInfo: LockInfo? = (result as? MobileKeyUnlockResult.Success)?.lockInfo
        val error: MobileKeyError? = when (result) {
            is MobileKeyUnlockResult.UnlockFailed -> result.error
            is MobileKeyUnlockResult.Timeout -> MobileKeyError(MobileKeyException.UNLOCK_REQUEST_TIMEOUT)
            else -> null
        }
        if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_DTT_MOBILE_KEY_ENABLED)) {
            // Report MK unlock to OSD when DTT is turned on
            val roomKey = keyManager.keyForConfirmationNumber(confirmationNumber)
            reportMobileKeyUsedBuilder.updateDigitalKeyUsed(
                    DTTUpdateDigitalMobileKeyUsedParams(
                            startDate = startDate,
                            endDate = endDate,
                            confirmationNumber = confirmationNumber,
                            propertyCode = propertyCode,
                            mobileKeyVendor = vendor,
                            vendorSDK = keyManager.vendorSDKVersion(vendor),
                            customerId = authManager.customerIdOrEmpty,
                            lock = lockInfo,
                            sharedKeyToken = sharedKeyToken.getOrDefault(),
                            transactionTime = transactionDateTime,
                            expiresAt = mkReportDateTimeFormat.formatDate(roomKey?.expirationDate),
                            issuedAt = mkReportDateTimeFormat.formatDate(roomKey?.dateIssued),
                            roomNumber = roomKey?.roomNumber.getOrDefault(),
                            error = error,
                            unlockDuration = duration,
                    )
            )
        } else {
            // Report MK unlock to MPG when DTT is turned off
            reportOperationToMPG(
                    mkReportType = MobileKeyReportType.Used(
                            confirmationNumber = confirmationNumber,
                            mobileKeyVendor = vendor,
                            startDate = startDate,
                            endDate = endDate,
                            propertyCode = propertyCode,
                            lockInfo = lockInfo,
                            sharedKeyToken = sharedKeyToken,
                            error = error,
                            transactionDateTime = transactionDateTime
                    )
            )
        }
    }

    /**
     * This function handles Embrace reporting after MK unlock operation.
     * @param result the unlock door result returned by lock framework
     * @param vendor the lock vendor, e.g. Onity, Ving, Saflok
     * @param propertyCode the property code
     * @param sharedKeyToken the shared key token when it's the recipient flow
     */
    private fun finishEmbraceTrackingForUnlockDoor(
            result: MobileKeyUnlockResult,
            vendor: MobileKeyVendor,
            propertyCode: String,
            sharedKeyToken: String?
    ) {
        when (result) {
            is MobileKeyUnlockResult.Success -> {
                CrashReporter.endTransaction(
                        CrashReporterConstants.TRANSACTION_MOBILE_KEY_UNLOCK_DOOR
                )
            }

            is MobileKeyUnlockResult.UnlockFailed -> {
                val propertyMap = mapOf(
                        "Vendor" to vendor.vendorName,
                        "PropertyCode" to propertyCode,
                        "IsSharedKey" to !sharedKeyToken.isNullOrEmpty(),
                        "ErrorCode" to result.error?.errorCode().orEmpty(),
                        "ErrorMsg" to result.error?.errorMessage().orEmpty()
                )
                CrashReporter.logWarning(
                        title = "MK Unlock Failed",
                        message = "Vendor: ${vendor.vendorName} Error: ${result.error?.errorMessage()}",
                        properties = propertyMap
                )
                CrashReporter.failTransaction(
                        tag = CrashReporterConstants.TRANSACTION_MOBILE_KEY_UNLOCK_DOOR,
                        reason = result.description(),
                        properties = propertyMap
                )
            }

            is MobileKeyUnlockResult.Timeout -> {
                CrashReporter.failTransaction(
                        CrashReporterConstants.TRANSACTION_MOBILE_KEY_UNLOCK_DOOR,
                        result.description()
                )
            }

            else -> CrashReporter.failTransaction(
                    CrashReporterConstants.TRANSACTION_MOBILE_KEY_UNLOCK_DOOR,
                    result.description()
            )
        }
    }

    /**
     * This function handles reporting logic to Embrace, Adobe, and MPG/OSD after MK download operation.
     */
    private fun reportDownloadOperation(
            params: ReportDownloadKeyParams
    ) = applicationScope.launch {
        // Finish MK download reporting to Adobe and Embrace
        when (params.result) {
            is MobileKeySyncResult.KeySynced, MobileKeySyncResult.NoKeyFound -> {
                finishEmbraceAndAdobeTrackingForDownloadSuccess(params)
            }
            is MobileKeySyncResult.KeySyncFailed -> {
                finishEmbraceAndAdobeTrackingForDownloadFailed(params, params.result)
            }
        }

        // Report MK download to MPG or OSD based on DTT feature flag
        val transactionDateTime = mkReportDateTimeFormat.formatCal(Calendar.getInstance())
        if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_DTT_MOBILE_KEY_ENABLED)) {
            // Report MK download to OSD when DTT is turned on
            val keyInfo = (params.result as? MobileKeySyncResult.KeySynced)?.roomKey
            reportMobileKeyDownloadBuilder.reportMobileKeyDownload(
                    DTTUpdateDigitalKeyDownloadParams(
                            confirmationNumber = params.confirmationNumber,
                            deviceId = DeviceUtils.Application.getGuestServiceDeviceId(),
                            customerId = authManager.customerIdOrEmpty,
                            startDate = params.startDate,
                            endDate = params.endDate,
                            propertyCode = params.propertyCode,
                            sharedKeyToken = params.sharedKeyToken,
                            keyIssuedDateTime = mkReportDateTimeFormat.formatDate(keyInfo?.dateIssued),
                            keyExpirationDateTime = mkReportDateTimeFormat.formatDate(keyInfo?.expirationDate),
                            mobileKeyVendor = params.vendor,
                            vendorSDK = keyManager.vendorSDKVersion(params.vendor),
                            error = (params.result as? MobileKeySyncResult.KeySyncFailed)?.error,
                            transactionDate = transactionDateTime,
                            transactionDuration = params.transactionDuration,
                            autoDownload = params.autoDownload,
                    )
            )
        } else {
            // Report MK download to MPG when DTT is turned off
            reportOperationToMPG(
                    mkReportType = MobileKeyReportType.Download(
                            confirmationNumber = params.confirmationNumber,
                            mobileKeyVendor = params.vendor,
                            startDate = params.startDate,
                            endDate = params.endDate,
                            propertyCode = params.propertyCode,
                            sharedKeyToken = params.sharedKeyToken,
                            error = (params.result as? MobileKeySyncResult.KeySyncFailed)?.error,
                            transactionDateTime = transactionDateTime
                    )
            )
        }
    }

    /**
     * This function performs Adobe analytics and Embrace reporting when MK download succeeds.
     */
    private fun finishEmbraceAndAdobeTrackingForDownloadSuccess(
            params: ReportDownloadKeyParams
    ) {
        when (params.result) {
            MobileKeySyncResult.NoKeyFound -> {
                // Finish Embrace moment - MK download
                // Key sync was successful but did not return a matching key
                CrashReporter.endTransaction(
                        CrashReporterConstants.TRANSACTION_MOBILE_KEY_DOWNLOAD,
                        params.result.description()
                )
            }

            is MobileKeySyncResult.KeySynced -> {
                // Finish Embrace moment - MK download
                CrashReporter.endTransaction(
                        CrashReporterConstants.TRANSACTION_MOBILE_KEY_DOWNLOAD,
                        params.result.description(),
                        mapOf(
                                "Vendor" to params.result.roomKey.vendor.vendorName,
                                "PropertyCode" to params.propertyCode,
                                "RoomNumber" to params.result.roomKey.roomNumber
                        )
                )

                // Track Adobe analytics - MK download success
                mobileKeyCardAnalytics.trackMobileKeyAction(
                        event = KeyDownloadSuccess,
                        viewName = KeyDownloadSuccess.getViewName(params.sharedKeyToken),
                        propertyCode = params.propertyCode,
                        vendorName = params.vendor.vendorName,
                        roomNumber = params.roomNumber.orEmpty(),
                        sharedKeyToken = params.sharedKeyToken
                )
            }

            is MobileKeySyncResult.KeySyncFailed -> {
                // no-op
            }
        }
    }

    /**
     * This function performs Adobe analytics and Embrace reporting when MK download fails.
     */
    private fun finishEmbraceAndAdobeTrackingForDownloadFailed(
            params: ReportDownloadKeyParams,
            result: MobileKeySyncResult.KeySyncFailed
    ) {
        val properties = mapOf(
                "Vendor" to params.vendor.vendorName,
                "PropertyCode" to params.propertyCode,
                "IsSharedKey" to !params.sharedKeyToken.isNullOrEmpty(),
                "ErrorCode" to result.error?.errorCode().orEmpty(),
                "ErrorMsg" to result.error?.errorMessage().orEmpty()
        )
        CrashReporter.logWarning(
                title = "MK Key Sync Failed",
                message = "Vendor: ${params.vendor.vendorName} Error: ${result.error?.errorMessage()}",
                properties = properties
        )
        CrashReporter.failTransaction(
                tag = CrashReporterConstants.TRANSACTION_MOBILE_KEY_DOWNLOAD,
                reason = params.result.description(),
                properties = properties
        )

        val event = KeyDownloadFailure(
                error = (params.result as? MobileKeySyncResult.KeySyncFailed)?.error?.errorMessage()
                        .orEmpty()
        )
        mobileKeyCardAnalytics.trackMobileKeyAction(
                event = event,
                viewName = event.getViewName(params.sharedKeyToken),
                propertyCode = params.propertyCode,
                vendorName = params.vendor.vendorName,
                roomNumber = params.roomNumber.orEmpty(),
                sharedKeyToken = params.sharedKeyToken
        )
    }

    /**
     * Reports the mobile key operation to MPG mobile key diagnostics.
     */
    @Deprecated(
        "Mobile key diagnostics should go to OSD instead of MPG when DTT is turned On. " +
                "Use ReportMobileKeyUsedBuilder.updateDigitalKeyUsed(params) to report MK used to OSD. " +
                "Use ReportMobileKeyDownloadBuilder.reportMobileKeyDownload(params) to report MK download to OSD. " +
                "Device registration will be reported to OSD for us as part of confirmDeviceRegistrationBuilder.confirmDeviceRegistration(params)."
    )
    private suspend fun reportOperationToMPG(mkReportType: MobileKeyReportType) {
        val deviceId = DeviceUtils.Application.getGuestServiceDeviceId()
        if (mkReportType.error == null) {
            // Special additional reporting for MK/SMK used and SMK download successes
            reportUnlockOrDownloadSuccessToMPG(mkReportType)
        }

        // The primary MPG diagnostics call for all registration, download, and key used operations
        val keyInfo = mkReportType.confirmationNumber.orNull()?.let {
            keyManager.keyForConfirmationNumber(it)
        }
        mpgReportBuilder.build(
                deviceId = deviceId,
                vendorName = mkReportType.mobileKeyVendor.vendorName,
                vendorSDKVersion = keyManager.vendorSDKVersion(mkReportType.mobileKeyVendor),
                confirmationNumber = mkReportType.confirmationNumber,
                startDate = mkReportType.startDate,
                endDate = mkReportType.endDate,
                customerId = authManager.customerIdOrEmpty,
                propertyCode = mkReportType.propertyCode,
                lockInfo = (mkReportType as? MobileKeyReportType.Used)?.lockInfo,
                error = mkReportType.error,
                keyIssuedDateTime = mkReportDateTimeFormat.formatDate(keyInfo?.dateIssued),
                keyExpirationDateTime = mkReportDateTimeFormat.formatDate(keyInfo?.expirationDate),
                registrationType = (mkReportType as? MobileKeyReportType.Registration)?.registrationType,
                transactionDate = mkReportType.transactionDateTime,
                sharedKeyToken = mkReportType.sharedKeyToken,
                transactionType = mkReportType.transactionType.getOrDefault()
        )
    }

    /**
     * Handles additional MPG reporting for the following scenarios:
     * - Successful door unlock for shared and primary keys
     * - Successful shared mobile key download
     */
    private suspend fun reportUnlockOrDownloadSuccessToMPG(mkReportType: MobileKeyReportType) {
        val deviceId = DeviceUtils.Application.getGuestServiceDeviceId()
        val itemId = InStayUtils.encodeServiceId(mkReportType.confirmationNumber)
        when (mkReportType) {
            is MobileKeyReportType.Used -> {
                TLogger.d(tag, "MobileKeyReportType - Used")
                if (mkReportType.sharedKeyToken.isNullOrEmpty()) {
                    // Report Successful Primary Key Used
                    legacyMpgKeyUsedBuilder.build(
                            tripId = mkReportType.confirmationNumber,
                            itemId = itemId,
                            keyUsedTime = mkReportType.transactionDateTime
                    )
                } else {
                    // Report Successful Shared Key Used
                    legacyUpdateRecipientSharedMobileKeyBuilder.postUsedSharedMobileKey(
                            tripId = mkReportType.confirmationNumber,
                            itemId = itemId,
                            deviceId = deviceId,
                            sharedKeyToken = mkReportType.sharedKeyToken.getOrDefault(),
                            usedDateTime = mkReportType.transactionDateTime
                    )
                }
            }

            is MobileKeyReportType.Download -> {
                TLogger.d(tag, "MobileKeyReportType - Download")
                if (!mkReportType.sharedKeyToken.isNullOrEmpty()) {
                    // Report Successful Shared Key Download
                    legacyUpdateRecipientSharedMobileKeyBuilder.postDownloadedSharedMobileKey(
                            tripId = mkReportType.confirmationNumber,
                            itemId = itemId,
                            deviceId = deviceId,
                            sharedKeyToken = mkReportType.sharedKeyToken,
                            downloadDateTime = mkReportType.transactionDateTime,
                    )
                }
            }

            else -> {
                // no-op
            }
        }
    }
}

data class ReportDownloadKeyParams(
        val result: MobileKeySyncResult,
        val confirmationNumber: String,
        val vendor: MobileKeyVendor,
        val startDate: String,
        val endDate: String,
        val propertyCode: String,
        val sharedKeyToken: String? = null,
        val roomNumber: String? = null,
        val autoDownload: Boolean,
        val transactionDuration: Long,
)
