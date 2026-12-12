package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.base

import android.content.res.Resources
import androidx.annotation.ColorRes
import androidx.annotation.DimenRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver

/**
 * Data class which provides the data for the Tile recyclerview view.
 * @property tileItemType : Is a Enum type key which make a decision what layout should be inflated
 * @property carouselTileList : Carousel generic item list
 * @property snapScroll : snapScroll as default true which can make sure the tile item shouldn't take full width in carousel lane
 * @property actions : Click action listener on Carousel tile item
 * @property contentResolver : Convert the string resource id to string character stream
 * @property laneTitle : Header title text string
 * @property laneSubTitle : Header sub title string
 * @property laneDrawableRes : Header icon resource
 * @property includeHeader : Is by default as true which can make sure to show the header tile in ViewALl header resource file
 * @property showHeaderDivider : This flag will make decision whether to show the divider or not
 * @property isViewAllCarouselHeader :
 * * isViewAllCarouselHeader = true : carousel_header_with_content_tile_10 = Visible
 * * isViewAllCarouselHeader = false : carousel_header_with_content_tile_10 = Invisible
 * @property isContentCarouselHeader :
 * * isContentCarouselHeader = true : carousel_header_with_content_tile_10 = Visible
 * * isContentCarouselHeader = false : carousel_header_with_content_tile_10 = Invisible
 * @property nativePlacementInfo: Native Placement Info needed to display native placement UI
 */
