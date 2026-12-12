package com.marriott.mrt.v10.core.util

import android.content.Context
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.isDarkModeEnabled
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.Common
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isNull
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findMemberCardImageId
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findMyAccountHeaderBackgroundDrawable
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findRewardLevelColorByCode
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findRewardLevelTypeImageId
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getAccountShareCardDrawable
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getCheckMarkDrawable
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getCoBrandLoyaltyOfferColor
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getPromotionsProgressDrawable
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getRewardLevelDescription
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getRewardsTextColor
import com.marriott.mrt.v10.core.util.RewardLevelTypes.isGreaterThanOrEqualTo
import com.marriott.mrt.v10.core.util.RewardLevelTypes.toLevelType
import com.marriott.mrt.v10.core.util.RewardLevelTypes.toNextLevel
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import org.junit.Test

class RewardLevelTypesTest : MarriottBaseTest() {

    @Test
    fun `Maximum Nights - NULL DEFAULT`() {
        val expected = 10
        var test: String? = "default"
        RewardLevelTypes.getMaximumLNights(test) isEqualTo expected

        test = null
        RewardLevelTypes.getMaximumLNights(test) isEqualTo expected
    }

    @Test
    fun `Maximum Nights - Basic`() {
        val expected = 10
        var test = RewardLevelTypes.LevelType.BASIC_MRD_MEMBER
        RewardLevelTypes.getMaximumLNights(test) isEqualTo expected

        test = RewardLevelTypes.LevelType.BASIC_MGD_MEMBER
        RewardLevelTypes.getMaximumLNights(test) isEqualTo expected
    }

    @Test
    fun `Maximum Nights - Silver`() {
        val expected = 25
        var test = RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER
        RewardLevelTypes.getMaximumLNights(test) isEqualTo expected

        test = RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER
        RewardLevelTypes.getMaximumLNights(test) isEqualTo expected

        test = RewardLevelTypes.LevelType.SILVER_REFERRAL_MEMBER
        RewardLevelTypes.getMaximumLNights(test) isEqualTo expected
    }

    @Test
    fun `Maximum Nights - Gold`() {
        val expected = 50
        var test = RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER
        RewardLevelTypes.getMaximumLNights(test) isEqualTo expected

        test = RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER
        RewardLevelTypes.getMaximumLNights(test) isEqualTo expected

        test = RewardLevelTypes.LevelType.GOLD_REFERRAL_MEMBER
        RewardLevelTypes.getMaximumLNights(test) isEqualTo expected
    }

    @Test
    fun `Maximum Nights - Platinum`() {
        val expected = 75
        var test = RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER
        RewardLevelTypes.getMaximumLNights(test) isEqualTo expected

        test = RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER
        RewardLevelTypes.getMaximumLNights(test) isEqualTo expected

        test = RewardLevelTypes.LevelType.PLATINUM_REFERRAL_MEMBER
        RewardLevelTypes.getMaximumLNights(test) isEqualTo expected

    }

    @Test
    fun `Maximum Nights - Titanium`() {
        val expected = 100
        var test = RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER
        RewardLevelTypes.getMaximumLNights(test) isEqualTo expected

        test = RewardLevelTypes.LevelType.TITANIUM_REFERRAL_MEMBER
        RewardLevelTypes.getMaximumLNights(test) isEqualTo expected

        test = RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER
        RewardLevelTypes.getMaximumLNights(test) isEqualTo expected

    }

    @Test
    fun `findRewardLevelColorByCode - Dark Mode`() {
        val mode = Common.UIMode.DARK
        RewardLevelTypes.LevelType.BASIC_MRD_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_basic_dark
        RewardLevelTypes.LevelType.BASIC_MGD_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_basic_dark

        RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_silver_dark
        RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_silver_dark
        RewardLevelTypes.LevelType.SILVER_REFERRAL_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_silver_dark

        RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_gold_dark
        RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_gold_dark
        RewardLevelTypes.LevelType.GOLD_REFERRAL_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_gold_dark

        RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_platinum_dark
        RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_platinum_dark
        RewardLevelTypes.LevelType.PLATINUM_REFERRAL_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_platinum_dark

        RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_titanium_dark
        RewardLevelTypes.LevelType.TITANIUM_REFERRAL_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_titanium_dark

        RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_ambassador_dark
        RewardLevelTypes.LevelType.AMBASSADOR_REFERRAL_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_ambassador_dark
        RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_ambassador_dark

        "default".findRewardLevelColorByCode(mode) isEqualTo R.color.icon_basic_dark
    }

    @Test
    fun `findRewardLevelColorByCode - Light Mode`() {
        val mode = Common.UIMode.LIGHT
        RewardLevelTypes.LevelType.BASIC_MRD_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_basic_light
        RewardLevelTypes.LevelType.BASIC_MGD_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_basic_light

        RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_silver_light
        RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_silver_light
        RewardLevelTypes.LevelType.SILVER_REFERRAL_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_silver_light

        RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_gold_light
        RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_gold_light
        RewardLevelTypes.LevelType.GOLD_REFERRAL_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_gold_light

        RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_platinum_light
        RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_platinum_light
        RewardLevelTypes.LevelType.PLATINUM_REFERRAL_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_platinum_light

        RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_titanium_light
        RewardLevelTypes.LevelType.TITANIUM_REFERRAL_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_titanium_light

        RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_ambassador_light
        RewardLevelTypes.LevelType.AMBASSADOR_REFERRAL_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_ambassador_light
        RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_ambassador_light

        "default".findRewardLevelColorByCode(mode) isEqualTo R.color.icon_basic_light
    }

    @Test
    fun `findRewardLevelColorByCode - Auto Mode`() {
        val mode = Common.UIMode.AUTO
        RewardLevelTypes.LevelType.BASIC_MRD_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_basic
        RewardLevelTypes.LevelType.BASIC_MGD_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_basic

        RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_silver
        RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_silver
        RewardLevelTypes.LevelType.SILVER_REFERRAL_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_silver

        RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_gold
        RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_gold
        RewardLevelTypes.LevelType.GOLD_REFERRAL_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_gold

        RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_platinum
        RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_platinum
        RewardLevelTypes.LevelType.PLATINUM_REFERRAL_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_platinum

        RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_titanium
        RewardLevelTypes.LevelType.TITANIUM_REFERRAL_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_titanium

        RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_ambassador
        RewardLevelTypes.LevelType.AMBASSADOR_REFERRAL_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_ambassador
        RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER.findRewardLevelColorByCode(mode) isEqualTo R.color.icon_ambassador

        "default".findRewardLevelColorByCode(mode) isEqualTo R.color.icon_basic
    }

    @Test
    fun `Get Promotions Progress Drawable `() {
        RewardLevelTypes.LevelType.BASIC_MRD_MEMBER.getPromotionsProgressDrawable() isEqualTo R.drawable.bg_progress_drawable_member_level_10
        RewardLevelTypes.LevelType.BASIC_MGD_MEMBER.getPromotionsProgressDrawable() isEqualTo R.drawable.bg_progress_drawable_member_level_10

        RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER.getPromotionsProgressDrawable() isEqualTo R.drawable.bg_progress_drawable_life_time_status_silver_elite_10
        RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER.getPromotionsProgressDrawable() isEqualTo R.drawable.bg_progress_drawable_life_time_status_silver_elite_10
        RewardLevelTypes.LevelType.SILVER_REFERRAL_MEMBER.getPromotionsProgressDrawable() isEqualTo R.drawable.bg_progress_drawable_life_time_status_silver_elite_10

        RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER.getPromotionsProgressDrawable() isEqualTo R.drawable.bg_progress_drawable_life_time_status_gold_elite_10
        RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER.getPromotionsProgressDrawable() isEqualTo R.drawable.bg_progress_drawable_life_time_status_gold_elite_10
        RewardLevelTypes.LevelType.GOLD_REFERRAL_MEMBER.getPromotionsProgressDrawable() isEqualTo R.drawable.bg_progress_drawable_life_time_status_gold_elite_10

        RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER.getPromotionsProgressDrawable() isEqualTo R.drawable.bg_progress_drawable_life_time_status_platinum_elite_10
        RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER.getPromotionsProgressDrawable() isEqualTo R.drawable.bg_progress_drawable_life_time_status_platinum_elite_10
        RewardLevelTypes.LevelType.PLATINUM_REFERRAL_MEMBER.getPromotionsProgressDrawable() isEqualTo R.drawable.bg_progress_drawable_life_time_status_platinum_elite_10

        RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER.getPromotionsProgressDrawable() isEqualTo R.drawable.bg_progress_drawable_life_time_status_titanium_elite_10
        RewardLevelTypes.LevelType.TITANIUM_REFERRAL_MEMBER.getPromotionsProgressDrawable() isEqualTo R.drawable.bg_progress_drawable_life_time_status_titanium_elite_10

        RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER.getPromotionsProgressDrawable() isEqualTo R.drawable.bg_progress_drawable_life_time_status_titanium_elite_10
        RewardLevelTypes.LevelType.AMBASSADOR_REFERRAL_MEMBER.getPromotionsProgressDrawable() isEqualTo R.drawable.bg_progress_drawable_life_time_status_titanium_elite_10
        RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER.getPromotionsProgressDrawable() isEqualTo R.drawable.bg_progress_drawable_life_time_status_titanium_elite_10

        "default".getPromotionsProgressDrawable() isEqualTo R.drawable.bg_progress_drawable_member_level_10
    }

