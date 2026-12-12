package com.marriott.mrt.v10.core.config

/**
 * Object holds the reference of all mbox names in Target
 */
object TargetMboxNames {

    /**
     * Home Screen Mboxes
     */
    const val TARGET_KEY_HOME_SMALL_CREDITCARD_DEV = "CNAPP_HomeSmallCard_Dev"
    const val TARGET_KEY_HOME_SMALL_CREDITCARD_PROD = "CNAPP_HomeSmallCard_Prod"

    const val TARGET_KEY_GUEST_HOME_SMALL_CREDITCARD_DEV = "CNAPP_Guest_Cobrand_HomeSmallCard_Dev"
    const val TARGET_KEY_GUEST_HOME_SMALL_CREDITCARD_PROD = "CNAPP_Guest_Cobrand_HomeSmallCard_Prod"

    const val TARGET_KEY_HOME_DESTINATION_DEV = "CNAPP_Home_Destination_Android_Dev"
    const val TARGET_KEY_HOME_DESTINATION_PROD = "CNAPP_Home_Destination_Android_Prod"

    const val TARGET_KEY_HOME_FNB_DEV = "CNAPP_Home_DineandEarn_Android_Dev"
    const val TARGET_KEY_HOME_FNB_PROD = "CNAPP_Home_DineandEarn_Android_Prod"

    const val TARGET_KEY_HOME_PROMOTION_EXPLORE_DEV = "CNAPP_Home_ExpWithMarriott_Android_Dev"
    const val TARGET_KEY_HOME_PROMOTION_EXPLORE_PROD = "CNAPP_Home_ExpWithMarriott_Android_Prod"

    const val TARGET_KEY_HOME_RECOMMEND_FOR_YOU_DEV = "CNAPP_Home_MarriottPromo_Android_Dev"
    const val TARGET_KEY_HOME_RECOMMEND_FOR_YOU_PROD = "CNAPP_Home_MarriottPromo_Android_Prod"

    const val TARGET_KEY_HOME_DISCOVER_HERO_DEV = "CNAPP_HomeHero_Android_Dev"
    const val TARGET_KEY_HOME_DISCOVER_HERO_PROD = "CNAPP_HomeHero_Android_Prod"

    const val TARGET_KEY_HOME_FLEXIBLE_LINEUP_DEV = "CNAPP_Home_Lineup_Android_Dev"
    const val TARGET_KEY_HOME_FLEXIBLE_LINEUP_PROD = "CNAPP_Home_Lineup_Android_Prod"

    const val TARGET_KEY_HOME_CATEGORY_SEARCH_DEV = "CNAPP_Home_AltSearch_Android_Dev"
    const val TARGET_KEY_HOME_CATEGORY_SEARCH_PROD = "CNAPP_Home_AltSearch_Android_Prod"

    const val TARGET_KEY_HOME_NOTICE_BANNER_DEV = "CNAPP_Home_NoticeBanner_Android_Dev"
    const val TARGET_KEY_HOME_NOTICE_BANNER_PROD = "CNAPP_Home_NoticeBanner_Android_Prod"

    /**
     * Booking Mboxes
     */
    const val TARGET_KEY_BOOKING_OFFERS_DEV = "CNAPP_Book_HotelDeals_Android_Dev"
    const val TARGET_KEY_BOOKING_OFFERS_PROD = "CNAPP_Book_HotelDeals_Android_Prod"

    const val TARGET_KEY_BOOKING_FEATURED_DESTINATIONS_DEV = "CNAPP_Book_Destination_Android_Dev"
    const val TARGET_KEY_BOOKING_FEATURED_DESTINATIONS_PROD = "CNAPP_Book_Destination_Android_Prod"

    const val TARGET_KEY_BOOKING_PROMOTIONS_EXPLORE_DEV = "CNAPP_Book_ExpWithMarriott_Android_Dev"
    const val TARGET_KEY_BOOKING_PROMOTIONS_EXPLORE_PROD = "CNAPP_Book_ExpWithMarriott_Android_Prod"

