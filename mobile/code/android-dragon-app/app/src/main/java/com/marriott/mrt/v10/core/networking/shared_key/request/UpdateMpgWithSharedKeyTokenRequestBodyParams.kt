package com.marriott.mrt.v10.core.networking.shared_key.request

import com.google.gson.annotations.SerializedName

/**
 * Request body for updating mpg with a shared key token.
 */
@Deprecated(
        "Use confirmDigitalKeyInvitationSent inside SharedKeyService to confirm the shared key token was sent with DTT"
)
data class UpdateMpgWithSharedKeyTokenRequestBodyParams(
        @SerializedName("acceptedSharedKeyTermsAndConditions")
        private val acceptedSharedKeyTermsAndConditions: Boolean,

        @SerializedName("sharedKeyToken")
        private val sharedKeyToken: String,

        @SerializedName("recipientNickName")
        private val recipientNickName: String,

        @SerializedName("sharedKeyTokenExpiryTime")
        private val sharedKeyTokenExpiryTime: String

)