    @Test
    fun `Member card image id`() {
        RewardLevelTypes.LevelType.BASIC_MRD_MEMBER.findMemberCardImageId() isEqualTo R.drawable.ic_member_card_basic_10
        RewardLevelTypes.LevelType.BASIC_MGD_MEMBER.findMemberCardImageId() isEqualTo R.drawable.ic_member_card_basic_10

        RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER.findMemberCardImageId() isEqualTo R.drawable.ic_member_card_silver_10
        RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER.findMemberCardImageId() isEqualTo R.drawable.ic_member_card_silver_10
        RewardLevelTypes.LevelType.SILVER_REFERRAL_MEMBER.findMemberCardImageId() isEqualTo R.drawable.ic_member_card_silver_10

        RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER.findMemberCardImageId() isEqualTo R.drawable.ic_member_card_gold_10
        RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER.findMemberCardImageId() isEqualTo R.drawable.ic_member_card_gold_10
        RewardLevelTypes.LevelType.GOLD_REFERRAL_MEMBER.findMemberCardImageId() isEqualTo R.drawable.ic_member_card_gold_10

        RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER.findMemberCardImageId() isEqualTo R.drawable.ic_member_card_platinum_10
        RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER.findMemberCardImageId() isEqualTo R.drawable.ic_member_card_platinum_10
        RewardLevelTypes.LevelType.PLATINUM_REFERRAL_MEMBER.findMemberCardImageId() isEqualTo R.drawable.ic_member_card_platinum_10

        RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER.findMemberCardImageId() isEqualTo R.drawable.ic_member_card_titanium_10
        RewardLevelTypes.LevelType.TITANIUM_REFERRAL_MEMBER.findMemberCardImageId() isEqualTo R.drawable.ic_member_card_titanium_10

        RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER.findMemberCardImageId() isEqualTo R.drawable.ic_member_card_ambassador_10
        RewardLevelTypes.LevelType.AMBASSADOR_REFERRAL_MEMBER.findMemberCardImageId() isEqualTo R.drawable.ic_member_card_ambassador_10
        RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER.findMemberCardImageId() isEqualTo R.drawable.ic_member_card_titanium_10

        "default".findMemberCardImageId() isEqualTo R.drawable.ic_member_card_basic_10
    }

    @Test
    fun `Reward level Image id`() {
        RewardLevelTypes.LevelType.BASIC_MRD_MEMBER.findRewardLevelTypeImageId() isEqualTo R.drawable.bg_rewards_account_level_rewards_member_10
        RewardLevelTypes.LevelType.BASIC_MGD_MEMBER.findRewardLevelTypeImageId() isEqualTo R.drawable.bg_rewards_account_level_rewards_member_10

        RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER.findRewardLevelTypeImageId() isEqualTo R.drawable.bg_rewards_account_level_silver_elite_10
        RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER.findRewardLevelTypeImageId() isEqualTo R.drawable.bg_rewards_account_level_silver_elite_10
        RewardLevelTypes.LevelType.SILVER_REFERRAL_MEMBER.findRewardLevelTypeImageId() isEqualTo R.drawable.bg_rewards_account_level_silver_elite_10

        RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER.findRewardLevelTypeImageId() isEqualTo R.drawable.bg_rewards_account_level_gold_elite_10
        RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER.findRewardLevelTypeImageId() isEqualTo R.drawable.bg_rewards_account_level_gold_elite_10
        RewardLevelTypes.LevelType.GOLD_REFERRAL_MEMBER.findRewardLevelTypeImageId() isEqualTo R.drawable.bg_rewards_account_level_gold_elite_10

        RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER.findRewardLevelTypeImageId() isEqualTo R.drawable.bg_rewards_account_level_platinum_elite_10
        RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER.findRewardLevelTypeImageId() isEqualTo R.drawable.bg_rewards_account_level_platinum_elite_10
        RewardLevelTypes.LevelType.PLATINUM_REFERRAL_MEMBER.findRewardLevelTypeImageId() isEqualTo R.drawable.bg_rewards_account_level_platinum_elite_10

        RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER.findRewardLevelTypeImageId() isEqualTo R.drawable.bg_rewards_account_level_titanium_10
        RewardLevelTypes.LevelType.TITANIUM_REFERRAL_MEMBER.findRewardLevelTypeImageId() isEqualTo R.drawable.bg_rewards_account_level_titanium_10

        RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER.findRewardLevelTypeImageId() isEqualTo R.drawable.bg_rewards_account_level_ambassador_elite_10
        RewardLevelTypes.LevelType.AMBASSADOR_REFERRAL_MEMBER.findRewardLevelTypeImageId() isEqualTo R.drawable.bg_rewards_account_level_ambassador_elite_10
        RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER.findRewardLevelTypeImageId() isEqualTo R.drawable.bg_rewards_account_level_titanium_10

        "default".findRewardLevelTypeImageId() isEqualTo R.drawable.bg_rewards_account_level_rewards_member_10
    }

    @Test
    fun `Account Header Background - From Account Activity `() {
        val fromCard = true
        RewardLevelTypes.LevelType.BASIC_MRD_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.bg_rewards_account_level_member_10
        RewardLevelTypes.LevelType.BASIC_MGD_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.bg_rewards_account_level_member_10

        RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.ic_silver_my_account_header_background_gradient_10
        RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.ic_silver_my_account_header_background_gradient_10
        RewardLevelTypes.LevelType.SILVER_REFERRAL_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.ic_silver_my_account_header_background_gradient_10

        RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.ic_gold_my_account_header_background_gradient_10
        RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.ic_gold_my_account_header_background_gradient_10
        RewardLevelTypes.LevelType.GOLD_REFERRAL_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.ic_gold_my_account_header_background_gradient_10

        RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.ic_platinum_my_account_header_background_gradient_10
        RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.ic_platinum_my_account_header_background_gradient_10
        RewardLevelTypes.LevelType.PLATINUM_REFERRAL_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.ic_platinum_my_account_header_background_gradient_10

        RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.ic_titanium_my_account_header_background_gradient_10
        RewardLevelTypes.LevelType.TITANIUM_REFERRAL_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.ic_titanium_my_account_header_background_gradient_10

        RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.ic_ambassador_my_account_header_background_gradient_10
        RewardLevelTypes.LevelType.AMBASSADOR_REFERRAL_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.ic_ambassador_my_account_header_background_gradient_10
        RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.ic_titanium_my_account_header_background_gradient_10

        "default".findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.bg_rewards_account_level_rewards_member_10
    }

