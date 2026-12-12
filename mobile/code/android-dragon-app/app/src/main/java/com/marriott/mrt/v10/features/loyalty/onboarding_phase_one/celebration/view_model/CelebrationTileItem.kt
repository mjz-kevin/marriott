package com.marriott.mrt.v10.features.loyalty.onboarding_phase_one.celebration.view_model

import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BaseDEMTileItem

data class CelebrationTileItem(
        override val adobeTargetKey: String = "",
        override val headlineText: String? = null,
        override val imageUrl: String = "",
        override val category: String = "",
        override val metaTags: String = "",
        override val analyticsName: String? = null,
        val endImageUrl: String = "",
        private val analytics: BaseAnalytics,
        val event: (url: BaseDEMTileItem) -> Unit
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
    override fun getLayoutId(): Int {
        TODO("Not yet implemented")
    }
}
