package com.marriott.mrt.v10.core.networking.shared_key.request

import com.google.gson.annotations.SerializedName

@Deprecated("Use updateDigitalKeyStatus inside SharedKeyService to accept a shared key invitation with DTT")
sealed class SharedMobileKeyUpdateBodyParam(
        @SerializedName("deviceId") val _deviceId: String? = null,
        @SerializedName("sharedKeyToken") val _sharedKeyToken: String? = null,
        @SerializedName("sharedKeyStatus") val _sharedKeyStatus: String? = null,
        @SerializedName("recipientGivenName") val _recipientGivenName: String? = null,
        @SerializedName("recipientSurname") val _recipientSurname: String? = null,
        @SerializedName("recipientRewardsNumber") val _recipientRewardsNumber: String? = null,
        @SerializedName("recipientRewardsLevel") val _recipientRewardsLevel: String? = null,
        @SerializedName("sharedKeyDownloaded") val _sharedKeyDownloaded: Boolean? = null,
        @SerializedName("sharedKeyFirstDownloadDateTime") val _sharedKeyFirstDownloadDateTime: String? = null,
        @SerializedName("sharedKeyUsed") val _sharedKeyUsed: Boolean? = null,
        @SerializedName("sharedKeyFirstUseDateTime") val _sharedKeyFirstUseDateTime: String? = null
)

@Deprecated("Use updateDigitalKeyStatus inside SharedKeyService to accept a shared key invitation with DTT")
data class AcceptSharedMobileKeyInvitationUpdateBodyParams(
        val deviceId: String,
        val sharedKeyToken: String,
        val sharedKeyStatus: String,
        val recipientGivenName: String,
        val recipientSurname: String,
        val recipientRewardsNumber: String,
        val recipientRewardsLevel: String,
) : SharedMobileKeyUpdateBodyParam(
        _deviceId = deviceId,
        _sharedKeyToken = sharedKeyToken,
        _sharedKeyStatus = sharedKeyStatus,
        _recipientGivenName = recipientGivenName,
        _recipientSurname = recipientSurname,
        _recipientRewardsNumber = recipientRewardsNumber,
        _recipientRewardsLevel = recipientRewardsLevel
)

@Deprecated("Use ReportMobileKeyDownloadBuilder inside mobile_key package to report shared key download")
data class DownloadedSharedMobileKeyUpdateBodyParams(
        val deviceId: String,
        val sharedKeyToken: String,
        val sharedKeyDownloaded: Boolean = true,
        val sharedKeyFirstDownloadDateTime: String
) : SharedMobileKeyUpdateBodyParam(
        _deviceId = deviceId,
        _sharedKeyToken = sharedKeyToken,
        _sharedKeyDownloaded = sharedKeyDownloaded,
        _sharedKeyFirstDownloadDateTime = sharedKeyFirstDownloadDateTime
)

@Deprecated("Use ReportMobileKeyUsedBuilder inside mobile_key package to report shared key used")
data class UsedSharedMobileKeyUpdateBodyParams(
        val deviceId: String,
        val sharedKeyToken: String,
        val sharedKeyUsed: Boolean = true,
        val sharedKeyFirstUseDateTime: String
) : SharedMobileKeyUpdateBodyParam(
        _deviceId = deviceId,
        _sharedKeyToken = sharedKeyToken,
        _sharedKeyUsed = sharedKeyUsed,
        _sharedKeyFirstUseDateTime = sharedKeyFirstUseDateTime
)