    @Test
    fun `Account Header Background - NOT From Account Activity `() {
        val fromCard = false
        RewardLevelTypes.LevelType.BASIC_MRD_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.bg_rewards_account_level_rewards_member_10
        RewardLevelTypes.LevelType.BASIC_MGD_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.bg_rewards_account_level_rewards_member_10

        RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.ic_silver_my_account_header_background_gradient_10
        RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.ic_silver_my_account_header_background_gradient_10
        RewardLevelTypes.LevelType.SILVER_REFERRAL_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.ic_silver_my_account_header_background_gradient_10

        RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.ic_gold_my_account_header_background_gradient_10
        RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.ic_gold_my_account_header_background_gradient_10
        RewardLevelTypes.LevelType.GOLD_REFERRAL_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.ic_gold_my_account_header_background_gradient_10

        RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.ic_platinum_my_account_header_background_gradient_10
        RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.ic_platinum_my_account_header_background_gradient_10
        RewardLevelTypes.LevelType.PLATINUM_REFERRAL_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.ic_platinum_my_account_header_background_gradient_10

        RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.ic_titanium_my_account_header_background_gradient_10
        RewardLevelTypes.LevelType.TITANIUM_REFERRAL_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.ic_titanium_my_account_header_background_gradient_10

        RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.ic_ambassador_my_account_header_background_gradient_10
        RewardLevelTypes.LevelType.AMBASSADOR_REFERRAL_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.ic_ambassador_my_account_header_background_gradient_10
        RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER.findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.ic_titanium_my_account_header_background_gradient_10

        "default".findMyAccountHeaderBackgroundDrawable(fromCard) isEqualTo R.drawable.bg_rewards_account_level_rewards_member_10
    }

    @Test
    fun `getAnnualEliteRewardLevelTypeImageRes - all checks`() {
        RewardLevelTypes.getAnnualEliteRewardLevelTypeImageRes(RewardLevelTypes.LevelType.BASIC_MRD_MEMBER) isEqualTo R.drawable.bg_annual_elite_rewards_level_member_10
        RewardLevelTypes.getAnnualEliteRewardLevelTypeImageRes(RewardLevelTypes.LevelType.BASIC_MGD_MEMBER) isEqualTo R.drawable.bg_annual_elite_rewards_level_member_10

        RewardLevelTypes.getAnnualEliteRewardLevelTypeImageRes(RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER) isEqualTo R.drawable.bg_annual_elite_rewards_level_silver_10
        RewardLevelTypes.getAnnualEliteRewardLevelTypeImageRes(RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER) isEqualTo R.drawable.bg_annual_elite_rewards_level_silver_10
        RewardLevelTypes.getAnnualEliteRewardLevelTypeImageRes(RewardLevelTypes.LevelType.SILVER_REFERRAL_MEMBER) isEqualTo R.drawable.bg_annual_elite_rewards_level_silver_10

        RewardLevelTypes.getAnnualEliteRewardLevelTypeImageRes(RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER) isEqualTo R.drawable.bg_annual_elite_rewards_level_gold_10
        RewardLevelTypes.getAnnualEliteRewardLevelTypeImageRes(RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER) isEqualTo R.drawable.bg_annual_elite_rewards_level_gold_10
        RewardLevelTypes.getAnnualEliteRewardLevelTypeImageRes(RewardLevelTypes.LevelType.GOLD_REFERRAL_MEMBER) isEqualTo R.drawable.bg_annual_elite_rewards_level_gold_10

        RewardLevelTypes.getAnnualEliteRewardLevelTypeImageRes(RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER) isEqualTo R.drawable.bg_annual_elite_rewards_level_platinum_10
        RewardLevelTypes.getAnnualEliteRewardLevelTypeImageRes(RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER) isEqualTo R.drawable.bg_annual_elite_rewards_level_platinum_10
        RewardLevelTypes.getAnnualEliteRewardLevelTypeImageRes(RewardLevelTypes.LevelType.PLATINUM_REFERRAL_MEMBER) isEqualTo R.drawable.bg_annual_elite_rewards_level_platinum_10

        RewardLevelTypes.getAnnualEliteRewardLevelTypeImageRes(RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER) isEqualTo R.drawable.bg_annual_elite_rewards_level_titanium_10
        RewardLevelTypes.getAnnualEliteRewardLevelTypeImageRes(RewardLevelTypes.LevelType.TITANIUM_REFERRAL_MEMBER) isEqualTo R.drawable.bg_annual_elite_rewards_level_titanium_10

        RewardLevelTypes.getAnnualEliteRewardLevelTypeImageRes(RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER) isEqualTo R.drawable.bg_annual_elite_rewards_level_ambassador_10
        RewardLevelTypes.getAnnualEliteRewardLevelTypeImageRes(RewardLevelTypes.LevelType.AMBASSADOR_REFERRAL_MEMBER) isEqualTo R.drawable.bg_annual_elite_rewards_level_ambassador_10
        RewardLevelTypes.getAnnualEliteRewardLevelTypeImageRes(RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER) isEqualTo R.drawable.bg_annual_elite_rewards_level_titanium_10

        RewardLevelTypes.getAnnualEliteRewardLevelTypeImageRes("default") isEqualTo R.drawable.bg_annual_elite_rewards_level_member_10
    }

    @Test
    fun `Level Type to Reward Type - all checks`() {
        RewardLevelTypes.getRewardsLevel(RewardLevelTypes.LevelType.BASIC_MRD_MEMBER) isEqualTo RewardLevelTypes.RewardsLevels.BASIC
        RewardLevelTypes.getRewardsLevel(RewardLevelTypes.LevelType.BASIC_MGD_MEMBER) isEqualTo RewardLevelTypes.RewardsLevels.BASIC

        RewardLevelTypes.getRewardsLevel(RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER) isEqualTo RewardLevelTypes.RewardsLevels.SILVER
        RewardLevelTypes.getRewardsLevel(RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER) isEqualTo RewardLevelTypes.RewardsLevels.SILVER
        RewardLevelTypes.getRewardsLevel(RewardLevelTypes.LevelType.SILVER_REFERRAL_MEMBER) isEqualTo RewardLevelTypes.RewardsLevels.SILVER

        RewardLevelTypes.getRewardsLevel(RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER) isEqualTo RewardLevelTypes.RewardsLevels.GOLD
        RewardLevelTypes.getRewardsLevel(RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER) isEqualTo RewardLevelTypes.RewardsLevels.GOLD
        RewardLevelTypes.getRewardsLevel(RewardLevelTypes.LevelType.GOLD_REFERRAL_MEMBER) isEqualTo RewardLevelTypes.RewardsLevels.GOLD

        RewardLevelTypes.getRewardsLevel(RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER) isEqualTo RewardLevelTypes.RewardsLevels.PLATINUM
        RewardLevelTypes.getRewardsLevel(RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER) isEqualTo RewardLevelTypes.RewardsLevels.PLATINUM
        RewardLevelTypes.getRewardsLevel(RewardLevelTypes.LevelType.PLATINUM_REFERRAL_MEMBER) isEqualTo RewardLevelTypes.RewardsLevels.PLATINUM

        RewardLevelTypes.getRewardsLevel(RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER) isEqualTo RewardLevelTypes.RewardsLevels.TITANIUM
        RewardLevelTypes.getRewardsLevel(RewardLevelTypes.LevelType.TITANIUM_REFERRAL_MEMBER) isEqualTo RewardLevelTypes.RewardsLevels.TITANIUM

        RewardLevelTypes.getRewardsLevel(RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER) isEqualTo RewardLevelTypes.RewardsLevels.AMBASSADOR
        RewardLevelTypes.getRewardsLevel(RewardLevelTypes.LevelType.AMBASSADOR_REFERRAL_MEMBER) isEqualTo RewardLevelTypes.RewardsLevels.AMBASSADOR
        RewardLevelTypes.getRewardsLevel(RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER) isEqualTo RewardLevelTypes.RewardsLevels.TITANIUM

        RewardLevelTypes.getRewardsLevel("default") isEqualTo RewardLevelTypes.RewardsLevels.BASIC
    }