    //Local MBoxes that load from json files stored on device.
    const val LOCAL_DEM_PREFIX = "Local_"
    const val TARGET_KEY_BOOKING_LUXURY = "${LOCAL_DEM_PREFIX}BookExplore_Luxury"
    const val TARGET_KEY_BOOKING_PREMIUM = "${LOCAL_DEM_PREFIX}BookExplore_Premium"
    const val TARGET_KEY_BOOKING_SELECT = "${LOCAL_DEM_PREFIX}BookExplore_Select"
    const val TARGET_KEY_BOOKING_MIDSCALE = "${LOCAL_DEM_PREFIX}BookExplore_Midscale"
    const val TARGET_KEY_BOOKING_LONGER_STAYS = "${LOCAL_DEM_PREFIX}BookExplore_Longer_Stays"

    const val TARGET_KEY_AMB_SUPPORT_NUMBER_DEV = "CNAPP_AmbassadorContact_Dev"
    const val TARGET_KEY_AMB_SUPPORT_NUMBER_PROD = "CNAPP_AmbassadorContact_Prod"

    /**
     * Review Reservation MBox
     */
    const val TARGET_KEY_REVIEW_RESERVATION_CREDIT_CARD_DEV = "CNAPP_ReviewResCreditCard_Dev"
    const val TARGET_KEY_REVIEW_RESERVATION_CREDIT_CARD_PROD = "CNAPP_ReviewResCreditCard_Prod"

    /**
     * Select Payment Info MBox
     */
    const val TARGET_KEY_SELECT_PAYMENT_INFO_CREDIT_CARD_DEV = "CNAPP_ManagePaymentCreditCard_Dev"
    const val TARGET_KEY_SELECT_PAYMENT_INFO_CREDIT_CARD_PROD = "CNAPP_ManagePaymentCreditCard_Prod"

    /**
     * Select Payment Info MBox - Loyalty Flow
     */
    const val TARGET_KEY_SELECT_PAYMENT_INFO_ACCOUNT_CREDIT_CARD_DEV = "CNAPP_ManagePaymentCreditCardAccount_Dev"
    const val TARGET_KEY_SELECT_PAYMENT_INFO_ACCOUNT_CREDIT_CARD_PROD = "CNAPP_ManagePaymentCreditCardAccount_Prod"

    /**
     * Res Confirmation MBox
     */
    const val TARGET_KEY_RESERVATION_CONFIRMATION_CREDIT_CARD_DEV = "CNAPP_ResConfCreditCard_Dev"
    const val TARGET_KEY_RESERVATION_CONFIRMATION_CREDIT_CARD_PROD = "CNAPP_ResConfCreditCard_Prod"

    /**
     * Reservation Details MBox - SMB Reservations
     */
    const val TARGET_KEY_RESERVATION_DETAILS_SMB_RESERVATION = "ResDetails1Standard"

    /**
     * Hotel Details Max MBox
     */
    const val TARGET_KEY_HOTEL_DETAILS_MAX_DEV = "Android_HotelDetailsBrandContent_Dev"
    const val TARGET_KEY_HOTEL_DETAILS_MAX_PROD = "Android_HotelDetailsBrandContent_Prod"

    /**
     * Stay Details Promotion MBox
     */
    const val TARGET_KEY_STAY_DETAILS_PROMOTIONS_DEV = "CNAPP_Trips_Promotions_Android_Dev"
    const val TARGET_KEY_STAY_DETAILS_PROMOTIONS_PROD = "CNAPP_Trips_Promotions_Android_Prod"

    /**
     * Onboarding MBox
     */
    const val TARGET_KEY_ONBOARDING_OFFER_DEV = "CNAPP_AppOnboardingOffer_Android_Dev"
    const val TARGET_KEY_ONBOARDING_OFFER_PROD = "CNAPP_AppOnboardingOffer_Android_Prod"

