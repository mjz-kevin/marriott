package com.marriott.mrt.v10.features.loyalty.account_hub.adapter_model

data class AmbassadorConciergeAgentSupportHubItem(
        val title: String,
        val subtitle1: String?,
        val subtitle2: String?,
        val numberForAgentName: String,
        val emailForAgentName: String,
        val numberToCallAgent: String,
        val emailToAgent: String,
        val showDetailsByDefault: Boolean = false
)
