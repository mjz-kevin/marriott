package com.marriott.mrt.core.network.v3.services.first_copy.response

import com.google.gson.annotations.SerializedName

/***
 * This Class is used to Hold the response from FirstCopyRequest for Join and Booking Flow. Great Landing
 */
data class FirstCopyResponse(
        @SerializedName("documentId")
        val documentId: String?
)
