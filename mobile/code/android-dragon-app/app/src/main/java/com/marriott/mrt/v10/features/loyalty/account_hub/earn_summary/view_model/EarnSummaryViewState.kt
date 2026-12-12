package com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.view_model

import android.content.res.Resources
import androidx.annotation.DrawableRes
import com.marriott.components.generic_adapter.GenericItem

/**
 * View state for earning summary screen
 */
data class EarnSummaryViewState(
        val propertyName: String = "",
        val propertyImageUrl: String? = null,
        val propertyBrandCode: String = "",
        @DrawableRes val hotelLogoResId: Int = Int.MIN_VALUE,
        val loyaltyEarningsListItems: List<GenericItem> = emptyList(),
        val shopBrandHeader: String = "",
        val shopBrandDescription: String = "",
        val shopBrandImgUrl: String = "",
        val shopBrandCtaUrl: String = "",
        val isPropertyLoading: Boolean = true,
        val isAccountActivityLoading: Boolean = true,
        val isRewardsLoading: Boolean = true,
        val memberRibbonImageResourceId: Int = Resources.ID_NULL
)
