package com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * The "PromotionLandingCategoryHeaderItem" is a row item that displays category header
 * @param promotionCategoryHeader string value
 */
data class PromotionLandingCategoryHeaderItem(
        val promotionCategoryHeader: String,
) : GenericItem() {
    override fun getLayoutId() = R.layout.loyalty_list_item_promotion_landing_category_header_10
}
