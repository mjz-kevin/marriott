package com.marriott.mrt.v10.core.util

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyColors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.RawLoyaltyColors
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.isDarkModeEnabled
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.Common.UIMode
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import java.util.Locale

/**
 * This class provides info about various reward levels available Also
 * provides maximum number of nights value for each reward level this
 * can be used to when its need to display max number of nights and to
 * see existing number of nights corresponds to which level
 */
object RewardLevelTypes {

    enum class RewardsLevels {
        BASIC,
        SILVER,
        GOLD,
        PLATINUM,
        TITANIUM,
        AMBASSADOR
    }

    object LevelCode {
        const val BASIC = "R"
        const val SILVER = "S"
        const val GOLD = "G"
        const val PLATINUM = "P"
        // Titanium and Ambassador are LevelTypes under Platinum
    }

    object LevelDescription {
        const val BASIC = "Basic"
        const val SILVER = "Silver"
        const val GOLD = "Gold"
        const val PLATINUM = "Platinum"
        const val TITANIUM = "Titanium" // formerly Platinum Premiere
        const val AMBASSADOR = "Ambassador"

        fun isBasicMember(levelDescription: String): Boolean = levelDescription == BASIC
    }

    object LevelType {
        const val BASIC_MRD_MEMBER = "MRD"
        const val BASIC_MGD_MEMBER = "MGD"

        const val SILVER_LIFETIME_MEMBER = "SLR"
        const val SILVER_ACHIEVER_MEMBER = "SAC"
        const val SILVER_REFERRAL_MEMBER = "SAR"

        const val GOLD_LIFETIME_MEMBER = "GLR"
        const val GOLD_ACHIEVER_MEMBER = "GAC"
        const val GOLD_REFERRAL_MEMBER = "GAR"

        const val PLATINUM_LIFETIME_MEMBER = "PLR"
        const val PLATINUM_ACHIEVER_MEMBER = "PAC"
        const val PLATINUM_REFERRAL_MEMBER = "PAR"

        const val TITANIUM_ACHIEVER_MEMBER = "PPC" // formerly Platinum Premier Achiever
        const val TITANIUM_REFERRAL_MEMBER = "PPR" // formerly Platinum Premier Referral
        const val TITANIUM_LIFETIME_ELITE_MEMBER = "PL7" // formerly Platinum Premier Lifetime Elite

        const val AMBASSADOR_ACHIEVER_MEMBER = "PFS"
        const val AMBASSADOR_REFERRAL_MEMBER = "PFR"
    }

    const val ELITE_SILVER_TENURE = "elite-silver-tenure"
    const val ELITE_GOLD_TENURE = "elite-gold-tenure"
    const val ELITE_PLATINUM_TENURE = "elite-platinum-tenure"
    private val memberDowngradeCodes = setOf("DN", "R1", "D2", "DG", "ID", "R5")

    /**
     * This function returns max number of nights value for a specific
     * reward level. Takes in @param currentLevel and returns an integer
     * for max number of nights
     */
    fun getMaximumLNights(currentLevel: String?): Int {
        return when (currentLevel) {
            LevelType.BASIC_MRD_MEMBER,
            LevelType.BASIC_MGD_MEMBER -> 10

            LevelType.SILVER_LIFETIME_MEMBER,
            LevelType.SILVER_ACHIEVER_MEMBER,
            LevelType.SILVER_REFERRAL_MEMBER -> 25

            LevelType.GOLD_LIFETIME_MEMBER,
            LevelType.GOLD_ACHIEVER_MEMBER,
            LevelType.GOLD_REFERRAL_MEMBER -> 50

            LevelType.PLATINUM_LIFETIME_MEMBER,
            LevelType.PLATINUM_ACHIEVER_MEMBER,
            LevelType.PLATINUM_REFERRAL_MEMBER -> 75

            LevelType.TITANIUM_ACHIEVER_MEMBER,
            LevelType.TITANIUM_REFERRAL_MEMBER,
            LevelType.TITANIUM_LIFETIME_ELITE_MEMBER,
            LevelType.AMBASSADOR_ACHIEVER_MEMBER,
            LevelType.AMBASSADOR_REFERRAL_MEMBER -> 100

            else -> 10
        }
    }

    /**
     * Returns the color resource based on member [LevelType]. By default the color will switch
     * with light/dark mode, but if desired the [uiMode] parameter can be provided to get a
     * specific color.
     *
     * @param uiMode optional parameter for requesting a specific light/dark mode color. By default
     * this will return a color resource that switches with light/dark automatically.
     */
    fun String?.findRewardLevelColorByCode(uiMode: UIMode = UIMode.AUTO): Int =
            when (this) {
                LevelType.BASIC_MRD_MEMBER,
                LevelType.BASIC_MGD_MEMBER -> when (uiMode) {
                    UIMode.AUTO -> R.color.icon_basic
                    UIMode.LIGHT -> R.color.icon_basic_light
                    UIMode.DARK -> R.color.icon_basic_dark
                }

                LevelType.SILVER_LIFETIME_MEMBER,
                LevelType.SILVER_ACHIEVER_MEMBER,
                LevelType.SILVER_REFERRAL_MEMBER -> when (uiMode) {
                    UIMode.AUTO -> R.color.icon_silver
                    UIMode.LIGHT -> R.color.icon_silver_light
                    UIMode.DARK -> R.color.icon_silver_dark
                }

                LevelType.GOLD_LIFETIME_MEMBER,
                LevelType.GOLD_ACHIEVER_MEMBER,
                LevelType.GOLD_REFERRAL_MEMBER -> when (uiMode) {
                    UIMode.AUTO -> R.color.icon_gold
                    UIMode.LIGHT -> R.color.icon_gold_light
                    UIMode.DARK -> R.color.icon_gold_dark
                }

                LevelType.PLATINUM_LIFETIME_MEMBER,
                LevelType.PLATINUM_ACHIEVER_MEMBER,
                LevelType.PLATINUM_REFERRAL_MEMBER -> when (uiMode) {
                    UIMode.AUTO -> R.color.icon_platinum
                    UIMode.LIGHT -> R.color.icon_platinum_light
                    UIMode.DARK -> R.color.icon_platinum_dark
                }

                LevelType.TITANIUM_ACHIEVER_MEMBER,
                LevelType.TITANIUM_REFERRAL_MEMBER -> when (uiMode) {
                    UIMode.AUTO -> R.color.icon_titanium
                    UIMode.LIGHT -> R.color.icon_titanium_light
                    UIMode.DARK -> R.color.icon_titanium_dark
                }

                LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                LevelType.AMBASSADOR_REFERRAL_MEMBER,
                LevelType.TITANIUM_LIFETIME_ELITE_MEMBER -> when (uiMode) {
                    UIMode.AUTO -> R.color.icon_ambassador
                    UIMode.LIGHT -> R.color.icon_ambassador_light
                    UIMode.DARK -> R.color.icon_ambassador_dark
                }

                else -> when (uiMode) {
                    UIMode.AUTO -> R.color.icon_basic
                    UIMode.LIGHT -> R.color.icon_basic_light
                    UIMode.DARK -> R.color.icon_basic_dark
                }
            }

    /**
     * Returns the color resource based on member [LevelType]. By default the color will switch
     * with light/dark mode.
     */
    @Composable
    fun String?.findRewardLevelComposeColorByCode(): Color =
            when (this) {
                LevelType.BASIC_MRD_MEMBER, LevelType.BASIC_MGD_MEMBER -> colors.iconBasic

                LevelType.SILVER_LIFETIME_MEMBER,
                LevelType.SILVER_ACHIEVER_MEMBER,
                LevelType.SILVER_REFERRAL_MEMBER -> colors.iconSilver

                LevelType.GOLD_LIFETIME_MEMBER,
                LevelType.GOLD_ACHIEVER_MEMBER,
                LevelType.GOLD_REFERRAL_MEMBER -> colors.iconGold

                LevelType.PLATINUM_LIFETIME_MEMBER,
                LevelType.PLATINUM_ACHIEVER_MEMBER,
                LevelType.PLATINUM_REFERRAL_MEMBER -> colors.iconPlatinum

                LevelType.TITANIUM_LIFETIME_ELITE_MEMBER,
                LevelType.TITANIUM_ACHIEVER_MEMBER,
                LevelType.TITANIUM_REFERRAL_MEMBER -> colors.iconTitanium

                LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                LevelType.AMBASSADOR_REFERRAL_MEMBER -> colors.iconAmbassador

                else -> colors.iconBasic
            }

    @Composable
    fun findRewardLevelComposeColorByLevelDescription(
            currentLevel: String,
    ): Color = when (currentLevel) {
        LevelDescription.SILVER -> colors.iconSilver
        LevelDescription.GOLD -> colors.iconGold
        LevelDescription.PLATINUM -> colors.iconPlatinum
        LevelDescription.TITANIUM -> colors.iconTitanium
        LevelDescription.AMBASSADOR -> colors.iconAmbassador
        else -> colors.iconBasic
    }

    @Composable
    fun RewardsLevels.findRewardLevelComposeColor(colors: BonvoyColors = BonvoyTheme.colors) =
        remember(colors, this) {
            when (this) {
                RewardsLevels.BASIC -> colors.iconBasic
                RewardsLevels.SILVER -> colors.iconSilver
                RewardsLevels.GOLD -> colors.iconGold
                RewardsLevels.PLATINUM -> colors.iconPlatinum
                RewardsLevels.TITANIUM -> colors.iconTitanium
                RewardsLevels.AMBASSADOR -> colors.iconAmbassador
            }
        }

    val RewardsLevels.memberCardBg: Int
        @DrawableRes
        get() = when (this) {
            RewardsLevels.BASIC -> R.drawable.bg_member_card_basic
            RewardsLevels.SILVER -> R.drawable.bg_member_card_silver
            RewardsLevels.GOLD -> R.drawable.bg_member_card_gold
            RewardsLevels.PLATINUM -> R.drawable.bg_member_card_platinum
            RewardsLevels.TITANIUM -> R.drawable.bg_member_card_titanium
            RewardsLevels.AMBASSADOR -> R.drawable.bg_member_card_ambassador
        }

