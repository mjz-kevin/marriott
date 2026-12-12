package com.marriott.mrt.v10.features.wishlist.wishListDetails.adapter

import android.widget.CompoundButton
import androidx.annotation.StringRes
import androidx.lifecycle.MutableLiveData
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity

data class WishListMapViewPropertyTypeFilterTile(
        @StringRes val label: Int?,
        val amenity: Amenity,
        private val selected: Boolean = false,
        val action: WishListMapViewPropertyTypeFilterTileAction
) : GenericItem() {
    private val _isSelected = MutableLiveData<Boolean>().apply { value = selected }
    val isSelected = _isSelected

    override fun getLayoutId(): Int = R.layout.loyalty_list_item_wishlist_mapview_property_type_chip_tile_10

    val changeListener = CompoundButton.OnCheckedChangeListener { _, isChecked ->
        _isSelected.value = isChecked
        action.onChipClicked()
    }

    /**
     * Clear Chips selection
     */
    fun clearSelection() {
        _isSelected.value = false
    }
}

interface WishListMapViewPropertyTypeFilterTileAction : GenericItemActionCallback {
    fun onChipClicked()
}
