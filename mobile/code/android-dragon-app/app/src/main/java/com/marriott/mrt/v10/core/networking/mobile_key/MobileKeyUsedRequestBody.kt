package com.marriott.mrt.v10.core.networking.mobile_key

import com.google.gson.annotations.SerializedName

@Deprecated("Use ReportMobileKeyUsedBuilder to report digital key used with DTT")
data class MobileKeyUsedRequestBody constructor(
        @SerializedName("digitalKeyUsed") var keyUsedSuccess: Boolean = true,
        @SerializedName("digitalKeyFirstUseDateTime") var keyUsedTimestamp: String
)
