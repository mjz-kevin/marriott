package com.marriott.mrt.v10.features.ncp.view_model

sealed class NativeCampaignEvent {
    data object NavigateBackEvent : NativeCampaignEvent()
    data class NavigateToWeb(val url: String = "", val title: String = "") : NativeCampaignEvent()
    data class DisplayErrorMessage(val message: String) : NativeCampaignEvent()
}