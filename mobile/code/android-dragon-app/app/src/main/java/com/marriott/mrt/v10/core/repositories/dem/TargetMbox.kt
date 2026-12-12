package com.marriott.mrt.v10.core.repositories.dem

import androidx.annotation.RawRes
import com.marriott.mrt.R
import com.marriott.mrt.core.config.AppConfig

/**
 * Define all the mboxes here
 */
interface TargetMbox {

    //Mboxes for HOME
    companion object {
        // Position For Home
        const val POSITION_HOME_HERO = 0
        const val POSITION_HOME_HEADER = 1
        const val POSITION_HOME_NOTICE_BANNER = 2
        const val POSITION_HOME_IN_STAY_TRIP = 3 // In-Stay Trip - used only in the Look Home Redesign
        const val POSITION_HOME_CREDIT_CARD = 4
        const val POSITION_HOME_RECENTLY_VIEWED = 5
        const val POSITION_HOME_CATEGORY_SEARCH = 6
        const val POSITION_HOME_BOOKING_OFFER = 7
        const val POSITION_HOME_PROMO_CENTRAL = 8
        const val POSITION_HOME_PRIMARY_OFFERS = 9
        const val POSITION_HOME_DESTINATION = 10
        const val POSITION_HOME_ACTIVITIES = 11 // Things To Do
        const val POSITION_HOME_FNB = 12
        const val POSITION_HOME_PROMOTIONS = 13
        const val POSITION_HOME_PROMOTION_EXPLORE = 14
        const val POSITION_HOME_PROMOTION_DEMO_VIDEO = 15
        const val POSITION_HOME_HOOK_TO_DISCOVER = 16

        // Position for Booking
        const val POSITION_PICK_UP_WHERE_YOU_LEFT_OFF = 0
        const val POSITION_BOOKING_HOTELS_NEARBY = 1
        const val POSITION_BOOKING_RECENTLY_VIEWED = 2
        const val POSITION_BOOKING_FAVORITES = 3
        const val POSITION_BOOKING_RECENT_STAYS = 4
        const val POSITION_BOOKING_OFFERS = 5
        const val POSITION_BOOKING_DESTINATIONS = 6
        const val POSITION_BOOKING_FEATURED_DESTINATIONS = 7
        const val POSITION_BOOKING_PROMOTIONS_EXPLORE = 8
        const val POSITION_BOOKING_BRANDS_HEADER_EXPLORE = 9
        const val POSITION_BOOKING_LUXURY = 10
        const val POSITION_BOOKING_PREMIUM = 11
        const val POSITION_BOOKING_SELECT = 12
        const val POSITION_BOOKING_MIDSCALE = 13
        const val POSITION_LONGER_STAYS = 14
        const val POSITION_LAST_DEBUG_EASTER_EGG = Integer.MAX_VALUE //should always be last item

        // Position For My Account
        const val POSITION_MY_ACCOUNT_ARC_ITEM = 0
        const val POSITION_MY_ACCOUNT_STATUS_ITEM = 1
        const val POSITION_MY_ACCOUNT_ACTIVITY_ITEM = 2
        const val POSITION_MY_ACCOUNT_FNC = 3
        const val POSITION_MY_ACCOUNT_SNA = 4
        const val POSITION_MY_ACCOUNT_USER_PROMOTIONS_AND_OFFERS = 5
        const val POSITION_MY_WELCOME_TO_THE_PROGRAM = 6
        const val POSITION_MY_ACCOUNT_USER_NEW_PROMOTIONS = 7
        const val POSITION_MY_ACCOUNT_AMBASSADOR_CONCIERGE_AGENT_SUPPORT = 8
        const val POSITION_MY_ACCOUNT_PROMOTIONS = 9
        const val POSITION_MY_ACCOUNT_ADDITIONAL_INFO_LIST = 10
        const val POSITION_MY_ACCOUNT_CREDIT_CARD = 11
        const val POSITION_MY_ACCOUNT_FOOTER = 12
        const val POSITION_MY_WELCOME_TO_THE_PROGRAM_DEFAULT = 13

        // Position For Account Tab Refresh
        const val POSITION_ACCOUNT_HUB_HEADER_ARC_ITEM = 0
        const val POSITION_ACCOUNT_HUB_WELCOME_VIDEO = POSITION_ACCOUNT_HUB_HEADER_ARC_ITEM + 1
        const val POSITION_ACCOUNT_HUB_POINTS_CENTRAL_HEADER = POSITION_ACCOUNT_HUB_WELCOME_VIDEO + 1
        const val POSITION_ACCOUNT_HUB_POINTS_CENTRAL_CAROUSEL = POSITION_ACCOUNT_HUB_POINTS_CENTRAL_HEADER + 1
        const val POSITION_ACCOUNT_HUB_REWARDS_HEADER = POSITION_ACCOUNT_HUB_POINTS_CENTRAL_CAROUSEL + 1
        const val POSITION_ACCOUNT_HUB_NO_ACTIVE_REWARDS_HEADER = POSITION_ACCOUNT_HUB_POINTS_CENTRAL_CAROUSEL + 1
        const val POSITION_ACCOUNT_HUB_NO_ACTIVE_REWARDS = POSITION_ACCOUNT_HUB_NO_ACTIVE_REWARDS_HEADER + 1
        const val POSITION_ACCOUNT_HUB_FNC_REWARDS = POSITION_ACCOUNT_HUB_NO_ACTIVE_REWARDS + 1
        const val POSITION_ACCOUNT_HUB_NUA_REWARDS = POSITION_ACCOUNT_HUB_FNC_REWARDS + 1
        const val POSITION_ACCOUNT_HUB_REWARDS_EXPIRING_SOON = POSITION_ACCOUNT_HUB_NUA_REWARDS + 1
        const val POSITION_ACCOUNT_HUB_AMBASSADOR_CONCIERGE_AGENT_SUPPORT = POSITION_ACCOUNT_HUB_REWARDS_EXPIRING_SOON + 1
        const val POSITION_ACCOUNT_HUB_PROMOTION_HEADER = POSITION_ACCOUNT_HUB_AMBASSADOR_CONCIERGE_AGENT_SUPPORT + 1
        const val POSITION_ACCOUNT_HUB_PROMOTION_ITEM = POSITION_ACCOUNT_HUB_PROMOTION_HEADER + 1
        const val POSITION_ACCOUNT_HUB_BENEFITS_CAROUSEL_HEADER = POSITION_ACCOUNT_HUB_PROMOTION_ITEM + 1
        const val POSITION_ACCOUNT_HUB_BENEFITS_CAROUSEL = POSITION_ACCOUNT_HUB_BENEFITS_CAROUSEL_HEADER + 1
        const val POSITION_ACCOUNT_HUB_WELCOME_VIDEO_DEFAULT = POSITION_ACCOUNT_HUB_BENEFITS_CAROUSEL + 1

        //USED FOR CONTENT WITHIN LOYALTY ARC "PROGRAM BENEFITS" on My Account
        const val POSITION_MY_ACCOUNT_CREDIT_CARD_ARC = 0
        const val POSITION_MY_ACCOUNT_LOYALTY_ARC = 1

        // Position for loyalty earning summary tile items
        const val EARNING_SUMMARY_WHAT_YOU_EARNED_HEADER = 0
        const val EARNING_SUMMARY_EXPLORE_NEW_BENEFITS_ITEM = EARNING_SUMMARY_WHAT_YOU_EARNED_HEADER + 1
        const val EARNING_SUMMARY_ENC_ITEM = EARNING_SUMMARY_EXPLORE_NEW_BENEFITS_ITEM + 1
        const val EARNING_SUMMARY_POINTS_ITEM = EARNING_SUMMARY_ENC_ITEM + 1
        const val EARNING_SUMMARY_COBRAND_ITEM = EARNING_SUMMARY_POINTS_ITEM + 1
        const val EARNING_SUMMARY_PROMOTION_MESSAGE_ITEM = EARNING_SUMMARY_COBRAND_ITEM + 1
        const val EARNING_SUMMARY_VIEW_ACTIVITY_CTA_ITEM = EARNING_SUMMARY_PROMOTION_MESSAGE_ITEM + 1

        // Positions for Loyalty Earn and Redeem items
        // for both Earn and Redeem
        const val FEATURED_POSITION = 0
        const val QUICK_WAY_TO_EARN_REWARDS_IN_REACH_POSITION = FEATURED_POSITION + 1
        const val STAYS_HERO_CAROUSEL_POSITION = QUICK_WAY_TO_EARN_REWARDS_IN_REACH_POSITION + 1

        const val EARN_STAYS_EXPERIENCES_POSITION = STAYS_HERO_CAROUSEL_POSITION + 1 //Only for Earn page
        const val DINING_POSITION = EARN_STAYS_EXPERIENCES_POSITION + 1 //for both Earn and Redeem

        //Only for Earn page
        const val EARN_EXPERIENCE_POSITION = DINING_POSITION + 1
        const val EARN_TRAVEL_POSITION = EARN_EXPERIENCE_POSITION + 1
        const val EARN_TRAVEL_MORE_POSITION = EARN_TRAVEL_POSITION + 1
        const val EARN_SHOPPING_POSITION = EARN_TRAVEL_MORE_POSITION + 1
        const val EARN_CREDIT_CARD_POSITION = EARN_SHOPPING_POSITION + 1
        const val TRANSFER_POINTS_TO_EARN_POSITION = EARN_CREDIT_CARD_POSITION + 1
        const val EARN_MORE_POSITION = TRANSFER_POINTS_TO_EARN_POSITION + 1

        //Only for Redeem page
        const val REDEEM_STAYS_WISHLIST_POSITION = STAYS_HERO_CAROUSEL_POSITION + 1
        const val REDEEM_STAYS_EXPERIENCES_POSITION = REDEEM_STAYS_WISHLIST_POSITION + 1
        const val REDEEM_EXPERIENCE_POSITION = REDEEM_STAYS_EXPERIENCES_POSITION + 1
        const val REDEEM_TRAVEL_POSITION = REDEEM_EXPERIENCE_POSITION + 1
        const val REDEEM_TRAVEL_MORE_POSITION = REDEEM_TRAVEL_POSITION + 1
        const val REDEEM_SHOPPING_POSITION = REDEEM_TRAVEL_MORE_POSITION + 1
        const val REDEEM_SHOPPING_MORE_POSITION = REDEEM_SHOPPING_POSITION + 1
        const val REDEEM_TRANSFER_POSITION = REDEEM_SHOPPING_MORE_POSITION + 1
        const val REDEEM_MORE_POSITION = REDEEM_TRANSFER_POSITION + 1
    }