    val RewardsLevels.memberCardBigBg: Int
        @DrawableRes
        get() = when (this) {
            RewardsLevels.BASIC -> R.drawable.bg_member_card_big_basic
            RewardsLevels.SILVER -> R.drawable.bg_member_card_big_silver
            RewardsLevels.GOLD -> R.drawable.bg_member_card_big_gold
            RewardsLevels.PLATINUM -> R.drawable.bg_member_card_big_platinum
            RewardsLevels.TITANIUM -> R.drawable.bg_member_card_big_titanium
            RewardsLevels.AMBASSADOR -> R.drawable.bg_member_card_big_ambassador
        }

    val RewardsLevels.levelName
        @Composable
        get() = stringResource(
            remember(this) {
                when (this) {
                    RewardsLevels.BASIC -> R.string.ABOUT_REWARDS_BENEFITS_REWARDS_MEMBER_TITLE_MI
                    RewardsLevels.SILVER -> R.string.ABOUT_REWARDS_BENEFITS_REWARDS_SILVER_ELITE_MEMBER_TITLE_MI
                    RewardsLevels.GOLD -> R.string.ABOUT_REWARDS_BENEFITS_REWARDS_GOLD_ELITE_MEMBER_TITLE_MI
                    RewardsLevels.PLATINUM -> R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_ELITE_MEMBER_TITLE_MI
                    RewardsLevels.TITANIUM -> R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_MEMBER_TITLE_MI
                    RewardsLevels.AMBASSADOR -> R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_AMBASSADOR_MEMBER_TITLE_MI
                }
            }
        )

    fun String?.findLoyaltyCompassRewardLevelBackground(): Int =
            when (this) {
                LevelType.BASIC_MRD_MEMBER,
                LevelType.BASIC_MGD_MEMBER -> R.drawable.bg_member_loyalty_compass_10

                LevelType.SILVER_LIFETIME_MEMBER,
                LevelType.SILVER_ACHIEVER_MEMBER,
                LevelType.SILVER_REFERRAL_MEMBER -> R.drawable.bg_silver_loyalty_compass_10

                LevelType.GOLD_LIFETIME_MEMBER,
                LevelType.GOLD_ACHIEVER_MEMBER,
                LevelType.GOLD_REFERRAL_MEMBER -> R.drawable.bg_gold_loyalty_compass_10

                LevelType.PLATINUM_LIFETIME_MEMBER,
                LevelType.PLATINUM_ACHIEVER_MEMBER,
                LevelType.PLATINUM_REFERRAL_MEMBER -> R.drawable.bg_platinum_loyalty_compass_10

                LevelType.TITANIUM_ACHIEVER_MEMBER,
                LevelType.TITANIUM_REFERRAL_MEMBER -> R.drawable.bg_titanium_loyalty_compass_10

                LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                LevelType.AMBASSADOR_REFERRAL_MEMBER,
                LevelType.TITANIUM_LIFETIME_ELITE_MEMBER -> R.drawable.bg_ambassador_loyalty_compass_10

                else -> R.drawable.bg_member_loyalty_compass_10
            }

    fun LevelDescription.findRewardLevelColorByLevelDescription(
            currentLevel: String,
    ): Int = when (currentLevel) {
        SILVER -> R.color.icon_silver
        GOLD -> R.color.icon_gold
        PLATINUM -> R.color.icon_platinum
        TITANIUM -> R.color.icon_titanium
        AMBASSADOR -> R.color.icon_ambassador
        else -> R.color.icon_basic
    }

    /** Get progress drawable based on member level for promotions */
    fun String.getPromotionsProgressDrawable(): Int {
        return when (this) {
            LevelType.SILVER_LIFETIME_MEMBER,
            LevelType.SILVER_ACHIEVER_MEMBER,
            LevelType.SILVER_REFERRAL_MEMBER -> R.drawable.bg_progress_drawable_life_time_status_silver_elite_10

            LevelType.GOLD_LIFETIME_MEMBER,
            LevelType.GOLD_ACHIEVER_MEMBER,
            LevelType.GOLD_REFERRAL_MEMBER -> R.drawable.bg_progress_drawable_life_time_status_gold_elite_10

            LevelType.PLATINUM_LIFETIME_MEMBER,
            LevelType.PLATINUM_ACHIEVER_MEMBER,
            LevelType.PLATINUM_REFERRAL_MEMBER -> R.drawable.bg_progress_drawable_life_time_status_platinum_elite_10

            LevelType.TITANIUM_LIFETIME_ELITE_MEMBER,
            LevelType.TITANIUM_ACHIEVER_MEMBER,
            LevelType.TITANIUM_REFERRAL_MEMBER,
            LevelType.AMBASSADOR_ACHIEVER_MEMBER,
            LevelType.AMBASSADOR_REFERRAL_MEMBER -> R.drawable.bg_progress_drawable_life_time_status_titanium_elite_10

            else -> R.drawable.bg_progress_drawable_member_level_10
        }
    }

    fun String?.getAccountMemberGradient(): Brush {
        return when (this) {
            LevelType.SILVER_LIFETIME_MEMBER,
            LevelType.SILVER_ACHIEVER_MEMBER,
            LevelType.SILVER_REFERRAL_MEMBER -> Brush.horizontalGradient(
                    listOf(
                            RawLoyaltyColors.silver_light, RawLoyaltyColors.silver_middle,
                            RawLoyaltyColors.silver_dark
                    )
            )

            LevelType.GOLD_LIFETIME_MEMBER,
            LevelType.GOLD_ACHIEVER_MEMBER,
            LevelType.GOLD_REFERRAL_MEMBER -> Brush.horizontalGradient(
                    listOf(
                            RawLoyaltyColors.gold_light, RawLoyaltyColors.gold_middle,
                            RawLoyaltyColors.gold_dark
                    )
            )

            LevelType.PLATINUM_LIFETIME_MEMBER,
            LevelType.PLATINUM_ACHIEVER_MEMBER,
            LevelType.PLATINUM_REFERRAL_MEMBER -> Brush.horizontalGradient(
                    listOf(
                            RawLoyaltyColors.platinum_light, RawLoyaltyColors.platinum_middle,
                            RawLoyaltyColors.platinum_dark
                    )
            )

            LevelType.TITANIUM_LIFETIME_ELITE_MEMBER,
            LevelType.TITANIUM_ACHIEVER_MEMBER,
            LevelType.TITANIUM_REFERRAL_MEMBER -> Brush.horizontalGradient(
                    listOf(
                            RawLoyaltyColors.titanium_light, RawLoyaltyColors.titanium_middle,
                            RawLoyaltyColors.titanium_dark
                    )
            )

            LevelType.AMBASSADOR_ACHIEVER_MEMBER,
            LevelType.AMBASSADOR_REFERRAL_MEMBER -> Brush.horizontalGradient(
                    listOf(
                            RawLoyaltyColors.ambassador_light, RawLoyaltyColors.ambassador_middle,
                            RawLoyaltyColors.ambassador_dark
                    )
            )

            else -> Brush.horizontalGradient(
                    listOf(
                            RawLoyaltyColors.member_light, RawLoyaltyColors.member_middle,
                            RawLoyaltyColors.member_dark
                    )
            )
        }

    }

    /**
     * Returns the Drawable resource based on Reward Level Type from My Account
     */
    fun String?.findRewardLevelTypeImageId(): Int =

            when (this) {
                LevelType.SILVER_LIFETIME_MEMBER,
                LevelType.SILVER_ACHIEVER_MEMBER,
                LevelType.SILVER_REFERRAL_MEMBER ->
                    R.drawable.bg_rewards_account_level_silver_elite_10

                LevelType.GOLD_LIFETIME_MEMBER,
                LevelType.GOLD_ACHIEVER_MEMBER,
                LevelType.GOLD_REFERRAL_MEMBER ->
                    R.drawable.bg_rewards_account_level_gold_elite_10

                LevelType.PLATINUM_LIFETIME_MEMBER,
                LevelType.PLATINUM_ACHIEVER_MEMBER,
                LevelType.PLATINUM_REFERRAL_MEMBER ->
                    R.drawable.bg_rewards_account_level_platinum_elite_10

                LevelType.TITANIUM_ACHIEVER_MEMBER,
                LevelType.TITANIUM_REFERRAL_MEMBER,
                LevelType.TITANIUM_LIFETIME_ELITE_MEMBER ->
                    R.drawable.bg_rewards_account_level_titanium_10

                LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                LevelType.AMBASSADOR_REFERRAL_MEMBER ->
                    R.drawable.bg_rewards_account_level_ambassador_elite_10

                else -> R.drawable.bg_rewards_account_level_rewards_member_10
            }

    /**
     * Returns the Drawable resource based on Reward Level Type from Earning Summary page
     */
    fun String?.findEarnSummaryMemberLevelTypeDrawableResId(): Int =

            when (this) {
                LevelType.SILVER_LIFETIME_MEMBER,
                LevelType.SILVER_ACHIEVER_MEMBER,
                LevelType.SILVER_REFERRAL_MEMBER ->
                    R.drawable.bg_earn_summary_member_level_silver_elite_10

                LevelType.GOLD_LIFETIME_MEMBER,
                LevelType.GOLD_ACHIEVER_MEMBER,
                LevelType.GOLD_REFERRAL_MEMBER ->
                    R.drawable.bg_earn_summary_member_level_gold_elite_10

                LevelType.PLATINUM_LIFETIME_MEMBER,
                LevelType.PLATINUM_ACHIEVER_MEMBER,
                LevelType.PLATINUM_REFERRAL_MEMBER ->
                    R.drawable.bg_earn_summary_member_level_platinum_elite_10

                LevelType.TITANIUM_ACHIEVER_MEMBER,
                LevelType.TITANIUM_REFERRAL_MEMBER,
                LevelType.TITANIUM_LIFETIME_ELITE_MEMBER ->
                    R.drawable.bg_earn_summary_member_level_titanium_10

                LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                LevelType.AMBASSADOR_REFERRAL_MEMBER ->
                    R.drawable.bg_earn_summary_member_level_ambassador_elite_10

                else -> R.drawable.bg_earn_summary_member_level_basic_elite_10
            }

    /**
     * Returns the Drawable resource based on Reward Level Type for Member card
     */
    fun String?.findMemberCardImageId(): Int =

