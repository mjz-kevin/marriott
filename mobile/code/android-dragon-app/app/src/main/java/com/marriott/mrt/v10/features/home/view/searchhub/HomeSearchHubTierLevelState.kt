package com.marriott.mrt.v10.features.home.view.searchhub

import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.core.util.RewardLevelTypes.LevelDescription
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findRewardLevelComposeColorByCode
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getActionBackgroundByLevelType
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getRewardLevelDescription

data class HomeSearchHubTierLevelState(
        val searchInfoTextColor: Color,
        val searchInfoIconTint: Color,
        val offerSelectedTint: Color,
        val dividerColor: Color,
        val arrowForwardIconTint: Color,
        val arrowIconBackground: Color,
        val arrowIconTint: Color,
        val searchButtonBackground: Color,
        val searchButtonTextColor: Color
)

@Composable
fun rememberTitaniumAndAmbassadorState(levelType: String?) = remember(levelType) {
    derivedStateOf {
        levelType.getRewardLevelDescription() == LevelDescription.TITANIUM
                || levelType.getRewardLevelDescription() == LevelDescription.AMBASSADOR
    }
}

@Composable
fun buildSearchHubTierLevelState(
        isGuest:Boolean,
        titaniumAndAmbassador: Boolean,
        hasSelectedSearchOption: Boolean,
        levelType: String?
): HomeSearchHubTierLevelState {
    return if (titaniumAndAmbassador) {
        HomeSearchHubTierLevelState(
            searchInfoTextColor = colors.defaultTextInverse,
            searchInfoIconTint = colors.iconDefaultInverse,
            offerSelectedTint = colors.iconActionAltInverse,
            dividerColor = StaticBonvoyColors.transparent_20,
            arrowForwardIconTint = colors.iconDefaultInverse,
            arrowIconBackground = Color(0x1AFFFFFF),
            arrowIconTint = if (hasSelectedSearchOption) colors.iconDecorative else colors.iconDefaultInverse,
            searchButtonBackground = StaticBonvoyColors.base_20,
            searchButtonTextColor = StaticBonvoyColors.base_10
        )
    } else {
        HomeSearchHubTierLevelState(
            searchInfoTextColor = colors.defaultText,
            searchInfoIconTint = colors.iconAlt,
            offerSelectedTint = colors.iconActionAlt,
            dividerColor = colors.divider,
            arrowForwardIconTint = colors.iconDefault,
            arrowIconBackground = colors.baseBackground,
            arrowIconTint = if (isGuest) colors.actionBackgroundMember else levelType.findRewardLevelComposeColorByCode(),
            searchButtonBackground = if (isGuest) colors.actionBackgroundMember else levelType.getActionBackgroundByLevelType(),
            searchButtonTextColor = colors.defaultTextInverse
        )
    }
}
