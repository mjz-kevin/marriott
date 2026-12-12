package com.marriott.mrt.v10.core.networking.payments.request

import com.google.gson.annotations.SerializedName
import com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods.BillingAddress
import com.marriott.mrt.core.network.v3.services.consumers.common.models.payment_methods.PaymentProcessAttribute
import com.marriott.mrt.features.book_stay.reservation.add_card.model.CodeType

/**
 * Create payment method request
 *
 * @property type - card type code
 * @property creditCards - credit card list
 * @property billingAddress - address for cc
 * @property paymentProcessAttributes - key/value pair usally for property code
 * @constructor Create empty Create payment method request
 */
data class CreatePaymentMethodRequest(
        @SerializedName("type") val type: CodeType,
        @SerializedName("creditCards") val creditCards: List<CreditCardRequestBody>,
        @SerializedName("billingAddress") val billingAddress: BillingAddress,
        @SerializedName("paymentProcessingAttributes") val paymentProcessAttributes: List<PaymentProcessAttribute>
)