class CarouselBaseTileListItem(
        val position: Int = 0, // This is used in EarnRedeem Page to map header item position with item position
        val tileItemType: TileItemType,
        val carouselTileList: List<GenericItem>? = listOf(),
        val snapScroll: Boolean = true,
        private val actions: CarouselBaseTileActions? = null,
        private val contentResolver: MRTContentResolver,
        // Customizes the carousel's title, which for flexible lineups can be received from Target
        private val laneTitle: String? = null,
        private val laneSubTitle: String? = null,
        @DrawableRes private val laneDrawableRes: Int = Resources.ID_NULL,
        val includeHeader: Boolean = true,
        val showHeaderDivider: Boolean = false,
        val isViewAllCarouselHeader: Boolean = true,
        val isContentCarouselHeader: Boolean = false,
        val nativePlacementInfo: NativePlacementInfo? = null,
        val isDividerVisible: Boolean = false,
) : GenericItem(
        itemPosition = position
) {

    enum class TileItemType {
        RECENTLY_VIEWED,
        NEW_PROMOTIONS_ACCOUNT,
        NEW_PROMOTIONS,
        FEATURED_OFFERS,
        EXPLORE_MORE,
        HOME_RECOMMENDED_FOR_YOU,
        PROMOTIONS_TRENDING_OFFERS,
        PROMOTIONS_WISHLIST_OFFERS,
        PROMOTIONS_RECOMMENDED_FOR_YOU,
        HOME_CATEGORY_SEARCH,
        HOME_DINE_AND_EARN,
        HOME_DESTINATION,
        HOME_NEW_PROMOTIONS,
        HOME_PRIMARY_OFFERS,
        HOME_PROMOTION,
        HOME_PROMOTION_EXPLORE,
        HOME_THINGS_TO_DO,
        BOOKING_HOTELS_NEARBY,
        BOOKING_HOTEL_DEALS,
        BOOKING_FEATURED_DESTINATIONS,
        BOOKING_RECENT_STAYS,
        BOOKING_PROMOTION_EXPLORE,
        BOOKING_LUXURY,
        BOOKING_PREMIUM,
        BOOKING_SELECT,
        BOOKING_MIDSCALE,
        BOOKING_LONGER_STAYS,
        STAY_DETAILS_SHOPPING,
        STAY_DETAILS_PROMOTIONS,
        WISHLIST_MOST_LOVED_PROPERTY,
        ACCOUNT_HUB_PROMOTION_EXPLORE,
        LAYERED_STANDARD_SQUARE_DEFAULT,
        VERTICAL_STANDARD_SQUARE_DEFAULT,
        LAYERED_STANDARD_SQUARE_BANNER,
        LAYERED_STANDARD_PORTRAIT,
        LAYERED_STANDARD_RECTANGLE,
        LAYERED_STANDARD_LANDSCAPE,
        VERTICAL_SMALL_CARD,
        HORIZONTAL_STANDARD_CARD,
    }

    var categoryTitleText: String = ""
    var categorySubTitleText: String = ""
    var categoryDrawableRes: Int = Resources.ID_NULL
    var viewAllVisibility: Boolean = actions != null

    @DimenRes
    var tileItemWidthPercent: Int = 0

    init {
        populateAdditionalData()
    }

    /**
     * Returns a different layout based on the tile type. Each of these layouts only differ
     * in the height of the Recycler Items. Each are based on a percentage of the width of the screen.
     *
     * Ones that say 60% have a height that is equal to 60% of the width of the device.
     *
     * DO NOT CREATE NEW LAYOUT PERCENTAGES WITHOUT COMMUNICATION WITH THE PLATFORM TEAM. INSTEAD
     * YOU SHOULD USE ONE OF THE EXISTING LAYOUTS UNLESS YOU HAVE BEEN CLEARED TO CREATE A NEW ONE.
     */
    override fun getLayoutId() = when (tileItemType) {
        TileItemType.BOOKING_RECENT_STAYS,
        TileItemType.HORIZONTAL_STANDARD_CARD,
        TileItemType.RECENTLY_VIEWED -> {
            R.layout.platform_list_item_carousel_tile_30_percent_10
        }

        TileItemType.PROMOTIONS_WISHLIST_OFFERS -> {
            R.layout.platform_list_item_carousel_tile_50_percent_10
        }

        TileItemType.PROMOTIONS_RECOMMENDED_FOR_YOU -> {
            R.layout.platform_list_item_carousel_tile_30_percent_10
        }

        TileItemType.BOOKING_SELECT -> {
            R.layout.platform_list_item_carousel_tile_40_percent_10
        }

        TileItemType.BOOKING_PREMIUM,
        TileItemType.BOOKING_LONGER_STAYS,
        TileItemType.EXPLORE_MORE,
        TileItemType.HOME_DINE_AND_EARN,
        TileItemType.HOME_PROMOTION_EXPLORE,
        TileItemType.BOOKING_PROMOTION_EXPLORE,
        TileItemType.ACCOUNT_HUB_PROMOTION_EXPLORE,
        TileItemType.STAY_DETAILS_SHOPPING,
        TileItemType.LAYERED_STANDARD_LANDSCAPE,
        TileItemType.STAY_DETAILS_PROMOTIONS -> {
            R.layout.platform_list_item_carousel_tile_50_percent_10
        }

        TileItemType.HOME_THINGS_TO_DO,
        TileItemType.HOME_RECOMMENDED_FOR_YOU,
        TileItemType.PROMOTIONS_TRENDING_OFFERS,
        TileItemType.NEW_PROMOTIONS,
        TileItemType.NEW_PROMOTIONS_ACCOUNT,
        TileItemType.BOOKING_LUXURY,
        TileItemType.WISHLIST_MOST_LOVED_PROPERTY,
        TileItemType.LAYERED_STANDARD_RECTANGLE,
        TileItemType.BOOKING_HOTELS_NEARBY,
        TileItemType.VERTICAL_SMALL_CARD -> {
            R.layout.platform_list_item_carousel_tile_70_percent_10
        }

        TileItemType.BOOKING_MIDSCALE -> {
            R.layout.platform_list_item_carousel_tile_75_percent_10
        }

        TileItemType.FEATURED_OFFERS,
        TileItemType.BOOKING_HOTEL_DEALS,
        TileItemType.BOOKING_FEATURED_DESTINATIONS,
        TileItemType.HOME_DESTINATION,
        TileItemType.HOME_PRIMARY_OFFERS,
        TileItemType.LAYERED_STANDARD_PORTRAIT,
        TileItemType.HOME_NEW_PROMOTIONS -> {
            R.layout.platform_list_item_carousel_tile_80_percent_10
        }

        TileItemType.VERTICAL_STANDARD_SQUARE_DEFAULT,
        TileItemType.LAYERED_STANDARD_SQUARE_DEFAULT,
        TileItemType.HOME_PROMOTION -> {
            R.layout.platform_list_item_carousel_tile_90_percent_10
        }

        TileItemType.LAYERED_STANDARD_SQUARE_BANNER -> {
            R.layout.platform_list_item_carousel_tile_95_percent_10
        }

        TileItemType.HOME_CATEGORY_SEARCH -> {
            R.layout.list_item_carousel_tile_dynamic_10
        }

        else -> {
            R.layout.platform_list_item_carousel_tile_60_percent_10
        }
    }

    fun getCarouselConstraintRatio() = when (tileItemType) {
        TileItemType.BOOKING_RECENT_STAYS,
        TileItemType.PROMOTIONS_RECOMMENDED_FOR_YOU,
        TileItemType.HORIZONTAL_STANDARD_CARD,
        TileItemType.RECENTLY_VIEWED -> 1/.3f

        TileItemType.BOOKING_SELECT -> 1/.4f

        TileItemType.PROMOTIONS_WISHLIST_OFFERS,
        TileItemType.BOOKING_PREMIUM,
        TileItemType.BOOKING_LONGER_STAYS,
        TileItemType.EXPLORE_MORE,
        TileItemType.HOME_DINE_AND_EARN,
        TileItemType.HOME_PROMOTION_EXPLORE,
        TileItemType.BOOKING_PROMOTION_EXPLORE,
        TileItemType.ACCOUNT_HUB_PROMOTION_EXPLORE,
        TileItemType.STAY_DETAILS_SHOPPING,
        TileItemType.STAY_DETAILS_PROMOTIONS,
        TileItemType.LAYERED_STANDARD_LANDSCAPE -> 1/.5f

        TileItemType.HOME_THINGS_TO_DO,
        TileItemType.HOME_RECOMMENDED_FOR_YOU,
        TileItemType.PROMOTIONS_TRENDING_OFFERS,
        TileItemType.NEW_PROMOTIONS,
        TileItemType.NEW_PROMOTIONS_ACCOUNT,
        TileItemType.BOOKING_LUXURY,
        TileItemType.WISHLIST_MOST_LOVED_PROPERTY,
        TileItemType.BOOKING_HOTELS_NEARBY,
        TileItemType.LAYERED_STANDARD_RECTANGLE,
        TileItemType.VERTICAL_SMALL_CARD -> 1/.7f

        TileItemType.BOOKING_MIDSCALE -> 1/.75f

        TileItemType.FEATURED_OFFERS,
        TileItemType.BOOKING_HOTEL_DEALS,
        TileItemType.BOOKING_FEATURED_DESTINATIONS,
        TileItemType.HOME_DESTINATION,
        TileItemType.HOME_PRIMARY_OFFERS,
        TileItemType.HOME_NEW_PROMOTIONS,
        TileItemType.LAYERED_STANDARD_SQUARE_DEFAULT,
        TileItemType.LAYERED_STANDARD_PORTRAIT -> 1/.8f

        TileItemType.VERTICAL_STANDARD_SQUARE_DEFAULT,
        TileItemType.LAYERED_STANDARD_SQUARE_BANNER,
        TileItemType.HOME_PROMOTION -> 1/.9f

        TileItemType.HOME_CATEGORY_SEARCH -> null
    }

    override fun getItemActionCallback() = actions

    override fun hashCode(): Int {
        return tileItemType.hashCode() + (carouselTileList?.size ?: 0) + carouselTileList.hashCode()
    }

    override fun getItemId(): Int = super.getItemId() + tileItemType.ordinal

    private fun populateAdditionalData() {
        when (tileItemType) {
            TileItemType.BOOKING_RECENT_STAYS -> {
                categoryTitleText = laneTitle
                        ?: contentResolver.getString(R.string.RECENT_STAYS_LABEL)
                categorySubTitleText = laneSubTitle.orEmpty()
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_eighty_three_percent
            }

            TileItemType.RECENTLY_VIEWED -> {
                categoryTitleText = laneTitle
                        ?: contentResolver.getString(R.string.RECENTLY_VIEWED_HEADER)
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_eighty_three_percent
                viewAllVisibility = false
            }

            TileItemType.PROMOTIONS_WISHLIST_OFFERS -> {
                categoryTitleText = laneTitle
                        ?: contentResolver.getString(R.string.WISHLIST_OFFERS_TITLE)
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_fifty_percent
                viewAllVisibility = false
            }

            TileItemType.PROMOTIONS_RECOMMENDED_FOR_YOU -> {
                categoryTitleText = laneTitle
                        ?: contentResolver.getString(R.string.RECOMMENDED_FOR_YOU)
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_eighty_three_percent
                viewAllVisibility = false
            }

            TileItemType.EXPLORE_MORE -> {
                categoryTitleText = laneTitle
                        ?: contentResolver.getString(R.string.EXPLORE_MORE)
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_eighty_three_percent
                viewAllVisibility = false
            }

            TileItemType.HOME_RECOMMENDED_FOR_YOU -> {
                categoryTitleText = laneTitle
                        ?: contentResolver.getString(R.string.RECOMMENDED_FOR_YOU)
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_eighty_three_percent
            }

            TileItemType.PROMOTIONS_TRENDING_OFFERS -> {
                categoryTitleText = laneTitle
                        ?: contentResolver.getString(R.string.TRENDING_OFFERS_TITLE)
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_eighty_three_percent
            }

            TileItemType.HOME_DINE_AND_EARN -> {
                categoryTitleText = laneTitle
                        ?: contentResolver.getString(R.string.DINING_LABEL)
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_eighty_three_percent
            }

            TileItemType.HOME_PROMOTION_EXPLORE -> { // Explore More With Marriott
                categoryTitleText = laneTitle
                        ?: contentResolver.getString(R.string.PROMOTION_EXPLORE)
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_eighty_three_percent
            }

            TileItemType.HOME_CATEGORY_SEARCH -> {
                categoryTitleText = laneTitle
                        ?: contentResolver.getString(R.string.CATEGORY_SEARCH_LANE_TITLE)
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_twenty_percent
            }

            TileItemType.STAY_DETAILS_SHOPPING,
            TileItemType.STAY_DETAILS_PROMOTIONS -> {
                categoryTitleText = laneTitle
                        ?: contentResolver.getString(R.string.PROMOTIONS)
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_eighty_three_percent
            }

            TileItemType.BOOKING_PROMOTION_EXPLORE -> {
                categoryTitleText = laneTitle
                        ?: contentResolver.getString(R.string.PROMOTION_EXPERIENCE_LABEL)
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_eighty_three_percent
            }

            TileItemType.HOME_THINGS_TO_DO -> { // Things To Do
                categoryTitleText = laneTitle
                        ?: contentResolver.getString(R.string.THINGS_TO_DO)
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_eighty_three_percent
            }

            TileItemType.NEW_PROMOTIONS -> {
                categoryTitleText = laneTitle
                        ?: contentResolver.getString(R.string.NEW_PROMOTIONS)
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_eighty_three_percent
                viewAllVisibility = false
            }

            TileItemType.NEW_PROMOTIONS_ACCOUNT -> {
                categoryTitleText = laneTitle
                        ?: contentResolver.getString(R.string.NEW_PROMOTIONS)
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_eighty_three_percent
                viewAllVisibility = true
            }

            TileItemType.BOOKING_HOTEL_DEALS -> {
                categoryTitleText = laneTitle
                        ?: contentResolver.getString(R.string.HOTEL_DEALS_LABEL)
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_eighty_three_percent
            }

            TileItemType.HOME_NEW_PROMOTIONS -> {
                categoryTitleText = laneTitle
                        ?: contentResolver.getString(R.string.PROMOTIONS)
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_eighty_three_percent
            }

            TileItemType.BOOKING_LUXURY -> {
                categoryTitleText = laneTitle
                        ?: contentResolver.getString(R.string.BRANDS_LUXURY_LABEL)
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_eighty_percent
            }

            TileItemType.BOOKING_MIDSCALE -> {
                categoryTitleText = laneTitle
                        ?: contentResolver.getString(R.string.BRANDS_MIDSCALE_LABEL)
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_eighty_three_percent
            }

            TileItemType.BOOKING_PREMIUM -> {
                categoryTitleText = laneTitle
                        ?: contentResolver.getString(R.string.BRANDS_PREMIUM_LABEL)
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_fifty_percent
            }

            TileItemType.BOOKING_SELECT -> {
                categoryTitleText = laneTitle
                        ?: contentResolver.getString(R.string.BRANDS_SELECT_LABEL)
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_fortyfive_percent
            }

            TileItemType.BOOKING_LONGER_STAYS -> {
                categoryTitleText = laneTitle
                        ?: contentResolver.getString(R.string.BRANDS_LONGER_STAYS_LABEL)
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_fifty_percent
            }

            TileItemType.FEATURED_OFFERS -> {
                categoryTitleText = laneTitle
                        ?: contentResolver.getString(R.string.FEATURED_OFFERS)
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_eighty_percent
                viewAllVisibility = false
            }

            TileItemType.HOME_PROMOTION -> { // Featured Offers
                categoryTitleText = laneTitle
                        ?: contentResolver.getString(R.string.FEATURED_OFFERS)
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_eighty_three_percent
            }

            TileItemType.BOOKING_HOTELS_NEARBY,
            TileItemType.VERTICAL_SMALL_CARD -> {
                categoryTitleText = laneTitle
                        ?: contentResolver.getString(R.string.HOTELS_NEARBY_LABEL)
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_forty_percent
            }

            TileItemType.WISHLIST_MOST_LOVED_PROPERTY -> {
                categoryTitleText = laneTitle
                        ?: contentResolver.getString(R.string.MOST_LOVED_PROPERTIES_HEADER)
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_forty_percent
            }

            TileItemType.BOOKING_FEATURED_DESTINATIONS -> {
                categoryTitleText = laneTitle
                        ?: contentResolver.getString(R.string.FEATURED_DESTINATIONS_LABEL)
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_forty_percent
            }

            TileItemType.HOME_DESTINATION -> { // Destination To Explore
                categoryTitleText = laneTitle
                        ?: contentResolver.getString(R.string.DESTINATIONS_LABEL)
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_fortyfive_percent
            }

            TileItemType.HOME_PRIMARY_OFFERS -> {
                categoryTitleText = laneTitle
                        ?: contentResolver.getString(R.string.RECOMMENDED_FOR_YOU)
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_eighty_percent
            }

            TileItemType.LAYERED_STANDARD_SQUARE_DEFAULT -> {
                categoryTitleText = laneTitle.orEmpty()
                categorySubTitleText = laneSubTitle.orEmpty()
                categoryDrawableRes = laneDrawableRes
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_eighty_three_percent
            }

            TileItemType.LAYERED_STANDARD_SQUARE_BANNER -> {
                categoryTitleText = laneTitle.orEmpty()
                categorySubTitleText = laneSubTitle.orEmpty()
                categoryDrawableRes = laneDrawableRes
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_eighty_three_percent
            }

            TileItemType.VERTICAL_STANDARD_SQUARE_DEFAULT -> {
                categoryTitleText = laneTitle.getOrDefault()
                categorySubTitleText = laneSubTitle.orEmpty()
                categoryDrawableRes = laneDrawableRes
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_eighty_three_percent
            }

            TileItemType.LAYERED_STANDARD_PORTRAIT -> {
                categoryTitleText = laneTitle.orEmpty()
                categorySubTitleText = laneSubTitle.orEmpty()
                categoryDrawableRes = laneDrawableRes
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_forty_percent
            }

            TileItemType.LAYERED_STANDARD_RECTANGLE -> {
                categoryTitleText = laneTitle.orEmpty()
                categorySubTitleText = laneSubTitle.orEmpty()
                categoryDrawableRes = laneDrawableRes
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_eighty_three_percent
            }

            TileItemType.LAYERED_STANDARD_LANDSCAPE -> {
                categoryTitleText = laneTitle.orEmpty()
                categorySubTitleText = laneSubTitle.orEmpty()
                categoryDrawableRes = laneDrawableRes
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_eighty_three_percent
            }

            TileItemType.HORIZONTAL_STANDARD_CARD -> {
                categoryTitleText = laneTitle.orEmpty()
                tileItemWidthPercent = R.dimen.carousel_tile_item_width_eighty_three_percent
            }

            else -> {}
        }
    }
}

