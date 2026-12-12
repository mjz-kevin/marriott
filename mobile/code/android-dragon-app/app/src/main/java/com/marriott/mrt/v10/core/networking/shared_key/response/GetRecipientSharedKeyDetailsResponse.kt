package com.marriott.mrt.v10.core.networking.shared_key.response

import com.google.gson.annotations.SerializedName
import com.marriott.mrt.core.network.response.NetworkResponse
import com.marriott.mrt.core.network.services.trips.response.item_stay.DigitalKeyStatus
import com.marriott.mrt.core.network.services.trips.response.item_stay.RoomInformationBlock

/**
 * Response when fetching recipient shared key details.
 */
@Deprecated("Use sharedDigitalKey inside SharedKeyService to fetch recipient shared key details with DTT")
class GetRecipientSharedKeyDetailsResponse(
        @SerializedName("photoIdCheckRequired") val photoIdCheckRequired: Boolean,
        @SerializedName("digitalKeyStatus") val digitalKeyStatus: DigitalKeyStatus,
        @SerializedName("roomInformation") val roomInformationList: List<RoomInformationBlock>,
        @SerializedName("sharedKeyRegistrationStatus") val sharedKeyRegistrationStatus: DigitalKeyStatus,
        @SerializedName("sharedKeyStatus") val sharedKeyStatus: String,
        @SerializedName("nonRoomAccessInformation") val nonRoomAccessInfo: List<String>?
) : NetworkResponse()