    @Test
    fun `getAccountShareCardDrawable - all types `() {
        RewardLevelTypes.LevelType.BASIC_MRD_MEMBER.getAccountShareCardDrawable() isEqualTo R.drawable.ic_account_sharing_card_basic_10
        RewardLevelTypes.LevelType.BASIC_MGD_MEMBER.getAccountShareCardDrawable() isEqualTo R.drawable.ic_account_sharing_card_basic_10

        RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER.getAccountShareCardDrawable() isEqualTo R.drawable.ic_account_sharing_card_silver_10
        RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER.getAccountShareCardDrawable() isEqualTo R.drawable.ic_account_sharing_card_silver_10
        RewardLevelTypes.LevelType.SILVER_REFERRAL_MEMBER.getAccountShareCardDrawable() isEqualTo R.drawable.ic_account_sharing_card_silver_10

        RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER.getAccountShareCardDrawable() isEqualTo R.drawable.ic_account_sharing_card_gold_10
        RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER.getAccountShareCardDrawable() isEqualTo R.drawable.ic_account_sharing_card_gold_10
        RewardLevelTypes.LevelType.GOLD_REFERRAL_MEMBER.getAccountShareCardDrawable() isEqualTo R.drawable.ic_account_sharing_card_gold_10

        RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER.getAccountShareCardDrawable() isEqualTo R.drawable.ic_account_sharing_card_platinum_10
        RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER.getAccountShareCardDrawable() isEqualTo R.drawable.ic_account_sharing_card_platinum_10
        RewardLevelTypes.LevelType.PLATINUM_REFERRAL_MEMBER.getAccountShareCardDrawable() isEqualTo R.drawable.ic_account_sharing_card_platinum_10

        RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER.getAccountShareCardDrawable() isEqualTo R.drawable.ic_account_sharing_card_titanium_10
        RewardLevelTypes.LevelType.TITANIUM_REFERRAL_MEMBER.getAccountShareCardDrawable() isEqualTo R.drawable.ic_account_sharing_card_titanium_10

        RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER.getAccountShareCardDrawable() isEqualTo R.drawable.ic_account_sharing_card_ambassador_10
        RewardLevelTypes.LevelType.AMBASSADOR_REFERRAL_MEMBER.getAccountShareCardDrawable() isEqualTo R.drawable.ic_account_sharing_card_ambassador_10
        RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER.getAccountShareCardDrawable() isEqualTo R.drawable.ic_account_sharing_card_titanium_10

        "default".getAccountShareCardDrawable() isEqualTo R.drawable.ic_account_sharing_card_basic_10
    }

    @Test
    fun `Get Celebration Share Card`() {
        RewardLevelTypes.getCelebratoryShareCardDrawable(RewardLevelTypes.RewardsLevels.SILVER) isEqualTo R.drawable.ic_card_silver_celebration_10
        RewardLevelTypes.getCelebratoryShareCardDrawable(RewardLevelTypes.RewardsLevels.GOLD) isEqualTo R.drawable.ic_card_gold_celebration_10
        RewardLevelTypes.getCelebratoryShareCardDrawable(RewardLevelTypes.RewardsLevels.PLATINUM) isEqualTo R.drawable.ic_card_platinum_celebration_10
        RewardLevelTypes.getCelebratoryShareCardDrawable(RewardLevelTypes.RewardsLevels.TITANIUM) isEqualTo R.drawable.ic_card_titanium_celebration_10
        RewardLevelTypes.getCelebratoryShareCardDrawable(RewardLevelTypes.RewardsLevels.AMBASSADOR) isEqualTo R.drawable.ic_card_ambassador_celebration_10
        RewardLevelTypes.getCelebratoryShareCardDrawable(RewardLevelTypes.RewardsLevels.BASIC) isEqualTo R.drawable.ic_card_basic_celebration_10
    }

    @Test
    fun `getBirthdayDrawable - all checks`() {
        RewardLevelTypes.getBirthdayDrawable(RewardLevelTypes.LevelType.BASIC_MRD_MEMBER) isEqualTo R.drawable.bg_birthday_celebration_member_10
        RewardLevelTypes.getBirthdayDrawable(RewardLevelTypes.LevelType.BASIC_MGD_MEMBER) isEqualTo R.drawable.bg_birthday_celebration_member_10

        RewardLevelTypes.getBirthdayDrawable(RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER) isEqualTo R.drawable.bg_birthday_celebration_silver_10
        RewardLevelTypes.getBirthdayDrawable(RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER) isEqualTo R.drawable.bg_birthday_celebration_silver_10
        RewardLevelTypes.getBirthdayDrawable(RewardLevelTypes.LevelType.SILVER_REFERRAL_MEMBER) isEqualTo R.drawable.bg_birthday_celebration_silver_10

        RewardLevelTypes.getBirthdayDrawable(RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER) isEqualTo R.drawable.bg_birthday_celebration_gold_10
        RewardLevelTypes.getBirthdayDrawable(RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER) isEqualTo R.drawable.bg_birthday_celebration_gold_10
        RewardLevelTypes.getBirthdayDrawable(RewardLevelTypes.LevelType.GOLD_REFERRAL_MEMBER) isEqualTo R.drawable.bg_birthday_celebration_gold_10

        RewardLevelTypes.getBirthdayDrawable(RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER) isEqualTo R.drawable.bg_birthday_celebration_platinum_10
        RewardLevelTypes.getBirthdayDrawable(RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER) isEqualTo R.drawable.bg_birthday_celebration_platinum_10
        RewardLevelTypes.getBirthdayDrawable(RewardLevelTypes.LevelType.PLATINUM_REFERRAL_MEMBER) isEqualTo R.drawable.bg_birthday_celebration_platinum_10

        RewardLevelTypes.getBirthdayDrawable(RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER) isEqualTo R.drawable.bg_birthday_celebration_titanium_10
        RewardLevelTypes.getBirthdayDrawable(RewardLevelTypes.LevelType.TITANIUM_REFERRAL_MEMBER) isEqualTo R.drawable.bg_birthday_celebration_titanium_10

        RewardLevelTypes.getBirthdayDrawable(RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER) isEqualTo R.drawable.bg_birthday_celebration_ambassador_10
        RewardLevelTypes.getBirthdayDrawable(RewardLevelTypes.LevelType.AMBASSADOR_REFERRAL_MEMBER) isEqualTo R.drawable.bg_birthday_celebration_ambassador_10
        RewardLevelTypes.getBirthdayDrawable(RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER) isEqualTo R.drawable.bg_birthday_celebration_titanium_10

        RewardLevelTypes.getBirthdayDrawable("default") isEqualTo R.drawable.bg_birthday_celebration_member_10
    }

    @Test
    fun `Get Rewards Color light mode`() {
        mockkObject(MainApplication)
        val mockedApp = mockk<MainApplication>(relaxed = true)
        val mockedContext = mockk<Context>(relaxed = true)
        every { MainApplication.instance } returns mockedApp
        every { mockedApp.applicationContext } returns mockedContext
        mockkStatic(Context::isDarkModeEnabled)
        every { mockedContext.isDarkModeEnabled() } returns false

        RewardLevelTypes.LevelType.BASIC_MRD_MEMBER.getRewardsTextColor() isEqualTo R.color.neutral_00
        RewardLevelTypes.LevelType.BASIC_MGD_MEMBER.getRewardsTextColor() isEqualTo R.color.neutral_00
        "default".getRewardsTextColor() isEqualTo R.color.neutral_10
    }

    @Test
    fun `Get Rewards Color dark mode`() {
        mockkObject(MainApplication)
        val mockedApp = mockk<MainApplication>(relaxed = true)
        val mockedContext = mockk<Context>(relaxed = true)
        every { MainApplication.instance } returns mockedApp
        every { mockedApp.applicationContext } returns mockedContext
        every { mockedContext.isDarkModeEnabled() } returns true

        RewardLevelTypes.LevelType.BASIC_MRD_MEMBER.getRewardsTextColor() isEqualTo R.color.neutral_10
        RewardLevelTypes.LevelType.BASIC_MGD_MEMBER.getRewardsTextColor() isEqualTo R.color.neutral_10
        "default".getRewardsTextColor() isEqualTo R.color.neutral_10
    }

