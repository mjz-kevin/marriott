package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.view_model

import android.content.res.Resources
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemHeaderData
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemPointsModel

data class EarnRedeemState(
        val earnRedeemButtons: List<EarnRedeemHeaderData> = emptyList(),
        val titleResId: Int = Resources.ID_NULL,
        val earnRedeemPointsModel: EarnRedeemPointsModel? = null,
        val earnRedeemListItems: List<GenericItem> = emptyList(),
        val pointsText: String = ""
)