            when (this) {
                LevelType.SILVER_LIFETIME_MEMBER,
                LevelType.SILVER_ACHIEVER_MEMBER,
                LevelType.SILVER_REFERRAL_MEMBER ->
                    R.drawable.ic_member_card_silver_10

                LevelType.GOLD_LIFETIME_MEMBER,
                LevelType.GOLD_ACHIEVER_MEMBER,
                LevelType.GOLD_REFERRAL_MEMBER ->
                    R.drawable.ic_member_card_gold_10

                LevelType.PLATINUM_LIFETIME_MEMBER,
                LevelType.PLATINUM_ACHIEVER_MEMBER,
                LevelType.PLATINUM_REFERRAL_MEMBER ->
                    R.drawable.ic_member_card_platinum_10

                LevelType.TITANIUM_ACHIEVER_MEMBER,
                LevelType.TITANIUM_REFERRAL_MEMBER,
                LevelType.TITANIUM_LIFETIME_ELITE_MEMBER ->
                    R.drawable.ic_member_card_titanium_10

                LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                LevelType.AMBASSADOR_REFERRAL_MEMBER ->
                    R.drawable.ic_member_card_ambassador_10

                else -> R.drawable.ic_member_card_basic_10
            }

    /**
     * Returns the Drawable resource based on Reward Level Type from My
     * Account
     */
    fun String?.findMyAccountHeaderBackgroundDrawable(
            isAccountActivityScreen: Boolean = false
    ): Int =

            when (this) {
                LevelType.BASIC_MRD_MEMBER,
                LevelType.BASIC_MGD_MEMBER -> if (isAccountActivityScreen) {
                    R.drawable.bg_rewards_account_level_member_10
                } else {
                    R.drawable.bg_rewards_account_level_rewards_member_10
                }

                LevelType.SILVER_LIFETIME_MEMBER,
                LevelType.SILVER_ACHIEVER_MEMBER,
                LevelType.SILVER_REFERRAL_MEMBER ->
                    R.drawable.ic_silver_my_account_header_background_gradient_10

                LevelType.GOLD_LIFETIME_MEMBER,
                LevelType.GOLD_ACHIEVER_MEMBER,
                LevelType.GOLD_REFERRAL_MEMBER ->
                    R.drawable.ic_gold_my_account_header_background_gradient_10

                LevelType.PLATINUM_LIFETIME_MEMBER,
                LevelType.PLATINUM_ACHIEVER_MEMBER,
                LevelType.PLATINUM_REFERRAL_MEMBER ->
                    R.drawable.ic_platinum_my_account_header_background_gradient_10

                LevelType.TITANIUM_ACHIEVER_MEMBER,
                LevelType.TITANIUM_REFERRAL_MEMBER,
                LevelType.TITANIUM_LIFETIME_ELITE_MEMBER ->
                    R.drawable.ic_titanium_my_account_header_background_gradient_10

                LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                LevelType.AMBASSADOR_REFERRAL_MEMBER ->
                    R.drawable.ic_ambassador_my_account_header_background_gradient_10

                else ->
                    R.drawable.bg_rewards_account_level_rewards_member_10
            }

    fun String?.getAccountHubBackgroundBrush(): Brush? =
            when (this) {
                LevelType.BASIC_MRD_MEMBER,
                LevelType.BASIC_MGD_MEMBER -> Brush.linearGradient(
                        listOf(RawLoyaltyColors.member_dark, RawLoyaltyColors.member_middle, RawLoyaltyColors.member_light),
                        Offset(0f, Float.POSITIVE_INFINITY),
                        Offset(Float.POSITIVE_INFINITY, 0f)
                )

                LevelType.SILVER_LIFETIME_MEMBER,
                LevelType.SILVER_ACHIEVER_MEMBER,
                LevelType.SILVER_REFERRAL_MEMBER -> Brush.linearGradient(
                        listOf(RawLoyaltyColors.silver_dark, RawLoyaltyColors.silver_middle, RawLoyaltyColors.silver_light),
                        Offset(0f, Float.POSITIVE_INFINITY),
                        Offset(Float.POSITIVE_INFINITY, 0f)
                )

                LevelType.GOLD_LIFETIME_MEMBER,
                LevelType.GOLD_ACHIEVER_MEMBER,
                LevelType.GOLD_REFERRAL_MEMBER -> Brush.linearGradient(
                        listOf(RawLoyaltyColors.gold_dark, RawLoyaltyColors.gold_middle, RawLoyaltyColors.gold_light),
                        Offset(0f, Float.POSITIVE_INFINITY),
                        Offset(Float.POSITIVE_INFINITY, 0f)
                )

                LevelType.PLATINUM_LIFETIME_MEMBER,
                LevelType.PLATINUM_ACHIEVER_MEMBER,
                LevelType.PLATINUM_REFERRAL_MEMBER -> Brush.linearGradient(
                        listOf(RawLoyaltyColors.platinum_dark, RawLoyaltyColors.platinum_middle, RawLoyaltyColors.platinum_light),
                        Offset(0f, Float.POSITIVE_INFINITY),
                        Offset(Float.POSITIVE_INFINITY, 0f)
                )

                LevelType.TITANIUM_ACHIEVER_MEMBER,
                LevelType.TITANIUM_REFERRAL_MEMBER,
                LevelType.TITANIUM_LIFETIME_ELITE_MEMBER -> Brush.linearGradient(
                        listOf(RawLoyaltyColors.titanium_dark, RawLoyaltyColors.titanium_middle, RawLoyaltyColors.titanium_light),
                        Offset(0f, Float.POSITIVE_INFINITY),
                        Offset(Float.POSITIVE_INFINITY, 0f)
                )

                LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                LevelType.AMBASSADOR_REFERRAL_MEMBER -> Brush.linearGradient(
                        listOf(RawLoyaltyColors.ambassador_dark, RawLoyaltyColors.ambassador_middle, RawLoyaltyColors.ambassador_light),
                        Offset(0f, Float.POSITIVE_INFINITY),
                        Offset(Float.POSITIVE_INFINITY, 0f)
                )

                else -> null
            }

    fun String?.getHomeHeaderBackgroundBrush(
        isDark: Boolean = false,
        titaniumOrAmbassador: Boolean = false
    ): Brush =
        when (this) {
            LevelType.SILVER_LIFETIME_MEMBER,
            LevelType.SILVER_ACHIEVER_MEMBER,
            LevelType.SILVER_REFERRAL_MEMBER -> Brush.linearGradient(
                if (isDark && titaniumOrAmbassador.not())
                    listOf(
                        RawLoyaltyColors.silver_dark,
                        RawLoyaltyColors.silver_middle,
                        RawLoyaltyColors.silver_light
                    )
                else listOf(RawLoyaltyColors.silver_dark, RawLoyaltyColors.silver_middle),
                Offset(0f, Float.POSITIVE_INFINITY),
                Offset(Float.POSITIVE_INFINITY, 0f)
            )

            LevelType.GOLD_LIFETIME_MEMBER,
            LevelType.GOLD_ACHIEVER_MEMBER,
            LevelType.GOLD_REFERRAL_MEMBER -> Brush.linearGradient(
                if (isDark && titaniumOrAmbassador.not())
                    listOf(
                        RawLoyaltyColors.gold_dark,
                        RawLoyaltyColors.gold_middle,
                        RawLoyaltyColors.gold_light
                    )
                else listOf(RawLoyaltyColors.gold_dark, RawLoyaltyColors.gold_middle),
                Offset(0f, Float.POSITIVE_INFINITY),
                Offset(Float.POSITIVE_INFINITY, 0f)
            )

            LevelType.PLATINUM_LIFETIME_MEMBER,
            LevelType.PLATINUM_ACHIEVER_MEMBER,
            LevelType.PLATINUM_REFERRAL_MEMBER -> Brush.linearGradient(
                if (isDark && titaniumOrAmbassador.not())
                    listOf(
                        RawLoyaltyColors.platinum_dark,
                        RawLoyaltyColors.platinum_middle,
                        RawLoyaltyColors.platinum_light
                    )
                else listOf(RawLoyaltyColors.platinum_dark, RawLoyaltyColors.platinum_middle),
                Offset(0f, Float.POSITIVE_INFINITY),
                Offset(Float.POSITIVE_INFINITY, 0f)
            )

            LevelType.TITANIUM_ACHIEVER_MEMBER,
            LevelType.TITANIUM_REFERRAL_MEMBER,
            LevelType.TITANIUM_LIFETIME_ELITE_MEMBER -> Brush.linearGradient(
                listOf(RawLoyaltyColors.titanium_dark, RawLoyaltyColors.titanium_middle),
                Offset(0f, Float.POSITIVE_INFINITY),
                Offset(Float.POSITIVE_INFINITY, 0f)
            )

            LevelType.AMBASSADOR_ACHIEVER_MEMBER,
            LevelType.AMBASSADOR_REFERRAL_MEMBER -> Brush.linearGradient(
                listOf(RawLoyaltyColors.ambassador_dark, RawLoyaltyColors.ambassador_middle),
                Offset(0f, Float.POSITIVE_INFINITY),
                Offset(Float.POSITIVE_INFINITY, 0f)
            )

            else -> Brush.linearGradient(
                if (isDark && titaniumOrAmbassador.not())
                    listOf(
                        RawLoyaltyColors.member_dark,
                        RawLoyaltyColors.member_middle,
                        RawLoyaltyColors.member_light
                    )
                else listOf(RawLoyaltyColors.member_dark, RawLoyaltyColors.member_middle),
                Offset(0f, Float.POSITIVE_INFINITY),
                Offset(Float.POSITIVE_INFINITY, 0f)
            )
        }

    /**
     * @return The rewards level drawable resource id used for the header on the Home screen
     */
    @DrawableRes
    fun getHomeHeaderBackgroundDrawable(levelType: String?): Int =
            when (levelType) {
                LevelType.BASIC_MRD_MEMBER,
                LevelType.BASIC_MGD_MEMBER ->
                    R.drawable.bg_home_header_member_10

                LevelType.SILVER_LIFETIME_MEMBER,
                LevelType.SILVER_ACHIEVER_MEMBER,
                LevelType.SILVER_REFERRAL_MEMBER ->
                    R.drawable.bg_home_header_silver_10

                LevelType.GOLD_LIFETIME_MEMBER,
                LevelType.GOLD_ACHIEVER_MEMBER,
                LevelType.GOLD_REFERRAL_MEMBER ->
                    R.drawable.bg_home_header_gold_10

                LevelType.PLATINUM_LIFETIME_MEMBER,
                LevelType.PLATINUM_ACHIEVER_MEMBER,
                LevelType.PLATINUM_REFERRAL_MEMBER ->
                    R.drawable.bg_home_header_platinum_10

                LevelType.TITANIUM_ACHIEVER_MEMBER,
                LevelType.TITANIUM_REFERRAL_MEMBER,
                LevelType.TITANIUM_LIFETIME_ELITE_MEMBER ->
                    R.drawable.bg_home_header_titanium_10

                LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                LevelType.AMBASSADOR_REFERRAL_MEMBER ->
                    R.drawable.bg_home_header_ambassador_10

                else ->
                    R.drawable.bg_home_header_member_10
            }