    enum class Home(
            val mbox: String,
            @RawRes val localResourceId: Int,
            val position: Int,
    ) {
        // Hero
        TARGET_KEY_HOME_HERO(AppConfig.TARGET_KEY_HOME_HERO, R.raw.look_default_home_herotile, POSITION_HOME_HERO),

        // Cobrand
        TARGET_KEY_HOME_SMALL_CREDITCARD(AppConfig.TARGET_KEY_HOME_SMALL_CREDITCARD, 0, POSITION_HOME_CREDIT_CARD),
        TARGET_KEY_GUEST_HOME_SMALL_CREDITCARD(
            mbox = AppConfig.TARGET_KEY_GUEST_HOME_SMALL_CREDITCARD,
            localResourceId = 0,
            position = POSITION_HOME_CREDIT_CARD
        ),

        // Destination To Explore 值得探索的目的地
        TARGET_KEY_HOME_DESTINATION(AppConfig.TARGET_KEY_HOME_DESTINATION, 0, POSITION_HOME_DESTINATION),

        // Dine & Earn 享受餐饮，赚取积分
        TARGET_KEY_HOME_FNB(AppConfig.TARGET_KEY_HOME_FNB, 0, POSITION_HOME_FNB),

        // Explore More With Marriott 入住万豪酒店 探索更多精彩
        TARGET_KEY_HOME_PROMOTION_EXPLORE(
                AppConfig.TARGET_KEY_HOME_PROMOTION_EXPLORE,
                0,
                POSITION_HOME_PROMOTION_EXPLORE
        ),

        // Recommend For You in new Workspace
        TARGET_KEY_HOME_RECOMMEND_FOR_YOU(AppConfig.TARGET_KEY_HOME_RECOMMEND_FOR_YOU, 0, -1),

        // Home Flexible Lineup - position is set to -1 to avoid being added to the lineup. Only used
        // for getting the order in which the content lanes should be displayed.
        TARGET_KEY_HOME_FLEXIBLE_LINEUP(AppConfig.TARGET_KEY_HOME_FLEXIBLE_LINEUP, 0, -1),

        // Category Search - position is set to -1 to avoid being added to the lineup. This is a dependency of the Home Hero.
        // when HomeHero demContent.layoutHint == "hero_AltSearchBottom" will load this mbox
        TARGET_KEY_HOME_CATEGORY_SEARCH(AppConfig.TARGET_KEY_HOME_CATEGORY_SEARCH, 0, -1),

        TARGET_KEY_HOME_NOTICE_BANNER(AppConfig.TARGET_KEY_HOME_NOTICE_BANNER, 0, -1);

        override fun toString(): String = mbox
    }

