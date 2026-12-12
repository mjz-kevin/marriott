package com.marriott.mrt.v10.features.booking.sub_features.eligible_awards.view_model

import com.marriott.mrt.v10.features.booking.sub_features.eligible_awards.view.adapter_model.EligibleAwardTileItem

data class EligibleAwardsState(
        val awardItems: List<EligibleAwardTileItem> = emptyList(),
        val isSaveButtonLoading: Boolean = false
)
