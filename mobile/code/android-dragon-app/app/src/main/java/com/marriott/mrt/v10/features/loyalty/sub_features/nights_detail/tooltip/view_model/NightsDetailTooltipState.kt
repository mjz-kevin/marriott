package com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.tooltip.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BulletTileItem

data class NightsDetailTooltipState(
        @StringRes val nightsDetailTooltipHeaderTitleTextRes: Int? = null,
        @StringRes val nightsDetailTooltipBodyTextRes: Int? = null,
        val shouldDisplayMissingStayReasons: Boolean = false,
        val missingStayReasonsList: List<BulletTileItem> = emptyList()
)
