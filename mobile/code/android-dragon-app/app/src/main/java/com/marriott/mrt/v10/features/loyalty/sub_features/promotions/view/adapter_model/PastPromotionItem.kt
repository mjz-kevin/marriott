package com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * The "PastPromotionItem" is a row item that displays Past promotions
 * @param promotionHeader string value
 * @param promotionBody string value
 * @param actions MyAccountPastPromotionActions
 */
data class PastPromotionItem(
        val promotionId: String,
        val promotionHeader: String?,
        val promotionBody: String,
        val promotionImageUrl: String?,
        val isLastItem: Boolean = false,
        private val actions: PastPromotionActions? = null
) : GenericItem() {
    override fun getLayoutId() = R.layout.loyalty_list_item_past_promotions_10
    override fun getItemActionCallback() = actions
}

interface PastPromotionActions : GenericItemActionCallback {
    fun onPastPromotionClicked(promotionId: String)
}