    /**
     * @return The rewards level drawable resource id used for the header on the Home screen
     */
    fun getHomeHeaderBackgroundComposeBrush(levelType: String?): Brush =
            when (levelType) {
                LevelType.SILVER_LIFETIME_MEMBER,
                LevelType.SILVER_ACHIEVER_MEMBER,
                LevelType.SILVER_REFERRAL_MEMBER -> Brush.linearGradient(
                        listOf(RawLoyaltyColors.silver_dark, RawLoyaltyColors.silver_middle),
                        Offset(0f, Float.POSITIVE_INFINITY),
                        Offset(Float.POSITIVE_INFINITY, 0f)
                )

                LevelType.GOLD_LIFETIME_MEMBER,
                LevelType.GOLD_ACHIEVER_MEMBER,
                LevelType.GOLD_REFERRAL_MEMBER -> Brush.linearGradient(
                        listOf(RawLoyaltyColors.gold_dark, RawLoyaltyColors.gold_middle),
                        Offset(0f, Float.POSITIVE_INFINITY),
                        Offset(Float.POSITIVE_INFINITY, 0f)
                )

                LevelType.PLATINUM_LIFETIME_MEMBER,
                LevelType.PLATINUM_ACHIEVER_MEMBER,
                LevelType.PLATINUM_REFERRAL_MEMBER -> Brush.linearGradient(
                        listOf(RawLoyaltyColors.platinum_dark, RawLoyaltyColors.platinum_middle),
                        Offset(0f, Float.POSITIVE_INFINITY),
                        Offset(Float.POSITIVE_INFINITY, 0f)
                )

                LevelType.TITANIUM_ACHIEVER_MEMBER,
                LevelType.TITANIUM_REFERRAL_MEMBER,
                LevelType.TITANIUM_LIFETIME_ELITE_MEMBER -> Brush.linearGradient(
                        listOf(RawLoyaltyColors.titanium_dark, RawLoyaltyColors.titanium_middle),
                        Offset(0f, Float.POSITIVE_INFINITY),
                        Offset(Float.POSITIVE_INFINITY, 0f)
                )

                LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                LevelType.AMBASSADOR_REFERRAL_MEMBER -> Brush.linearGradient(
                        listOf(RawLoyaltyColors.ambassador_dark, RawLoyaltyColors.ambassador_middle),
                        Offset(0f, Float.POSITIVE_INFINITY),
                        Offset(Float.POSITIVE_INFINITY, 0f)
                )

                else -> Brush.linearGradient(
                        listOf(RawLoyaltyColors.member_dark, RawLoyaltyColors.member_middle),
                        Offset(0f, Float.POSITIVE_INFINITY),
                        Offset(Float.POSITIVE_INFINITY, 0f)
                )
            }

    fun getAnnualEliteRewardLevelTypeImageRes(levelType: String): Int =

            when (levelType) {
                LevelType.SILVER_LIFETIME_MEMBER,
                LevelType.SILVER_ACHIEVER_MEMBER,
                LevelType.SILVER_REFERRAL_MEMBER -> R.drawable.bg_annual_elite_rewards_level_silver_10

                LevelType.GOLD_LIFETIME_MEMBER,
                LevelType.GOLD_ACHIEVER_MEMBER,
                LevelType.GOLD_REFERRAL_MEMBER -> R.drawable.bg_annual_elite_rewards_level_gold_10

                LevelType.PLATINUM_LIFETIME_MEMBER,
                LevelType.PLATINUM_ACHIEVER_MEMBER,
                LevelType.PLATINUM_REFERRAL_MEMBER -> R.drawable.bg_annual_elite_rewards_level_platinum_10

                LevelType.TITANIUM_ACHIEVER_MEMBER,
                LevelType.TITANIUM_REFERRAL_MEMBER,
                LevelType.TITANIUM_LIFETIME_ELITE_MEMBER -> R.drawable.bg_annual_elite_rewards_level_titanium_10

                LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                LevelType.AMBASSADOR_REFERRAL_MEMBER -> R.drawable.bg_annual_elite_rewards_level_ambassador_10

                else -> R.drawable.bg_annual_elite_rewards_level_member_10
            }

    fun getRewardsLevel(currentLevel: String?): RewardsLevels {
        return when (currentLevel) {
            LevelType.BASIC_MRD_MEMBER,
            LevelType.BASIC_MGD_MEMBER -> RewardsLevels.BASIC

            LevelType.SILVER_LIFETIME_MEMBER,
            LevelType.SILVER_ACHIEVER_MEMBER,
            LevelType.SILVER_REFERRAL_MEMBER -> RewardsLevels.SILVER

            LevelType.GOLD_LIFETIME_MEMBER,
            LevelType.GOLD_ACHIEVER_MEMBER,
            LevelType.GOLD_REFERRAL_MEMBER -> RewardsLevels.GOLD

            LevelType.PLATINUM_LIFETIME_MEMBER,
            LevelType.PLATINUM_ACHIEVER_MEMBER,
            LevelType.PLATINUM_REFERRAL_MEMBER -> RewardsLevels.PLATINUM

            LevelType.TITANIUM_ACHIEVER_MEMBER,
            LevelType.TITANIUM_REFERRAL_MEMBER,
            LevelType.TITANIUM_LIFETIME_ELITE_MEMBER -> RewardsLevels.TITANIUM

            LevelType.AMBASSADOR_ACHIEVER_MEMBER,
            LevelType.AMBASSADOR_REFERRAL_MEMBER -> RewardsLevels.AMBASSADOR

            else -> RewardsLevels.BASIC
        }
    }

    fun LevelDescription.getRewardsLevel(currentLevel: String): RewardsLevels {
        return when (currentLevel.lowercase()) {
            this.BASIC.lowercase() -> RewardsLevels.BASIC

            this.SILVER.lowercase() -> RewardsLevels.SILVER

            this.GOLD.lowercase() -> RewardsLevels.GOLD

            this.PLATINUM.lowercase() -> RewardsLevels.PLATINUM

            this.TITANIUM.lowercase() -> RewardsLevels.TITANIUM

            this.AMBASSADOR.lowercase() -> RewardsLevels.AMBASSADOR

            else -> RewardsLevels.BASIC
        }
    }

    /**
     * Returns the achieve level type of the given reward level.
     *
     * This should not be used if you expect lifetime or referral level type.
     *
     * @return the achieve level type
     */
    fun RewardsLevels.toLevelType(): String {
        return when (this.name) {
            RewardsLevels.BASIC.name -> LevelType.BASIC_MRD_MEMBER
            RewardsLevels.SILVER.name -> LevelType.SILVER_ACHIEVER_MEMBER
            RewardsLevels.GOLD.name -> LevelType.GOLD_ACHIEVER_MEMBER
            RewardsLevels.PLATINUM.name -> LevelType.PLATINUM_ACHIEVER_MEMBER
            RewardsLevels.TITANIUM.name -> LevelType.TITANIUM_ACHIEVER_MEMBER
            RewardsLevels.AMBASSADOR.name -> LevelType.AMBASSADOR_ACHIEVER_MEMBER
            else -> LevelType.BASIC_MRD_MEMBER
        }
    }

    /**
     * Returns the next level from the given level.
     *
     * @return the next level. If given level is Ambassador, null.
     */
    fun RewardsLevels.toNextLevel(): RewardsLevels? {
        return when (this.name) {
            RewardsLevels.BASIC.name -> RewardsLevels.SILVER
            RewardsLevels.SILVER.name -> RewardsLevels.GOLD
            RewardsLevels.GOLD.name -> RewardsLevels.PLATINUM
            RewardsLevels.PLATINUM.name -> RewardsLevels.TITANIUM
            RewardsLevels.TITANIUM.name -> RewardsLevels.AMBASSADOR
            RewardsLevels.AMBASSADOR.name -> null
            else -> null
        }
    }

    /**
     * Returns Reward Account Share Card drawable based on Rewards level
     */
    @DrawableRes
    fun String?.getAccountShareCardDrawable(): Int =
            when (this) {
                LevelType.BASIC_MRD_MEMBER,
                LevelType.BASIC_MGD_MEMBER ->
                    R.drawable.ic_account_sharing_card_basic_10

                LevelType.SILVER_LIFETIME_MEMBER,
                LevelType.SILVER_ACHIEVER_MEMBER,
                LevelType.SILVER_REFERRAL_MEMBER ->
                    R.drawable.ic_account_sharing_card_silver_10

                LevelType.GOLD_LIFETIME_MEMBER,
                LevelType.GOLD_ACHIEVER_MEMBER,
                LevelType.GOLD_REFERRAL_MEMBER ->
                    R.drawable.ic_account_sharing_card_gold_10

                LevelType.PLATINUM_LIFETIME_MEMBER,
                LevelType.PLATINUM_ACHIEVER_MEMBER,
                LevelType.PLATINUM_REFERRAL_MEMBER ->
                    R.drawable.ic_account_sharing_card_platinum_10

                LevelType.TITANIUM_ACHIEVER_MEMBER,
                LevelType.TITANIUM_REFERRAL_MEMBER,
                LevelType.TITANIUM_LIFETIME_ELITE_MEMBER ->
                    R.drawable.ic_account_sharing_card_titanium_10

                LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                LevelType.AMBASSADOR_REFERRAL_MEMBER ->
                    R.drawable.ic_account_sharing_card_ambassador_10

                else ->
                    R.drawable.ic_account_sharing_card_basic_10
            }

