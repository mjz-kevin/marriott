package com.marriott.mrt.v10.core.repositories.mobile_key.builders_legacy

import android.os.Build
import com.marriott.lockframework.v2.model.LockInfo
import com.marriott.lockframework.v2.util.MobileKeyError
import com.marriott.lockframework.v2.util.MobileKeyException
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.network.common.models.KeyValue
import com.marriott.mrt.core.network.services.mobile_key.request.MPGMobileKeyReportingRequest
import com.marriott.mrt.core.network.services.mobile_key.response.MPGMobileKeyReportingResponse
import com.marriott.mrt.v10.core.networking.fetchRequest
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

typealias MobileKeyOperationStatus = String
typealias MPGAttribute = String

enum class MobileKeyRegistrationType(val key: String) {
    CHECK_IN("MCI"),
    IN_STAY("IS"),
    SHARE("Share"),
    CARD("Card")
}

/**
 * API Builder that reports back to MPG on Mobile Key activity
 */
@Deprecated("Use ReportMobileKeyUsedBuilder, ReportMobileKeyDownloadBuilder to report digital key")
class MPGReportBuilder @Inject constructor() {

    companion object {
        private const val STATUS_CODE_MAX_SIZE = 255

        private const val STATUS_CODE: MPGAttribute = "statusCodes"
        private const val STATUS_MESSAGES: MPGAttribute = "statusMessages"

        //Device Attributes
        private const val APP_NAME: MPGAttribute = "appName"
        private const val APP_VERSION: MPGAttribute = "appVersion"
        private const val OS_NAME: MPGAttribute = "osName"
        private const val OS_VERSION: MPGAttribute = "osVersion"
        private const val VENDOR_SDK_VERSION: MPGAttribute = "vendorSDKVersion"

        //Lock Attributes
        private const val LOCK_ID: MPGAttribute = "lockId"
        private const val DEVICE_TYPE: MPGAttribute = "deviceType"
        private const val ROOM_NUMBER: MPGAttribute = "roomNumber"
        private const val BATTERY_STATUS: MPGAttribute = "batteryStatus"
        private const val BATTERY_VOLTAGE: MPGAttribute = "batteryVoltage"
        private const val LOCK_FIRMWARE: MPGAttribute = "lockFirmwareVersion"

        //Key Attributes
        private const val KEY_ISSUED_DATE: MPGAttribute = "keyIssuedDateTime"
        private const val KEY_EXPIRATION_DATE_TIME: MPGAttribute = "keyExpirationDateTime"

        //Registration Attributes
        private const val REGISTRATION_TYPE: MPGAttribute = "registrationType"

        private const val MK_OP_SUCCESS: MobileKeyOperationStatus = "Success"
        private const val MK_OP_INDETERMINATE: MobileKeyOperationStatus = "Indeterminate"
        private const val MK_OP_SCAN_TIMEOUT: MobileKeyOperationStatus = "ScanTimeout"
        private const val MK_OP_MANUAL_TIMEOUT: MobileKeyOperationStatus = "ManualTimeout"
        private const val MK_OP_ERROR: MobileKeyOperationStatus = "Error"

        // Additional Attributes, used for SMK
        private const val KEY_SMK_SHARE_TOKEN: MobileKeyOperationStatus = "shareToken"
    }

    /**
     * Builds and executes the MPG Mobile Key Reporting request that sends lock, reservation,
     * and usage stats to the MPG Mobile Key Diagnostics dashboard.
     *
     * @param deviceId - the device id for MPG
     * @param confirmationNumber - confirmation number
     * @param startDate - start date of the reservation
     * @param endDate - the end date fo the reservation
     * @param propertyCode - the property code of the hotel
     * @param customerId - the alternate customer id of the reservation
     * @param vendorName - the lock vendor
     * @param vendorSDKVersion - the version of the vendor SDK
     * @param transactionDate - the time of the MK operation
     * @param keyIssuedDateTime - the date time the key was issued
     * @param keyExpirationDateTime - the date time the key expires
     * @param lockInfo - information on the connected lock
     * @param registrationType - the origination of the registration request
     * @param error - mobile key error
     */
    suspend fun build(
            deviceId: String,
            confirmationNumber: String?,
            startDate: String?,
            endDate: String?,
            propertyCode: String?,
            customerId: String,
            vendorName: String,
            vendorSDKVersion: String,
            transactionDate: String,
            keyIssuedDateTime: String?,
            keyExpirationDateTime: String?,
            lockInfo: LockInfo?,
            registrationType: MobileKeyRegistrationType?,
            error: MobileKeyError?,
            sharedKeyToken: String?,
            transactionType: String
    ): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        val response: MPGMobileKeyReportingResponse = fetchRequest(
                MPGMobileKeyReportingRequest.Builder(null)
                        .setDeviceID(deviceId)
                        .setLockVendor(vendorName)
                        .setAltCustID(customerId)
                        .setTransactionType(transactionType)
                        .setTransactionStatus(getOperationStatus(error?.mobileKeyException))
                        .setTransactionDateTime(transactionDate)
                        .apply {
                            confirmationNumber?.let {
                                setConfirmationNumber(it)
                            }
                            startDate?.let {
                                setArrivalDate(it)
                            }
                            endDate?.let {
                                setDepartureDate(endDate)
                            }
                            propertyCode?.let {
                                setHotelCode(it)
                            }

                            val attributes = mutableListOf<KeyValue>()
                            attributes += basicAttributes(vendorSDKVersion)
                            registrationType?.let {
                                attributes += KeyValue().apply {
                                    key = REGISTRATION_TYPE
                                    value = it.key
                                }
                            }
                            attributes += buildUsageAttributes(keyIssuedDateTime, keyExpirationDateTime, lockInfo, error)
                            attributes += buildAdditionalSMKAttributes(sharedKeyToken)
                            setAdditionalAttributes(attributes)
                        }
                        .build()
        )

