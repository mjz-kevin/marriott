package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import java.util.Objects

/**
 * A cardview with an imageview as background with a title and subtitle
 * Has two buttons for navigating to promotion details or registering.
 */
data class PromotionTileItem(
        val promotionId: String,
        val title: String? = null,
        val body: String? = null,
        val itemIndex: Int,
        val totalCards: Int,
        val tileDescription: String,
        val imageUrl: String? = null,
        val imageUrlADA: String? = null,
        val actions: PromotionTileActions? = null
) : GenericItem() {
    override fun getLayoutId() = R.layout.loyalty_list_item_new_promotion_tile_10
    override fun getItemActionCallback() = actions
    override fun hashCode(): Int {
        return Objects.hash(promotionId, title, body)
    }
}

interface PromotionTileActions : GenericItemActionCallback {
    fun onPromotionDetailsButtonClicked(promotionId: String)
    fun onRegisterButtonClicked(promotionId: String, promotionTitle: String)
}