    /**
     * Returns celebratory moments Share Card background drawable based on Rewards level
     */
    fun getCelebratoryShareCardDrawable(rewardsLevel: RewardsLevels) =
            when (rewardsLevel) {
                RewardsLevels.SILVER -> {
                    R.drawable.ic_card_silver_celebration_10
                }

                RewardsLevels.GOLD -> {
                    R.drawable.ic_card_gold_celebration_10
                }

                RewardsLevels.PLATINUM -> {
                    R.drawable.ic_card_platinum_celebration_10
                }

                RewardsLevels.TITANIUM -> {
                    R.drawable.ic_card_titanium_celebration_10
                }

                RewardsLevels.AMBASSADOR -> {
                    R.drawable.ic_card_ambassador_celebration_10
                }

                else -> R.drawable.ic_card_basic_celebration_10
            }

    /** Returns the Drawable resource based on Current Level Type */
    fun getBirthdayDrawable(currentLevelType: String): Int =
            when (currentLevelType) {
                LevelType.SILVER_LIFETIME_MEMBER,
                LevelType.SILVER_ACHIEVER_MEMBER,
                LevelType.SILVER_REFERRAL_MEMBER -> R.drawable.bg_birthday_celebration_silver_10

                LevelType.GOLD_LIFETIME_MEMBER,
                LevelType.GOLD_ACHIEVER_MEMBER,
                LevelType.GOLD_REFERRAL_MEMBER -> R.drawable.bg_birthday_celebration_gold_10

                LevelType.PLATINUM_LIFETIME_MEMBER,
                LevelType.PLATINUM_ACHIEVER_MEMBER,
                LevelType.PLATINUM_REFERRAL_MEMBER -> R.drawable.bg_birthday_celebration_platinum_10

                LevelType.TITANIUM_ACHIEVER_MEMBER,
                LevelType.TITANIUM_REFERRAL_MEMBER,
                LevelType.TITANIUM_LIFETIME_ELITE_MEMBER -> R.drawable.bg_birthday_celebration_titanium_10

                LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                LevelType.AMBASSADOR_REFERRAL_MEMBER -> R.drawable.bg_birthday_celebration_ambassador_10

                else -> R.drawable.bg_birthday_celebration_member_10
            }

    fun LevelType.getMemberIconBackgroundDrawable(currentLevelType: String): Int =
            when (currentLevelType) {
                SILVER_LIFETIME_MEMBER,
                SILVER_ACHIEVER_MEMBER,
                SILVER_REFERRAL_MEMBER -> R.drawable.ic_member_silver_10

                GOLD_LIFETIME_MEMBER,
                GOLD_ACHIEVER_MEMBER,
                GOLD_REFERRAL_MEMBER -> R.drawable.ic_member_gold_10

                PLATINUM_LIFETIME_MEMBER,
                PLATINUM_ACHIEVER_MEMBER,
                PLATINUM_REFERRAL_MEMBER -> R.drawable.ic_member_platinum_10

                TITANIUM_ACHIEVER_MEMBER,
                TITANIUM_REFERRAL_MEMBER,
                TITANIUM_LIFETIME_ELITE_MEMBER -> R.drawable.ic_member_titanium_10

                AMBASSADOR_ACHIEVER_MEMBER,
                AMBASSADOR_REFERRAL_MEMBER -> R.drawable.ic_member_ambassador_10

                else -> R.drawable.ic_member_10
            }

    /**
     * This method returns the Text color based on the Level Type.
     *
     * @return Returns the integer value for text color based on member level
     */
    fun String?.getRewardsTextColor(): Int {
        return when (this) {
            LevelType.BASIC_MRD_MEMBER,
            LevelType.BASIC_MGD_MEMBER -> {
                if (MainApplication.getInstance().applicationContext.isDarkModeEnabled()) {
                    R.color.neutral_10
                } else {
                    R.color.neutral_00
                }
            }

            else -> {
                R.color.neutral_10
            }
        }
    }

    @Composable
    fun String?.getRewardsTextComposeColor(): Color {
        return if (this in listOf(
                    LevelType.BASIC_MRD_MEMBER, LevelType.BASIC_MGD_MEMBER
            ) && !BonvoyTheme.darkTheme
        ) {
            StaticBonvoyColors.neutral_00
        } else {
            StaticBonvoyColors.neutral_10
        }
    }

    /**
     * This function sets the value to determine if the customer has
     * achieved lifetime status
     */
    fun isLifeTimeAchieved(eliteLifetimeCode: String): Boolean =
            eliteLifetimeCode == LevelType.SILVER_LIFETIME_MEMBER ||
                    eliteLifetimeCode == LevelType.GOLD_LIFETIME_MEMBER ||
                    eliteLifetimeCode == LevelType.PLATINUM_LIFETIME_MEMBER ||
                    eliteLifetimeCode == LevelType.TITANIUM_LIFETIME_ELITE_MEMBER

    /**
     * Checks if the customer has been downgraded or not
     * @param code the code for downgrading user, empty if user has not been downgraded
     * @return true if code exists within downgrade codes, else false
     */
    fun isUserLevelDowngraded(code: String): Boolean = memberDowngradeCodes.contains(code)

    /**
     * This function sets the value to determine if the customer is an
     * Titanium
     */
    fun isTitanium(currentLevelType: String?): Boolean =
            currentLevelType == LevelType.TITANIUM_ACHIEVER_MEMBER ||
                    currentLevelType == LevelType.TITANIUM_REFERRAL_MEMBER ||
                    currentLevelType == LevelType.TITANIUM_LIFETIME_ELITE_MEMBER

    /**
     * This function sets the value to determine if the customer is an
     * Ambassador
     */
    fun isAmbassador(currentLevelType: String?) =
            currentLevelType == LevelType.AMBASSADOR_ACHIEVER_MEMBER ||
                    currentLevelType == LevelType.AMBASSADOR_REFERRAL_MEMBER

    /**
     * This function checks is user lifetime level reached
     */
    fun isLifetime(currentLevelType: String?): Boolean =
            currentLevelType == LevelType.SILVER_LIFETIME_MEMBER ||
                    currentLevelType == LevelType.GOLD_LIFETIME_MEMBER ||
                    currentLevelType == LevelType.PLATINUM_LIFETIME_MEMBER ||
                    currentLevelType == LevelType.TITANIUM_LIFETIME_ELITE_MEMBER

    /**
     * Returns true if the member's current level and elite lifetime are the same tier.
     *
     * Example #1: if the user is a Silver member and a Silver lifetime member, return true.
     *
     * Example #2: If the user is a Gold member and a Silver liftime member, return false.
     *
     * @param currentLevelType the member's current level
     * @param eliteLifetimeCode the member's elite lifetime level
     *
     * @return true if current level and elite lifetime level are the same tier
     */
    fun isSameLevelAndLifetimeStatus(currentLevelType: String, eliteLifetimeCode: String): Boolean {
        val currentLevel = getRewardsLevel(currentLevelType)
        return (currentLevel == RewardsLevels.SILVER && eliteLifetimeCode == LevelType.SILVER_LIFETIME_MEMBER) ||
                (currentLevel == RewardsLevels.GOLD && eliteLifetimeCode == LevelType.GOLD_LIFETIME_MEMBER) ||
                (currentLevel == RewardsLevels.PLATINUM && eliteLifetimeCode == LevelType.PLATINUM_LIFETIME_MEMBER) ||
                (currentLevel == RewardsLevels.TITANIUM && eliteLifetimeCode == LevelType.TITANIUM_LIFETIME_ELITE_MEMBER)
    }

    /**
     * This function returns the Elite Level String for the levelType
     *
     * @param contentResolver - MRTContentResolver
     * @param levelType - LevelType
     * @return - Elite Level String
     */
    @Deprecated("This function is deprecated, use nameForCurrentRewardsLevel instead")
    fun getNameForCurrentRewardsLevel(
            contentResolver: MRTContentResolver,
            levelType: String?,
            locale: Locale? = null
    ): String {
        val resourceId: Int = when (levelType) {
            LevelType.AMBASSADOR_ACHIEVER_MEMBER,
            LevelType.AMBASSADOR_REFERRAL_MEMBER -> R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_AMBASSADOR_MEMBER_TITLE_MI

            LevelType.TITANIUM_ACHIEVER_MEMBER,
            LevelType.TITANIUM_REFERRAL_MEMBER,
            LevelType.TITANIUM_LIFETIME_ELITE_MEMBER -> R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_MEMBER_TITLE_MI

            LevelType.PLATINUM_LIFETIME_MEMBER,
            LevelType.PLATINUM_ACHIEVER_MEMBER,
            LevelType.PLATINUM_REFERRAL_MEMBER -> R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_ELITE_MEMBER_TITLE_MI

            LevelType.GOLD_LIFETIME_MEMBER,
            LevelType.GOLD_ACHIEVER_MEMBER,
            LevelType.GOLD_REFERRAL_MEMBER -> R.string.ABOUT_REWARDS_BENEFITS_REWARDS_GOLD_ELITE_MEMBER_TITLE_MI

            LevelType.SILVER_LIFETIME_MEMBER,
            LevelType.SILVER_ACHIEVER_MEMBER,
            LevelType.SILVER_REFERRAL_MEMBER -> R.string.ABOUT_REWARDS_BENEFITS_REWARDS_SILVER_ELITE_MEMBER_TITLE_MI

            LevelType.BASIC_MRD_MEMBER,
            LevelType.BASIC_MGD_MEMBER -> R.string.ABOUT_REWARDS_BENEFITS_REWARDS_MEMBER_TITLE_MI

            else -> R.string.ABOUT_REWARDS_BENEFITS_REWARDS_MEMBER_TITLE_MI
        }
        locale?.let {
            return contentResolver.getString(resourceId, locale)
        } ?: return contentResolver.getString(resourceId)
    }

