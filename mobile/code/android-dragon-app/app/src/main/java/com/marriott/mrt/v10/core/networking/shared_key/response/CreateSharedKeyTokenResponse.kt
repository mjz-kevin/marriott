package com.marriott.mrt.v10.core.networking.shared_key.response

import com.google.gson.annotations.SerializedName
import com.marriott.mrt.core.network.response.NetworkResponse

/**
 * Response that comes back for the /v3/keyshare/token API
 * Shared Key API
 *
 */
@Deprecated("Use createDigitalKeyShareToken inside SharedKeyService to create a shared key token with DTT")
data class CreateSharedKeyTokenResponse(
        @SerializedName("sharedKeyToken") val sharedToken: String,
        @SerializedName("sharedKeyTokenExpiryTime") val sharedKeyTokenExpiryTime: String
) : NetworkResponse()
