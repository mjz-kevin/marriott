package com.marriott.mrt.v10.ui.common.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.mrt.R

data class NavItem(
    val itemId: Int? = null,
    @field:DrawableRes val iconResIdOn: Int,
    @field:DrawableRes val iconResIdOff: Int? = null,
    @field:StringRes val label: Int,
    @field:DrawableRes val bgResId: Int? = null,
    val largeIcon: Boolean = false,
    val selected: Boolean = false,
    val showUpIcon: Boolean = false,
    val showBadge: Boolean = false,
)

internal val NAV_ITEMS = listOf(
    NavItem(
        itemId = R.id.home,
        iconResIdOn = R.drawable.ic_nav_home_on_10,
        iconResIdOff = R.drawable.ic_nav_home_off_10,
        label = R.string.HOME_PAGE_TITLE,
    ),
    NavItem(
        itemId = R.id.discover,
        iconResIdOn = R.drawable.ic_nav_discover_on,
        iconResIdOff = R.drawable.ic_nav_discover_off,
        label = R.string.DISCOVER_PAGE_TAB_BAR_ITEM_TITLE,
    ),
    NavItem(
        itemId = R.id.trips,
        iconResIdOn = R.drawable.ic_nav_trips_on_10,
        iconResIdOff = R.drawable.ic_nav_trips_off_10,
        label = R.string.MY_TRIPS_PAGE_TAB_BAR_ITEM_TITLE,
    ),
    NavItem(
        itemId = R.id.account,
        iconResIdOn = R.drawable.ic_nav_account_on_10,
        iconResIdOff = R.drawable.ic_nav_account_off_10,
        label = R.string.MY_ACCOUNT_PAGE_TAB_BAR_ITEM_TITLE,
    ),
)
