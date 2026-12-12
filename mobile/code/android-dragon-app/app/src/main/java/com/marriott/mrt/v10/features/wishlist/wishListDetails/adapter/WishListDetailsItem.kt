package com.marriott.mrt.v10.features.wishlist.wishListDetails.adapter

import android.view.View
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.components.generic_adapter.GenericItemViewHolder
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.databinding.LoyaltyListItemWishlistDetailsTile10Binding
import com.marriott.mrt.v10.features.booking.common.CarouselIndicatorHelper
import com.marriott.mrt.v10.model.property.ImageModel
import kotlinx.coroutines.launch
import kotlin.math.max

/**
 * Wishlist details tile item data class
 * @property propertyCode - marsha code of property
 * @property hotelName - property name
 * @property reviews - review of property
 * @property brandCode - brand logo
 * @property propertyHasUniqueLogo - boolean for has unique logo
 * @property firstAmenityImage - Amenity image
 * @property firstAmenityText - Amenity name
 * @property secondAmenityImage - Amenity image
 * @property secondAmenityText - Amenity name
 * @property action - click action interface
 * @property galleryActions - click action for gallery tile item
 * @property imageUrls - property image Urls
 */
data class WishListDetailsItem(
        val propertyCode: String,
        val hotelName: String,
        val reviews: String,
        val brandCode: String,
        val propertyHasUniqueLogo: Boolean,
        val firstAmenityImage: Int?,
        val firstAmenityText: String?,
        val secondAmenityImage: Int?,
        val secondAmenityText: String?,
        private val action: WishListDetailsTileActions,
        private val galleryActions: WishListGalleryTileActions,
        val defaultImageUrl: String,
        val reviewsRatingADA: String? = null,
        private val contentResolver: MRTContentResolver? = null,
        val markerInfo: MarkerInfo? = null
) : GenericItem() {

    var startingPos: Int = 0
    private var galleryItemsCollected = false

    private val _galleryTileItems = MutableLiveData<List<WishListGalleryTileItem>>().apply {
        value = listOf(
                buildGalleryItem(position = 0, url = defaultImageUrl),
                buildGalleryItem(position = 1),
                buildGalleryItem(2),
                buildGalleryItem(3),
                buildGalleryItem(4)
        )
    }
    val galleryTileItems: LiveData<List<WishListGalleryTileItem>> = _galleryTileItems

    override fun getLayoutId() = R.layout.loyalty_list_item_wishlist_details_tile_10

    override fun getItemActionCallback() = action

    override fun bindVariables(binding: ViewDataBinding, viewHolder: GenericItemViewHolder) {
        super.bindVariables(binding, viewHolder)

        (binding as LoyaltyListItemWishlistDetailsTile10Binding).let { binding ->
            binding.wishlistDetailsSaveImageView.setOnClickListener {
                action.onClickPropertyHeartWishlist(propertyCode)
            }

            //Set up Image Carousel
            binding.wishlistGalleryRecyclerView.onFlingListener = null
            PagerSnapHelper().attachToRecyclerView(binding.wishlistGalleryRecyclerView)
            CarouselIndicatorHelper(
                    indicatorLayout = binding.carouselIndicator,
                    recyclerView = binding.wishlistGalleryRecyclerView,
                    carouselCount = _galleryTileItems.value?.size
                            ?: CarouselIndicatorHelper.DEFAULT_INDICATOR_COUNT,
                    startPosition = startingPos
            ) { indicatorHelper ->
                if (!galleryItemsCollected) {
                    galleryItemsCollected = true
                    lifecycleScope.launch {
                        val imageModels =
                                action.onLoadGalleryItems(propertyCode).filterNot { model ->
                                    model.imageUrl.equals(defaultImageUrl, ignoreCase = true)
                                }

                        val updatedImages = mutableListOf<WishListGalleryTileItem>().apply {
                            _galleryTileItems.value?.let { existingItems -> add(existingItems.first()) }
                            addAll(
                                    imageModels.mapIndexed { position, model ->
                                        buildGalleryItem(
                                                position = position + 1,
                                                url = model.imageUrl,
                                                altText = model.alternateText.orEmpty(),
                                                title = model.title.orEmpty(),
                                                galleryTileItemsSize = imageModels.size
                                        )
                                    }
                            )
                        }

                        _galleryTileItems.value = updatedImages
                        indicatorHelper.updateIndicatorCount(updatedImages.size)
                    }
                }

                (binding.wishlistGalleryRecyclerView.layoutManager as? LinearLayoutManager)?.let { layoutManager ->
                    //can be -1 if content is still loading, default to 0
                    startingPos = max(layoutManager.findFirstCompletelyVisibleItemPosition(), 0)
                }
            }

        }

    }

    override fun hashCode(): Int {
        return propertyCode.hashCode()
    }

    private fun buildGalleryItem(
            position: Int,
            url: String = "",
            altText: String? = null,
            title: String? = null,
            galleryTileItemsSize: Int? = null
    ): WishListGalleryTileItem =
            WishListGalleryTileItem(
                    propertyCode = this.propertyCode,
                    imageURL = url,
                    recyclerPosition = position,
                    altText = altText,
                    title = title,
                    enableImageLogging = true,
                    listSize = galleryTileItemsSize,
                    action = galleryActions,
                    contentResolver = contentResolver
            )

}

data class MarkerInfo(
        val id: Int,
        val latitude: Double,
        val longitude: Double,
        val country: String
)

interface WishListDetailsTileActions : GenericItemActionCallback {
    suspend fun onLoadGalleryItems(propertyCode: String): List<ImageModel>
    fun onWishListLongPressed(view: View)
    fun onClickWishlistDetailCard(propertyCode: String)
    fun onClickPropertyHeartWishlist(propertyCode: String)
}