    @Test
    fun `life time achievement check - all checks`() {
        RewardLevelTypes.isLifeTimeAchieved(RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER).isTrue()
        RewardLevelTypes.isLifeTimeAchieved(RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER).isTrue()
        RewardLevelTypes.isLifeTimeAchieved(RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER).isTrue()
        RewardLevelTypes.isLifeTimeAchieved(RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER).isTrue()
        RewardLevelTypes.isLifeTimeAchieved("DEFAULT").isFalse()
    }

    @Test
    fun `user downgraded - all checks `() {
        RewardLevelTypes.isUserLevelDowngraded("DN").isTrue()
        RewardLevelTypes.isUserLevelDowngraded("R1").isTrue()
        RewardLevelTypes.isUserLevelDowngraded("D2").isTrue()
        RewardLevelTypes.isUserLevelDowngraded("DG").isTrue()
        RewardLevelTypes.isUserLevelDowngraded("ID").isTrue()
        RewardLevelTypes.isUserLevelDowngraded("R5").isTrue()
        //fake
        RewardLevelTypes.isUserLevelDowngraded("L7").isFalse()

    }

    @Test
    fun `is titanium - all checks`() {
        RewardLevelTypes.isTitanium(RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER).isTrue()
        RewardLevelTypes.isTitanium(RewardLevelTypes.LevelType.TITANIUM_REFERRAL_MEMBER).isTrue()
        RewardLevelTypes.isTitanium(RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER).isTrue()
        RewardLevelTypes.isTitanium("DEFAULT").isFalse()
    }

    @Test
    fun `is ambassador - all checks`() {
        RewardLevelTypes.isAmbassador(RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER).isTrue()
        RewardLevelTypes.isAmbassador(RewardLevelTypes.LevelType.AMBASSADOR_REFERRAL_MEMBER).isTrue()
        RewardLevelTypes.isAmbassador("DEFAULT").isFalse()
    }

    @Test
    fun `is lifetime check - all checks`() {
        RewardLevelTypes.isLifetime(RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER).isTrue()
        RewardLevelTypes.isLifetime(RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER).isTrue()
        RewardLevelTypes.isLifetime(RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER).isTrue()
        RewardLevelTypes.isLifetime(RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER).isTrue()
        RewardLevelTypes.isLifetime("DEFAULT").isFalse()
    }

    @Test
    fun `Name for Reward Level - all checks`() {
        val contentResolver = mockk<MRTContentResolver>(relaxed = true)
        val ambassador = "ambassador"
        val titanium = "titanium"
        val platinum = "platinum"
        val gold = "gold"
        val silver = "silver"
        val member = "member"

        every {
            contentResolver.getString(R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_AMBASSADOR_MEMBER_TITLE_MI)
        } returns ambassador

        every {
            contentResolver.getString(R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_MEMBER_TITLE_MI)
        } returns titanium

        every {
            contentResolver.getString(R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_ELITE_MEMBER_TITLE_MI)
        } returns platinum

        every {
            contentResolver.getString(R.string.ABOUT_REWARDS_BENEFITS_REWARDS_GOLD_ELITE_MEMBER_TITLE_MI)
        } returns gold

        every {
            contentResolver.getString(R.string.ABOUT_REWARDS_BENEFITS_REWARDS_SILVER_ELITE_MEMBER_TITLE_MI)
        } returns silver

        every {
            contentResolver.getString(R.string.ABOUT_REWARDS_BENEFITS_REWARDS_MEMBER_TITLE_MI)
        } returns member

        RewardLevelTypes.getNameForCurrentRewardsLevel(contentResolver, RewardLevelTypes.LevelType.BASIC_MRD_MEMBER) isEqualTo member
        RewardLevelTypes.getNameForCurrentRewardsLevel(contentResolver, RewardLevelTypes.LevelType.BASIC_MGD_MEMBER) isEqualTo member

        RewardLevelTypes.getNameForCurrentRewardsLevel(contentResolver, RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER) isEqualTo silver
        RewardLevelTypes.getNameForCurrentRewardsLevel(contentResolver, RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER) isEqualTo silver
        RewardLevelTypes.getNameForCurrentRewardsLevel(contentResolver, RewardLevelTypes.LevelType.SILVER_REFERRAL_MEMBER) isEqualTo silver

        RewardLevelTypes.getNameForCurrentRewardsLevel(contentResolver, RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER) isEqualTo gold
        RewardLevelTypes.getNameForCurrentRewardsLevel(contentResolver, RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER) isEqualTo gold
        RewardLevelTypes.getNameForCurrentRewardsLevel(contentResolver, RewardLevelTypes.LevelType.GOLD_REFERRAL_MEMBER) isEqualTo gold

        RewardLevelTypes.getNameForCurrentRewardsLevel(contentResolver, RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER) isEqualTo platinum
        RewardLevelTypes.getNameForCurrentRewardsLevel(contentResolver, RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER) isEqualTo platinum
        RewardLevelTypes.getNameForCurrentRewardsLevel(contentResolver, RewardLevelTypes.LevelType.PLATINUM_REFERRAL_MEMBER) isEqualTo platinum

        RewardLevelTypes.getNameForCurrentRewardsLevel(contentResolver, RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER) isEqualTo titanium
        RewardLevelTypes.getNameForCurrentRewardsLevel(contentResolver, RewardLevelTypes.LevelType.TITANIUM_REFERRAL_MEMBER) isEqualTo titanium
        RewardLevelTypes.getNameForCurrentRewardsLevel(contentResolver, RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER) isEqualTo titanium

        RewardLevelTypes.getNameForCurrentRewardsLevel(contentResolver, RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER) isEqualTo ambassador
        RewardLevelTypes.getNameForCurrentRewardsLevel(contentResolver, RewardLevelTypes.LevelType.AMBASSADOR_REFERRAL_MEMBER) isEqualTo ambassador

        RewardLevelTypes.getNameForCurrentRewardsLevel(contentResolver, "default") isEqualTo member
    }

