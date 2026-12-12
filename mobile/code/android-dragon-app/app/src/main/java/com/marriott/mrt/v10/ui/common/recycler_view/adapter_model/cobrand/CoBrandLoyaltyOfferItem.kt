package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand

import android.text.Editable
import android.text.TextWatcher
import androidx.databinding.ViewDataBinding
import com.marriott.components.generic_adapter.GenericItemViewHolder
import com.marriott.components.view_extensions.setMarginBottom
import com.marriott.mrt.R
import com.marriott.mrt.databinding.UpsellListItemCobrandLoyaltyOfferTile10Binding
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.DeviceUtils.dp
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BaseDEMTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.CoBrandBaseDEMTileItem

/**
 * Card image and a headline text.
 *
 * https://marriott.invisionapp.com/d/main/#/console/18817242/430370520/inspect
 */
data class CoBrandLoyaltyOfferItem(
        override val adobeTargetKey: String,
        override val analyticsName: String?,
        override val category: String,
        override val metaTags: String,
        override val imageUrl: String,
        override val headlineText: String,
        override val bodyText: String? = null,
        override val destinationUrl: String?,
        private val analytics: BaseAnalytics?,
        override val imageAltTag: String?,
        override val isLoyaltyOffer: Boolean,
        val ribbonColorResourceId: Int, // TODO remove field once all screens use the compose view
        val memberLevel: String? = null,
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
    private val cardHeightToWidthRatio: Float = 0.30F

    override fun getLayoutId() = R.layout.upsell_list_item_cobrand_loyalty_offer_tile_10

    override fun bindVariables(binding: ViewDataBinding, holder: GenericItemViewHolder) {
        super.bindVariables(binding, holder)

        (binding as? UpsellListItemCobrandLoyaltyOfferTile10Binding)?.let {
            val calculatedTileWidth = DeviceUtils.pxWidthForDevice(
                    it.cobrandLoyaltyOfferImageView.context,
                    R.dimen.carousel_tile_item_width_seventy_eight_percent
            )
            val calculatedLoyaltyRibbonWidth = DeviceUtils.pxWidthForDevice(
                    it.cobrandLoyaltyOfferImageView.context,
                    R.dimen.carousel_tile_item_width_one_point_six_percent
            )

            it.cobrandLoyaltyOfferCardView.layoutParams.apply {
                width = calculatedTileWidth
                height = (calculatedTileWidth * cardHeightToWidthRatio).toInt()
            }
            it.cobrandLoyaltyOfferRibbonMaskView.layoutParams.apply {
                width = calculatedTileWidth
                height = (calculatedTileWidth * cardHeightToWidthRatio).toInt()
            }
            it.cobrandLoyaltyOfferRibbonImageView.layoutParams.apply {
                width = calculatedLoyaltyRibbonWidth
                height = (calculatedTileWidth * cardHeightToWidthRatio).toInt()
            }

            if (getBodyTextLength() > 0) {
                val bodyTextView = it.cobrandLoyaltyOfferBodyTextView
                it.cobrandLoyaltyOfferHeadlineTextView.apply {
                    this.setMarginBottom(4.dp())
                    this.addTextChangedListener(object : TextWatcher {
                        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                            // Not Used
                        }
                        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                            // Not Used
                        }
                        override fun afterTextChanged(s: Editable?) {
                            s?.let {
                                // if headline text uses 2 lines,
                                // only show 1 line of body text
                                if (lineCount > 1) {
                                    bodyTextView.isSingleLine = true
                                }
                            }
                        }
                    })
                }
            }
        }
    }

    val loyaltyVisibility = isLoyaltyOffer

    private fun getBodyTextLength() = bodyText?.length ?: 0

}

/**
 * Map [DEMContent] to an [CoBrandLoyaltyOfferItem]
 *
 * @param event the lambda to execute when the tile is clicked.
 */
fun DEMContent.toCoBrandLoyaltyOfferItem(
        formattedUrl: String,
        analytics: BaseAnalytics?,
        ribbonColorResourceId: Int, // TODO remove field once all screens use the compose view (and with that memberLevel instead of ribbonColorResourceId),
        memberLevel: String? = null,
        event: (url: BaseDEMTileItem) -> Unit
) = CoBrandLoyaltyOfferItem(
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
        memberLevel = memberLevel,
        event = event
)
