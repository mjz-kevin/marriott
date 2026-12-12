package com.marriott.mrt.v10.core.networking.shared_key.request

import com.google.gson.annotations.SerializedName

/**
 * Common SMK request body for fetching and updating shared key.
 */
@Deprecated(
        "Use updateSharedKeyStatus inside SharedKeyService to update the shared key status with DTT"
)
data class SharedKeyRequestBodyParams(
        @SerializedName("sharedKeyStatus")
        private val sharedKeyStatus: String,
        @SerializedName("sharedKeyToken")
        private val sharedKeyToken: String
)