    @Test
    fun `getMemberBenefitsRewardLevelTypeKey - all checks`() {
        RewardLevelTypes.getMemberBenefitsRewardLevelTypeKey(RewardLevelTypes.LevelType.BASIC_MRD_MEMBER) isEqualTo ConfigModelKeys.KEY_LINK_MEMBER_BENEFITS_REWARDS_URL
        RewardLevelTypes.getMemberBenefitsRewardLevelTypeKey(RewardLevelTypes.LevelType.BASIC_MGD_MEMBER) isEqualTo ConfigModelKeys.KEY_LINK_MEMBER_BENEFITS_REWARDS_URL

        RewardLevelTypes.getMemberBenefitsRewardLevelTypeKey(RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER) isEqualTo ConfigModelKeys.KEY_LINK_MEMBER_BENEFITS_SILVER_ELITE_URL
        RewardLevelTypes.getMemberBenefitsRewardLevelTypeKey(RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER) isEqualTo ConfigModelKeys.KEY_LINK_MEMBER_BENEFITS_SILVER_ELITE_URL
        RewardLevelTypes.getMemberBenefitsRewardLevelTypeKey(RewardLevelTypes.LevelType.SILVER_REFERRAL_MEMBER) isEqualTo ConfigModelKeys.KEY_LINK_MEMBER_BENEFITS_SILVER_ELITE_URL

        RewardLevelTypes.getMemberBenefitsRewardLevelTypeKey(RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER) isEqualTo ConfigModelKeys.KEY_LINK_MEMBER_BENEFITS_GOLD_ELITE_URL
        RewardLevelTypes.getMemberBenefitsRewardLevelTypeKey(RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER) isEqualTo ConfigModelKeys.KEY_LINK_MEMBER_BENEFITS_GOLD_ELITE_URL
        RewardLevelTypes.getMemberBenefitsRewardLevelTypeKey(RewardLevelTypes.LevelType.GOLD_REFERRAL_MEMBER) isEqualTo ConfigModelKeys.KEY_LINK_MEMBER_BENEFITS_GOLD_ELITE_URL

        RewardLevelTypes.getMemberBenefitsRewardLevelTypeKey(RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER) isEqualTo ConfigModelKeys.KEY_LINK_MEMBER_BENEFITS_PLATINUM_ELITE_URL
        RewardLevelTypes.getMemberBenefitsRewardLevelTypeKey(RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER) isEqualTo ConfigModelKeys.KEY_LINK_MEMBER_BENEFITS_PLATINUM_ELITE_URL
        RewardLevelTypes.getMemberBenefitsRewardLevelTypeKey(RewardLevelTypes.LevelType.PLATINUM_REFERRAL_MEMBER) isEqualTo ConfigModelKeys.KEY_LINK_MEMBER_BENEFITS_PLATINUM_ELITE_URL

        RewardLevelTypes.getMemberBenefitsRewardLevelTypeKey(RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER) isEqualTo ConfigModelKeys.KEY_LINK_MEMBER_BENEFITS_PLATINUM_PREMIER_ELITE_URL
        RewardLevelTypes.getMemberBenefitsRewardLevelTypeKey(RewardLevelTypes.LevelType.TITANIUM_REFERRAL_MEMBER) isEqualTo ConfigModelKeys.KEY_LINK_MEMBER_BENEFITS_PLATINUM_PREMIER_ELITE_URL

        RewardLevelTypes.getMemberBenefitsRewardLevelTypeKey(RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER) isEqualTo ConfigModelKeys.KEY_LINK_MEMBER_BENEFITS_PLATINUM_ELITE_AMBASSADOR_URL
        RewardLevelTypes.getMemberBenefitsRewardLevelTypeKey(RewardLevelTypes.LevelType.AMBASSADOR_REFERRAL_MEMBER) isEqualTo ConfigModelKeys.KEY_LINK_MEMBER_BENEFITS_PLATINUM_ELITE_AMBASSADOR_URL

        RewardLevelTypes.getMemberBenefitsRewardLevelTypeKey(RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER) isEqualTo ConfigModelKeys.KEY_LINK_MEMBER_BENEFITS_LIFETIME_STATUS_URL

        RewardLevelTypes.getMemberBenefitsRewardLevelTypeKey("default") isEqualTo ConfigModelKeys.KEY_LINK_MEMBER_BENEFITS_REWARDS_URL
    }

    @Test
    fun `isBasic check`() {
        RewardLevelTypes.isBasicMember(RewardLevelTypes.LevelCode.BASIC).isTrue()
        RewardLevelTypes.isBasicMember(RewardLevelTypes.LevelCode.GOLD).isFalse()
    }

    @Test
    fun `isGold check`() {
        RewardLevelTypes.isGoldMember(RewardLevelTypes.LevelCode.BASIC).isFalse()
        RewardLevelTypes.isGoldMember(RewardLevelTypes.LevelCode.GOLD).isTrue()
    }

    @Test
    fun `isPlatinum check`() {
        RewardLevelTypes.isPlatinumMember(RewardLevelTypes.LevelCode.PLATINUM).isTrue()
        RewardLevelTypes.isPlatinumMember(RewardLevelTypes.LevelCode.GOLD).isFalse()
    }

    @Test
    fun `isElite check`() {
        RewardLevelTypes.isEliteMember(RewardLevelTypes.LevelCode.PLATINUM).isTrue()
        RewardLevelTypes.isEliteMember(RewardLevelTypes.LevelCode.GOLD).isTrue()
        RewardLevelTypes.isEliteMember(RewardLevelTypes.LevelCode.BASIC).isFalse()
    }

    @Test
    fun `is total qualified spend visible all checks - part 1`() {
        RewardLevelTypes.isTotalQualifiedSpendTextVisible(
                RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER,
                true
        ).isTrue()
        RewardLevelTypes.isTotalQualifiedSpendTextVisible(
                RewardLevelTypes.LevelType.TITANIUM_REFERRAL_MEMBER,
                true
        ).isTrue()
        RewardLevelTypes.isTotalQualifiedSpendTextVisible(
                RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER,
                true
        ).isTrue()
        RewardLevelTypes.isTotalQualifiedSpendTextVisible(
                RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                true
        ).isTrue()
        RewardLevelTypes.isTotalQualifiedSpendTextVisible(
                RewardLevelTypes.LevelType.AMBASSADOR_REFERRAL_MEMBER,
                true
        ).isTrue()
        RewardLevelTypes.isTotalQualifiedSpendTextVisible(
                RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER,
                true
        ).isTrue()
        RewardLevelTypes.isTotalQualifiedSpendTextVisible(
                RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER,
                true
        ).isTrue()
        RewardLevelTypes.isTotalQualifiedSpendTextVisible(
                RewardLevelTypes.LevelType.PLATINUM_REFERRAL_MEMBER,
                true
        ).isTrue()
    }

    @Test
    fun `is total qualified spend visible all checks - part 2`() {
        RewardLevelTypes.isTotalQualifiedSpendTextVisible(
                RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER,
                true
        ).isTrue()
        RewardLevelTypes.isTotalQualifiedSpendTextVisible(
                RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER,
                true
        ).isTrue()
        RewardLevelTypes.isTotalQualifiedSpendTextVisible(
                RewardLevelTypes.LevelType.GOLD_REFERRAL_MEMBER,
                true
        ).isTrue()
        RewardLevelTypes.isTotalQualifiedSpendTextVisible(RewardLevelTypes.LevelType.BASIC_MGD_MEMBER, true).isFalse()

        RewardLevelTypes.isTotalQualifiedSpendTextVisible(
                RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER,
                false
        ).isTrue()
        RewardLevelTypes.isTotalQualifiedSpendTextVisible(
                RewardLevelTypes.LevelType.TITANIUM_REFERRAL_MEMBER,
                false
        ).isTrue()
        RewardLevelTypes.isTotalQualifiedSpendTextVisible(
                RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER,
                false
        ).isTrue()
        RewardLevelTypes.isTotalQualifiedSpendTextVisible(
                RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                false
        ).isTrue()
        RewardLevelTypes.isTotalQualifiedSpendTextVisible(
                RewardLevelTypes.LevelType.AMBASSADOR_REFERRAL_MEMBER,
                false
        ).isTrue()
        RewardLevelTypes.isTotalQualifiedSpendTextVisible(RewardLevelTypes.LevelType.BASIC_MGD_MEMBER, false).isFalse()
    }

    @Test
    fun `getRewardLevelDescription - all types `() {
        RewardLevelTypes.LevelType.BASIC_MRD_MEMBER.getRewardLevelDescription() isEqualTo RewardLevelTypes.LevelDescription.BASIC
        RewardLevelTypes.LevelType.BASIC_MGD_MEMBER.getRewardLevelDescription() isEqualTo RewardLevelTypes.LevelDescription.BASIC

        RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER.getRewardLevelDescription() isEqualTo RewardLevelTypes.LevelDescription.SILVER
        RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER.getRewardLevelDescription() isEqualTo RewardLevelTypes.LevelDescription.SILVER
        RewardLevelTypes.LevelType.SILVER_REFERRAL_MEMBER.getRewardLevelDescription() isEqualTo RewardLevelTypes.LevelDescription.SILVER

        RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER.getRewardLevelDescription() isEqualTo RewardLevelTypes.LevelDescription.GOLD
        RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER.getRewardLevelDescription() isEqualTo RewardLevelTypes.LevelDescription.GOLD
        RewardLevelTypes.LevelType.GOLD_REFERRAL_MEMBER.getRewardLevelDescription() isEqualTo RewardLevelTypes.LevelDescription.GOLD

        RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER.getRewardLevelDescription() isEqualTo RewardLevelTypes.LevelDescription.PLATINUM
        RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER.getRewardLevelDescription() isEqualTo RewardLevelTypes.LevelDescription.PLATINUM
        RewardLevelTypes.LevelType.PLATINUM_REFERRAL_MEMBER.getRewardLevelDescription() isEqualTo RewardLevelTypes.LevelDescription.PLATINUM

        RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER.getRewardLevelDescription() isEqualTo RewardLevelTypes.LevelDescription.TITANIUM
        RewardLevelTypes.LevelType.TITANIUM_REFERRAL_MEMBER.getRewardLevelDescription() isEqualTo RewardLevelTypes.LevelDescription.TITANIUM

        RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER.getRewardLevelDescription() isEqualTo RewardLevelTypes.LevelDescription.AMBASSADOR
        RewardLevelTypes.LevelType.AMBASSADOR_REFERRAL_MEMBER.getRewardLevelDescription() isEqualTo RewardLevelTypes.LevelDescription.AMBASSADOR
        RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER.getRewardLevelDescription() isEqualTo RewardLevelTypes.LevelDescription.TITANIUM

        "default".getRewardLevelDescription() isEqualTo RewardLevelTypes.LevelDescription.BASIC
    }

