package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.databinding.ViewDataBinding
import com.marriott.components.generic_adapter.GenericItemViewHolder
import com.marriott.mrt.R
import com.marriott.mrt.databinding.ListItemTwoTextImageCardviewTile10Binding
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent

/**
 * A ConstraintLayout, responsive version of [LayeredStandardLandscapeCardItem]
 * A DEM CardView with a title, subtitle on top of the image background
 * Set [isCompact] to true for a smaller [headlineText]
 *
 * Model class which contains the data for Recommended For You, Dine and Earn, Get There
 *
 * https://marriott.invisionapp.com/share/N8UN2ZZBW9Q#/screens/395094620
 * type = landscape
 */
data class StandardCardItem(
        override val adobeTargetKey: String,
        override val headlineText: String,
        override val bodyText: String?,
        override val imageUrl: String?,
        override val destinationUrl: String?,
        override val analyticsName: String?,
        override val itemIndex: Int,
        override val totalCards: Int,
        override val tileDescription: String,
        private val isCompact: Boolean,
        override val metaTags: String,
        override val category: String,
        override val offerTag: String?,
        override val isBrowserAuthRequired: Boolean,
        val maxTitleLines: Int = Integer.MAX_VALUE,
        private val analytics: BaseAnalytics?,
        private val event: (url: BaseDEMTileItem) -> Unit
) : BaseDEMTileItem(
        analyticsName = analyticsName,
        category = category,
        metaTags = metaTags,
        baseAdobeTargetKey = adobeTargetKey,
        baseItemIndex = itemIndex,
        baseAnalytics = analytics,
        action = event
) {

    companion object {
        private const val NEW_PROMOTION_TAG = "newPromotion"
        private const val MEMBER_EXCLUSIVE_TAG = "memberExclusive"
        private const val LIMITED_TIME_OFFER_TAG = "limitedTimeOffer"
        private val offerTags = mapOf(
                NEW_PROMOTION_TAG to OfferTag(
                        R.string.NEW_PROMOTION_LABEL, R.drawable.ic_trophy_10
                ),
                MEMBER_EXCLUSIVE_TAG to OfferTag(
                        R.string.MEMBER_EXCLUSIVE_LABEL, R.drawable.ic_lock_10
                ),
                LIMITED_TIME_OFFER_TAG to OfferTag(
                        R.string.LIMITED_TIME_OFFER_LABEL, R.drawable.ic_alarm_10
                )
        )
    }

    override fun getLayoutId() = R.layout.list_item_two_text_image_cardview_tile_10

    override fun bindVariables(binding: ViewDataBinding, holder: GenericItemViewHolder) {
        super.bindVariables(binding, holder)

        (binding as? ListItemTwoTextImageCardviewTile10Binding)?.let {
            it.standardCardViewInclude.listItemTwoTextImageCardviewTitleTextview.apply {
                val textStyle = if (isCompact) {
                    R.style.Text_SubTitle_Large_Inverse
                } else {
                    R.style.Text_SubTitle_XLarge_Inverse
                }
                setTextAppearance(textStyle)
                includeFontPadding = false
            }
        }
    }

    /**
     * Maps the [offerTag] to the corresponding icon resource id
     */
    fun getOfferTagIcon() = offerTag?.let {
        offerTags[it]?.icon
    } ?: 0

    /**
     * Maps the [offerTag] to the corresponding text resource id
     */
    fun getOfferTagText() = offerTag?.let {
        offerTags[it]?.text
    } ?: 0
}

/**
 * Maps a list of [DEMContent] to [StandardCardItem]s
 *
 * @param event the lambda to execute when each tile is clicked.
 */
fun List<DEMContent>.toStandardCardItems(
        maxTitleLines: Int = Integer.MAX_VALUE,
        isCompact: Boolean = false,
        analytics: BaseAnalytics,
        event: (url: BaseDEMTileItem) -> Unit,
) = mapIndexed { index, demContent ->
    demContent.toStandardCardItem(
            maxTitleLines = maxTitleLines,
            isCompact = isCompact,
            itemIndex = index + 1,
            totalCards = size,
            analytics = analytics,
            event = event
    )
}

/**
 * Map [DEMContent] to an [StandardCardItem]
 *
 * @param event the lambda to execute when the tile is clicked.
 * @param [isCompact] true for a smaller headlineText, true = Large, false = XLarge
 */
fun DEMContent.toStandardCardItem(
        maxTitleLines: Int = Integer.MAX_VALUE,
        isCompact: Boolean = false,
        itemIndex: Int,
        totalCards: Int,
        analytics: BaseAnalytics,
        event: (url: BaseDEMTileItem) -> Unit
) = StandardCardItem(
        adobeTargetKey = adobeTargetKey,
        headlineText = headLineText,
        bodyText = bodyText,
        itemIndex = itemIndex,
        totalCards = totalCards,
        tileDescription = listOf(offerTag.orEmpty(), headLineText, bodyText).joinToString(),
        imageUrl = imageUrl,
        destinationUrl = destinationUrl,
        offerTag = offerTag,
        analyticsName = analyticsName,
        isCompact = isCompact,
        maxTitleLines = maxTitleLines,
        metaTags = metaTag,
        category = category,
        analytics = analytics,
        event = event,
        isBrowserAuthRequired = isBrowserAuthRequired
)

/**
 * Data class representing an offer tag overlay label.
 */
data class OfferTag(@StringRes val text: Int, @DrawableRes val icon: Int)
