package com.marriott.mrt.v10.features.booking.sub_features.free_night_awards_info.view_model

import com.marriott.mrt.v10.features.booking.sub_features.free_night_awards_info.view.adapter_model.FreeNightAwardInfoTileItem

data class FreeNightAwardsInfoState(
    val infoSections: List<FreeNightAwardInfoTileItem>? = null,
    val fnaTopOffPoints: String? = null,
)