    //Mboxes for Booking
    enum class Booking(val mbox: String, @RawRes val localResourceId: Int, val position: Int) {
        BOOKING_OFFERS(AppConfig.TARGET_KEY_BOOKING_OFFERS, 0, POSITION_BOOKING_OFFERS),
        BOOKING_FEATURED_DESTINATION(
                AppConfig.TARGET_KEY_BOOKING_FEATURED_DESTINATIONS,
                0,
                POSITION_BOOKING_FEATURED_DESTINATIONS
        ),
        BOOKING_PROMOTIONS_EXPLORE(
                AppConfig.TARGET_KEY_BOOKING_PROMOTIONS_EXPLORE,
                0,
                POSITION_BOOKING_PROMOTIONS_EXPLORE
        ),
        BOOKING_LUXURY(AppConfig.TARGET_KEY_BOOKING_LUXURY, R.raw.book_brand_luxury, POSITION_BOOKING_LUXURY),
        BOOKING_PREMIUM(AppConfig.TARGET_KEY_BOOKING_PREMIUM, R.raw.book_brandpremium, POSITION_BOOKING_PREMIUM),
        BOOKING_SELECT(AppConfig.TARGET_KEY_BOOKING_SELECT, R.raw.book_brandselect, POSITION_BOOKING_SELECT),
        BOOKING_MIDSCALE(
                AppConfig.TARGET_KEY_BOOKING_MIDSCALE,
                R.raw.book_brand_midscale,
                POSITION_BOOKING_MIDSCALE
        ),
        BOOKING_LONGER_STAYS(
                AppConfig.TARGET_KEY_BOOKING_LONGER_STAYS,
                R.raw.book_brandlongerstays,
                POSITION_LONGER_STAYS
        ),
        REVIEW_RESERVATION_CREDIT_CARD(AppConfig.TARGET_KEY_REVIEW_RESERVATION_CREDIT_CARD, 0, 0)
    }

