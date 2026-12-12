package com.marriott.mrt.v10.features.wishlist.wishListDetails.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver

/**
 * A tile with an imageview
 */
data class WishListGalleryTileItem(
        val imageURL: String,
        val propertyCode: String? = null,
        val altText: String? = null,
        val title: String? = null,
        val hotelName: String? = null,
        val roomType: String? = null,
        val brandCode: String? = null,
        val rate: Int? = null,
        val pointValue: Int? = null,
        val goToFlexCalendar: Boolean = false,
        val goToDialer: Boolean = false,
        val recyclerPosition: Int? = null,
        val enableImageLogging: Boolean = false,
        private val areAllItemsFocusable: Boolean = true,
        private val listSize: Int? = null,
        private val action: WishListGalleryTileActions,
        private val contentResolver: MRTContentResolver? = null
) : GenericItem() {

    override fun getItemActionCallback(): GenericItemActionCallback = action
    override fun getLayoutId() = R.layout.loyalty_list_item_wishlist_gallery_title_10

    /**
     * Content description for talk back will use alt text coming from
     * API if available if not use the image title then use hotel name
     * as a fallback.
     *
     * will return empty if all of the properties are null
     */
    val contentDescription: String get() = getContentDescriptionForImage()

    /**
     * Determines if this gallery image tile item is important for accessibility.
     * Only the first image in the gallery should be focusable UNLESS [areAllItemsFocusable] is true,
     * in which case all the items should be focusable and can be navigated to with TalkBack's
     * swipe navigation.
     *
     * This is used to improve user experience when using TalkBack navigation on Search Results.
     * The user will only be made aware of the first image in the gallery and does NOT
     * have to scroll through all the images in the gallery on the search results page.
     */
    fun isImportantForAccessibility(): Boolean = areAllItemsFocusable || getReadableIndex() == 1

    private fun getContentDescriptionForImage(): String {
        val imageDescription = when {
            !altText.isNullOrBlank() -> altText
            !title.isNullOrBlank() -> title
            else -> hotelName.orEmpty()
        }

        val list = mutableListOf(imageDescription)

        if (imageURL.isNotEmpty()) {
            val index = getReadableIndex()
            contentResolver?.let {
                when (listSize) {
                    null -> {
                        list.add(it.getString(R.string.SEARCH_RESULTS_IMAGE_X_OF_MANY_ADA, index))
                    }

                    index -> {
                        list.add(it.getString(R.string.SEARCH_RESULTS_IMAGE_X_OF_Y_ADA, index, listSize))
                    }

                    else -> {
                        list.add(it.getString(R.string.SEARCH_RESULTS_IMAGE_X_OF_Y_ADA, index, listSize))
                    }
                }

                if (areAllItemsFocusable && listSize != index) {
                    list.add(it.getString(R.string.IMAGE_GALLERY_SWIPE_TO_LOAD_MORE_ADA))
                }
            }
        }

        return list.joinToString()
    }

    private fun getReadableIndex(): Int = recyclerPosition?.let { it + 1 }.getOrDefault(1)
}

interface WishListGalleryTileActions : GenericItemActionCallback {
    fun onGalleryImageClicked(item: WishListGalleryTileItem)
}
