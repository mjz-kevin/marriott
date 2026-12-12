package com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.adapter_model

import androidx.annotation.DimenRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * This is tile item class for Profile Hub Menu
 * @property categoryTitle -> Overline header category title
 * @property menuTitle -> Profile hub menu title
 * @property menuStartIcon -> Profile hub menu start icon
 * @property topMargin -> setting top margin when required for menu item
 * @property isDividerVisible -> Divider should hide when not required
 * @property profileHubMenu -> this is enum class to differentiate the menu item click
 * @property actions -> Callback function
 */
data class ProfileHubMenuTileItem(
        @StringRes val categoryTitle: Int? = null,
        @StringRes val menuTitle: Int? = null,
        @DrawableRes val menuStartIcon: Int = Int.MIN_VALUE,
        @DimenRes val topMargin: Int = R.dimen.space_none,
        val isDividerVisible: Boolean = true,
        val profileHubMenu: ProfileHubMenu,
        val actions: ProfileHubMenuActions
) : GenericItem() {
    override fun getLayoutId(): Int = R.layout.loyalty_list_item_profile_hub_menu_tile_10
    override fun getItemActionCallback() = actions
}

enum class ProfileHubMenu {
    PERSONAL_INFO,
    WALLET,
    PREFERENCES,
    VERIFIED_SPECIAL_RATES,
    SECURITY,
    MEMBER_SUPPORT,
    COLLECTION_PERSONAL_INFORMATION,
    INFORMATION_SHARED_WITH_THIRD_PARTIES,
    PRIVACY_AND_ACCOUNT_MANAGEMENT,
    SIGN_OUT
}

interface ProfileHubMenuActions : GenericItemActionCallback {
    fun onMenuClicked(profileHubMenu: ProfileHubMenu)
}
