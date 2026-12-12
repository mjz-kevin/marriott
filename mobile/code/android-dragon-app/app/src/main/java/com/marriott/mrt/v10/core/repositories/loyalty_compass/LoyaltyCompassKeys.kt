package com.marriott.mrt.v10.core.repositories.loyalty_compass

import androidx.annotation.StringRes
import com.marriott.mrt.R

/**
 * Enum class that supports the loyalty compass keys
 *
 * @param stringRes The string res id for the stringKey
 */
enum class LoyaltyCompassKeys(
        @StringRes val titleRes: Int,
        @StringRes val descriptionRes: Int
) {
    LEARN_ABOUT_MARRIOTT_BONVOY_TITLE(
            titleRes = R.string.LEARN_ABOUT_MARRIOTT_BONVOY_TITLE,
            descriptionRes = R.string.LEARN_ABOUT_MARRIOTT_BONVOY_DESCRIPTION
    ),
    FILL_OUT_INTEREST_AND_PASSIONS_TITLE(
            titleRes = R.string.FILL_OUT_INTEREST_AND_PASSIONS_TITLE,
            descriptionRes = R.string.FILL_OUT_INTERESTS_AND_PASSIONS_DESCRIPTION
    ),
    CREATE_WISHLIST_TITLE(
            titleRes = R.string.CREATE_WISHLIST_TITLE,
            descriptionRes = R.string.CREATE_WISHLIST_DESCRIPTION
    ),
    FILL_OUT_YOUR_AMBASSADOR_PREFERENCES_TITLE(
            titleRes = R.string.FILL_OUT_YOUR_AMBASSADOR_PREFERENCES_TITLE,
            descriptionRes = R.string.FILL_OUT_YOUR_AMBASSADOR_PREFERENCES_DESCRIPTION
    ),
    SIGN_UP_FOR_OFF_FOLIO_EARN_TITLE(
            titleRes = R.string.SIGN_UP_FOR_OFF_FOLIO_EARN_TITLE,
            descriptionRes = R.string.SIGN_UP_FOR_OFF_FOLIO_EARN_DESCRIPTION
    ),
    LINK_SINGAPORE_ACCOUNT_TITLE(
            titleRes = R.string.LINK_SINGAPORE_ACCOUNT_TITLE,
            descriptionRes = R.string.LINK_SINGAPORE_ACCOUNT_DESCRIPTION
    ),
    LINK_SHINSEGAE_DUTY_FREE_TITLE(
            titleRes = R.string.LINK_SHINSEGAE_DUTY_FREE_TITLE,
            descriptionRes = R.string.LINK_SHINSEGAE_DUTY_FREE_DESCRIPTION
    ),
    LINK_AIR_CANADA_ACCOUNT_TITLE(
            titleRes = R.string.LINK_AIR_CANADA_ACCOUNT_TITLE,
            descriptionRes = R.string.LINK_AIR_CANADA_ACCOUNT_DESCRIPTION
    ),
    LINK_MILES_AND_MORE_TITLE(
            titleRes = R.string.LINK_MILES_AND_MORE_TITLE,
            descriptionRes = R.string.LINK_MILES_AND_MORE_DESCRIPTION
    ),
    LINK_FLIPKART_ACCOUNT_TITLE(
            titleRes = R.string.LINK_FLIPKART_ACCOUNT_TITLE,
            descriptionRes = R.string.LINK_FLIPKART_ACCOUNT_DESCRIPTION
    ),
    LINK_SWIGGY_ACCOUNT_TITLE(
            titleRes = R.string.LINK_SWIGGY_ACCOUNT_TITLE,
            descriptionRes = R.string.LINK_SWIGGY_ACCOUNT_DESCRIPTION
    ),
    LINK_EMIRATES_ACCOUNT_TITLE(
            titleRes = R.string.LINK_EMIRATES_ACCOUNT_TITLE,
            descriptionRes = R.string.LINK_EMIRATES_ACCOUNT_DESCRIPTION
    ),
    LINK_SIXT_ACCOUNT_TITLE(
            titleRes = R.string.LINK_SIXT_ACCOUNT_TITLE,
            descriptionRes = R.string.LINK_SIXT_ACCOUNT_DESCRIPTION
    ),
    LINK_NECTAR_ACCOUNT_TITLE(
            titleRes = R.string.LINK_NECTAR_ACCOUNT_TITLE,
            descriptionRes = R.string.LINK_NECTAR_ACCOUNT_DESCRIPTION
    ),
    LINK_UBER_AND_UBER_EATS_ACCOUNT_TITLE(
            titleRes = R.string.LINK_UBER_AND_UBER_EATS_ACCOUNT_TITLE,
            descriptionRes = R.string.LINK_UBER_AND_UBER_EATS_ACCOUNT_DESCRIPTION
    ),
    LINK_STARBUCKS_TITLE(
            titleRes = R.string.LINK_STARBUCKS_TITLE,
            descriptionRes = R.string.LINK_STARBUCKS_DESCRIPTION
    ),
    JOIN_EAT_TITLE(
            titleRes = R.string.JOIN_EAT_TITLE,
            descriptionRes = R.string.JOIN_EAT_DESCRIPTION
    ),
    LINK_UNITED_AIR_ACCOUNT_TITLE(
            titleRes = R.string.LINK_UNITED_AIR_ACCOUNT_TITLE,
            R.string.LINK_UNITED_AIR_ACCOUNT_DESCRIPTION
    ),
    LINK_HERTZ_ACCOUNT_TITLE(
            titleRes = R.string.LINK_HERTZ_ACCOUNT_TITLE,
            descriptionRes = R.string.LINK_HERTZ_ACCOUNT_DESCRIPTION
    ),
    LINK_RAPPI_ACCOUNT_TITLE(
            titleRes = R.string.LINK_RAPPI_ACCOUNT_TITLE,
            descriptionRes = R.string.LINK_RAPPI_ACCOUNT_DESCRIPTION
    )
}
