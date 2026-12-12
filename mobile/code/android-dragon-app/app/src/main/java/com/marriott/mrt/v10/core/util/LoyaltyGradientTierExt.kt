package com.marriott.mrt.v10.core.util

import com.marriott.mrt.bonvoy_components.composables.LoyaltyTier
import com.marriott.mrt.v10.core.util.RewardLevelTypes.RewardsLevels

fun RewardsLevels.toLoyaltyTier(): LoyaltyTier = when (this) {
    RewardsLevels.BASIC -> LoyaltyTier.MEMBER
    RewardsLevels.SILVER -> LoyaltyTier.SILVER
    RewardsLevels.GOLD -> LoyaltyTier.GOLD
    RewardsLevels.PLATINUM -> LoyaltyTier.PLATINUM
    RewardsLevels.TITANIUM -> LoyaltyTier.TITANIUM
    RewardsLevels.AMBASSADOR -> LoyaltyTier.AMBASSADOR
}

/** Converts a raw level-type string (e.g. "SAC", "PPC") to a [LoyaltyTier]. */
fun String?.toLoyaltyTier(): LoyaltyTier =
    RewardLevelTypes.getRewardsLevel(this).toLoyaltyTier()
