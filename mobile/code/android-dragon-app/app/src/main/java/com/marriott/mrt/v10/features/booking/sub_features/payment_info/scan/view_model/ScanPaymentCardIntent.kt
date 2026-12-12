package com.marriott.mrt.v10.features.booking.sub_features.payment_info.scan.view_model

sealed interface ScanPaymentCardIntent {
    data object OnCancelClick : ScanPaymentCardIntent
}

typealias ScanPaymentCardIntentLambda = (ScanPaymentCardIntent) -> Unit