    //Mboxes for MyAccount
    enum class MyAccount(val mbox: String, @RawRes val localResourceId: Int, val position: Int) {
        AMB_ACCOUNT_SUPPORT_NUMBER(
                AppConfig.TARGET_KEY_AMB_SUPPORT_NUMBER,
                0,
                POSITION_MY_ACCOUNT_AMBASSADOR_CONCIERGE_AGENT_SUPPORT
        ),
        MY_ACCOUNT_WELCOME_TO_THE_PROGRAM(
                AppConfig.TARGET_KEY_WELCOME_TO_THE_PROGRAM,
                0,
                POSITION_HOME_PROMOTION_DEMO_VIDEO
        ),
        ACCOUNT_HUB_LOYALTY_OFFER(
                AppConfig.TARGET_KEY_ACCOUNT_LOYALTY_OFFER,
                0,
                POSITION_ACCOUNT_HUB_PROMOTION_ITEM
        ),
        ACCOUNT_HUB_LOYALTY_ACTIVATION(
                AppConfig.TARGET_KEY_ACCOUNT_LOYALTY_ACTIVATION,
                0,
                POSITION_ACCOUNT_HUB_PROMOTION_ITEM
        );

    }

    //Mboxes for Trips
    enum class Trips(val mbox: String, @RawRes val localResourceId: Int) {
        RESERVATION_DETAILS_SMB_RESERVATION(AppConfig.TARGET_KEY_RESERVATION_DETAILS_SMB_RESERVATION, 0),
        STAY_DETAILS_SHOPPING(AppConfig.TARGET_KEY_STAY_DETAILS_PROMOTIONS, 0),
        STAY_DETAILS_BRAND_CONTENT(AppConfig.TARGET_KEY_STAY_DETAILS_BRAND_CONTENT, 0)
    }