    @Test
    fun `given user qualifies to see cobrand ad, when that cobrand ad is a loyalty offer, then visible color banner must match member level - all checks`() {
        RewardLevelTypes.LevelType.BASIC_MRD_MEMBER.getCoBrandLoyaltyOfferColor() isEqualTo R.color.member_middle
        RewardLevelTypes.LevelType.BASIC_MGD_MEMBER.getCoBrandLoyaltyOfferColor() isEqualTo R.color.member_middle

        RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER.getCoBrandLoyaltyOfferColor() isEqualTo R.color.silver_middle
        RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER.getCoBrandLoyaltyOfferColor() isEqualTo R.color.silver_middle
        RewardLevelTypes.LevelType.SILVER_REFERRAL_MEMBER.getCoBrandLoyaltyOfferColor() isEqualTo R.color.silver_middle

        RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER.getCoBrandLoyaltyOfferColor() isEqualTo R.color.gold_middle
        RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER.getCoBrandLoyaltyOfferColor() isEqualTo R.color.gold_middle
        RewardLevelTypes.LevelType.GOLD_REFERRAL_MEMBER.getCoBrandLoyaltyOfferColor() isEqualTo R.color.gold_middle

        RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER.getCoBrandLoyaltyOfferColor() isEqualTo R.color.platinum_middle
        RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER.getCoBrandLoyaltyOfferColor() isEqualTo R.color.platinum_middle
        RewardLevelTypes.LevelType.PLATINUM_REFERRAL_MEMBER.getCoBrandLoyaltyOfferColor() isEqualTo R.color.platinum_middle

        RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER.getCoBrandLoyaltyOfferColor() isEqualTo R.color.titanium_middle
        RewardLevelTypes.LevelType.TITANIUM_REFERRAL_MEMBER.getCoBrandLoyaltyOfferColor() isEqualTo R.color.titanium_middle

        RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER.getCoBrandLoyaltyOfferColor() isEqualTo R.color.ambassador_middle
        RewardLevelTypes.LevelType.AMBASSADOR_REFERRAL_MEMBER.getCoBrandLoyaltyOfferColor() isEqualTo R.color.ambassador_middle
        RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER.getCoBrandLoyaltyOfferColor() isEqualTo R.color.titanium_middle

        "default".getCoBrandLoyaltyOfferColor() isEqualTo R.color.member_middle
    }

    @Test
    fun `isAlreadyRenewed Silver`() {
        RewardLevelTypes.isAlreadyRenewed(
                RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER,
                RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER
        ).isTrue()
        RewardLevelTypes.isAlreadyRenewed(
                RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER,
                RewardLevelTypes.LevelType.SILVER_REFERRAL_MEMBER
        ).isTrue()
        RewardLevelTypes.isAlreadyRenewed(
                RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER,
                RewardLevelTypes.LevelType.GOLD_REFERRAL_MEMBER
        ).isFalse()
    }

    @Test
    fun `isAlreadyRenewed Gold`() {
        RewardLevelTypes.isAlreadyRenewed(
                RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER,
                RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER
        ).isTrue()
        RewardLevelTypes.isAlreadyRenewed(
                RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER,
                RewardLevelTypes.LevelType.GOLD_REFERRAL_MEMBER
        ).isTrue()
        RewardLevelTypes.isAlreadyRenewed(
                RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER,
                RewardLevelTypes.LevelType.SILVER_REFERRAL_MEMBER
        ).isFalse()
    }

    @Test
    fun `isAlreadyRenewed Platinum`() {
        RewardLevelTypes.isAlreadyRenewed(
                RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER,
                RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER
        ).isTrue()
        RewardLevelTypes.isAlreadyRenewed(
                RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER,
                RewardLevelTypes.LevelType.PLATINUM_REFERRAL_MEMBER
        ).isTrue()
        RewardLevelTypes.isAlreadyRenewed(
                RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER,
                RewardLevelTypes.LevelType.GOLD_REFERRAL_MEMBER
        ).isFalse()
    }

    @Test
    fun `isAlreadyRenewed Titanium`() {
        RewardLevelTypes.isAlreadyRenewed(
                RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER,
                RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER
        ).isTrue()
        RewardLevelTypes.isAlreadyRenewed(
                RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER,
                RewardLevelTypes.LevelType.TITANIUM_REFERRAL_MEMBER
        ).isTrue()
        RewardLevelTypes.isAlreadyRenewed(
                RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER,
                RewardLevelTypes.LevelType.GOLD_REFERRAL_MEMBER
        ).isFalse()
    }

    @Test
    fun `getCheckMarkDrawable - allChecks`() {
        RewardLevelTypes.LevelType.BASIC_MRD_MEMBER.getCheckMarkDrawable() isEqualTo R.drawable.ic_arc_check_member_10
        RewardLevelTypes.LevelType.BASIC_MGD_MEMBER.getCheckMarkDrawable() isEqualTo R.drawable.ic_arc_check_member_10

        RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER.getCheckMarkDrawable() isEqualTo R.drawable.ic_arc_check_silver_10
        RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER.getCheckMarkDrawable() isEqualTo R.drawable.ic_arc_check_silver_10
        RewardLevelTypes.LevelType.SILVER_REFERRAL_MEMBER.getCheckMarkDrawable() isEqualTo R.drawable.ic_arc_check_silver_10

        RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER.getCheckMarkDrawable() isEqualTo R.drawable.ic_arc_check_gold_10
        RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER.getCheckMarkDrawable() isEqualTo R.drawable.ic_arc_check_gold_10
        RewardLevelTypes.LevelType.GOLD_REFERRAL_MEMBER.getCheckMarkDrawable() isEqualTo R.drawable.ic_arc_check_gold_10

        RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER.getCheckMarkDrawable() isEqualTo R.drawable.ic_arc_check_platinum_10
        RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER.getCheckMarkDrawable() isEqualTo R.drawable.ic_arc_check_platinum_10
        RewardLevelTypes.LevelType.PLATINUM_REFERRAL_MEMBER.getCheckMarkDrawable() isEqualTo R.drawable.ic_arc_check_platinum_10

        RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER.getCheckMarkDrawable() isEqualTo R.drawable.ic_arc_check_titanium_10
        RewardLevelTypes.LevelType.TITANIUM_REFERRAL_MEMBER.getCheckMarkDrawable() isEqualTo R.drawable.ic_arc_check_titanium_10
        RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER.getCheckMarkDrawable() isEqualTo R.drawable.ic_arc_check_titanium_10

        RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER.getCheckMarkDrawable() isEqualTo R.drawable.ic_arc_check_ambassador_10
        RewardLevelTypes.LevelType.AMBASSADOR_REFERRAL_MEMBER.getCheckMarkDrawable() isEqualTo R.drawable.ic_arc_check_ambassador_10

        "default".getCheckMarkDrawable() isEqualTo R.drawable.ic_arc_check_member_10
    }

    @Test
    fun `given reward level basic when to level type expect basic level type`() {
        // given
        val level = RewardLevelTypes.RewardsLevels.BASIC

        // when
        val result = level.toLevelType()

        // then
        result isEqualTo RewardLevelTypes.LevelType.BASIC_MRD_MEMBER
    }

