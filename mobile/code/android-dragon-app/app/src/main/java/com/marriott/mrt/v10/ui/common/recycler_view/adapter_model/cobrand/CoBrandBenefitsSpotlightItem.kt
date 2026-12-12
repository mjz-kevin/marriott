package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand

import android.view.View
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.NO_POSITION
import com.marriott.components.generic_adapter.GenericItemViewHolder
import com.marriott.components.view_extensions.setInlineIconAtTextEnd
import com.marriott.components.view_extensions.setTileItems
import com.marriott.components.view_extensions.setViewRole
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.removeWhitespace
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.databinding.UpsellListItemCobrandSpotlightTile10Binding
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.networking.dem.response.BulletItems
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BaseDEMTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.CoBrandBaseDEMTileItem

/**
 * Cobrand benefits spotlight expandable view
 * Figma: https://www.figma.com/design/txdPB7UZfsE3qn9335xQT1/Cobrand-Benefits-Specs?node-id=75-11030&node-type=instance&m=dev
 */

data class CoBrandBenefitsSpotlightItem(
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
        override val callToActionText: String? = null,
        override val sectionHeaderText: String? = null,
        override val sectionFooterText: String? = null,
        override val bullets: List<BulletItems>? = null,
        val termsAndConditionsText: String? = null,
        val ribbonColorResourceId: Int,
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

    companion object {
        private const val MAX_NUMBER_OF_BULLET_ITEMS = 6
        private const val HOME_SCROLL_POSITION = 0
    }

    /**
     * The icons are stored in the app rather then grabbing them from a url so we need to look them up by name.
     * iOS and DEM made the decision to go this route and did not want to support multi able solutions.
     */
    private val iconMap by lazy {
        mapOf(
                "48-hourguarantee" to R.drawable.ic_48_hour_guarantee_10,
                "allsuiteroom" to R.drawable.ic_all_suite_room_10,
                "ambassadorleft" to R.drawable.ic_ambassador_left_10,
                "ambassador" to R.drawable.ic_ambassador_10,
                "betmgm" to R.drawable.ic_betmgm_10,
                "bookdirectshield" to R.drawable.ic_book_direct_shield_10,
                "buypoints" to R.drawable.ic_buy_gift_points_10,
                "cashandpoints" to R.drawable.ic_confetti_ambassador_cash_point_10,
                "charitydonation" to R.drawable.ic_charity_donation_10,
                "donatepoints" to R.drawable.ic_donate_points_10,
                "eliteloungeguarantee" to R.drawable.ic_elite_lounge_guarantee_10,
                "elitenightcredit" to R.drawable.ic_elite_night_credit_10,
                "elitereservationguarantee" to R.drawable.ic_elite_reservation_guarantee_10,
                "eliteroomupgrade" to R.drawable.ic_elite_room_upgrade_10,
                "elitestatus" to R.drawable.ic_elite_status_10,
                "extrafreenights" to R.drawable.ic_extra_free_nights_10,
                "freenightaward" to R.drawable.ic_free_night_award_10,
                "giftpoints" to R.drawable.ic_gift_points_10,
                "giftshopdiscount" to R.drawable.ic_gift_shop_discount_10,
                "instantredemption" to R.drawable.ic_instant_redemption_10,
                "lifetime" to R.drawable.ic_lifetime_10,
                "loungeaccess" to R.drawable.ic_lounge_access_10,
                "memberrates" to R.drawable.ic_member_rates_10,
                "mobilecheckin" to R.drawable.ic_mobile_check_in_10,
                "morepointsonstays" to R.drawable.ic_more_points_on_stays_10,
                "nextlevel1day" to R.drawable.ic_next_level_1_10,
                "nextlevel2day" to R.drawable.ic_next_level_2_10,
                "nextlevel3day" to R.drawable.ic_next_level_3_10,
                "nextlevel4day" to R.drawable.ic_next_level_4_10,
                "nextlevel5day" to R.drawable.ic_next_level_5_10,
                "nextlevel6day" to R.drawable.ic_next_level_6_10,
                "nextlevel7day" to R.drawable.ic_next_level_7_10,
                "nextlevelgeneral" to R.drawable.ic_next_level_generic_10,
                "nightlyupgradeaward" to R.drawable.ic_nightly_upgrade_award_10,
                "pointsavers" to R.drawable.ic_pointsavers_10,
                "prioritylatecheckout" to R.drawable.ic_priority_late_checkout_10,
                "promotion" to R.drawable.ic_promotion_10,
                "renew" to R.drawable.ic_renew_icon,
                "residenceclubmember" to R.drawable.ic_my_accounts_residences_club_member_10,
                "roomtypeguarantee" to R.drawable.ic_room_type_guarantee_10,
                "status" to R.drawable.ic_status_10,
                "transferpoints" to R.drawable.ic_cobrand_transfer_points_10,
                "ultimatereservationguarantee" to R.drawable.ic_ultimate_reservation_guarantee_10,
                "vip" to R.drawable.ic_vip_10,
                "welcomegiftguarantee" to R.drawable.ic_welcome_gift_guarantee_10,
                "your24" to R.drawable.ic_your_24_10,
                "1x" to R.drawable.ic_cobrand_spotlight_1x_10,
                "2x" to R.drawable.ic_cobrand_spotlight_2x_10,
                "3x" to R.drawable.ic_cobrand_spotlight_3x_10,
                "4x" to R.drawable.ic_cobrand_spotlight_4x_10,
                "5x" to R.drawable.ic_cobrand_spotlight_5x_10,
                "6x" to R.drawable.ic_cobrand_spotlight_6x_10,
                "7x" to R.drawable.ic_cobrand_spotlight_7x_10,
                "8x" to R.drawable.ic_cobrand_spotlight_8x_10,
                "9x" to R.drawable.ic_cobrand_spotlight_9x_10
        )
    }

    private var isBodyExpanded = false

    override fun getLayoutId() = R.layout.upsell_list_item_cobrand_spotlight_tile_10

    override fun bindVariables(binding: ViewDataBinding, holder: GenericItemViewHolder) {
        super.bindVariables(binding, holder)
        (binding as? UpsellListItemCobrandSpotlightTile10Binding)?.let {
            binding.cobrandSpotlightBulletPointGroupLayout.isVisible = isBodyExpanded
            setChevronDrawableEnd(binding.cobrandSpotlightOfferBodyTextView)

            binding.cobrandExpandedClickView.setOnClickListener {
                scrollToCoBrandBenefitsSpotlightItem(
                        view = binding.cobrandSpotlightOfferRootLayout,
                        recyclerView = binding.root.parent as? RecyclerView
                )

                if (!isBodyExpanded) {
                    analytics?.trackCoBrandSpotlightExpansionClick(
                            baseAdobeTargetKey.getOrDefault(),
                            linkDescription.getOrDefault(),
                            metaTags.getOrDefault(),
                            category.getOrDefault()
                    )
                }

                isBodyExpanded = !isBodyExpanded
                binding.cobrandSpotlightBulletPointGroupLayout.isVisible = isBodyExpanded
                setChevronDrawableEnd(binding.cobrandSpotlightOfferBodyTextView)
                setAdaAccessibilityRole(binding.cobrandExpandedClickView)
            }

            binding.cobrandSpotlightClickView.setOnClickListener {
                event.invoke(this)
                binding.cobrandExpandedClickView.callOnClick()
            }

            bullets?.let {
                setupBulletListView(binding.cobrandBulletsListView)
            }
        }
    }

    /**
     * Modify @param bulletItems to CoBrandBenefitsBulletItem and display in recyclerView
     * Maps the bullet items to CoBrandBenefitsBulletItem and populates the @RecyclerView
     */
    private fun setupBulletListView(coBrandRecyclerView: RecyclerView) {
        val bulletListItems = bullets?.map { bullet ->
            val bulletIconName = bullet.iconName?.removeWhitespace()?.lowercase()
            val mappedIcon = iconMap[bulletIconName].getOrDefault(R.drawable.ic_star_filled_10)

            CoBrandBenefitsBulletItem(
                    iconName = mappedIcon,
                    description = bullet.description.orEmpty(),
                    ribbonColorResourceId = ribbonColorResourceId
            )
        }?.take(MAX_NUMBER_OF_BULLET_ITEMS)

        coBrandRecyclerView.setTileItems(
                genericItemList = bulletListItems,
                startPosition = null
        )
    }

    /**
     * When clicking on the CoBrandBenefitsSpotlightItem the view is shifted up/down in view
     * When not expanded scroll to the top position
     * When expanded scroll to the position on the view
     * @param view view that has the focus
     * @param recyclerView that holds the view
     */
    private fun scrollToCoBrandBenefitsSpotlightItem(
            view: View,
            recyclerView: RecyclerView?
    ) {
        if (isBodyExpanded) {
            recyclerView?.scrollToPosition(HOME_SCROLL_POSITION)
        } else {
            val layoutPos = recyclerView?.getChildLayoutPosition(view).getOrDefault(HOME_SCROLL_POSITION)
            if (layoutPos != NO_POSITION) {
                recyclerView?.scrollToPosition(layoutPos)
            }
        }
    }

    /**
     * Set icon and icon tint at end of text if available
     * @param textView TextView to set DrawableEnd
     */
    private fun setChevronDrawableEnd(textView: TextView) {
        val chevronImage = when (isBodyExpanded) {
            true -> R.drawable.ic_dropdown_up_10
            false -> R.drawable.ic_dropdown_down_10
        }

        textView.setInlineIconAtTextEnd(
                bodyText,
                chevronImage.zeroOrNegativeToNull(),
                R.color.icon_default.zeroOrNegativeToNull()
        )
    }

    /**
     * Set ADA Accessibility Role for the expandable view
     * @param view the view to use
     * IF isBodyExpanded set R.string.EXPANDED_ADA
     * ELSE R.string.COLLAPSED_ADA
     */
    private fun setAdaAccessibilityRole(view: View) {
        if (isBodyExpanded) {
            view.setViewRole(R.string.EXPANDED_ADA)
        } else {
            view.setViewRole(R.string.COLLAPSED_ADA)
        }
    }
}

/**
 * Map [DEMContent] to an [CoBrandBenefitsSpotlightItem]
 *
 * @param event the lambda to execute when the tile is clicked.
 */
fun DEMContent.toCoBrandBenefitsSpotlightItem(
        formattedUrl: String,
        analytics: BaseAnalytics?,
        ribbonColorResourceId: Int,
        event: (url: BaseDEMTileItem) -> Unit
) = CoBrandBenefitsSpotlightItem(
        adobeTargetKey = adobeTargetKey,
        imageUrl = imageUrl,
        headlineText = headLineText,
        bodyText = bodyText,
        analyticsName = analyticsName,
        destinationUrl = formattedUrl,
        metaTags = metaTag,
        category = category,
        analytics = analytics,
        imageAltTag = imageAltTag,
        isLoyaltyOffer = isLoyaltyOffer,
        callToActionText = callToActionText,
        sectionHeaderText = sectionHeaderText,
        sectionFooterText = sectionFooterText,
        termsAndConditionsText = termsAndConditionsText,
        bullets = bullets,
        ribbonColorResourceId = ribbonColorResourceId,
        event = event
)