    enum class Discover(val mbox: String, @RawRes val localResourceId: Int) {
        INSPIRATION_DESTINATION(
                AppConfig.TARGET_KEY_DISCOVER_INSPIRATION_DESTINATION,
                R.raw.discover_default_inspiration_destination
        ),
        INSPIRATION_MERCHANDISING(
                AppConfig.TARGET_KEY_DISCOVER_INSPIRATION_MERCHANDISING,
                R.raw.discover_default_inspiration_merchandising
        ),
        INSPIRATION_DAILY_POSTER(
                AppConfig.TARGET_KEY_DISCOVER_INSPIRATION_DAILY_POSTER,
                R.raw.discover_default_inspiration_daily_poster
        ),
        BRAND(AppConfig.TARGET_KEY_DISCOVER_BRAND, 0)
    }

    //Mbox for Select Payment Info
    enum class SelectPaymentInfo(val mbox: String) {
        SELECT_PAYMENT_INFO_CREDIT_CARD(AppConfig.TARGET_KEY_SELECT_PAYMENT_INFO_CREDIT_CARD),
        SELECT_PAYMENT_INFO_ACCOUNT_CREDIT_CARD(AppConfig.TARGET_KEY_SELECT_PAYMENT_INFO_ACCOUNT_CREDIT_CARD)
    }

    //Mbox for Reservation Confirmation
    enum class ReservationConfirmation(val mbox: String) {
        RESERVATION_CONFIRMATION_CREDIT_CARD(AppConfig.TARGET_KEY_RESERVATION_CONFIRMATION_CREDIT_CARD)
    }

    //Mbox for Hotel Details
    enum class HotelDetails(val mbox: String) {
        HOTEL_DETAILS_MAX(AppConfig.TARGET_KEY_HOTEL_DETAILS_MAX)
    }

    //Mbox for Cobrand
    class Cobrand(val mbox: String, @RawRes val localResourceId: Int, val position: Int)

    //Mbox for Onboarding
    enum class Onboarding(val mbox: String) {
        ONBOARDING_OFFER(AppConfig.TARGET_KEY_ONBOARDING_OFFER),
    }

    enum class Benefits(val mbox: String) {
        ACCOUNT_LOYALTY_SILVER_BENEFITS_COBRAND(
            AppConfig.TARGET_KEY_ACCOUNT_LOYALTY_SILVER_BENEFITS_COBRAND
        )
    }

    /**
     * Only for China
     * Mbox for launch ads
     */
    enum class LaunchAds(val mbox: String) {
        TARGET_KEY_LAUNCH_ADS(
                AppConfig.TARGET_KEY_LAUNCH_ADS
        )
    }

    enum class AccountSignout(val mbox: String, @RawRes val localResourceId: Int) {
        REDEEM(
            AppConfig.TARGET_KEY_ACCOUNT_SIGNOUT_REDEEM,
            R.raw.account_default_signout_redeem
        ),
        EARN(
            AppConfig.TARGET_KEY_ACCOUNT_SIGNOUT_EARN,
            R.raw.account_default_signout_earn
        ),
    }
}
