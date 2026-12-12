package com.marriott.mrt.v10.core.persistence.models.signIn

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Model used for Login via EAA
 * @property accessToken - Access token of user once login is success
 * @property altCustomerId - Customer Id of user
 * @property expiresIn - Expiration value of Access Token
 * @property refreshToken - Refresh token of user once login is success
 * @property emailAddress - Email address for which OTP needs to be sent
 * @property phoneNumbers - Phone Number for which OTP needs to be sent
 * @property sessionId - session Id value for checking session validity
 * @property mfaOptions - OTP options like email or phone/sms
 * @property otpRequired - otpRequired value based on which MFA screen is shown
 */
@Parcelize
data class EAASignInModel(
        val accessToken: String,
        val altCustomerId: String,
        val rewardsNumber: String,
        val expiresIn: Int,
        val refreshToken: String,
        val emailAddress: String? = null,
        val phoneNumbers: List<String>? = null,
        val sessionId: String? = null,
        val mfaOptions: List<String>? = null,
        val otpRequired: Boolean
) : Parcelable

/**
 * companion objects for EMAIL and SMS types
 */
object MFAOptionType {
    const val OOB_SMS = "OOB_SMS"
    const val OTP_EMAIL = "OTP_EMAIL"
}
