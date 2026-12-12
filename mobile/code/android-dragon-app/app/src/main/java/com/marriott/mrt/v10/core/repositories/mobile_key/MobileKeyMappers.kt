package com.marriott.mrt.v10.core.repositories.mobile_key

import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.lockframework.v2.util.MobileKeyError
import com.marriott.lockframework.v2.util.MobileKeyException
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsActiveStayReservationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsApplicationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsApplicationStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDeviceDetailInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDeviceInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDeviceOsType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDigitalKeyStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDigitalKeyVendorType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsRegistrationType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsTransactionInput
import com.marriott.mrt.v10.core.persistence.models.mobile_key.MobileKeyStatus
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.repositories.mobile_key.builders_legacy.MobileKeyRegistrationType
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional

private const val MK_OP_SUCCESS: String = "Success"
private const val MK_OP_INDETERMINATE: String = "Indeterminate"
private const val MK_OP_SCAN_TIMEOUT: String = "ScanTimeout"
private const val MK_OP_MANUAL_TIMEOUT: String = "ManualTimeout"
private const val MK_OP_ERROR: String = "Error"

/**
 * This function returns the user's device information
 * @param deviceId: User's device unique ID
 */
fun toHotelOpsDeviceInput(deviceId: String) = HotelOpsDeviceInput(
        id = deviceId,
        app = HotelOpsApplicationInput(
                name = BuildConfig.APPLICATION_ID.toOptional(),
                status = HotelOpsApplicationStatus.ACTIVE.toOptional(),
                version = DeviceUtils.BonvoyBuildConfig.versionName().toOptional()
        ).toOptional(),
        detail = HotelOpsDeviceDetailInput(
                operatingSystem = HotelOpsDeviceOsType.ANDROID.toOptional(),
                osVersion = DeviceUtils.BuildInfo.releaseVersion().toOptional(),
                type = "%s %s".format(
                        DeviceUtils.BuildInfo.manufacturer(),
                        DeviceUtils.BuildInfo.model()
                ).toOptional()
        ).toOptional()
)

/**
 * This function returns the mobile key unlock transaction information.
 * @param mobileKeyError (optional) the error returned by lock framework.
 * @param transactionDateTime timestamp when the MK operation occurred.
 * @param transactionDuration the duration of the MK operation in ms.
 */
fun toHotelOpsTransactionInput(
        mobileKeyError: MobileKeyError?,
        transactionDateTime: String?,
        transactionDuration: Long,
) = HotelOpsTransactionInput(
        code = mobileKeyError?.errorCode().toOptional(),
        duration = transactionDuration.toOptional(),
        eventOccurredAt = transactionDateTime.orEmpty(),
        message = mobileKeyError?.errorMessage().toOptional(),
        status = mobileKeyError?.mobileKeyException.operationStatus
)

/**
 * This function returns the user's active stay information
 * @param startDate
 * @param confirmationNumber
 * @param propertyCode
 * @param endDate
 */
fun toHotelOpsActiveStayReservationInput(
        startDate: String,
        confirmationNumber: String,
        propertyCode: String,
        endDate: String
) = HotelOpsActiveStayReservationInput(
        arrivalDate = startDate,
        confirmationNumber = confirmationNumber,
        propertyCode = propertyCode,
        departureDate = endDate.toOptional()
)

/**
 * A mapper that converts a MobileKeyVendor into a HotelOpsDigitalKeyVendorType
 */
fun MobileKeyVendor.toHotelOpsDigitalKeyVendorType(): HotelOpsDigitalKeyVendorType {
    return when (this) {
        MobileKeyVendor.SAFLOK -> HotelOpsDigitalKeyVendorType.KABA
        MobileKeyVendor.ONITY -> HotelOpsDigitalKeyVendorType.ONITY
        MobileKeyVendor.VING -> HotelOpsDigitalKeyVendorType.VING
    }
}

/**
 * A field that maps the mobile key exception to the dtt operation status code
 */
val MobileKeyException?.operationStatus: String
    get() = if (this == null) {
        MK_OP_SUCCESS
    } else {
        //The following cases should not be treated as errors
        when (this) {
            MobileKeyException.UNLOCK_FAILED_NO_FEEDBACK -> MK_OP_INDETERMINATE
            MobileKeyException.UNLOCK_REQUEST_TIMEOUT -> MK_OP_SCAN_TIMEOUT
            MobileKeyException.UNLOCK_ATTEMPT_TIMEOUT -> MK_OP_MANUAL_TIMEOUT
            else -> MK_OP_ERROR
        }
    }

fun HotelOpsDigitalKeyVendorType.toMobileKeyVendor(): MobileKeyVendor? {
    return when (this) {
        HotelOpsDigitalKeyVendorType.KABA -> MobileKeyVendor.SAFLOK
        HotelOpsDigitalKeyVendorType.ONITY -> MobileKeyVendor.ONITY
        HotelOpsDigitalKeyVendorType.VING -> MobileKeyVendor.VING
        else -> null
    }
}

fun HotelOpsDigitalKeyStatus.toMobileKeyStatus(): MobileKeyStatus? {
    return when (this) {
        HotelOpsDigitalKeyStatus.READY -> MobileKeyStatus.KEY_READY
        HotelOpsDigitalKeyStatus.REQUESTED -> MobileKeyStatus.KEY_REQUESTED
        else -> null
    }
}

fun MobileKeyRegistrationType.toHotelOpsRegistrationType(): HotelOpsRegistrationType =
        when (this) {
            MobileKeyRegistrationType.CARD -> HotelOpsRegistrationType.CARD
            MobileKeyRegistrationType.CHECK_IN -> HotelOpsRegistrationType.MCI
            MobileKeyRegistrationType.IN_STAY -> HotelOpsRegistrationType.IS
            MobileKeyRegistrationType.SHARE -> HotelOpsRegistrationType.SHARE
        }

data class ReservationInfo(
    val arrivalDate: String,
    val confirmationNumber: String,
    val departureDate: String,
    val propertyCode: String,
)

fun Trip.toReservationInfo(): ReservationInfo =
        ReservationInfo(
                arrivalDate = this.startDate,
                confirmationNumber = this.confirmationNumber,
                departureDate = this.endDate,
                propertyCode = this.propertyCode,
        )