    @StringRes
    fun nameForCurrentRewardsLevel(levelType: String?): Int = when (levelType) {
        LevelType.AMBASSADOR_ACHIEVER_MEMBER,
        LevelType.AMBASSADOR_REFERRAL_MEMBER -> R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_AMBASSADOR_MEMBER_TITLE_MI

        LevelType.TITANIUM_ACHIEVER_MEMBER,
        LevelType.TITANIUM_REFERRAL_MEMBER,
        LevelType.TITANIUM_LIFETIME_ELITE_MEMBER -> R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_MEMBER_TITLE_MI

        LevelType.PLATINUM_LIFETIME_MEMBER,
        LevelType.PLATINUM_ACHIEVER_MEMBER,
        LevelType.PLATINUM_REFERRAL_MEMBER -> R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_ELITE_MEMBER_TITLE_MI

        LevelType.GOLD_LIFETIME_MEMBER,
        LevelType.GOLD_ACHIEVER_MEMBER,
        LevelType.GOLD_REFERRAL_MEMBER -> R.string.ABOUT_REWARDS_BENEFITS_REWARDS_GOLD_ELITE_MEMBER_TITLE_MI

        LevelType.SILVER_LIFETIME_MEMBER,
        LevelType.SILVER_ACHIEVER_MEMBER,
        LevelType.SILVER_REFERRAL_MEMBER -> R.string.ABOUT_REWARDS_BENEFITS_REWARDS_SILVER_ELITE_MEMBER_TITLE_MI

        LevelType.BASIC_MRD_MEMBER,
        LevelType.BASIC_MGD_MEMBER -> R.string.ABOUT_REWARDS_BENEFITS_REWARDS_MEMBER_TITLE_MI

        else -> R.string.ABOUT_REWARDS_BENEFITS_REWARDS_MEMBER_TITLE_MI
    }

    fun getChineseDescriptionByRewardsLevel(levelType: String?): String = when (levelType) {
        LevelType.AMBASSADOR_ACHIEVER_MEMBER,
        LevelType.AMBASSADOR_REFERRAL_MEMBER -> "尊贵大使会员"

        LevelType.TITANIUM_ACHIEVER_MEMBER,
        LevelType.TITANIUM_REFERRAL_MEMBER,
        LevelType.TITANIUM_LIFETIME_ELITE_MEMBER -> "尊贵钛金卡会员"

        LevelType.PLATINUM_LIFETIME_MEMBER,
        LevelType.PLATINUM_ACHIEVER_MEMBER,
        LevelType.PLATINUM_REFERRAL_MEMBER -> "尊贵白金卡会员"

        LevelType.GOLD_LIFETIME_MEMBER,
        LevelType.GOLD_ACHIEVER_MEMBER,
        LevelType.GOLD_REFERRAL_MEMBER -> "尊贵金卡会员"

        LevelType.SILVER_LIFETIME_MEMBER,
        LevelType.SILVER_ACHIEVER_MEMBER,
        LevelType.SILVER_REFERRAL_MEMBER -> "尊贵银卡会员"

        LevelType.BASIC_MRD_MEMBER,
        LevelType.BASIC_MGD_MEMBER -> "会员"

        else -> "会员"
    }

    /**
     * This function return the Member Benefits URL based on rewards
     * current level type
     *
     * @param currentLevelType: rewards current level type
     */
    fun getMemberBenefitsRewardLevelTypeKey(currentLevelType: String?): String =

            when (currentLevelType) {
                LevelType.BASIC_MRD_MEMBER,
                LevelType.BASIC_MGD_MEMBER -> {
                    ConfigModelKeys.KEY_LINK_MEMBER_BENEFITS_REWARDS_URL
                }

                LevelType.SILVER_LIFETIME_MEMBER,
                LevelType.SILVER_ACHIEVER_MEMBER,
                LevelType.SILVER_REFERRAL_MEMBER -> {
                    ConfigModelKeys.KEY_LINK_MEMBER_BENEFITS_SILVER_ELITE_URL
                }

                LevelType.GOLD_LIFETIME_MEMBER,
                LevelType.GOLD_ACHIEVER_MEMBER,
                LevelType.GOLD_REFERRAL_MEMBER -> {
                    ConfigModelKeys.KEY_LINK_MEMBER_BENEFITS_GOLD_ELITE_URL
                }

                LevelType.PLATINUM_LIFETIME_MEMBER,
                LevelType.PLATINUM_ACHIEVER_MEMBER,
                LevelType.PLATINUM_REFERRAL_MEMBER -> {
                    ConfigModelKeys.KEY_LINK_MEMBER_BENEFITS_PLATINUM_ELITE_URL
                }

                LevelType.TITANIUM_ACHIEVER_MEMBER,
                LevelType.TITANIUM_REFERRAL_MEMBER -> {
                    ConfigModelKeys.KEY_LINK_MEMBER_BENEFITS_PLATINUM_PREMIER_ELITE_URL
                }

                LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                LevelType.AMBASSADOR_REFERRAL_MEMBER -> {
                    ConfigModelKeys.KEY_LINK_MEMBER_BENEFITS_PLATINUM_ELITE_AMBASSADOR_URL
                }

                LevelType.TITANIUM_LIFETIME_ELITE_MEMBER -> {
                    ConfigModelKeys.KEY_LINK_MEMBER_BENEFITS_LIFETIME_STATUS_URL
                }

                else -> ConfigModelKeys.KEY_LINK_MEMBER_BENEFITS_REWARDS_URL
            }

    /**
     * This function check if user is renewing the current level
     *
     * @param eliteNightsToRenewCurrentCount Nights to renew Current
     *     Level
     * @param currentRewardsLevel current reward level description
     * @param currentRewardsLevelType current reward level type
     * @param revenueSpent revenue spent
     * @param revenueToBeSpentValue list of revenue to be spent for different level
     */
    fun isRenewingCurrentLevel(
            eliteNightsToRenewCurrentCount: Int,
            currentRewardsLevel: String,
            currentRewardsLevelType: String,
            revenueSpent: Int,
            revenueToBeSpentValue: List<String>,
    ): Boolean {
        val qualifiedAmount = getTotalQualifiedSpendAmount(
                revenueToBeSpentValue,
                getRewardsLevel(currentRewardsLevelType)
        ).getOrDefault(0)
        val nightsToRenewToBeAchieved =
                eliteNightsToRenewCurrentCount > 0 && currentRewardsLevel.isNotEmpty()
        return if (qualifiedAmount > 0) {
            revenueSpent < qualifiedAmount || nightsToRenewToBeAchieved
        } else {
            nightsToRenewToBeAchieved
        }
    }

    fun isBasicMember(currentLevelCode: String) = currentLevelCode == LevelCode.BASIC

    fun isGoldMember(currentLevelCode: String) = currentLevelCode == LevelCode.GOLD

    fun isPlatinumMember(currentLevelCode: String) = currentLevelCode == LevelCode.PLATINUM

    fun isEliteMember(currentLevelCode: String) = isGoldMember(
            currentLevelCode
    ) || isPlatinumMember(currentLevelCode)

    /**
     * Below function informs whether should we display the revenue
     * count, criteria is current level should be titanium or ambassador or platinum or gold
     * and revenue with the total revenue is displayed
     *
     * @param levelType - check the current level type and see if this
     *     level is eligible for revenue to be displayed
     */
    fun isTotalQualifiedSpendTextVisible(
            levelType: String,
            isUnitedSpendTrackerEnabled: Boolean
    ): Boolean =
            if (isUnitedSpendTrackerEnabled) {
                isTotalQualifiedSpendTextVisibleForUnitedSpendTracker(levelType)
            } else {
                isTotalQualifiedSpendTextVisible(levelType)
            }

    private fun isTotalQualifiedSpendTextVisibleForUnitedSpendTracker(levelType: String): Boolean {
        return levelType == LevelType.TITANIUM_ACHIEVER_MEMBER ||
                levelType == LevelType.TITANIUM_REFERRAL_MEMBER ||
                levelType == LevelType.TITANIUM_LIFETIME_ELITE_MEMBER ||
                levelType == LevelType.AMBASSADOR_ACHIEVER_MEMBER ||
                levelType == LevelType.AMBASSADOR_REFERRAL_MEMBER ||
                levelType == LevelType.PLATINUM_LIFETIME_MEMBER ||
                levelType == LevelType.PLATINUM_ACHIEVER_MEMBER ||
                levelType == LevelType.PLATINUM_REFERRAL_MEMBER ||
                levelType == LevelType.GOLD_LIFETIME_MEMBER ||
                levelType == LevelType.GOLD_ACHIEVER_MEMBER ||
                levelType == LevelType.GOLD_REFERRAL_MEMBER
    }

    private fun isTotalQualifiedSpendTextVisible(levelType: String): Boolean {
        return levelType == LevelType.TITANIUM_ACHIEVER_MEMBER ||
                levelType == LevelType.TITANIUM_REFERRAL_MEMBER ||
                levelType == LevelType.TITANIUM_LIFETIME_ELITE_MEMBER ||
                levelType == LevelType.AMBASSADOR_ACHIEVER_MEMBER ||
                levelType == LevelType.AMBASSADOR_REFERRAL_MEMBER
    }

    /**
     * This method returns the Spend amount limit based on the renewal level.
     * Currently for all other levels the spend limit is 0
     * except for Titanium and Ambassador.
     *
     * @param revenueLimitsToBeSpent List of spendLimit for all levelTypes
     * @param rewardsLevel RewardsLevel
     *
     * @return Int Limit based on the rewardsLevel
     */
    fun getTotalQualifiedSpendAmount(
            revenueLimitsToBeSpent: List<String>,
            rewardsLevel: RewardsLevels
    ): Int? {
        if (revenueLimitsToBeSpent.isEmpty()) {
            return 0
        }
        // Qualified spend to achieve Silver, Gold, Platinum, Titanium, Ambassador
        //"RewardsAccountRequiredLevelRevenue": "0,0,0,0,20000",
        return when (rewardsLevel) {
            RewardsLevels.SILVER -> {
                revenueLimitsToBeSpent.getOrNull(RewardsLevels.SILVER.ordinal - 1)?.toInt()
            }

            RewardsLevels.GOLD -> {
                revenueLimitsToBeSpent.getOrNull(RewardsLevels.GOLD.ordinal - 1)?.toInt()
            }

            RewardsLevels.PLATINUM -> {
                revenueLimitsToBeSpent.getOrNull(RewardsLevels.PLATINUM.ordinal - 1)?.toInt()
            }

            RewardsLevels.TITANIUM -> {
                revenueLimitsToBeSpent.getOrNull(RewardsLevels.TITANIUM.ordinal - 1)?.toInt()
            }

            RewardsLevels.AMBASSADOR -> {
                revenueLimitsToBeSpent.getOrNull(RewardsLevels.AMBASSADOR.ordinal - 1)?.toInt()
            }

            else -> revenueLimitsToBeSpent.getOrNull(RewardsLevels.SILVER.ordinal - 1)?.toInt()
        }
    }