    @Test
    fun `given reward level silver when to level type expect silver level type`() {
        // given
        val level = RewardLevelTypes.RewardsLevels.SILVER

        // when
        val result = level.toLevelType()

        // then
        result isEqualTo RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER
    }

    @Test
    fun `given reward level gold when to level type expect gold level type`() {
        // given
        val level = RewardLevelTypes.RewardsLevels.GOLD

        // when
        val result = level.toLevelType()

        // then
        result isEqualTo RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER
    }

    @Test
    fun `given reward level platinum when to level type expect platinum level type`() {
        // given
        val level = RewardLevelTypes.RewardsLevels.PLATINUM

        // when
        val result = level.toLevelType()

        // then
        result isEqualTo RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER
    }

    @Test
    fun `given reward level titanium when to level type expect titanium level type`() {
        // given
        val level = RewardLevelTypes.RewardsLevels.TITANIUM

        // when
        val result = level.toLevelType()

        // then
        result isEqualTo RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER
    }

    @Test
    fun `given reward level ambassador when to level type expect ambassador level type`() {
        // given
        val level = RewardLevelTypes.RewardsLevels.AMBASSADOR

        // when
        val result = level.toLevelType()

        // then
        result isEqualTo RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER
    }

    @Test
    fun `given reward level basic when to next level expect silver`() {
        // given
        val level = RewardLevelTypes.RewardsLevels.BASIC

        // when
        val result = level.toNextLevel()

        // then
        result isEqualTo RewardLevelTypes.RewardsLevels.SILVER
    }

    @Test
    fun `given reward level silver when to next level expect gold`() {
        // given
        val level = RewardLevelTypes.RewardsLevels.SILVER

        // when
        val result = level.toNextLevel()

        // then
        result isEqualTo RewardLevelTypes.RewardsLevels.GOLD
    }

    @Test
    fun `given reward level gold when to next level expect platinum`() {
        // given
        val level = RewardLevelTypes.RewardsLevels.GOLD

        // when
        val result = level.toNextLevel()

        // then
        result isEqualTo RewardLevelTypes.RewardsLevels.PLATINUM
    }

    @Test
    fun `given reward level platinum when to next level expect titanium`() {
        // given
        val level = RewardLevelTypes.RewardsLevels.PLATINUM

        // when
        val result = level.toNextLevel()

        // then
        result isEqualTo RewardLevelTypes.RewardsLevels.TITANIUM
    }

    @Test
    fun `given reward level titanium when to next level expect ambassador`() {
        // given
        val level = RewardLevelTypes.RewardsLevels.TITANIUM

        // when
        val result = level.toNextLevel()

        // then
        result isEqualTo RewardLevelTypes.RewardsLevels.AMBASSADOR
    }

    @Test
    fun `given reward level ambassador when to next level expect null`() {
        // given
        val level = RewardLevelTypes.RewardsLevels.AMBASSADOR

        // when
        val result = level.toNextLevel()

        // then
        result.isNull()
    }

    @Test
    fun `given reward level silver when target is greater than silver expect false`() {
        // given
        val level = RewardLevelTypes.RewardsLevels.SILVER

        // when
        val result = level.isGreaterThanOrEqualTo(RewardLevelTypes.RewardsLevels.AMBASSADOR)

        // then
        result.isFalse()
    }

    @Test
    fun `given reward level silver when target is equal to silver expect true`() {
        // given
        val level = RewardLevelTypes.RewardsLevels.SILVER

        // when
        val result = level.isGreaterThanOrEqualTo(RewardLevelTypes.RewardsLevels.SILVER)

        // then
        result.isTrue()
    }

    @Test
    fun `given reward level silver when target is less than silver expect true`() {
        // given
        val level = RewardLevelTypes.RewardsLevels.SILVER

        // when
        val result = level.isGreaterThanOrEqualTo(RewardLevelTypes.RewardsLevels.BASIC)

        // then
        result.isTrue()
    }

    @Test
    fun `given reward level gold when target is greater than gold expect false`() {
        // given
        val level = RewardLevelTypes.RewardsLevels.GOLD

        // when
        val result = level.isGreaterThanOrEqualTo(RewardLevelTypes.RewardsLevels.AMBASSADOR)

        // then
        result.isFalse()
    }

    @Test
    fun `given reward level gold when target is equal to gold expect true`() {
        // given
        val level = RewardLevelTypes.RewardsLevels.GOLD

        // when
        val result = level.isGreaterThanOrEqualTo(RewardLevelTypes.RewardsLevels.GOLD)

        // then
        result.isTrue()
    }

    @Test
    fun `given reward level gold when target is less than gold expect true`() {
        // given
        val level = RewardLevelTypes.RewardsLevels.GOLD

        // when
        val result = level.isGreaterThanOrEqualTo(RewardLevelTypes.RewardsLevels.BASIC)

        // then
        result.isTrue()
    }

    @Test
    fun `given reward level platinum when target is greater than platinum expect false`() {
        // given
        val level = RewardLevelTypes.RewardsLevels.PLATINUM

        // when
        val result = level.isGreaterThanOrEqualTo(RewardLevelTypes.RewardsLevels.AMBASSADOR)

        // then
        result.isFalse()
    }

    @Test
    fun `given reward level platinum when target is equal to platinum expect true`() {
        // given
        val level = RewardLevelTypes.RewardsLevels.PLATINUM

        // when
        val result = level.isGreaterThanOrEqualTo(RewardLevelTypes.RewardsLevels.PLATINUM)

        // then
        result.isTrue()
    }

    @Test
    fun `given reward level platinum when target is less than platinum expect true`() {
        // given
        val level = RewardLevelTypes.RewardsLevels.PLATINUM

        // when
        val result = level.isGreaterThanOrEqualTo(RewardLevelTypes.RewardsLevels.BASIC)

        // then
        result.isTrue()
    }

    @Test
    fun `given reward level titanium when target is greater than titanium expect false`() {
        // given
        val level = RewardLevelTypes.RewardsLevels.TITANIUM

        // when
        val result = level.isGreaterThanOrEqualTo(RewardLevelTypes.RewardsLevels.AMBASSADOR)

        // then
        result.isFalse()
    }

    @Test
    fun `given reward level titanium when target is equal to titanium expect true`() {
        // given
        val level = RewardLevelTypes.RewardsLevels.TITANIUM

        // when
        val result = level.isGreaterThanOrEqualTo(RewardLevelTypes.RewardsLevels.TITANIUM)

        // then
        result.isTrue()
    }

    @Test
    fun `given reward level titanium when target is less than titanium expect true`() {
        // given
        val level = RewardLevelTypes.RewardsLevels.TITANIUM

        // when
        val result = level.isGreaterThanOrEqualTo(RewardLevelTypes.RewardsLevels.BASIC)

        // then
        result.isTrue()
    }

    @Test
    fun `given reward level ambassador when target is equal to ambassador expect true`() {
        // given
        val level = RewardLevelTypes.RewardsLevels.AMBASSADOR

        // when
        val result = level.isGreaterThanOrEqualTo(RewardLevelTypes.RewardsLevels.AMBASSADOR)

        // then
        result.isTrue()
    }

    @Test
    fun `given reward level ambassador when target is less than ambassador expect true`() {
        // given
        val level = RewardLevelTypes.RewardsLevels.AMBASSADOR

        // when
        val result = level.isGreaterThanOrEqualTo(RewardLevelTypes.RewardsLevels.BASIC)

        // then
        result.isTrue()
    }

    @Test
    fun `given reward level basic when target is greater than basic expect false`() {
        // given
        val level = RewardLevelTypes.RewardsLevels.BASIC

        // when
        val result = level.isGreaterThanOrEqualTo(RewardLevelTypes.RewardsLevels.AMBASSADOR)

        // then
        result.isFalse()
    }

    @Test
    fun `given reward level basic when target is equal to basic expect true`() {
        // given
        val level = RewardLevelTypes.RewardsLevels.BASIC

        // when
        val result = level.isGreaterThanOrEqualTo(RewardLevelTypes.RewardsLevels.BASIC)

        // then
        result.isTrue()
    }
}
