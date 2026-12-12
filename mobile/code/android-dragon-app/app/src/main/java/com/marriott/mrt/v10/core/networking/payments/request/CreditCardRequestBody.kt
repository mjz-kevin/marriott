package com.marriott.mrt.v10.core.networking.payments.request

import com.google.gson.annotations.SerializedName
import com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods.Expiration
import com.marriott.mrt.features.book_stay.reservation.add_card.model.CodeType

/**
 * Credit card request body used to get the paymentMethodId needed
 * to book a reservation and/or get Freedom Pay token to add CC to
 * user's account
 *
 *   sampleRegular: "creditCards": [
 *     {
 *       "number": "4111111111111111",
 *       "cvvCode": "123",
 *       "expiration": {
 *         "month": 1,
 *         "year": 2022
 *       },
 *       "type": {
 *         "code": "V"
 *       },
 *       "creditCardDescription": "personal",
 *       "cardHolderName": "John Doe"
 *     }
 *   ],
 *
 * @property number - can represent cardNumber entered by customer or Freedom Pay Token
 * @property type - card type
 * @property creditCardDescription - label of card like "personal" or "business" only used for saving card to file
 * @property cardHolderName - name of card holder
 */
data class CreditCardRequestBody(
        @SerializedName("number") val number: String,
        @SerializedName("type") val type: CodeType,
        @SerializedName("creditCardDescription") val creditCardDescription: String? = null,
        @SerializedName("cardHolderName") val cardHolderName: String,
        @SerializedName("expiration") val expirationDate: Expiration?
)
