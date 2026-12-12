package com.marriott.mrt.v10.features.loyalty.account_hub.benefits.utils

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.mrt.R

/**
 * Enum class to define the supported Benefits.
 *
 * @param title the title text resource of the benefit
 * @param titleKey the title key text resource of the benefit
 * @param fullTextKey the full text title key resource of the benefit
 * @param iconId the icon resource to show for the benefit
 * @param ctaKey the internal key used to identify and trigger the appropriate CTA behavior
 * @param isSecondaryIconVisible the value determines visibility of secondary icon for partner benefit
 */
enum class BenefitKeys(
        val title: String,
        @StringRes val titleKey: Int,
        @StringRes val fullTextKey: Int,
        @DrawableRes val iconId: Int,
        @StringRes val ctaKey: Int = 0,
        val isSecondaryIconVisible: Boolean = false
        ) {
    RESERVATION_GUARENTEE(
            "Ultimate Reservation Guarantee",
            R.string.BENEFITS_TITLE_RESERVATION_GUARANTEE,
            R.string.BENEFITS_FULLTEXT_RESERVATION_GUARANTEE,
            R.drawable.ic_ultimate_reservation_guarantee_10
    ),

    COMPLIMENTARY_WIFI(
            "Complimentary Wi-Fi",
            R.string.BENEFITS_TITLE_COMPLIMENTARY_WIFI,
            R.string.BENEFITS_FULLTEXT_COMPLIMENTARY_WIFI,
            R.drawable.ic_wifi_10
    ),

    PERCENT_75_BONUS_POINTS(
            "75% Bonus Points",
            R.string.BENEFITS_TITLE_75BONUS_POINTS,
            R.string.BENEFITS_FULLTEXT_BONUS_POINTS,
            R.drawable.ic_more_points_on_stays_10
    ),

    LATE_CHECKOUT(
            "4 p.m. Late Checkout",
            R.string.BENEFITS_TITLE_4PM_LATE_CHECKOUT,
            R.string.BENEFITS_FULLTEXT_LATE_CHECKOUT,
            R.drawable.ic_late_check_out_10
    ),

    WELCOME_GIFT(
            "Welcome Gift",
            R.string.BENEFITS_TITLE_WELCOME_GIFT,
            R.string.BENEFITS_FULLTEXT_WELCOME_GIFT,
            R.drawable.ic_open_gift_10,
            R.string.BENEFITS_CTACOPY_MORE_DETAILS
    ),

    ROOM_UPGRADE(
            "Enhanced Room Upgrade",
            R.string.BENEFITS_TITLE_ROOM_UPGRADE,
            R.string.BENEFITS_FULLTEXT_ROOM_UPGRADE,
            R.drawable.ic_all_suite_room_10
    ),

    DEDICATED_ELITE_SUPPORT(
            "Dedicated Elite Support",
            R.string.BENEFITS_TITLE_DEDICATED_ELITE_SUPPORT,
            R.string.BENEFITS_FULLTEXT_DEDICATED_ELITE_SUPPORT,
            R.drawable.ic_service_request_10
    ),

    LOUNGE_ACCESS(
            "Lounge Access",
            R.string.BENEFITS_TITLE_LOUNGE_ACCESS,
            R.string.BENEFITS_FULLTEXT_LOUNGE_ACCESS,
            R.drawable.ic_guaranteed_lounge_access_10,
            R.string.BENEFITS_CTACOPY_MORE_DETAILS
    ),

    HOUR_GUARANTEE(
            "48-Hour Guarantee",
            R.string.BENEFITS_TITLE_48_HOUR_GUARANTEE,
            R.string.BENEFITS_FULLTEXT_48_HOUR_GUARANTEE,
            R.drawable.ic_48_hour_guarantee_10,
            R.string.BENEFITS_CTACOPY_MORE_DETAILS
    ),

    YOUR24(
            "Your24™",
            R.string.BENEFITS_TITLE_YOUR24,
            R.string.BENEFITS_FULLTEXT_YOUR24,
            R.drawable.ic_your_24_10
    ),

    EMIRATES(
            "Emirates Skywards",
            R.string.BENEFITS_TITLE_EMIRATES,
            R.string.BENEFITS_FULLTEXT_EMIRATES,
            R.drawable.ic_airport_10,
            R.string.BENEFITS_CTACOPY_LINK_ACCOUNT
    ),

    HERTZ_PRESIDENTS_CIRCLE(
            "Hertz President’s Circle®",
            R.string.BENEFITS_TITLE_HERTZ_PRESIDENTS_CIRCLE,
            R.string.BENEFITS_FULLTEXT_HERTZ_PRESIDENTS_CIRCLE,
            R.drawable.ic_car_rental_10,
            R.string.BENEFITS_CTACOPY_LINK_ACCOUNT
    ),

    UNITED_MILEAGEPLUS(
            "United MileagePlus®",
            R.string.BENEFITS_TITLE_UNITED_MILEAGEPLUS,
            R.string.BENEFITS_FULLTEXT_UNITED_MILEAGEPLUS,
            R.drawable.ic_airport_10,
            R.string.BENEFITS_CTACOPY_LINK_ACCOUNT
    ),

    INSTANT_REDEMPTIONS(
            "Instant Redemption",
            R.string.BENEFITS_TITLE_INSTANT_REDEMPTIONS,
            R.string.BENEFITS_FULLTEXT_INSTANT_REDEMPTIONS,
            R.drawable.ic_open_gift_10,
            R.string.BENEFITS_CTACOPY_MORE_DETAILS
    ),

    CASH_POINTS(
            "Cash + Points",
            R.string.BENEFITS_TITLE_CASH_POINTS,
            R.string.BENEFITS_FULLTEXT_CASH_POINTS,
            R.drawable.ic_confetti_ambassador_cash_point_10,
            R.string.BENEFITS_CTACOPY_MORE_DETAILS
    ),

    MEMBER_RATES(
            "Exclusive Member Rates",
            R.string.BENEFITS_TITLE_MEMBER_RATES,
            R.string.BENEFITS_FULLTEXT_MEMBER_RATES,
            R.drawable.ic_member_rates_10
    ),

    MOBILE_CHECKIN(
            "Mobile Check-in & Mobile Key",
            R.string.BENEFITS_TITLE_MOBILE_CHECKIN,
            R.string.BENEFITS_FULLTEXT_MOBILE_CHECKIN,
            R.drawable.ic_keyless_entry_10
    ),

    PERCENT_10_BONUS_POINTS(
            "10% Bonus Points",
            R.string.BENEFITS_TITLE_10BONUS_POINTS,
            R.string.BENEFITS_FULLTEXT_BONUS_POINTS,
            R.drawable.ic_more_points_on_stays_10
    ),

    PERCENT_25_BONUS_POINTS(
            "25% Bonus Points",
            R.string.BENEFITS_TITLE_25BONUS_POINTS,
            R.string.BENEFITS_FULLTEXT_BONUS_POINTS,
            R.drawable.ic_more_points_on_stays_10
    ),

    PERCENT_50_BONUS_POINTS(
            "50% Bonus Points",
            R.string.BENEFITS_TITLE_50BONUS_POINTS,
            R.string.BENEFITS_FULLTEXT_BONUS_POINTS,
            R.drawable.ic_more_points_on_stays_10
    ),

    PRIORITY_LATE_CHECKOUT(
            "Priority Late Checkout",
            R.string.BENEFITS_TITLE_PRIORITY_LATE_CHECKOUT,
            R.string.BENEFITS_FULLTEXT_LATE_CHECKOUT,
            R.drawable.ic_late_check_out_10
    ),

    TWO_PM_LATE_CHECKOUT(
            "2 p.m. Late Checkout",
            R.string.BENEFITS_TITLE_2PM_LATE_CHECKOUT,
            R.string.BENEFITS_FULLTEXT_LATE_CHECKOUT,
            R.drawable.ic_late_check_out_10
    ),

    FOUR_PM_LATE_CHECKOUT(
            "4 p.m. Late Checkout",
            R.string.BENEFITS_TITLE_4PM_LATE_CHECKOUT,
            R.string.BENEFITS_FULLTEXT_LATE_CHECKOUT,
            R.drawable.ic_late_check_out_10
    ),
    ANNUAL_CHOICE_BENEFIT(
            "Annual Choice Benefit",
            R.string.BENEFITS_TITLE_ANNUAL_CHOICE_BENEFIT,
            R.string.BENEFITS_FULLTEXT_ANNUAL_CHOICE_BENEFIT,
            R.drawable.ic_gift_10,
            R.string.BENEFITS_CTACOPY_MORE_DETAILS
    ),

    AMBASSADOR_SERVICE(
            "Ambassador Service",
            R.string.BENEFITS_TITLE_AMBASSADOR_SERVICE,
            R.string.BENEFITS_FULLTEXT_AMBASSADOR_SERVICE,
            R.drawable.ic_ambassador_10
    ),

    HERTZ_FAST_TRACK(
            "Hertz Gold Plus Rewards®",
            R.string.BENEFITS_TITLE_HERTZ_GOLD_PLUS_REWARDS,
            R.string.BENEFITS_FULLTEXT_HERTZ_FAST_TRACK,
            R.drawable.ic_car_rental_10,
            R.string.BENEFITS_CTACOPY_LINK_ACCOUNT
    ),

    HERTZ_FAST_TRACK_TO_FIVE_STAR(
            "Hertz Fast Track to Five Star®",
            R.string.BENEFITS_TITLE_HERTZ_FAST_TRACK,
            R.string.BENEFITS_FULLTEXT_HERTZ_FAST_TRACK,
            R.drawable.ic_car_rental_10,
            R.string.BENEFITS_CTACOPY_LINK_ACCOUNT
    ),

    HERTZ_FIVE_STAR(
            "Hertz Five Star®",
            R.string.BENEFITS_TITLE_HERTZ_FIVE_STAR,
            R.string.BENEFITS_FULLTEXT_HERTZ_FIVE_STAR,
            R.drawable.ic_car_rental_10,
            R.string.BENEFITS_CTACOPY_LINK_ACCOUNT
    ),

    /**
     * Marriott Membership  - SIXT
     * Member - SIXT Express card
     * Silver Elite - SIXT GOLD Card
     * GOLD Elite and Platinum Elite - SIXT Platinum Card
     * Titanium Elite and Ambassador Elite - SIXT Diamond Card
     */
    SIXT_STATUS_MATCH(
        title = "SIXT Status Match",
        titleKey = R.string.BENEFITS_TITLE_SIXT_STATUS_MATCH,
        fullTextKey = R.string.BENEFITS_FULLTEXT_SIXT_STATUS_MATCH,
        iconId = R.drawable.ic_car_rental_10,
        ctaKey = R.string.BENEFITS_CTACOPY_LINK_ACCOUNT,
        isSecondaryIconVisible = true
    ),
    SIXT_STATUS_MATCH_GOLD(
        title = "SIXT Status Match Gold",
        titleKey = R.string.BENEFITS_TITLE_SIXT_STATUS_MATCH_GOLD,
        fullTextKey = R.string.BENEFITS_FULLTEXT_SIXT_STATUS_MATCH,
        iconId = R.drawable.ic_car_rental_10,
        ctaKey = R.string.BENEFITS_CTACOPY_LINK_ACCOUNT,
        isSecondaryIconVisible = true
    ),
    SIXT_STATUS_MATCH_PLATINUM(
        title = "SIXT Status Match Platinum",
        titleKey = R.string.BENEFITS_TITLE_SIXT_STATUS_MATCH_PLATINUM,
        fullTextKey = R.string.BENEFITS_FULLTEXT_SIXT_STATUS_MATCH,
        iconId = R.drawable.ic_car_rental_10,
        ctaKey = R.string.BENEFITS_CTACOPY_LINK_ACCOUNT,
        isSecondaryIconVisible = true
    ),
    SIXT_STATUS_MATCH_DIAMOND(
        title = "SIXT Status Match Diamond",
        titleKey = R.string.BENEFITS_TITLE_SIXT_STATUS_MATCH_DIAMOND,
        fullTextKey = R.string.BENEFITS_FULLTEXT_SIXT_STATUS_MATCH,
        iconId = R.drawable.ic_car_rental_10,
        ctaKey = R.string.BENEFITS_CTACOPY_LINK_ACCOUNT,
        isSecondaryIconVisible = true
    ),

    DIDI(
        title = "Didi Car",
        titleKey = R.string.BENEFITS_TITLE_DIDI_HELP,
        fullTextKey = R.string.BENEFITS_FULLTEXT_DIDI,
        iconId = R.drawable.ic_didi_icon_10,
        ctaKey = R.string.BENEFITS_CTACOPY_MORE_DETAILS,
        isSecondaryIconVisible = true
    );

    companion object {
        private val titleMap = entries.associateBy(BenefitKeys::title)
        fun byTitle(title: String): BenefitKeys = titleMap[title] ?: RESERVATION_GUARENTEE
    }
}
