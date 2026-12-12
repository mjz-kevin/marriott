package com.marriott.mrt.v10.features.discovery.utils

object DiscoverConstants {
    const val SECTION_TOP = "section_top"

    // for inspiration
    const val SECTION_DESTINATION = "destination"

    //for brands
    const val SECTION_LUX = "lux"
    const val SECTION_PRE = "pre"
    const val SECTION_SELE = "sele"
    const val SECTION_MIDSCALE = "midscale"
    const val SECTION_LONGST = "longst"

    const val PAGE_NAVIGATION_ITEM_CAMPAIGN = "campaign-pageNavigation-item"
    const val PAGE_NAVIGATION_ITEM_MARKETING = "marketing-pageNavigation-item"

    const val MINIMUM_COUNTDOWN_MILLS = 60 * 1000L
    const val MAXIMUM_COUNTDOWN_DAYS = 999
    const val COUNTDOWN_INTERVAL_TEN_SECONDS = 10 * 1000L

    const val DEEPLINK_LOYALTY_REDEEM = "marriott://mobile?fid=discover&tab=loy&section=redeem"
    const val DEEPLINK_LOYALTY_EARN = "marriott://mobile?fid=discover&tab=loy&section=earn"
}