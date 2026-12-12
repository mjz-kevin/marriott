package com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.LoyaltyTier

/**
 * This is Profile Hub State class
 * @property loyaltyTier - Tier used to render the header gradient background via LoyaltyGradient
 * @property iconTintColor - Setting tint color for member badge icon based on member level
 * @property lifetimeStatusBadgeDrawable - Setting Lift time status badge background based on member level
 * @property memberName - Setting member name (For APAC lastname should be firstname and vice verse)
 * @property memberSinceText - Setting year when member since joint
 * @property memberRelationships - Member relationship list (Residence Owner, Residence Club Member etc.)
 * @property profileHubMenuItems - Profile hub menu list (Personal Information, Preference etc.)
 */
data class ProfileHubState(
        val loyaltyTier: LoyaltyTier = LoyaltyTier.MEMBER,
        @ColorRes val iconTintColor: Int? = null,
        @DrawableRes val lifetimeStatusBadgeDrawable: Int? = Int.MIN_VALUE,
        val memberName: String? = null,
        val memberSinceText: String? = null,
        val memberNumber: String? = null,
        val memberNumberAda: String? = null,
        val memberRelationships: List<GenericItem> = emptyList(),
        val profileHubMenuItems: List<GenericItem> = emptyList(),
        val isLoadingData: Boolean = false,
        val isRefreshing: Boolean = false,
        var isDarkMode: Boolean = false,
        val showVerifiedRateMenuItem: Boolean = false,
        var shouldAnimate: Boolean = false,
        val appVersion: String = ""
) {
    val profileRelationshipBackground = if (isLoadingData) 0 else R.drawable.bg_profile_hub_rounded_corner_overlay_solid_10
    val closeTintColor = if (isLoadingData && !isDarkMode) R.color.icon_default else R.color.base_20
}
