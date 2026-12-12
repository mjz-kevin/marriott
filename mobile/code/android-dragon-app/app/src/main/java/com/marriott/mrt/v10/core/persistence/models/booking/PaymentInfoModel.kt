package com.marriott.mrt.v10.core.persistence.models.booking

import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.v10.core.util.payments.CreditCardType

/**
 * Payment Info Model containing the accepted payment methods and credit card types
 *
 * @param acceptedCardTypes credit card types accepted
 * @param paymentMethods accepted payment methods (examples: deposit - prepaid, guarantee - non prepay)
 */
data class PaymentInfoModel(
        val acceptedCardTypes: List<CreditCardType>,
        val paymentMethods: List<ProductPaymentMethods>
) {

    fun isAdvancePayment(): Boolean = paymentMethods.firstOrNull {
        ProductPaymentMethods.ccPaymentTypes.contains(it.id)
    }?.asPayment.getOrFalse()
}

/**
 * Contains information regarding different accepted types of payment methods
 *
 * @param id - the type code of the payment method
 * @param asGuarantee - whether this payment method is a guaranteed payment method
 * @param asPayment - whether this payment method pays up front(partial or in full)
 */
data class ProductPaymentMethods(
        val id: String,
        val asGuarantee: Boolean,
        val asPayment: Boolean
) {
    companion object {
        //This is the only public one because it is used as the default fallback in payment methods
        const val CODE_5_CC_GUARANTEE = "5.PMT"
        private const val CODE_4_CC_DEPOSIT = "4.PMT"
        private const val CODE_8_CC_DEPOSIT = "8.PMT"
        private const val DTT_CC_PREPAY = "PrePay"
        private const val DTT_CC_CREDIT_CARD = "CreditCard"
        private const val DTT_CC_DEPOSIT = "Deposit"

        // Used to filter through payment methods for accepted payment types
        val ccPaymentTypes = listOf(
                // BAU Payment Types
                CODE_4_CC_DEPOSIT,
                CODE_5_CC_GUARANTEE,
                CODE_8_CC_DEPOSIT,

                // DTT Payment Types
                DTT_CC_PREPAY,
                DTT_CC_CREDIT_CARD,
                DTT_CC_DEPOSIT
        )
    }
}