    /**
     * StayDetails Brand Content - Max Properties
     */
    const val TARGET_KEY_STAY_DETAILS_BRAND_CONTENT_DEV = "Android_StayDetailsBrandContent_Dev"
    const val TARGET_KEY_STAY_DETAILS_BRAND_CONTENT_PROD = "Android_StayDetailsBrandContent_Prod"

    /**
     * Welcome to the program Mbox
     */
    const val TARGET_KEY_WELCOME_TO_THE_PROGRAM_DEV = "CNAPP_Account_WelcomeVideo_Dev"
    const val TARGET_KEY_WELCOME_TO_THE_PROGRAM_PROD = "CNAPP_Account_WelcomeVideo_Prod"

    /**
     * Account Loyalty Offer CoBrand MBox
     */
    const val TARGET_KEY_ACCOUNT_LOYALTY_OFFER_DEV = "CNAPP_AccountLoyaltyCoBrand_Dev"
    const val TARGET_KEY_ACCOUNT_LOYALTY_OFFER_PROD = "CNAPP_AccountLoyaltyCoBrand_Prod"

    /**
     * Account Hub Loyalty Activation MBox
     */
    const val TARGET_KEY_ACCOUNT_LOYALTY_ACTIVATION_DEV = "CNAPP_Account_ExpMore_Android_Dev"
    const val TARGET_KEY_ACCOUNT_LOYALTY_ACTIVATION_PROD = "CNAPP_Account_ExpMore_Android_Prod"

    /**
     * Account Hub Loyalty Silver Benefits Co-Brand MBox
     */
    const val TARGET_KEY_ACCOUNT_LOYALTY_SILVER_BENEFITS_COBRAND_DEV = "CNAPP_AccountLoyaltySilverBenefitsCoBrand_Dev"
    const val TARGET_KEY_ACCOUNT_LOYALTY_SILVER_BENEFITS_COBRAND_PROD = "CNAPP_AccountLoyaltySilverBenefitsCoBrand_Prod"

    const val TARGET_KEY_LAUNCH_ADS_DEV = "CNAPP_LaunchAds_Android_Dev"
    const val TARGET_KEY_LAUNCH_ADS_PROD = "CNAPP_LaunchAds_Android_Prod"

    /**
     * Discover tab: inspiration sub tab
     */
    const val TARGET_KEY_DISCOVER_INSPIRATION_DESTINATION_DEV = "CNAPP_Destination_Android_Dev"
    const val TARGET_KEY_DISCOVER_INSPIRATION_DESTINATION_PROD = "CNAPP_Destination_Android_Prod"
    const val TARGET_KEY_DISCOVER_INSPIRATION_MERCHANDISING_DEV = "CNAPP_TravelIns_Android_Dev"
    const val TARGET_KEY_DISCOVER_INSPIRATION_MERCHANDISING_PROD = "CNAPP_TravelIns_Android_Prod"
    const val TARGET_KEY_DISCOVER_INSPIRATION_DAILY_POSTER_DEV = "CNAPP_DailyPoster_Android_Dev"
    const val TARGET_KEY_DISCOVER_INSPIRATION_DAILY_POSTER_PROD = "CNAPP_DailyPoster_Android_Prod"
    /**
     * Discover tab: brand sub tab
     */
    const val TARGET_KEY_DISCOVER_BRAND_DEV = "CNAPP_Discover_Brand_Android_Dev"
    const val TARGET_KEY_DISCOVER_BRAND_PROD = "CNAPP_Discover_Brand_Android_Prod"

    /**
     * Account tab: sign out points
     */
    const val TARGET_KEY_ACCOUNT_SIGNOUT_REDEEM_DEV = "CNAPP_Account_Signout_Redeem_Dev"
    const val TARGET_KEY_ACCOUNT_SIGNOUT_REDEEM_PROD = "CNAPP_Account_Signout_Redeem_Prod"
    const val TARGET_KEY_ACCOUNT_SIGNOUT_EARN_DEV = "CNAPP_Account_Signout_Earn_Dev"
    const val TARGET_KEY_ACCOUNT_SIGNOUT_EARN_PROD = "CNAPP_Account_Signout_Earn_Prod"

}
