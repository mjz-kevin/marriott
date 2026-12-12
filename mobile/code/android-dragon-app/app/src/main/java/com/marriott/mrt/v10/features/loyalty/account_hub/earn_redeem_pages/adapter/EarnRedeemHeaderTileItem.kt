package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.adapter

import android.content.res.Resources
import androidx.annotation.DrawableRes
import androidx.databinding.ViewDataBinding
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.databinding.LoyaltyListItemEarnRedeemHeaderTile10Binding

/**
 * This is Earn Redeem inline Header and it's included only a single textView
 * @property headerTextStyleType : This is enum type which can decide what text style should be inflated
 * @property dividerVisibility : This will decide whether to show divider or not
 * @property title : This is header text
 * @property subTitle : This is header text
 * @property headerIconRes: This is header icon drawable
 * @property position : Position of this tile item when inflated into the recyclerView
 */

data class EarnRedeemHeaderTileItem(
        val headerTextStyleType: HeaderTextStyleType = HeaderTextStyleType.OTHERS,
        val dividerVisibility: Boolean = false,
        val title: String? = null,
        val subTitle: String? = null,
        @DrawableRes val headerIconRes: Int = Resources.ID_NULL,
        val position: Int = 0
) : GenericItem(
        itemPosition = position
) {
    override fun getLayoutId() = R.layout.loyalty_list_item_earn_redeem_header_tile_10

    override fun bindVariables(binding: ViewDataBinding) {
        super.bindVariables(binding)
        (binding as? LoyaltyListItemEarnRedeemHeaderTile10Binding)?.let {
            setTitleTextStyle(it)
        }
    }

    private fun setTitleTextStyle(binding: LoyaltyListItemEarnRedeemHeaderTile10Binding) {
        binding.earnRedeemHeaderTitleTextView.apply {
            val textStyle = when (headerTextStyleType) {
                HeaderTextStyleType.SUBTITLE_SMALL -> {
                    R.style.Text_SubTitle_Small
                }
                else -> {
                    R.style.Text_SubTitle_Large
                }
            }
            setTextAppearance(textStyle)
            includeFontPadding = false
        }
    }
}

/**
 * Enum type can be added here based on text style requirement,
 * default should be Subtitle_Large that is [HeaderTextStyleType.OTHERS] enum
 */
enum class HeaderTextStyleType {
    SUBTITLE_SMALL,
    OTHERS
}
