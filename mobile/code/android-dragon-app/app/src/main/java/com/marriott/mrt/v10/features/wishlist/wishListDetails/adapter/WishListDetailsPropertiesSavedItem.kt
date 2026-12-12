package com.marriott.mrt.v10.features.wishlist.wishListDetails.adapter

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

data class WishListDetailsPropertiesSavedItem(
        val propertiesSaved: String,
) : GenericItem() {

    private val _savedItemCount = MutableLiveData<String>().apply { value = propertiesSaved }
    val savedItemCount: LiveData<String> = _savedItemCount

    override fun getLayoutId() = R.layout.loyalty_list_item_wishlist_details_saved_properties_tile_10

    /**
     * Mechanism to update the count from wish list details during editing
     */
    fun setNewCount(newCount: String) {
        _savedItemCount.value = newCount
    }

}
