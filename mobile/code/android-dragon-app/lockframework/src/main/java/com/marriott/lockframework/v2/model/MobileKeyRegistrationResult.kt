package com.marriott.lockframework.v2.model

import com.marriott.lockframework.v2.util.MobileKeyError
import com.marriott.lockframework.v2.util.MobileKeyException

/**
 * The mobile key registration process result
 */
sealed interface MobileKeyRegistrationResult {
    object Success : MobileKeyRegistrationResult
    object AlreadyRegistered : MobileKeyRegistrationResult
    object NoDeviceId : MobileKeyRegistrationResult
    object NoTokenProvided : MobileKeyRegistrationResult
    object RegistrationTimeout : MobileKeyRegistrationResult
    object RegistrationInProgress : MobileKeyRegistrationResult
    data class RegistrationCancelled(val error: String) : MobileKeyRegistrationResult
    data class MPGTokenRequestFailed(val error: String) : MobileKeyRegistrationResult
    data class RegistrationFailed(val error: MobileKeyError, val token: String) : MobileKeyRegistrationResult
}

fun MobileKeyRegistrationResult.toMobileKeyError(): MobileKeyError? =
        when (this) {
            is MobileKeyRegistrationResult.Success,
            is MobileKeyRegistrationResult.AlreadyRegistered ->
                null
            is MobileKeyRegistrationResult.RegistrationFailed ->
                this.error
            is MobileKeyRegistrationResult.MPGTokenRequestFailed ->
                MobileKeyError(
                    MobileKeyException.FETCH_REGISTRATION_VERIFICATION_CODE_FAILED,
                    vendorMessage = this.error
                )
            is MobileKeyRegistrationResult.RegistrationCancelled ->
                MobileKeyError(MobileKeyException.FRAMEWORK_REGISTRATION_CANCELED, vendorMessage = this.error)
            else ->
                MobileKeyError(MobileKeyException.FRAMEWORK_REGISTRATION_FAILURE, vendorMessage = this.description())
        }

fun MobileKeyRegistrationResult.isRegistered(): Boolean =
        when (this) {
            is MobileKeyRegistrationResult.Success,
            is MobileKeyRegistrationResult.AlreadyRegistered -> true
            else -> false
        }

fun MobileKeyRegistrationResult.errorMsg(): String = when (this) {
    is MobileKeyRegistrationResult.RegistrationCancelled -> this.error
    is MobileKeyRegistrationResult.MPGTokenRequestFailed -> this.error
    is MobileKeyRegistrationResult.RegistrationFailed -> "${this.error.errorCode()} ${this.error.errorMessage()}"
    else -> ""
}

/**
 * Returns the vendor registration token in the event that registration fails.
 */
fun MobileKeyRegistrationResult.vendorRegistrationToken(): String = when (this) {
    is MobileKeyRegistrationResult.RegistrationFailed -> this.token
    else -> ""
}

fun MobileKeyRegistrationResult.description(): String = when (this) {
    MobileKeyRegistrationResult.AlreadyRegistered -> "Already Registered"
    MobileKeyRegistrationResult.NoDeviceId -> "Registration - No Device ID"
    MobileKeyRegistrationResult.NoTokenProvided -> "Registration - No MPG Token Provided"
    MobileKeyRegistrationResult.RegistrationInProgress -> "Registration - In Progress"
    MobileKeyRegistrationResult.RegistrationTimeout -> "Registration - Timeout"
    is MobileKeyRegistrationResult.Success -> "Registration - Success"
    is MobileKeyRegistrationResult.RegistrationCancelled -> "Registration - Canceled"
    is MobileKeyRegistrationResult.RegistrationFailed -> "Registration - Failed - ${this.error.errorMessage()}"
    is MobileKeyRegistrationResult.MPGTokenRequestFailed -> "Registration - MPG Token Request - Failed ${this.error}"
}