    /**
     * Returns the Rewards level description based on level type. This is exclusively used by Medallia
     */
    fun String?.getRewardLevelDescription(): String = when (this) {
        LevelType.AMBASSADOR_ACHIEVER_MEMBER,
        LevelType.AMBASSADOR_REFERRAL_MEMBER -> LevelDescription.AMBASSADOR

        LevelType.TITANIUM_ACHIEVER_MEMBER,
        LevelType.TITANIUM_REFERRAL_MEMBER,
        LevelType.TITANIUM_LIFETIME_ELITE_MEMBER -> LevelDescription.TITANIUM

        LevelType.PLATINUM_LIFETIME_MEMBER,
        LevelType.PLATINUM_ACHIEVER_MEMBER,
        LevelType.PLATINUM_REFERRAL_MEMBER -> LevelDescription.PLATINUM

        LevelType.GOLD_LIFETIME_MEMBER,
        LevelType.GOLD_ACHIEVER_MEMBER,
        LevelType.GOLD_REFERRAL_MEMBER -> LevelDescription.GOLD

        LevelType.SILVER_LIFETIME_MEMBER,
        LevelType.SILVER_ACHIEVER_MEMBER,
        LevelType.SILVER_REFERRAL_MEMBER -> LevelDescription.SILVER

        LevelType.BASIC_MRD_MEMBER,
        LevelType.BASIC_MGD_MEMBER -> LevelDescription.BASIC

        else -> {
            LevelDescription.BASIC
        }
    }

    /**
     * Returns the drawable with checkmark and elite level color  based on level type
     */
    fun String?.getCheckMarkDrawable(): Int = when (this) {
        LevelType.SILVER_LIFETIME_MEMBER,
        LevelType.SILVER_ACHIEVER_MEMBER,
        LevelType.SILVER_REFERRAL_MEMBER ->
            R.drawable.ic_arc_check_silver_10

        LevelType.GOLD_LIFETIME_MEMBER,
        LevelType.GOLD_ACHIEVER_MEMBER,
        LevelType.GOLD_REFERRAL_MEMBER ->
            R.drawable.ic_arc_check_gold_10

        LevelType.PLATINUM_LIFETIME_MEMBER,
        LevelType.PLATINUM_ACHIEVER_MEMBER,
        LevelType.PLATINUM_REFERRAL_MEMBER ->
            R.drawable.ic_arc_check_platinum_10

        LevelType.TITANIUM_ACHIEVER_MEMBER,
        LevelType.TITANIUM_REFERRAL_MEMBER,
        LevelType.TITANIUM_LIFETIME_ELITE_MEMBER ->
            R.drawable.ic_arc_check_titanium_10

        LevelType.AMBASSADOR_ACHIEVER_MEMBER,
        LevelType.AMBASSADOR_REFERRAL_MEMBER ->
            R.drawable.ic_arc_check_ambassador_10

        else ->
            R.drawable.ic_arc_check_member_10
    }

    /**
     * Returns the Rewards level color resource id used for the loyalty ribbon
     * on the CoBrand credit card loyalty offer item
     */
    fun String?.getCoBrandLoyaltyOfferColor(): Int = when (this) {
        LevelType.SILVER_LIFETIME_MEMBER,
        LevelType.SILVER_ACHIEVER_MEMBER,
        LevelType.SILVER_REFERRAL_MEMBER ->
            R.color.silver_middle

        LevelType.GOLD_LIFETIME_MEMBER,
        LevelType.GOLD_ACHIEVER_MEMBER,
        LevelType.GOLD_REFERRAL_MEMBER ->
            R.color.gold_middle

        LevelType.PLATINUM_LIFETIME_MEMBER,
        LevelType.PLATINUM_ACHIEVER_MEMBER,
        LevelType.PLATINUM_REFERRAL_MEMBER ->
            R.color.platinum_middle

        LevelType.TITANIUM_ACHIEVER_MEMBER,
        LevelType.TITANIUM_REFERRAL_MEMBER,
        LevelType.TITANIUM_LIFETIME_ELITE_MEMBER ->
            R.color.titanium_middle

        LevelType.AMBASSADOR_ACHIEVER_MEMBER,
        LevelType.AMBASSADOR_REFERRAL_MEMBER ->
            R.color.ambassador_middle

        else ->
            R.color.member_middle
    }

    /**
     * Returns the Rewards level compose color resource id used for the loyalty ribbon
     * on the CoBrand credit card loyalty offer item
     */
    fun String?.getCoBrandLoyaltyOfferComposeColor(): Color = when (this) {
        LevelType.SILVER_LIFETIME_MEMBER,
        LevelType.SILVER_ACHIEVER_MEMBER,
        LevelType.SILVER_REFERRAL_MEMBER ->
            RawLoyaltyColors.silver_middle

        LevelType.GOLD_LIFETIME_MEMBER,
        LevelType.GOLD_ACHIEVER_MEMBER,
        LevelType.GOLD_REFERRAL_MEMBER ->
            RawLoyaltyColors.gold_middle

        LevelType.PLATINUM_LIFETIME_MEMBER,
        LevelType.PLATINUM_ACHIEVER_MEMBER,
        LevelType.PLATINUM_REFERRAL_MEMBER ->
            RawLoyaltyColors.platinum_middle

        LevelType.TITANIUM_ACHIEVER_MEMBER,
        LevelType.TITANIUM_REFERRAL_MEMBER,
        LevelType.TITANIUM_LIFETIME_ELITE_MEMBER ->
            RawLoyaltyColors.titanium_middle

        LevelType.AMBASSADOR_ACHIEVER_MEMBER,
        LevelType.AMBASSADOR_REFERRAL_MEMBER ->
            RawLoyaltyColors.ambassador_middle

        else ->
            RawLoyaltyColors.member_middle
    }

    /**
     * This method return true if User has already achieved LifeTime of the elite level,
     * and current elite level is achiever or referral type of same elite level, returns false
     * other wise.
     */

    fun isAlreadyRenewed(
            currentLifetimeLevelCode: String,
            currentEliteLevelTypeCode: String
    ): Boolean {
        return isAlreadySilverEliteRenewed(currentLifetimeLevelCode, currentEliteLevelTypeCode) ||
                isAlreadyGoldEliteRenewed(currentLifetimeLevelCode, currentEliteLevelTypeCode) ||
                isAlreadyPlatinumEliteRenewed(
                        currentLifetimeLevelCode, currentEliteLevelTypeCode
                ) ||
                isAlreadyTitaniumEliteRenewed(currentLifetimeLevelCode, currentEliteLevelTypeCode)
    }

    private fun isAlreadySilverEliteRenewed(
            currentLifetimeLevelCode: String,
            currentEliteLevelTypeCode: String
    ) =
            currentLifetimeLevelCode == LevelType.SILVER_LIFETIME_MEMBER &&
                    (
                            currentEliteLevelTypeCode == LevelType.SILVER_ACHIEVER_MEMBER ||
                                    currentEliteLevelTypeCode == LevelType.SILVER_REFERRAL_MEMBER
                            )

    private fun isAlreadyGoldEliteRenewed(
            currentLifetimeLevelCode: String,
            currentEliteLevelTypeCode: String
    ) =
            currentLifetimeLevelCode == LevelType.GOLD_LIFETIME_MEMBER &&
                    (
                            currentEliteLevelTypeCode == LevelType.GOLD_ACHIEVER_MEMBER ||
                                    currentEliteLevelTypeCode == LevelType.GOLD_REFERRAL_MEMBER
                            )

    private fun isAlreadyPlatinumEliteRenewed(
            currentLifetimeLevelCode: String,
            currentEliteLevelTypeCode: String
    ) =
            currentLifetimeLevelCode == LevelType.PLATINUM_LIFETIME_MEMBER &&
                    (
                            currentEliteLevelTypeCode == LevelType.PLATINUM_ACHIEVER_MEMBER ||
                                    currentEliteLevelTypeCode == LevelType.PLATINUM_REFERRAL_MEMBER
                            )

    private fun isAlreadyTitaniumEliteRenewed(
            currentLifetimeLevelCode: String,
            currentEliteLevelTypeCode: String
    ) =
            currentLifetimeLevelCode == LevelType.TITANIUM_LIFETIME_ELITE_MEMBER &&
                    (
                            currentEliteLevelTypeCode == LevelType.TITANIUM_ACHIEVER_MEMBER ||
                                    currentEliteLevelTypeCode == LevelType.TITANIUM_REFERRAL_MEMBER
                            )

    fun RewardsLevels.isGreaterThanOrEqualTo(
            targetRewardLevel: RewardsLevels
    ): Boolean {
        return when (targetRewardLevel) {
            RewardsLevels.SILVER -> {
                isRewardLevelGreaterThanOrEqualToSilver(this)
            }

            RewardsLevels.GOLD -> {
                isRewardLevelGreaterThanOrEqualToGold(this)
            }

            RewardsLevels.PLATINUM -> {
                isRewardLevelGreaterThanOrEqualToPlatinum(this)
            }

            RewardsLevels.TITANIUM -> {
                isRewardLevelGreaterThanOrEqualToTitanium(this)
            }

            RewardsLevels.AMBASSADOR -> {
                isRewardLevelGreaterThanOrEqualToAmbassador(this)
            }

            else -> {
                true
            }
        }
    }

    private fun isRewardLevelGreaterThanOrEqualToSilver(
            rewardLevel: RewardsLevels
    ): Boolean =
            rewardLevel == RewardsLevels.SILVER || isRewardLevelGreaterThanOrEqualToGold(
                    rewardLevel
            )

    private fun isRewardLevelGreaterThanOrEqualToGold(
            rewardLevel: RewardsLevels
    ): Boolean =
            rewardLevel == RewardsLevels.GOLD || isRewardLevelGreaterThanOrEqualToPlatinum(
                    rewardLevel
            )

    private fun isRewardLevelGreaterThanOrEqualToPlatinum(
            rewardLevel: RewardsLevels
    ): Boolean =
            rewardLevel == RewardsLevels.PLATINUM || isRewardLevelGreaterThanOrEqualToTitanium(
                    rewardLevel
            )

