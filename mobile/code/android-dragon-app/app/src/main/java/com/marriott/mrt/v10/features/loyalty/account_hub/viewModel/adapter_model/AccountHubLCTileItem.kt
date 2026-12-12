package com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model

import com.marriott.mrt.v10.features.common.quick_action_horizontal_item.QuickActionHorizontalAction
import com.marriott.mrt.v10.features.common.quick_action_horizontal_item.QuickActionHorizontalGenericItem

data class AccountHubLCTileItem(
        override val imageRewardLevelTint: Int,
        override val backgroundImage: Int,
        override var title: String,
        override var subTitle: String,
        override val imageDrawableRes: Int,
        override var actions: QuickActionHorizontalAction
) : QuickActionHorizontalGenericItem(
        title = title,
        subTitle = subTitle,
        imageUrl = "",
        backgroundImage = backgroundImage,
        imageDrawableRes = imageDrawableRes,
        imageRewardLevelTint = imageRewardLevelTint,
        actions = actions
)
