package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.adapter

import android.content.res.Resources
import androidx.annotation.ColorRes
import androidx.databinding.ViewDataBinding
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.databinding.LoyaltyListItemStaysItem10Binding

/**
 * Class that holds generic tile items
 * @param position item position
 * @param earnRedeemStaysTiles list of tiles
 * @param showMessageInlineView to show or not show MessageInlineView
 * @param messageInlineViewBgColorRes MessageInlineView's layout background color
 * @param messageInlineViewAlpha MessageInlineView's layout background alpha
 * @param messageInlineViewIconTintRes MessageInlineView's icon tint
 * @param messageInlineViewBtnClick callback for MessageInlineView's button click
 */
typealias MessageInlineClick = () -> Unit
class EarnRedeemStaysTileItem(
        val position: Int = 0,
        val earnRedeemStaysTiles: List<GenericItem> = listOf(),
        val showMessageInlineView: Boolean = false,
        @ColorRes val messageInlineViewBgColorRes: Int = Resources.ID_NULL,
        val messageInlineViewAlpha: Int = 0,
        @ColorRes val messageInlineViewIconTintRes: Int = Resources.ID_NULL,
        val messageInlineViewBtnClick: MessageInlineClick = {}
) : GenericItem(
        itemPosition = position
) {
    override fun getLayoutId() = R.layout.loyalty_list_item_stays_item_10

    override fun bindVariables(binding: ViewDataBinding) {
        super.bindVariables(binding)
        (binding as? LoyaltyListItemStaysItem10Binding)?.earnStaysMessageInlineView?.setMessageIconColor(
                messageInlineViewIconTintRes
        )
    }

    fun onMessageInlineViewBtnClick() = messageInlineViewBtnClick()
}
