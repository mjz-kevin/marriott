package com.marriott.mrt.v10.core.networking.payments.response

import com.google.gson.annotations.SerializedName

/**
 * Response from CreatePaymentMethodResponse service call returns a
 * paymentID used to book a hotel reservation.
 *
 * @property paymentMethodId - used to book reservation
 * @property createTimestamp - timestamp recorded during id creation
 */
data class CreatePaymentMethodResponse(
        @SerializedName("id") val paymentMethodId: String,
        @SerializedName("createTimestamp") val createTimestamp: String
)
