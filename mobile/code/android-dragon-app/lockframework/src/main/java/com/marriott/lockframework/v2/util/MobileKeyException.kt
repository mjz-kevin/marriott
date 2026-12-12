package com.marriott.lockframework.v2.util

/**
 * Errors sent by each vendor is converted to these common exceptions
 */
enum class MobileKeyException(val code: Int, val message: String) {
    //General Errors x
    BLE_NOT_AVAILABLE(code = 1, message = "BLE is not available"),
    SERVER_TIME_OUT(code = 2, message = "There is a problem communicating with the server"),
    FETCH_VENDOR_INSTANCE_FAILED(code = 3, message = "Failed to create the vendor instance"),
    FETCH_DEVICE_ID_FAILED(code = 4, message = "Failed to retrieve the device ID"),
    SDK_STARTUP_FAILED(code = 5, message = "The vendor's SDK failed to startup"),
    VENDOR_STARTUP_FAILED(code = 6, message = "The device has not been setup with the vendor's cloud"),
    UNKNOWN(code = 7, message = "Unknown error"),
    GENERIC(code = 8, message = "Generic error"),
    SDK_BUSY(code = 9, message = "The vendor's SDK is busy, cannot execute command"),

    //Registration Errors 1xx
    INVALID_REGISTRATION_CODE(code = 100, message = "The verification code provided was rejected by the vendor"),
    FETCH_REGISTRATION_VERIFICATION_CODE_FAILED(
        code = 101,
        message = "Unable to retrieve a verification code from MPG"
    ),
    VENDOR_REGISTRATION_REQUEST_FAILED(code = 102, message = "Unable to complete registration request with the vendor"),
    VENDOR_REGISTRATION_SETUP_FAILED(code = 103, message = "The registration request was rejected by the vendor"),
    MPG_REGISTRATION_LINK_FAILED(code = 104, message = "Unable to link device with MPG"),
    MPG_REGISTRATION_CONFIRMATION_FAILED(
        code = 105,
        message = "MPG confirms that the device is not registered on the vendor side"
    ),
    DEVICE_ALREADY_REGISTERED(code = 106, message = "The device is already registered with the vendor"),
    DEVICE_REGISTRATION_REVOKED(code = 107, message = "The vendor has revoked this device's registration"),
    PREREGISTRATION_TOKEN_NOT_ACQUIRED(code = 108, message = "Pre-registration not performed correctly from MPG side"),
    REGISTRATION_FAILED_CONTACT_VENDOR(
        code = 109,
        message = "Registration error requires contacting vendor for assistance"
    ),
    REGISTRATION_FAILED_UNKNOWN(
        code = 110,
        message = "This registration error hasn't been mapped, and it is currently unknown"
    ),
    REGISTRATION_FAILED_MISSING_STAY_DETAILS(
        code = 111,
        message = "Missing necessary stay details to proceed with registration"
    ),
    DEREGISTRATION_FAILED(code = 112, message = "Deregistration Failed"),
    FRAMEWORK_REGISTRATION_FAILURE(code = 113, message = "Framework Registration Failure"),
    FRAMEWORK_REGISTRATION_CANCELED(code = 114, message = "Framework Registration Canceled"),

    //Key Download Errors 2xx
    KEY_DOWNLOAD_IN_PROGRESS(code = 200, message = "Another key sync request is already in progress"),
    KEY_NOT_FOUND(
        code = 201,
        message = "After syncing with the vendor for the key information, no matching keys were found"
    ),
    KEY_SYNC_TIMEOUT(code = 202, message = "The key sync request with the vendor has timed out"),
    KEY_SYNC_FAILED(code = 203, message = "The key sync request with the vendor has failed"),
    KEY_CONFIRMATION_NUMBER_VERIFICATION_FAILED(
        code = 204,
        message = "The key sync request with the vendor was successful but none of the keys match the confirmation number for this reservation"
    ),
    KEY_TIMESTAMP_VERIFICATION_FAILED(
        code = 205,
        message = "The key sync request with the vendor was successful but none of the keys match the key issued timestamp for this reservation"
    ),
    KEY_METADATA_INVALID(
        code = 206,
        message = "The key sync request with the vendor was successful but the vendor's keys have invalid metadata"
    ),
    KEY_DOWNLOAD_FAILED_CONTACT_VENDOR(
        code = 207,
        message = "Download error requires contacting vendor for assistance"
    ),
    KEY_DOWNLOAD_FAILED_UNKNOWN(
        code = 208,
        message = "This download error hasn't been mapped, and it is currently unknown"
    ),

    //Unlock Errors 3xx
    UNLOCK_REQUEST_TIMEOUT(code = 300, message = "The unlocking request has timed out"),
    UNLOCK_FAILED_NO_FEEDBACK(
        code = 301,
        message = "The unlocking request was successful but the lock didn't return feedback"
    ),
    UNLOCK_FAILED_INCORRECT_LOCK(
        code = 302,
        message = "None of the keys on the user's device are a match for this lock"
    ),
    UNLOCK_FAILED_KEY_EXPIRED(code = 303, message = "The key for this lock has expired"),
    UNLOCK_FAILED_BOLT_LATCHED(
        code = 304,
        message = "The key for this lock is valid but the bolt is latched from the inside"
    ),
    UNLOCK_SCAN_IN_PROGRESS(code = 305, message = "An unlocking request is already in progress"),
    UNLOCK_SCAN_CANCELLED(code = 306, message = "The unlocking request has been cancelled"),
    UNLOCK_FAILED_LOCK_OFFLINE(code = 307, message = "The lock is not operational at this point"),
    UNLOCK_FAILED_RESTRICTED_HOURS(
        code = 308,
        message = "The key is valid but the lock has time restrictions and is currently closed"
    ),
    UNLOCK_FAILED_LOW_BATTERY(code = 309, message = "The lock has a low battery status"),
    UNLOCK_FAILED_CONTACT_VENDOR(code = 310, message = "Unlocking error requires contacting vendor for assistance\""),
    UNLOCK_FAILED_INVALID_KEY(code = 311, message = "The key has invalid data"),
    UNLOCK_FAILED_PAIRING(code = 312, message = "There has been an error in the lock communication's process"),
    UNLOCK_FAILED_NO_CONNECTION(code = 313, message = "The device failed to connect with the lock"),
    UNLOCK_FAILED_UNKNOWN(code = 314, message = "This unlocking error hasn't been mapped, and it is currently unknown"),
    UNLOCK_ATTEMPT_TIMEOUT(code = 315, message = "The unlocking request has timed out")
}
