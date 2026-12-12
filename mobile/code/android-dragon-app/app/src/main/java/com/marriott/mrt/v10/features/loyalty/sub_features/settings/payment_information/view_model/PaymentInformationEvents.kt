package com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.view_model

sealed class PaymentInformationEvents {
    object NavigateBack : PaymentInformationEvents()
    object NavigateToAddCard : PaymentInformationEvents()
    data class NavigateToCoBrandWebView(val destinationUrl: String) : PaymentInformationEvents()
    data class NavigateToEditCard(val id: String) : PaymentInformationEvents()
}
