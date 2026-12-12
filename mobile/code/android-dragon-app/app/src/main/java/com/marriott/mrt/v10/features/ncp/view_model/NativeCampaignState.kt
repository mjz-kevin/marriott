package com.marriott.mrt.v10.features.ncp.view_model

import com.marriott.mrt.v10.features.ncp.CampaignContent

data class NativeCampaignState(
        val campaignContent: CampaignContent? = null,
        val isLoading: Boolean = true
)
