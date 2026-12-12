package com.marriott.mrt.v10.features.wishlist.adapter

import androidx.annotation.DrawableRes
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.components.generic_adapter.GenericItemViewHolder
import com.marriott.mrt.R
import com.marriott.mrt.databinding.ListItemMostLovedPropertyTileItem10Binding
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActions
import com.marriott.mrt.v10.features.wishlist.common.WishListUtils
import kotlinx.coroutines.launch

/**
 * Wishlist details tile item data class
 * @property propertyCode - marsha code of property
 * @property propertyName - property name
 * @property action - click action interface
 * @property imageUrl - property image Url
 * @property propertyLogoImageRes - property logo image resource
 * @property wishlistInfoActions - Wishlist Info actions listener
 */
data class MostLovedPropertyTileItem(
        val propertyCode: String,
        val propertyName: String,
        private val action: MostLovedPropertyTileActions,
        val imageUrl: String?,
        @DrawableRes val propertyLogoImageRes: Int?,
        private val wishlistInfoActions: WishListInfoActions
) : GenericItem(), WishListInfoActions by wishlistInfoActions {
    companion object {
        private const val WISHLIST_INITIAL_STATE = 0
    }

    private val _wishlistPropertyLiveData: MutableLiveData<Int> by lazy {
        MutableLiveData<Int>().apply {
            value = WISHLIST_INITIAL_STATE
        }
    }
    val wishlistPropertyLiveData: LiveData<Int> = _wishlistPropertyLiveData

    override fun getLayoutId() = R.layout.list_item_most_loved_property_tile_item_10

    override fun getItemActionCallback() = action

    override fun getItemId(): Int = propertyCode.hashCode()

    override fun onItemCreated() {
        super.onItemCreated()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                this.collectWishListStatus(propertyCode) { isAdded ->
                    _wishlistPropertyLiveData.postValue(
                            WishListUtils.getWishlistPropertyHeartRes(isAdded)
                    )
                }
            }
        }
    }

    override fun bindVariables(binding: ViewDataBinding, holder: GenericItemViewHolder) {
        super.bindVariables(binding, holder)
        super.bindVariables(binding)
        (binding as ListItemMostLovedPropertyTileItem10Binding).let {
            it.mostLovedPropertySaveImageView.setOnClickListener {
                action.onMostLovedPropertyHeartIconClicked(binding.item?.propertyCode, binding.item?.imageUrl)
            }
        }
    }

    override fun hashCode(): Int {
        return propertyCode.hashCode()
    }
}

interface MostLovedPropertyTileActions : GenericItemActionCallback {
    fun onMostLovedPropertyHeartIconClicked(propertyCode: String?, primaryImageUrl: String?)
    fun onMostLovedPropertyItemClicked(propertyCode: String?)
}
