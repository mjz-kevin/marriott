package com.marriott.mrt.v10.features.loyalty.account_hub.support.view_model

sealed class AccountHubSupportEvent {
    data class SupportTileClicked(
            val tile: AccountHubSupportTileItem
    ) : AccountHubSupportEvent()

    data class MakeAmbSupportRequest(
            val emailOrNumber: String?
    ) : AccountHubSupportEvent()

    data class NavigateToWebsite(
            val url: String
    ) : AccountHubSupportEvent()

    data object OnBackClicked : AccountHubSupportEvent()
}
