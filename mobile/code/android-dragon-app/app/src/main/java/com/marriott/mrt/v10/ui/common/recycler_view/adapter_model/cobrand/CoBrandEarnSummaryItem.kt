package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand

import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.updateLayoutParams
import androidx.databinding.ViewDataBinding
import com.marriott.components.generic_adapter.GenericItemViewHolder
import com.marriott.mrt.R
import com.marriott.mrt.databinding.LoyaltyListItemCobrandEarnSummaryTileItem10Binding
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BaseDEMTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.CoBrandBaseDEMTileItem

data class CoBrandEarnSummaryItem(
        override val adobeTargetKey: String = "",
        override val analyticsName: String? = null,
        override val category: String = "",
        override val metaTags: String = "",
        override val imageUrl: String = "",
        override val headlineText: String = "",
        override val bodyText: String? = null,
        override val destinationUrl: String? = null,
        private val analytics: BaseAnalytics? = null,
        override val imageAltTag: String? = null,
        override val isLoyaltyOffer: Boolean = true,
        val isLoading: Boolean = false,
        val ribbonColorResourceId: Int = 0,
        private val event: (item: BaseDEMTileItem) -> Unit
) : CoBrandBaseDEMTileItem(
        analyticsName = analyticsName,
        category = category,
        metaTags = metaTags,
        baseAdobeTargetKey = adobeTargetKey,
        baseItemIndex = 1,
        baseAnalytics = analytics,
        action = event
) {
    override fun getLayoutId(): Int = R.layout.loyalty_list_item_cobrand_earn_summary_tile_item_10

    override fun bindVariables(binding: ViewDataBinding, holder: GenericItemViewHolder) {
        super.bindVariables(binding, holder)

        (binding as? LoyaltyListItemCobrandEarnSummaryTileItem10Binding)?.let {
            val tileWidth = DeviceUtils.pxWidthForDevice(
                    it.root.context,
                    R.dimen.account_hub_earn_summary_cobrand_card_width_percent
            )
            val loyaltyRibbonWidth = DeviceUtils.pxWidthForDevice(
                    it.root.context,
                    R.dimen.carousel_tile_item_width_one_point_six_percent
            )
            it.cobrandLoyaltyOfferCardView.updateLayoutParams<ConstraintLayout.LayoutParams> {
                width = tileWidth
            }

            it.cobrandLoyaltyOfferRibbonMaskView.layoutParams.apply {
                width = tileWidth
                height = it.cobrandLoyaltyOfferCardView.height
            }
            it.cobrandLoyaltyOfferRibbonImageView.layoutParams.apply {
                width = loyaltyRibbonWidth
                height = it.cobrandLoyaltyOfferCardView.height
            }
            it.executePendingBindings()
        }

    }
}

fun DEMContent.toCoBrandEarnSummaryItem(
        formattedUrl: String,
        analytics: BaseAnalytics?,
        ribbonColorResourceId: Int,
        event: (url: BaseDEMTileItem) -> Unit
) = CoBrandEarnSummaryItem(
        adobeTargetKey = adobeTargetKey,
        imageUrl = imageUrl,
        headlineText = getHeaderShort(),
        bodyText = getDescriptionMedium(),
        analyticsName = analyticsName,
        destinationUrl = formattedUrl,
        metaTags = metaTag,
        category = category,
        analytics = analytics,
        imageAltTag = imageAltTag,
        isLoyaltyOffer = isLoyaltyOffer,
        ribbonColorResourceId = ribbonColorResourceId,
        event = event
)
