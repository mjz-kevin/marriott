package com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model

import com.marriott.components.generic_adapter.GenericItemActionCallback

interface PromotionDetailsItemActions : GenericItemActionCallback {
    fun onBackClicked()
    fun onDetailsClicked()
}
