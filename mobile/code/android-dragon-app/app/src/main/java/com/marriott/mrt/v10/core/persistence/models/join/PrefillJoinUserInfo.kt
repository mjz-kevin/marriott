package com.marriott.mrt.v10.core.persistence.models.join

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/***
 * Data class used to prefill user info on Join screen
 */
@Parcelize
data class PrefillJoinUserInfo(
        val emailAddress: String,
        val firstName: String,
        val lastName: String,
        val phoneNumber: String,
        val countryCode: String,
        val phoneNumberDialCode: String? = null,
        val postalCode: String?,
) : Parcelable
