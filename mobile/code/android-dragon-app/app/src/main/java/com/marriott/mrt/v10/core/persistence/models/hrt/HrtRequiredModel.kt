package com.marriott.mrt.v10.core.persistence.models.hrt

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * This model is used to capture the "ElevatedTokenRequiredError" element from UXL HRT 403 responses.
 * This is populated by HRTInterceptor and provided to the MFA screen to help fetch the required
 * elevated token.
 */
@Parcelize
data class HrtRequiredModel(
        val emailAddress: String?,
        val mfaOptions: List<String>?,
        val phones: List<Phone>?,
        val sessionId: String?
) : Parcelable

@Parcelize
data class Phone(
        val number: Number?,
        val type: Type?
) : Parcelable

@Parcelize
data class Number(
        val countryCode: String?,
        val original: String?,
        val international: String?,
        val national: String?,
        val display: String?,
        val areaCityCode: String?,
        val extension: String?,
        val number: String?
) : Parcelable

@Parcelize
data class Type(
        val code: String?
) : Parcelable
