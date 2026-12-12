package com.marriott.mrt.v10.core.networking.graphql_services.extensions.booking

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelRoomAcceptedPaymentMethod.AcceptedPaymentMethod
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelRoomAcceptedPaymentMethod.CreditCard
import com.marriott.mrt.v10.core.persistence.models.booking.ProductPaymentMethods
import com.marriott.mrt.v10.core.util.payments.CreditCardType

/**
 * Utility to convert list of [AcceptedPaymentMethod] to list of [ProductPaymentMethods]
 */
fun List<AcceptedPaymentMethod?>.toPaymentMethods(): List<ProductPaymentMethods> =
        mapNotNull { paymentMethod ->
            if (ProductPaymentMethods.ccPaymentTypes.any { validCode ->
                    validCode.equals(paymentMethod?.typeCode, true)
                }
            ) {
                ProductPaymentMethods(
                        id = paymentMethod?.typeCode.orEmpty(),
                        asGuarantee = paymentMethod?.asGuarantee == true,
                        asPayment = paymentMethod?.asPayment == true
                )
            } else {
                null
            }
        }

/**
 * Utility to convert list of [CreditCard] to list of [CreditCardType]
 */
fun List<CreditCard?>.toCreditCard(): List<CreditCardType> = mapNotNull { creditCard ->
    creditCard?.androidLookup?.code.let { creditCardCode ->
        CreditCardType.getCreditCardTypeFromCode(creditCardCode).takeIf { type ->
            type != CreditCardType.UNKNOWN
        }
    }
}
