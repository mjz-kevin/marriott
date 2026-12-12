package com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view_model

sealed interface PaymentInformationIntent {
    data object OnBackClick : PaymentInformationIntent
    data object OnAddCardClick : PaymentInformationIntent
    data class OnCardClick(val id: String) : PaymentInformationIntent
    data class OnCoBrandTileClick(val destinationUrl: String) : PaymentInformationIntent
}

typealias PaymentInformationIntentLambda = (PaymentInformationIntent) -> Unit
