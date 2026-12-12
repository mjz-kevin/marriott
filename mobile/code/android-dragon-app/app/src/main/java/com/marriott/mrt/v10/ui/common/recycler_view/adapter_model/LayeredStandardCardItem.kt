package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model

import android.content.res.Resources
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.databinding.ViewDataBinding
import com.marriott.mrt.R
import com.marriott.mrt.databinding.ListItemLayeredStandardTile10Binding
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemStaysHeroItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.base.CarouselBaseTileListItem

/**
 * The Layered Standard Card is a single, contained unit that provides tap target by utilizing imagery, header and optional text overlay.
 * A gradient should always be used over the image to ensure type accessibility. Optional buttons can enable additional actions, if needed.
 * There are four types of cards based on the different width and height
 *
 * Below are the different variant:
 * * Square
 * * Rectangle
 * * Landscape
 * * Portrait
 *
 * [Standard Layered Card - Figma Link](https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?m=auto&node-id=26010-17810&t=ZdiuXqkcR7M9NHlm-1)
 */
data class LayeredStandardCardItem(
        override val adobeTargetKey: String? = null,
        override val headlineText: String? = null,
        override val bodyText: String? = null,
        override val imageUrl: String? = null,
        override val category: String? = null,
        override val metaTags: String? = null,
        override val offerTag: String? = null,
        override val destinationUrl: String? = null,
        override val analyticsName: String? = null,
        override val baseUrl: String? = null,
        override val itemIndex: Int = 0,
        override val totalCards: Int = 0,
        override val isBrowserAuthRequired: Boolean = false,
        @DrawableRes val imageResId: Int = Resources.ID_NULL,
        @DrawableRes val hotelLogoImageRes: Int = Resources.ID_NULL,
        @StringRes val overLineText: Int = Resources.ID_NULL,
        @StringRes val bannerTextResId: Int = Resources.ID_NULL,
        val bannerText: String? = null,
        @DrawableRes val bannerBgResId: Int = Resources.ID_NULL,
        @StringRes val outlineButtonTextResId: Int = Resources.ID_NULL,
        val outlineButtonClickHandler: (LayeredStandardCardItem) -> Unit = { },
        @StringRes val fillButtonTextResId: Int = Resources.ID_NULL,
        val fillButtonClickHandler: (LayeredStandardCardItem) -> Unit = { },
        val bannerClickHandler: (LayeredStandardCardItem) -> Unit = { },
        val tileItemType: CarouselBaseTileListItem.TileItemType = CarouselBaseTileListItem.TileItemType.LAYERED_STANDARD_SQUARE_DEFAULT,
        private val analytics: BaseAnalytics? = null,
        val event: (url: BaseDEMTileItem) -> Unit,
) : BaseDEMTileItem(
        analyticsName = analyticsName,
        category = category,
        metaTags = metaTags,
        baseAdobeTargetKey = adobeTargetKey,
        baseItemIndex = itemIndex,
        baseAnalytics = analytics,
        action = event,
        isBrowserAuthRequired = isBrowserAuthRequired
),
    LayeredStandardCardItemActions {
    companion object {
        private const val NEW_PROMOTION_TAG = "newPromotion"
        private const val MEMBER_EXCLUSIVE_TAG = "memberExclusive"
        private const val LIMITED_TIME_OFFER_TAG = "limitedTimeOffer"
        private const val MAX_LINES_1 = 1
        private const val MAX_LINES_2 = 2
        private const val MAX_LINES_3 = 3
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

    override fun getLayoutId() = R.layout.list_item_layered_standard_tile_10

    override fun getItemActionCallback() = this

    override fun onPrimaryButtonClicked(item: LayeredStandardCardItem) {
        fillButtonClickHandler(item)
    }

    override fun onSecondaryButtonClicked(item: LayeredStandardCardItem) {
        outlineButtonClickHandler(item)
    }

    override fun onBannerClicked(item: LayeredStandardCardItem) {
        bannerClickHandler(item)
    }

    override fun bindVariables(binding: ViewDataBinding) {
        super.bindVariables(binding)
        (binding as? ListItemLayeredStandardTile10Binding)?.let {
            setTitleTextStyle(it)
            setTitleTextMaximumLines(it)
            setSubTitleTextMaximumLines(it)
        }
    }

    /**
     * Maps the [offerTag] to the corresponding icon resource id
     */
    fun getOfferTagIcon() = offerTag?.let {
        offerTags[it]?.icon
    } ?: Resources.ID_NULL

    /**
     * Maps the [offerTag] to the corresponding text resource id
     */
    fun getOfferTagText() = offerTag?.let {
        offerTags[it]?.text
    } ?: Resources.ID_NULL

    private fun setTitleTextStyle(binding: ListItemLayeredStandardTile10Binding) {
        binding.layeredStandardTileItemTitleTextView.apply {
            val textStyle = when (tileItemType) {
                CarouselBaseTileListItem.TileItemType.LAYERED_STANDARD_PORTRAIT -> {
                    R.style.Text_SubTitle_Large_Inverse
                }

                else -> {
                    R.style.Text_SubTitle_XLarge_Inverse
                }
            }
            setTextAppearance(textStyle)
            includeFontPadding = false
        }
    }

    private fun setTitleTextMaximumLines(binding: ListItemLayeredStandardTile10Binding) {
        binding.layeredStandardTileItemTitleTextView.apply {
            maxLines = when (tileItemType) {
                CarouselBaseTileListItem.TileItemType.LAYERED_STANDARD_SQUARE_DEFAULT,
                CarouselBaseTileListItem.TileItemType.LAYERED_STANDARD_PORTRAIT,
                CarouselBaseTileListItem.TileItemType.LAYERED_STANDARD_SQUARE_BANNER -> {
                    MAX_LINES_3
                }

                else -> {
                    MAX_LINES_2
                }
            }
        }
    }

    private fun setSubTitleTextMaximumLines(binding: ListItemLayeredStandardTile10Binding) {
        binding.layeredStandardTileItemSubtitleTextView.apply {
            maxLines = when (tileItemType) {
                CarouselBaseTileListItem.TileItemType.LAYERED_STANDARD_SQUARE_DEFAULT,
                CarouselBaseTileListItem.TileItemType.LAYERED_STANDARD_SQUARE_BANNER,
                CarouselBaseTileListItem.TileItemType.LAYERED_STANDARD_RECTANGLE -> {
                    MAX_LINES_2
                }

                CarouselBaseTileListItem.TileItemType.LAYERED_STANDARD_LANDSCAPE -> {
                    MAX_LINES_3
                }

                else -> {
                    MAX_LINES_1
                }
            }
        }
    }
}

fun List<DEMContent>.toLayeredStandardCardItems(
        hotelLogoImageRes: Int = Resources.ID_NULL,
        overLineText: Int = Resources.ID_NULL,
        bannerText: Int = Resources.ID_NULL,
        outlineButtonText: Int = Resources.ID_NULL,
        fillButtonText: Int = Resources.ID_NULL,
        tileItemType: CarouselBaseTileListItem.TileItemType,
        analytics: BaseAnalytics?,
        event: (url: BaseDEMTileItem) -> Unit
) = mapIndexed { index, demContent ->
    demContent.toLayeredStandardCardItem(
            itemIndex = index + 1,
            totalCards = size,
            hotelLogoImageRes = hotelLogoImageRes,
            overLineText = overLineText,
            bannerText = bannerText,
            outlineButtonTextResId = outlineButtonText,
            fillButtonTextResId = fillButtonText,
            tileItemType = tileItemType,
            analytics = analytics,
            event = event
    )
}

@Suppress("LongParameterList")
private fun DEMContent.toLayeredStandardCardItem(
        itemIndex: Int,
        totalCards: Int,
        hotelLogoImageRes: Int,
        overLineText: Int,
        bannerText: Int,
        outlineButtonTextResId: Int,
        fillButtonTextResId: Int,
        tileItemType: CarouselBaseTileListItem.TileItemType,
        analytics: BaseAnalytics?,
        event: (url: BaseDEMTileItem) -> Unit
) = LayeredStandardCardItem(
        adobeTargetKey = adobeTargetKey,
        headlineText = headLineText,
        bodyText = bodyText,
        imageUrl = imageUrl,
        category = category,
        metaTags = metaTag,
        offerTag = offerTag,
        destinationUrl = destinationUrl,
        analyticsName = analyticsName,
        baseUrl = baseUrl,
        itemIndex = itemIndex,
        totalCards = totalCards,
        isBrowserAuthRequired = isBrowserAuthRequired,
        hotelLogoImageRes = hotelLogoImageRes,
        overLineText = overLineText,
        bannerTextResId = bannerText,
        outlineButtonTextResId = outlineButtonTextResId,
        fillButtonTextResId = fillButtonTextResId,
        tileItemType = tileItemType,
        event = event,
        analytics = analytics
)

fun EarnRedeemStaysHeroItem.toLayeredStandardCardItem(
        tileItemType: CarouselBaseTileListItem.TileItemType,
        imageUrl: String? = null,
        imageResId: Int?,
        headlineText: String? = null,
        bodyText: String? = null,
        fillBtnTextResId: Int = Resources.ID_NULL,
        fillButtonClickHandler: (LayeredStandardCardItem) -> Unit = { },
        outlineButtonTextResId: Int = Resources.ID_NULL,
        outlineButtonClickHandler: (LayeredStandardCardItem) -> Unit = { },
        bannerText: String? = null,
        bannerBgResId: Int = Resources.ID_NULL,
        bannerClickHandler: (LayeredStandardCardItem) -> Unit = { },
        analytics: BaseAnalytics?,
        event: (item: BaseDEMTileItem) -> Unit
) = LayeredStandardCardItem(
        headlineText = headlineText,
        bodyText = bodyText,
        fillButtonTextResId = fillBtnTextResId,
        fillButtonClickHandler = fillButtonClickHandler,
        outlineButtonTextResId = outlineButtonTextResId,
        outlineButtonClickHandler = outlineButtonClickHandler,
        bannerClickHandler = bannerClickHandler,
        destinationUrl = destinationURL,
        bannerText = bannerText,
        bannerBgResId = bannerBgResId,
        imageUrl = imageUrl,
        imageResId = imageResId ?: Resources.ID_NULL,
        tileItemType = tileItemType,
        analytics = analytics,
        event = event
)

interface LayeredStandardCardItemActions : DEMTileAction {
    fun onPrimaryButtonClicked(item: LayeredStandardCardItem)
    fun onSecondaryButtonClicked(item: LayeredStandardCardItem)
    fun onBannerClicked(item: LayeredStandardCardItem)
}
