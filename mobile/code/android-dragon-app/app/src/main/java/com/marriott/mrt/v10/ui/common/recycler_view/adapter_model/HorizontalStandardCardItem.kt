package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model

import android.content.res.Resources
import androidx.annotation.DrawableRes
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.lifecycleScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActions
import com.marriott.mrt.v10.features.wishlist.common.WishListUtils
import kotlinx.coroutines.launch

/**
 * Horizontal tile with a primary image, title and description and text.  Can represent either recently viewed
 * properties or recently viewed group events.
 *
 * [Figma link](https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=131-12844&p=f&t=qZ4KE3XfWpmDxFg2-0)
 *
 * @param title - The string to display on the tile.
 * @param subTitle - The subtitle string to display on the tile.
 * @param itemIndex - The index of this item in the overall display of recent tiles.
 * @param totalCards - The total number of cards in the overall display of recent tiles.
 * @param tileDescription - Description to accompany this tile.
 * @param imageUrl - The URL of the primary image to display.
 * @param propertyCode - PropertyCode for hotel
 * @param offerCount - Offer count specific to this tile.
 * @param actions - Corresponding actions for this tile item.
 */
data class HorizontalStandardCardItem(
        val title: String?,
        val subTitle: String? = null,
        val itemIndex: Int,
        val totalCards: Int,
        val tileDescription: String?,
        val imageUrl: String?,
        val propertyCode: String,
        private val offerCount: Int,
        private val wishlistInfoActions: WishListInfoActions,
        val actions: HorizontalStandardCardItemActions
) : GenericItem(), WishListInfoActions by wishlistInfoActions {

    private val _wishlistPropertyHeartStatusRes: MutableLiveData<Int> by lazy {
        MutableLiveData<Int>().apply {
            value = Resources.ID_NULL
        }
    }
    val wishlistPropertyHeartStatusRes: LiveData<Int> = _wishlistPropertyHeartStatusRes

    val offerBannerValue: Int? = offerCount.zeroOrNegativeToNull()

    @DrawableRes val defaultImageRes: Int = R.drawable.mbop_default_01

    override fun getLayoutId() = R.layout.list_item_horizontal_standard_card_item_tile_10

    override fun onItemCreated() {
        super.onItemCreated()
        lifecycleScope.launch {
            this.collectWishListStatus(propertyCode) { isAdded ->
                _wishlistPropertyHeartStatusRes.postValue(
                        WishListUtils.getWishlistPropertyHeartRes(isAdded)
                )
            }
        }
    }

    override fun getItemActionCallback() = actions
}

interface HorizontalStandardCardItemActions : GenericItemActionCallback {
    fun onHorizontalStandardCardItemClicked(propertyCode: String)
    fun onHorizontalStandardCardItemHeartIconClicked(propertyCode: String, imageUrl: String)
}