    private fun isRewardLevelGreaterThanOrEqualToTitanium(
            rewardLevel: RewardsLevels
    ): Boolean =
            rewardLevel == RewardsLevels.TITANIUM || isRewardLevelGreaterThanOrEqualToAmbassador(
                    rewardLevel
            )

    private fun isRewardLevelGreaterThanOrEqualToAmbassador(
            rewardLevel: RewardsLevels
    ): Boolean =
            rewardLevel == RewardsLevels.AMBASSADOR

    /**
     * Method to get the Earn Stays Hero item banner text based on user's current rewards level
     * @param levelType: String
     * @return The rewards level String resource id
     */
    //TODO: Hard coded discount percentage till artifactory is introduced
    fun getEarnStaysHeroItemBannerTextDiscountPercent(levelType: String): Int =
            when (levelType) {
                LevelType.BASIC_MRD_MEMBER,
                LevelType.BASIC_MGD_MEMBER -> 0

                LevelType.SILVER_LIFETIME_MEMBER,
                LevelType.SILVER_ACHIEVER_MEMBER,
                LevelType.SILVER_REFERRAL_MEMBER -> 10

                LevelType.GOLD_LIFETIME_MEMBER,
                LevelType.GOLD_ACHIEVER_MEMBER,
                LevelType.GOLD_REFERRAL_MEMBER -> 25

                LevelType.PLATINUM_LIFETIME_MEMBER,
                LevelType.PLATINUM_ACHIEVER_MEMBER,
                LevelType.PLATINUM_REFERRAL_MEMBER -> 50

                LevelType.TITANIUM_ACHIEVER_MEMBER,
                LevelType.TITANIUM_REFERRAL_MEMBER,
                LevelType.TITANIUM_LIFETIME_ELITE_MEMBER -> 75

                LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                LevelType.AMBASSADOR_REFERRAL_MEMBER -> 75

                else -> 0
            }

    /**
     * Method to get the Earn Stays Hero item banner background drawable based on user's current rewards level
     * @param levelType: String
     * @return The drawable resource id
     */
    @DrawableRes
    fun getEarnStaysTileItemBannerBackgroundResId(levelType: String) =
            when (levelType) {
                LevelType.BASIC_MRD_MEMBER,
                LevelType.BASIC_MGD_MEMBER -> R.drawable.earn_stays_banner_bg_drawable_member_10

                LevelType.SILVER_LIFETIME_MEMBER,
                LevelType.SILVER_ACHIEVER_MEMBER,
                LevelType.SILVER_REFERRAL_MEMBER -> R.drawable.earn_stays_banner_bg_drawable_silver_elite_10

                LevelType.GOLD_LIFETIME_MEMBER,
                LevelType.GOLD_ACHIEVER_MEMBER,
                LevelType.GOLD_REFERRAL_MEMBER -> R.drawable.earn_stays_banner_bg_drawable_gold_elite_10

                LevelType.PLATINUM_LIFETIME_MEMBER,
                LevelType.PLATINUM_ACHIEVER_MEMBER,
                LevelType.PLATINUM_REFERRAL_MEMBER -> R.drawable.earn_stays_banner_bg_drawable_platinum_elite_10

                LevelType.TITANIUM_ACHIEVER_MEMBER,
                LevelType.TITANIUM_REFERRAL_MEMBER,
                LevelType.TITANIUM_LIFETIME_ELITE_MEMBER -> R.drawable.earn_stays_banner_bg_drawable_titanium_elite_10

                LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                LevelType.AMBASSADOR_REFERRAL_MEMBER -> R.drawable.earn_stays_banner_bg_drawable_ambassador_elite_10

                else -> R.drawable.earn_stays_banner_bg_drawable_member_10
            }

    /**
     * Returns the Loyalty Badge drawable associated with user's reward level
     * @param rewardLevel: User's Reward Level which should be a LevelDescription const
     */
    @DrawableRes
    fun getRewardLevelBadge(rewardLevel: String?): Int {
        return if (rewardLevel.isNullOrBlank()) {
            R.drawable.ic_member_loyalty_badge_10
        } else {
            when (rewardLevel) {
                RewardLevelTypes.LevelDescription.BASIC -> R.drawable.ic_member_loyalty_badge_10
                RewardLevelTypes.LevelDescription.SILVER -> R.drawable.ic_silver_loyalty_badge_10
                RewardLevelTypes.LevelDescription.GOLD -> R.drawable.ic_gold_loyalty_badge_10
                RewardLevelTypes.LevelDescription.PLATINUM -> R.drawable.ic_platinum_loyalty_badge_10
                RewardLevelTypes.LevelDescription.TITANIUM -> R.drawable.ic_titanium_loyalty_badge_10
                RewardLevelTypes.LevelDescription.AMBASSADOR -> R.drawable.ic_ambassador_loyalty_badge_10
                else -> R.drawable.ic_member_loyalty_badge_10
            }
        }
    }

    @Composable
    fun String?.getActionBackgroundByLevelType() = getColorByLevelType(useSolid = false)

    @Composable
    fun String?.getSolidColorByLevelType() = getColorByLevelType(useSolid = true)

    @Composable
    private fun String?.getColorByLevelType(useSolid: Boolean) =
        when (this) {
            LevelType.BASIC_MRD_MEMBER, LevelType.BASIC_MGD_MEMBER -> if (useSolid) RawLoyaltyColors.member_solid else colors.actionBackgroundMember

            LevelType.SILVER_LIFETIME_MEMBER,
            LevelType.SILVER_ACHIEVER_MEMBER,
            LevelType.SILVER_REFERRAL_MEMBER -> if (useSolid) RawLoyaltyColors.silver_solid else colors.actionBackgroundSilver

            LevelType.GOLD_LIFETIME_MEMBER,
            LevelType.GOLD_ACHIEVER_MEMBER,
            LevelType.GOLD_REFERRAL_MEMBER -> if (useSolid) RawLoyaltyColors.gold_solid else colors.actionBackgroundGold

            LevelType.PLATINUM_LIFETIME_MEMBER,
            LevelType.PLATINUM_ACHIEVER_MEMBER,
            LevelType.PLATINUM_REFERRAL_MEMBER -> if (useSolid) RawLoyaltyColors.platinum_solid else colors.actionBackgroundPlatinum

            LevelType.TITANIUM_LIFETIME_ELITE_MEMBER,
            LevelType.TITANIUM_ACHIEVER_MEMBER,
            LevelType.TITANIUM_REFERRAL_MEMBER -> if (useSolid) RawLoyaltyColors.titanium_solid else colors.actionBackgroundTitanium

            LevelType.AMBASSADOR_ACHIEVER_MEMBER,
            LevelType.AMBASSADOR_REFERRAL_MEMBER -> if (useSolid) RawLoyaltyColors.ambassador_solid else colors.actionBackgroundAmbassador

            else -> if (useSolid) RawLoyaltyColors.member_solid else colors.actionBackgroundMember
        }

    @Composable
    fun String?.getLoyaltyGradientsBackgroundByLevelType() =
        when (this) {
            LevelType.BASIC_MRD_MEMBER, LevelType.BASIC_MGD_MEMBER -> R.drawable.bg_loyalty_gradients_member

            LevelType.SILVER_LIFETIME_MEMBER,
            LevelType.SILVER_ACHIEVER_MEMBER,
            LevelType.SILVER_REFERRAL_MEMBER -> R.drawable.bg_loyalty_gradients_silver

            LevelType.GOLD_LIFETIME_MEMBER,
            LevelType.GOLD_ACHIEVER_MEMBER,
            LevelType.GOLD_REFERRAL_MEMBER -> R.drawable.bg_loyalty_gradients_gold

            LevelType.PLATINUM_LIFETIME_MEMBER,
            LevelType.PLATINUM_ACHIEVER_MEMBER,
            LevelType.PLATINUM_REFERRAL_MEMBER -> R.drawable.bg_loyalty_gradients_platinum

            LevelType.TITANIUM_LIFETIME_ELITE_MEMBER,
            LevelType.TITANIUM_ACHIEVER_MEMBER,
            LevelType.TITANIUM_REFERRAL_MEMBER -> R.drawable.bg_loyalty_gradients_titanium

            LevelType.AMBASSADOR_ACHIEVER_MEMBER,
            LevelType.AMBASSADOR_REFERRAL_MEMBER -> R.drawable.bg_loyalty_gradients_ambassador

            else -> R.drawable.bg_loyalty_gradients_member
        }

    fun String?.getLoyaltyStripByLevelType() =
        when (this) {
            LevelType.BASIC_MRD_MEMBER, LevelType.BASIC_MGD_MEMBER -> null

            LevelType.SILVER_LIFETIME_MEMBER,
            LevelType.SILVER_ACHIEVER_MEMBER,
            LevelType.SILVER_REFERRAL_MEMBER -> R.string.LOYALTY_STRIP_SILVER

            LevelType.GOLD_LIFETIME_MEMBER,
            LevelType.GOLD_ACHIEVER_MEMBER,
            LevelType.GOLD_REFERRAL_MEMBER -> R.string.LOYALTY_STRIP_GOLD

            LevelType.PLATINUM_LIFETIME_MEMBER,
            LevelType.PLATINUM_ACHIEVER_MEMBER,
            LevelType.PLATINUM_REFERRAL_MEMBER -> R.string.LOYALTY_STRIP_PLATINUM

            LevelType.TITANIUM_LIFETIME_ELITE_MEMBER,
            LevelType.TITANIUM_ACHIEVER_MEMBER,
            LevelType.TITANIUM_REFERRAL_MEMBER -> R.string.LOYALTY_STRIP_TITANIUM

            LevelType.AMBASSADOR_ACHIEVER_MEMBER,
            LevelType.AMBASSADOR_REFERRAL_MEMBER -> R.string.LOYALTY_STRIP_AMBASSADOR

            else -> null
        }

    val RewardsLevels.toLevelDescription
        get() = when (this) {
            RewardsLevels.BASIC -> LevelDescription.BASIC
            RewardsLevels.SILVER -> LevelDescription.SILVER
            RewardsLevels.GOLD -> LevelDescription.GOLD
            RewardsLevels.PLATINUM -> LevelDescription.PLATINUM
            RewardsLevels.TITANIUM -> LevelDescription.TITANIUM
            RewardsLevels.AMBASSADOR -> LevelDescription.AMBASSADOR
        }
}