        response.mapToEither("Failed to report to MPG") {}
    }

    private fun basicAttributes(vendorSDKVersion: String): List<KeyValue> =
            listOf(
                    KeyValue().apply {
                        key = VENDOR_SDK_VERSION
                        value = vendorSDKVersion
                    },
                    //Add Device Information
                    KeyValue().apply {
                        key = APP_NAME
                        value = BuildConfig.APPLICATION_ID
                    },
                    KeyValue().apply {
                        key = APP_VERSION
                        value = BuildConfig.VERSION_NAME
                    },
                    KeyValue().apply {
                        key = OS_NAME
                        value = "Android ${Build.VERSION.SDK_INT}"
                    },
                    KeyValue().apply {
                        key = OS_VERSION
                        value = Build.VERSION.RELEASE
                    },
                    KeyValue().apply {
                        key = DEVICE_TYPE
                        value = "${Build.MANUFACTURER} ${Build.MODEL}"
                    }

            )

    private fun buildUsageAttributes(
            keyIssuedDateTime: String?,
            keyExpirationDateTime: String?,
            lockInfo: LockInfo?,
            error: MobileKeyError?
    ): List<KeyValue> {
        val attributes = mutableListOf<KeyValue>()

        //Key Information
        attributes.add(
                KeyValue().apply {
                    key = KEY_ISSUED_DATE
                    value = keyIssuedDateTime
                }
        )
        attributes.add(
                KeyValue().apply {
                    key = KEY_EXPIRATION_DATE_TIME
                    value = keyExpirationDateTime
                }
        )

        //Lock Information
        (lockInfo ?: error?.lockInfo)?.let {
            attributes.addAll(lockAttributes(it))
        }

        //Add Lock Exception
        error?.let { lockError ->
            attributes.add(
                    KeyValue().apply {
                        key = STATUS_CODE
                        value = lockError.errorCode()
                    }
            )

            attributes.add(
                    KeyValue().apply {
                        key = STATUS_MESSAGES
                        value = lockError.errorMessage().take(STATUS_CODE_MAX_SIZE)
                    }
            )
        }

        return attributes
    }

    private fun buildAdditionalSMKAttributes(sharedToken: String?): List<KeyValue> {
        val attributes = mutableListOf<KeyValue>()
        sharedToken?.let {
            listOf(
                    attributes.add(
                            KeyValue().apply {
                                key = KEY_SMK_SHARE_TOKEN
                                value = it
                            }
                    )
            )
        }
        return attributes
    }

    private fun getOperationStatus(error: MobileKeyException?): String =
            if (error == null) {
                MK_OP_SUCCESS
            } else {
                //The following cases should not be treated as errors
                when (error) {
                    MobileKeyException.UNLOCK_FAILED_NO_FEEDBACK -> MK_OP_INDETERMINATE
                    MobileKeyException.UNLOCK_REQUEST_TIMEOUT -> MK_OP_SCAN_TIMEOUT
                    MobileKeyException.UNLOCK_ATTEMPT_TIMEOUT -> MK_OP_MANUAL_TIMEOUT
                    else -> MK_OP_ERROR
                }
            }

    private fun lockAttributes(lockInfo: LockInfo): List<KeyValue> =
            listOf(
                    KeyValue().apply {
                        key = LOCK_ID
                        value = lockInfo.serialNumber
                    },
                    KeyValue().apply {
                        key = ROOM_NUMBER
                        value = lockInfo.name
                    },
                    KeyValue().apply {
                        key = BATTERY_STATUS
                        value = lockInfo.batteryStatus
                    },
                    KeyValue().apply {
                        key = LOCK_FIRMWARE
                        value = lockInfo.firmwareVersion
                    }
            )
}
