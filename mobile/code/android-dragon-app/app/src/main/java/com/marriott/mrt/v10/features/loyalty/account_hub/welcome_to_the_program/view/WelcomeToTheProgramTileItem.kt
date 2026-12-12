package com.marriott.mrt.v10.features.loyalty.account_hub.welcome_to_the_program.view

import com.marriott.mrt.R
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BaseDEMTileItem

data class WelcomeToTheProgramTileItem(
        override val adobeTargetKey: String = "",
        override val headlineText: String? = null,
        override val imageUrl: String = "",
        override val category: String = "",
        override val metaTags: String = "",
        override val analyticsName: String? = null,
        private val analytics: BaseAnalytics,
        private val event: (url: BaseDEMTileItem) -> Unit
) : BaseDEMTileItem(
        analyticsName = analyticsName,
        headlineText = headlineText,
        imageUrl = imageUrl,
        category = category,
        metaTags = metaTags,
        baseAdobeTargetKey = adobeTargetKey,
        baseItemIndex = 1,
        baseAnalytics = analytics,
        action = event
) {
    override fun getLayoutId(): Int = R.layout.loyalty_list_item_account_hub_welcome_to_the_program
}