interface CarouselBaseTileActions : GenericItemActionCallback {
    fun onViewAllClicked(tileItemType: CarouselBaseTileListItem.TileItemType)
    fun onInlineMessageActionItemClicked(item: CarouselBaseTileListItem) {
    }
}

/**
 * This class holds the information required to show native placement
 *  @property isNativePlacementHeader:
 *  * isNativePlacementHeader = true : carousel_message_inline_tile_10 = Visible
 *  * isNativePlacementHeader = false : carousel_message_inline_tile_10 = Invisible
 *  @property nativePlacementBackgroundColorRes: Color Resource Id for native placement background
 *  @property nativePlacementIconTintRes: Color Resource Id for native placement Icon Tint
 *  @property destinationUrlKey = null, artifactory url key to navigate to on CTA from inline message
 *  @property nativePlacementIconRes: Drawable Resource for native placement Icon
 *  @property nativePlacementSubtitleRes: String Resource for native placement SubTitle
 *  @property nativePlacementBodyRes: String Resource for native placement Body
 *  @property nativePlacementButtonTextRes: String Resource for native placement action button text
 */
data class NativePlacementInfo(
        val isNativePlacementHeader: Boolean = false,
        @ColorRes val nativePlacementBackgroundColorRes: Int = Resources.ID_NULL,
        val nativePlacementAlpha: Int = 0,
        @ColorRes val nativePlacementIconTintRes: Int = Resources.ID_NULL,
        val destinationUrlKey: String? = null,
        @DrawableRes val nativePlacementIconRes: Int = Resources.ID_NULL,
        @StringRes val nativePlacementSubtitleRes: Int = Resources.ID_NULL,
        @StringRes val nativePlacementBodyRes: Int = Resources.ID_NULL,
        @StringRes val nativePlacementButtonTextRes: Int = Resources.ID_NULL
)
