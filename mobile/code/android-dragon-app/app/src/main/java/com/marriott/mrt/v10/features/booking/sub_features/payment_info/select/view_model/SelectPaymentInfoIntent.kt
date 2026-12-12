package com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view_model

sealed interface SelectPaymentInfoIntent {
    data object OnBackClick : SelectPaymentInfoIntent
    data object OnSaveClick : SelectPaymentInfoIntent
    data object OnAddCardClick : SelectPaymentInfoIntent
    data object ScrollToTopComplete : SelectPaymentInfoIntent
    data class OnPaymentMethodSelected(val id: String) : SelectPaymentInfoIntent
    data class OnEditPaymentMethod(val id: String) : SelectPaymentInfoIntent
    data class OnDeletePaymentMethod(val id: String) : SelectPaymentInfoIntent
    data class OnCoBrandTileClick(val destinationUrl: String) : SelectPaymentInfoIntent
}

typealias SelectPaymentInfoIntentLambda = (SelectPaymentInfoIntent) -> Unit
