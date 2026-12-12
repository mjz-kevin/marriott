package com.marriott.mrt.v10.features.booking.sub_features.payment_info.scan.view_model

import com.marriott.mrt.v10.core.util.payments.CreditCard

sealed class ScanPaymentCardEvents {
    object NavigateBack : ScanPaymentCardEvents()
    data class OnResultsAcquired(val card: CreditCard?) : ScanPaymentCardEvents()
}
