package com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model

import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

data class RegisteredPromotionNotInProgressItem(
        val promotionId: String = "",
        val promotionImageUrl: String?,
        val promotionHeader: String? = null,
        val promotionPointsEarned: String? = null,
        val endDate: String? = null,
        val isTasteOfGoldPromotion: Boolean = false,
        val isGlobalPromotion: Boolean = false,
        val hurdleAchievedString: String,
        @StringRes val promotionPointsEarnedTitle: Int? = null,
        val isLastItem: Boolean = false,
        private val actions: RegisteredPromotionNotInProgressActions? = null
) : GenericItem() {
    val tileItemWidthPercent = R.dimen.carousel_tile_item_width_eighty_percent
    override fun getLayoutId() = R.layout.loyalty_list_item_registered_promotions_not_in_progress_10
    override fun getItemActionCallback() = actions
}

interface RegisteredPromotionNotInProgressActions : GenericItemActionCallback {
    fun onPromotionNotInProgressButtonDetailCLicked(promotionId: String)
}
