package com.marriott.mrt.v10.features.wishlist.wishListDetails.adapter

import androidx.annotation.DrawableRes
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.contains
import com.marriott.mrt.v10.features.wishlist.wishListDetails.view_model.WishListFilterGenericTileActions

/**
 * An label, image and checkbox for the selectable amenities the user can filter by on the
 * WishListResultFiltersFragment screen.
 */

open class WishListFilterCheckBoxTileItem(
        val label: String?,
        @DrawableRes val iconResId: Int? = null,
        private val initialIsChecked: Boolean = false,
        open val initialIsEnabled: Boolean = true
) : GenericItem() {

    private var actions: WishListFilterGenericTileActions? = null

    private val _isChecked = MutableLiveData<Boolean>().apply { value = initialIsChecked }
    val isChecked: LiveData<Boolean> = _isChecked

    val amenitiesItemColor get() = if (initialIsEnabled) {
        R.color.icon_default
    } else {
        R.color.action_disabled
    }

    override fun getLayoutId() = R.layout.loyalty_wishlist_item_search_result_filter_checkbox_tile_10

    override fun getItemActionCallback() = actions

    /**
     *  initializing the action for [WishListFilterCheckBoxTileItem]
     */
    fun setActions(actions: WishListFilterGenericTileActions) {
        this.actions = actions
    }

    fun onFilterClicked() {
        if (initialIsEnabled) {
            isChecked.value?.let { _isChecked.value = !it }
            actions?.onFilterChanged()
        }
    }

    /**
     * Clears filter besides those included in the list of filters to retain.
     */
    fun clearFilter(filtersToRetain: List<String>) {
        if (filtersToRetain.contains(label.orEmpty(), true)) {
            _isChecked.value = false
            actions?.onFilterChanged()
        }
    }
}
