package com.marriott.mrt.v10.features.trips.common.adapter_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * General purpose list link item that can display branded start icon and end arrow.
 *
 * @param titleResId the string res ID for title.
 * @param startIconResId (optional) the drawable res for start icon.
 * @param lastItem if this is the last item.
 * @param brandCodeForIcon (optional) the brand code used to tint start icon.
 * @param sectionMatcher (optional) the section matcher.
 * @param actions the action callback.
 */
class TripsListLinkItem( // TODO: investigate if can use this for rate details + hotel messages
        @StringRes val titleResId: Int,
        @DrawableRes val startIconResId: Int?,
        val lastItem: Boolean = false,
        val brandCodeForIcon: String?,
        private val sectionMatcher: Int? = null,
        private val actions: TripsListLinkItemActions
) : GenericItem() {
    override fun getLayoutId() = R.layout.trips_item_list_link_10
    override fun sectionMatcher(): Int = sectionMatcher ?: super.sectionMatcher()
    override fun getHeaderLayoutId(): Int? = sectionMatcher?.let {
        R.layout.item_divider_mobile_key_10
    }

    override fun getItemActionCallback() = actions
}

interface TripsListLinkItemActions : GenericItemActionCallback {
    fun onListLinkItemClicked(titleResId: Int)
}
