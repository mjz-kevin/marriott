package com.marriott.mrt.v10.core.repositories.accertify

import android.app.Application
import android.content.Context
import android.icu.text.DecimalFormat
import com.inmobile.InMobileException
import com.inmobile.MMEConstants
import com.inmobile.MMEController
import com.inmobile.MMEUtilities
import com.marriott.mrt.R
import com.marriott.mrt.core.config.AppConfig
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

/**
 * Repository which integrates Accertify SDK, required to perform Fraud and Risk check while
 * booking a reservation and adding a credit card to the user profile.
 *
 * It provides API for SDK initialization, registration and retrieval of Transaction ID
 *
 * For more information on Fraud & Risk Management: https://confluence.marriott.com/pages/viewpage.action?pageId=214958588
 */
@Singleton
class AccertifyRepository @Inject constructor(
        @ApplicationContext private val applicationContext: Context,
        private val dateResolver: MRTDateResolver,
        private val featureFlagRepository: FeatureFlagRepository
) {

    companion object {
        private val TAG by lazy { AccertifyRepository::class.java.simpleName }

        private const val SERVER_KEYS_FILENAME = "server_keys_message_hosted.json"

        private const val ERROR_TITLE_SDK_INIT = "Accertify error while initiating the SDK"
        private const val ERROR_TITLE_SIGNATURE_FILE_UPDATE =
                "Accertify error while updating the signature file"
        private const val ERROR_TITLE_SEND_LOGS = "Accertify error in sendLogs"
    }

    private val application = applicationContext as Application
    private val serverKeysMessage = MMEUtilities.readServerKeysMessage(
            application = application,
            serverKeysMessageFileName = SERVER_KEYS_FILENAME
    )

    private var initSuccess: Boolean = false
    private var sigFileUpdateSuccess: Boolean = false

    private val df by lazy { DecimalFormat("00") }

    /**
     * Initializes the Accertify SDK and updates signature file, if not already complete.
     * If the initialization previously failed, will try again.
     */
    suspend fun initializeAccertifySDK(): Boolean = when {
        // When Skip Accertify FF is ON then don't actually submit to Accertify SDK
        // but return Accertify IDs to be used as required headers in the API calls.
        // To be used ONLY for testing as a workaround during Accertify outages.
        featureFlagRepository.isFlagEnabled(FeatureFlagEntry.SKIP_ACCERTIFY) ||
                // OR already fully initialized
                (initSuccess && sigFileUpdateSuccess) -> {
            TLogger.d(TAG, "initializeAccertifySDK: true")
            true
        }

        // SDK already init but signature file is NOT updated yet
        initSuccess && !sigFileUpdateSuccess -> updateSignatureFile()

        else -> {
            // SDK still needs to be fully init
            val sdkInitSuccess: Boolean = suspendCoroutine {
                // Initializes the SDK and sends the register payload to the server.
                MMEController.instance.initiate(
                        application,
                        AppConfig.ACCERTIFY_ACCOUNT_GUID,
                        serverKeysMessage,
                        AppConfig.ACCERTIFY_APPID,
                        AppConfig.ACCERTIFY_URL
                ) { result: Map<String?, Any?>?, e: InMobileException? ->
                    if (result != null) {
                        initSuccess = true
                        TLogger.d(TAG, "In Auth sdk initialization success")
                        // only attempt to update signature file if the init was successful
                        it.resume(true)
                    } else {
                        // If the SDK returned an error handle it
                        TLogger.e(TAG, "$ERROR_TITLE_SDK_INIT: ${e?.message}", e)
                        logAccertifyError(
                                errorTitle = ERROR_TITLE_SDK_INIT,
                                exception = e,
                                initSuccess = initSuccess
                        )
                        it.resume(false)
                    }
                }
            }
            if (sdkInitSuccess) {
                updateSignatureFile()
            } else {
                false
            }
        }
    }

    /**
     * Requests InAuth and Accertify Transaction ID for Profile flow.
     *
     * @return null in case of error
     */
    suspend fun requestTransactionIDsForProfileFlow(): Pair<String, String> =
            withContext(Dispatchers.IO) {
                sendLogs(getInAuthTransactionID(), getAccertifyTransactionIDForProfile())
            }

    /**
     * Requests InAuth and Accertify Transaction ID for Booking flow.
     *
     * @param inAuthTransactionId a unique device identifier - if one already exists
     * @param accertifyTransactionId an ID with info about the reservation and current timestamp - if one already exists
     * @param propertyMarshaCode the unique property ID for a hotel
     * @param startDate of the stay for the pending reservation
     * @param orderRevisionNumber used to indicate whether or not this is a Modify reservation flow
     *
     * @return the Pair of InAuthID + AccertifyTransactionID regardless of an error
     */
    suspend fun requestTransactionIDsForBookingFlow(
            inAuthTransactionId: String?,
            accertifyTransactionId: String?,
            propertyMarshaCode: String,
            startDate: Long,
            orderRevisionNumber: Int?
    ): Pair<String, String> = withContext(Dispatchers.IO) {
        val alreadySubmitted = !inAuthTransactionId.isNullOrBlank() &&
                !accertifyTransactionId.isNullOrBlank() &&
                initSuccess &&
                sigFileUpdateSuccess
        if (alreadySubmitted) {
            // If the SDKs init successfully AND we already have the Transaction IDs
            // then we don't need to call sendLogs() since we'll assume it was already submitted.
            Pair(inAuthTransactionId!!, accertifyTransactionId!!)
        } else {
            val accertifyId = getAccertifyTransactionIDForReservation(
                    accertifyTransactionId = accertifyTransactionId,
                    propertyId = propertyMarshaCode,
                    startDate = Date(startDate),
                    orderRevisionNumber = orderRevisionNumber
            )
            sendLogs(getInAuthTransactionID(), accertifyId)
        }
    }

    /**
     * Accertify Transaction ID: All enabled channels, will generate a ATI irrespective of whether a
     * CC is involved in the reservation and the same will be stored as a part of the reservation.
     *
     * Reservation Related ATI: A combination of
     * (A) Current Timestamp in Milliseconds
     * (B) Property ID
     * (C) Arrival Date
     * (D) Modify Index
     *      ex. 2020-01-30T18:31:50.448Z_WASBT_20203001-01
     *
     * @param accertifyTransactionId if one already exists
     * @param propertyId 5 digit property ID all uppercase (ex. WASBT)
     * @param startDate of the reservation at hand in "yyyyMMdd" date string format (ex. 20203001)
     * @param orderRevisionNumber this trailing suffix value is incremented on modify (ex. -00)
     *          For new reservations, should be 00. For existing reservations that are being modified
     *          should be 01, then 02, etc. (Corresponds to the orderRevisionNumber)
     * @return
     */
    private fun getAccertifyTransactionIDForReservation(
            accertifyTransactionId: String?,
            propertyId: String,
            startDate: Date,
            orderRevisionNumber: Int?
    ): String = if (!accertifyTransactionId.isNullOrBlank()) {
        accertifyTransactionId
    } else { // create new Accertify ID
        val currentTimestamp = dateResolver.dateToString(
                formatResolver = R.string.ACCERTIFY_BOOKING_TRANSACTION_TIMESTAMP
        )
        val stayStartDate =
                dateResolver.dateToString(startDate, R.string.ACCERTIFY_BOOKING_START_DATE)
        val reservationIndex = df.format(orderRevisionNumber.getOrDefault())
        "${currentTimestamp}_${propertyId.uppercase()}_$stayStartDate-$reservationIndex"
    }

    /**
     * Accertify Transaction ID: All enabled channels, will generate a ATI irrespective of whether a
     * CC is involved in the reservation and the same will be stored as a part of the reservation.
     *
     * Profile Related ATI: It will be a combination of the UUID and timestamp in HHmmss (24 hrs)
     * format 7D136ADB-BFC1-5F7B-BA1C-724909BF5766_150133
     */
    private fun getAccertifyTransactionIDForProfile(): String =
            "${DeviceUtils.getUniqueIdentifier()}_${
                dateResolver.dateToString(formatResolver = R.string.ACCERTIFY_PROFILE_TIMESTAMP)
            }"

    /**
     * Returns the InAuthId which should be passed as Accertify headers to APIs.
     *
     * Ex. mob_android_d7faac3c-1381-4004-b284-4fdeb179b751
     */
    private fun getInAuthTransactionID(): String =
            "mob_android_${DeviceUtils.getUniqueIdentifier()}"

    /**
     * Updates the signature file if the SDK init has already completed successfully
     * and it hasn't already happened.
     */
    private suspend fun updateSignatureFile(): Boolean = when {
        !initSuccess -> false // SDK init must happen first
        sigFileUpdateSuccess -> true // skip if sig file update already happened
        else -> suspendCoroutine {
            val malwareRequest =
                    listOf(MMEConstants.MW_SIG, MMEConstants.LOG_CONFIG, MMEConstants.ROOT_SIG)
            MMEController.instance.requestListUpdate(
                    malwareRequest,
                    AppConfig.ACCERTIFY_URL
            ) { result, e: InMobileException? ->
                if (result != null) {
                    sigFileUpdateSuccess = true
                    TLogger.d(TAG, "In Auth update signature success")
                    it.resume(true)
                } else {
                    TLogger.e(TAG, "$ERROR_TITLE_SIGNATURE_FILE_UPDATE: ${e?.message}", e)
                    logAccertifyError(
                            errorTitle = ERROR_TITLE_SIGNATURE_FILE_UPDATE,
                            exception = e,
                            initSuccess = initSuccess,
                            sigFileUpdateSuccess = sigFileUpdateSuccess
                    )
                    it.resume(false)
                }
            }
        }
    }

    /**
     * Submit [inAuthTransactionId] and [accertifyTransactionId] to Accertify SDK.
     * Returns a Pair of the [inAuthTransactionId] and [accertifyTransactionId].
     *
     * Even in an error scenario, will return
     */
    private suspend fun sendLogs(
            inAuthTransactionId: String,
            accertifyTransactionId: String,
    ): Pair<String, String> {
        if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.SKIP_ACCERTIFY)) {
            // When Skip Accertify FF is ON then don't actually submit to Accertify SDK
            // but return Accertify IDs to be used as required headers in the API calls.
            // To be used ONLY for testing as a workaround during Accertify outages.
            TLogger.d(TAG, "sendLogs: skip Accertify FF ON")
            return Pair(inAuthTransactionId, accertifyTransactionId)
        }
        initializeAccertifySDK()
        return if (initSuccess && sigFileUpdateSuccess) {
            suspendCoroutine {
                MMEController.instance.sendLogs(
                        inAuthTransactionId,
                        AppConfig.ACCERTIFY_URL
                ) { result, e: InMobileException? ->
                    if (result != null) {
                        TLogger.d(
                                TAG,
                                "sendLogs: inAuthTransactionId [$inAuthTransactionId], accertifyTransactionId [$accertifyTransactionId]"
                        )
                    } else {
                        TLogger.e(TAG, "$ERROR_TITLE_SEND_LOGS: ${e?.message}", e)
                        logAccertifyError(
                                errorTitle = ERROR_TITLE_SEND_LOGS,
                                exception = e,
                                initSuccess = initSuccess,
                                sigFileUpdateSuccess = sigFileUpdateSuccess
                        )
                    }
                    // even if the SDK failed to send logs or had an error, return the Accertify IDs so
                    // that any outages with the SDK are not blocking the booking reservations flow
                    it.resume(Pair(inAuthTransactionId, accertifyTransactionId))
                }
            }
        } else {
            resetInitFlags()
            // even if the SDK is not properly initialized, return the Accertify IDs so
            // that any outages with the SDK are not blocking the booking reservations flow
            Pair(inAuthTransactionId, accertifyTransactionId)
        }
    }

    /**
     * Submits Accertify error to CrashReporter for remote tracking.
     * Also resets the global flags back to false because some error occurred.
     */
    private fun logAccertifyError(
            errorTitle: String,
            exception: InMobileException?,
            initSuccess: Boolean,
            sigFileUpdateSuccess: Boolean? = null
    ) {
        resetInitFlags()
        CrashReporter.logWarning(
                title = errorTitle,
                message = exception?.message ?: errorTitle,
                properties = mutableMapOf<String, Any>().apply {
                    this["message"] = exception?.message.toString()
                    this["cause"] = exception?.cause.toString()
                    this["errorCode"] = exception?.errorCode.toString()
                    this["deviceDescription"] = exception?.getDeviceDescription().toString()
                    this["jsonString"] = exception?.getJsonString().toString()
                    this["initSuccess"] = initSuccess
                    this["sigFileUpdateSuccess"] =
                            sigFileUpdateSuccess.toString() // log null in scenario where sigFileUpdate has not yet been attempted
                }
        )
    }

    private fun resetInitFlags() {
        TLogger.d(TAG, "Resetting init flags back to false...")
        initSuccess = false
        sigFileUpdateSuccess = false
    }
}
