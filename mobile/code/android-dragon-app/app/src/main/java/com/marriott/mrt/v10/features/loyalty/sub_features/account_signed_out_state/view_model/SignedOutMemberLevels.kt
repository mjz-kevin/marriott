package com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.RawLoyaltyColors
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.LevelType
import com.marriott.mrt.v10.core.util.RewardLevelTypes.RewardsLevels
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.utils.BenefitKeys
import java.text.NumberFormat
import java.util.Locale

internal const val AMBASSADOR_REVENUE_LIMITS_TO_BE_SPENT_DEFAULT = 23000

internal fun initSignedOutMemberLevelItems(
    ambassadorRevenueLimitsToBeSpent: Int = AMBASSADOR_REVENUE_LIMITS_TO_BE_SPENT_DEFAULT,
) = listOf(
    basicItem,
    silverItem,
    goldItem,
    platinumItem,
    titaniumItem,
    ambassadorRevenueLimitsToBeSpent.ambassadorItem,
)

private val basicItem
    get() = MemberBenefitsCardItem(
        levelType = RewardsLevels.BASIC,
        tierTitle = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_MEMBER_TITLE_MI,
        tierDesc = R.string.SIGNED_OUT_ACCOUNT_MEMBER_TIER_BASIC_REQUIREMENT,
        headerBackground = RewardsLevels.BASIC.headerBackgroundBrush,
        bodyBackgroundColor = StaticBonvoyColors.accent_10,
        benefitItems = listOf(
            BenefitKeys.MEMBER_RATES,
            BenefitKeys.MOBILE_CHECKIN,
            BenefitKeys.INSTANT_REDEMPTIONS,
        ),
    )

private val silverItem
    get() = MemberBenefitsCardItem(
        levelType = RewardsLevels.SILVER,
        tierTitle = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_SILVER_ELITE_MEMBER_TITLE_MI,
        tierDescArgs = listOf(RewardLevelTypes.getMaximumLNights(LevelType.BASIC_MRD_MEMBER)),
        headerBackground = RewardsLevels.SILVER.headerBackgroundBrush,
        bodyBackgroundColor = RawLoyaltyColors.silver_middle,
        benefitItems = listOf(
            BenefitKeys.PERCENT_10_BONUS_POINTS,
            BenefitKeys.RESERVATION_GUARENTEE,
            BenefitKeys.PRIORITY_LATE_CHECKOUT,
        ),
    )

private val goldItem
    get() = MemberBenefitsCardItem(
        levelType = RewardsLevels.GOLD,
        tierTitle = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_GOLD_ELITE_MEMBER_TITLE_MI,
        tierDescArgs = listOf(RewardLevelTypes.getMaximumLNights(LevelType.SILVER_ACHIEVER_MEMBER)),
        headerBackground = RewardsLevels.GOLD.headerBackgroundBrush,
        bodyBackgroundColor = RawLoyaltyColors.gold_solid,
        benefitItems = listOf(
            BenefitKeys.PERCENT_25_BONUS_POINTS,
            BenefitKeys.ROOM_UPGRADE,
            BenefitKeys.WELCOME_GIFT,
        ),
    )

private val platinumItem
    get() = MemberBenefitsCardItem(
        levelType = RewardsLevels.PLATINUM,
        tierTitle = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_ELITE_MEMBER_TITLE_MI,
        tierDescArgs = listOf(RewardLevelTypes.getMaximumLNights(LevelType.GOLD_ACHIEVER_MEMBER)),
        headerBackground = RewardsLevels.PLATINUM.headerBackgroundBrush,
        bodyBackgroundColor = RawLoyaltyColors.platinum_solid,
        benefitItems = listOf(
            BenefitKeys.PERCENT_50_BONUS_POINTS,
            BenefitKeys.ANNUAL_CHOICE_BENEFIT,
            BenefitKeys.LOUNGE_ACCESS,
        ),
    )

private val titaniumItem
    get() = MemberBenefitsCardItem(
        levelType = RewardsLevels.TITANIUM,
        tierTitle = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_MEMBER_TITLE_MI,
        tierDescArgs = listOf(RewardLevelTypes.getMaximumLNights(LevelType.PLATINUM_ACHIEVER_MEMBER)),
        headerBackground = RewardsLevels.TITANIUM.headerBackgroundBrush,
        bodyBackgroundColor = RawLoyaltyColors.titanium_solid_alt,
        benefitItems = listOf(
            BenefitKeys.PERCENT_75_BONUS_POINTS,
            BenefitKeys.DEDICATED_ELITE_SUPPORT,
            BenefitKeys.HOUR_GUARANTEE,
        ),
    )

private val Int.ambassadorItem
    get() = MemberBenefitsCardItem(
        levelType = RewardsLevels.AMBASSADOR,
        tierTitle = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_AMBASSADOR_MEMBER_TITLE_MI,
        tierDesc = R.string.BENEFITS_NEXT_TIER_UNLOCK_AMBASSADOR,
        tierDescArgs = listOf(
            RewardLevelTypes.getMaximumLNights(LevelType.TITANIUM_ACHIEVER_MEMBER),
            NumberFormat.getInstance(Locale.getDefault()).format(this),
        ),
        headerBackground = RewardsLevels.AMBASSADOR.headerBackgroundBrush,
        bodyBackgroundColor = StaticBonvoyColors.base_10,
        benefitItems = listOf(
            BenefitKeys.AMBASSADOR_SERVICE,
            BenefitKeys.YOUR24,
            BenefitKeys.HERTZ_PRESIDENTS_CIRCLE,
        ),
    )

internal val RewardsLevels.headerBackgroundBrush: Brush
    get() = when (this) {
        RewardsLevels.BASIC ->
            createLinearGradient(
                colors = listOf(
                    RawLoyaltyColors.member_dark,
                    RawLoyaltyColors.member_middle,
                    RawLoyaltyColors.member_light,
                ),
            )

        RewardsLevels.SILVER ->
            createLinearGradient(
                colors = listOf(
                    RawLoyaltyColors.silver_dark,
                    RawLoyaltyColors.silver_middle,
                    RawLoyaltyColors.silver_light,
                ),
            )

        RewardsLevels.GOLD ->
            createLinearGradient(
                colors = listOf(
                    RawLoyaltyColors.gold_dark,
                    RawLoyaltyColors.gold_middle,
                    RawLoyaltyColors.gold_light,
                ),
            )

        RewardsLevels.PLATINUM ->
            createLinearGradient(
                colors = listOf(
                    RawLoyaltyColors.platinum_dark,
                    RawLoyaltyColors.platinum_middle,
                    RawLoyaltyColors.platinum_light,
                ),
            )

        RewardsLevels.TITANIUM ->
            createLinearGradient(
                colors = listOf(
                    RawLoyaltyColors.titanium_dark,
                    RawLoyaltyColors.titanium_middle,
                    RawLoyaltyColors.titanium_light,
                ),
            )

        RewardsLevels.AMBASSADOR ->
            createLinearGradient(
                colors = listOf(
                    RawLoyaltyColors.ambassador_dark,
                    RawLoyaltyColors.ambassador_middle,
                    RawLoyaltyColors.ambassador_light,
                ),
            )
    }

private fun createLinearGradient(colors: List<Color>) =
    Brush.linearGradient(
        colors = colors,
        start = Offset(0f, Float.POSITIVE_INFINITY),
        end = Offset(Float.POSITIVE_INFINITY, 0f),
    )
