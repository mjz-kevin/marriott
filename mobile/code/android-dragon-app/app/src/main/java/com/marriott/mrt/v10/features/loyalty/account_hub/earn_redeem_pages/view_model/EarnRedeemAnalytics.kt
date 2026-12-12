package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.view_model

import com.marriott.mrt.R
import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Key.LINK_CLICKS
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Key.URI
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.VAL_1
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.MHR
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_stay.model.EarnRedeemInfoType
import javax.inject.Inject

class EarnRedeemAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
    BaseAnalytics(marriottAnalytics) {
    companion object {
        const val PAGE_NAME_EARN = "AppEarnPage"
        const val PAGE_NAME_REDEEM = "AppRedeemPage"
        private const val LOC_MORE_SECTION = "MoreSection"
        private const val WISHLIST_PROPERTY_CARD_CLICK_ACTION = "Hotel Property Click"
        private const val WISHLIST_PROPERTY_HEART_CLICK_ACTION = "Hotel Property Heart Click"
        private const val WISHLIST_PROPERTY_LANE_LOCATION = "WishlistLane"
        private const val WISHLIST_PROPERTY_CARD_VIEW_DETAILS_CLICK_DESC =
                "Wishlist Property Card View Details Click"
        private const val WISHLIST_PROPERTY_HEART_CLICK_DESC = "Property Heart Click"
        private const val PRODUCT = MHR + "product"
        private const val LOC_STAY_LANE = "StaysLane"
        private const val LOC_TRANSFER_PARTNER_LANE = "TransferPartnersLane"
        private const val HOTEL_CARD_CLICK = "Hotel Card Click"
        private const val HOTEL_CARD_LINK_DESCRIPTION = "Hotel Card View Details Click"
        private const val HVMB_CARD_CLICK = "HVMB Card  Click"
        private const val HVMB_CARD_LINK_DESCRIPTION = "HVMB Card Click"
        private const val ALL_INCLUSIVE_CARD_CLICKED = "All Inclusive"
        private const val ALL_INCLUSIVE_LINK_DESCRIPTION = "All Inclusive Card Click"
        private const val LOC_STAYS_TERTIARY_LANE = "StaysTertiaryLane"
        private const val CASH_POINTS_CLICK = "Cash and Points Click"
        private const val CASH_POINTS_DESCRIPTION = "Cash and Points Click"
        private const val POINT_SAVERS_CLICK = "Point Savers Click"
        private const val POINT_SAVERS_DESCRIPTION = "PointSavers Click"
        private const val STAY_FIVE_CLICK = "Stay for 5"
        private const val STAY_FIVE_DESCRIPTION = "Stay for 5 Click"
        private const val HOTEL_CARD_VIEW_DETAILS_CLICK = "Hotel Card View Details Click"
        private const val HOTEL_CARD_VIEW_DETAILS_DESCRIPTION = "Hotel Card View Details Click"
        private const val HOTEL_CARD_BOOK_NOW_CLICK = "Hotel Card Book Now Click"
        private const val HOTEL_CARD_BOOK_NOW_DESCRIPTION = "Hotel Card Book Now Click"
        private const val ALL_INCLUSIVE_CLICK = "All Inclusive Click"
        private const val ALL_INCLUSIVE_DESCRIPTION = "All Inclusive Card Click"
        private const val DINE_AT_HOTELS_CLICK = "Dine at Hotels Click"
        private const val DINE_AT_HOTELS_DESCRIPTION = "Dine at Hotels Click"
        private const val SPA_WELLNESS_CLICK = "Spa & Wellness Click"
        private const val SPA_WELLNESS_DESCRIPTION = "Spa at Hotels Click"
        private const val GOLF_CLICK = "Golf Click"
        private const val GOLF_DESCRIPTION = "Golf at Hotels Click"
        private const val MEETINGS_EVENTS_CLICK = "Meetings & Events Click"
        private const val MEETINGS_EVENTS_DESCRIPTION = "Meetings & Events at Hotels Click"
        private const val EARN_WITHOUT_STAY_CLICK = "Earn Without a Stay Click"
        private const val EARN_WITHOUT_STAY_DESCRIPTION = "Earn Without a Stay Click"
        private const val EARN_AIRLINE_TRANSFER_PARTNER_CLICK =
                "View all Airline Transfer Partners Click"
        private const val EARN_AIRLINE_TRANSFER_PARTNER_DESCRIPTION = "Airline Transfer Earn Click"
    }

    private lateinit var pageName: String

    override fun pageName(): String = pageName

    fun setPageName(pageName: String) {
        this.pageName = pageName
    }

    fun trackEarnPageMoreSectionMenuItemClick(menuTitle: Int) {
        val actionText = getEarnPageMoreAction(menuTitle)
        val linkDescription = if (pageName == PAGE_NAME_EARN) {
            "$actionText on Earn Page"
        } else {
            "$actionText on Redeem Page"
        }
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName,
                        action = actionText
                ).apply {
                    contextData[URI] =
                            MarriottAnalyticsConstants.Common.Value.uri(
                                    pageName = pageName,
                                    location = LOC_MORE_SECTION,
                                    linkDescription = linkDescription
                            )
                    contextData[LINK_CLICKS] = VAL_1
                }
        )
    }

    /**
     * This function will track wishlist property card click event in Redeem page WishlistLane
     * @param marshaCode : Hotel property code
     */
    fun trackWishlistPropertyCardClick(marshaCode: String) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName(),
                        action = WISHLIST_PROPERTY_CARD_CLICK_ACTION
                ).apply {
                    contextData[LINK_CLICKS] = VAL_1
                    contextData[URI] = MarriottAnalyticsConstants.Common.Value.uri(
                            pageName = pageName,
                            location = WISHLIST_PROPERTY_LANE_LOCATION,
                            linkDescription = WISHLIST_PROPERTY_CARD_VIEW_DETAILS_CLICK_DESC
                    )
                    contextData[PRODUCT] = marshaCode
                }
        )
    }

    /**
     * This function will track wishlist property heart click event in Redeem page WishlistLane
     * @param marshaCode : Hotel property code
     */
    fun trackWishlistPropertyHeartClick(marshaCode: String) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName(),
                        action = WISHLIST_PROPERTY_HEART_CLICK_ACTION
                ).apply {
                    contextData[LINK_CLICKS] = VAL_1
                    contextData[URI] = MarriottAnalyticsConstants.Common.Value.uri(
                            pageName = pageName,
                            location = WISHLIST_PROPERTY_LANE_LOCATION,
                            linkDescription = WISHLIST_PROPERTY_HEART_CLICK_DESC
                    )
                    contextData[PRODUCT] = marshaCode
                }
        )
    }

    fun trackEarnRedeemPageStayHotelCardClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName, HOTEL_CARD_CLICK).apply {
                    uri(LOC_STAY_LANE, HOTEL_CARD_LINK_DESCRIPTION)
                }
        )
    }

    fun trackRedeemPageStayHVMBCardClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName, HVMB_CARD_CLICK).apply {
                    uri(LOC_STAY_LANE, HVMB_CARD_LINK_DESCRIPTION)
                }
        )
    }

    fun trackRedeemPageStayAllInclusiveCardClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName, ALL_INCLUSIVE_CARD_CLICKED).apply {
                    uri(LOC_STAY_LANE, ALL_INCLUSIVE_LINK_DESCRIPTION)
                }
        )
    }

    fun trackRedeemPageStayExperienceItem(earnRedeemInfoType: EarnRedeemInfoType) {
        val trackItemClick = when (earnRedeemInfoType) {
            EarnRedeemInfoType.CASH_POINTS -> Pair(
                    CASH_POINTS_CLICK,
                    CASH_POINTS_DESCRIPTION
            )

            EarnRedeemInfoType.POINT_SAVERS -> Pair(
                    POINT_SAVERS_CLICK,
                    POINT_SAVERS_DESCRIPTION
            )

            EarnRedeemInfoType.STAY_MORE_PAY_LESS -> Pair(
                    STAY_FIVE_CLICK,
                    STAY_FIVE_DESCRIPTION
            )
        }
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName, trackItemClick.first)
                        .apply { uri(LOC_STAYS_TERTIARY_LANE, trackItemClick.second) }
        )

    }

    fun trackEarnPageHotelCardViewDetailsClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName, HOTEL_CARD_VIEW_DETAILS_CLICK).apply {
                    uri(LOC_STAY_LANE, HOTEL_CARD_VIEW_DETAILS_DESCRIPTION)
                }
        )
    }

    fun trackEarnPageHotelCardBookNowClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName, HOTEL_CARD_BOOK_NOW_CLICK).apply {
                    uri(LOC_STAY_LANE, HOTEL_CARD_BOOK_NOW_DESCRIPTION)
                }
        )
    }

    fun trackEarnPageStayHVMBCardClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName, HVMB_CARD_CLICK).apply {
                    uri(LOC_STAY_LANE, HVMB_CARD_LINK_DESCRIPTION)
                }
        )
    }

    fun trackEarnPageAllInclusiveCardClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName, ALL_INCLUSIVE_CLICK).apply {
                    uri(LOC_STAY_LANE, ALL_INCLUSIVE_DESCRIPTION)
                }
        )
    }

    fun trackEarnPageDineAtHotelsClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName, DINE_AT_HOTELS_CLICK).apply {
                    uri(LOC_STAY_LANE, DINE_AT_HOTELS_DESCRIPTION)
                }
        )
    }

    fun trackEarnPageSpaWellnessClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName, SPA_WELLNESS_CLICK).apply {
                    uri(LOC_STAY_LANE, SPA_WELLNESS_DESCRIPTION)
                }
        )
    }

    fun trackEarnPageGolfClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName, GOLF_CLICK).apply {
                    uri(LOC_STAY_LANE, GOLF_DESCRIPTION)
                }
        )
    }

    fun trackEarnPageMeetingsEventsClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName, MEETINGS_EVENTS_CLICK).apply {
                    uri(LOC_STAY_LANE, MEETINGS_EVENTS_DESCRIPTION)
                }
        )
    }

    fun trackEarnPageEarnWithoutStayClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName, EARN_WITHOUT_STAY_CLICK).apply {
                    uri(LOC_STAY_LANE, EARN_WITHOUT_STAY_DESCRIPTION)
                }
        )
    }

    fun trackEarnPageAirlineTransferPartnerClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName, EARN_AIRLINE_TRANSFER_PARTNER_CLICK).apply {
                    uri(LOC_TRANSFER_PARTNER_LANE, EARN_AIRLINE_TRANSFER_PARTNER_DESCRIPTION)
                }
        )
    }

    fun trackMoreTravelItemClick(title: Int, isEarnPage: Boolean = false) {
        val action = getMoreTravelAction(title, isEarnPage)
        val linkDescription = getMoreTravelLinkDescription(title, isEarnPage)
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName,
                        action = action
                ).apply {
                    contextData[URI] =
                            MarriottAnalyticsConstants.Common.Value.uri(
                                    pageName = pageName,
                                    location = "MoreTravelLane",
                                    linkDescription = linkDescription
                            )
                    contextData[LINK_CLICKS] = VAL_1
                }
        )
    }

    private fun getMoreTravelAction(title: Int, isEarnPage: Boolean) =
            when (title) {
                R.string.REDEEM_TRAVEL_MORE_TSA_TITLE -> "TSAPrecheckClick"
                R.string.EARN_CRUISE_WITH_POINTS_TITLE -> if (isEarnPage) {
                    "Cruise With Points Card Click"
                } else {
                    "CruisewithPointsClick"
                }

                R.string.EARN_MILES_TO_POINTS_TITLE -> "Miles to Points Card Click"
                R.string.EARN_VACATIONS_BY_MARRIOTT_TITLE -> "Vacations by Marriott Card Click"
                else -> ""
            }

    private fun getMoreTravelLinkDescription(title: Int, isEarnPage: Boolean) =
            when (title) {
                R.string.REDEEM_TRAVEL_MORE_TSA_TITLE -> "TSA Precheck Redeem Click"
                R.string.EARN_CRUISE_WITH_POINTS_TITLE -> if (isEarnPage) {
                    "Cruise With Points Travel Card Click"
                } else {
                    "Cruise with Points Redeem Click"
                }

                R.string.EARN_MILES_TO_POINTS_TITLE -> "MTP Travel Card Click"
                R.string.EARN_VACATIONS_BY_MARRIOTT_TITLE -> "Vacations By Marriott Travel Card Click"
                else -> ""
            }

    private fun getEarnPageMoreAction(menuTitle: Int) =
            when (menuTitle) {
                R.string.EARN_REDEEM_BUY_POINTS_TITLE -> "Buy Points Click"
                R.string.EARN_REDEEM_GIFT_POINTS_TITLE -> "Gift Points Click"
                R.string.EARN_REDEEM_MULTIPLY_POINTS_TITLE -> "Multiply Points Click"
                R.string.EARN_REDEEM_SHARE_POINTS_TITLE -> "Share Points Click"
                R.string.EARN_REDEEM_DONATE_POINTS_TITLE -> "Donate Points Click"
                else -> ""
            }

    fun trackRedeemPageShopWithPointsClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName, "ShopwithPointsClick").apply {
                    uri(
                            loc = "MoreShoppingLane",
                            linkDescription = "Shop with Points Redeem Click"
                    )
                }
        )
    }

    fun trackRedeemPageGiftCardsClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName, "GiftCardsClick").apply {
                    uri(
                            loc = "MoreShoppingLane",
                            linkDescription = "Gift Cards Redeem Click"
                    )
                }
        )
    }

    fun trackQuickWaysToEarnItemClick(menuItemTitleResId: Int) {
        val action = getQuickWaysToEarnAction(menuItemTitleResId)
        val linkDescription = getQuickWaysToEarnLinkDescription(menuItemTitleResId)
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName, action).apply {
                    uri(
                            loc = "QuickWaystoEarnLane",
                            linkDescription = linkDescription
                    )
                }
        )
    }

    fun trackRewardsWithInReachItemClick(menuItemTitleResId: Int) {
        val action = getWithInReachAction(menuItemTitleResId)
        val linkDescription = getWithInReachLinkDescription(menuItemTitleResId)
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName, action).apply {
                    uri(
                            loc = "RewardsWithinReachLane",
                            linkDescription = linkDescription
                    )
                }
        )
    }

    private fun getQuickWaysToEarnAction(menuItemTitleResId: Int) =
            when (menuItemTitleResId) {
                R.string.QUICK_WAYS_TO_EARN_ORDER_STAR_BUCKS_TITLE -> "Starbucks Earn Pill"
                R.string.QUICK_WAYS_TO_EARN_DINE_EAT_AROUND_TOWN_TITLE -> "EAT Earn Pill"
                R.string.QUICK_WAYS_TO_EARN_BOOK_A_TOUR_ACTIVITY_TITLE -> "Tours Earn Pill"
                R.string.QUICK_WAYS_TO_EARN_RESERVE_AN_UBER_TITLE -> "Uber Earn Pill"
                R.string.QUICK_WAYS_TO_EARN_ORDER_FOOD_DELIVERY_UBER_EATS_TITLE -> "Uber Eats Earn Pill"
                else -> ""
            }

    private fun getQuickWaysToEarnLinkDescription(menuItemTitleResId: Int) =
            when (menuItemTitleResId) {
                R.string.QUICK_WAYS_TO_EARN_ORDER_STAR_BUCKS_TITLE -> "Starbucks Earn Click"
                R.string.QUICK_WAYS_TO_EARN_DINE_EAT_AROUND_TOWN_TITLE -> "EAT Earn Click"
                R.string.QUICK_WAYS_TO_EARN_BOOK_A_TOUR_ACTIVITY_TITLE -> "Tours & Activities Earn Click"
                R.string.QUICK_WAYS_TO_EARN_RESERVE_AN_UBER_TITLE -> "Uber Earn Click"
                R.string.QUICK_WAYS_TO_EARN_ORDER_FOOD_DELIVERY_UBER_EATS_TITLE -> "UberEats Earn Click"
                else -> ""
            }

    private fun getWithInReachAction(menuItemTitleResId: Int) =
            when (menuItemTitleResId) {
                R.string.REWARDS_WITHIN_REACH_STARBUCKS_TITLE -> "Starbucks Redeem Pill"
                R.string.REWARDS_WITHIN_REACH_MARRIOTT_PILLOW_TITLE -> "Marriott Pillow Redeem Pill"
                R.string.REWARDS_WITHIN_REACH_CULINARY_EXPERIENCE_TITLE -> "Marriott Culinary Moments Redeem Pill"
                R.string.REWARDS_WITHIN_REACH_WATER_EXPERIENCES_TITLE -> "Marriott Water Moments Redeem Pill"
                R.string.REWARDS_WITHIN_REACH_WESTIN_WHITE_TEA_BODY_LOTION_TITLE -> "Westin Redeem Pill"
                else -> ""
            }

    private fun getWithInReachLinkDescription(menuItemTitleResId: Int) =
            when (menuItemTitleResId) {
                R.string.REWARDS_WITHIN_REACH_STARBUCKS_TITLE -> "Starbucks Redeem Click"
                R.string.REWARDS_WITHIN_REACH_MARRIOTT_PILLOW_TITLE -> "Marriott Pillow Redeem Click"
                R.string.REWARDS_WITHIN_REACH_CULINARY_EXPERIENCE_TITLE -> "Culinary Moments Redeem Click"
                R.string.REWARDS_WITHIN_REACH_WATER_EXPERIENCES_TITLE -> "Water Moments Redeem Click"
                R.string.REWARDS_WITHIN_REACH_WESTIN_WHITE_TEA_BODY_LOTION_TITLE -> "Westin Redeem Click"
                else -> ""
            }
}
