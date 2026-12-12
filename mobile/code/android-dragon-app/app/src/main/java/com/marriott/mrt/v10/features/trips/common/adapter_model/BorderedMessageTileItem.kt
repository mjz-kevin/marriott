package com.marriott.mrt.v10.features.trips.common.adapter_model

import androidx.annotation.DimenRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * A bordered card view message tile item with an icon, title, subtitle, and an optional link.
 *
 * @param iconRes icon resource id
 * @param titleRes title resource id
 * @param bodyRes body resource id
 * @param linkRes (optional) link text resource id
 * @param brandCode (optional) brand code to apply brand color to icon
 * @param actions (optional) callback when link is clicked
 * @param topMargin (optional) to override the default 16dp top margin
 * @param bottomMargin (optional) override the default 16dp bottom margin
 */
data class BorderedMessageTileItem(
        @DrawableRes val iconRes: Int,
        @StringRes val titleRes: Int,
        @StringRes val bodyRes: Int,
        @StringRes val linkRes: Int? = null,
        val brandCode: String? = null,
        val actions: BorderedMessageTileItemActions? = null,
        @DimenRes val topMargin: Int = R.dimen.space_large,
        @DimenRes val bottomMargin: Int = R.dimen.space_large
) : GenericItem() {
    override fun getLayoutId() = R.layout.trips_item_bordered_message_10
    override fun getItemActionCallback() = actions
}

interface BorderedMessageTileItemActions : GenericItemActionCallback {
    fun onBorderedMessageTileLinkClicked(item: BorderedMessageTileItem)
}
